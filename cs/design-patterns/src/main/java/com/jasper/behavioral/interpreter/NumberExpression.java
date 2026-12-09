package com.jasper.behavioral.interpreter;

import lombok.AllArgsConstructor;

/** 终结符表达式：直接返回数字值。 */
@AllArgsConstructor
public class NumberExpression implements Expression {

    private final int number;

    @Override
    public int interpret() {
        return number;
    }
}
