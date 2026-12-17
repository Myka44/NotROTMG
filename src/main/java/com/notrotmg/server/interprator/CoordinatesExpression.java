package com.notrotmg.server.interprator;

import com.notrotmg.domain.Position;
import com.notrotmg.server.AuthoritativeGameWorld;

public final class CoordinatesExpression extends TerminalExpression {
    private final String x;
    private final String y;

    public CoordinatesExpression(String x, String y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public Position interpret(AuthoritativeGameWorld world) {
        double parsedX = Double.parseDouble(x);
        double parsedY = Double.parseDouble(y);
        if (!Double.isFinite(parsedX) || !Double.isFinite(parsedY)) {
            throw new IllegalArgumentException("Invalid coordinates: use finite numbers");
        }
        return new Position(parsedX, parsedY);
    }
}