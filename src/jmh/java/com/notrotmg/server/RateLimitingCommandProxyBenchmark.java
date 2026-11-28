package com.notrotmg.server;

import com.notrotmg.protocol.clienttoserver.ClientCommand;
import com.notrotmg.protocol.clienttoserver.SpawnEnemyRequest;
import com.notrotmg.protocol.clienttoserver.UndoCommand;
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

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/** Measures direct dispatch, allowed proxy dispatch, and rejected commands without networking. */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 2, time = 1)
@Measurement(iterations = 3, time = 1)
@Fork(1)
public class RateLimitingCommandProxyBenchmark {
    private static final String PLAYER_ID = "benchmark-player";
    private static final Duration COOLDOWN = Duration.ofSeconds(1);

    public static void main(String[] args) throws RunnerException {
        Options options = new OptionsBuilder()
                .include(RateLimitingCommandProxyBenchmark.class.getSimpleName())
                .addProfiler(GCProfiler.class)
                .build();
        new Runner(options).run();
    }

    @State(Scope.Thread)
    public static class BenchmarkState {
        @Param({"spawn", "undo"})
        public String commandType;

        ClientCommand command;
        GameCommandHandler direct;
        RateLimitingCommandProxy allowedProxy;
        RateLimitingCommandProxy rejectedProxy;
        AtomicLong handled;
        long virtualTime;

        @Setup(Level.Trial)
        public void setUp() {
            command = "spawn".equals(commandType)
                    ? new SpawnEnemyRequest(100, 100)
                    : new UndoCommand();
            handled = new AtomicLong();
            direct = new GameCommandHandler()
                    .register(SpawnEnemyRequest.class, (playerId, request) -> {
                        handled.incrementAndGet();
                        return Optional.empty();
                    })
                    .register(UndoCommand.class, (playerId, request) -> {
                        handled.incrementAndGet();
                        return Optional.empty();
                    });
            allowedProxy = new RateLimitingCommandProxy(
                    direct, COOLDOWN, () -> virtualTime += COOLDOWN.toNanos()
            );
            rejectedProxy = new RateLimitingCommandProxy(direct, COOLDOWN, () -> 0L);
            rejectedProxy.handle(PLAYER_ID, command);
            rejectedProxy.handle(PLAYER_ID, command);
            ClientCommand otherCommand = "spawn".equals(commandType)
                    ? new UndoCommand()
                    : new SpawnEnemyRequest(100, 100);
            rejectedProxy.handle(PLAYER_ID, otherCommand);
            rejectedProxy.handle("other-player", command);
            rejectedProxy.forgetPlayer(PLAYER_ID);
            rejectedProxy.handle(PLAYER_ID, command);
            if (handled.get() != 4) {
                throw new IllegalStateException("Proxy cooldowns must be independent by player and command type");
            }
        }
    }

    @Benchmark
    public long direct(BenchmarkState state) {
        state.direct.handle(PLAYER_ID, state.command);
        return state.handled.get();
    }

    @Benchmark
    public long allowed(BenchmarkState state) {
        state.allowedProxy.handle(PLAYER_ID, state.command);
        return state.handled.get();
    }

    @Benchmark
    public long rejected(BenchmarkState state) {
        state.rejectedProxy.handle(PLAYER_ID, state.command);
        return state.handled.get();
    }
}
