package com.notrotmg.server.interprator;

import java.util.List;

import com.notrotmg.server.AuthoritativeGameWorld;

public final class SetNameExpression extends NonTerminalExpression {
    public SetNameExpression(TextExpression oldName, TextExpression newName) {
        super(List.of(oldName, newName));
    }

    @Override
    public String interpret(AuthoritativeGameWorld world) {
        String oldName = (String) expression(0).interpret(world);
        String newName = (String) expression(1).interpret(world);
        if (!world.setPlayerName(oldName, newName)) {
            return "Unknown player: " + oldName;
        }
        return "Renamed player " + oldName + " to " + newName;
    }
}
