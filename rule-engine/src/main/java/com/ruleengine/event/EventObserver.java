package com.ruleengine.event;

import com.ruleengine.core.Event;
import com.ruleengine.entity.EventLog;
import com.ruleengine.mapper.EventLogMapper;
import com.ruleengine.mapper.RuleEventMapper;
import com.ruleengine.service.EventLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;

/**
 * Event Observer
 * 
 * Observes events and logs them for audit and debugging
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class EventObserver implements EventListener {

    private static final Logger logger = LoggerFactory.getLogger(EventObserver.class);
    
    private final EventDispatcher eventDispatcher;
    private final ObjectMapper objectMapper;

    public EventObserver(EventDispatcher eventDispatcher) {
        this.eventDispatcher = eventDispatcher;
        this.objectMapper = new ObjectMapper();
        this.eventDispatcher.registerListener(this);
        logger.info("EventObserver registered");
    }

    @Override
    public void onEvent(Event event) {
        logger.info("Event observed: {}, data: {}", event.getName(), event.getData());
        
        // Store event in database for audit trail
        // This would require injected dependencies in a real implementation
        try {
            String eventDataJson = objectMapper.writeValueAsString(event.getData());
            logger.debug("Event data JSON: {}", eventDataJson);
        } catch (Exception e) {
            logger.error("Error serializing event data", e);
        }
    }

    @Override
    public String getEventName() {
        return null; // Listen to all events
    }

    /**
     * Stop observing events
     */
    public void stop() {
        eventDispatcher.unregisterListener(this);
        logger.info("EventObserver unregistered");
    }
}
