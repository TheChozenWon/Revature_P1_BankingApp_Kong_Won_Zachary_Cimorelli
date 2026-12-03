package com.team.config;
import com.team.dao.AccountNotesDAO;
import com.team.dao.ActivityLogDAO;
import com.team.dao.BankAccountDAO;
import com.team.dao.BankAccountDAOImpl;
import com.team.dao.CustomerDAO;
import com.team.dao.CustomerDAOImpl;
import com.team.dao.EmployeeDAO;
import com.team.dao.EmployeeDAOImpl;
import com.team.dao.TransactionDAO;
import com.team.dao.TransactionDAOImpl;
import com.team.dao.mongodbimpl.AccountNotesDAOImpl;
import com.team.dao.mongodbimpl.ActivityLogDAOImpl;
import com.team.database.ConnectionProvider;
import com.team.database.PostgresConnectionProvider;

public class DAOFactory {
    //create account notes DAO
    public static AccountNotesDAO getAccountNotesDAO() {
        return new AccountNotesDAOImpl();
    }

    //create activity log DAO
    public static ActivityLogDAO getActivityLogDAO() {
        return new ActivityLogDAOImpl();
    }

    //create bank account DAO
    public static BankAccountDAO getBankAccountDAO() {
        return new BankAccountDAOImpl();
    }

    //create customer DAO
    public static CustomerDAO getCustomerDAO() {
        return new CustomerDAOImpl();
    }

    //create employee DAO
    public static EmployeeDAO getEmployeeDAO() {
        return new EmployeeDAOImpl();
    }

    //create transaction DAO
    public static TransactionDAO getTransactionDAO() {
        return new TransactionDAOImpl();
    }

    //create connection provider
    public static ConnectionProvider getConnectionProvider(){
        return new PostgresConnectionProvider();
    }
}
