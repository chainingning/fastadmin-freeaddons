package com.ruleengine.action.executor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruleengine.action.ActionExecutor;
import com.ruleengine.core.EventContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Log Action Executor
 * 
 * Writes log messages with support for different log levels
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class LogActionExecutor implements ActionExecutor {

    private static final Logger logger = LoggerFactory.getLogger(LogActionExecutor.class);
    
    private final ObjectMapper objectMapper;

    public LogActionExecutor() {
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void execute(String config, EventContext context) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, Object> configMap = objectMapper.readValue(config, Map.class);
        
        String message = resolveMessage((String) configMap.get("message"), context);
        String level = configMap.containsKey("level") ? 
                ((String) configMap.get("level")).toUpperCase() : "INFO";
        
        if (message == null) {
            message = "No message provided";
        }
        
        switch (level) {
            case "DEBUG":
                logger.debug(message);
                break;
            case "INFO":
                logger.info(message);
                break;
            case "WARN":
            case "WARNING":
                logger.warn(message);
                break;
            case "ERROR":
                logger.error(message);
                break;
            default:
                logger.info(message);
        }
        
        context.put("log_message", message);
        context.put("log_level", level);
    }

    /**
     * Resolve placeholders in message
     * 
     * @param message the message template
     * @param context the event context
     * @return resolved message
     */
    private String resolveMessage(String message, EventContext context) {
        if (message == null) {
            return null;
        }
        
        String resolved = message;
        
        // Replace context data placeholders
        for (String key : context.getContextData().keySet()) {
            String placeholder = "{" + key + "}";
            if (resolved.contains(placeholder)) {
                resolved = resolved.replace(placeholder, 
                        String.valueOf(context.getContextData().get(key)));
            }
        }
        
        // Replace event data placeholders
        if (context.getEvent() != null && context.getEvent().getData() != null) {
            for (String key : context.getEvent().getData().keySet()) {
                String placeholder = "{" + key + "}";
                if (resolved.contains(placeholder)) {
                    resolved = resolved.replace(placeholder, 
                            String.valueOf(context.getEvent().getData().get(key)));
                }
            }
        }
        
        return resolved;
    }

    @Override
    public String getActionType() {
        return "LOG";
    }
}
