package com.ruleengine.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruleengine.action.ActionFactory;
import com.ruleengine.condition.ConditionFactory;
import com.ruleengine.entity.*;
import com.ruleengine.event.EventDispatcher;
import com.ruleengine.service.RuleExecutionService;
import com.ruleengine.service.RuleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Rule Engine Manager (Singleton Pattern)
 * 
 * Global unique manager for rule execution and event processing
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class RuleEngineManager {

    private static final Logger logger = LoggerFactory.getLogger(RuleEngineManager.class);
    
    private static volatile RuleEngineManager instance;
    
    private final ConditionFactory conditionFactory;
    private final ActionFactory actionFactory;
    private final EventDispatcher eventDispatcher;
    private final RuleExecutionService ruleExecutionService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    private RuleEngineManager(ConditionFactory conditionFactory, 
                             ActionFactory actionFactory,
                             EventDispatcher eventDispatcher,
                             RuleExecutionService ruleExecutionService) {
        this.conditionFactory = conditionFactory;
        this.actionFactory = actionFactory;
        this.eventDispatcher = eventDispatcher;
        this.ruleExecutionService = ruleExecutionService;
        logger.info("RuleEngineManager initialized");
    }
    
    /**
     * Get singleton instance with double-checked locking
     */
    public static RuleEngineManager getInstance(ConditionFactory conditionFactory, 
                                              ActionFactory actionFactory,
                                              EventDispatcher eventDispatcher,
                                              RuleExecutionService ruleExecutionService) {
        if (instance == null) {
            synchronized (RuleEngineManager.class) {
                if (instance == null) {
                    instance = new RuleEngineManager(conditionFactory, actionFactory, 
                                                    eventDispatcher, ruleExecutionService);
                }
            }
        }
        return instance;
    }
    
    /**
     * Get singleton instance
     */
    public static RuleEngineManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("RuleEngineManager not initialized. Call getInstance() with parameters first.");
        }
        return instance;
    }
    
    /**
     * Process an event through the rule engine
     * 
     * @param event the event to process
     * @return execution result
     */
    public ExecutionResult processEvent(Event event) {
        logger.info("Processing event: {}", event.getName());
        
        EventContext context = new EventContext(event);
        long startTime = System.currentTimeMillis();
        
        try {
            List<Rule> rules = ruleExecutionService.findMatchingRules(event.getData());
            logger.info("Found {} matching rules for event: {}", rules.size(), event.getName());
            
            List<ExecutionResult.RuleExecutionResult> ruleResults = new ArrayList<>();
            
            for (Rule rule : rules) {
                RuleExecutionResult ruleResult = executeRule(rule, context);
                ruleResults.add(ruleResult);
                
                if (ruleResult.isMatch() && !context.isContinueChain()) {
                    break;
                }
            }
            
            long executionTime = System.currentTimeMillis() - startTime;
            
            ExecutionResult result = new ExecutionResult();
            result.setSuccess(true);
            result.setExecutionTimeMs(executionTime);
            result.setRuleResults(ruleResults);
            
            eventDispatcher.dispatchEvent(event);
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error processing event: {}", event.getName(), e);
            
            ExecutionResult result = new ExecutionResult();
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
            result.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            
            return result;
        }
    }
    
    /**
     * Execute a single rule
     * 
     * @param rule the rule to execute
     * @param context the event context
     * @return rule execution result
     */
    private RuleExecutionResult executeRule(Rule rule, EventContext context) {
        logger.debug("Executing rule: {}", rule.getName());
        
        RuleExecutionResult result = new RuleExecutionResult();
        result.setRuleId(rule.getId());
        result.setRuleName(rule.getName());
        
        try {
            boolean match = evaluateConditions(rule, context);
            result.setMatch(match);
            
            if (match) {
                executeActions(rule, context);
                result.setActionsExecuted(true);
            }
            
            result.setSuccess(true);
            
        } catch (Exception e) {
            logger.error("Error executing rule: {}", rule.getName(), e);
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
        }
        
        return result;
    }
    
    /**
     * Evaluate all conditions for a rule
     * 
     * @param rule the rule
     * @param context the event context
     * @return true if all conditions match
     */
    private boolean evaluateConditions(Rule rule, EventContext context) {
        List<RuleCondition> conditions = rule.getConditions();
        
        if (conditions == null || conditions.isEmpty()) {
            return true;
        }
        
        Map<String, Object> eventData = context.getEvent().getData();
        
        return conditions.stream().allMatch(condition -> {
            Object fieldValue = eventData.get(condition.getField());
            if (fieldValue == null) {
                logger.debug("Field not found in event data: {}", condition.getField());
                return false;
            }
            
            boolean result = conditionFactory.createEvaluator(condition.getOperator())
                    .evaluate(fieldValue, condition.getValue());
            
            logger.debug("Condition evaluation: field={}, operator={}, value={}, result={}", 
                        condition.getField(), condition.getOperator(), condition.getValue(), result);
            
            return result;
        });
    }
    
    /**
     * Execute all actions for a rule
     * 
     * @param rule the rule
     * @param context the event context
     */
    private void executeActions(Rule rule, EventContext context) {
        List<RuleAction> actions = rule.getActions();
        
        if (actions == null || actions.isEmpty()) {
            return;
        }
        
        actions.forEach(action -> {
            try {
                actionFactory.createExecutor(action.getActionType())
                        .execute(action.getConfig(), context);
            } catch (Exception e) {
                logger.error("Error executing action: type={}", action.getActionType(), e);
            }
        });
    }
    
    /**
     * Execution Result class
     */
    public static class ExecutionResult {
        private boolean success;
        private String errorMessage;
        private long executionTimeMs;
        private List<RuleExecutionResult> ruleResults;
        
        public boolean isSuccess() {
            return success;
        }
        
        public void setSuccess(boolean success) {
            this.success = success;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
        
        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
        
        public long getExecutionTimeMs() {
            return executionTimeMs;
        }
        
        public void setExecutionTimeMs(long executionTimeMs) {
            this.executionTimeMs = executionTimeMs;
        }
        
        public List<RuleExecutionResult> getRuleResults() {
            return ruleResults;
        }
        
        public void setRuleResults(List<RuleExecutionResult> ruleResults) {
            this.ruleResults = ruleResults;
        }
    }
    
    /**
     * Rule Execution Result class
     */
    public static class RuleExecutionResult {
        private Long ruleId;
        private String ruleName;
        private boolean match;
        private boolean actionsExecuted;
        private boolean success;
        private String errorMessage;
        
        public Long getRuleId() {
            return ruleId;
        }
        
        public void setRuleId(Long ruleId) {
            this.ruleId = ruleId;
        }
        
        public String getRuleName() {
            return ruleName;
        }
        
        public void setRuleName(String ruleName) {
            this.ruleName = ruleName;
        }
        
        public boolean isMatch() {
            return match;
        }
        
        public void setMatch(boolean match) {
            this.match = match;
        }
        
        public boolean isActionsExecuted() {
            return actionsExecuted;
        }
        
        public void setActionsExecuted(boolean actionsExecuted) {
            this.actionsExecuted = actionsExecuted;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public void setSuccess(boolean success) {
            this.success = success;
        }
        
        public String getErrorMessage() {
            return errorMessage;
        }
        
        public void setErrorMessage(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
