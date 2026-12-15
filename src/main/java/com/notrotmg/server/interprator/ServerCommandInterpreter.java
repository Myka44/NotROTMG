package com.notrotmg.server.interprator;

import java.util.Objects;

import com.notrotmg.server.AuthoritativeGameWorld;

public final class ServerCommandInterpreter {
    private final AuthoritativeGameWorld world;
    private AbstractExpression expression;

    public ServerCommandInterpreter(AuthoritativeGameWorld world) {
        this.world = Objects.requireNonNull(world);
        this.expression = null;
    }

    public String interpret(String input) {
        try {
            expression = parse(input);
            return (String) expression.interpret(world);
        } catch (NumberFormatException exception) {
            return "Invalid coordinates: use finite numbers";
        } catch (IllegalArgumentException exception) {
            return exception.getMessage();
        }
    }

    public AbstractExpression parse(String input) {
        if (input == null || input.isBlank()) {
            return new TextExpression("");
        }

        String[] tokens = input.trim().split("\\s+");
        if ("/help".equals(tokens[0])) {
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
        if ("/logger".equals(tokens[0])) {
            if (tokens.length != 2) {
                return new TextExpression("Usage: /logger <true|false>");
            }
            return new LoggingExpression(new BooleanExpression(tokens[1]));
        }
        if ("/invincible".equals(tokens[0])) {
            if (tokens.length != 3) {
                return new TextExpression("Usage: /invincible <player_name> <true|false>");
            }
            return new InvincibilityExpression(
                    new TextExpression(tokens[1]),
                    new BooleanExpression(tokens[2])
            );
        }
        if ("/setname".equals(tokens[0])) {
            if (tokens.length != 3) {
                return new TextExpression("Usage: /setname <old_name> <new_name>");
            }
            return new SetNameExpression(
                    new TextExpression(tokens[1]),
                    new TextExpression(tokens[2])
            );
        }
        if (!"/tp".equals(tokens[0])) {
            return new TextExpression("Unknown command: " + tokens[0]);
        }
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