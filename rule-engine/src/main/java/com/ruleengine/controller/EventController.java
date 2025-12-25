package com.ruleengine.controller;

import com.ruleengine.core.Event;
import com.ruleengine.core.RuleEngineManager;
import com.ruleengine.entity.RuleEvent;
import com.ruleengine.service.EventService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Event Controller
 * 
 * REST API endpoints for event management and triggering
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/events")
@CrossOrigin(origins = "*")
public class EventController {

    @Autowired
    private EventService eventService;

    @Autowired(required = false)
    private RuleEngineManager ruleEngineManager;

    /**
     * Create a new event
     * 
     * @param event the event to create
     * @return created event
     */
    @PostMapping
    public ResponseEntity<RuleEvent> createEvent(@RequestBody RuleEvent event) {
        RuleEvent created = eventService.createEvent(event);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get event by ID
     * 
     * @param id event ID
     * @return the event
     */
    @GetMapping("/{id}")
    public ResponseEntity<RuleEvent> getEvent(@PathVariable Long id) {
        RuleEvent event = eventService.getEvent(id);
        if (event == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(event);
    }

    /**
     * Get events by name
     * 
     * @param eventName event name
     * @return list of events
     */
    @GetMapping("/by-name/{eventName}")
    public ResponseEntity<List<RuleEvent>> getEventsByName(@PathVariable String eventName) {
        return ResponseEntity.ok(eventService.getEventsByName(eventName));
    }

    /**
     * Get events by rule ID
     * 
     * @param ruleId rule ID
     * @return list of events
     */
    @GetMapping("/by-rule/{ruleId}")
    public ResponseEntity<List<RuleEvent>> getEventsByRuleId(@PathVariable Long ruleId) {
        return ResponseEntity.ok(eventService.getEventsByRuleId(ruleId));
    }

    /**
     * Get events by date range
     * 
     * @param startDate start date (ISO format)
     * @param endDate end date (ISO format)
     * @return list of events
     */
    @GetMapping("/by-date-range")
    public ResponseEntity<List<RuleEvent>> getEventsByDateRange(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        
        LocalDateTime start = LocalDateTime.parse(startDate);
        LocalDateTime end = LocalDateTime.parse(endDate);
        
        return ResponseEntity.ok(eventService.getEventsByDateRange(start, end));
    }

    /**
     * Delete an event
     * 
     * @param id event ID
     * @return success response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
        boolean deleted = eventService.deleteEvent(id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    /**
     * Trigger an event and process through rule engine
     * 
     * @param request event trigger request
     * @return processing result
     */
    @PostMapping("/trigger")
    public ResponseEntity<Map<String, Object>> triggerEvent(@RequestBody EventTriggerRequest request) {
        // Create event
        Event event = new Event(request.getName(), request.getData());
        if (request.getSource() != null) {
            event.setSource(request.getSource());
        }
        if (request.getCorrelationId() != null) {
            event.setCorrelationId(request.getCorrelationId());
        }

        // Process through rule engine
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("eventName", event.getName());
        result.put("eventData", event.getData());
        result.put("source", event.getSource());

        if (ruleEngineManager != null) {
            RuleEngineManager.ExecutionResult executionResult = ruleEngineManager.processEvent(event);
            result.put("success", executionResult.isSuccess());
            result.put("executionTimeMs", executionResult.getExecutionTimeMs());
            result.put("errorMessage", executionResult.getErrorMessage());
            result.put("rulesMatched", executionResult.getRuleResults() != null ? 
                    executionResult.getRuleResults().size() : 0);
            
            if (executionResult.getRuleResults() != null) {
                result.put("ruleResults", executionResult.getRuleResults());
            }
        } else {
            result.put("success", true);
            result.put("message", "Event processed (rule engine not available)");
        }

        return ResponseEntity.ok(result);
    }

    /**
     * Event Trigger Request DTO
     */
    public static class EventTriggerRequest {
        private String name;
        private Map<String, Object> data;
        private String source;
        private String correlationId;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Map<String, Object> getData() {
            return data;
        }

        public void setData(Map<String, Object> data) {
            this.data = data;
        }

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }

        public String getCorrelationId() {
            return correlationId;
        }

        public void setCorrelationId(String correlationId) {
            this.correlationId = correlationId;
        }
    }
}
