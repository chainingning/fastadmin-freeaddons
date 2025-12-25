package com.ruleengine.action;

import com.ruleengine.core.EventContext;

/**
 * Action Executor Interface (Strategy Pattern)
 * 
 * Defines the contract for action execution strategies
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public interface ActionExecutor {

    /**
     * Execute the action
     * 
     * @param config JSON configuration for the action
     * @param context the event context
     * @throws Exception if execution fails
     */
    void execute(String config, EventContext context) throws Exception;

    /**
     * Get the action type this executor handles
     * 
     * @return the action type (e.g., "HTTP", "SQL", "SHELL", "LOG")
     */
    String getActionType();
}
