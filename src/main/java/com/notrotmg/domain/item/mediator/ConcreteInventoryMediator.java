package com.notrotmg.domain.item.mediator;

import com.notrotmg.domain.item.Equipment;
import com.notrotmg.domain.item.EquipmentSlot;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;

public final class ConcreteInventoryMediator implements InventoryMediator {
    private final Map<String, InventoryColleague> colleagues = new LinkedHashMap<>();
    private final Set<String> defeatedEnemies = new HashSet<>();

    @Override
    public void addColleague(InventoryColleague colleague) {
        Objects.requireNonNull(colleague);
        colleague.setMediator(this);
        colleagues.put(colleague.colleagueId(), colleague);
    }

    @Override
    public void removeColleague(String colleagueId) {
        colleagues.remove(colleagueId);
    }

    @Override
    public void renameColleague(String oldId, String newId) {
        InventoryColleague colleague = colleagues.remove(oldId);
        if (colleague != null) {
            colleagues.put(newId, colleague);
        }
    }

    @Override
    public Optional<Equipment> equip(String colleagueId, int inventorySlot) {
        return colleague(colleagueId).equipFromInventory(inventorySlot);
    }

    @Override
    public boolean unequip(String colleagueId, EquipmentSlot equipmentSlot) {
        return colleague(colleagueId).unequip(equipmentSlot);
    }

    @Override
    public boolean drop(String colleagueId, int inventorySlot) {
        return colleague(colleagueId).dropFromInventory(inventorySlot);
    }

    @Override
    public boolean enemyDefeated(String enemyId, String playerId) {
        Objects.requireNonNull(enemyId);
        Objects.requireNonNull(playerId);
        if (defeatedEnemies.contains(enemyId)) {
            return false;
        }

        InventoryColleague enemy = colleagues.get(enemyId);
        InventoryColleague player = colleagues.get(playerId);
        if (!(enemy instanceof EnemyInventoryColleague enemyColleague)
                || !(player instanceof PlayerInventoryColleague)
                || !player.hasInventoryCapacity()) {
            return false;
        }

        boolean stored = player.storeItem(enemyColleague.randomLoot());
        if (stored) {
            defeatedEnemies.add(enemyId);
        }
        return stored;
    }

    private InventoryColleague colleague(String colleagueId) {
        Objects.requireNonNull(colleagueId);
        InventoryColleague colleague = colleagues.get(colleagueId);
        if (colleague == null) {
            throw new IllegalArgumentException("Unknown inventory colleague: " + colleagueId);
        }
        return colleague;
    }
}
