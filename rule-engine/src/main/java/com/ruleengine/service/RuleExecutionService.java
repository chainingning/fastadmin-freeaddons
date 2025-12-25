package com.ruleengine.service;

import com.ruleengine.core.Event;
import com.ruleengine.entity.Rule;
import com.ruleengine.entity.EventLog;

import java.util.List;
import java.util.Map;

/**
 * Rule Execution Service Interface
 * 
 * Provides business logic for rule execution
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public interface RuleExecutionService {

    /**
     * Execute a rule with an event
     * 
     * @param rule the rule to execute
     * @param event the event
     * @return execution result
     */
    boolean executeRule(Rule rule, Event event);

    /**
     * Find all matching rules for event data
     * 
     * @param eventData event data as map
     * @return list of matching rules
     */
    List<Rule> findMatchingRules(Map<String, Object> eventData);

    /**
     * Log event execution
     * 
     * @param eventId event ID
     * @param ruleId rule ID
     * @param status execution status
     * @param errorMessage error message if any
     * @param executionTimeMs execution time in milliseconds
     * @return created event log
     */
    EventLog logEventExecution(Long eventId, Long ruleId, String status, 
                                String errorMessage, int executionTimeMs);

    /**
     * Get execution logs for an event
     * 
     * @param eventId event ID
     * @return list of execution logs
     */
    List<EventLog> getEventLogs(Long eventId);

    /**
     * Get execution logs for a rule
     * 
     * @param ruleId rule ID
     * @return list of execution logs
     */
    List<EventLog> getRuleLogs(Long ruleId);

    /**
     * Get execution logs by status
     * 
     * @param status status (SUCCESS, FAILURE)
     * @return list of execution logs
     */
    List<EventLog> getLogsByStatus(String status);
}
