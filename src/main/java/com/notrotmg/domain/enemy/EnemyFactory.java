
package com.notrotmg.domain.enemy;

import com.notrotmg.domain.Position;
import com.notrotmg.domain.enemy.decorators.RegularEnemyHealthDecorator;
import com.notrotmg.domain.enemy.decorators.RegularEnemySpreadShotDecorator;
import com.notrotmg.domain.enemy.decorators.RegularEnemySpeedDecorator;
import com.notrotmg.domain.projectile.ProjectileDefinitionFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.UnaryOperator;

/** Creates enemies and randomly applies two regular-enemy decorators. */
public final class EnemyFactory {
    private EnemyFactory() {
    }

    public static Enemy create(EnemyType type, String id, Position position,
                               ProjectileDefinitionFactory definitions) {
        Objects.requireNonNull(type);
        Objects.requireNonNull(position);
        Objects.requireNonNull(definitions);

        return switch (type) {
            case REGULAR -> decorateRegularEnemy(
                    new RegularEnemy("regular-prototype", new Position(0, 0), definitions)
                            .copy(id, position)
            );
            case BOSS -> new BossEnemy("boss-prototype", new Position(0, 0), definitions)
                    .copy(id, position);
        };
    }

    public static double sizeOf(EnemyType type) {
        return switch (Objects.requireNonNull(type)) {
            case REGULAR -> RegularEnemy.SIZE;
            case BOSS -> BossEnemy.SIZE;
        };
    }

    private static Enemy decorateRegularEnemy(RegularEnemy enemy) {
        List<UnaryOperator<Enemy>> decorators = new ArrayList<>(List.of(
            RegularEnemyHealthDecorator::new,
            RegularEnemySpreadShotDecorator::new,
            RegularEnemySpeedDecorator::new
        ));

        Collections.shuffle(decorators, ThreadLocalRandom.current());

        Enemy decoratedEnemy = enemy;
        for (int index = 0; index < 2; index++) {
            decoratedEnemy = decorators.get(index).apply(decoratedEnemy);
        }

        return decoratedEnemy;
    }
}
