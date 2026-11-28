package com.notrotmg.domain.projectile;

import com.notrotmg.domain.Position;
import com.notrotmg.domain.Vector2;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.profile.GCProfiler;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/** Compares projectile creation with shared definitions and the former inline field layout. */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(1)
public class ProjectileFlyweightBenchmark {
    private static final Position ORIGIN = new Position(0, 0);
    private static final Vector2 DIRECTION = new Vector2(1, 0);
    private static final String OWNER_ID = "owner";
    private static final String PROJECTILE_ID = "benchmark";

    public static void main(String[] args) throws RunnerException {
        Options options = new OptionsBuilder()
                .include(ProjectileFlyweightBenchmark.class.getSimpleName())
                .addProfiler(GCProfiler.class)
                .build();
        new Runner(options).run();
    }

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param("1000")
        public int batchSize;

        ProjectileDefinitionFactory definitions;

        @Setup(Level.Trial)
        public void setUp() {
            definitions = new ProjectileDefinitionFactory();
            definitions.get("arrow", 300, 8, 12, 1);
            definitions.get("magic-bolt", 380, 10, 15, 1.4);
        }
    }

    @Benchmark
    public Projectile[] sharedDefinitions(BenchmarkState state) {
        Projectile[] projectiles = new Projectile[state.batchSize];
        for (int index = 0; index < projectiles.length; index++) {
            boolean arrow = index % 2 == 0;
            projectiles[index] = new Projectile(
                    PROJECTILE_ID, OWNER_ID, ProjectileSide.PLAYER,
                    state.definitions.get(
                            arrow ? "arrow" : "magic-bolt",
                            arrow ? 300 : 380,
                            arrow ? 8 : 10,
                            arrow ? 12 : 15,
                            arrow ? 1 : 1.4
                    ),
                    ORIGIN, DIRECTION
            );
        }
        return projectiles;
    }

    @Benchmark
    public UnsharedProjectile[] unsharedDefinitions(BenchmarkState state) {
        UnsharedProjectile[] projectiles = new UnsharedProjectile[state.batchSize];
        for (int index = 0; index < projectiles.length; index++) {
            boolean arrow = index % 2 == 0;
            projectiles[index] = new UnsharedProjectile(
                    PROJECTILE_ID, OWNER_ID, ProjectileSide.PLAYER,
                    arrow ? "arrow" : "magic-bolt", ORIGIN, DIRECTION,
                    arrow ? 300 : 380,
                    arrow ? 8 : 10,
                    arrow ? 12 : 15,
                    arrow ? 1 : 1.4
            );
        }
        return projectiles;
    }

    /** Former projectile layout: intrinsic values live in every projectile object. */
    private static final class UnsharedProjectile {
        private final String id;
        private final String ownerId;
        private final ProjectileSide side;
        private final String spriteId;
        private Vector2 trajectory;
        private final double speed;
        private final double length;
        private final double damage;
        private final double lifetimeSeconds;
        private Position position;
        private double remainingLifetimeSeconds;
        private double turnRateRadiansPerSecond;

        private UnsharedProjectile(String id, String ownerId, ProjectileSide side, String spriteId,
                                   Position position, Vector2 trajectory, double speed, double length,
                                   double damage, double lifetimeSeconds) {
            if (id == null || id.isBlank() || ownerId == null || ownerId.isBlank()
                    || spriteId == null || spriteId.isBlank()) {
                throw new IllegalArgumentException("Projectile identifiers cannot be blank");
            }
            if (speed < 0 || length < 0 || damage < 0 || lifetimeSeconds <= 0) {
                throw new IllegalArgumentException("Invalid projectile statistics");
            }
            this.id = id;
            this.ownerId = ownerId;
            this.side = Objects.requireNonNull(side);
            this.spriteId = spriteId;
            this.position = Objects.requireNonNull(position);
            this.trajectory = Objects.requireNonNull(trajectory).normalized();
            if (this.trajectory.equals(Vector2.ZERO)) {
                throw new IllegalArgumentException("Projectile trajectory cannot be zero");
            }
            this.speed = speed;
            this.length = length;
            this.damage = damage;
            this.lifetimeSeconds = lifetimeSeconds;
            this.remainingLifetimeSeconds = lifetimeSeconds;
        }
    }
}
