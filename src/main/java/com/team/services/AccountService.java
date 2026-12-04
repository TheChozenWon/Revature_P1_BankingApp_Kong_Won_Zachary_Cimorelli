package com.team.services;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

import com.team.applicationModels.BankAccounts;
import com.team.applicationModels.BankAccounts.AccountStatus;
import com.team.applicationModels.BankAccounts.AccountType;
import com.team.dao.BankAccountDAO;
import com.team.dao.CustomerDAO;
import com.team.exceptions.UnauthorizedException;
import com.team.exceptions.ValidationException;

public class AccountService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final BankAccountDAO accountDAO;
    private final CustomerDAO customerDAO;
    private final ActivityLogService activityLogService;

    public AccountService(BankAccountDAO accountDAO, CustomerDAO customerDAO, ActivityLogService activityLogService){
        this.accountDAO = accountDAO;
        this.customerDAO = customerDAO;
        this.activityLogService = activityLogService;
    }

    //Allows customers to create accounts.
    public void createAccount(Session session, AccountType type) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("You must be logged in.");
        }
        if(!session.isCustomer()){
            throw new UnauthorizedException("Only customers can open accounts.");
        }
        if(type == null){
            throw new ValidationException("Account type is required.");
        }

        int customerId = session.getUserId();
        if(customerDAO.findCustomerById(customerId) == null){
            throw new ValidationException("Customer not found.");
        }

        BankAccounts account = new BankAccounts();
        account.setCustomerId(customerId);
        account.setAccountNumber(generateUniqueAccountNumber());
        account.setAccountType(type);

        if(!accountDAO.insertIntoBankAccounts(account)){
            throw new IllegalStateException("Could not create the account.");
        }
    }

    //Allows customers to find their accounts.
    public List<BankAccounts> getCustomerAccounts(Session session) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("You must be logged in.");
        }
        if(!session.isCustomer()){
            throw new UnauthorizedException("Only customers can view their accounts this way.");
        }

        int customerId = session.getUserId();
        List<BankAccounts> accounts = accountDAO.findByCustomerId(customerId);

        if(accounts == null){
            throw new IllegalStateException("Error finding accounts.");
        }
        if(accounts.isEmpty()){
            throw new ValidationException("No accounts found for this customer.");
        }

        return accounts;
    }

    //Allows employees to find accounts for a customer.
    public List<BankAccounts> getAccountsForCustomer(Session session, int customerId) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("You must be logged in.");
        }
        if(!session.isEmployee()){
            throw new UnauthorizedException("Only employees can view another customer's accounts.");
        }

        if(customerDAO.findCustomerById(customerId) == null){
            throw new ValidationException("Customer not found.");
        }

        List<BankAccounts> accounts = accountDAO.findByCustomerId(customerId);

        if(accounts == null){
            throw new IllegalStateException("Error finding accounts.");
        }
        if(accounts.isEmpty()){
            throw new ValidationException("No accounts found for this customer.");
        }

        try {
            activityLogService.createEmployeeLog(
                    session,
                    "VIEW_CUSTOMER_ACCOUNTS",
                    null,
                    customerId,
                    "Employee viewed customers accounts"
            );
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Accounts received, but its activity "
                            + "log could not be saved.",
                    e
            );
        }

        return accounts;
    }

    //Allows customers to access one account
    public BankAccounts getCustomerAccount(Session session, int accountId) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("You must be logged in.");
        }
        if(!session.isCustomer()){
            throw new UnauthorizedException("Only customers can view their accounts this way.");
        }

        int customerId = session.getUserId();

        BankAccounts account = accountDAO.findByBankAccountId(accountId);

        if(account == null || account.getCustomerId() != customerId){
            throw new ValidationException("Account not found.");
        }
        
        return account;
    }

    //Allows employee to access one customer account
    public BankAccounts getAccountForCustomer(Session session, int accountId) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("You must be logged in.");
        }
        if(!session.isEmployee()){
            throw new UnauthorizedException("Only employees can view another customers accounts.");
        }

        BankAccounts account = accountDAO.findByBankAccountId(accountId);

        if(account == null){
            throw new ValidationException("Account not found.");
        }
        
        return account;
    }

    //Allows employee to access an account by account number
    public BankAccounts getAccountByAccountNumber(Session session, String accountNumber) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("You must be logged in.");
        }
        if(!session.isEmployee()){
            throw new UnauthorizedException("Only employees can view other customers accounts.");
        }
        if(accountNumber == null || accountNumber.isBlank()){
            throw new ValidationException("Account number is required.");
        }

        String cleanNumber = accountNumber.trim();
        BankAccounts account = accountDAO.findByBankAccountNumber(cleanNumber);

        if(account == null){
            throw new ValidationException("Account not found.");
        }

        return account;
    }

    //Allows employees to freeze an account
    public void freezeAccount(Session session, int accountId) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("You must be logged in.");
        }
        if(!session.isEmployee()){
            throw new UnauthorizedException("Only employees can freeze accounts.");
        }

        BankAccounts account = accountDAO.findByBankAccountId(accountId);

        if(account == null){
            throw new ValidationException("Account not found.");
        }
        if(account.getStatus() == AccountStatus.FROZEN){
            throw new ValidationException("Account already frozen.");
        }
        if(account.getStatus() == AccountStatus.CLOSED){
            throw new ValidationException("Closed accounts cannot be frozen.");
        }

        boolean isSuccessful = accountDAO.updateStatus(accountId, AccountStatus.FROZEN);

        if(!isSuccessful){
            throw new IllegalStateException("Could not freeze account.");
        }
        //after account successfully frozen in PostgreSQL, record the action in MongoDB.
        try {
            activityLogService.createEmployeeLog(
                    session,
                    "ACCOUNT_FROZEN",
                    accountId,
                    account.getCustomerId(),
                    "Employee froze account " + accountId
            );
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Account was frozen successfully, but its activity log "
                            + "could not be saved. Do not retry the freeze; "
                            + "the account is already frozen.",
                    e
            );
        }
    }

    //Allows employees to unfreeze an account
    public void unfreezeAccount(Session session, int accountId) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("You must be logged in.");
        }
        if(!session.isEmployee()){
            throw new UnauthorizedException("Only employees can unfreeze accounts.");
        }

        BankAccounts account = accountDAO.findByBankAccountId(accountId);

        if(account == null){
            throw new ValidationException("Account not found.");
        }
        if(account.getStatus() == AccountStatus.ACTIVE){
            throw new ValidationException("Account is not frozen.");
        }
        if(account.getStatus() == AccountStatus.CLOSED){
            throw new ValidationException("Closed accounts cannot be unfrozen.");
        }

        boolean isSuccessful = accountDAO.updateStatus(accountId, AccountStatus.ACTIVE);

        if(!isSuccessful){
            throw new IllegalStateException("Could not unfreeze account.");
        }
        try {
            activityLogService.createEmployeeLog(
                    session,
                    "ACCOUNT_UNFROZEN",
                    accountId,
                    account.getCustomerId(),
                    "Employee unfroze account " + accountId
            );
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Account was unfrozen successfully, but its activity log "
                            + "could not be saved. Do not retry the unfreeze; "
                            + "the account is already active.",
                    e
            );
        }
    }

    //Allows customer to close an account
    public void closeAccount(Session session, int accountId) throws UnauthorizedException, ValidationException{
        if(session == null){
            throw new UnauthorizedException("You must be logged in.");
        }
        if(!session.isCustomer()){
            throw new UnauthorizedException("Only customers can close their accounts.");
        }

        BankAccounts account = accountDAO.findByBankAccountId(accountId);

        if(account == null || account.getCustomerId() != session.getUserId()){
            throw new ValidationException("Account not found.");
        }
        if(account.getStatus() == AccountStatus.FROZEN){
            throw new ValidationException("Frozen accounts cannot be closed.");
        }
        if(account.getStatus() == AccountStatus.CLOSED){
            throw new ValidationException("Cannot close an account that has already been closed.");
        }

        BigDecimal accountBal = account.getBalance();
        if(accountBal.compareTo(new BigDecimal(0)) > 0){
            throw new ValidationException("You cannot close an account with a balance greater than $0.");
        }

        boolean isSuccessful = accountDAO.updateStatus(accountId, AccountStatus.CLOSED);

        if(!isSuccessful){
            throw new IllegalStateException("Could not close account.");
        }
    }


    //Helper method to generate account #'s
    private String generateAccountNumber(){
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < 10; i++){
            sb.append(RANDOM.nextInt(10));
        }

        return sb.toString();
    }

    //Generates unique account numbers, calls db to ensure uniqueness.
    private String generateUniqueAccountNumber(){
        for(int attempt = 0; attempt < 10; attempt++){
            String candidate = generateAccountNumber();
            if(accountDAO.findByBankAccountNumber(candidate)==null){
                return candidate;
            }
        }
        throw new IllegalStateException("Couldn't generate account number");
    }

}
