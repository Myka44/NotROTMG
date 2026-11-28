package com.notrotmg.domain.item;

import com.notrotmg.domain.projectile.CrossShotStrategy;
import com.notrotmg.domain.projectile.KineticProjectileBuilder;
import com.notrotmg.domain.projectile.ProjectileDefinitionFactory;
import com.notrotmg.domain.projectile.ProjectileSpec;
import com.notrotmg.domain.projectile.SingleShotStrategy;

import java.util.Objects;

public final class WarriorItemFactory implements CharacterItemFactory {
    private final ProjectileDefinitionFactory definitions;

    public WarriorItemFactory(ProjectileDefinitionFactory definitions) {
        this.definitions = Objects.requireNonNull(definitions);
    }

    @Override
    public Weapon createWeapon() {
        return new Weapon(
                "Iron Sword",
                ItemType.SWORD,
                new ProjectileSpec("iron-sword-projectile", 18, 420, 8, 0.8),
                new CrossShotStrategy(),
                () -> new KineticProjectileBuilder(3, definitions),
                0.35
        );
    }

    @Override
    public Armor createArmor() {
        return new Armor("Heavy Plate", ItemType.HEAVY_ARMOR, EquipmentSlot.ARMOR, 16);
    }

    @Override
    public Spell createAbility() {
        return new Spell("Piercing Shot", 16, 12);
    }

    @Override
    public Armor createRing() {
        return new Armor("Iron Ring", ItemType.RING, EquipmentSlot.RING, 4);
    }
}
