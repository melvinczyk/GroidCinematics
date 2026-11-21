package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Shock Cube (Magnetic Caves; More Critters' Shock Cube, ported whole): a hollow cell of charged field that drifts after you. It breathes in
 * a rhythm: at least three seconds charged (its frame crackles bright, a blow on it shocks the striker back and only half gets through), then it
 * dumps the charge in a burst round it once you are in reach (a ring closes first), then three seconds dull (takes half again). Answer: wait out the bright,
 * step out of the ring, strike it dull; an arrow is safe at any time.
 */
public class ShockCube extends Flier {
    private static final EntityDataAccessor<Boolean> CHARGED = SynchedEntityData.defineId(ShockCube.class, EntityDataSerializers.BOOLEAN);
    private int phaseAt;

    public ShockCube(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("discharge", "discharge", 22, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t < 16) ring(position(), 3.2, t / 16.0);
            if (t == 16) {
                sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.8f, 1.8f);
                particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 0.5, 0), 40, 1.4, 0.3);
                hitAround(position(), 3.2, dmg(), 0.8);
                entityData.set(CHARGED, false);
                phaseAt = tickCount;
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.FLYING_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 20);
    }

    public boolean charged() {
        return entityData.get(CHARGED);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide || isDeadOrDying()) return;
        if (charged()) {
            if (tickCount % 6 == 0) particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 0.5, 0), 2, 0.5, 0.02);
            if (tickCount - phaseAt > 60 && !busy() && getTarget() != null && distanceTo(getTarget()) < 3.5) start("discharge", getTarget());   // held until you are in reach
        } else if (tickCount - phaseAt > 60) {
            entityData.set(CHARGED, true);
            phaseAt = tickCount;
            sound(SoundEvents.BEACON_POWER_SELECT, 0.6f, 1.8f);
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide) return super.hurt(src, amount);
        if (charged()) {
            if (!(src.getDirectEntity() instanceof Projectile) && src.getEntity() instanceof LivingEntity by && by.distanceTo(this) < 4) {
                by.hurt(damageSources().indirectMagic(this, this), 3);                            // the field bites back
                by.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1));
                particles(ParticleTypes.ELECTRIC_SPARK, by.position().add(0, 1, 0), 10, 0.3, 0.1);
            }
            amount *= 0.5f;
        } else amount *= 1.5f;
        return super.hurt(src, amount);
    }

    @Override
    protected double preferredRange() {
        return 1.5;
    }

    @Override
    protected double hover() {
        return 0.6;
    }

    @Override
    protected int tint() {
        return 0x6FD8F0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(charged() ? "charged" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 24;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.BEACON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.AMETHYST_BLOCK_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BEACON_DEACTIVATE;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CHARGED, true);
    }
}
