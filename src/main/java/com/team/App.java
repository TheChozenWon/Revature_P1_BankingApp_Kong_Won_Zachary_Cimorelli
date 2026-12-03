package com.team;
import com.team.config.DAOFactory;
import com.team.database.MongoDBConnection;
public class App {
    public static void main(String[] args) {
        try {
            //test MongoDB connection
            MongoDBConnection.testConnection();

            //construct DAO implementations through DAOFactory
            var notesDAO = DAOFactory.getAccountNotesDAO();
            var logsDAO = DAOFactory.getActivityLogDAO();

            System.out.println("Account Notes DAO created: " + (notesDAO != null));
            System.out.println("Activity Log DAO created: " + (logsDAO != null));
            System.out.println("Configuration test completed!");

        } catch (Exception e) {
            System.err.println("Configuration test failed:");
            e.printStackTrace();

        } finally {
            MongoDBConnection.closeConnection();
        }
    }
}
