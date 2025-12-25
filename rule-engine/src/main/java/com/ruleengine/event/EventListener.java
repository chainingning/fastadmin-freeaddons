package com.ruleengine.event;

import com.ruleengine.core.Event;

/**
 * Event Listener Interface (Observer Pattern)
 * 
 * Defines the contract for event listeners that observe events
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public interface EventListener {

    /**
     * Handle an event
     * 
     * @param event the event to handle
     */
    void onEvent(Event event);

    /**
     * Get the event name this listener is interested in
     * Returns null to listen to all events
     * 
     * @return the event name or null for all events
     */
    String getEventName();
}
