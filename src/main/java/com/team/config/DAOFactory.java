package com.team.config;
import com.team.dao.AccountNotesDAO;
import com.team.dao.ActivityLogDAO;
import com.team.dao.mongodbimpl.AccountNotesDAOImpl;
import com.team.dao.mongodbimpl.ActivityLogDAOImpl;

public class DAOFactory {
    //create account notes DAO
    public static AccountNotesDAO getAccountNotesDAO() {
        return new AccountNotesDAOImpl();
    }

    //create activity log DAO
    public static ActivityLogDAO getActivityLogDAO() {
        return new ActivityLogDAOImpl();
    }
}
