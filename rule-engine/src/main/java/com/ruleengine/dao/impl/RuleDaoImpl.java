package com.ruleengine.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruleengine.dao.RuleDao;
import com.ruleengine.entity.Rule;
import com.ruleengine.entity.RuleAction;
import com.ruleengine.entity.RuleCondition;
import com.ruleengine.mapper.RuleActionMapper;
import com.ruleengine.mapper.RuleConditionMapper;
import com.ruleengine.mapper.RuleMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Rule Data Access Object Implementation
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Repository
public class RuleDaoImpl implements RuleDao {

    private static final Logger logger = LoggerFactory.getLogger(RuleDaoImpl.class);

    @Autowired
    private RuleMapper ruleMapper;

    @Autowired
    private RuleConditionMapper ruleConditionMapper;

    @Autowired
    private RuleActionMapper ruleActionMapper;

    @Override
    public Rule getRuleWithDetails(Long ruleId) {
        Rule rule = ruleMapper.selectById(ruleId);
        if (rule == null) {
            return null;
        }

        List<RuleCondition> conditions = ruleConditionMapper.findByRuleId(ruleId);
        rule.setConditions(conditions);

        List<RuleAction> actions = ruleActionMapper.findByRuleId(ruleId);
        rule.setActions(actions);

        return rule;
    }

    @Override
    public List<Rule> getAllEnabledRulesWithDetails() {
        List<Rule> rules = ruleMapper.findAllEnabled();
        return rules.stream()
                .map(rule -> {
                    List<RuleCondition> conditions = ruleConditionMapper.findByRuleId(rule.getId());
                    rule.setConditions(conditions);

                    List<RuleAction> actions = ruleActionMapper.findByRuleId(rule.getId());
                    rule.setActions(actions);

                    return rule;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRuleWithDetails(Rule rule, List<RuleCondition> conditions, List<RuleAction> actions) {
        ruleMapper.insert(rule);
        Long ruleId = rule.getId();

        if (conditions != null && !conditions.isEmpty()) {
            conditions.forEach(c -> c.setRuleId(ruleId));
            conditions.forEach(ruleConditionMapper::insert);
        }

        if (actions != null && !actions.isEmpty()) {
            actions.forEach(a -> a.setRuleId(ruleId));
            actions.forEach(ruleActionMapper::insert);
        }

        logger.info("Created rule with details: id={}, name={}", ruleId, rule.getName());
        return ruleId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRuleWithDetails(Rule rule, List<RuleCondition> conditions, List<RuleAction> actions) {
        Long ruleId = rule.getId();
        
        ruleMapper.updateById(rule);

        ruleConditionMapper.deleteByRuleId(ruleId);
        if (conditions != null && !conditions.isEmpty()) {
            conditions.forEach(c -> c.setRuleId(ruleId));
            conditions.forEach(ruleConditionMapper::insert);
        }

        ruleActionMapper.deleteByRuleId(ruleId);
        if (actions != null && !actions.isEmpty()) {
            actions.forEach(a -> a.setRuleId(ruleId));
            actions.forEach(ruleActionMapper::insert);
        }

        logger.info("Updated rule with details: id={}, name={}", ruleId, rule.getName());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRuleWithDetails(Long ruleId) {
        ruleConditionMapper.deleteByRuleId(ruleId);
        ruleActionMapper.deleteByRuleId(ruleId);
        ruleMapper.deleteById(ruleId);

        logger.info("Deleted rule with details: id={}", ruleId);
        return true;
    }

    @Override
    public List<Rule> findMatchingRules(Map<String, Object> eventData) {
        List<Rule> rules = ruleMapper.findAllEnabled();
        
        return rules.stream()
                .filter(rule -> {
                    List<RuleCondition> conditions = ruleConditionMapper.findByRuleId(rule.getId());
                    if (conditions == null || conditions.isEmpty()) {
                        return true;
                    }
                    
                    return conditions.stream().allMatch(condition -> {
                        Object value = eventData.get(condition.getField());
                        if (value == null) {
                            return false;
                        }
                        
                        String valueStr = value.toString();
                        String conditionValue = condition.getValue();
                        String operator = condition.getOperator();
                        
                        switch (operator) {
                            case "=":
                                return valueStr.equals(conditionValue);
                            case "!=":
                                return !valueStr.equals(conditionValue);
                            case ">":
                                return compareNumbers(valueStr, conditionValue) > 0;
                            case "<":
                                return compareNumbers(valueStr, conditionValue) < 0;
                            case ">=":
                                return compareNumbers(valueStr, conditionValue) >= 0;
                            case "<=":
                                return compareNumbers(valueStr, conditionValue) <= 0;
                            case "contains":
                                return valueStr.contains(conditionValue);
                            case "regex":
                                return valueStr.matches(conditionValue);
                            default:
                                return false;
                        }
                    });
                })
                .collect(Collectors.toList());
    }

    private int compareNumbers(String str1, String str2) {
        try {
            double num1 = Double.parseDouble(str1);
            double num2 = Double.parseDouble(str2);
            return Double.compare(num1, num2);
        } catch (NumberFormatException e) {
            return str1.compareTo(str2);
        }
    }
}
