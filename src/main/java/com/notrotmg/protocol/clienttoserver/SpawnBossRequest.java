package com.notrotmg.protocol.clienttoserver;

/** Debug request that spawns a boss and its minions at the given world position. */
public record SpawnBossRequest(double x, double y) implements ClientRequest {
    public SpawnBossRequest {
        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException("Spawn position must be finite");
        }
    }
}
