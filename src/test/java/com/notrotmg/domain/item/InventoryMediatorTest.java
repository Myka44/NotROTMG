package com.notrotmg.domain.item;

import com.notrotmg.domain.CharacterClass;
import com.notrotmg.domain.Player;
import com.notrotmg.domain.Position;
import com.notrotmg.domain.enemy.RegularEnemy;
import com.notrotmg.domain.item.mediator.ConcreteInventoryMediator;
import com.notrotmg.domain.item.mediator.EnemyInventoryColleague;
import com.notrotmg.domain.item.mediator.PlayerInventoryColleague;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryMediatorTest {
    @Test
    void enemyDefeatAddsRingToPlayerInventoryOnce() {
        ConcreteInventoryMediator mediator = new ConcreteInventoryMediator();
        Player player = new Player("player-1", 0, new Position(0, 0), CharacterClass.WARRIOR);
        RegularEnemy enemy = new RegularEnemy("enemy-1", new Position(100, 100));

        mediator.addColleague(new PlayerInventoryColleague(player));
        mediator.addColleague(new EnemyInventoryColleague(enemy));

        assertTrue(mediator.enemyDefeated("enemy-1", "player-1"));
        assertFalse(mediator.enemyDefeated("enemy-1", "player-1"));

        assertTrue(player.inventory().itemSlots().stream()
                .filter(slot -> !slot.isEmpty())
                .anyMatch(slot -> {
                    Armor ring = assertInstanceOf(Armor.class, slot.item().orElseThrow());
                    return ring.type() == ItemType.RING;
                }));
    }
}
