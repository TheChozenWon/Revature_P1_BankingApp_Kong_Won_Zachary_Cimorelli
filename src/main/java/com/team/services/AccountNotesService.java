package com.team.services;
import com.team.applicationModels.AccountNotes;
import com.team.dao.AccountNotesDAO;
import com.team.exceptions.UnauthorizedException;
import com.team.exceptions.ValidationException;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class AccountNotesService {
    private final AccountNotesDAO accountNotesDAO;

    public AccountNotesService(AccountNotesDAO accountNotesDAO) {
        if (accountNotesDAO == null) {
            throw new IllegalArgumentException(
                    "AccountNotesDAO cannot be null.");
        }
        this.accountNotesDAO = accountNotesDAO;
    }

    //creates a note for an account.
    public AccountNotes createNote(
            Session session,
            int accountId,
            Integer transactionId,
            String noteText,
            List<String> tags)
            throws UnauthorizedException, ValidationException {

        requireEmployee(session);

        if (accountId <= 0) {
            throw new ValidationException("Invalid account ID.");
        }
        if (transactionId != null && transactionId <= 0) {
            throw new ValidationException("Invalid transaction ID.");
        }
        if (noteText == null || noteText.isBlank()) {
            throw new ValidationException("Note text is required.");
        }
        List<String> normalizedTags = normalizeTags(tags);

        AccountNotes note = new AccountNotes(
                null,
                accountId,
                session.getUserId(),
                transactionId,
                noteText.trim(),
                normalizedTags,
                LocalDateTime.now()
        );
        return accountNotesDAO.createNote(note);
    }

    //finds a note by its MongoDB ID.
    public Optional<AccountNotes> findNoteById(
            Session session,
            String noteId)
            throws UnauthorizedException, ValidationException {

        requireEmployee(session);

        if (noteId == null || noteId.isBlank()) {
            throw new ValidationException("Note ID is required.");
        }
        return accountNotesDAO.findNoteById(noteId.trim());
    }

    //finds every note belonging to an account.
    public List<AccountNotes> findNotesByAccountId(
            Session session,
            int accountId)
            throws UnauthorizedException, ValidationException {

        requireEmployee(session);
        validateAccountId(accountId);

        return accountNotesDAO.findNotesByAccountId(accountId);
    }

    //finds notes belonging to an account with a specific tag.
    public List<AccountNotes> findNotesByAccountIdAndTag(
            Session session,
            int accountId,
            String tag)
            throws UnauthorizedException, ValidationException {

        requireEmployee(session);
        validateAccountId(accountId);

        String normalizedTag = normalizeTag(tag);

        return accountNotesDAO.findNotesByAccountIdAndTag(
                accountId, normalizedTag);
    }

    //finds notes with a specific tag across all accounts.
    public List<AccountNotes> findNotesByTag(
            Session session,
            String tag)
            throws UnauthorizedException, ValidationException {

        requireEmployee(session);

        String normalizedTag = normalizeTag(tag);

        return accountNotesDAO.findNotesByTag(normalizedTag);
    }

    //finds notes containing at least one of the supplied tags.
    public List<AccountNotes> findNotesByAnyTags(
            Session session,
            List<String> tags)
            throws UnauthorizedException, ValidationException {

        requireEmployee(session);

        List<String> normalizedTags = normalizeTags(tags);

        return accountNotesDAO.findNotesByAnyTags(normalizedTags);
    }

    //finds notes containing every supplied tag.
    public List<AccountNotes> findNotesByAllTags(
            Session session,
            List<String> tags)
            throws UnauthorizedException, ValidationException {

        requireEmployee(session);

        List<String> normalizedTags = normalizeTags(tags);

        return accountNotesDAO.findNotesByAllTags(normalizedTags);
    }

    //returns all distinct tags currently used by notes.
    public List<String> findDistinctTags(Session session)
            throws UnauthorizedException {

        requireEmployee(session);

        return accountNotesDAO.findDistinctTags();
    }

    //updates the text and tags of an existing note. note: original author and creation timestamp are preserved
    public boolean updateNote(
            Session session,
            String noteId,
            String noteText,
            List<String> tags)
            throws UnauthorizedException, ValidationException {

        requireEmployee(session);

        if (noteId == null || noteId.isBlank()) {
            throw new ValidationException("Note ID is required.");
        }
        if (noteText == null || noteText.isBlank()) {
            throw new ValidationException("Note text is required.");
        }
        List<String> normalizedTags = normalizeTags(tags);
        Optional<AccountNotes> existingNote =
                accountNotesDAO.findNoteById(noteId.trim());
        if (existingNote.isEmpty()) {
            throw new ValidationException("Note not found.");
        }
        AccountNotes oldNote = existingNote.get();

        AccountNotes updatedNote = new AccountNotes(
                oldNote.getId(),
                oldNote.getAccountId(),
                oldNote.getEmployeeId(),
                oldNote.getTransactionId(),
                noteText.trim(),
                normalizedTags,
                oldNote.getCreatedAt()
        );
        return accountNotesDAO.updateNote(updatedNote);
    }

    //shared employee permission check
    private void requireEmployee(Session session)
            throws UnauthorizedException {

        if (session == null) {
            throw new UnauthorizedException("You must be logged in.");
        }

        if (!session.isEmployee()) {
            throw new UnauthorizedException(
                    "Only employees can access account notes.");
        }
    }

    private void validateAccountId(int accountId)
            throws ValidationException {

        if (accountId <= 0) {
            throw new ValidationException("Invalid account ID.");
        }
    }

    //normalize one tag.
    private String normalizeTag(String tag)
            throws ValidationException {

        if (tag == null || tag.isBlank()) {
            throw new ValidationException("Tag cannot be empty.");
        }
        return tag.trim()
                .toLowerCase()
                .replaceAll("\\s+", "-");
    }

    //normalize and deduplicate a list of tags.
    private List<String> normalizeTags(List<String> tags)
            throws ValidationException {

        if (tags == null || tags.isEmpty()) {
            throw new ValidationException(
                    "At least one tag is required.");
        }
        Set<String> normalizedTags = new LinkedHashSet<>();

        for (String tag : tags) {
            normalizedTags.add(normalizeTag(tag));
        }
        return List.copyOf(normalizedTags);
    }
}
