package com.team.console;
import com.team.services.CustomerService;
import com.team.services.Session;
import com.team.services.AccountService;
import com.team.services.TransactionService;
import com.team.services.EmployeeService;
import com.team.exceptions.ValidationException;

public class ConsoleApp {
    private final CustomerService customerService;
    private final ConsoleInput input;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final EmployeeService employeeService;
    private boolean running;
    private Session currentSession;

    public ConsoleApp(
            CustomerService customerService,
            AccountService accountService,
            TransactionService transactionService,
            EmployeeService employeeService) {

        if (customerService == null ||
                accountService == null ||
                transactionService == null ||
                employeeService == null) {
            throw new IllegalArgumentException(
                    "Services cannot be null."
            );
        }
        this.input = new ConsoleInput();
        this.customerService = customerService;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.employeeService = employeeService;
        this.running = true;
        this.currentSession = null;
    }

    public void start() {
        System.out.println("================================");
        System.out.println("       WELCOME TO THE BANK");
        System.out.println("================================");

        while (running) {
            displayMainMenu();
            int choice = input.readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    customerRegistration();
                    break;
                case 2:
                    customerLogin();
                    break;
                case 3:
                    employeeLogin();
                    break;
                case 4:
                    System.out.println("Thank you for using our bank!");
                    running = false;
                    break;
                default:
                    System.out.println(
                            "Invalid selection. Please choose 1-4."
                    );
            }
        }
    }
    private void displayMainMenu() {
        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("1. Customer Registration");
        System.out.println("2. Customer Login");
        System.out.println("3. Employee Login");
        System.out.println("4. Exit");
        System.out.println("===============================");
    }
    private void customerRegistration() {
        System.out.println("\n===== CUSTOMER REGISTRATION =====");
        String firstName = input.readLine("First name: ");
        String lastName = input.readLine("Last name: ");
        String email = input.readLine("Email: ");
        String password = input.readLine("Password: ");
        String phone = input.readLine("Phone number: ");
        String address = input.readLine("Address: ");
        try {
            customerService.register(
                    firstName,
                    lastName,
                    email,
                    password,
                    phone,
                    address
            );
            System.out.println(
                    "\nRegistration successful!"
            );
            System.out.println(
                    "You can now log in using your email and password."
            );
        } catch (ValidationException e) {
            System.out.println(
                    "\nRegistration failed: " + e.getMessage()
            );
        } catch (RuntimeException e) {
            System.out.println(
                    "\nAn unexpected error occurred during registration."
            );
        }
    }
    private void customerLogin() {
        System.out.println("\n===== CUSTOMER LOGIN =====");
        String email = input.readLine("Email: ");
        String password = input.readLine("Password: ");
        try {
            currentSession = customerService.login(
                    email,
                    password
            );
            System.out.println("\nLogin successful!");
            System.out.println(
                    "Welcome, Customer #" + currentSession.getUserId()
            );
            CustomerMenu customerMenu = new CustomerMenu(
                    currentSession,
                    accountService,
                    transactionService,
                    input
            );
            customerMenu.start();
            currentSession = null;
            System.out.println("You have been logged out.");
        } catch (ValidationException e) {
            System.out.println(
                    "\nLogin failed: " + e.getMessage()
            );
        }
    }

    private void employeeLogin() {
        System.out.println("\n===== EMPLOYEE LOGIN =====");
        String email = input.readLine("Email: ");
        String password = input.readLine("Password: ");
        try {
            currentSession = employeeService.login(email, password);
            System.out.println("\nLogin successful!");
            System.out.println(
                    "Welcome, Employee #" + currentSession.getUserId()
            );
            //opens the employee menu
            EmployeeMenu employeeMenu = new EmployeeMenu(
                    currentSession,
                    employeeService,
                    transactionService,
                    input
            );
            employeeMenu.start();
            //clear session after employee logs out
            currentSession = null;
            System.out.println("You have been logged out.");
        } catch (ValidationException e) {
            System.out.println(
                    "\nLogin failed: " + e.getMessage()
            );
        }
    }

}
