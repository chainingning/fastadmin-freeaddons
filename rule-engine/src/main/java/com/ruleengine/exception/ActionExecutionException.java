package com.ruleengine.exception;

/**
 * Action Execution Exception
 * 
 * Thrown when an action execution fails
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class ActionExecutionException extends RuleEngineException {

    private String actionType;

    public ActionExecutionException(String message) {
        super(message);
    }

    public ActionExecutionException(String message, Throwable cause) {
        super(message, cause);
    }

    public ActionExecutionException(String actionType, String message) {
        super(message);
        this.actionType = actionType;
    }

    public ActionExecutionException(String actionType, String message, Throwable cause) {
        super(message, cause);
        this.actionType = actionType;
    }

    public String getActionType() {
        return actionType;
    }
}
