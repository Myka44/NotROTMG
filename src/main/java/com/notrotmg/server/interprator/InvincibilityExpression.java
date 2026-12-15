package com.notrotmg.server.interprator;

import java.util.List;

import com.notrotmg.server.AuthoritativeGameWorld;

public final class InvincibilityExpression extends NonTerminalExpression {
    public InvincibilityExpression(TextExpression playerName, BooleanExpression enabled) {
        super(List.of(playerName, enabled));
    }

    @Override
    public String interpret(AuthoritativeGameWorld world) {
        String name = (String) expression(0).interpret(world);
        boolean invincible = (Boolean) expression(1).interpret(world);
        if (!world.setPlayerInvincible(name, invincible)) {
            return "Unknown player: " + name;
        }
        return "Set " + name + " invincible to " + invincible;
    }
}