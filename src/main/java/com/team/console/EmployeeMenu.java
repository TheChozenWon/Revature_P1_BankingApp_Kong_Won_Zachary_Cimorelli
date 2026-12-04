package com.team.console;
import java.math.BigDecimal;
import java.util.List;
import com.team.services.Session;
import com.team.services.EmployeeService;
import com.team.services.TransactionService;
import com.team.exceptions.ValidationException;
import com.team.exceptions.UnauthorizedException;
import com.team.applicationModels.Customers;
import com.team.applicationModels.BankAccounts;
import com.team.applicationModels.AccountNotes;
import com.team.applicationModels.ActivityLogEntries;

public class EmployeeMenu {
    private final Session session;
    private final EmployeeService employeeService;
    private final TransactionService transactionService;
    private final ConsoleInput input;
    private boolean running;

    public EmployeeMenu(
            Session session,
            EmployeeService employeeService,
            TransactionService transactionService,
            ConsoleInput input) {
        if (session == null || employeeService == null
                || transactionService == null || input == null) {
            throw new IllegalArgumentException(
                    "EmployeeMenu dependencies cannot be null.");
        }
        if (!session.isEmployee()) {
            throw new IllegalArgumentException(
                    "An employee session is required.");
        }
        this.session = session;
        this.employeeService = employeeService;
        this.transactionService = transactionService;
        this.input = input;
        this.running = true;
    }

    //looks up a customer using their ID or email
    private void findCustomer() {
        System.out.println("\n===== CUSTOMER LOOKUP =====");
        System.out.println("1. Search by Customer ID");
        System.out.println("2. Search by Email");
        int choice = input.readInt("Choose search method: ");
        try {
            Customers customer;
            if (choice == 1) {
                int customerId =
                        input.readPositiveInt("Customer ID: ");
                customer = employeeService.findCustomerById(
                        session, customerId);
            } else if (choice == 2) {
                String email = input.readLine("Customer email: ");
                customer = employeeService.findCustomerByEmail(
                        session, email);
            } else {
                System.out.println("Invalid selection.");
                return;
            }
            System.out.println("\nCustomer Found:");
            System.out.println("ID: " + customer.getCustomerId());
            System.out.println("Name: " + customer.getFirstName()
                    + " " + customer.getLastName());
            System.out.println("Email: " + customer.getEmail());
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("Lookup failed: " + e.getMessage());
        }
    }

    //displays all accounts belonging to a customer
    private void viewCustomerAccounts() {
        System.out.println("\n===== VIEW CUSTOMER ACCOUNTS =====");
        int customerId =
                input.readPositiveInt("Customer ID: ");
        try {
            List<BankAccounts> accounts =
                    employeeService.getCustomerAccounts(
                            session, customerId);
            if (accounts == null || accounts.isEmpty()) {
                System.out.println("No accounts found.");
                return;
            }
            for (BankAccounts account : accounts) {
                System.out.println("\nAccount ID: "
                        + account.getAccountId());
                System.out.println("Account Number: "
                        + account.getAccountNumber());
                System.out.println("Balance: "
                        + account.getBalance());
                System.out.println("Status: "
                        + account.getStatus());
            }
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("Could not retrieve accounts: " + e.getMessage());
        }
    }

    //performs an employee wire transfer
    private void wireTransfer() {
        System.out.println("\n===== WIRE TRANSFER =====");
        String fromAccount =
                input.readLine("Source account number: ");
        String toAccount =
                input.readLine("Destination account number: ");
        BigDecimal amount =
                input.readBigDecimal("Transfer amount: ");
        try {
            transactionService.wireTransfer(
                    session,
                    fromAccount,
                    toAccount,
                    amount);
            System.out.println("Wire transfer successful!");
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("Wire transfer failed: " + e.getMessage());
        }
    }

    //freezes a customer account
    private void freezeAccount() {
        System.out.println("\n===== FREEZE ACCOUNT =====");
        int accountId =
                input.readPositiveInt("Account ID: ");
        try {
            employeeService.freezeCustomerAccount(
                    session, accountId);
            System.out.println("Account frozen successfully.");
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("Could not freeze account: " + e.getMessage());
        }
    }

    //unfreezes a customer account
    private void unfreezeAccount() {
        System.out.println("\n===== UNFREEZE ACCOUNT =====");
        int accountId =
                input.readPositiveInt("Account ID: ");
        try {
            employeeService.unfreezeCustomerAccount(
                    session, accountId);
            System.out.println("Account unfrozen successfully.");
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("Could not unfreeze account: " + e.getMessage());
        }
    }

    //creates an account note with optional transaction ID and tags
    private void createAccountNote() {
        System.out.println("\n===== CREATE ACCOUNT NOTE =====");
        int accountId =
                input.readPositiveInt("Account ID: ");
        String transactionInput =
                input.readLine("Related transaction ID (press Enter to skip): ");
        Integer transactionId = null;

        if (!transactionInput.isBlank()) {
            try {
                transactionId = Integer.parseInt(transactionInput.trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid transaction ID.");
                return;
            }
        }
        String noteText = input.readLine("Note text: ");
        String tagInput = input.readLine("Tags (comma-separated): ");

        List<String> tags = new java.util.ArrayList<>();

        if (!tagInput.isBlank()) {
            for (String tag : tagInput.split(",")) {
                if (!tag.trim().isEmpty()) {
                    tags.add(tag.trim());
                }
            }
        }
        try {
            employeeService.createAccountNote(
                    session,
                    accountId,
                    transactionId,
                    noteText,
                    tags);
            System.out.println("Account note created successfully.");
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("Could not create note: " + e.getMessage());
        }
    }
    //displays notes associated with an account
    private void viewAccountNotes() {
        System.out.println("\n===== VIEW ACCOUNT NOTES =====");
        int accountId = input.readPositiveInt("Account ID: ");
        try {
            List<AccountNotes> notes =
                    employeeService.getAccountNotes(
                            session, accountId);
            if (notes == null || notes.isEmpty()) {
                System.out.println("No notes found.");
                return;
            }
            for (AccountNotes note : notes) {
                System.out.println("\n" + note);
            }
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("Could not retrieve notes: " + e.getMessage());
        }
    }
    //displays activity logs associated with an account
    private void viewActivityLogs() {
        System.out.println("\n===== VIEW ACTIVITY LOGS =====");
        int accountId = input.readPositiveInt("Account ID: ");
        try {
            List<ActivityLogEntries> logs =
                    employeeService.getAccountActivityLogs(
                            session, accountId);
            if (logs == null || logs.isEmpty()) {
                System.out.println("No activity logs found.");
                return;
            }
            for (ActivityLogEntries log : logs) {
                System.out.println("\n" + log);
            }
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("Could not retrieve logs: " + e.getMessage());
        }
    }
    //search notes by tags
    private void searchAccountNotesByTag() {
        System.out.println("\n===== SEARCH ACCOUNT NOTES BY TAG =====");
        System.out.println("1. Search by one tag");
        System.out.println("2. Search by ANY of multiple tags");
        System.out.println("3. Search by ALL of multiple tags");
        int choice = input.readInt("Choose search method: ");
        try {
            List<AccountNotes> notes;
            if (choice == 1) {
                String tag = input.readLine("Enter tag: ");
                notes = employeeService.searchNotesByTag(session, tag);
            } else if (choice == 2 || choice == 3) {
                String tagInput = input.readLine(
                        "Enter tags separated by commas: ");
                List<String> tags = new java.util.ArrayList<>();
                for (String tag : tagInput.split(",")) {
                    if (!tag.trim().isEmpty()) {
                        tags.add(tag.trim());
                    }
                }
                if (choice == 2) {
                    notes = employeeService.searchNotesByAnyTags(session, tags);
                } else {
                    notes = employeeService.searchNotesByAllTags(session, tags);
                }
            } else {
                System.out.println("Invalid selection.");
                return;
            }
            if (notes == null || notes.isEmpty()) {
                System.out.println("No matching notes found.");
                return;
            }
            System.out.println("\n===== SEARCH RESULTS =====");
            for (AccountNotes note : notes) {
                System.out.println("\n" + note);
            }
            System.out.println("\nFound " + notes.size() + " matching note(s).");
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("Note search failed: " + e.getMessage());
        }
    }

    //displays the employee menu
    public void start() {
        while (running) {
            displayMenu();
            int choice = input.readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    findCustomer();
                    break;
                case 2:
                    viewCustomerAccounts();
                    break;
                case 3:
                    wireTransfer();
                    break;
                case 4:
                    freezeAccount();
                    break;
                case 5:
                    unfreezeAccount();
                    break;
                case 6:
                    createAccountNote();
                    break;
                case 7:
                    viewAccountNotes();
                    break;
                case 8:
                    viewActivityLogs();
                    break;
                case 9:
                    searchAccountNotesByTag();
                    break;
                case 10:
                    running = false;
                    System.out.println("Logging out...");
                    break;
                default:
                    System.out.println("Invalid selection. Please choose 1-9.");
            }
        }
    }
    private void displayMenu() {
        System.out.println("\n========== EMPLOYEE MENU ==========");
        System.out.println("1. Look Up Customer");
        System.out.println("2. View Customer Accounts");
        System.out.println("3. Wire Transfer");
        System.out.println("4. Freeze Account");
        System.out.println("5. Unfreeze Account");
        System.out.println("6. Create Account Note");
        System.out.println("7. View Account Notes");
        System.out.println("8. View Activity Logs");
        System.out.println("9. Search Account Notes by Tag");
        System.out.println("10. Logout");
        System.out.println("===================================");
    }
}
