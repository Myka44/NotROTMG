package com.notrotmg.server.interprator.handlers;

import com.notrotmg.server.interprator.AbstractExpression;
import com.notrotmg.server.interprator.BooleanExpression;
import com.notrotmg.server.interprator.LoggingExpression;
import com.notrotmg.server.interprator.TextExpression;

public final class LoggerCommandHandler extends ServerCommandHandler {
    @Override
    public AbstractExpression handle(String input) {
        if (!isCommand(input, "/logger")) {
            return handleNext(input);
        }
        String[] tokens = input.trim().split("\\s+");
        if (tokens.length != 2) {
            return new TextExpression("Usage: /logger <true|false>");
        }
        return new LoggingExpression(new BooleanExpression(tokens[1]));
    }
}
