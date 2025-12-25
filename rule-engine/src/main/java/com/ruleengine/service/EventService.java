package com.ruleengine.service;

import com.ruleengine.entity.RuleEvent;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Event Service Interface
 * 
 * Provides business logic for event management
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public interface EventService {

    /**
     * Create a new event
     * 
     * @param event the event to create
     * @return created event with ID
     */
    RuleEvent createEvent(RuleEvent event);

    /**
     * Get event by ID
     * 
     * @param id event ID
     * @return the event
     */
    RuleEvent getEvent(Long id);

    /**
     * Get events by name
     * 
     * @param eventName event name
     * @return list of events
     */
    List<RuleEvent> getEventsByName(String eventName);

    /**
     * Get events by rule ID
     * 
     * @param ruleId rule ID
     * @return list of events
     */
    List<RuleEvent> getEventsByRuleId(Long ruleId);

    /**
     * Get events by date range
     * 
     * @param startDate start date
     * @param endDate end date
     * @return list of events
     */
    List<RuleEvent> getEventsByDateRange(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Delete an event
     * 
     * @param id event ID
     * @return true if successful
     */
    boolean deleteEvent(Long id);

    /**
     * Delete events older than specified days
     * 
     * @param days number of days
     * @return number of deleted events
     */
    int deleteOldEvents(int days);
}
