package com.notrotmg.server.interprator;

import java.util.List;

import com.notrotmg.common.logging.GameLogger;
import com.notrotmg.server.AuthoritativeGameWorld;

public final class LoggingExpression extends NonTerminalExpression {
    public LoggingExpression(BooleanExpression enabled) {
        super(List.of(enabled));
    }

    @Override
    public String interpret(AuthoritativeGameWorld world) {
        boolean loggingEnabled = (Boolean) expression(0).interpret(world);
        GameLogger.getInstance().setEnabled(loggingEnabled);
        return "Game logging " + (loggingEnabled ? "enabled" : "disabled");
    }
}