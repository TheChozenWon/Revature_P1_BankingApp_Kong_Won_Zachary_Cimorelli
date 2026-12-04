package com.team.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.team.applicationModels.BankAccounts;
import com.team.applicationModels.BankAccounts.AccountStatus;
import com.team.applicationModels.Transactions;
import com.team.dao.BankAccountDAO;
import com.team.dao.TransactionDAO;
import com.team.database.ConnectionProvider;
import com.team.exceptions.UnauthorizedException;
import com.team.exceptions.ValidationException;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class TransactionServiceTest {
    @Mock
    ConnectionProvider connectionProvider;

    @Mock
    Connection conn;

    @Mock
    BankAccountDAO accountDAO;

    @Mock
    TransactionDAO transactionDAO;

    @Mock
    ActivityLogService activityLogService;

    TransactionService transactionService;
    Session customerSession;
    Session employeeSession;

    @BeforeEach
    void setUp() throws Exception {
        transactionService = new TransactionService(connectionProvider, accountDAO, transactionDAO, activityLogService);
        customerSession = new Session(Session.Role.CUSTOMER, 5);
        employeeSession = new Session(Session.Role.EMPLOYEE, 99);

        when(connectionProvider.getConnection()).thenReturn(conn);
    }

    // builds an account with the values a test cares about
    private BankAccounts makeAccount(int id, int customerId, AccountStatus status, String balance) {
        BankAccounts account = new BankAccounts();
        account.setAccountId(id);
        account.setCustomerId(customerId);
        account.setStatus(status);
        account.setBalance(new BigDecimal(balance));
        return account;
    }

    @Nested
    @DisplayName("deposit")
    class DepositTests {

        @BeforeEach
        void setUpAccount() {
            when(accountDAO.findByBankAccountId(7)).thenReturn(makeAccount(7, 5, AccountStatus.ACTIVE, "100.00"));
        }

        @Test
        @DisplayName("employee session is rejected and nothing is touched")
        void deposit_employeeSession_throwsUnauthorized() {
            assertThrows(UnauthorizedException.class,
                () -> transactionService.deposit(employeeSession, new BigDecimal("50.00"), 7));

            verifyNoInteractions(accountDAO, connectionProvider);
        }

        @Test
        @DisplayName("missing account is rejected")
        void deposit_missingAccount_throwsValidation() {
            when(accountDAO.findByBankAccountId(7)).thenReturn(null);

            ValidationException ex = assertThrows(ValidationException.class,
                () -> transactionService.deposit(customerSession, new BigDecimal("50.00"), 7));

            assertEquals("Account not found.", ex.getMessage());
            verifyNoInteractions(connectionProvider);
        }

        @Test
        @DisplayName("valid deposit saves the new balance and commits")
        void deposit_validRequest_updatesBalanceAndCommits() throws Exception {
            when(accountDAO.updateBalance(conn, 7, new BigDecimal("150.00"))).thenReturn(true);
            when(transactionDAO.insertIntoTransactions(Mockito.eq(conn), Mockito.any(Transactions.class))).thenReturn(true);

            BigDecimal result = transactionService.deposit(customerSession, new BigDecimal("50.00"), 7);

            assertEquals(new BigDecimal("150.00"), result);
            verify(conn).commit();
            verify(conn, never()).rollback();
        }

        @Test
        @DisplayName("transaction record fails: rollback and no commit")
        void deposit_insertFails_rollsBack() throws Exception {
            when(accountDAO.updateBalance(conn, 7, new BigDecimal("150.00"))).thenReturn(true);
            when(transactionDAO.insertIntoTransactions(Mockito.eq(conn), Mockito.any(Transactions.class))).thenReturn(false);

            assertThrows(IllegalStateException.class,
                () -> transactionService.deposit(customerSession, new BigDecimal("50.00"), 7));

            verify(conn).rollback();
            verify(conn, never()).commit();
        }
    }

    @Nested
    @DisplayName("withdraw")
    class WithdrawTests {

        @BeforeEach
        void setUpAccount() {
            when(accountDAO.findByBankAccountId(7)).thenReturn(makeAccount(7, 5, AccountStatus.ACTIVE, "100.00"));
        }

        @Test
        @DisplayName("employee session is rejected and nothing is touched")
        void withdraw_employeeSession_throwsUnauthorized() {
            assertThrows(UnauthorizedException.class,
                () -> transactionService.withdraw(employeeSession, new BigDecimal("40.00"), 7));

            verifyNoInteractions(accountDAO, connectionProvider);
        }

        @Test
        @DisplayName("withdrawing more than the balance is rejected")
        void withdraw_insufficientFunds_throwsValidation() {
            ValidationException ex = assertThrows(ValidationException.class,
                () -> transactionService.withdraw(customerSession, new BigDecimal("100.01"), 7));

            assertEquals("Withdrawal exceeds account balance.", ex.getMessage());
            verifyNoInteractions(connectionProvider);
        }

        @Test
        @DisplayName("valid withdrawal saves the new balance and commits")
        void withdraw_validRequest_updatesBalanceAndCommits() throws Exception {
            when(accountDAO.updateBalance(conn, 7, new BigDecimal("60.00"))).thenReturn(true);
            when(transactionDAO.insertIntoTransactions(Mockito.eq(conn), Mockito.any(Transactions.class))).thenReturn(true);

            BigDecimal result = transactionService.withdraw(customerSession, new BigDecimal("40.00"), 7);

            assertEquals(new BigDecimal("60.00"), result);
            verify(conn).commit();
            verify(conn, never()).rollback();
        }

        @Test
        @DisplayName("balance update fails: rollback and no commit")
        void withdraw_balanceUpdateFails_rollsBack() throws Exception {
            when(accountDAO.updateBalance(conn, 7, new BigDecimal("60.00"))).thenReturn(false);

            assertThrows(IllegalStateException.class,
                () -> transactionService.withdraw(customerSession, new BigDecimal("40.00"), 7));

            verify(conn).rollback();
            verify(conn, never()).commit();
        }
    }

    @Nested
    @DisplayName("transfer")
    class TransferTests {

        @BeforeEach
        void setUpAccounts() {
            when(accountDAO.findByBankAccountId(7)).thenReturn(makeAccount(7, 5, AccountStatus.ACTIVE, "100.00"));
            when(accountDAO.findByBankAccountNumber("2222222222")).thenReturn(makeAccount(8, 6, AccountStatus.ACTIVE, "25.00"));
        }

        @Test
        @DisplayName("employee session is rejected and nothing is touched")
        void transfer_employeeSession_throwsUnauthorized() {
            assertThrows(UnauthorizedException.class,
                () -> transactionService.transfer(employeeSession, 7, "2222222222", new BigDecimal("40.00")));

            verifyNoInteractions(accountDAO, connectionProvider);
        }

        @Test
        @DisplayName("insufficient funds is rejected")
        void transfer_insufficientFunds_throwsValidation() {
            ValidationException ex = assertThrows(ValidationException.class,
                () -> transactionService.transfer(customerSession, 7, "2222222222", new BigDecimal("100.01")));

            assertEquals("Insufficient funds in the source account.", ex.getMessage());
            verifyNoInteractions(connectionProvider);
        }

        @Test
        @DisplayName("valid transfer updates both balances and commits")
        void transfer_validRequest_updatesBothAndCommits() throws Exception {
            when(accountDAO.updateBalance(conn, 7, new BigDecimal("60.00"))).thenReturn(true);
            when(accountDAO.updateBalance(conn, 8, new BigDecimal("65.00"))).thenReturn(true);
            when(transactionDAO.insertIntoTransactions(Mockito.eq(conn), Mockito.any(Transactions.class))).thenReturn(true);

            transactionService.transfer(customerSession, 7, "2222222222", new BigDecimal("40.00"));

            verify(accountDAO).updateBalance(conn, 7, new BigDecimal("60.00"));
            verify(accountDAO).updateBalance(conn, 8, new BigDecimal("65.00"));
            verify(conn).commit();
            verify(conn, never()).rollback();
        }

        @Test
        @DisplayName("destination update fails: rollback and no commit")
        void transfer_destinationUpdateFails_rollsBack() throws Exception {
            when(accountDAO.updateBalance(conn, 7, new BigDecimal("60.00"))).thenReturn(true);
            when(accountDAO.updateBalance(conn, 8, new BigDecimal("65.00"))).thenReturn(false);

            assertThrows(IllegalStateException.class,
                () -> transactionService.transfer(customerSession, 7, "2222222222", new BigDecimal("40.00")));

            verify(conn).rollback();
            verify(conn, never()).commit();
        }
    }

    @Nested
    @DisplayName("wireTransfer")
    class WireTransferTests {

        @BeforeEach
        void setUpAccounts() {
            when(accountDAO.findByBankAccountNumber("1111111111")).thenReturn(makeAccount(7, 5, AccountStatus.ACTIVE, "100.00"));
            when(accountDAO.findByBankAccountNumber("2222222222")).thenReturn(makeAccount(8, 6, AccountStatus.ACTIVE, "25.00"));
        }

        @Test
        @DisplayName("customer session is rejected and nothing is touched")
        void wireTransfer_customerSession_throwsUnauthorized() {
            assertThrows(UnauthorizedException.class,
                () -> transactionService.wireTransfer(customerSession, "1111111111", "2222222222", new BigDecimal("40.00")));

            verifyNoInteractions(accountDAO, connectionProvider, activityLogService);
        }

        @Test
        @DisplayName("valid wire transfer commits and logs both accounts")
        void wireTransfer_validRequest_commitsAndLogsBoth() throws Exception {
            when(accountDAO.updateBalance(conn, 7, new BigDecimal("60.00"))).thenReturn(true);
            when(accountDAO.updateBalance(conn, 8, new BigDecimal("65.00"))).thenReturn(true);
            when(transactionDAO.insertIntoTransactions(Mockito.eq(conn), Mockito.any(Transactions.class))).thenReturn(true);

            transactionService.wireTransfer(employeeSession, "1111111111", "2222222222", new BigDecimal("40.00"));

            verify(conn).commit();
            verify(conn, never()).rollback();
            verify(activityLogService).createEmployeeLog(Mockito.eq(employeeSession), Mockito.eq("WIRE_TRANSFER"),
                Mockito.eq(7), Mockito.eq(5), Mockito.anyString());
            verify(activityLogService).createEmployeeLog(Mockito.eq(employeeSession), Mockito.eq("WIRE_TRANSFER"),
                Mockito.eq(8), Mockito.eq(6), Mockito.anyString());
        }

        @Test
        @DisplayName("failed transfer is rolled back and never logged")
        void wireTransfer_updateFails_rollsBackAndDoesNotLog() throws Exception {
            when(accountDAO.updateBalance(conn, 7, new BigDecimal("60.00"))).thenReturn(false);

            assertThrows(IllegalStateException.class,
                () -> transactionService.wireTransfer(employeeSession, "1111111111", "2222222222", new BigDecimal("40.00")));

            verify(conn).rollback();
            verify(conn, never()).commit();
            verifyNoInteractions(activityLogService);
        }

        // Matches the code as it is today, where a failed log throws after the commit.
        // If you change that to a warning, change the assertion here.
        @Test
        @DisplayName("log failure after the commit does not undo the transfer")
        void wireTransfer_logFails_transferStaysCommitted() throws Exception {
            when(accountDAO.updateBalance(conn, 7, new BigDecimal("60.00"))).thenReturn(true);
            when(accountDAO.updateBalance(conn, 8, new BigDecimal("65.00"))).thenReturn(true);
            when(transactionDAO.insertIntoTransactions(Mockito.eq(conn), Mockito.any(Transactions.class))).thenReturn(true);
            Mockito.doThrow(new RuntimeException("mongo down")).when(activityLogService)
                .createEmployeeLog(Mockito.any(Session.class), Mockito.anyString(), Mockito.any(), Mockito.anyInt(), Mockito.anyString());

            assertThrows(IllegalStateException.class,
                () -> transactionService.wireTransfer(employeeSession, "1111111111", "2222222222", new BigDecimal("40.00")));

            verify(conn).commit();
            verify(conn, never()).rollback();
        }
    }

    @Nested
    @DisplayName("customer transaction history")
    class CustomerHistoryTests {

        @Test
        @DisplayName("employee session is rejected and the DAO is not touched")
        void getCustomerTransactions_employeeSession_throwsUnauthorized() {
            assertThrows(UnauthorizedException.class,
                () -> transactionService.getCustomerTransactions(employeeSession));

            verifyNoInteractions(transactionDAO);
        }

        @Test
        @DisplayName("returns the list for the session's customer")
        void getCustomerTransactions_validSession_returnsList() throws Exception {
            List<Transactions> list = new ArrayList<>();
            list.add(new Transactions());
            when(transactionDAO.findByCustomerId(5)).thenReturn(list);

            List<Transactions> result = transactionService.getCustomerTransactions(customerSession);

            assertEquals(list, result);
            verify(transactionDAO).findByCustomerId(5);
        }

        @Test
        @DisplayName("empty list is rejected")
        void getCustomerTransactions_emptyList_throwsValidation() {
            when(transactionDAO.findByCustomerId(5)).thenReturn(new ArrayList<>());

            ValidationException ex = assertThrows(ValidationException.class,
                () -> transactionService.getCustomerTransactions(customerSession));

            assertEquals("Unable to find transactions.", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("employee transaction history")
    class EmployeeHistoryTests {

        @Test
        @DisplayName("customer session is rejected and nothing is touched")
        void getTransactionsForCustomer_customerSession_throwsUnauthorized() {
            assertThrows(UnauthorizedException.class,
                () -> transactionService.getTransactionsForCustomer(customerSession, 7));

            verifyNoInteractions(transactionDAO, activityLogService);
        }

        @Test
        @DisplayName("returns the list and writes one log entry")
        void getTransactionsForCustomer_validRequest_returnsListAndLogs() throws Exception {
            List<Transactions> list = new ArrayList<>();
            list.add(new Transactions());
            when(transactionDAO.findByCustomerId(7)).thenReturn(list);

            List<Transactions> result = transactionService.getTransactionsForCustomer(employeeSession, 7);

            assertEquals(list, result);
            verify(transactionDAO).findByCustomerId(7);
            verify(activityLogService).createEmployeeLog(Mockito.eq(employeeSession), Mockito.eq("GET_TRANSACTIONS"),
                Mockito.isNull(), Mockito.eq(7), Mockito.isNull());
        }

        @Test
        @DisplayName("empty list is rejected and not logged")
        void getTransactionsForCustomer_emptyList_throwsValidation() {
            when(transactionDAO.findByCustomerId(7)).thenReturn(new ArrayList<>());

            assertThrows(ValidationException.class,
                () -> transactionService.getTransactionsForCustomer(employeeSession, 7));

            verifyNoInteractions(activityLogService);
        }
    }
}