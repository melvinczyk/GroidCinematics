package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Banshaa (Ancient Keep flyer; Fights &amp; Frights' Banshaa, ported whole): a drifting grief-face with hands for wings, the deep city's mourning.
 * It rears back, wings high (a second), then wails down a cone ahead of it for three seconds: whoever stands in the wail and in its sight
 * is darkened, slowed and worn down. Stone stops the wail: a pillar or a corner is shelter. Strike it as it rears (a 4+ blow) and the wail
 * dies in its throat. Answer: break its line of sight, or close in under it and cut the scream short.
 */
public class Banshaa extends Flier {
    private static final double REACH = 9, HALF = 35;

    public Banshaa(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("scream", "Banshaa.Scream", 80, 120, 2, 10, 8, true, e -> hasLineOfSight(e), (tg, t) -> {
            if (t < 20) {
                track(tg);
                if (t % 4 == 0) particles(ParticleTypes.SCULK_SOUL, position().add(0, 1.2, 0), 2, 0.4, 0.02);
                return;
            }
            if (t == 20) sound(SoundEvents.WARDEN_SONIC_CHARGE, 1.6f, 1.6f);
            if (t % 5 == 0) {
                sound(SoundEvents.GHAST_SCREAM, 0.8f, 0.6f);
                Vec3 eye = position().add(0, 1.0, 0);
                for (double d = 1; d <= REACH; d += 1.5) {
                    Vec3 c = eye.add(look().scale(d));
                    particles(ParticleTypes.SCULK_CHARGE_POP, c, 2, d * 0.15, 0.01);
                }
                for (LivingEntity e : foes(position(), REACH + 1)) {
                    if (!inCone(e) || !hasLineOfSight(e)) continue;
                    e.hurt(damageSources().indirectMagic(this, this), 1.5f);
                    e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0));
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1));
                }
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 22).add(Attributes.ATTACK_DAMAGE, 3).add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.FLYING_SPEED, 0.4).add(Attributes.FOLLOW_RANGE, 24);
    }

    private Vec3 look() {
        float yaw = getYRot() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), -0.15, Mth.cos(yaw)).normalize();
    }

    private boolean inCone(LivingEntity e) {
        Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(position().add(0, 1.0, 0));
        if (to.length() > REACH) return false;
        Vec3 f = facing();
        Vec3 flat = to.multiply(1, 0, 1);
        return flat.lengthSqr() < 0.5 || Math.toDegrees(Math.acos(Mth.clamp(flat.normalize().dot(f), -1, 1))) <= HALF;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!level().isClientSide && "scream".equals(doing()) && moveTick() < 20 && amount >= 4) {   // cut off as it rears
            stopMove();
            sound(SoundEvents.GHAST_HURT, 1.0f, 0.6f);
        }
        return super.hurt(src, amount);
    }

    @Override
    protected double preferredRange() {
        return 6;
    }

    @Override
    protected double hover() {
        return 1.5;
    }

    @Override
    protected int tint() {
        return 0x2FB8B0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "Walk" : "Banshaa.IdleWalk");
    }

    @Override
    protected int deathTicks() {
        return 28;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.GHAST_AMBIENT;
    }

    @Override
    protected float getSoundVolume() {
        return 0.5f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.GHAST_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.GHAST_DEATH;
    }
}
