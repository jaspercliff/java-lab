package com.jasper.behavioral.interpreter;

public class InterpreterDemo {

    public static void main(String[] args) {
        // 表达式：3 + (4 - 2)
        Expression expression =
                new AddExpression(
                        new NumberExpression(3),
                        new SubtractExpression(new NumberExpression(4), new NumberExpression(2)));

        int result = expression.interpret();
        System.out.println("3 + (4 - 2) = " + result);
    }
}
