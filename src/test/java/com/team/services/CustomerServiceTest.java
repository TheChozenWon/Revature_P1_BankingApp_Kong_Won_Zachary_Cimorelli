package com.team.services;
import com.team.applicationModels.Customers;
import com.team.dao.CustomerDAO;
import com.team.exceptions.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {

    @Mock
    private CustomerDAO customerDAO;

    @Mock
    private PasswordHasher pwHasher;

    @InjectMocks
    private CustomerService customerService;

    //tests for registration
    @Test
    @DisplayName("Successfully registers a customer")
    void register_success() throws Exception {

        when(customerDAO.findCustomerByEmail("test@gmail.com"))
                .thenReturn(null);

        when(pwHasher.hash("password123"))
                .thenReturn("hashed-password");

        when(customerDAO.insertIntoCustomers(any(Customers.class)))
                .thenReturn(true);

        ArgumentCaptor<Customers> captor =
                ArgumentCaptor.forClass(Customers.class);

        customerService.register(
                "John",
                "Smith",
                "TEST@gmail.com",
                "password123",
                "1234567890",
                "123 Main Street"
        );

        verify(customerDAO).insertIntoCustomers(captor.capture());

        Customers savedCustomer = captor.getValue();

        assertEquals("John", savedCustomer.getFirstName());
        assertEquals("Smith", savedCustomer.getLastName());
        assertEquals("test@gmail.com", savedCustomer.getEmail());
        assertEquals("hashed-password", savedCustomer.getPasswordHash());
        assertEquals("1234567890", savedCustomer.getPhoneNumber());
        assertEquals("123 Main Street", savedCustomer.getAddress());
    }

    @Test
    @DisplayName("Trims customer information and converts email to lowercase")
    void register_normalizesCustomerInformation() throws Exception {

        when(customerDAO.findCustomerByEmail("test@gmail.com"))
                .thenReturn(null);

        when(pwHasher.hash("password123"))
                .thenReturn("hashed-password");

        when(customerDAO.insertIntoCustomers(any(Customers.class)))
                .thenReturn(true);

        ArgumentCaptor<Customers> captor =
                ArgumentCaptor.forClass(Customers.class);

        customerService.register(
                " John ",
                " Smith ",
                " TEST@GMAIL.COM ",
                "password123",
                " 1234567890 ",
                " 123 Main Street "
        );

        verify(customerDAO).insertIntoCustomers(captor.capture());

        Customers savedCustomer = captor.getValue();

        assertEquals("John", savedCustomer.getFirstName());
        assertEquals("Smith", savedCustomer.getLastName());
        assertEquals("test@gmail.com", savedCustomer.getEmail());
        assertEquals("1234567890", savedCustomer.getPhoneNumber());
        assertEquals("123 Main Street", savedCustomer.getAddress());
    }

    @Test
    @DisplayName("Rejects registration when required fields are null")
    void register_nullFields_throwsValidationException() {

        assertThrows(ValidationException.class, () ->
                customerService.register(
                        null,
                        "Smith",
                        "test@gmail.com",
                        "password123",
                        "1234567890",
                        "123 Main Street"
                )
        );

        verifyNoInteractions(customerDAO, pwHasher);
    }

    @Test
    @DisplayName("Rejects registration when required fields are blank")
    void register_blankFields_throwsValidationException() {

        assertThrows(ValidationException.class, () ->
                customerService.register(
                        " ",
                        "Smith",
                        "test@gmail.com",
                        "password123",
                        "1234567890",
                        "123 Main Street"
                )
        );

        verifyNoInteractions(customerDAO, pwHasher);
    }

    @Test
    @DisplayName("Rejects password shorter than 8 characters")
    void register_shortPassword_throwsValidationException() {

        assertThrows(ValidationException.class, () ->
                customerService.register(
                        "John",
                        "Smith",
                        "test@gmail.com",
                        "short",
                        "1234567890",
                        "123 Main Street"
                )
        );

        verifyNoInteractions(customerDAO, pwHasher);
    }

    @Test
    @DisplayName("Rejects duplicate customer email")
    void register_duplicateEmail_throwsValidationException() {

        Customers existingCustomer = new Customers();

        when(customerDAO.findCustomerByEmail("test@gmail.com"))
                .thenReturn(existingCustomer);

        assertThrows(ValidationException.class, () ->
                customerService.register(
                        "John",
                        "Smith",
                        "TEST@gmail.com",
                        "password123",
                        "1234567890",
                        "123 Main Street"
                )
        );

        verify(customerDAO).findCustomerByEmail("test@gmail.com");
        verifyNoInteractions(pwHasher);
    }

    @Test
    @DisplayName("Throws exception when customer cannot be inserted")
    void register_insertFails_throwsIllegalStateException() {

        when(customerDAO.findCustomerByEmail("test@gmail.com"))
                .thenReturn(null);

        when(pwHasher.hash("password123"))
                .thenReturn("hashed-password");

        when(customerDAO.insertIntoCustomers(any(Customers.class)))
                .thenReturn(false);

        assertThrows(IllegalStateException.class, () ->
                customerService.register(
                        "John",
                        "Smith",
                        "test@gmail.com",
                        "password123",
                        "1234567890",
                        "123 Main Street"
                )
        );
    }

    //tests for login
    @Test
    @DisplayName("Successfully logs in a customer")
    void login_success() throws Exception {

        Customers customer = new Customers();

        customer.setCustomerId(10);
        customer.setEmail("test@gmail.com");
        customer.setPasswordHash("hashed-password");

        when(customerDAO.findCustomerByEmail("test@gmail.com"))
                .thenReturn(customer);

        when(pwHasher.matches("password123", "hashed-password"))
                .thenReturn(true);

        Session session = customerService.login(
                "test@gmail.com",
                "password123"
        );

        assertNotNull(session);
        assertEquals(Session.Role.CUSTOMER, session.getRole());
        assertEquals(10, session.getUserId());
        assertTrue(session.isCustomer());
    }

    @Test
    @DisplayName("Rejects login when customer does not exist")
    void login_customerNotFound_throwsValidationException() {

        when(customerDAO.findCustomerByEmail("unknown@gmail.com"))
                .thenReturn(null);

        assertThrows(ValidationException.class, () ->
                customerService.login(
                        "unknown@gmail.com",
                        "password123"
                )
        );

        verifyNoInteractions(pwHasher);
    }

    @Test
    @DisplayName("Rejects login when password is incorrect")
    void login_wrongPassword_throwsValidationException() {

        Customers customer = new Customers();

        customer.setCustomerId(10);
        customer.setEmail("test@gmail.com");
        customer.setPasswordHash("hashed-password");

        when(customerDAO.findCustomerByEmail("test@gmail.com"))
                .thenReturn(customer);

        when(pwHasher.matches("wrongpassword", "hashed-password"))
                .thenReturn(false);

        assertThrows(ValidationException.class, () ->
                customerService.login(
                        "test@gmail.com",
                        "wrongpassword"
                )
        );
    }

    @Test
    @DisplayName("Rejects login when email is empty")
    void login_emptyEmail_throwsValidationException() {

        assertThrows(ValidationException.class, () ->
                customerService.login("", "password123")
        );

        verifyNoInteractions(customerDAO, pwHasher);
    }

    @Test
    @DisplayName("Rejects login when password is empty")
    void login_emptyPassword_throwsValidationException() {

        assertThrows(ValidationException.class, () ->
                customerService.login("test@gmail.com", "")
        );

        verifyNoInteractions(customerDAO, pwHasher);
    }
}
