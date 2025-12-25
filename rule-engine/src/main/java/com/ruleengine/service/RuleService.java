package com.ruleengine.service;

import com.ruleengine.entity.Rule;
import com.ruleengine.entity.RuleAction;
import com.ruleengine.entity.RuleCondition;

import java.util.List;
import java.util.Map;

/**
 * Rule Service Interface
 * 
 * Provides business logic for rule management
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public interface RuleService {

    /**
     * Create a new rule
     * 
     * @param rule the rule to create
     * @return created rule with ID
     */
    Rule createRule(Rule rule);

    /**
     * Create a rule with conditions and actions
     * 
     * @param rule the rule to create
     * @param conditions list of conditions
     * @param actions list of actions
     * @return created rule with ID
     */
    Rule createRuleWithDetails(Rule rule, List<RuleCondition> conditions, List<RuleAction> actions);

    /**
     * Get rule by ID
     * 
     * @param id rule ID
     * @return the rule
     */
    Rule getRule(Long id);

    /**
     * Get rule with conditions and actions by ID
     * 
     * @param id rule ID
     * @return the rule with details
     */
    Rule getRuleWithDetails(Long id);

    /**
     * Get all rules
     * 
     * @return list of all rules
     */
    List<Rule> getAllRules();

    /**
     * Get all enabled rules
     * 
     * @return list of enabled rules
     */
    List<Rule> getEnabledRules();

    /**
     * Get all enabled rules with conditions and actions
     * 
     * @return list of enabled rules with details
     */
    List<Rule> getEnabledRulesWithDetails();

    /**
     * Update a rule
     * 
     * @param rule the rule to update
     * @return updated rule
     */
    Rule updateRule(Rule rule);

    /**
     * Update a rule with conditions and actions
     * 
     * @param rule the rule to update
     * @param conditions list of conditions (will replace existing)
     * @param actions list of actions (will replace existing)
     * @return updated rule
     */
    Rule updateRuleWithDetails(Rule rule, List<RuleCondition> conditions, List<RuleAction> actions);

    /**
     * Delete a rule
     * 
     * @param id rule ID
     * @return true if successful
     */
    boolean deleteRule(Long id);

    /**
     * Enable a rule
     * 
     * @param id rule ID
     * @return true if successful
     */
    boolean enableRule(Long id);

    /**
     * Disable a rule
     * 
     * @param id rule ID
     * @return true if successful
     */
    boolean disableRule(Long id);

    /**
     * Find rules matching event data
     * 
     * @param eventData event data as map
     * @return list of matching rules
     */
    List<Rule> findMatchingRules(Map<String, Object> eventData);

    /**
     * Search rules by name pattern
     * 
     * @param namePattern name pattern to search
     * @return list of matching rules
     */
    List<Rule> searchRules(String namePattern);
}
