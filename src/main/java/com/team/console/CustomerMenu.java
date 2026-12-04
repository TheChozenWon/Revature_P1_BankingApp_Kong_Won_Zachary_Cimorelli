package com.team.console;
import java.util.List;
import com.team.applicationModels.BankAccounts;
import com.team.applicationModels.Transactions;
import com.team.applicationModels.BankAccounts.AccountType;
import com.team.exceptions.UnauthorizedException;
import com.team.exceptions.ValidationException;
import com.team.services.AccountService;
import com.team.services.Session;
import com.team.services.TransactionService;
import java.math.BigDecimal;

public class CustomerMenu {
    private final ConsoleInput input;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final Session session;
    private boolean active;

    public CustomerMenu(
            Session session,
            AccountService accountService,
            TransactionService transactionService,
            ConsoleInput input) {
        this.session = session;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.input = input;
        this.active = true;
    }
    private void createAccount() {
        System.out.println("\n===== CREATE NEW ACCOUNT =====");
        System.out.println("1. Checking Account");
        System.out.println("2. Savings Account");

        int choice = input.readInt("Select account type: ");
        AccountType accountType;

        switch (choice) {
            case 1:
                accountType = AccountType.CHECKING;
                break;
            case 2:
                accountType = AccountType.SAVINGS;
                break;
            default:
                System.out.println("Invalid account type.");
                return;
        }
        try {
            accountService.createAccount(session, accountType);

            System.out.println("\nAccount created successfully!");
            System.out.println("Account Type: " + accountType);
            System.out.println("Select View My Accounts to see your new account details.");

        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("\nAccount creation failed: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("\nAn unexpected error occurred: " + e.getMessage());
        }
    }
    private void closeAccount() {
        System.out.println("\n===== CLOSE ACCOUNT =====");
        System.out.println("Enter the Account ID of the account you want to close.");

        int accountId = input.readPositiveInt("Account ID: ");

        String confirmation = input.readLine("Are you sure you want to close this account? (yes/no): ");

        if (!confirmation.equalsIgnoreCase("yes")) {
            System.out.println("Account closure cancelled.");
            return;
        }
        try {
            accountService.closeAccount(session, accountId);
            System.out.println("\nAccount successfully closed!");
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("\nUnable to close account: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("\nAn unexpected error occurred: " + e.getMessage());
        }
    }
    private void depositMoney() {
        System.out.println("\n===== DEPOSIT MONEY =====");
        int accountId = input.readPositiveInt("Account ID: ");
        BigDecimal amount = input.readBigDecimal("Deposit amount: $");
        try {
            BigDecimal newBalance = transactionService.deposit(session, amount, accountId);
            System.out.println("\nDeposit successful!");
            System.out.println("New account balance: $" + newBalance);
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("\nDeposit failed: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("\nAn unexpected error occurred: " + e.getMessage());
        }
    }
    private void withdrawMoney() {
        System.out.println("\n===== WITHDRAW MONEY =====");
        int accountId = input.readPositiveInt("Account ID: ");
        BigDecimal amount = input.readBigDecimal("Withdrawal amount: $");
        try {
            BigDecimal newBalance = transactionService.withdraw(session, amount, accountId);
            System.out.println("\nWithdrawal successful!");
            System.out.println("Remaining account balance: $" + newBalance);
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("\nWithdrawal failed: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("\nAn unexpected error occurred: " + e.getMessage());
        }
    }
    private void transferMoney() {
        System.out.println("\n===== TRANSFER MONEY =====");
        int fromAccountId = input.readPositiveInt(
                "Your source Account ID: "
        );
        String toAccountNumber = input.readLine(
                "Recipient's Account Number: "
        );
        BigDecimal amount = input.readBigDecimal(
                "Transfer amount: $"
        );
        String confirmation = input.readLine(
                "Confirm transfer? (yes/no): "
        );
        if (!confirmation.equalsIgnoreCase("yes")) {
            System.out.println("Transfer cancelled.");
            return;
        }
        try {
            transactionService.transfer(
                    session,
                    fromAccountId,
                    toAccountNumber,
                    amount
            );
            System.out.println("\nTransfer successful!");
            System.out.println("Amount transferred: $" + amount);
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println("\nTransfer failed: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println(
                    "\nAn unexpected error occurred: " + e.getMessage()
            );
        }
    }
    private void viewTransactionHistory() {
        try {
            List<Transactions> transactions =
                    transactionService.getCustomerTransactionHistory(session);
            if (transactions.isEmpty()) {
                System.out.println("\nYou have no transaction history yet.");
                return;
            }
            System.out.println("\n===== TRANSACTION HISTORY =====");
            for (Transactions transaction : transactions) {
                System.out.println("------------------------------");
                System.out.println("Transaction ID: " + transaction.getTransactionId());
                System.out.println("Type: " + transaction.getTransactionType());
                System.out.println("Amount: $" + transaction.getAmount());
                System.out.println("Description: " + transaction.getDescription());
            }
            System.out.println("------------------------------");
        } catch (Exception e) {
            System.out.println("Unable to retrieve transaction history: " + e.getMessage());
        }
    }

    public void start() {
        System.out.println("\n================================");
        System.out.println("         CUSTOMER MENU");
        System.out.println("================================");

        while (active) {
            displayMenu();
            int choice = input.readInt("Enter your choice: ");
            switch (choice) {
                case 1:
                    viewAccounts();
                    break;
                case 2:
                    createAccount();
                    break;
                case 3:
                    depositMoney();
                    break;
                case 4:
                    withdrawMoney();
                    break;
                case 5:
                    transferMoney();
                    break;
                case 6:
                    viewTransactionHistory();
                    break;
                case 7:
                    closeAccount();
                    break;
                case 8:
                    System.out.println("\nLogging out...");
                    active = false;
                    break;
                default:
                    System.out.println(
                            "Invalid selection. Please choose 1-7."
                    );
            }
        }
    }
    private void displayMenu() {
        System.out.println("\n========== CUSTOMER MENU ==========");
        System.out.println("1. View My Accounts");
        System.out.println("2. Create New Account");
        System.out.println("3. Deposit Money");
        System.out.println("4. Withdraw Money");
        System.out.println("5. Transfer Money");
        System.out.println("6. View Transaction History");
        System.out.println("7. Close Account");
        System.out.println("8. Log Out");
        System.out.println("===================================");
    }
    private void viewAccounts() {
        System.out.println("\n========== MY ACCOUNTS ==========");
        try {
            List<BankAccounts> accounts =
                    accountService.getCustomerAccounts(session);
            for (BankAccounts account : accounts) {
                System.out.println("-------------------------------");
                System.out.println(
                        "Account ID: " + account.getAccountId()
                );
                System.out.println(
                        "Account Number: " + account.getAccountNumber()
                );
                System.out.println(
                        "Account Type: " + account.getAccountType()
                );
                System.out.println(
                        "Balance: $" + account.getBalance()
                );
                System.out.println(
                        "Status: " + account.getStatus()
                );
            }
            System.out.println("-------------------------------");
        } catch (ValidationException | UnauthorizedException e) {
            System.out.println(
                    "Unable to retrieve accounts: " + e.getMessage()
            );
        } catch (RuntimeException e) {
            System.out.println(
                    "An unexpected error occurred while retrieving accounts."
            );
        }
    }
}
