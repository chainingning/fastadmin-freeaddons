package com.ruleengine.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.List;
import java.util.Map;

/**
 * JSON Utility Class
 * 
 * Provides helper methods for JSON serialization and deserialization
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class JsonUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private JsonUtils() {
        // Utility class - prevent instantiation
    }

    /**
     * Convert object to JSON string
     * 
     * @param obj the object to convert
     * @return JSON string
     * @throws JsonProcessingException if conversion fails
     */
    public static String toJson(Object obj) throws JsonProcessingException {
        return objectMapper.writeValueAsString(obj);
    }

    /**
     * Convert object to JSON string (pretty format)
     * 
     * @param obj the object to convert
     * @return JSON string
     * @throws JsonProcessingException if conversion fails
     */
    public static String toPrettyJson(Object obj) throws JsonProcessingException {
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
    }

    /**
     * Convert JSON string to object
     * 
     * @param json the JSON string
     * @param clazz the target class
     * @param <T> the type
     * @return the object
     * @throws JsonProcessingException if conversion fails
     */
    public static <T> T fromJson(String json, Class<T> clazz) throws JsonProcessingException {
        return objectMapper.readValue(json, clazz);
    }

    /**
     * Convert JSON string to Map
     * 
     * @param json the JSON string
     * @return the map
     * @throws JsonProcessingException if conversion fails
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> toMap(String json) throws JsonProcessingException {
        return objectMapper.readValue(json, Map.class);
    }

    /**
     * Convert object to Map
     * 
     * @param obj the object
     * @return the map
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> toMap(Object obj) {
        return objectMapper.convertValue(obj, Map.class);
    }

    /**
     * Convert JSON string to List
     * 
     * @param json the JSON string
     * @return the list
     * @throws JsonProcessingException if conversion fails
     */
    @SuppressWarnings("unchecked")
    public static List<Object> toList(String json) throws JsonProcessingException {
        return objectMapper.readValue(json, List.class);
    }

    /**
     * Get ObjectMapper instance
     * 
     * @return the ObjectMapper
     */
    public static ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    /**
     * Check if a string is valid JSON
     * 
     * @param str the string to check
     * @return true if valid JSON
     */
    public static boolean isValidJson(String str) {
        try {
            objectMapper.readTree(str);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
