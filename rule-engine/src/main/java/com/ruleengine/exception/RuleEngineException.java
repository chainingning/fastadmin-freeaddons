package com.ruleengine.exception;

/**
 * Base Rule Engine Exception
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class RuleEngineException extends RuntimeException {

    private String errorCode;

    public RuleEngineException(String message) {
        super(message);
    }

    public RuleEngineException(String message, Throwable cause) {
        super(message, cause);
    }

    public RuleEngineException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public RuleEngineException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
