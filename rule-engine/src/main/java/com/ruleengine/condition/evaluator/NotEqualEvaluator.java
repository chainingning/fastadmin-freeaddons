package com.ruleengine.condition.evaluator;

import com.ruleengine.condition.ConditionEvaluator;

/**
 * Not Equal Condition Evaluator
 * 
 * Evaluates not equal condition (field != value)
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class NotEqualEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(Object fieldValue, String conditionValue) {
        if (fieldValue == null) {
            return conditionValue != null;
        }
        return !fieldValue.toString().equals(conditionValue);
    }

    @Override
    public String getOperator() {
        return "!=";
    }
}
