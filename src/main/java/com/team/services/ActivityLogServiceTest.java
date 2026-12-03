package com.team.services;
import com.team.applicationModels.ActivityLogEntries;
import com.team.dao.ActivityLogDAO;
import com.team.dao.mongodbimpl.ActivityLogDAOImpl;
import com.team.database.MongoDBConnection;
import org.bson.types.ObjectId;
import java.util.Optional;

public class ActivityLogServiceTest {
    public static void main(String[] args) {
        try {
            //connects to MongoDB
            MongoDBConnection.testConnection();

            //creates DAO and service
            ActivityLogDAO activityLogDAO = new ActivityLogDAOImpl();
            ActivityLogService activityLogService = new ActivityLogService(activityLogDAO);

            //simulate an employee session
            Session employeeSession = new Session(Session.Role.EMPLOYEE, 25);

            //create an activity log
            ActivityLogEntries createdLog =
                    activityLogService.createEmployeeLog(
                            employeeSession,
                            "ACCOUNT_FROZEN",
                            1001,
                            20,
                            "Test: Employee froze account 1001."
                    );
            System.out.println("\n--- CREATED ACTIVITY LOG ---");
            System.out.println(createdLog);

            //retrieve the newly created log from MongoDB
            ObjectId logId = new ObjectId(createdLog.getId());
            Optional<ActivityLogEntries> retrievedLog = activityLogDAO.findLogById(logId);

            //verify the result
            if (retrievedLog.isPresent()) {ActivityLogEntries log = retrievedLog.get();
                System.out.println("\n--- RETRIEVED ACTIVITY LOG ---");
                System.out.println(log);

                boolean passed =
                        log.getEmployeeId() == 25
                                && log.getActionType().equals("ACCOUNT_FROZEN")
                                && log.getAccountId() == 1001
                                && log.getCustomerId() == 20
                                && log.getDetails().equals(
                                "Test: Employee froze account 1001.");
                System.out.println("\nTest result: " + (passed ? "PASSED" : "FAILED"));

            } else {
                System.out.println("Test FAILED: Log not found in MongoDB.");
            }
        } catch (Exception e) {
            System.err.println("Activity log test failed:");
            e.printStackTrace();
        } finally {
            MongoDBConnection.closeConnection();
        }
    }
}