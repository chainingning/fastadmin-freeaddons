package com.ruleengine.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

/**
 * Health Check Controller
 * 
 * Provides health check endpoints
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api")
public class HealthController {

    @Autowired(required = false)
    private DataSource dataSource;

    /**
     * Health check endpoint
     * 
     * @return health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("application", "rule-engine");
        
        // Check database connection
        if (dataSource != null) {
            try (Connection conn = dataSource.getConnection()) {
                health.put("database", "UP");
                health.put("databaseUrl", dataSource.getConnection().getMetaData().getURL());
            } catch (Exception e) {
                health.put("database", "DOWN");
                health.put("databaseError", e.getMessage());
            }
        } else {
            health.put("database", "NOT_CONFIGURED");
        }
        
        return ResponseEntity.ok(health);
    }

    /**
     * Info endpoint
     * 
     * @return application info
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> info() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "Rule Engine");
        info.put("version", "1.0.0");
        info.put("description", "A flexible rule engine based on Spring Boot and MyBatis");
        info.put("javaVersion", System.getProperty("java.version"));
        
        return ResponseEntity.ok(info);
    }
}
