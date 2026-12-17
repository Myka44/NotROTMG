package com.notrotmg.domain.item.mediator;

import com.notrotmg.domain.Player;
import com.notrotmg.domain.item.Equipment;
import com.notrotmg.domain.item.EquipmentSlot;
import com.notrotmg.domain.item.Item;

import java.util.Objects;
import java.util.Optional;

/** Concrete inventory colleague representing one player's inventory. */
public final class PlayerInventoryColleague extends InventoryColleague {
    private final Player player;

    public PlayerInventoryColleague(Player player) {
        this.player = Objects.requireNonNull(player);
    }

    @Override
    public String colleagueId() {
        return player.id();
    }

    @Override
    public Optional<Equipment> equipFromInventory(int inventorySlot) {
        return player.equipFromInventorySlot(inventorySlot);
    }

    @Override
    public boolean unequip(EquipmentSlot equipmentSlot) {
        return player.unequip(equipmentSlot);
    }

    @Override
    public boolean dropFromInventory(int inventorySlot) {
        return player.dropFromInventorySlot(inventorySlot);
    }

    @Override
    public boolean hasInventoryCapacity() {
        return player.inventory().itemSlots().stream().anyMatch(slot -> slot.isEmpty());
    }

    @Override
    public Optional<Item> takeItem(int inventorySlot) {
        return player.inventory().takeFromSlot(inventorySlot);
    }

    @Override
    public boolean storeItem(Item item) {
        Objects.requireNonNull(item);
        return player.inventory().store(item);
    }

    @Override
    public Optional<Item> storeInInventory(int inventorySlot, Item item) {
        return player.inventory().storeAt(inventorySlot, item);
    }

    @Override
    public Optional<Item> retrieveFromInventory(int inventorySlot) {
        return player.inventory().retrieve(inventorySlot);
    }

    @Override
    public int getInventoryCapacity() {
        return player.inventory().capacity();
    }

    @Override
    public boolean isInventoryFull() {
        return player.inventory().isFull();
    }
}
