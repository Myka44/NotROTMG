package com.notrotmg.server.interprator.handlers;

import com.notrotmg.server.interprator.AbstractExpression;
import com.notrotmg.server.interprator.TextExpression;

public final class UnknownCommandHandler extends ServerCommandHandler {
    @Override
    public AbstractExpression handle(String input) {
        if (input == null || input.isBlank()) {
            return new TextExpression("");
        }
        String[] tokens = input.trim().split("\\s+");
        return new TextExpression("Unknown command: " + tokens[0]);
    }
}
