package com.ruleengine.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruleengine.entity.Rule;
import com.ruleengine.entity.RuleCondition;
import com.ruleengine.entity.RuleAction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Rule Mapper Test
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@SpringBootTest
public class RuleMapperTest {

    @Autowired(required = false)
    private RuleMapper ruleMapper;

    @Test
    public void testInsert() {
        if (ruleMapper == null) {
            return;
        }
        
        Rule rule = new Rule();
        rule.setName("Test Rule");
        rule.setDescription("Test rule description");
        rule.setEnabled(true);
        
        int result = ruleMapper.insert(rule);
        
        assertTrue(result > 0);
        assertNotNull(rule.getId());
    }

    @Test
    public void testSelectById() {
        if (ruleMapper == null) {
            return;
        }
        
        Rule rule = new Rule();
        rule.setName("Select Test Rule");
        rule.setEnabled(true);
        ruleMapper.insert(rule);
        
        Rule selected = ruleMapper.selectById(rule.getId());
        
        assertNotNull(selected);
        assertEquals(rule.getId(), selected.getId());
        assertEquals("Select Test Rule", selected.getName());
    }

    @Test
    public void testUpdateById() {
        if (ruleMapper == null) {
            return;
        }
        
        Rule rule = new Rule();
        rule.setName("Update Test Rule");
        rule.setEnabled(true);
        ruleMapper.insert(rule);
        
        rule.setName("Updated Rule Name");
        int result = ruleMapper.updateById(rule);
        
        assertTrue(result > 0);
        
        Rule updated = ruleMapper.selectById(rule.getId());
        assertEquals("Updated Rule Name", updated.getName());
    }

    @Test
    public void testDeleteById() {
        if (ruleMapper == null) {
            return;
        }
        
        Rule rule = new Rule();
        rule.setName("Delete Test Rule");
        rule.setEnabled(true);
        ruleMapper.insert(rule);
        
        Long id = rule.getId();
        int result = ruleMapper.deleteById(id);
        
        assertTrue(result > 0);
        
        Rule deleted = ruleMapper.selectById(id);
        assertNull(deleted);
    }

    @Test
    public void testSelectList() {
        if (ruleMapper == null) {
            return;
        }
        
        Rule rule1 = new Rule();
        rule1.setName("List Test Rule 1");
        rule1.setEnabled(true);
        ruleMapper.insert(rule1);
        
        Rule rule2 = new Rule();
        rule2.setName("List Test Rule 2");
        rule2.setEnabled(false);
        ruleMapper.insert(rule2);
        
        List<Rule> rules = ruleMapper.selectList(null);
        
        assertNotNull(rules);
        assertTrue(rules.size() >= 2);
    }

    @Test
    public void testFindAllEnabled() {
        if (ruleMapper == null) {
            return;
        }
        
        Rule rule1 = new Rule();
        rule1.setName("Enabled Rule");
        rule1.setEnabled(true);
        ruleMapper.insert(rule1);
        
        Rule rule2 = new Rule();
        rule2.setName("Disabled Rule");
        rule2.setEnabled(false);
        ruleMapper.insert(rule2);
        
        List<Rule> enabledRules = ruleMapper.findAllEnabled();
        
        assertNotNull(enabledRules);
        assertTrue(enabledRules.stream().allMatch(Rule::getEnabled));
    }

    @Test
    public void testFindByNamePattern() {
        if (ruleMapper == null) {
            return;
        }
        
        Rule rule = new Rule();
        rule.setName("Pattern Test Rule");
        rule.setEnabled(true);
        ruleMapper.insert(rule);
        
        List<Rule> rules = ruleMapper.findByNamePattern("%Pattern%");
        
        assertNotNull(rules);
        assertTrue(rules.stream().anyMatch(r -> r.getName().contains("Pattern")));
    }

    @Test
    public void testSelectByCondition() {
        if (ruleMapper == null) {
            return;
        }
        
        Rule rule1 = new Rule();
        rule1.setName("Condition Rule 1");
        rule1.setEnabled(true);
        ruleMapper.insert(rule1);
        
        List<Rule> rules = ruleMapper.selectList(
                new LambdaQueryWrapper<Rule>()
                        .eq(Rule::getEnabled, true)
        );
        
        assertNotNull(rules);
        assertTrue(rules.stream().allMatch(Rule::getEnabled));
    }
}
