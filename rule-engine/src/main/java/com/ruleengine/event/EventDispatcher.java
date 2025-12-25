package com.ruleengine.event;

import com.ruleengine.core.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

/**
 * Event Dispatcher (Observer Pattern)
 * 
 * Manages event listeners and dispatches events asynchronously
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class EventDispatcher {

    private static final Logger logger = LoggerFactory.getLogger(EventDispatcher.class);
    
    private final Map<String, List<EventListener>> listenersByEvent;
    private final List<EventListener> globalListeners;
    private final Executor executor;

    public EventDispatcher(Executor executor) {
        this.executor = executor;
        this.listenersByEvent = new ConcurrentHashMap<>();
        this.globalListeners = new ArrayList<>();
        logger.info("EventDispatcher initialized");
    }

    /**
     * Register an event listener
     * 
     * @param listener the listener to register
     */
    public void registerListener(EventListener listener) {
        String eventName = listener.getEventName();
        
        if (eventName == null || eventName.isEmpty()) {
            globalListeners.add(listener);
            logger.debug("Registered global event listener: {}", listener.getClass().getSimpleName());
        } else {
            listenersByEvent.computeIfAbsent(eventName, k -> new ArrayList<>()).add(listener);
            logger.debug("Registered event listener for '{}': {}", eventName, listener.getClass().getSimpleName());
        }
    }

    /**
     * Unregister an event listener
     * 
     * @param listener the listener to unregister
     */
    public void unregisterListener(EventListener listener) {
        String eventName = listener.getEventName();
        
        if (eventName == null || eventName.isEmpty()) {
            globalListeners.remove(listener);
            logger.debug("Unregistered global event listener: {}", listener.getClass().getSimpleName());
        } else {
            List<EventListener> listeners = listenersByEvent.get(eventName);
            if (listeners != null) {
                listeners.remove(listener);
                if (listeners.isEmpty()) {
                    listenersByEvent.remove(eventName);
                }
            }
            logger.debug("Unregistered event listener for '{}': {}", eventName, listener.getClass().getSimpleName());
        }
    }

    /**
     * Dispatch an event to all relevant listeners asynchronously
     * 
     * @param event the event to dispatch
     */
    public void dispatchEvent(Event event) {
        logger.debug("Dispatching event: {}", event.getName());
        
        executor.execute(() -> {
            try {
                // Notify global listeners
                for (EventListener listener : globalListeners) {
                    try {
                        listener.onEvent(event);
                    } catch (Exception e) {
                        logger.error("Error in global listener: {}", listener.getClass().getSimpleName(), e);
                    }
                }
                
                // Notify event-specific listeners
                List<EventListener> listeners = listenersByEvent.get(event.getName());
                if (listeners != null) {
                    for (EventListener listener : listeners) {
                        try {
                            listener.onEvent(event);
                        } catch (Exception e) {
                            logger.error("Error in listener for event '{}': {}", 
                                    event.getName(), listener.getClass().getSimpleName(), e);
                        }
                    }
                }
                
                logger.debug("Event dispatched successfully: {}", event.getName());
                
            } catch (Exception e) {
                logger.error("Error dispatching event: {}", event.getName(), e);
            }
        });
    }

    /**
     * Dispatch an event to all relevant listeners synchronously
     * 
     * @param event the event to dispatch
     */
    public void dispatchEventSync(Event event) {
        logger.debug("Dispatching event synchronously: {}", event.getName());
        
        try {
            // Notify global listeners
            for (EventListener listener : globalListeners) {
                try {
                    listener.onEvent(event);
                } catch (Exception e) {
                    logger.error("Error in global listener: {}", listener.getClass().getSimpleName(), e);
                }
            }
            
            // Notify event-specific listeners
            List<EventListener> listeners = listenersByEvent.get(event.getName());
            if (listeners != null) {
                for (EventListener listener : listeners) {
                    try {
                        listener.onEvent(event);
                    } catch (Exception e) {
                        logger.error("Error in listener for event '{}': {}", 
                                event.getName(), listener.getClass().getSimpleName(), e);
                    }
                }
            }
            
            logger.debug("Event dispatched successfully: {}", event.getName());
            
        } catch (Exception e) {
            logger.error("Error dispatching event: {}", event.getName(), e);
        }
    }

    /**
     * Get the number of registered listeners for an event
     * 
     * @param eventName the event name
     * @return number of listeners
     */
    public int getListenerCount(String eventName) {
        List<EventListener> listeners = listenersByEvent.get(eventName);
        return listeners != null ? listeners.size() : 0;
    }

    /**
     * Get the total number of registered listeners
     * 
     * @return total number of listeners
     */
    public int getTotalListenerCount() {
        int count = globalListeners.size();
        for (List<EventListener> listeners : listenersByEvent.values()) {
            count += listeners.size();
        }
        return count;
    }

    /**
     * Clear all listeners
     */
    public void clearListeners() {
        listenersByEvent.clear();
        globalListeners.clear();
        logger.info("Cleared all event listeners");
    }
}
