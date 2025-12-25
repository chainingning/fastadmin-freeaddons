package com.ruleengine.action;

import com.ruleengine.exception.RuleEngineException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Action Factory (Factory Pattern)
 * 
 * Creates action executors based on action type
 * Supports dynamic registration of new executors
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class ActionFactory {

    private static final Logger logger = LoggerFactory.getLogger(ActionFactory.class);
    
    private final Map<String, ActionExecutor> executors;

    public ActionFactory(Map<String, ActionExecutor> executors) {
        this.executors = executors;
        logger.info("ActionFactory initialized with {} executors", executors.size());
    }

    /**
     * Create executor for the given action type
     * 
     * @param actionType the action type (e.g., "HTTP", "SQL", "SHELL", "LOG")
     * @return action executor
     * @throws RuleEngineException if action type not supported
     */
    public ActionExecutor createExecutor(String actionType) {
        ActionExecutor executor = executors.get(actionType);
        if (executor == null) {
            throw new RuleEngineException("Unsupported action type: " + actionType);
        }
        return executor;
    }

    /**
     * Check if action type is supported
     * 
     * @param actionType the action type
     * @return true if supported
     */
    public boolean isSupported(String actionType) {
        return executors.containsKey(actionType);
    }

    /**
     * Register a new action executor
     * 
     * @param actionType the action type
     * @param executor the executor
     */
    public void registerExecutor(String actionType, ActionExecutor executor) {
        executors.put(actionType, executor);
        logger.info("Registered action executor: {}", actionType);
    }

    /**
     * Get all supported action types
     * 
     * @return array of action type names
     */
    public String[] getSupportedActionTypes() {
        return executors.keySet().toArray(new String[0]);
    }
}
