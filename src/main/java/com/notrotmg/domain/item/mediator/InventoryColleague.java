package com.notrotmg.domain.item.mediator;

import com.notrotmg.domain.item.Equipment;
import com.notrotmg.domain.item.EquipmentSlot;
import com.notrotmg.domain.item.Item;

import java.util.Objects;
import java.util.Optional;

/** GoF colleague base class for objects participating in inventory interactions. */
public abstract class InventoryColleague {
    private InventoryMediator mediator;

    public final void setMediator(InventoryMediator mediator) {
        this.mediator = Objects.requireNonNull(mediator);
    }

    protected final InventoryMediator mediator() {
        return Objects.requireNonNull(mediator, "Inventory mediator has not been set");
    }

    public abstract String colleagueId();

    public abstract Optional<Equipment> equipFromInventory(int inventorySlot);

    public abstract boolean unequip(EquipmentSlot equipmentSlot);

    public abstract boolean dropFromInventory(int inventorySlot);

    public abstract Optional<Item> storeInInventory(int inventorySlot, Item item);

    public abstract Optional<Item> retrieveFromInventory(int inventorySlot);

    public abstract int getInventoryCapacity();

    public abstract boolean isInventoryFull();

    public abstract boolean hasInventoryCapacity();

    public abstract Optional<Item> takeItem(int inventorySlot);

    public abstract boolean storeItem(Item item);
}
