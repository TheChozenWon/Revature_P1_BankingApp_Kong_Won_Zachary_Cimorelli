package com.team.dao;
import com.team.applicationModels.AccountNotes;
import java.util.List;
import java.util.Optional;

public interface AccountNotesDAO {

    //creates a new account note
    AccountNotes createNote(AccountNotes note);
    Optional<AccountNotes> findNoteById(String noteId);
    List<AccountNotes> findNotesByAccountId(int accountId);
    List<AccountNotes> findNotesByAccountIdAndTag(int accountId, String tag);
    List<AccountNotes> findNotesByTag(String tag);
    List<AccountNotes> findNotesByAnyTags(List<String> tags);
    List<AccountNotes> findNotesByAllTags(List<String> tags);
    List<String> findDistinctTags();

    //updates an existing note
    boolean updateNote(AccountNotes note);
}
