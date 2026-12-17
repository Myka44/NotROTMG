package com.notrotmg.domain.item.mediator;

import com.notrotmg.domain.item.Equipment;
import com.notrotmg.domain.item.EquipmentSlot;

import java.util.Optional;

/** Mediates inventory actions between the game world and player inventory colleagues. */
public interface InventoryMediator {
    void addColleague(InventoryColleague colleague);

    Optional<Equipment> equip(String colleagueId, int inventorySlot);

    boolean unequip(String colleagueId, EquipmentSlot equipmentSlot);

    boolean drop(String colleagueId, int inventorySlot);

    boolean enemyDefeated(String enemyId, String playerId);

    void removeColleague(String colleagueId);

    void renameColleague(String oldId, String newId);
}
