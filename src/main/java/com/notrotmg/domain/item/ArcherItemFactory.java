package com.notrotmg.domain.item;

import com.notrotmg.domain.projectile.KineticProjectileBuilder;
import com.notrotmg.domain.projectile.ProjectileDefinitionFactory;
import com.notrotmg.domain.projectile.ProjectileSpec;
import com.notrotmg.domain.projectile.SingleShotStrategy;

import java.util.Objects;

public final class ArcherItemFactory implements CharacterItemFactory {
    private final ProjectileDefinitionFactory definitions;

    public ArcherItemFactory(ProjectileDefinitionFactory definitions) {
        this.definitions = Objects.requireNonNull(definitions);
    }

    @Override
    public Weapon createWeapon() {
        return new Weapon(
                "Longbow",
                ItemType.BOW,
                new ProjectileSpec("arrow-projectile", 15, 520, 6, 1.2),
                new SingleShotStrategy(),
                () -> new KineticProjectileBuilder(2, definitions),
                0.25
        );
    }

    @Override
    public Armor createArmor() {
        return new Armor("Leather Armor", ItemType.LEATHER_ARMOR, EquipmentSlot.ARMOR, 8);
    }

    @Override
    public Spell createAbility() {
        return new Spell("Piercing Shot", 16, 12);
    }

    @Override
    public Armor createRing() {
        return new Armor("Hunter's Ring", ItemType.RING, EquipmentSlot.RING, 3);
    }
}
