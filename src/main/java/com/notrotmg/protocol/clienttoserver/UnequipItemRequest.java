package com.notrotmg.protocol.clienttoserver;

import com.notrotmg.domain.item.EquipmentSlot;

import java.util.Objects;

/** Requests that equipment be returned to an empty inventory slot. */
public record UnequipItemRequest(EquipmentSlot equipmentSlot) implements ClientRequest {
    public UnequipItemRequest {
        Objects.requireNonNull(equipmentSlot, "Equipment slot cannot be null");
    }
}
