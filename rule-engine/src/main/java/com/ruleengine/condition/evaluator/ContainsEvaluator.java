package com.ruleengine.condition.evaluator;

import com.ruleengine.condition.ConditionEvaluator;

/**
 * Contains Condition Evaluator
 * 
 * Evaluates contains condition (field contains value)
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class ContainsEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(Object fieldValue, String conditionValue) {
        if (fieldValue == null || conditionValue == null) {
            return false;
        }
        return fieldValue.toString().contains(conditionValue);
    }

    @Override
    public String getOperator() {
        return "contains";
    }
}
