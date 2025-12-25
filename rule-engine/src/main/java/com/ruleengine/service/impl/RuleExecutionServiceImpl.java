package com.ruleengine.service.impl;

import com.ruleengine.core.Event;
import com.ruleengine.core.EventContext;
import com.ruleengine.dao.RuleDao;
import com.ruleengine.entity.EventLog;
import com.ruleengine.entity.Rule;
import com.ruleengine.mapper.EventLogMapper;
import com.ruleengine.service.RuleExecutionService;
import com.ruleengine.service.RuleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Rule Execution Service Implementation
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Service
public class RuleExecutionServiceImpl implements RuleExecutionService {

    private static final Logger logger = LoggerFactory.getLogger(RuleExecutionServiceImpl.class);

    @Autowired
    private RuleService ruleService;

    @Autowired
    private RuleDao ruleDao;

    @Autowired
    private EventLogMapper eventLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean executeRule(Rule rule, Event event) {
        logger.info("Executing rule: {} for event: {}", rule.getName(), event.getName());
        
        long startTime = System.currentTimeMillis();
        String status = "SUCCESS";
        String errorMessage = null;
        
        try {
            EventContext context = new EventContext(event);
            
            // Get full rule with conditions and actions
            Rule fullRule = ruleService.getRuleWithDetails(rule.getId());
            if (fullRule == null) {
                throw new RuntimeException("Rule not found: " + rule.getId());
            }
            
            // Evaluate conditions
            boolean match = evaluateConditions(fullRule, context);
            
            if (match) {
                // Execute actions
                executeActions(fullRule, context);
            }
            
            int executionTime = (int) (System.currentTimeMillis() - startTime);
            logEventExecution(null, fullRule.getId(), status, errorMessage, executionTime);
            
            return match;
            
        } catch (Exception e) {
            status = "FAILURE";
            errorMessage = e.getMessage();
            logger.error("Error executing rule: {} for event: {}", rule.getName(), event.getName(), e);
            
            int executionTime = (int) (System.currentTimeMillis() - startTime);
            logEventExecution(null, rule.getId(), status, errorMessage, executionTime);
            
            return false;
        }
    }

    @Override
    public List<Rule> findMatchingRules(Map<String, Object> eventData) {
        return ruleDao.findMatchingRules(eventData);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public EventLog logEventExecution(Long eventId, Long ruleId, String status, 
                                       String errorMessage, int executionTimeMs) {
        EventLog log = new EventLog();
        log.setEventId(eventId);
        log.setRuleId(ruleId);
        log.setStatus(status);
        log.setErrorMessage(errorMessage);
        log.setExecutionTimeMs(executionTimeMs);
        
        eventLogMapper.insert(log);
        return log;
    }

    @Override
    public List<EventLog> getEventLogs(Long eventId) {
        return eventLogMapper.findByEventId(eventId);
    }

    @Override
    public List<EventLog> getRuleLogs(Long ruleId) {
        return eventLogMapper.findByRuleId(ruleId);
    }

    @Override
    public List<EventLog> getLogsByStatus(String status) {
        return eventLogMapper.findByStatus(status);
    }

    /**
     * Evaluate all conditions for a rule
     * 
     * @param rule the rule
     * @param context the event context
     * @return true if all conditions match
     */
    private boolean evaluateConditions(Rule rule, EventContext context) {
        if (rule.getConditions() == null || rule.getConditions().isEmpty()) {
            return true;
        }
        
        Map<String, Object> eventData = context.getEvent().getData();
        
        return rule.getConditions().stream().allMatch(condition -> {
            Object fieldValue = eventData.get(condition.getField());
            if (fieldValue == null) {
                return false;
            }
            
            return evaluateCondition(fieldValue, condition.getOperator(), condition.getValue());
        });
    }

    /**
     * Evaluate a single condition
     * 
     * @param fieldValue the field value
     * @param operator the operator
     * @param conditionValue the condition value
     * @return true if condition matches
     */
    private boolean evaluateCondition(Object fieldValue, String operator, String conditionValue) {
        String valueStr = fieldValue.toString();
        
        switch (operator) {
            case "=":
                return valueStr.equals(conditionValue);
            case "!=":
                return !valueStr.equals(conditionValue);
            case ">":
                return compareNumbers(valueStr, conditionValue) > 0;
            case "<":
                return compareNumbers(valueStr, conditionValue) < 0;
            case ">=":
                return compareNumbers(valueStr, conditionValue) >= 0;
            case "<=":
                return compareNumbers(valueStr, conditionValue) <= 0;
            case "contains":
                return valueStr.contains(conditionValue);
            case "regex":
                return valueStr.matches(conditionValue);
            default:
                return false;
        }
    }

    /**
     * Compare two numbers as strings
     * 
     * @param str1 first number string
     * @param str2 second number string
     * @return comparison result
     */
    private int compareNumbers(String str1, String str2) {
        try {
            double num1 = Double.parseDouble(str1);
            double num2 = Double.parseDouble(str2);
            return Double.compare(num1, num2);
        } catch (NumberFormatException e) {
            return str1.compareTo(str2);
        }
    }

    /**
     * Execute rule actions
     * 
     * @param rule the rule
     * @param context the event context
     */
    private void executeActions(Rule rule, EventContext context) {
        if (rule.getActions() == null || rule.getActions().isEmpty()) {
            return;
        }
        
        rule.getActions().forEach(action -> {
            logger.debug("Executing action: type={}, config={}", action.getActionType(), action.getConfig());
            // Action execution would be handled by ActionFactory in real implementation
        });
    }
}
