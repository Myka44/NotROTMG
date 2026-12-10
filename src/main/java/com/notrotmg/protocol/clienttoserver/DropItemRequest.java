package com.notrotmg.protocol.clienttoserver;

/** Requests that the item in an inventory slot be dropped. */
public record DropItemRequest(int inventorySlot) implements ClientRequest {
    public DropItemRequest {
        if (inventorySlot < 0) {
            throw new IllegalArgumentException("Inventory slot cannot be negative");
        }
    }
}
