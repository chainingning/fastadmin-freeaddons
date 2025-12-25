package com.ruleengine.condition;

import com.ruleengine.exception.RuleEngineException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Condition Factory (Factory Pattern)
 * 
 * Creates condition evaluators based on operator type
 * Supports dynamic registration of new evaluators
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class ConditionFactory {

    private static final Logger logger = LoggerFactory.getLogger(ConditionFactory.class);
    
    private final Map<String, ConditionEvaluator> evaluators;

    public ConditionFactory(Map<String, ConditionEvaluator> evaluators) {
        this.evaluators = evaluators;
        logger.info("ConditionFactory initialized with {} evaluators", evaluators.size());
    }

    /**
     * Create evaluator for the given operator
     * 
     * @param operator the operator (e.g., "=", ">", "contains")
     * @return condition evaluator
     * @throws RuleEngineException if operator not supported
     */
    public ConditionEvaluator createEvaluator(String operator) {
        ConditionEvaluator evaluator = evaluators.get(operator);
        if (evaluator == null) {
            throw new RuleEngineException("Unsupported condition operator: " + operator);
        }
        return evaluator;
    }

    /**
     * Check if operator is supported
     * 
     * @param operator the operator
     * @return true if supported
     */
    public boolean isSupported(String operator) {
        return evaluators.containsKey(operator);
    }

    /**
     * Register a new condition evaluator
     * 
     * @param operator the operator
     * @param evaluator the evaluator
     */
    public void registerEvaluator(String operator, ConditionEvaluator evaluator) {
        evaluators.put(operator, evaluator);
        logger.info("Registered condition evaluator: {}", operator);
    }

    /**
     * Get all supported operators
     * 
     * @return array of operator names
     */
    public String[] getSupportedOperators() {
        return evaluators.keySet().toArray(new String[0]);
    }
}
