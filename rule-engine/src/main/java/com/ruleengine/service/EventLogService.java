package com.ruleengine.service;

import com.ruleengine.entity.EventLog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Event Log Service Interface
 * 
 * Provides business logic for event log management
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public interface EventLogService {

    /**
     * Create a new event log
     * 
     * @param log the event log to create
     * @return created event log with ID
     */
    EventLog createEventLog(EventLog log);

    /**
     * Get event log by ID
     * 
     * @param id log ID
     * @return the event log
     */
    EventLog getEventLog(Long id);

    /**
     * Get logs by event ID
     * 
     * @param eventId event ID
     * @return list of logs
     */
    List<EventLog> getLogsByEventId(Long eventId);

    /**
     * Get logs by rule ID
     * 
     * @param ruleId rule ID
     * @return list of logs
     */
    List<EventLog> getLogsByRuleId(Long ruleId);

    /**
     * Get logs by status
     * 
     * @param status status (SUCCESS, FAILURE)
     * @return list of logs
     */
    List<EventLog> getLogsByStatus(String status);

    /**
     * Get logs by date range
     * 
     * @param startDate start date
     * @param endDate end date
     * @return list of logs
     */
    List<EventLog> getLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Delete a log
     * 
     * @param id log ID
     * @return true if successful
     */
    boolean deleteEventLog(Long id);

    /**
     * Delete logs older than specified days
     * 
     * @param days number of days
     * @return number of deleted logs
     */
    int deleteOldLogs(int days);
}
