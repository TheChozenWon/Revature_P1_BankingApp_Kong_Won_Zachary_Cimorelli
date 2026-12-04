package com.team.dao.mongodbimpl;
import com.team.applicationModels.ActivityLogEntries;
import com.team.dao.ActivityLogDAO;
import com.team.database.MongoDBConnection;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Indexes;
import org.bson.Document;
import org.bson.types.ObjectId;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class ActivityLogDAOImpl implements ActivityLogDAO {
    private final MongoCollection<Document> collection;

    public ActivityLogDAOImpl() {
        this.collection = MongoDBConnection.getActivityLogs();

        //indexes for common activity log searches
        collection.createIndex(
                Indexes.compoundIndex(
                        Indexes.ascending("employeeId"),
                        Indexes.descending("createdAt")
                )
        );
        collection.createIndex(
                Indexes.compoundIndex(
                        Indexes.ascending("accountId"),
                        Indexes.descending("createdAt")
                )
        );
        collection.createIndex(
                Indexes.compoundIndex(
                        Indexes.ascending("customerId"),
                        Indexes.descending("createdAt")
                )
        );
        collection.createIndex(Indexes.ascending("actionType"));
    }

    private Date toDate(LocalDateTime dateTime) {
        return Date.from(
                dateTime.atZone(ZoneId.systemDefault()).toInstant()
        );
    }

    private LocalDateTime toLocalDateTime(Date date) {
        return date.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }

    //coverts activity log model into MongoDB document
    private Document toDocument(ActivityLogEntries log) {
        return new Document("_id", log.getId())
                .append("employeeId", log.getEmployeeId())
                .append("actionType", log.getActionType())
                .append("accountId", log.getAccountId())
                .append("customerId", log.getCustomerId())
                .append("details", log.getDetails())
                .append("createdAt", toDate(log.getCreatedAt()));
    }

    //converts MongoDB document into activity log model
    private ActivityLogEntries fromDocument(Document document) {

        //handles MongoDB ID (String or ObjectId)
        Object rawId = document.get("_id");
        String id;

        if (rawId instanceof ObjectId) {
            id = ((ObjectId) rawId).toHexString();
        } else {
            id = String.valueOf(rawId);
        }
        //handles details (String or a nested MongoDB Document)
        Object detailsValue = document.get("details");
        String details;

        if (detailsValue instanceof Document) {
            details = ((Document) detailsValue).toJson();
        } else if (detailsValue != null) {
            details = detailsValue.toString();
        } else {
            details = null;
        }

        //handle timestamp (existing documents use "timestamp" and new DAO documents use "createdAt")
        LocalDateTime createdAt;
        Object timestampValue = document.get("createdAt");

        if (timestampValue == null) {
            timestampValue = document.get("timestamp");
        }
        if (timestampValue instanceof Date) {
            createdAt = toLocalDateTime((Date) timestampValue);
        } else if (timestampValue instanceof String) {
            createdAt = java.time.OffsetDateTime
                    .parse((String) timestampValue)
                    .toLocalDateTime();
        } else {
            createdAt = null;
        }
        return new ActivityLogEntries(
                id,
                document.getInteger("employeeId"),
                document.getString("actionType"),
                document.getInteger("accountId"),
                document.getInteger("customerId"),
                details,
                createdAt
        );
    }

    @Override
    public ActivityLogEntries createLog(ActivityLogEntries log) {
        if (log == null) {
            throw new IllegalArgumentException("Activity log cannot be null.");
        }

        if (log.getId() == null || log.getId().isBlank()) {
            log.setId(new ObjectId().toHexString());
        }
        if (log.getCreatedAt() == null) {
            log.setCreatedAt(LocalDateTime.now());
        }
        collection.insertOne(toDocument(log));
        return log;
    }

    @Override
    public Optional<ActivityLogEntries> findLogById(ObjectId logId) {

        if (logId == null) {
            return Optional.empty();
        }
        Document document = collection.find(
                Filters.or(
                        Filters.eq("_id", logId.toHexString()),
                        Filters.eq("_id", logId)
                )
        ).first();

        if (document == null) {
            return Optional.empty();
        }
        return Optional.of(fromDocument(document));
    }

    @Override
    public List<ActivityLogEntries> findLogsByEmployeeId(int employeeId) {
        List<ActivityLogEntries> logs = new ArrayList<>();

        for (Document document : collection.find(
                Filters.eq("employeeId", employeeId)
        )) {
            logs.add(fromDocument(document));
        }
        return logs;
    }

    @Override
    public List<ActivityLogEntries> findLogsByAccountId(int accountId) {
        List<ActivityLogEntries> logs = new ArrayList<>();

        for (Document document : collection.find(
                Filters.eq("accountId", accountId)
        )) {
            logs.add(fromDocument(document));
        }
        return logs;
    }

    @Override
    public List<ActivityLogEntries> findLogsByCustomerId(int customerId) {
        List<ActivityLogEntries> logs = new ArrayList<>();

        for (Document document : collection.find(
                Filters.eq("customerId", customerId)
        )) {
            logs.add(fromDocument(document));
        }
        return logs;
    }

    @Override
    public List<ActivityLogEntries> findLogsByActionType(String actionType) {
        List<ActivityLogEntries> logs = new ArrayList<>();

        for (Document document : collection.find(
                Filters.eq("actionType", actionType)
        )) {
            logs.add(fromDocument(document));
        }
        return logs;
    }

    @Override
    public List<ActivityLogEntries> findAllLogs() {
        List<ActivityLogEntries> logs = new ArrayList<>();

        for (Document document : collection.find()) {
            logs.add(fromDocument(document));
        }
        return logs;
    }
}
