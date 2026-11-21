package com.groid.cinematics.memory.delve.kin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A flying set mob: flies (never ground navigation: docs/MOB_ART.md pitfall 13), holds a height over its target and a distance from it. */
public abstract class Flier extends Kin {
    protected Flier(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        moveControl = new FlyingMoveControl(this, 20, true);
        setNoGravity(true);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation n = new FlyingPathNavigation(this, level);
        n.setCanOpenDoors(false);
        n.setCanFloat(true);
        return n;
    }

    /** How high over its target it flies. */
    protected double hover() {
        return 2.5;
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        Vec3 off = position().subtract(target.position()).multiply(1, 0, 1);
        double want = preferredRange();
        Vec3 to = off.lengthSqr() < 0.01 ? target.position() : target.position().add(off.normalize().scale(Math.min(dist, want)));
        getMoveControl().setWantedPosition(to.x, target.getY() + hover(), to.z, 1.0);
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }
}
