package com.ruleengine.core;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Event Class
 * 
 * Represents an event that can trigger rule execution
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Data
public class Event {

    private String name;
    private Map<String, Object> data;
    private String source;
    private String correlationId;
    private LocalDateTime timestamp;
    private Map<String, Object> metadata;

    public Event() {
        this.data = new HashMap<>();
        this.metadata = new HashMap<>();
        this.timestamp = LocalDateTime.now();
    }

    public Event(String name) {
        this();
        this.name = name;
    }

    public Event(String name, Map<String, Object> data) {
        this();
        this.name = name;
        if (data != null) {
            this.data.putAll(data);
        }
    }

    /**
     * Add data to event
     * 
     * @param key the key
     * @param value the value
     * @return this event for fluent API
     */
    public Event withData(String key, Object value) {
        this.data.put(key, value);
        return this;
    }

    /**
     * Add metadata to event
     * 
     * @param key the key
     * @param value the value
     * @return this event for fluent API
     */
    public Event withMetadata(String key, Object value) {
        this.metadata.put(key, value);
        return this;
    }

    /**
     * Get data value as string
     * 
     * @param key the key
     * @return the value as string
     */
    public String getDataAsString(String key) {
        Object value = data.get(key);
        return value != null ? value.toString() : null;
    }

    /**
     * Get data value as integer
     * 
     * @param key the key
     * @return the value as integer
     */
    public Integer getDataAsInt(String key) {
        Object value = data.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return null;
    }

    /**
     * Get data value as double
     * 
     * @param key the key
     * @return the value as double
     */
    public Double getDataAsDouble(String key) {
        Object value = data.get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return null;
    }

    /**
     * Get data value as boolean
     * 
     * @param key the key
     * @return the value as boolean
     */
    public Boolean getDataAsBoolean(String key) {
        Object value = data.get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof String) {
            return Boolean.parseBoolean((String) value);
        }
        return null;
    }
}
