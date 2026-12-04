package com.team;
import java.sql.Connection;
import com.team.config.DAOFactory;
import com.team.console.ConsoleApp;
import com.team.database.ConnectionProvider;
import com.team.database.MongoDBConnection;
import com.team.dao.AccountNotesDAO;
import com.team.dao.ActivityLogDAO;
import com.team.dao.BankAccountDAO;
import com.team.dao.CustomerDAO;
import com.team.dao.EmployeeDAO;
import com.team.dao.TransactionDAO;
import com.team.services.AccountNotesService;
import com.team.services.ActivityLogService;
import com.team.services.AccountService;
import com.team.services.CustomerService;
import com.team.services.EmployeeService;
import com.team.services.PasswordHasher;
import com.team.services.TransactionService;

public class App {
    public static void main(String[] args) {
        try {
            System.out.println("================================");
            System.out.println("  STARTING BANKING APPLICATION");
            System.out.println("================================");

            //test MongoDB connection
            System.out.println("\nConnecting to MongoDB...");
            MongoDBConnection.testConnection();
            System.out.println("MongoDB connection successful!");

            //create DAO implementations
            System.out.println("\nInitializing DAOs...");

            AccountNotesDAO notesDAO = DAOFactory.getAccountNotesDAO();
            ActivityLogDAO logsDAO = DAOFactory.getActivityLogDAO();
            BankAccountDAO bankAccountDAO = DAOFactory.getBankAccountDAO();
            CustomerDAO customerDAO = DAOFactory.getCustomerDAO();
            EmployeeDAO employeeDAO = DAOFactory.getEmployeeDAO();
            TransactionDAO transactionDAO = DAOFactory.getTransactionDAO();
            ConnectionProvider connectionProvider = DAOFactory.getConnectionProvider();

            //test PostgreSQL connection
            System.out.println("Connecting to PostgreSQL...");
            try (Connection connection = connectionProvider.getConnection()) {
                if (connection == null || connection.isClosed()) {
                    throw new IllegalStateException(
                            "PostgreSQL connection failed.");
                }
                System.out.println(
                        "PostgreSQL connection successful!");
            }

            //create the shared utilities
            PasswordHasher passwordHasher = new PasswordHasher();

            //create the services
            System.out.println("\nInitializing services...");

            AccountNotesService accountNotesService = new AccountNotesService(notesDAO);
            ActivityLogService activityLogService = new ActivityLogService(logsDAO);
            AccountService accountService =
                    new AccountService(
                            bankAccountDAO,
                            customerDAO,
                            activityLogService
                    );
            CustomerService customerService =
                    new CustomerService(
                            customerDAO,
                            passwordHasher
                    );
            TransactionService transactionService =
                    new TransactionService(
                            connectionProvider,
                            bankAccountDAO,
                            transactionDAO,
                            activityLogService
                    );
            EmployeeService employeeService =
                    new EmployeeService(
                            customerDAO,
                            accountService,
                            accountNotesService,
                            activityLogService,
                            employeeDAO,
                            passwordHasher
                    );

            //launch the console application
            System.out.println("\nAll services initialized!");
            System.out.println("Launching Banking Application...\n");
            ConsoleApp app = new ConsoleApp(
                    customerService,
                    accountService,
                    transactionService,
                    employeeService
            );
            app.start();
        } catch (Exception e) {
            System.err.println(
                    "\nBanking Application startup failed!");
            e.printStackTrace();
        } finally {

            //close the MongoDB connection
            MongoDBConnection.closeConnection();
            System.out.println(
                    "\nBanking Application shut down.");
        }
    }
}
