package com.team.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.team.applicationModels.BankAccounts;
import com.team.applicationModels.BankAccounts.AccountStatus;
import com.team.applicationModels.BankAccounts.AccountType;
import com.team.applicationModels.Customers;
import com.team.dao.BankAccountDAO;
import com.team.dao.CustomerDAO;
import com.team.exceptions.UnauthorizedException;
import com.team.exceptions.ValidationException;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {
    @Mock 
    BankAccountDAO accountDAO;

    @Mock 
    CustomerDAO customerDAO;

    @Mock 
    ActivityLogService activityLogService;

    AccountService accountService;
    Session customerSession;
    Session employeeSession;

    @BeforeEach 
    void setUp(){
        accountService = new AccountService(accountDAO, customerDAO, activityLogService);
        customerSession = new Session(Session.Role.CUSTOMER, 5);
        employeeSession = new Session(Session.Role.EMPLOYEE, 99);
    }

    

    @Nested
    @DisplayName("createAccount Tests")
    class createAccountTest{
        @Test 
        @DisplayName("employee session is rejected and nothing is saved")
        void createAccount_employeeSession_throwsUnauthorized(){
            assertThrows(UnauthorizedException.class,
                () -> accountService.createAccount(employeeSession, AccountType.CHECKING));
            
            verifyNoInteractions(accountDAO, customerDAO);
        }

        @Test
        @DisplayName("null session is rejected")
        void createAccount_nullSession_throwsUnauthorized(){
            Session nullSession = null;
            assertThrows(UnauthorizedException.class,
                () -> accountService.createAccount(nullSession, AccountType.CHECKING)
            );
        }

        @Test 
        @DisplayName("customer not found is rejected and insert is never touched")
        void createAccount_customerNotFound_throwsValidationException(){
            Mockito.when(
                customerDAO.findCustomerById(5)
            ).thenReturn(null);

            assertThrows(ValidationException.class,
                () -> accountService.createAccount(customerSession, AccountType.SAVINGS)
            );

            verifyNoInteractions(accountDAO);
        }

        @Test 
        @DisplayName("account passed to insert")
        void createAccount_accountPassedToInsert_verifyValues()throws Exception{
            ArgumentCaptor<BankAccounts> captor = ArgumentCaptor.forClass(BankAccounts.class);
            Mockito.when(
                customerDAO.findCustomerById(5)
            ).thenReturn(Mockito.mock(Customers.class));

            Mockito.when(
                accountDAO.insertIntoBankAccounts(Mockito.any(BankAccounts.class))
            ).thenReturn(true);

            accountService.createAccount(customerSession, AccountType.CHECKING);

            Mockito.verify(accountDAO).insertIntoBankAccounts(captor.capture());

            BankAccounts saved = captor.getValue();
            assertEquals(5, saved.getCustomerId());
            assertEquals(AccountType.CHECKING, saved.getAccountType());
            assertTrue(saved.getAccountNumber().matches("\\d{10}"));

        }

    }

    @Nested 
    @DisplayName("getCustomerAccounts")
    class getCustomerAccountsTest{
        @Test 
        @DisplayName("null session passed, verify accountDAO not touched")
        void getCustomerAccounts_nullSession_throwsUnauthorizedException(){
            Session nullSession = null;
            assertThrows(UnauthorizedException.class,
                () -> accountService.getCustomerAccounts(nullSession)
            );

            verifyNoInteractions(accountDAO, customerDAO);
        }

        @Test 
        @DisplayName("employee session is rejected and nothing is saved")
        void getCustomerAccounts_employeeSession_throwsUnauthorizedException(){
            assertThrows(UnauthorizedException.class,
                () -> accountService.getCustomerAccounts(employeeSession));
            
            verifyNoInteractions(accountDAO, customerDAO);
        }

        @Test 
        @DisplayName("dao returns null, expect IllegalStateException")
        void getCustomerAccounts_returnsNull_throwsIllegalStateException(){
            Mockito.when(
                accountDAO.findByCustomerId(5)
            ).thenReturn(null);

            assertThrows(IllegalStateException.class,
                () -> accountService.getCustomerAccounts(customerSession)
            );
        }

        @Test 
        @DisplayName("dao returns empty list")
        void getCustomerAccounts_returnsEmptyList_throwsValidationException(){
            List<BankAccounts> accounts = new ArrayList<>();

            Mockito.when(
                accountDAO.findByCustomerId(5)
            ).thenReturn(accounts);

            assertThrows(ValidationException.class,
                () -> accountService.getCustomerAccounts(customerSession)
            );
        }
    }

    @Nested 
    @DisplayName("getAccountsForCustomer")
    class getAccountsForCustomerTest{
        @Test 
        @DisplayName("null session passed, verify accountDAO not touched")
        void getCustomerAccounts_nullSession_throwsUnauthorizedException(){
            Session nullSession = null;
            assertThrows(UnauthorizedException.class,
                () -> accountService.getAccountsForCustomer(nullSession, 5)
            );

            verifyNoInteractions(accountDAO, customerDAO);
        }

        @Test 
        @DisplayName("customer session passed, verify accountDAO not touched")
        void getCustomerAccounts_customerSession_throwsUnauthorizedException(){
            assertThrows(UnauthorizedException.class,
                () -> accountService.getAccountsForCustomer(customerSession, 0)
            );

            verifyNoInteractions(accountDAO, customerDAO);
        }

        @Test 
        @DisplayName("unknown customer id, verify accountDAO not touched")
        void getCustomerAccounts_unknownCustomerId_throwsValidationException(){
            assertThrows(ValidationException.class,
                () -> accountService.getAccountsForCustomer(employeeSession, 0)
            );

        }
    }

    @Nested 
    @DisplayName("getAccountForcustomer")
    class getAccountForCustomerTest{
        @Test 
        @DisplayName("null session passed, verify account dao not touched")
        void getAccountForCustomer_nullSession_throwsUnauthorizedException(){
            Session nullSession = null;
            assertThrows(UnauthorizedException.class,
                () -> accountService.getAccountForCustomer(nullSession, 5)
            );

            verifyNoInteractions(accountDAO);
        }

        @Test 
        @DisplayName("customer session passed, verify account dao not tocuhed")
        void getAccountForCustomer_customerSession_throwsUnauthorizedException(){
            assertThrows(UnauthorizedException.class,
                () -> accountService.getAccountForCustomer(customerSession, 0)
            );

            verifyNoInteractions(accountDAO);
        }

        @Test 
        @DisplayName("non existent account")
        void getAccountForCustomer_invalidAccountId_throwsValidationException(){
            Mockito.when(
                accountDAO.findByBankAccountId(5)
            ).thenReturn(null);

            assertThrows(ValidationException.class,
                () -> accountService.getAccountForCustomer(employeeSession, 5)
            );
        }
    }

    @Nested 
    @DisplayName("FreezeAccount")
    class freezeAccountTest{
        @Test 
        @DisplayName("customer session passed, verify throws UnauthorizedException")
        void freezeAccount_customeSession_throwsUnauthorizedException(){
            assertThrows(UnauthorizedException.class,
                () -> accountService.freezeAccount(customerSession, 5)
            );

            verifyNoInteractions(accountDAO);
        }

        @Test 
        @DisplayName("account not found, throws ValidationException")
        void freezeAccount_accountNotFound_throwsValidationException(){
            assertThrows(ValidationException.class,
                () -> accountService.freezeAccount(employeeSession, 0)
            );
        }

        @Test 
        @DisplayName("test state checks")
        void freezeAccount_invalidState_throwsValidationException(){
            BankAccounts account = new BankAccounts();
            account.setStatus(AccountStatus.FROZEN);
            Mockito.when(
                accountDAO.findByBankAccountId(7)
            ).thenReturn(account);

            BankAccounts account2 = new BankAccounts();
            account2.setStatus(AccountStatus.CLOSED);
            Mockito.when(
                accountDAO.findByBankAccountId(8)
            ).thenReturn(account2);


            ValidationException ex = assertThrows(ValidationException.class,
                () -> accountService.freezeAccount(employeeSession, 7)
            );

            ValidationException ex2 = assertThrows(ValidationException.class,
                () -> accountService.freezeAccount(employeeSession, 8)
            );

            assertEquals("Account already frozen.", ex.getMessage());
            assertEquals("Closed accounts cannot be frozen.", ex2.getMessage());
        }

    }

    @Nested 
    @DisplayName("unFreezeAccount Tests")
    class unfreezeAccountTest{
        @Test 
        @DisplayName("customer session passed, verify throws UnauthorizedException")
        void unfreezeAccount_customeSession_throwsUnauthorizedException(){
            assertThrows(UnauthorizedException.class,
                () -> accountService.unfreezeAccount(customerSession, 5)
            );

            verifyNoInteractions(accountDAO);
        }

        @Test 
        @DisplayName("account not found, throws ValidationException")
        void unfreezeAccount_accountNotFound_throwsValidationException(){
            assertThrows(ValidationException.class,
                () -> accountService.unfreezeAccount(employeeSession, 0)
            );
        }

        @Test 
        @DisplayName("test state checks")
        void unfreezeAccount_invalidState_throwsValidationException(){
            BankAccounts account = new BankAccounts();
            account.setStatus(AccountStatus.ACTIVE);
            Mockito.when(
                accountDAO.findByBankAccountId(7)
            ).thenReturn(account);

            BankAccounts account2 = new BankAccounts();
            account2.setStatus(AccountStatus.CLOSED);
            Mockito.when(
                accountDAO.findByBankAccountId(8)
            ).thenReturn(account2);


            ValidationException ex = assertThrows(ValidationException.class,
                () -> accountService.unfreezeAccount(employeeSession, 7)
            );

            ValidationException ex2 = assertThrows(ValidationException.class,
                () -> accountService.unfreezeAccount(employeeSession, 8)
            );

            assertEquals("Account is not frozen.", ex.getMessage());
            assertEquals("Closed accounts cannot be unfrozen.", ex2.getMessage());
        }

    }

    @Nested 
    @DisplayName("closeAccount")
    class closeAccountTest{
        @Test 
        @DisplayName("employee session, throws UnauthorizedException, dao not touched")
        void closeAccount_employeeSession_throwsUnauthorizedException(){
            assertThrows(UnauthorizedException.class,
                () -> accountService.closeAccount(employeeSession, 0)
            );

            verifyNoInteractions(accountDAO);
        }

        @Test 
        @DisplayName("employee session, throws ValidationException")
        void closeAccount_nonExistentAccount_throwsValidationException(){
            Mockito.when(
                accountDAO.findByBankAccountId(0)
            ).thenReturn(null);

            assertThrows(ValidationException.class,
                () -> accountService.closeAccount(customerSession, 0)
            );

        }

        @Test 
        @DisplayName("test state checks")
        void closeAccount_invalidState_throwsValidationException(){
            BankAccounts account = new BankAccounts();
            account.setStatus(AccountStatus.FROZEN);
            account.setCustomerId(5);
            Mockito.when(
                accountDAO.findByBankAccountId(7)
            ).thenReturn(account);

            BankAccounts account2 = new BankAccounts();
            account2.setCustomerId(5);
            account2.setStatus(AccountStatus.CLOSED);
            Mockito.when(
                accountDAO.findByBankAccountId(8)
            ).thenReturn(account2);


            ValidationException ex = assertThrows(ValidationException.class,
                () -> accountService.closeAccount(customerSession, 7)
            );

            ValidationException ex2 = assertThrows(ValidationException.class,
                () -> accountService.closeAccount(customerSession, 8)
            );

            assertEquals("Frozen accounts cannot be closed.", ex.getMessage());
            assertEquals("Cannot close an account that has already been closed.", ex2.getMessage());
        }
        
    }


}
