package com.notrotmg.server.interprator.handlers;

import com.notrotmg.server.interprator.AbstractExpression;
import com.notrotmg.server.interprator.BooleanExpression;
import com.notrotmg.server.interprator.InvincibilityExpression;
import com.notrotmg.server.interprator.TextExpression;

public final class InvincibleCommandHandler extends ServerCommandHandler {
    @Override
    public AbstractExpression handle(String input) {
        if (!isCommand(input, "/invincible")) {
            return handleNext(input);
        }
        String[] tokens = input.trim().split("\\s+");
        if (tokens.length != 3) {
            return new TextExpression("Usage: /invincible <player_name> <true|false>");
        }
        return new InvincibilityExpression(
                new TextExpression(tokens[1]),
                new BooleanExpression(tokens[2])
        );
    }
}
