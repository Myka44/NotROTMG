package com.notrotmg.server.interprator.handlers;

import com.notrotmg.server.interprator.AbstractExpression;
import com.notrotmg.server.interprator.TextExpression;

public final class HelpCommandHandler extends ServerCommandHandler {
    @Override
    public AbstractExpression handle(String input) {
        if (!isCommand(input, "/help")) {
            return handleNext(input);
        }
        String[] tokens = input.trim().split("\\s+");
        if (tokens.length != 1) {
            return new TextExpression("Usage: /help");
        }
        return new TextExpression(String.join(System.lineSeparator(),
                "Available commands:",
                "/help - display all commands",
                "/tp <player_name> <x> <y> (or /tp <player_name> <x,y>) - teleport a player",
                "/setname <old_name> <new_name> - change a player's ID",
                "/invincible <player_name> <true|false> - toggle player damage immunity",
                "/logger <true|false> - enable or disable game logging"));
    }
}
