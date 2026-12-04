package com.team.services;
import java.util.List;
import com.team.applicationModels.Employees;
import com.team.applicationModels.Customers;
import com.team.applicationModels.BankAccounts;
import com.team.applicationModels.AccountNotes;
import com.team.applicationModels.ActivityLogEntries;
import com.team.dao.CustomerDAO;
import com.team.dao.EmployeeDAO;
import com.team.exceptions.UnauthorizedException;
import com.team.exceptions.ValidationException;
import com.team.services.Session.Role;

public class EmployeeService {
    private final CustomerDAO customerDAO;
    private final AccountService accountService;
    private final AccountNotesService accountNotesService;
    private final ActivityLogService activityLogService;
    private final EmployeeDAO employeeDAO;
    private final PasswordHasher pwHasher;

    public EmployeeService(
            CustomerDAO customerDAO,
            AccountService accountService,
            AccountNotesService accountNotesService,
            ActivityLogService activityLogService,
            EmployeeDAO employeeDAO,
            PasswordHasher pwHasher) {
        if (customerDAO == null || accountService == null
                || accountNotesService == null
                || activityLogService == null
                || employeeDAO == null
                || pwHasher == null) {
            throw new IllegalArgumentException(
                    "EmployeeService dependencies cannot be null.");
        }
        this.customerDAO = customerDAO;
        this.accountService = accountService;
        this.accountNotesService = accountNotesService;
        this.activityLogService = activityLogService;
        this.employeeDAO = employeeDAO;
        this.pwHasher = pwHasher;
    }

    //authenticates an employee and creates an employee session
    public Session login(String email, String password)
            throws ValidationException {
        if (email == null || email.isEmpty()) {
            throw new ValidationException(
                    "Invalid email address or password.");
        }
        String cleanEmail = email.trim().toLowerCase();
        if (password == null || password.isEmpty()) {
            throw new ValidationException(
                    "Invalid email address or password.");
        }
        Employees employee =
                employeeDAO.findEmployeeByEmail(cleanEmail);
        if (employee == null) {
            throw new ValidationException(
                    "Invalid email address or password.");
        }
        //removed password hash for testing
        if (!employee.getPasswordHash().equals(password)) {
            throw new ValidationException(
                    "Invalid email address or password.");
        }
        return new Session(Role.EMPLOYEE, employee.getEmployeeId());
    }

    //finds a customer by ID. Employees access only
    public Customers findCustomerById(
            Session session, int customerId) throws UnauthorizedException, ValidationException {

        requireEmployee(session);

        if (customerId <= 0) {
            throw new ValidationException("Invalid customer ID.");
        }
        Customers customer = customerDAO.findCustomerById(customerId);

        if (customer == null) {
            throw new ValidationException("Customer not found.");
        }
        return removePasswordHash(customer);
    }

    //finds a customer by email. Employees access only
    public Customers findCustomerByEmail(Session session, String email) throws UnauthorizedException, ValidationException {
        requireEmployee(session);

        if (email == null || email.isBlank()) {
            throw new ValidationException("Email is required.");
        }
        Customers customer =
                customerDAO.findCustomerByEmail(email.trim().toLowerCase()); //emails in db are case insensitive

        if (customer == null) {
            throw new ValidationException("Customer not found.");
        }
        return removePasswordHash(customer);
    }

    //retrieves all accounts belonging to a customer
    public List<BankAccounts> getCustomerAccounts(Session session, int customerId) throws UnauthorizedException, ValidationException {
        requireEmployee(session);
        return accountService.getAccountsForCustomer(
                session, customerId);
    }

    //retrieves one account by its ID
    public BankAccounts getCustomerAccount(Session session, int accountId) throws UnauthorizedException, ValidationException {
        requireEmployee(session);
        return accountService.getAccountForCustomer(
                session, accountId);
    }

    //retrieves an account using its account number
    public BankAccounts getAccountByAccountNumber(Session session, String accountNumber) throws UnauthorizedException, ValidationException {
        requireEmployee(session);
        return accountService.getAccountByAccountNumber(
                session, accountNumber);
    }

    //freezes a customer's account
    public void freezeCustomerAccount(Session session, int accountId) throws UnauthorizedException, ValidationException {
        requireEmployee(session);
        accountService.freezeAccount(session, accountId);
    }

    //unfreezes a customer's account
    public void unfreezeCustomerAccount(Session session, int accountId) throws UnauthorizedException, ValidationException {
        requireEmployee(session);
        accountService.unfreezeAccount(session, accountId);
    }

    //creates an account note
    public AccountNotes createAccountNote(
            Session session,
            int accountId,
            Integer transactionId,
            String noteText,
            List<String> tags)
            throws UnauthorizedException, ValidationException {

        requireEmployee(session);

        //verify the account exists before creating a note
        BankAccounts account =
                accountService.getAccountForCustomer(session, accountId);

        AccountNotes note = accountNotesService.createNote(
                session,
                account.getAccountId(),
                transactionId,
                noteText,
                tags);

        //record the employee's note creation in MongoDB activity logs
        try {
            activityLogService.createEmployeeLog(
                    session,
                    "ACCOUNT_NOTE_CREATED",
                    accountId,
                    account.getCustomerId(),
                    "Employee created an account note."
            );
        } catch (Exception e) {
            throw new IllegalStateException(
                    "The account note was created, but its activity "
                            + "log could not be saved.",
                    e
            );
        }
        return note;
    }

    //retrieves notes associated with an account
    public List<AccountNotes> getAccountNotes(Session session, int accountId) throws UnauthorizedException, ValidationException {
        requireEmployee(session);

        //verify the account exists
        accountService.getAccountForCustomer(session, accountId);
        return accountNotesService.findNotesByAccountId(
                session, accountId);
    }
    //searches account notes by one specific tag
    public List<AccountNotes> searchNotesByTag(
            Session session, String tag)
            throws UnauthorizedException, ValidationException {

        requireEmployee(session);

        return accountNotesService.findNotesByTag(session, tag);
    }

    //searches notes containing any of the supplied tags
    public List<AccountNotes> searchNotesByAnyTags(
            Session session, List<String> tags)
            throws UnauthorizedException, ValidationException {

        requireEmployee(session);

        return accountNotesService.findNotesByAnyTags(session, tags);
    }

    //searches notes containing all the supplied tags
    public List<AccountNotes> searchNotesByAllTags(
            Session session, List<String> tags)
            throws UnauthorizedException, ValidationException {

        requireEmployee(session);

        return accountNotesService.findNotesByAllTags(session, tags);
    }

    //retrieves all existing note tags
    public List<String> getExistingNoteTags(Session session)
            throws UnauthorizedException {

        requireEmployee(session);

        return accountNotesService.findDistinctTags(session);
    }

    //retrieves activity logs associated with an account
    public List<ActivityLogEntries> getAccountActivityLogs(Session session, int accountId) throws UnauthorizedException, ValidationException {
        requireEmployee(session);

        //verify the account exists
        accountService.getAccountForCustomer(session, accountId);
        return activityLogService.findLogsByAccountId(
                session, accountId);
    }

    //prevents password hashes from being returned to callers
    private Customers removePasswordHash(Customers customer) {
        Customers safeCustomer = new Customers();

        safeCustomer.setCustomerId(customer.getCustomerId());
        safeCustomer.setFirstName(customer.getFirstName());
        safeCustomer.setLastName(customer.getLastName());
        safeCustomer.setEmail(customer.getEmail());
        safeCustomer.setPasswordHash(null);
        safeCustomer.setPhoneNumber(customer.getPhoneNumber());
        safeCustomer.setAddress(customer.getAddress());
        safeCustomer.setCreatedAt(customer.getCreatedAt());

        return safeCustomer;
    }

    //shared employee permission check
    private void requireEmployee(Session session)
            throws UnauthorizedException {

        if (session == null) {
            throw new UnauthorizedException(
                    "You must be logged in.");
        }
        if (!session.isEmployee()) {
            throw new UnauthorizedException(
                    "Only employees can perform this operation.");
        }
    }
}
