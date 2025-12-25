package com.ruleengine.controller;

import com.ruleengine.core.Event;
import com.ruleengine.core.RuleEngineManager;
import com.ruleengine.entity.Rule;
import com.ruleengine.entity.RuleAction;
import com.ruleengine.entity.RuleCondition;
import com.ruleengine.service.RuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Rule Controller
 * 
 * REST API endpoints for rule management and execution
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/rules")
@CrossOrigin(origins = "*")
public class RuleController {

    @Autowired
    private RuleService ruleService;

    @Autowired(required = false)
    private RuleEngineManager ruleEngineManager;

    /**
     * Create a new rule
     * 
     * @param rule the rule to create
     * @return created rule
     */
    @PostMapping
    public ResponseEntity<Rule> createRule(@RequestBody Rule rule) {
        Rule created = ruleService.createRule(rule);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Create a rule with conditions and actions
     * 
     * @param request request containing rule, conditions, and actions
     * @return created rule
     */
    @PostMapping("/with-details")
    public ResponseEntity<Rule> createRuleWithDetails(@RequestBody RuleDetailRequest request) {
        Rule created = ruleService.createRuleWithDetails(
                request.getRule(),
                request.getConditions(),
                request.getActions()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get rule by ID
     * 
     * @param id rule ID
     * @return the rule
     */
    @GetMapping("/{id}")
    public ResponseEntity<Rule> getRule(@PathVariable Long id) {
        Rule rule = ruleService.getRule(id);
        if (rule == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rule);
    }

    /**
     * Get rule with conditions and actions by ID
     * 
     * @param id rule ID
     * @return the rule with details
     */
    @GetMapping("/{id}/details")
    public ResponseEntity<Rule> getRuleWithDetails(@PathVariable Long id) {
        Rule rule = ruleService.getRuleWithDetails(id);
        if (rule == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(rule);
    }

    /**
     * Get all rules
     * 
     * @return list of all rules
     */
    @GetMapping
    public ResponseEntity<List<Rule>> getAllRules() {
        return ResponseEntity.ok(ruleService.getAllRules());
    }

    /**
     * Get all enabled rules
     * 
     * @return list of enabled rules
     */
    @GetMapping("/enabled")
    public ResponseEntity<List<Rule>> getEnabledRules() {
        return ResponseEntity.ok(ruleService.getEnabledRules());
    }

    /**
     * Get all enabled rules with conditions and actions
     * 
     * @return list of enabled rules with details
     */
    @GetMapping("/enabled/details")
    public ResponseEntity<List<Rule>> getEnabledRulesWithDetails() {
        return ResponseEntity.ok(ruleService.getEnabledRulesWithDetails());
    }

    /**
     * Update a rule
     * 
     * @param id rule ID
     * @param rule the rule to update
     * @return updated rule
     */
    @PutMapping("/{id}")
    public ResponseEntity<Rule> updateRule(@PathVariable Long id, @RequestBody Rule rule) {
        Rule existing = ruleService.getRule(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        
        rule.setId(id);
        Rule updated = ruleService.updateRule(rule);
        return ResponseEntity.ok(updated);
    }

    /**
     * Update a rule with conditions and actions
     * 
     * @param id rule ID
     * @param request request containing rule, conditions, and actions
     * @return updated rule
     */
    @PutMapping("/{id}/details")
    public ResponseEntity<Rule> updateRuleWithDetails(@PathVariable Long id, @RequestBody RuleDetailRequest request) {
        Rule existing = ruleService.getRule(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        
        request.getRule().setId(id);
        Rule updated = ruleService.updateRuleWithDetails(
                request.getRule(),
                request.getConditions(),
                request.getActions()
        );
        return ResponseEntity.ok(updated);
    }

    /**
     * Delete a rule
     * 
     * @param id rule ID
     * @return success response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        boolean deleted = ruleService.deleteRule(id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }

    /**
     * Enable a rule
     * 
     * @param id rule ID
     * @return success response
     */
    @PostMapping("/{id}/enable")
    public ResponseEntity<Void> enableRule(@PathVariable Long id) {
        boolean enabled = ruleService.enableRule(id);
        if (!enabled) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }

    /**
     * Disable a rule
     * 
     * @param id rule ID
     * @return success response
     */
    @PostMapping("/{id}/disable")
    public ResponseEntity<Void> disableRule(@PathVariable Long id) {
        boolean disabled = ruleService.disableRule(id);
        if (!disabled) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok().build();
    }

    /**
     * Search rules by name pattern
     * 
     * @param pattern name pattern
     * @return list of matching rules
     */
    @GetMapping("/search")
    public ResponseEntity<List<Rule>> searchRules(@RequestParam String pattern) {
        return ResponseEntity.ok(ruleService.searchRules(pattern));
    }

    /**
     * Find rules matching event data
     * 
     * @param data event data as JSON
     * @return list of matching rules
     */
    @PostMapping("/matching")
    public ResponseEntity<List<Rule>> findMatchingRules(@RequestBody Map<String, Object> data) {
        return ResponseEntity.ok(ruleService.findMatchingRules(data));
    }

    /**
     * Execute a rule
     * 
     * @param id rule ID
     * @param eventData event data
     * @return execution result
     */
    @PostMapping("/{id}/execute")
    public ResponseEntity<Map<String, Object>> executeRule(
            @PathVariable Long id,
            @RequestBody Map<String, Object> eventData) {
        
        Rule rule = ruleService.getRule(id);
        if (rule == null) {
            return ResponseEntity.notFound().build();
        }
        
        Event event = new Event("manual_execution", eventData);
        
        Map<String, Object> result = new HashMap<>();
        result.put("ruleId", id);
        result.put("ruleName", rule.getName());
        result.put("eventName", event.getName());
        
        if (ruleEngineManager != null) {
            RuleEngineManager.ExecutionResult executionResult = ruleEngineManager.processEvent(event);
            result.put("success", executionResult.isSuccess());
            result.put("executionTimeMs", executionResult.getExecutionTimeMs());
            result.put("errorMessage", executionResult.getErrorMessage());
        } else {
            result.put("success", true);
            result.put("message", "Rule execution service not available");
        }
        
        return ResponseEntity.ok(result);
    }

    /**
     * Rule Detail Request DTO
     */
    public static class RuleDetailRequest {
        private Rule rule;
        private List<RuleCondition> conditions;
        private List<RuleAction> actions;

        public Rule getRule() {
            return rule;
        }

        public void setRule(Rule rule) {
            this.rule = rule;
        }

        public List<RuleCondition> getConditions() {
            return conditions;
        }

        public void setConditions(List<RuleCondition> conditions) {
            this.conditions = conditions;
        }

        public List<RuleAction> getActions() {
            return actions;
        }

        public void setActions(List<RuleAction> actions) {
            this.actions = actions;
        }
    }
}
