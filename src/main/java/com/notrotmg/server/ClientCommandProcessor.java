package com.notrotmg.server;

import com.notrotmg.protocol.clienttoserver.ClientCommand;
import com.notrotmg.protocol.servertoclient.ServerMessage;

import java.util.Optional;

/** Handles a command from a server-assigned player. */
public interface ClientCommandProcessor {
    Optional<ServerMessage> handle(String playerId, ClientCommand command);
}
