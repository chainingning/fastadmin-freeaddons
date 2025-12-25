package com.ruleengine.core;

import java.util.HashMap;
import java.util.Map;

/**
 * Event Context Class
 * 
 * Holds context information during event processing,
 * allows data to be shared between rules in a chain
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class EventContext {

    private final Event event;
    private Map<String, Object> contextData;
    private boolean continueChain;
    private Map<String, Object> metadata;

    public EventContext(Event event) {
        this.event = event;
        this.contextData = new HashMap<>();
        this.metadata = new HashMap<>();
        this.continueChain = true;
    }

    /**
     * Get the event
     * 
     * @return the event
     */
    public Event getEvent() {
        return event;
    }

    /**
     * Get context data
     * 
     * @return context data map
     */
    public Map<String, Object> getContextData() {
        return contextData;
    }

    /**
     * Get metadata
     * 
     * @return metadata map
     */
    public Map<String, Object> getMetadata() {
        return metadata;
    }

    /**
     * Put value into context
     * 
     * @param key the key
     * @param value the value
     */
    public void put(String key, Object value) {
        contextData.put(key, value);
    }

    /**
     * Get value from context
     * 
     * @param key the key
     * @return the value
     */
    public Object get(String key) {
        return contextData.get(key);
    }

    /**
     * Get value from context with default
     * 
     * @param key the key
     * @param defaultValue default value if not found
     * @return the value or default
     */
    public Object get(String key, Object defaultValue) {
        return contextData.getOrDefault(key, defaultValue);
    }

    /**
     * Check if key exists in context
     * 
     * @param key the key
     * @return true if key exists
     */
    public boolean containsKey(String key) {
        return contextData.containsKey(key);
    }

    /**
     * Remove value from context
     * 
     * @param key the key
     * @return the removed value
     */
    public Object remove(String key) {
        return contextData.remove(key);
    }

    /**
     * Put value into metadata
     * 
     * @param key the key
     * @param value the value
     */
    public void putMetadata(String key, Object value) {
        metadata.put(key, value);
    }

    /**
     * Get value from metadata
     * 
     * @param key the key
     * @return the value
     */
    public Object getMetadata(String key) {
        return metadata.get(key);
    }

    /**
     * Check if chain should continue
     * 
     * @return true to continue chain
     */
    public boolean isContinueChain() {
        return continueChain;
    }

    /**
     * Set whether to continue chain
     * 
     * @param continueChain true to continue
     */
    public void setContinueChain(boolean continueChain) {
        this.continueChain = continueChain;
    }

    /**
     * Stop chain execution
     */
    public void stopChain() {
        this.continueChain = false;
    }

    /**
     * Get a value from context or event data
     * Searches context first, then event data
     * 
     * @param key the key
     * @return the value
     */
    public Object getValue(String key) {
        if (contextData.containsKey(key)) {
            return contextData.get(key);
        }
        return event.getData().get(key);
    }

    /**
     * Get a value as string
     * 
     * @param key the key
     * @return the value as string
     */
    public String getValueAsString(String key) {
        Object value = getValue(key);
        return value != null ? value.toString() : null;
    }

    /**
     * Get a value as integer
     * 
     * @param key the key
     * @return the value as integer
     */
    public Integer getValueAsInt(String key) {
        Object value = getValue(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return null;
    }

    /**
     * Get a value as double
     * 
     * @param key the key
     * @return the value as double
     */
    public Double getValueAsDouble(String key) {
        Object value = getValue(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return null;
    }

    /**
     * Get a value as boolean
     * 
     * @param key the key
     * @return the value as boolean
     */
    public Boolean getValueAsBoolean(String key) {
        Object value = getValue(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof String) {
            return Boolean.parseBoolean((String) value);
        }
        return null;
    }

    /**
     * Clear all context data
     */
    public void clear() {
        contextData.clear();
        metadata.clear();
        continueChain = true;
    }
}
