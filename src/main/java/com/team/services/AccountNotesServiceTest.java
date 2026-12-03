package com.team.services;
import com.team.applicationModels.AccountNotes;
import com.team.dao.AccountNotesDAO;
import com.team.dao.mongodbimpl.AccountNotesDAOImpl;
import com.team.database.MongoDBConnection;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class AccountNotesServiceTest {
    public static void main(String[] args) {
        try {
            //connects to MongoDB
            MongoDBConnection.testConnection();

            //creates DAO and service
            AccountNotesDAO accountNotesDAO = new AccountNotesDAOImpl();
            AccountNotesService accountNotesService = new AccountNotesService(accountNotesDAO);

            //simulate an employee session
            Session employeeSession = new Session(Session.Role.EMPLOYEE, 25);

            //create an account note
            AccountNotes createdNote =
                    accountNotesService.createNote(
                            employeeSession,
                            1001,
                            5001,
                            "Customer reported suspicious account activity.",
                            Arrays.asList(
                                    "Suspicious Activity",
                                    "Customer Report",
                                    "Follow Up"
                            )
                    );
            System.out.println("\n--- CREATED ACCOUNT NOTE ---");
            System.out.println(createdNote);

            //retrieve the note by ID
            Optional<AccountNotes> retrievedNote = accountNotesService.findNoteById(employeeSession, createdNote.getId());
            System.out.println("\n--- RETRIEVED ACCOUNT NOTE ---");
            System.out.println(retrievedNote.orElse(null));

            //retrieve notes by account ID
            List<AccountNotes> accountNotes = accountNotesService.findNotesByAccountId(employeeSession, 1001);
            System.out.println("\n--- NOTES FOR ACCOUNT 1001 ---");
            accountNotes.forEach(System.out::println);

            //search using a tag
            List<AccountNotes> taggedNotes = accountNotesService.findNotesByTag(employeeSession, "Suspicious Activity");

            System.out.println("\n--- NOTES WITH SUSPICIOUS ACTIVITY TAG ---");
            taggedNotes.forEach(System.out::println);

            //test updating the note
            boolean updated =
                    accountNotesService.updateNote(
                            employeeSession,
                            createdNote.getId(),
                            "Updated: Customer confirmed suspicious activity.",
                            Arrays.asList(
                                    "Suspicious Activity",
                                    "Reviewed"
                            )
                    );
            System.out.println("\nNote updated: " + updated);

            //retrieve distinct tags
            System.out.println("\n--- DISTINCT TAGS ---");
            accountNotesService.findDistinctTags(employeeSession).forEach(System.out::println);

        } catch (Exception e) {
            System.err.println("Account notes test failed:");
            e.printStackTrace();
        } finally {
            MongoDBConnection.closeConnection();
        }
    }
}
