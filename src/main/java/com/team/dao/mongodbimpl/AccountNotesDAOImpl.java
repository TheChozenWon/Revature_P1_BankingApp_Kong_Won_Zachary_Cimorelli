package com.team.dao.mongodbimpl;
import com.team.applicationModels.AccountNotes;
import com.team.dao.AccountNotesDAO;
import com.team.database.MongoDBConnection;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import org.bson.types.ObjectId;

public class AccountNotesDAOImpl implements AccountNotesDAO {
    private final MongoCollection<Document> collection;

    public AccountNotesDAOImpl() {
        this.collection = MongoDBConnection.getAccountNotes();
        collection.createIndex(Indexes.ascending("tags"));

        collection.createIndex(
                Indexes.compoundIndex(
                        Indexes.ascending("accountId"),
                        Indexes.descending("createdAt")
                )
        );
    }

    //converts LocalDateTime into a MongoDB compatible date
    private Date toDate(LocalDateTime dateTime) {
        return Date.from(
                dateTime.atZone(ZoneId.systemDefault()).toInstant()
        );
    }

    //converts MongoDB Date back into LocalDateTime
    private LocalDateTime toLocalDateTime(Date date) {
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }

    //helper class
    private LocalDateTime getCreatedAt(Document document) {
        Object rawDate = document.get("createdAt");

        if (rawDate instanceof Date) {
            return toLocalDateTime((Date) rawDate);
        }
        if (rawDate instanceof String) {
            String dateString = (String) rawDate;
            try {
                return LocalDateTime.parse(dateString); //handles timestamps
            } catch (java.time.format.DateTimeParseException e) {
                return java.time.OffsetDateTime.parse(dateString).toLocalDateTime();   //handles ISO timestamps with Z or timezone offsets
            }
        }
        return null;
    }

    //converts a model object into a MongoDB document
    private Document toDocument(AccountNotes note) {
        Document document = new Document();
        document.put("_id", note.getId());
        document.put("accountId", note.getAccountId());
        document.put("employeeId", note.getEmployeeId());
        document.put("transactionId", note.getTransactionId());
        document.put("noteText", note.getNoteText());
        document.put("tags", note.getTags());
        document.put("createdAt", toDate(note.getCreatedAt()));
        return document;
    }

    //converts a MongoDB document into a model object
    private AccountNotes fromDocument(Document document) {

        //handles both ObjectId and String MongoDB IDs
        Object rawId = document.get("_id");
        String id;

        if (rawId instanceof ObjectId) {
            id = ((ObjectId) rawId).toHexString();
        } else if (rawId instanceof String) {
            id = (String) rawId;
        } else {
            id = null;
        }
        return new AccountNotes(
                id,
                document.getInteger("accountId"),
                document.getInteger("employeeId"),
                document.getInteger("transactionId"),
                document.getString("noteText"),
                document.getList("tags", String.class),
                getCreatedAt(document)
        );
    }

    //normalizes tags: lowercase, trimmed, hyphen-separated, no duplicates
    private List<String> normalizeTags(List<String> tags) {

        if (tags == null || tags.isEmpty()) {
            throw new IllegalArgumentException(
                    "A note must have at least one tag."
            );
        }
        LinkedHashSet<String> normalized = new LinkedHashSet<>();

        for (String tag : tags) {
            if (tag == null || tag.isBlank()) {
                throw new IllegalArgumentException(
                        "Tags cannot be empty."
                );
            }
            String cleanTag = tag.trim()
                    .toLowerCase()
                    .replaceAll("\\s+", "-");
            normalized.add(cleanTag);
        }
        return new ArrayList<>(normalized);
    }

    @Override
    public AccountNotes createNote(AccountNotes note) {
        if (note == null) {
            throw new IllegalArgumentException("Note cannot be null.");
        }
        if (note.getId() == null || note.getId().isBlank()) {
            note.setId(new org.bson.types.ObjectId().toHexString());
        }
        if (note.getCreatedAt() == null) {
            note.setCreatedAt(LocalDateTime.now());
        }
        note.setTags(normalizeTags(note.getTags()));
        collection.insertOne(toDocument(note));
        return note;
    }

    @Override
    public Optional<AccountNotes> findNoteById(String noteId) {
        Document document = collection.find(
                Filters.eq("_id", noteId)
        ).first();

        if (document == null) {
            return Optional.empty();
        }
        return Optional.of(fromDocument(document));
    }

    @Override
    public List<AccountNotes> findNotesByAccountId(int accountId) {
        List<AccountNotes> notes = new ArrayList<>();

        for (Document document : collection.find(
                Filters.eq("accountId", accountId)
        )) {
            notes.add(fromDocument(document));
        }
        return notes;
    }

    @Override
    public List<AccountNotes> findNotesByAccountIdAndTag(
            int accountId, String tag) {

        List<AccountNotes> notes = new ArrayList<>();

        for (Document document : collection.find(
                Filters.and(
                        Filters.eq("accountId", accountId),
                        Filters.eq("tags", normalizeTags(
                                List.of(tag)).get(0))
                )
        )) {
            notes.add(fromDocument(document));
        }
        return notes;
    }

    @Override
    public List<AccountNotes> findNotesByTag(String tag) {

        List<AccountNotes> notes = new ArrayList<>();
        String cleanTag = normalizeTags(List.of(tag)).get(0);

        for (Document document : collection.find(
                Filters.eq("tags", cleanTag)
        )) {
            notes.add(fromDocument(document));
        }
        return notes;
    }

    @Override
    public List<AccountNotes> findNotesByAnyTags(List<String> tags) {

        List<String> cleanTags = normalizeTags(tags);
        List<AccountNotes> notes = new ArrayList<>();

        for (Document document : collection.find(
                Filters.in("tags", cleanTags)
        )) {
            notes.add(fromDocument(document));
        }
        return notes;
    }

    @Override
    public List<AccountNotes> findNotesByAllTags(List<String> tags) {

        List<String> cleanTags = normalizeTags(tags);
        List<AccountNotes> notes = new ArrayList<>();

        for (Document document : collection.find(
                Filters.all("tags", cleanTags)
        )) {
            notes.add(fromDocument(document));
        }
        return notes;
    }

    @Override
    public List<String> findDistinctTags() {
        return collection.distinct(
                "tags",
                String.class
        ).into(new ArrayList<>());
    }

    @Override
    public boolean updateNote(AccountNotes note) {
        if (note.getId() == null || note.getId().isBlank()) {
            return false;
        }
        note.setTags(normalizeTags(note.getTags()));

        if (note.getCreatedAt() == null) {
            throw new IllegalArgumentException(
                    "Note creation timestamp is required."
            );
        }

        return collection.replaceOne(
                Filters.eq("_id", note.getId()),
                toDocument(note),
                new ReplaceOptions().upsert(false)
        ).getMatchedCount() > 0;
    }
}
