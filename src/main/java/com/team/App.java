package com.team;
import com.team.applicationModels.AccountNotes;
import com.team.applicationModels.ActivityLogEntries;
import com.team.dao.AccountNotesDAO;
import com.team.dao.ActivityLogDAO;
import com.team.dao.mongodbimpl.AccountNotesDAOImpl;
import com.team.dao.mongodbimpl.ActivityLogDAOImpl;
import com.team.database.MongoDBConnection;
import org.bson.types.ObjectId;
import java.time.LocalDateTime;
import java.util.List;

public class App {
    public static void main(String[] args) {
        try {
            //test MongoDB connection
            MongoDBConnection.testConnection();

            //create the DAO objects
            AccountNotesDAO notesDAO = new AccountNotesDAOImpl();
            ActivityLogDAO logsDAO = new ActivityLogDAOImpl();
            System.out.println("\n===== ACCOUNT NOTES TEST =====");

            //create a sample account note
            AccountNotes note = new AccountNotes(
                    null,
                    101,
                    5,
                    null,
                    "Customer requested a payment extension.",
                    List.of("Payment", "Follow Up"),
                    LocalDateTime.now()
            );
            //save note to MongoDB
            notesDAO.createNote(note);
            System.out.println("Created note:");
            System.out.println(note);

            //retrieve note by ID
            System.out.println("\nFind note by ID:");

            System.out.println(
                    notesDAO.findNoteById(note.getId())
            );

            //retrieve notes by account ID
            System.out.println("\nFind notes by account ID:");

            System.out.println(
                    notesDAO.findNotesByAccountId(101)
            );

            //retrieve notes by one tag
            System.out.println("\nFind notes by tag:");

            System.out.println(
                    notesDAO.findNotesByTag("payment")
            );

            //test $in - match ANY supplied tag
            System.out.println("\nFind notes with ANY tags:");

            System.out.println(
                    notesDAO.findNotesByAnyTags(
                            List.of("payment", "fraud")
                    )
            );

            //test $all - match ALL supplied tags
            System.out.println("\nFind notes with ALL tags:");

            System.out.println(
                    notesDAO.findNotesByAllTags(
                            List.of("payment", "follow-up")
                    )
            );

            //retrieve distinct tags
            System.out.println("\nRetrieve distinct tags:");

            System.out.println(
                    notesDAO.findDistinctTags()
            );
            System.out.println("\n===== ACTIVITY LOG TEST =====");

            //create a sample activity log
            ActivityLogEntries log = new ActivityLogEntries(
                    null,
                    5,
                    "ACCOUNT_NOTE_CREATED",
                    101,
                    20,
                    "Employee created an account note.",
                    LocalDateTime.now()
            );

            //save activity log to MongoDB
            logsDAO.createLog(log);
            System.out.println("Created activity log:");
            System.out.println(log);

            //retrieve activity logs by employee
            System.out.println("\nFind logs by employee ID:");
            System.out.println(
                    logsDAO.findLogsByEmployeeId(5)
            );

            //retrieve activity logs by account
            System.out.println("\nFind logs by account ID:");
            System.out.println(
                    logsDAO.findLogsByAccountId(101)
            );

            //retrieve activity logs by customer
            System.out.println("\nFind logs by customer ID:");
            System.out.println(
                    logsDAO.findLogsByCustomerId(20)
            );

            //retrieve activity logs by action type
            System.out.println("\nFind logs by action type:");
            System.out.println(
                    logsDAO.findLogsByActionType(
                            "ACCOUNT_NOTE_CREATED"
                    )
            );

            //retrieve all activity logs
            System.out.println("\nFind all activity logs:");
            System.out.println(
                    logsDAO.findAllLogs()
            );

            //retrieve activity log by ID
            System.out.println("\nFind activity log by ID:");
            System.out.println(
                    logsDAO.findLogById(
                            new ObjectId(log.getId())
                    )
            );
            System.out.println("\n===== ALL TESTS FINISHED =====");

        } catch (Exception e) {
            System.err.println("MongoDB test failed:");
            e.printStackTrace();

        } finally {
            //close MongoDB connection
            MongoDBConnection.closeConnection();
        }
    }
}
