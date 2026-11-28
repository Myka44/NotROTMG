package com.notrotmg.domain.projectile;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Returns the same definition for every matching set of final projectile properties. */
public final class ProjectileDefinitionFactory {
    private final Map<String, List<ProjectileDefinition>> definitions = new HashMap<>();

    public synchronized ProjectileDefinition get(String spriteId, double speed, double length,
                                                 double damage, double lifetimeSeconds) {
        List<ProjectileDefinition> candidates = definitions.get(spriteId);
        if (candidates != null) {
            for (ProjectileDefinition candidate : candidates) {
                if (Double.compare(candidate.speed(), speed) == 0
                        && Double.compare(candidate.length(), length) == 0
                        && Double.compare(candidate.damage(), damage) == 0
                        && Double.compare(candidate.lifetimeSeconds(), lifetimeSeconds) == 0) {
                    return candidate;
                }
            }
        }

        ProjectileDefinition definition = new ProjectileDefinition(
                spriteId, speed, length, damage, lifetimeSeconds
        );
        definitions.computeIfAbsent(spriteId, ignored -> new ArrayList<>()).add(definition);
        return definition;
    }

    public synchronized int size() {
        return definitions.values().stream().mapToInt(List::size).sum();
    }
}
