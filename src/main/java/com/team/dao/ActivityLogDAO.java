package com.team.dao;
import com.team.applicationModels.ActivityLogEntries;
import org.bson.types.ObjectId;
import java.util.List;
import java.util.Optional;

public interface ActivityLogDAO {

    //creates a new activity log
    ActivityLogEntries createLog(ActivityLogEntries log);
    Optional<ActivityLogEntries> findLogById(ObjectId logId);
    List<ActivityLogEntries> findLogsByEmployeeId(int employeeId);
    List<ActivityLogEntries> findLogsByAccountId(int accountId);
    List<ActivityLogEntries> findLogsByCustomerId(int customerId);
    List<ActivityLogEntries> findLogsByActionType(String actionType);
    List<ActivityLogEntries> findAllLogs();
}
