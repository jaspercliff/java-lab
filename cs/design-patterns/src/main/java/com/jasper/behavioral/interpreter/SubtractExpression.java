package com.jasper.behavioral.interpreter;

import lombok.AllArgsConstructor;

/** 非终结符表达式：减法运算。 */
@AllArgsConstructor
public class SubtractExpression implements Expression {

    private final Expression left;
    private final Expression right;

    @Override
    public int interpret() {
        return left.interpret() - right.interpret();
    }
}
