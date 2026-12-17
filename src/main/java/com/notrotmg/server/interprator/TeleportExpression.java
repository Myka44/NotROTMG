package com.notrotmg.server.interprator;

import java.util.List;

import com.notrotmg.domain.Position;
import com.notrotmg.server.AuthoritativeGameWorld;

public final class TeleportExpression extends NonTerminalExpression {
    public TeleportExpression(TextExpression playerName, CoordinatesExpression coordinates) {
        super(List.of(playerName, coordinates));
    }

    @Override
    public String interpret(AuthoritativeGameWorld world) {
        String name = (String) expression(0).interpret(world);
        Position destination = (Position) expression(1).interpret(world);
        if (!world.teleportPlayer(name, destination)) {
            return "Unknown player: " + name;
        }
        return "Teleported " + name + " to " + destination.x() + "," + destination.y();
    }
}