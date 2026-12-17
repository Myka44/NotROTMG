package com.notrotmg.domain.item.mediator;

import com.notrotmg.domain.enemy.Enemy;
import com.notrotmg.domain.item.Armor;
import com.notrotmg.domain.item.Equipment;
import com.notrotmg.domain.item.EquipmentSlot;
import com.notrotmg.domain.item.Item;
import com.notrotmg.domain.item.ItemType;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/** Concrete enemy colleague that provides ring loot when the enemy dies. */
public final class EnemyInventoryColleague extends InventoryColleague {
    private final Enemy enemy;
    private final Supplier<Item> lootFactory;

    public EnemyInventoryColleague(Enemy enemy) {
        this(enemy, () -> new Armor("Lucky Ring", ItemType.RING, EquipmentSlot.RING, 3));
    }

    public EnemyInventoryColleague(Enemy enemy, Supplier<Item> lootFactory) {
        this.enemy = Objects.requireNonNull(enemy);
        this.lootFactory = Objects.requireNonNull(lootFactory);
    }

    @Override
    public String colleagueId() {
        return enemy.id();
    }

    public Item randomLoot() {
        return Objects.requireNonNull(lootFactory.get(), "Enemy loot factory cannot return null");
    }

    @Override
    public Optional<Equipment> equipFromInventory(int inventorySlot) {
        throw new UnsupportedOperationException("Enemies cannot equip inventory items");
    }

    @Override
    public boolean unequip(EquipmentSlot equipmentSlot) {
        throw new UnsupportedOperationException("Enemies have no equipment inventory");
    }

    @Override
    public boolean dropFromInventory(int inventorySlot) {
        throw new UnsupportedOperationException("Enemies cannot drop inventory items");
    }

    @Override
    public boolean hasInventoryCapacity() {
        return false;
    }

    @Override
    public Optional<Item> takeItem(int inventorySlot) {
        return Optional.empty();
    }

    @Override
    public boolean storeItem(Item item) {
        return false;
    }

    @Override
    public Optional<Item> storeInInventory(int inventorySlot, Item item) {
        return Optional.empty();
    }

    @Override
    public Optional<Item> retrieveFromInventory(int inventorySlot) {
        return Optional.empty();
    }

    @Override
    public int getInventoryCapacity() {
        return 0;
    }

    @Override
    public boolean isInventoryFull() {
        return true;
    }

    public boolean notifyDefeated(String killerId) {
        Objects.requireNonNull(killerId);
        return mediator().enemyDefeated(colleagueId(), killerId);
    }
}
