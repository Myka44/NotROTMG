package com.notrotmg.server.interprator.handlers;

import com.notrotmg.server.interprator.AbstractExpression;
import com.notrotmg.server.interprator.SetNameExpression;
import com.notrotmg.server.interprator.TextExpression;

public final class SetNameCommandHandler extends ServerCommandHandler {
    @Override
    public AbstractExpression handle(String input) {
        if (!isCommand(input, "/setname")) {
            return handleNext(input);
        }
        String[] tokens = input.trim().split("\\s+");
        if (tokens.length != 3) {
            return new TextExpression("Usage: /setname <old_name> <new_name>");
        }
        return new SetNameExpression(
                new TextExpression(tokens[1]),
                new TextExpression(tokens[2])
        );
    }
}
