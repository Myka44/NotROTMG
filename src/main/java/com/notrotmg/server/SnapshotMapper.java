package com.notrotmg.server;

import com.notrotmg.domain.GameRules;
import com.notrotmg.domain.Player;
import com.notrotmg.domain.enemy.Enemy;
import com.notrotmg.domain.item.Equipment;
import com.notrotmg.domain.item.EquipmentSlot;
import com.notrotmg.domain.item.Inventory;
import com.notrotmg.domain.item.Item;
import com.notrotmg.domain.item.ItemSlot;
import com.notrotmg.domain.projectile.Projectile;
import com.notrotmg.protocol.servertoclient.GameSnapshot;
import com.notrotmg.protocol.servertoclient.InventorySlotSnapshot;
import com.notrotmg.protocol.servertoclient.InventorySnapshot;
import com.notrotmg.protocol.servertoclient.ItemSnapshot;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Converts authoritative domain objects into immutable network messages. */
public final class SnapshotMapper {
    public GameSnapshot gameSnapshot(SnapshotVisitor visitor) {
        Objects.requireNonNull(visitor);
        return new GameSnapshot(
                GameRules.WORLD_WIDTH,
                GameRules.WORLD_HEIGHT,
                visitor.players(),
                visitor.enemies(),
                visitor.projectiles(),
                null
        );
    }

    public GameSnapshot gameSnapshot(
            Collection<Player> players,
            Collection<Enemy> enemies,
            Collection<Projectile> projectiles
    ) {
        SnapshotVisitor visitor = new SnapshotVisitor();
        players.forEach(visitor::visit);
        enemies.forEach(visitor::visit);
        projectiles.forEach(visitor::visit);
        return gameSnapshot(visitor);
    }

    public InventorySnapshot inventorySnapshot(Inventory inventory) {
        List<InventorySlotSnapshot> inventorySlots = new ArrayList<>();
        List<ItemSlot> slots = inventory.itemSlots();
        for (int index = 0; index < slots.size(); index++) {
            ItemSnapshot item = slots.get(index).item()
                    .map(this::itemSnapshot)
                    .orElse(null);
            inventorySlots.add(new InventorySlotSnapshot(index, item));
        }

        Map<EquipmentSlot, ItemSnapshot> equippedItems = new EnumMap<>(EquipmentSlot.class);
        for (Map.Entry<EquipmentSlot, Equipment> entry : inventory.equippedItems().entrySet()) {
            equippedItems.put(entry.getKey(), itemSnapshot(entry.getValue()));
        }
        return new InventorySnapshot(inventorySlots, equippedItems);
    }

    private ItemSnapshot itemSnapshot(Item item) {
        EquipmentSlot equipmentSlot = item instanceof Equipment equipment
                ? equipment.slot()
                : null;
        return new ItemSnapshot(item.name(), item.type(), equipmentSlot);
    }
}
