package com.ruleengine.exception;

/**
 * Rule Not Found Exception
 * 
 * Thrown when a rule with the specified ID is not found
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class RuleNotFoundException extends RuleEngineException {

    private Long ruleId;

    public RuleNotFoundException(Long ruleId) {
        super("Rule not found: " + ruleId);
        this.ruleId = ruleId;
    }

    public RuleNotFoundException(String message) {
        super(message);
    }

    public RuleNotFoundException(Long ruleId, Throwable cause) {
        super("Rule not found: " + ruleId, cause);
        this.ruleId = ruleId;
    }

    public Long getRuleId() {
        return ruleId;
    }
}
