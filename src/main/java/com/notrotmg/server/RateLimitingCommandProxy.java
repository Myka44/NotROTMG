package com.notrotmg.server;

import com.notrotmg.protocol.clienttoserver.ClientRequest;
import com.notrotmg.protocol.clienttoserver.SpawnBossRequest;
import com.notrotmg.protocol.clienttoserver.SpawnEnemyRequest;
import com.notrotmg.protocol.clienttoserver.UndoRequest;
import com.notrotmg.protocol.servertoclient.ServerMessage;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.LongSupplier;

/** Allows at most one spawn and one undo command per player per cooldown period. */
public final class RateLimitingCommandProxy implements ClientRequestProcessor {
    private static final Set<Class<? extends ClientRequest>> LIMITED_TYPES = Set.of(
            SpawnEnemyRequest.class, SpawnBossRequest.class, UndoRequest.class
    );

    private final ClientRequestHandler realSubject;
    private final long cooldownNanos;
    private final LongSupplier clock;
    private final Map<RequestKey, Long> lastAcceptedAt = new HashMap<>();

    public RateLimitingCommandProxy(ClientRequestHandler realSubject) {
        this(realSubject, Duration.ofSeconds(1), System::nanoTime);
    }

    RateLimitingCommandProxy(ClientRequestHandler realSubject, Duration cooldown, LongSupplier clock) {
        this.realSubject = Objects.requireNonNull(realSubject);
        this.cooldownNanos = Objects.requireNonNull(cooldown).toNanos();
        if (cooldownNanos <= 0) {
            throw new IllegalArgumentException("Command cooldown must be positive");
        }
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public Optional<ServerMessage> handle(String playerId, ClientRequest command) {
        Objects.requireNonNull(playerId);
        Objects.requireNonNull(command);
        if (!LIMITED_TYPES.contains(command.getClass())) {
            return realSubject.handle(playerId, command);
        }

        RequestKey key = new RequestKey(playerId, command.getClass());
        synchronized (lastAcceptedAt) {
            long now = clock.getAsLong();
            Long lastAccepted = lastAcceptedAt.get(key);
            if (lastAccepted != null && now - lastAccepted < cooldownNanos) {
                return Optional.empty();
            }
            lastAcceptedAt.put(key, now);
        }
        return realSubject.handle(playerId, command);
    }

    private record RequestKey(String playerId, Class<? extends ClientRequest> requestType) {
    }
}
