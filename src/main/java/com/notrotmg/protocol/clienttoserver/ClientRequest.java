package com.notrotmg.protocol.clienttoserver;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/** Message sent by a client to request a server-side game action. */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "commandType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = JoinGameRequest.class, name = "join-game"),
        @JsonSubTypes.Type(value = PlayerInput.class, name = "player-input"),
        @JsonSubTypes.Type(value = AttackInput.class, name = "attack-input"),
        @JsonSubTypes.Type(value = EquipItemRequest.class, name = "equip-item"),
        @JsonSubTypes.Type(value = UnequipItemRequest.class, name = "unequip-item"),
        @JsonSubTypes.Type(value = DropItemRequest.class, name = "drop-item"),
        @JsonSubTypes.Type(value = SpawnEnemyRequest.class, name = "spawn-enemy"),
        @JsonSubTypes.Type(value = SpawnBossRequest.class, name = "spawn-boss"),
        @JsonSubTypes.Type(value = UndoRequest.class, name = "undo")
})
public interface ClientRequest {
}
