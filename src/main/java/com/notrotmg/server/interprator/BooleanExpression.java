package com.notrotmg.server.interprator;

import com.notrotmg.server.AuthoritativeGameWorld;

public final class BooleanExpression extends TerminalExpression {
    private final String value;

    public BooleanExpression(String value) {
        this.value = value;
    }

    @Override
    public Boolean interpret(AuthoritativeGameWorld world) {
        if (!"true".equalsIgnoreCase(value) && !"false".equalsIgnoreCase(value)) {
            throw new IllegalArgumentException("Boolean value must be true or false");
        }
        return Boolean.parseBoolean(value);
    }
}