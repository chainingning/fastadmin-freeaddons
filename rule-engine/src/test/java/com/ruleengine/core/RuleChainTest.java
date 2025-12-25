package com.ruleengine.core;

import com.ruleengine.entity.Rule;
import com.ruleengine.entity.RuleAction;
import com.ruleengine.entity.RuleCondition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Rule Chain Test
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class RuleChainTest {

    private RuleChain ruleChain;

    @BeforeEach
    public void setUp() {
        ruleChain = new RuleChain();
    }

    @Test
    public void testAddRule() {
        Rule rule = createTestRule("Rule1");
        ruleChain.addRule(rule);
        assertEquals(1, ruleChain.execute(createTestEvent()).getRuleResults().size());
    }

    @Test
    public void testExecuteSingleRule_Match() {
        Rule rule = createTestRuleWithCondition("Rule1", "temperature", ">", "25");
        ruleChain.addRule(rule);

        Map<String, Object> data = new HashMap<>();
        data.put("temperature", "30");

        Event event = new Event("test_event", data);
        RuleChain.ChainResult result = ruleChain.execute(new EventContext(event));

        assertTrue(result.isSuccess());
        assertEquals(1, result.getRuleResults().size());
        assertTrue(result.getRuleResults().get(0).isMatch());
    }

    @Test
    public void testExecuteSingleRule_NoMatch() {
        Rule rule = createTestRuleWithCondition("Rule1", "temperature", ">", "50");
        ruleChain.addRule(rule);

        Map<String, Object> data = new HashMap<>();
        data.put("temperature", "30");

        Event event = new Event("test_event", data);
        RuleChain.ChainResult result = ruleChain.execute(new EventContext(event));

        assertTrue(result.isSuccess());
        assertEquals(1, result.getRuleResults().size());
        assertFalse(result.getRuleResults().get(0).isMatch());
    }

    @Test
    public void testExecuteMultipleRules() {
        Rule rule1 = createTestRuleWithCondition("Rule1", "temperature", ">", "25");
        Rule rule2 = createTestRuleWithCondition("Rule2", "humidity", ">", "50");

        ruleChain.addRule(rule1);
        ruleChain.addRule(rule2);

        Map<String, Object> data = new HashMap<>();
        data.put("temperature", "30");
        data.put("humidity", "60");

        Event event = new Event("test_event", data);
        RuleChain.ChainResult result = ruleChain.execute(new EventContext(event));

        assertTrue(result.isSuccess());
        assertEquals(2, result.getRuleResults().size());
        assertTrue(result.getRuleResults().get(0).isMatch());
        assertTrue(result.getRuleResults().get(1).isMatch());
    }

    @Test
    public void testBreakOnMatch() {
        Rule rule1 = createTestRuleWithCondition("Rule1", "temperature", ">", "25");
        Rule rule2 = createTestRuleWithCondition("Rule2", "temperature", ">", "30");

        ruleChain.addRule(rule1);
        ruleChain.addRule(rule2);
        ruleChain.breakOnMatch(true);

        Map<String, Object> data = new HashMap<>();
        data.put("temperature", "35");

        Event event = new Event("test_event", data);
        RuleChain.ChainResult result = ruleChain.execute(new EventContext(event));

        assertTrue(result.isSuccess());
        assertTrue(result.isBroken());
        assertEquals(1, result.getRuleResults().size());
    }

    @Test
    public void testChainWithPredicate() {
        Rule rule1 = createTestRule("Rule1");
        Rule rule2 = createTestRule("Rule2");

        ruleChain.addRule(rule1);
        ruleChain.addRule(rule2, context -> context.getEvent().getData().containsKey("execute"));

        Map<String, Object> data = new HashMap<>();
        data.put("execute", true);

        Event event = new Event("test_event", data);
        RuleChain.ChainResult result = ruleChain.execute(new EventContext(event));

        assertTrue(result.isSuccess());
        assertEquals(2, result.getRuleResults().size());
        assertTrue(result.getRuleResults().get(0).isExecuted());
        assertTrue(result.getRuleResults().get(1).isExecuted());
    }

    @Test
    public void testFluentApi() {
        RuleChain chain = new RuleChain()
                .addRule(createTestRule("Rule1"))
                .addRule(createTestRule("Rule2"))
                .breakOnMatch(true)
                .passContext(false);

        assertNotNull(chain);
    }

    private Rule createTestRule(String name) {
        Rule rule = new Rule();
        rule.setId(1L);
        rule.setName(name);
        rule.setDescription("Test rule");
        rule.setEnabled(true);
        rule.setConditions(new java.util.ArrayList<>());
        rule.setActions(new java.util.ArrayList<>());
        return rule;
    }

    private Rule createTestRuleWithCondition(String name, String field, String operator, String value) {
        Rule rule = createTestRule(name);
        
        RuleCondition condition = new RuleCondition();
        condition.setField(field);
        condition.setOperator(operator);
        condition.setValue(value);
        condition.setSort(1);
        
        rule.setConditions(Arrays.asList(condition));
        return rule;
    }

    private Event createTestEvent() {
        Map<String, Object> data = new HashMap<>();
        data.put("temperature", "25");
        return new Event("test_event", data);
    }
}
