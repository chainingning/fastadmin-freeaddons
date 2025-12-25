package com.ruleengine.condition;

/**
 * Condition Evaluator Interface (Strategy Pattern)
 * 
 * Defines the contract for condition evaluation strategies
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public interface ConditionEvaluator {

    /**
     * Evaluate if a value matches a condition
     * 
     * @param fieldValue the field value to evaluate
     * @param conditionValue the condition value to compare against
     * @return true if the condition is satisfied
     */
    boolean evaluate(Object fieldValue, String conditionValue);

    /**
     * Get the operator this evaluator handles
     * 
     * @return the operator (e.g., "=", ">", "contains")
     */
    String getOperator();
}
