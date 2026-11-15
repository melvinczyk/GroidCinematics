package com.groid.cinematics.memory.delve.dwemer;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * Bolt-Thrower (Dwemer Ruin, a bond's ward: docs/delve/BONDS.md "Sphere Wall"): the Steam Ballista's siege engine at a third of the size, patinated green:
 * it anchors, aims along a sighting line and looses bolts, but frail and cheap, so a Dwarven Sphere standing before it is the point. Same moves and clips.
 */
public class BoltThrower extends SteamBallista {
    public BoltThrower(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 48).add(Attributes.ARMOR, 3).add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 34).add(Attributes.KNOCKBACK_RESISTANCE, 0.2);
    }
}
