package com.notrotmg.server.interprator;

import java.util.Objects;

import com.notrotmg.server.AuthoritativeGameWorld;
import com.notrotmg.server.interprator.handlers.HelpCommandHandler;
import com.notrotmg.server.interprator.handlers.InvincibleCommandHandler;
import com.notrotmg.server.interprator.handlers.LoggerCommandHandler;
import com.notrotmg.server.interprator.handlers.ServerCommandHandler;
import com.notrotmg.server.interprator.handlers.SetNameCommandHandler;
import com.notrotmg.server.interprator.handlers.TeleportCommandHandler;
import com.notrotmg.server.interprator.handlers.UnknownCommandHandler;

public final class ServerCommandInterpreter {
    private final AuthoritativeGameWorld world;
    private AbstractExpression expression;
    private final ServerCommandHandler commandHandler;

    public ServerCommandInterpreter(AuthoritativeGameWorld world) {
        this.world = Objects.requireNonNull(world);
        this.expression = null;

        ServerCommandHandler help = new HelpCommandHandler();
        ServerCommandHandler logger = help.linkWith(new LoggerCommandHandler());
        ServerCommandHandler invincible = logger.linkWith(new InvincibleCommandHandler());
        ServerCommandHandler setName = invincible.linkWith(new SetNameCommandHandler());
        ServerCommandHandler teleport = setName.linkWith(new TeleportCommandHandler());
        teleport.linkWith(new UnknownCommandHandler());
        this.commandHandler = help;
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
        return commandHandler.handle(input);
    }
}