package com.notrotmg.server;

import com.notrotmg.protocol.clienttoserver.ClientCommand;
import com.notrotmg.protocol.clienttoserver.SpawnEnemyRequest;
import com.notrotmg.protocol.clienttoserver.UndoCommand;
import com.notrotmg.protocol.servertoclient.ServerMessage;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.LongSupplier;

/** Allows at most one spawn and one undo command per player per cooldown period. */
public final class RateLimitingCommandProxy implements ClientCommandProcessor {
    private static final Set<Class<? extends ClientCommand>> LIMITED_TYPES = Set.of(
            SpawnEnemyRequest.class, UndoCommand.class
    );

    private final ClientCommandProcessor delegate;
    private final long cooldownNanos;
    private final LongSupplier clock;
    private final Map<CommandKey, Long> lastAcceptedAt = new HashMap<>();

    public RateLimitingCommandProxy(ClientCommandProcessor delegate) {
        this(delegate, Duration.ofSeconds(1), System::nanoTime);
    }

    RateLimitingCommandProxy(ClientCommandProcessor delegate, Duration cooldown, LongSupplier clock) {
        this.delegate = Objects.requireNonNull(delegate);
        this.cooldownNanos = Objects.requireNonNull(cooldown).toNanos();
        if (cooldownNanos <= 0) {
            throw new IllegalArgumentException("Command cooldown must be positive");
        }
        this.clock = Objects.requireNonNull(clock);
    }

    @Override
    public Optional<ServerMessage> handle(String playerId, ClientCommand command) {
        Objects.requireNonNull(playerId);
        Objects.requireNonNull(command);
        if (!LIMITED_TYPES.contains(command.getClass())) {
            return delegate.handle(playerId, command);
        }

        CommandKey key = new CommandKey(playerId, command.getClass());
        synchronized (lastAcceptedAt) {
            long now = clock.getAsLong();
            Long lastAccepted = lastAcceptedAt.get(key);
            if (lastAccepted != null && now - lastAccepted < cooldownNanos) {
                return Optional.empty();
            }
            lastAcceptedAt.put(key, now);
        }
        return delegate.handle(playerId, command);
    }

    public void forgetPlayer(String playerId) {
        Objects.requireNonNull(playerId);
        synchronized (lastAcceptedAt) {
            lastAcceptedAt.keySet().removeIf(key -> key.playerId().equals(playerId));
        }
    }

    private record CommandKey(String playerId, Class<? extends ClientCommand> commandType) {
    }
}
