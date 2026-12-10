package com.notrotmg.server;

import com.notrotmg.protocol.clienttoserver.ClientRequest;
import com.notrotmg.protocol.servertoclient.ServerMessage;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;

/** Routes client request types to independently registered handling functions. */
public final class ClientRequestHandler implements ClientRequestProcessor {
    private final Map<
            Class<? extends ClientRequest>,
            BiFunction<String, ClientRequest, Optional<ServerMessage>>
    > handlers = new HashMap<>();

    public <C extends ClientRequest> ClientRequestHandler register(
            Class<C> requestType,
            BiFunction<String, C, Optional<ServerMessage>> handler
    ) {
        Objects.requireNonNull(requestType);
        Objects.requireNonNull(handler);

        handlers.put(
                requestType,
                (playerId, request) ->
                        handler.apply(playerId, requestType.cast(request))
        );

        return this;
    }

    /** Returns the optional private response produced by the registered request handler. */
    @Override
    public Optional<ServerMessage> handle(String playerId, ClientRequest request) {
        Objects.requireNonNull(playerId);
        Objects.requireNonNull(request);

        BiFunction<String, ClientRequest, Optional<ServerMessage>> handler =
                handlers.get(request.getClass());

        if (handler == null) {
            throw new IllegalArgumentException(
                    "No handler registered for " + request.getClass().getSimpleName()
            );
        }

        return handler.apply(playerId, request);
    }
}
