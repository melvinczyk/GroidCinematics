package com.groid.cinematics.added.kotm.lucimus;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** GROID: the box over the Lucimus' long body, four blocks behind it: any hit on it comes through as 1 damage to the Lucimus, as in the original. It leaves once it has no body near. */
public class LucimusPart extends PathfinderMob {
    private int alone;

    public LucimusPart(EntityType<? extends LucimusPart> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setPersistenceRequired();
        setSilent(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes();
    }

    private LucimusEntity body() {
        LucimusEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LucimusEntity l : level().getEntitiesOfClass(LucimusEntity.class, new AABB(blockPosition()).inflate(16.0D))) {
            double d = l.distanceToSqr(this);
            if (d < bestD) {
                bestD = d;
                best = l;
            }
        }
        return best;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        LucimusEntity l = body();
        if (l == null || !l.isAlive()) {
            if (++alone > 40) discard();
            return;
        }
        alone = 0;
        Vec3 look = l.getLookAngle();
        teleportTo(l.getX() - look.x * 4.0D, l.getY(), l.getZ() - look.z * 4.0D);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (level().isClientSide || s.is(DamageTypes.EXPLOSION) || s.is(DamageTypes.PLAYER_EXPLOSION) || s.is(DamageTypes.FELL_OUT_OF_WORLD)) return s.is(DamageTypes.FELL_OUT_OF_WORLD) && super.hurt(s, amount);
        if (s.getEntity() instanceof LivingEntity) {
            LucimusEntity l = body();
            if (l != null) l.hurt(damageSources().generic(), 1.0F);
        }
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(net.minecraft.world.entity.Entity e) {}

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }
}
