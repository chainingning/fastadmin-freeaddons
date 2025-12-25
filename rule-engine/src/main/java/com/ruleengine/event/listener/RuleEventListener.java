package com.ruleengine.event.listener;

import com.ruleengine.core.Event;
import com.ruleengine.core.EventContext;
import com.ruleengine.core.RuleEngineManager;
import com.ruleengine.event.EventListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Rule Event Listener
 * 
 * Listens for events and processes them through the rule engine
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class RuleEventListener implements EventListener {

    private static final Logger logger = LoggerFactory.getLogger(RuleEventListener.class);

    @Override
    public void onEvent(Event event) {
        logger.info("RuleEventListener received event: {}", event.getName());
        
        try {
            RuleEngineManager manager = RuleEngineManager.getInstance();
            RuleEngineManager.ExecutionResult result = manager.processEvent(event);
            
            if (result.isSuccess()) {
                logger.info("Event processed successfully: {}, executionTimeMs={}, rulesMatched={}", 
                        event.getName(), result.getExecutionTimeMs(), 
                        result.getRuleResults() != null ? result.getRuleResults().size() : 0);
            } else {
                logger.error("Event processing failed: {}, error={}", 
                        event.getName(), result.getErrorMessage());
            }
            
        } catch (Exception e) {
            logger.error("Error processing event through rule engine: {}", event.getName(), e);
        }
    }

    @Override
    public String getEventName() {
        return null; // Listen to all events
    }
}
