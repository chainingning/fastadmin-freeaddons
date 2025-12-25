package com.ruleengine.condition.evaluator;

import com.ruleengine.condition.ConditionEvaluator;

/**
 * Equal Condition Evaluator
 * 
 * Evaluates equality condition (field = value)
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class EqualEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(Object fieldValue, String conditionValue) {
        if (fieldValue == null) {
            return conditionValue == null;
        }
        return fieldValue.toString().equals(conditionValue);
    }

    @Override
    public String getOperator() {
        return "=";
    }
}
