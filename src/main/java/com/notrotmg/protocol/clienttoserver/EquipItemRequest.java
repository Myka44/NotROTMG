package com.notrotmg.protocol.clienttoserver;

/** Requests that the item in an inventory slot be equipped. */
public record EquipItemRequest(int inventorySlot) implements ClientRequest {
    public EquipItemRequest {
        if (inventorySlot < 0) {
            throw new IllegalArgumentException("Inventory slot cannot be negative");
        }
    }
}
