package com.ruleengine;

import com.ruleengine.action.ActionFactory;
import com.ruleengine.action.executor.LogActionExecutor;
import com.ruleengine.command.Command;
import com.ruleengine.command.CommandExecutor;
import com.ruleengine.command.RuleExecuteCommand;
import com.ruleengine.condition.ConditionFactory;
import com.ruleengine.condition.evaluator.EqualEvaluator;
import com.ruleengine.condition.evaluator.GreaterEvaluator;
import com.ruleengine.core.Event;
import com.ruleengine.core.EventContext;
import com.ruleengine.core.RuleEngineManager;
import com.ruleengine.entity.*;
import com.ruleengine.event.EventDispatcher;
import com.ruleengine.service.RuleExecutionService;
import com.ruleengine.service.RuleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Rule Engine Integration Test
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
@SpringBootTest
public class RuleEngineIntegrationTest {

    @Autowired(required = false)
    private RuleService ruleService;

    @Autowired(required = false)
    private RuleExecutionService ruleExecutionService;

    @Test
    public void testConditionFactory() {
        Map<String, com.ruleengine.condition.ConditionEvaluator> evaluators = new HashMap<>();
        evaluators.put("=", new com.ruleengine.condition.evaluator.EqualEvaluator());
        evaluators.put(">", new com.ruleengine.condition.evaluator.GreaterEvaluator());
        
        ConditionFactory factory = new ConditionFactory(evaluators);
        
        com.ruleengine.condition.ConditionEvaluator evaluator = factory.createEvaluator("=");
        assertNotNull(evaluator);
        assertEquals("=", evaluator.getOperator());
    }

    @Test
    public void testActionFactory() {
        Map<String, com.ruleengine.action.ActionExecutor> executors = new HashMap<>();
        executors.put("LOG", new LogActionExecutor());
        
        ActionFactory factory = new ActionFactory(executors);
        
        com.ruleengine.action.ActionExecutor executor = factory.createExecutor("LOG");
        assertNotNull(executor);
        assertEquals("LOG", executor.getActionType());
    }

    @Test
    public void testEventCreation() {
        Map<String, Object> data = new HashMap<>();
        data.put("temperature", 25.5);
        data.put("humidity", 60);
        data.put("device_id", "sensor_001");
        
        Event event = new Event("temperature_update", data);
        
        assertEquals("temperature_update", event.getName());
        assertEquals(3, event.getData().size());
        assertEquals(25.5, event.getDataAsDouble("temperature"));
        assertEquals(60, event.getDataAsInt("humidity"));
        assertEquals("sensor_001", event.getDataAsString("device_id"));
    }

    @Test
    public void testEventContext() {
        Event event = new Event("test_event");
        EventContext context = new EventContext(event);
        
        context.put("custom_key", "custom_value");
        
        assertEquals("custom_value", context.get("custom_key"));
        assertTrue(context.containsKey("custom_key"));
    }

    @Test
    public void testConditionEvaluation() {
        EqualEvaluator evaluator = new EqualEvaluator();
        
        assertTrue(evaluator.evaluate("test", "test"));
        assertFalse(evaluator.evaluate("test", "other"));
    }

    @Test
    public void testGreaterConditionEvaluation() {
        GreaterEvaluator evaluator = new GreaterEvaluator();
        
        assertTrue(evaluator.evaluate("30", "25"));
        assertFalse(evaluator.evaluate("20", "25"));
    }

    @Test
    public void testLogActionExecutor() throws Exception {
        LogActionExecutor executor = new LogActionExecutor();
        
        String config = "{\"message\": \"Test log message\", \"level\": \"INFO\"}";
        Event event = new Event("test_event", Map.of("value", "123"));
        EventContext context = new EventContext(event);
        
        executor.execute(config, context);
        
        assertNotNull(context.get("log_message"));
        assertEquals("INFO", context.get("log_level"));
    }

    @Test
    public void testRuleEntity() {
        Rule rule = new Rule();
        rule.setName("Test Rule");
        rule.setDescription("Test description");
        rule.setEnabled(true);
        
        RuleCondition condition = new RuleCondition();
        condition.setField("temperature");
        condition.setOperator(">");
        condition.setValue("25");
        condition.setSort(1);
        
        RuleAction action = new RuleAction();
        action.setActionType("LOG");
        action.setConfig("{\"message\": \"Alert\"}");
        action.setSort(1);
        
        rule.setConditions(Arrays.asList(condition));
        rule.setActions(Arrays.asList(action));
        
        assertEquals("Test Rule", rule.getName());
        assertEquals(1, rule.getConditions().size());
        assertEquals(1, rule.getActions().size());
    }

    @Test
    public void testJsonUtils() throws Exception {
        Map<String, Object> data = new HashMap<>();
        data.put("key1", "value1");
        data.put("key2", 123);
        
        String json = com.ruleengine.util.JsonUtils.toJson(data);
        assertNotNull(json);
        
        Map<String, Object> result = com.ruleengine.util.JsonUtils.toMap(json);
        assertEquals(2, result.size());
        assertEquals("value1", result.get("key1"));
        assertEquals(123, result.get("key2"));
    }

    @Test
    public void testExpressionEvaluator() throws Exception {
        boolean result = com.ruleengine.util.ExpressionEvaluator.evaluateBoolean("10 > 5");
        assertTrue(result);
        
        result = com.ruleengine.util.ExpressionEvaluator.evaluateBoolean("10 < 5");
        assertFalse(result);
        
        result = com.ruleengine.util.ExpressionEvaluator.evaluateBoolean("'test' == 'test'");
        assertTrue(result);
    }

    @Test
    public void testHttpUtils() {
        String baseUrl = "http://example.com/api";
        Map<String, String> params = new HashMap<>();
        params.put("key1", "value1");
        params.put("key2", "value2");
        
        String url = com.ruleengine.util.HttpUtils.buildUrlWithParams(baseUrl, params);
        assertNotNull(url);
        assertTrue(url.contains("key1=value1"));
        assertTrue(url.contains("key2=value2"));
    }

    @Test
    public void testEventDispatcher() throws InterruptedException {
        EventDispatcher dispatcher = new EventDispatcher(java.util.concurrent.Executors.newFixedThreadPool(2));
        
        java.util.concurrent.atomic.AtomicInteger counter = new java.util.concurrent.atomic.AtomicInteger(0);
        
        com.ruleengine.event.EventListener listener = new com.ruleengine.event.EventListener() {
            @Override
            public void onEvent(com.ruleengine.core.Event event) {
                counter.incrementAndGet();
            }

            @Override
            public String getEventName() {
                return "test_event";
            }
        };
        
        dispatcher.registerListener(listener);
        
        Event event = new Event("test_event");
        dispatcher.dispatchEvent(event);
        
        Thread.sleep(100);
        assertEquals(1, counter.get());
    }

    @Test
    public void testRuleExecuteCommand() throws Exception {
        if (ruleExecutionService == null) {
            return;
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("temperature", 30);
        
        Event event = new Event("temperature_update", data);
        
        RuleExecuteCommand command = new RuleExecuteCommand(event, null);
        Command.CommandResult result = command.execute();
        
        assertNotNull(result);
        assertEquals("RULE_EXECUTE", command.getCommandType());
    }

    @Test
    public void testCommandExecutor() {
        Event event = new Event("test_event", Map.of("value", "123"));
        
        CommandExecutor executor = new CommandExecutor(null, 2);
        
        Command command = executor.createRuleExecuteCommand(event);
        assertNotNull(command);
        assertEquals("RULE_EXECUTE", command.getCommandType());
        
        executor.shutdown();
    }

    @Test
    public void testRuleEntities() {
        Rule rule = new Rule();
        rule.setName("Temperature Alert Rule");
        rule.setDescription("Alert when temperature exceeds threshold");
        rule.setEnabled(true);
        
        RuleCondition condition1 = new RuleCondition();
        condition1.setField("temperature");
        condition1.setOperator(">");
        condition1.setValue("30");
        condition1.setSort(1);
        
        RuleCondition condition2 = new RuleCondition();
        condition2.setField("sensor_id");
        condition2.setOperator("=");
        condition2.setValue("sensor_001");
        condition2.setSort(2);
        
        RuleAction action = new RuleAction();
        action.setActionType("LOG");
        action.setConfig("{\"message\": \"Temperature alert! {temperature}\", \"level\": \"WARN\"}");
        action.setSort(1);
        
        rule.setConditions(Arrays.asList(condition1, condition2));
        rule.setActions(Arrays.asList(action));
        
        assertEquals(2, rule.getConditions().size());
        assertEquals(1, rule.getActions().size());
        assertTrue(rule.getConditions().get(0).getSort() < rule.getConditions().get(1).getSort());
    }

    @Test
    public void testEventLogEntity() {
        EventLog log = new EventLog();
        log.setEventId(1L);
        log.setRuleId(1L);
        log.setStatus("SUCCESS");
        log.setExecutionTimeMs(150);
        
        assertEquals("SUCCESS", log.getStatus());
        assertEquals(150, log.getExecutionTimeMs());
    }

    @Test
    public void testRuleEventEntity() {
        RuleEvent event = new RuleEvent();
        event.setEventName("temperature_update");
        event.setEventData("{\"temperature\": 35}");
        event.setRuleId(1L);
        
        assertEquals("temperature_update", event.getEventName());
        assertEquals("{\"temperature\": 35}", event.getEventData());
    }
}
