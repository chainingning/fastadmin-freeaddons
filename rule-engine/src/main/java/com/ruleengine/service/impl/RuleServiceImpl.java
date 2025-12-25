package com.ruleengine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruleengine.dao.RuleDao;
import com.ruleengine.entity.Rule;
import com.ruleengine.entity.RuleAction;
import com.ruleengine.entity.RuleCondition;
import com.ruleengine.mapper.RuleMapper;
import com.ruleengine.service.RuleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Rule Service Implementation
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@Service
public class RuleServiceImpl implements RuleService {

    private static final Logger logger = LoggerFactory.getLogger(RuleServiceImpl.class);

    @Autowired
    private RuleMapper ruleMapper;

    @Autowired
    private RuleDao ruleDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Rule createRule(Rule rule) {
        ruleMapper.insert(rule);
        logger.info("Created rule: id={}, name={}", rule.getId(), rule.getName());
        return rule;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Rule createRuleWithDetails(Rule rule, List<RuleCondition> conditions, List<RuleAction> actions) {
        Long ruleId = ruleDao.createRuleWithDetails(rule, conditions, actions);
        rule.setId(ruleId);
        rule.setConditions(conditions);
        rule.setActions(actions);
        return rule;
    }

    @Override
    public Rule getRule(Long id) {
        return ruleMapper.selectById(id);
    }

    @Override
    public Rule getRuleWithDetails(Long id) {
        return ruleDao.getRuleWithDetails(id);
    }

    @Override
    public List<Rule> getAllRules() {
        return ruleMapper.selectList(null);
    }

    @Override
    public List<Rule> getEnabledRules() {
        return ruleMapper.selectList(
                new LambdaQueryWrapper<Rule>()
                        .eq(Rule::getEnabled, true)
        );
    }

    @Override
    public List<Rule> getEnabledRulesWithDetails() {
        return ruleDao.getAllEnabledRulesWithDetails();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Rule updateRule(Rule rule) {
        ruleMapper.updateById(rule);
        logger.info("Updated rule: id={}, name={}", rule.getId(), rule.getName());
        return rule;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Rule updateRuleWithDetails(Rule rule, List<RuleCondition> conditions, List<RuleAction> actions) {
        ruleDao.updateRuleWithDetails(rule, conditions, actions);
        rule.setConditions(conditions);
        rule.setActions(actions);
        return rule;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRule(Long id) {
        int deleted = ruleMapper.deleteById(id);
        if (deleted > 0) {
            logger.info("Deleted rule: id={}", id);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean enableRule(Long id) {
        int updated = ruleMapper.update(null,
                new LambdaUpdateWrapper<Rule>()
                        .eq(Rule::getId, id)
                        .set(Rule::getEnabled, true)
        );
        if (updated > 0) {
            logger.info("Enabled rule: id={}", id);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean disableRule(Long id) {
        int updated = ruleMapper.update(null,
                new LambdaUpdateWrapper<Rule>()
                        .eq(Rule::getId, id)
                        .set(Rule::getEnabled, false)
        );
        if (updated > 0) {
            logger.info("Disabled rule: id={}", id);
            return true;
        }
        return false;
    }

    @Override
    public List<Rule> findMatchingRules(Map<String, Object> eventData) {
        return ruleDao.findMatchingRules(eventData);
    }

    @Override
    public List<Rule> searchRules(String namePattern) {
        return ruleMapper.findByNamePattern("%" + namePattern + "%");
    }
}
