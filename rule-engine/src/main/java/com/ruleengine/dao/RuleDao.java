package com.ruleengine.dao;

import com.ruleengine.entity.Rule;
import com.ruleengine.entity.RuleCondition;
import com.ruleengine.entity.RuleAction;

import java.util.List;
import java.util.Map;

/**
 * Rule Data Access Object Interface
 * 
 * Provides complex business logic for rule data access
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public interface RuleDao {

    /**
     * Get rule with all conditions and actions
     * 
     * @param ruleId rule ID
     * @return rule with conditions and actions
     */
    Rule getRuleWithDetails(Long ruleId);

    /**
     * Get all enabled rules with conditions and actions
     * 
     * @return list of enabled rules with details
     */
    List<Rule> getAllEnabledRulesWithDetails();

    /**
     * Create rule with conditions and actions
     * 
     * @param rule rule entity
     * @param conditions list of conditions
     * @param actions list of actions
     * @return created rule ID
     */
    Long createRuleWithDetails(Rule rule, List<RuleCondition> conditions, List<RuleAction> actions);

    /**
     * Update rule with conditions and actions
     * 
     * @param rule rule entity
     * @param conditions list of conditions (will replace existing)
     * @param actions list of actions (will replace existing)
     * @return true if successful
     */
    boolean updateRuleWithDetails(Rule rule, List<RuleCondition> conditions, List<RuleAction> actions);

    /**
     * Delete rule and all related data
     * 
     * @param ruleId rule ID
     * @return true if successful
     */
    boolean deleteRuleWithDetails(Long ruleId);

    /**
     * Find rules matching the event data
     * 
     * @param eventData event data as map
     * @return list of matching rules
     */
    List<Rule> findMatchingRules(Map<String, Object> eventData);
}
