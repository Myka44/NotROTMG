package com.notrotmg.server.interprator.handlers;

import com.notrotmg.server.interprator.AbstractExpression;
import com.notrotmg.server.interprator.CoordinatesExpression;
import com.notrotmg.server.interprator.TeleportExpression;
import com.notrotmg.server.interprator.TextExpression;

public final class TeleportCommandHandler extends ServerCommandHandler {
    @Override
    public AbstractExpression handle(String input) {
        if (!isCommand(input, "/tp")) {
            return handleNext(input);
        }
        String[] tokens = input.trim().split("\\s+");
        if (tokens.length < 3 || tokens.length > 4) {
            return new TextExpression("Usage: /tp <player_name> <x> <y> (or /tp <player_name> <x,y>)");
        }

        TextExpression playerName = new TextExpression(tokens[1]);
        CoordinatesExpression coordinates;
        if (tokens.length == 3) {
            String[] pair = tokens[2].split(",", -1);
            if (pair.length != 2) {
                return new TextExpression("Coordinates must be written as <x> <y> or <x,y>");
            }
            coordinates = new CoordinatesExpression(pair[0], pair[1]);
        } else {
            coordinates = new CoordinatesExpression(tokens[2], tokens[3]);
        }
        return new TeleportExpression(playerName, coordinates);
    }
}
