package com.ruleengine.condition.evaluator;

import com.ruleengine.condition.ConditionEvaluator;

/**
 * Regular Expression Condition Evaluator
 * 
 * Evaluates regex match condition (field matches pattern)
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class RegexEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(Object fieldValue, String conditionValue) {
        if (fieldValue == null || conditionValue == null) {
            return false;
        }
        try {
            return fieldValue.toString().matches(conditionValue);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String getOperator() {
        return "regex";
    }
}
