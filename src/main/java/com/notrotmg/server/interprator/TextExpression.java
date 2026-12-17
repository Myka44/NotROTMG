package com.notrotmg.server.interprator;

import java.util.Objects;

import com.notrotmg.server.AuthoritativeGameWorld;

public final class TextExpression extends TerminalExpression {
    private final String text;

    public TextExpression(String text) {
        this.text = Objects.requireNonNull(text);
    }

    @Override
    public String interpret(AuthoritativeGameWorld world) {
        return text;
    }
}