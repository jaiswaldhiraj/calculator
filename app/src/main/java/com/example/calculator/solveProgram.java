package com.example.calculator;

import java.util.Locale;
import java.util.Stack;

public class solveProgram {

    public static String compute(String expression) {
        // Replace special characters for easier parsing
        String equation = expression.replace("−", "-")
                .replace("×", "*")
                .replace("÷", "/");

        // Handle percentage conversion: percentages should apply to the last number
        equation = handlePercentages(equation);

        // Evaluate the expression
        double result = evaluateExpression(equation);

        // Return the result formatted correctly
        return formatResult(result);
    }

    // Handle percentage expressions in the equation
    private static String handlePercentages(String equation) {
        // Convert percentage expressions like "5%" into "* 0.01"
        // For example: "4+5%" becomes "4+5*0.01"
        equation = equation.replaceAll("(\\d+)%", "$1*0.01");

        return equation;
    }

    private static double evaluateExpression(String expression) {
        Stack<Double> numbers = new Stack<>();
        Stack<Character> operators = new Stack<>();
        int n = expression.length();

        for (int i = 0; i < n; i++) {
            char c = expression.charAt(i);

            // If current character is a digit or decimal point
            if (Character.isDigit(c) || c == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < n && (Character.isDigit(expression.charAt(i)) || expression.charAt(i) == '.')) {
                    sb.append(expression.charAt(i));
                    i++;
                }
                numbers.push(Double.parseDouble(sb.toString()));
                i--; // Adjust the index since we went ahead in the loop
            }
            // If current character is an operator
            else if (c == '+' || c == '-' || c == '*' || c == '/') {
                while (!operators.isEmpty() && precedence(c) <= precedence(operators.peek())) {
                    double b = numbers.pop();
                    double a = numbers.pop();
                    char op = operators.pop();
                    numbers.push(performOperation(a, b, op));
                }
                operators.push(c);
            }
        }

        // Process the remaining operators in the stack
        while (!operators.isEmpty()) {
            double b = numbers.pop();
            double a = numbers.pop();
            char op = operators.pop();
            numbers.push(performOperation(a, b, op));
        }

        return numbers.pop();
    }

    private static int precedence(char operator) {
        if (operator == '+' || operator == '-') {
            return 1;
        } else if (operator == '*' || operator == '/') {
            return 2;
        }
        return 0;
    }

    private static double performOperation(double a, double b, char operator) {
        switch (operator) {
            case '+':
                return a + b;
            case '-':
                return a - b;
            case '*':
                return a * b;
            case '/':
                if (b == 0) {
                    throw new ArithmeticException("Cannot Divide by zero");
                }
                return a / b;
            default:
                throw new UnsupportedOperationException("Invalid operator: " + operator);
        }
    }

    private static String formatResult(double result) {
        if (result == (long) result) {
            // If the result is a whole number, return it as an integer string
            return String.valueOf((long) result);
        } else {
            // Specify Locale.US to avoid locale-based formatting issues
            return String.format(Locale.US, "%f", result).replaceAll("\\.?0*$", "");
        }
    }
}
