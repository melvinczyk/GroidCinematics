package com.groid.cinematics.added.kotm.fx;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * GROID: a pool left on the ground by a beast's blow: 0 gum (sticks: slowed hard, no jumping out), 1 honey (slowed, poisoned), 2 sculk (darkness and
 * withering), 3 lava (burns), 4 frost (slowed, weakened hands, freezing). It hurts whoever stands in it every second and spreads in over its first ticks, drying away over its last.
 * Synced: A = radius, B = kind.
 */
public class KotmZoneEntity extends KotmFxEntity {
    private float dps;

    public KotmZoneEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    void set(float r, int kind, float dps) {
        entityData.set(A, r);
        entityData.set(B, (float) kind);
        this.dps = dps;
    }

    public float radius(float pt) {
        float t = tickCount + pt;
        return a() * Mth.clamp(t / 6F, 0, 1) * Mth.clamp((life() - t) / 20F + 0.3F, 0.3F, 1F);
    }

    public int kind() {
        return (int) b();
    }

    @Override
    protected void serverTick() {
        float r = radius(0);
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(r, 1.5, r), KotmFx.foe(owner))) {
            if (v.distanceToSqr(getX(), v.getY(), getZ()) > r * r || v.getY() > getY() + 1.2) continue;
            switch (kind()) {
                case 0 -> {
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 4, false, false));
                    v.addEffect(new MobEffectInstance(MobEffects.JUMP, 20, 128, false, false));     // a jump boost past 127 is no jump at all
                    v.setDeltaMovement(v.getDeltaMovement().multiply(0.3, 1, 0.3));
                }
                case 1 -> {
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2, false, false));
                    v.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 1, false, true));
                }
                case 2 -> {
                    v.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
                    v.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1, false, true));
                }
                case 4 -> {
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3, false, false));
                    v.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 60, 2, false, false));
                    v.setTicksFrozen(Math.min(v.getTicksRequiredToFreeze() + 40, v.getTicksFrozen() + 6));
                }
                case 5 -> {                                    // the tide: wading
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 1, false, false));
                    v.clearFire();
                }
                default -> v.setSecondsOnFire(4);
            }
            if (dps > 0 && tickCount % 20 == 0 && owner != null) KotmFx.hit(owner, v, dps, true);
        }
    }
}
