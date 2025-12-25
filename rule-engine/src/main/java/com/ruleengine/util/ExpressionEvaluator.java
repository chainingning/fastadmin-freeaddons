package com.ruleengine.util;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.util.Map;

/**
 * Expression Evaluator Utility Class
 * 
 * Evaluates expressions using JavaScript engine
 * Supports basic arithmetic, logical operations, and variable substitution
 * 
 * @author Rule Engine Team
 * @version 1.0.0
 */
public class ExpressionEvaluator {

    private static final ScriptEngine engine = new ScriptEngineManager().getEngineByName("js");

    private ExpressionEvaluator() {
        // Utility class - prevent instantiation
    }

    /**
     * Evaluate a simple expression
     * 
     * @param expression the expression to evaluate
     * @return the result as Object
     * @throws Exception if evaluation fails
     */
    public static Object evaluate(String expression) throws Exception {
        if (expression == null || expression.trim().isEmpty()) {
            return null;
        }
        return engine.eval(expression);
    }

    /**
     * Evaluate a boolean expression
     * 
     * @param expression the expression to evaluate
     * @return the result as boolean
     * @throws Exception if evaluation fails
     */
    public static boolean evaluateBoolean(String expression) throws Exception {
        Object result = evaluate(expression);
        if (result == null) {
            return false;
        }
        if (result instanceof Boolean) {
            return (Boolean) result;
        }
        if (result instanceof Number) {
            return ((Number) result).doubleValue() != 0;
        }
        return Boolean.parseBoolean(result.toString());
    }

    /**
     * Evaluate an expression with variables
     * 
     * @param expression the expression to evaluate
     * @param variables the variables to substitute
     * @return the result as Object
     * @throws Exception if evaluation fails
     */
    public static Object evaluate(String expression, Map<String, Object> variables) throws Exception {
        if (variables != null && !variables.isEmpty()) {
            for (Map.Entry<String, Object> entry : variables.entrySet()) {
                engine.put(entry.getKey(), entry.getValue());
            }
        }
        return evaluate(expression);
    }

    /**
     * Evaluate a boolean expression with variables
     * 
     * @param expression the expression to evaluate
     * @param variables the variables to substitute
     * @return the result as boolean
     * @throws Exception if evaluation fails
     */
    public static boolean evaluateBoolean(String expression, Map<String, Object> variables) throws Exception {
        Object result = evaluate(expression, variables);
        if (result == null) {
            return false;
        }
        if (result instanceof Boolean) {
            return (Boolean) result;
        }
        if (result instanceof Number) {
            return ((Number) result).doubleValue() != 0;
        }
        return Boolean.parseBoolean(result.toString());
    }

    /**
     * Evaluate a numeric expression
     * 
     * @param expression the expression to evaluate
     * @return the result as double
     * @throws Exception if evaluation fails
     */
    public static double evaluateNumber(String expression) throws Exception {
        Object result = evaluate(expression);
        if (result == null) {
            return 0;
        }
        if (result instanceof Number) {
            return ((Number) result).doubleValue();
        }
        return Double.parseDouble(result.toString());
    }

    /**
     * Evaluate a numeric expression with variables
     * 
     * @param expression the expression to evaluate
     * @param variables the variables to substitute
     * @return the result as double
     * @throws Exception if evaluation fails
     */
    public static double evaluateNumber(String expression, Map<String, Object> variables) throws Exception {
        Object result = evaluate(expression, variables);
        if (result == null) {
            return 0;
        }
        if (result instanceof Number) {
            return ((Number) result).doubleValue();
        }
        return Double.parseDouble(result.toString());
    }

    /**
     * Substitute variables in an expression
     * 
     * @param expression the expression with placeholders
     * @param variables the variables to substitute
     * @return the expression with substituted values
     */
    public static String substituteVariables(String expression, Map<String, Object> variables) {
        if (expression == null || variables == null) {
            return expression;
        }

        String result = expression;
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            String placeholder = "${" + entry.getKey() + "}";
            String value = entry.getValue() != null ? entry.getValue().toString() : "null";
            result = result.replace(placeholder, value);
        }
        return result;
    }

    /**
     * Check if expression is valid
     * 
     * @param expression the expression to check
     * @return true if valid
     */
    public static boolean isValid(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return false;
        }
        try {
            engine.eval(expression);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Evaluate a simple comparison (without JavaScript engine)
     * 
     * @param left left operand
     * @param operator comparison operator
     * @param right right operand
     * @return true if comparison is true
     */
    public static boolean compare(Object left, String operator, Object right) {
        if (left == null || right == null) {
            return false;
        }

        String leftStr = left.toString();
        String rightStr = right.toString();

        switch (operator) {
            case "=":
            case "==":
                return leftStr.equals(rightStr);
            case "!=":
            case "<>":
                return !leftStr.equals(rightStr);
            case ">":
                return compareNumbers(leftStr, rightStr) > 0;
            case "<":
                return compareNumbers(leftStr, rightStr) < 0;
            case ">=":
                return compareNumbers(leftStr, rightStr) >= 0;
            case "<=":
                return compareNumbers(leftStr, rightStr) <= 0;
            case "contains":
                return leftStr.contains(rightStr);
            case "startsWith":
                return leftStr.startsWith(rightStr);
            case "endsWith":
                return leftStr.endsWith(rightStr);
            default:
                return false;
        }
    }

    /**
     * Compare two strings as numbers
     * 
     * @param str1 first string
     * @param str2 second string
     * @return comparison result
     */
    private static int compareNumbers(String str1, String str2) {
        try {
            double num1 = Double.parseDouble(str1);
            double num2 = Double.parseDouble(str2);
            return Double.compare(num1, num2);
        } catch (NumberFormatException e) {
            return str1.compareTo(str2);
        }
    }
}
