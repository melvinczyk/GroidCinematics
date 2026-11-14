package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Copper Reanimate (Copper Works elite brute; Fights &amp; Frights' Reanimated, ported whole): a copper-cased body the Works brought back with a
 * dynamo's charge. Charged, it runs at you, sparks crawling over its casing, and its first blow in reach is the discharge: arms high (sparks
 * gather and a ring opens round it for most of a second), then a slam that throws everything in three blocks back. Spent, it sags for three
 * seconds, drained (takes half again), then fights on foot with plain slams for six before the charge comes back. Any lightning that falls near it (a Rod Sentry's bolt) charges it at once.
 * Answer: step out of the ring, then punish the drained body; keep it away from the rods.
 */
public class CopperReanimate extends Kin {
    private static final EntityDataAccessor<Boolean> CHARGED = SynchedEntityData.defineId(CopperReanimate.class, EntityDataSerializers.BOOLEAN);

    private int rechargeAt = Integer.MAX_VALUE;

    public CopperReanimate(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("discharge", "discharge", 24, 20, 0, 3.0, 10, true, e -> charged(), (tg, t) -> {
            if (t < 10) track(tg);
            if (t < 14) {
                ring(position(), 3.2, t / 14.0);
                if (t % 3 == 0) particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 2.4, 0), 6, 0.6, 0.1);
            }
            if (t == 15) {
                sound(SoundEvents.LIGHTNING_BOLT_IMPACT, 1.0f, 1.4f);
                particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 0.3, 0), 40, 1.6, 0.3);
                hitAround(position(), 3.2, dmg() * 1.6f, 1.3);
                entityData.set(CHARGED, false);
            }
        }, "drained");
        move("drained", "drained", 60, 0, 0, 99, 0, true, e -> false, (tg, t) -> {
            if (t == 59) rechargeAt = tickCount + 120;                                  // then six seconds on foot, slamming, before the charge returns
        });
        move("slam", "Attack", 10, 14, 0, 2.6, 8, true, e -> !charged(), (tg, t) -> {
            if (t < 3) track(tg);
            if (t == 5) hitArc(2.6, 60, dmg(), 0.5);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.FOLLOW_RANGE, 24);
    }

    public boolean charged() {
        return entityData.get(CHARGED);
    }

    private void recharge() {
        entityData.set(CHARGED, true);
        sound(SoundEvents.BEACON_ACTIVATE, 0.8f, 1.8f);
        particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 1.6, 0), 20, 0.8, 0.1);
    }

    @Override
    public void thunderHit(ServerLevel level, LightningBolt bolt) {
        if (!charged()) {
            stopMove();
            recharge();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && charged() && tickCount % 10 == 0)
            particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 1.4, 0), 2, 0.6, 0.02);
        if (!level().isClientSide && !charged() && !busy() && tickCount >= rechargeAt) {
            rechargeAt = Integer.MAX_VALUE;
            recharge();
        }
        if (!level().isClientSide && !charged() && tickCount % 5 == 0                        // a bolt falling nearby charges it too
                && !level().getEntitiesOfClass(LightningBolt.class, getBoundingBox().inflate(6)).isEmpty()) {
            stopMove();
            recharge();
        }
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if ("drained".equals(doing())) amount *= 1.5f;
        return super.hurt(src, amount);
    }

    @Override
    protected void approach(net.minecraft.world.entity.LivingEntity target, double dist) {
        if (dist > preferredRange()) getNavigation().moveTo(target, charged() ? 1.35 : 0.9);
        else getNavigation().stop();
    }

    @Override
    protected int tint() {
        return 0x3FC8A0;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? (charged() ? "Run" : "Walk") : "idle");
    }

    @Override
    protected int deathTicks() {
        return 32;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.IRON_GOLEM_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.COPPER_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CHARGED, true);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Charged", charged());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Charged")) entityData.set(CHARGED, tag.getBoolean("Charged"));
        if (!charged()) rechargeAt = tickCount + 120;
    }
}
