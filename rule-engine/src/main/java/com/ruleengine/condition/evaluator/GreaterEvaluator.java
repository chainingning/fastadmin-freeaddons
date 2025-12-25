package com.ruleengine.condition.evaluator;

import com.ruleengine.condition.ConditionEvaluator;

/**
 * Greater Than Condition Evaluator
 * 
 * Evaluates greater than condition (field > value)
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class GreaterEvaluator implements ConditionEvaluator {

    @Override
    public boolean evaluate(Object fieldValue, String conditionValue) {
        if (fieldValue == null || conditionValue == null) {
            return false;
        }

        try {
            double fieldNum = Double.parseDouble(fieldValue.toString());
            double conditionNum = Double.parseDouble(conditionValue);
            return fieldNum > conditionNum;
        } catch (NumberFormatException e) {
            return fieldValue.toString().compareTo(conditionValue) > 0;
        }
    }

    @Override
    public String getOperator() {
        return ">";
    }
}
