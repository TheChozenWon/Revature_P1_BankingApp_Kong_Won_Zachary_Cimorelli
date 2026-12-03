package com.team.services;
import java.time.LocalDateTime;
import com.team.applicationModels.ActivityLogEntries;
import com.team.dao.ActivityLogDAO;
import com.team.exceptions.UnauthorizedException;
import com.team.exceptions.ValidationException;

public class ActivityLogService {
    private final ActivityLogDAO activityLogDAO;

    public ActivityLogService(ActivityLogDAO activityLogDAO) {
        if (activityLogDAO == null) {
            throw new IllegalArgumentException("ActivityLogDAO cannot be null.");
        }
        this.activityLogDAO = activityLogDAO;
    }

    //creates an activity log for an employee action.
    public ActivityLogEntries createEmployeeLog(
            Session session,
            String actionType,
            Integer accountId,
            Integer customerId,
            String details)
            throws UnauthorizedException, ValidationException {

        if (session == null) {
            throw new UnauthorizedException("You must be logged in.");
        }
        if (!session.isEmployee()) {
            throw new UnauthorizedException(
                    "Only employees can create employee activity logs.");
        }
        if (actionType == null || actionType.isBlank()) {
            throw new ValidationException("Action type is required.");
        }
        if (accountId == null && customerId == null) {
            throw new ValidationException(
                    "An account ID or customer ID is required.");
        }
        ActivityLogEntries log = new ActivityLogEntries(
                null,
                session.getUserId(),
                actionType.trim().toUpperCase(),
                accountId,
                customerId,
                details,
                LocalDateTime.now()
        );
        return activityLogDAO.createLog(log);
    }

    //finds logs associated with an account.
    public java.util.List<ActivityLogEntries> findLogsByAccountId(
            Session session, int accountId)
            throws UnauthorizedException, ValidationException {

        if (session == null) {
            throw new UnauthorizedException("You must be logged in.");
        }
        if (!session.isEmployee()) {
            throw new UnauthorizedException(
                    "Only employees can view activity logs.");
        }
        if (accountId <= 0) {
            throw new ValidationException("Invalid account ID.");
        }
        return activityLogDAO.findLogsByAccountId(accountId);
    }
}