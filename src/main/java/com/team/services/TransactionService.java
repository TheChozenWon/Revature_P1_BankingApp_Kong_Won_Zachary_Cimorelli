package com.team.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.team.applicationModels.ActivityLogEntries;
import com.team.applicationModels.BankAccounts;
import com.team.applicationModels.Transactions;
import com.team.applicationModels.BankAccounts.AccountStatus;
import com.team.applicationModels.Transactions.TransactionType;
import com.team.dao.ActivityLogDAO;
import com.team.dao.BankAccountDAO;
import com.team.dao.TransactionDAO;
import com.team.database.ConnectionProvider;
import com.team.exceptions.UnauthorizedException;
import com.team.exceptions.ValidationException;

public class TransactionService {
    private final ActivityLogDAO activityLogDAO;
    private final BankAccountDAO accountDAO;
    private final ConnectionProvider connectionProvider;
    private final TransactionDAO transactionDAO;
    private final ActivityLogService activityLogService;

    private static final BigDecimal MAX_BALANCE = new BigDecimal("99999999.99");

    public TransactionService(ActivityLogDAO activityLogDAO, ConnectionProvider connectionProvider, BankAccountDAO accountDAO, TransactionDAO transactionDAO, ActivityLogService activityLogService){
        this.activityLogDAO = activityLogDAO;
        this.accountDAO = accountDAO;
        this.connectionProvider = connectionProvider;
        this.transactionDAO = transactionDAO;
        this.activityLogService = activityLogService;
    }

    //allows a customer to deposit into one of their accounts
    public BigDecimal deposit(Session session, BigDecimal amount, int accountId) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("Must be signed in to complete a deposit.");
        }
        if(!session.isCustomer()){
            throw new UnauthorizedException("Only customers can make deposits.");
        }
        if(amount == null){
            throw new ValidationException("Amount is required.");
        }
        if(amount.compareTo(new BigDecimal(0)) <= 0){
            throw new ValidationException("Deposit amount must be greater than $0.");
        }
        
        BigDecimal scaleCheck = amount.stripTrailingZeros();

        if(scaleCheck.scale() > 2){
            throw new ValidationException("Amount can have at most 2 decimal places.");
        }

        BankAccounts account = accountDAO.findByBankAccountId(accountId);

        if(account == null || account.getCustomerId() != session.getUserId()){
            throw new ValidationException("Account not found.");
        }
        if(account.getStatus() == AccountStatus.FROZEN){
            throw new ValidationException("Cannot deposit into a frozen account.");
        }
        if(account.getStatus() == AccountStatus.CLOSED){
            throw new ValidationException("Cannot deposit into a closed account.");
        }

        BigDecimal newBal = account.getBalance().add(amount);

        if(newBal.compareTo(MAX_BALANCE) > 0 ){
            throw new ValidationException("Deposit exceeds account limit.");
        }

        Transactions t = new Transactions();
        t.setFromAccountId(0);
        t.setToAccountId(accountId);
        t.setInitiatedByEmployeeId(0);
        t.setTransactionType(TransactionType.DEPOSIT);
        t.setAmount(amount);
        t.setDescription("Deposit");

        try(Connection conn = connectionProvider.getConnection()){
            conn.setAutoCommit(false);

            boolean isSuccessful = accountDAO.updateBalance(conn, accountId, newBal);
            if(!isSuccessful){
                conn.rollback();
                throw new IllegalStateException("Deposit failed, no money moved.");
            }

            isSuccessful = transactionDAO.insertIntoTransactions(conn, t);

            if(!isSuccessful){
                conn.rollback();
                throw new IllegalStateException("Deposit failed, no money moved.");
            }

            conn.commit();
        } catch(SQLException e){
            throw new IllegalStateException("Could not complete the deposit.");
        }

        return newBal;
    }

    //allows a customer to withdraw from one of their accounts
    public BigDecimal withdraw(Session session, BigDecimal amount, int accountId) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("Must be signed in to complete a withdrawal.");
        }
        if(!session.isCustomer()){
            throw new UnauthorizedException("Only customers can make withdrawals.");
        }
        if(amount == null){
            throw new ValidationException("Amount is required.");
        }
        if(amount.compareTo(new BigDecimal(0)) <= 0){
            throw new ValidationException("Withdrawal amount must be greater than $0.");
        }
        
        BigDecimal scaleCheck = amount.stripTrailingZeros();

        if(scaleCheck.scale() > 2){
            throw new ValidationException("Amount can have at most 2 decimal places.");
        }

        BankAccounts account = accountDAO.findByBankAccountId(accountId);

        if(account == null || account.getCustomerId() != session.getUserId()){
            throw new ValidationException("Account not found.");
        }
        if(account.getStatus() == AccountStatus.FROZEN){
            throw new ValidationException("Cannot withdraw from a frozen account.");
        }
        if(account.getStatus() == AccountStatus.CLOSED){
            throw new ValidationException("Cannot withdraw from a closed account.");
        }

        BigDecimal newBal = account.getBalance().subtract(amount);

        if(newBal.compareTo(new BigDecimal(0)) < 0 ){
            throw new ValidationException("Withdrawal exceeds account balance.");
        }

        Transactions t = new Transactions();
        t.setFromAccountId(accountId);
        t.setToAccountId(0);
        t.setInitiatedByEmployeeId(0);
        t.setTransactionType(TransactionType.WITHDRAWAL);
        t.setAmount(amount);
        t.setDescription("Withdrawal");

        try(Connection conn = connectionProvider.getConnection()){
            conn.setAutoCommit(false);

            boolean isSuccessful = accountDAO.updateBalance(conn, accountId, newBal);
            if(!isSuccessful){
                conn.rollback();
                throw new IllegalStateException("Withdrawal failed, no money moved.");
            }

            isSuccessful = transactionDAO.insertIntoTransactions(conn, t);

            if(!isSuccessful){
                conn.rollback();
                throw new IllegalStateException("Withdrawal failed, no money moved.");
            }

            conn.commit();
        } catch(SQLException e){
            throw new IllegalStateException("Could not complete the withdrawal.");
        }

        return newBal;
    }

    //allows a customer to transfer from their account to another
    public void transfer(Session session, int fromAccountId, String toAccountNumber, BigDecimal amount) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("Must be signed in to complete a transfer.");
        }
        if(!session.isCustomer()){
            throw new UnauthorizedException("Employees cannot transfer funds.");
        }
        if(amount == null){
            throw new ValidationException("Amount is required.");
        }
        if(amount.compareTo(new BigDecimal(0)) <= 0){
            throw new ValidationException("Transfer amount must be greater than $0.");
        }
        if(toAccountNumber == null || toAccountNumber.isEmpty()){
            throw new ValidationException("Invalid destination account number.");
        }
        
        BigDecimal scaleCheck = amount.stripTrailingZeros();

        if(scaleCheck.scale() > 2){
            throw new ValidationException("Amount can have at most 2 decimal places.");
        }
        
        BankAccounts fromAccount = accountDAO.findByBankAccountId(fromAccountId);

        if(fromAccount == null || fromAccount.getCustomerId() != session.getUserId() || fromAccount.getStatus() != AccountStatus.ACTIVE){
            throw new ValidationException("Could not find source account.");
        }

        String cleanedAccountNumber = toAccountNumber.trim();
        BankAccounts toAccount = accountDAO.findByBankAccountNumber(cleanedAccountNumber);

        if(toAccount == null || toAccount.getStatus() != AccountStatus.ACTIVE){
            throw new ValidationException("Could not find destination account.");
        }

        if(toAccount.getAccountId() == fromAccount.getAccountId()){
            throw new ValidationException("Cannot transfer from the same account.");
        }

        BigDecimal fromNewBal = fromAccount.getBalance().subtract(amount);
        BigDecimal toNewBal = toAccount.getBalance().add(amount);

        if(fromNewBal.compareTo(new BigDecimal(0)) < 0){
            throw new ValidationException("Insufficient funds in the source account.");
        }

        if(toNewBal.compareTo(MAX_BALANCE) > 0){
            throw new ValidationException("Destination account cannot receive transfer.");
        }
        
        Transactions t = new Transactions();
        t.setFromAccountId(fromAccountId);
        t.setToAccountId(toAccount.getAccountId());
        t.setInitiatedByEmployeeId(0);
        t.setTransactionType(TransactionType.TRANSFER);
        t.setAmount(amount);
        t.setDescription("Transfer");

        try(Connection conn = connectionProvider.getConnection()){
            conn.setAutoCommit(false);

            boolean isSuccessful = accountDAO.updateBalance(conn, fromAccountId, fromNewBal);
            if(!isSuccessful){
                conn.rollback();
                throw new IllegalStateException("Transfer failed, no money moved.");
            }

            isSuccessful = accountDAO.updateBalance(conn, toAccount.getAccountId(), toNewBal);
            if(!isSuccessful){
                conn.rollback();
                throw new IllegalStateException("Transfer failed, no money moved.");
            }

            isSuccessful = transactionDAO.insertIntoTransactions(conn, t);
            if(!isSuccessful){
                conn.rollback();
                throw new IllegalStateException("Transfer failed, no money moved.");
            }

            conn.commit();
        } catch(SQLException e){
            throw new IllegalStateException("Could not complete transfer.");
        }
    
    }

    public List<Transactions> getCustomerTransactions(Session session) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("Must be signed in to view transactions.");
        }
        if(!session.isCustomer()){
            throw new UnauthorizedException("Only customers can view transactions this way.");
        }

        List<Transactions> transactionList = transactionDAO.findByCustomerId(session.getUserId());

        if(transactionList == null || transactionList.isEmpty()){
            throw new ValidationException("Unable to find transactions.");
        }

        return transactionList;
    }

    public List<Transactions> getTransactionsForCustomer(Session session, int userId) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("Must be signed in to view transactions.");
        }
        if(!session.isEmployee()){
            throw new UnauthorizedException("Only customers can view transactions this way.");
        }

        List<Transactions> transactionList = transactionDAO.findByCustomerId(userId);

        if(transactionList == null || transactionList.isEmpty()){
            throw new ValidationException("Unable to find transactions.");
        }

        try{
            activityLogService.createEmployeeLog(session, "GET_TRANSACTIONS", null, userId, null);
        } catch(Exception e ){
            throw new IllegalStateException(
                    "Transactions received, but its activity "
                            + "log could not be saved.",
                    e
            );
        }
        return transactionList;
    }

    public void wireTransfer(Session session, String fromAccountNumber, String toAccountNumber, BigDecimal amount) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("Must be signed in to complete a wire transfer.");
        }
        if(!session.isEmployee()){
            throw new UnauthorizedException("Only employees can initiate wire transfers.");
        }
        if(amount == null){
            throw new ValidationException("Amount is required.");
        }
        if(amount.compareTo(new BigDecimal(0)) <= 0){
            throw new ValidationException("Transfer amount must be greater than $0.");
        }
        if(toAccountNumber == null){
            throw new ValidationException("Invalid destination account number.");
        }
        
        BigDecimal scaleCheck = amount.stripTrailingZeros();

        if(scaleCheck.scale() > 2){
            throw new ValidationException("Amount can have at most 2 decimal places.");
        }

        if(fromAccountNumber == null || fromAccountNumber.isBlank()){
            throw new ValidationException("Invalid source account number.");
        }
        if(toAccountNumber == null || toAccountNumber.isBlank()){
            throw new ValidationException("Invalid destination account number");
        }

        String cleanFromAccountNumber = fromAccountNumber.trim();
        String cleanToAccountNumber = toAccountNumber.trim();
        
        BankAccounts sourceAccount = accountDAO.findByBankAccountNumber(cleanFromAccountNumber);
        BankAccounts destinationAccount = accountDAO.findByBankAccountNumber(cleanToAccountNumber);

        if(sourceAccount == null || sourceAccount.getStatus() != AccountStatus.ACTIVE){
            throw new ValidationException("Unable to find source bank account.");
        }
        if(destinationAccount == null || destinationAccount.getStatus() != AccountStatus.ACTIVE){
            throw new ValidationException("Unable to find destination bank account.");
        }
        if(destinationAccount.getAccountId() == sourceAccount.getAccountId()){
            throw new ValidationException("Cannot transfer to the same account.");
        }

        BigDecimal newSourceBal = sourceAccount.getBalance().subtract(amount);
        BigDecimal newDestinationBal = destinationAccount.getBalance().add(amount);

        if(newSourceBal.compareTo(new BigDecimal(0)) < 0){
            throw new ValidationException("Transfer amount is greater than current balance.");
        }
        if(newDestinationBal.compareTo(MAX_BALANCE) > 0){
            throw new ValidationException("Max balance exceeded by transfer amount.");
        }

        Transactions t = new Transactions();
        t.setFromAccountId(sourceAccount.getAccountId());
        t.setToAccountId(destinationAccount.getAccountId());
        t.setInitiatedByEmployeeId(session.getUserId());
        t.setTransactionType(TransactionType.WIRE_TRANSFER);
        t.setAmount(amount);
        t.setDescription("Wire transfer");

        try(Connection conn = connectionProvider.getConnection()){
            conn.setAutoCommit(false);

            boolean isSuccessful = accountDAO.updateBalance(conn,sourceAccount.getAccountId(), newSourceBal);
            if(!isSuccessful){
                conn.rollback();
                throw new IllegalStateException("Transfer failed, no money moved.");
            }

            isSuccessful = accountDAO.updateBalance(conn,destinationAccount.getAccountId(), newDestinationBal);
            if(!isSuccessful){
                conn.rollback();
                throw new IllegalStateException("Transfer failed, no money moved.");
            }

            isSuccessful = transactionDAO.insertIntoTransactions(conn, t);
            if(!isSuccessful){
                conn.rollback();
                throw new IllegalStateException("Transfer failed, no money moved.");
            }

            conn.commit();
        } catch(SQLException e){
            throw new IllegalStateException("Transfer failed.");
        }

        ActivityLogEntries sourceLog = new ActivityLogEntries();
        sourceLog.setEmployeeId(session.getUserId());
        sourceLog.setActionType("WIRE_TRANSFER");
        sourceLog.setAccountId(sourceAccount.getAccountId());
        sourceLog.setCustomerId(sourceAccount.getCustomerId());
        sourceLog.setDetails("Wire transfer between accounts "+cleanFromAccountNumber+" and "+cleanToAccountNumber);
        ActivityLogEntries destinationLog = new ActivityLogEntries();
        destinationLog.setEmployeeId(session.getUserId());
        destinationLog.setActionType("WIRE_TRANSFER");
        destinationLog.setAccountId(destinationAccount.getAccountId());
        destinationLog.setCustomerId(destinationAccount.getCustomerId());
        destinationLog.setDetails("Wire transfer between accounts "+cleanFromAccountNumber+" and "+cleanToAccountNumber);

        try {
            activityLogService.createEmployeeLog(
                session, 
                "WIRE_TRANSFER", 
                sourceAccount.getAccountId(), 
                sourceAccount.getCustomerId(),
                "Wire transfer between accounts "+cleanFromAccountNumber+" and "+cleanToAccountNumber
                );

        } catch (Exception e) {
            throw new IllegalStateException(
                    "The transaction was successful, but its activity "
                            + "log could not be saved.",
                    e
            );
        }

        try {
            activityLogService.createEmployeeLog(
                session, 
                "WIRE_TRANSFER", 
                destinationAccount.getAccountId(), 
                destinationAccount.getCustomerId(),
                "Wire transfer between accounts "+cleanFromAccountNumber+" and "+cleanToAccountNumber
                );
                
        } catch (Exception e) {
            throw new IllegalStateException(
                    "The transaction was successful, but its activity "
                            + "log could not be saved.",
                    e
            );
        }

    }
    //retrieves a customer's transaction history
    public List<Transactions> getCustomerTransactionHistory(Session session)
            throws UnauthorizedException, ValidationException {
        if (session == null) {
            throw new UnauthorizedException("Must be signed in to view transaction history.");
        }
        if (!session.isCustomer()) {
            throw new UnauthorizedException("Only customers can view transaction history.");
        }
        return transactionDAO.findByCustomerId(session.getUserId());
    }
    

}
