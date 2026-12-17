package com.notrotmg.server.interprator.handlers;

import com.notrotmg.server.interprator.AbstractExpression;

import java.util.Objects;

public abstract class ServerCommandHandler {
    private ServerCommandHandler next;

    public final ServerCommandHandler linkWith(ServerCommandHandler next) {
        this.next = Objects.requireNonNull(next);
        return next;
    }

    protected final AbstractExpression handleNext(String input) {
        if (next == null) {
            throw new IllegalStateException("Command handler chain has no default handler");
        }
        return next.handle(input);
    }

    protected final boolean isCommand(String input, String command) {
        if (input == null || input.isBlank()) {
            return false;
        }
        String[] tokens = input.trim().split("\\s+");
        return command.equals(tokens[0]);
    }

    public abstract AbstractExpression handle(String input);
}
