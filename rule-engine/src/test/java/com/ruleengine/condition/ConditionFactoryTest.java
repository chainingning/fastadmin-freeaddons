package com.ruleengine.condition;

import com.ruleengine.condition.evaluator.EqualEvaluator;
import com.ruleengine.condition.evaluator.GreaterEvaluator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Condition Factory Test
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class ConditionFactoryTest {

    private ConditionFactory conditionFactory;

    @BeforeEach
    public void setUp() {
        Map<String, ConditionEvaluator> evaluators = new HashMap<>();
        evaluators.put("=", new EqualEvaluator());
        evaluators.put(">", new GreaterEvaluator());
        conditionFactory = new ConditionFactory(evaluators);
    }

    @Test
    public void testCreateEvaluator_Equal() {
        ConditionEvaluator evaluator = conditionFactory.createEvaluator("=");
        assertNotNull(evaluator);
        assertEquals("=", evaluator.getOperator());
    }

    @Test
    public void testCreateEvaluator_Greater() {
        ConditionEvaluator evaluator = conditionFactory.createEvaluator(">");
        assertNotNull(evaluator);
        assertEquals(">", evaluator.getOperator());
    }

    @Test
    public void testCreateEvaluator_UnsupportedOperator() {
        assertThrows(Exception.class, () -> conditionFactory.createEvaluator("unsupported"));
    }

    @Test
    public void testIsSupported() {
        assertTrue(conditionFactory.isSupported("="));
        assertTrue(conditionFactory.isSupported(">"));
        assertFalse(conditionFactory.isSupported("unsupported"));
    }

    @Test
    public void testGetSupportedOperators() {
        String[] operators = conditionFactory.getSupportedOperators();
        assertNotNull(operators);
        assertTrue(operators.length >= 2);
    }

    @Test
    public void testRegisterEvaluator() {
        ConditionEvaluator newEvaluator = new EqualEvaluator();
        conditionFactory.registerEvaluator("NEW_OP", newEvaluator);
        assertTrue(conditionFactory.isSupported("NEW_OP"));
        assertSame(newEvaluator, conditionFactory.createEvaluator("NEW_OP"));
    }
}
