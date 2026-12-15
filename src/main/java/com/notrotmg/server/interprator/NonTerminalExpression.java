package com.notrotmg.server.interprator;

import java.util.List;
import java.util.Objects;

/** Base expression for grammar rules composed from other expressions. */
public abstract class NonTerminalExpression extends AbstractExpression {
    private final List<AbstractExpression> expressions;

    protected NonTerminalExpression(List<AbstractExpression> expressions) {
        this.expressions = List.copyOf(Objects.requireNonNull(expressions));
    }

    protected final AbstractExpression expression(int index) {
        return expressions.get(index);
    }
}