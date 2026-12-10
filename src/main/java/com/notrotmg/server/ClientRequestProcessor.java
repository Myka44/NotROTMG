package com.notrotmg.server;

import com.notrotmg.protocol.clienttoserver.ClientRequest;
import com.notrotmg.protocol.servertoclient.ServerMessage;

import java.util.Optional;

/** Handles a command from a server-assigned player. */
public interface ClientRequestProcessor {
    Optional<ServerMessage> handle(String playerId, ClientRequest command);
}
