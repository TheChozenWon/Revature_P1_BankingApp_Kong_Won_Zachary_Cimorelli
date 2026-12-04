package com.team.services;
import com.team.applicationModels.Employees;
import com.team.applicationModels.Customers;
import com.team.applicationModels.BankAccounts;
import com.team.applicationModels.AccountNotes;
import com.team.applicationModels.ActivityLogEntries;
import com.team.dao.CustomerDAO;
import com.team.dao.EmployeeDAO;
import com.team.exceptions.UnauthorizedException;
import com.team.exceptions.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    private CustomerDAO customerDAO;

    @Mock
    private AccountService accountService;

    @Mock
    private AccountNotesService accountNotesService;

    @Mock
    private ActivityLogService activityLogService;

    @Mock
    private EmployeeDAO employeeDAO;

    @Mock
    private PasswordHasher pwHasher;
    private EmployeeService employeeService;
    private Session employeeSession;
    private Session customerSession;

    @BeforeEach
    void setUp() {

        employeeService = new EmployeeService(
                customerDAO,
                accountService,
                accountNotesService,
                activityLogService,
                employeeDAO,
                pwHasher
        );

        employeeSession = new Session(Session.Role.EMPLOYEE, 99);
        customerSession = new Session(Session.Role.CUSTOMER, 10);
    }


    //tests for login
    @Test
    @DisplayName("Successfully logs in an employee")
    void login_success() throws Exception{

        Employees employee = new Employees();

        employee.setEmployeeId(99);
        employee.setEmail("employee@gmail.com");
        employee.setPasswordHash("password123");

        when(employeeDAO.findEmployeeByEmail("employee@gmail.com"))
                .thenReturn(employee);

        Session session = employeeService.login(
                "employee@gmail.com",
                "password123"
        );

        assertNotNull(session);
        assertEquals(Session.Role.EMPLOYEE, session.getRole());
        assertEquals(99, session.getUserId());
        assertTrue(session.isEmployee());
    }

    @Test
    @DisplayName("Normalizes employee email during login")
    void login_normalizesEmail() throws Exception{

        Employees employee = new Employees();

        employee.setEmployeeId(99);
        employee.setEmail("employee@gmail.com");
        employee.setPasswordHash("password123");

        when(employeeDAO.findEmployeeByEmail("employee@gmail.com"))
                .thenReturn(employee);

        Session session = employeeService.login(
                " EMPLOYEE@GMAIL.COM ",
                "password123"
        );

        assertNotNull(session);

        verify(employeeDAO).findEmployeeByEmail("employee@gmail.com");
    }

    @Test
    @DisplayName("Rejects login when employee does not exist")
    void login_employeeNotFound_throwsValidationException() {

        when(employeeDAO.findEmployeeByEmail("unknown@gmail.com"))
                .thenReturn(null);

        assertThrows(ValidationException.class, () ->
                employeeService.login(
                        "unknown@gmail.com",
                        "password123"
                )
        );
    }

    @Test
    @DisplayName("Rejects login when password is incorrect")
    void login_wrongPassword_throwsValidationException() {

        Employees employee = new Employees();

        employee.setEmployeeId(99);
        employee.setPasswordHash("correctpassword");

        when(employeeDAO.findEmployeeByEmail("employee@gmail.com"))
                .thenReturn(employee);

        assertThrows(ValidationException.class, () ->
                employeeService.login(
                        "employee@gmail.com",
                        "wrongpassword"
                )
        );
    }

    @Test
    @DisplayName("Rejects login when email is empty")
    void login_emptyEmail_throwsValidationException() {

        assertThrows(ValidationException.class, () ->
                employeeService.login("", "password123")
        );

        verifyNoInteractions(employeeDAO);
    }

    @Test
    @DisplayName("Rejects login when password is empty")
    void login_emptyPassword_throwsValidationException() {

        assertThrows(ValidationException.class, () ->
                employeeService.login(
                        "employee@gmail.com",
                        ""
                )
        );

        verifyNoInteractions(employeeDAO);
    }


    //tests for finding customer
    @Test
    @DisplayName("Successfully finds customer by ID")
    void findCustomerById_success() throws Exception{

        Customers customer = new Customers();

        customer.setCustomerId(10);
        customer.setFirstName("John");
        customer.setLastName("Smith");
        customer.setEmail("john@gmail.com");
        customer.setPasswordHash("secret-hash");

        when(customerDAO.findCustomerById(10))
                .thenReturn(customer);

        Customers result = employeeService.findCustomerById(
                employeeSession,
                10
        );

        assertNotNull(result);
        assertEquals(10, result.getCustomerId());
        assertEquals("John", result.getFirstName());

        //password hash must never be exposed
        assertNull(result.getPasswordHash());
    }

    @Test
    @DisplayName("Rejects customer lookup when customer does not exist")
    void findCustomerById_notFound_throwsValidationException() {

        when(customerDAO.findCustomerById(10))
                .thenReturn(null);

        assertThrows(ValidationException.class, () ->
                employeeService.findCustomerById(
                        employeeSession,
                        10
                )
        );
    }

    @Test
    @DisplayName("Rejects customer lookup with invalid ID")
    void findCustomerById_invalidId_throwsValidationException() {

        assertThrows(ValidationException.class, () ->
                employeeService.findCustomerById(
                        employeeSession,
                        0
                )
        );

        verifyNoInteractions(customerDAO);
    }

    @Test
    @DisplayName("Rejects customer access for customer session")
    void findCustomerById_customerSession_throwsUnauthorizedException() {

        assertThrows(UnauthorizedException.class, () ->
                employeeService.findCustomerById(
                        customerSession,
                        10
                )
        );

        verifyNoInteractions(customerDAO);
    }

    @Test
    @DisplayName("Rejects customer access when session is null")
    void findCustomerById_nullSession_throwsUnauthorizedException() {

        assertThrows(UnauthorizedException.class, () ->
                employeeService.findCustomerById(
                        null,
                        10
                )
        );

        verifyNoInteractions(customerDAO);
    }

    @Test
    @DisplayName("Successfully finds customer by normalized email")
    void findCustomerByEmail_success() throws Exception{

        Customers customer = new Customers();

        customer.setCustomerId(10);
        customer.setEmail("john@gmail.com");
        customer.setPasswordHash("secret-hash");

        when(customerDAO.findCustomerByEmail("john@gmail.com"))
                .thenReturn(customer);

        Customers result = employeeService.findCustomerByEmail(
                employeeSession,
                " JOHN@GMAIL.COM "
        );

        assertNotNull(result);
        assertEquals("john@gmail.com", result.getEmail());
        assertNull(result.getPasswordHash());

        verify(customerDAO).findCustomerByEmail("john@gmail.com");
    }


    //account operation tests
    @Test
    @DisplayName("Successfully retrieves customer accounts")
    void getCustomerAccounts_success() throws Exception{

        List<BankAccounts> accounts = List.of(
                mock(BankAccounts.class)
        );

        when(accountService.getAccountsForCustomer(
                employeeSession, 10
        )).thenReturn(accounts);

        List<BankAccounts> result =
                employeeService.getCustomerAccounts(
                        employeeSession,
                        10
                );

        assertEquals(accounts, result);

        verify(accountService).getAccountsForCustomer(
                employeeSession, 10
        );
    }

    @Test
    @DisplayName("Successfully freezes customer account")
    void freezeCustomerAccount_success() throws Exception{

        employeeService.freezeCustomerAccount(
                employeeSession,
                1001
        );

        verify(accountService).freezeAccount(
                employeeSession,
                1001
        );
    }

    @Test
    @DisplayName("Successfully unfreezes customer account")
    void unfreezeCustomerAccount_success() throws Exception{

        employeeService.unfreezeCustomerAccount(
                employeeSession,
                1001
        );

        verify(accountService).unfreezeAccount(
                employeeSession,
                1001
        );
    }

    @Test
    @DisplayName("Rejects account freezing by customer")
    void freezeCustomerAccount_customerSession_throwsUnauthorizedException() {

        assertThrows(UnauthorizedException.class, () ->
                employeeService.freezeCustomerAccount(
                        customerSession,
                        1001
                )
        );

        verifyNoInteractions(accountService);
    }


    //tests for account notes
    @Test
    @DisplayName("Successfully creates account note and activity log")
    void createAccountNote_success() throws Exception{

        BankAccounts account = new BankAccounts();

        account.setAccountId(1001);
        account.setCustomerId(10);

        AccountNotes note = new AccountNotes();

        when(accountService.getAccountForCustomer(
                employeeSession, 1001
        )).thenReturn(account);

        when(accountNotesService.createNote(
                employeeSession,
                1001,
                null,
                "Customer requested assistance.",
                List.of("customer-request")
        )).thenReturn(note);

        when(activityLogService.createEmployeeLog(
                employeeSession,
                "ACCOUNT_NOTE_CREATED",
                1001,
                10,
                "Employee created an account note."
        )).thenReturn(mock(ActivityLogEntries.class));

        AccountNotes result = employeeService.createAccountNote(
                employeeSession,
                1001,
                null,
                "Customer requested assistance.",
                List.of("customer-request")
        );

        assertNotNull(result);

        verify(accountNotesService).createNote(
                employeeSession,
                1001,
                null,
                "Customer requested assistance.",
                List.of("customer-request")
        );

        verify(activityLogService).createEmployeeLog(
                employeeSession,
                "ACCOUNT_NOTE_CREATED",
                1001,
                10,
                "Employee created an account note."
        );
    }

    @Test
    @DisplayName("Throws exception when activity log fails after note creation")
    void createAccountNote_activityLogFails_throwsIllegalStateException() throws Exception{

        BankAccounts account = new BankAccounts();

        account.setAccountId(1001);
        account.setCustomerId(10);

        AccountNotes note = new AccountNotes();

        when(accountService.getAccountForCustomer(
                employeeSession, 1001
        )).thenReturn(account);

        when(accountNotesService.createNote(
                employeeSession,
                1001,
                null,
                "Customer requested assistance.",
                List.of("customer-request")
        )).thenReturn(note);

        when(activityLogService.createEmployeeLog(
                employeeSession,
                "ACCOUNT_NOTE_CREATED",
                1001,
                10,
                "Employee created an account note."
        )).thenThrow(new RuntimeException("MongoDB unavailable"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> employeeService.createAccountNote(
                        employeeSession,
                        1001,
                        null,
                        "Customer requested assistance.",
                        List.of("customer-request")
                )
        );

        assertTrue(exception.getMessage().contains(
                "account note was created"
        ));

        //verifys the PostgreSQL-side note operation succeeded first
        verify(accountNotesService).createNote(
                employeeSession,
                1001,
                null,
                "Customer requested assistance.",
                List.of("customer-request")
        );

        //verifys MongoDB activity logging was attempted
        verify(activityLogService).createEmployeeLog(
                employeeSession,
                "ACCOUNT_NOTE_CREATED",
                1001,
                10,
                "Employee created an account note."
        );
    }

    @Test
    @DisplayName("Rejects account note creation by customer")
    void createAccountNote_customerSession_throwsUnauthorizedException() {

        assertThrows(UnauthorizedException.class, () ->
                employeeService.createAccountNote(
                        customerSession,
                        1001,
                        null,
                        "Test note",
                        List.of("test")
                )
        );

        verifyNoInteractions(
                accountService,
                accountNotesService,
                activityLogService
        );
    }


    //tests for note search
    @Test
    @DisplayName("Successfully searches notes by tag")
    void searchNotesByTag_success() throws Exception{

        List<AccountNotes> notes = List.of(
                mock(AccountNotes.class)
        );

        when(accountNotesService.findNotesByTag(
                employeeSession,
                "customer-request"
        )).thenReturn(notes);

        List<AccountNotes> result =
                employeeService.searchNotesByTag(
                        employeeSession,
                        "customer-request"
                );

        assertEquals(notes, result);

        verify(accountNotesService).findNotesByTag(
                employeeSession,
                "customer-request"
        );
    }

    @Test
    @DisplayName("Successfully searches notes containing any supplied tags")
    void searchNotesByAnyTags_success() throws Exception{

        List<String> tags = List.of(
                "customer-request",
                "complaint"
        );

        List<AccountNotes> notes = List.of(
                mock(AccountNotes.class)
        );

        when(accountNotesService.findNotesByAnyTags(
                employeeSession,
                tags
        )).thenReturn(notes);

        List<AccountNotes> result =
                employeeService.searchNotesByAnyTags(
                        employeeSession,
                        tags
                );

        assertEquals(notes, result);
    }

    @Test
    @DisplayName("Successfully searches notes containing all supplied tags")
    void searchNotesByAllTags_success() throws Exception{

        List<String> tags = List.of(
                "customer-request",
                "follow-up"
        );

        List<AccountNotes> notes = List.of(
                mock(AccountNotes.class)
        );

        when(accountNotesService.findNotesByAllTags(
                employeeSession,
                tags
        )).thenReturn(notes);

        List<AccountNotes> result =
                employeeService.searchNotesByAllTags(
                        employeeSession,
                        tags
                );

        assertEquals(notes, result);
    }

    @Test
    @DisplayName("Rejects note search by customer")
    void searchNotesByTag_customerSession_throwsUnauthorizedException() {

        assertThrows(UnauthorizedException.class, () ->
                employeeService.searchNotesByTag(
                        customerSession,
                        "customer-request"
                )
        );

        verifyNoInteractions(accountNotesService);
    }


    //tests for activity log
    @Test
    @DisplayName("Successfully retrieves account activity logs")
    void getAccountActivityLogs_success() throws Exception{

        BankAccounts account = new BankAccounts();

        account.setAccountId(1001);

        List<ActivityLogEntries> logs = List.of(
                mock(ActivityLogEntries.class)
        );

        when(accountService.getAccountForCustomer(
                employeeSession, 1001
        )).thenReturn(account);

        when(activityLogService.findLogsByAccountId(
                employeeSession, 1001
        )).thenReturn(logs);

        List<ActivityLogEntries> result =
                employeeService.getAccountActivityLogs(
                        employeeSession,
                        1001
                );

        assertEquals(logs, result);

        verify(activityLogService).findLogsByAccountId(
                employeeSession,
                1001
        );
    }

    @Test
    @DisplayName("Rejects activity log access by customer")
    void getAccountActivityLogs_customerSession_throwsUnauthorizedException() {

        assertThrows(UnauthorizedException.class, () ->
                employeeService.getAccountActivityLogs(
                        customerSession,
                        1001
                )
        );

        verifyNoInteractions(
                accountService,
                activityLogService
        );
    }
}
