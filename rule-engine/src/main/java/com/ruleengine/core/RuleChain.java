package com.ruleengine.core;

import com.ruleengine.entity.Rule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Rule Chain (Chain of Responsibility Pattern)
 * 
 * Processes multiple rules in a chain with context passing
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class RuleChain {

    private static final Logger logger = LoggerFactory.getLogger(RuleChain.class);
    
    private final List<Rule> rules;
    private final List<Predicate<EventContext>> predicates;
    private boolean breakOnMatch;
    private boolean passContext;
    
    public RuleChain() {
        this.rules = new ArrayList<>();
        this.predicates = new ArrayList<>();
        this.breakOnMatch = false;
        this.passContext = true;
    }
    
    /**
     * Add a rule to the chain
     * 
     * @param rule the rule to add
     * @return this chain for fluent API
     */
    public RuleChain addRule(Rule rule) {
        rules.add(rule);
        return this;
    }
    
    /**
     * Add a rule with a custom predicate
     * 
     * @param rule the rule to add
     * @param predicate custom predicate for execution
     * @return this chain for fluent API
     */
    public RuleChain addRule(Rule rule, Predicate<EventContext> predicate) {
        rules.add(rule);
        predicates.add(predicate);
        return this;
    }
    
    /**
     * Set whether to break the chain on first match
     * 
     * @param breakOnMatch true to break on first match
     * @return this chain for fluent API
     */
    public RuleChain breakOnMatch(boolean breakOnMatch) {
        this.breakOnMatch = breakOnMatch;
        return this;
    }
    
    /**
     * Set whether to pass context between rules
     * 
     * @param passContext true to pass context
     * @return this chain for fluent API
     */
    public RuleChain passContext(boolean passContext) {
        this.passContext = passContext;
        return this;
    }
    
    /**
     * Execute the rule chain
     * 
     * @param context the event context
     * @return chain execution result
     */
    public ChainResult execute(EventContext context) {
        logger.info("Executing rule chain with {} rules", rules.size());
        
        ChainResult result = new ChainResult();
        result.setContext(context);
        
        int ruleIndex = 0;
        for (Rule rule : rules) {
            logger.debug("Processing rule in chain: {}", rule.getName());
            
            RuleExecutionResult ruleResult = new RuleExecutionResult();
            ruleResult.setRule(rule);
            ruleResult.setRuleIndex(ruleIndex);
            
            Predicate<EventContext> predicate = null;
            if (ruleIndex < predicates.size()) {
                predicate = predicates.get(ruleIndex);
            }
            
            try {
                boolean shouldExecute = (predicate == null) || predicate.test(context);
                
                if (shouldExecute) {
                    ruleResult.setExecuted(true);
                    boolean match = evaluateRule(rule, context);
                    ruleResult.setMatch(match);
                    
                    if (match) {
                        executeRuleActions(rule, context);
                        ruleResult.setActionsExecuted(true);
                        
                        if (breakOnMatch) {
                            logger.debug("Breaking chain on match at rule: {}", rule.getName());
                            result.setBroken(true);
                            break;
                        }
                    }
                }
                
                ruleResult.setSuccess(true);
                
            } catch (Exception e) {
                logger.error("Error executing rule in chain: {}", rule.getName(), e);
                ruleResult.setSuccess(false);
                ruleResult.setErrorMessage(e.getMessage());
            }
            
            result.addRuleResult(ruleResult);
            
            if (!passContext) {
                context = new EventContext(context.getEvent());
            }
            
            ruleIndex++;
        }
        
        result.setSuccess(true);
        return result;
    }
    
    /**
     * Evaluate rule conditions
     * 
     * @param rule the rule
     * @param context the event context
     * @return true if conditions match
     */
    private boolean evaluateRule(Rule rule, EventContext context) {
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
    private void executeRuleActions(Rule rule, EventContext context) {
        rule.getActions().forEach(action -> {
            logger.debug("Executing action: type={}", action.getActionType());
            // Actions would be executed via ActionFactory in real implementation
        });
    }
    
    /**
     * Chain Result class
     */
    public static class ChainResult {
        private EventContext context;
        private boolean success;
        private boolean broken;
        private List<RuleExecutionResult> ruleResults = new ArrayList<>();
        
        public EventContext getContext() {
            return context;
        }
        
        public void setContext(EventContext context) {
            this.context = context;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public void setSuccess(boolean success) {
            this.success = success;
        }
        
        public boolean isBroken() {
            return broken;
        }
        
        public void setBroken(boolean broken) {
            this.broken = broken;
        }
        
        public List<RuleExecutionResult> getRuleResults() {
            return ruleResults;
        }
        
        public void setRuleResults(List<RuleExecutionResult> ruleResults) {
            this.ruleResults = ruleResults;
        }
        
        public void addRuleResult(RuleExecutionResult result) {
            this.ruleResults.add(result);
        }
    }
    
    /**
     * Rule Execution Result class
     */
    public static class RuleExecutionResult {
        private Rule rule;
        private int ruleIndex;
        private boolean executed;
        private boolean match;
        private boolean actionsExecuted;
        private boolean success;
        private String errorMessage;
        
        public Rule getRule() {
            return rule;
        }
        
        public void setRule(Rule rule) {
            this.rule = rule;
        }
        
        public int getRuleIndex() {
            return ruleIndex;
        }
        
        public void setRuleIndex(int ruleIndex) {
            this.ruleIndex = ruleIndex;
        }
        
        public boolean isExecuted() {
            return executed;
        }
        
        public void setExecuted(boolean executed) {
            this.executed = executed;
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
