package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * The Gibbeted (Ancient Keep disruptor): a prisoner hung in an iron gibbet from the ceiling. Hanging, it reaches down for whoever passes
 * under it and holds them fast (rooted, and its kin come running). An arrow through its chain, or one hard blow (6+), cuts it down: it
 * crashes to the floor and crawls after you, lunging. Answer: shoot the chain from range, or walk round it.
 */
public class Gibbeted extends Kin {
    private static final EntityDataAccessor<Boolean> HANGING = SynchedEntityData.defineId(Gibbeted.class, EntityDataSerializers.BOOLEAN);
    private boolean placed;

    public Gibbeted(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("snare", "snare", 20, 50, 0, 64, 8, true, e -> hanging() && under(e), (tg, t) -> {
            if (t == 2) play(SoundEvents.CHAIN_PLACE, 1.2f, 0.6f);
            if (t == 9 && tg != null && under(tg)) {
                tg.hurt(damageSources().mobAttack(this), dmg() * 0.6f);
                tg.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 6));
                tg.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
                play(SoundEvents.CHAIN_HIT, 1.4f, 0.5f);
                particles(dust(1.2f), tg.position().add(0, 1, 0), 12, 0.4, 0);
            }
        });
        move("drop", "drop", 16, 0, 0, 64, 0, true, e -> true, (tg, t) -> {});
        move("lunge", "lunge", 16, 20, 0, 3.8, 6, false, e -> !hanging(), (tg, t) -> {
            if (t < 5) track(tg);
            if (t == 6 && tg != null) dashTowards(tg.position().subtract(position()), 0.6);
            if (t == 8) {
                play(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 0.8f, 1.3f);
                hitArc(2.0, 70, dmg(), 0.3);
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 5)
                .add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.FOLLOW_RANGE, 24).add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    public boolean hanging() {
        return entityData.get(HANGING);
    }

    private boolean under(LivingEntity e) {
        return Math.abs(e.getX() - getX()) < 1.8 && Math.abs(e.getZ() - getZ()) < 1.8 && e.getY() < getY() + 0.5 && e.getY() > getY() - 4;
    }

    @Override
    protected int tint() {
        return 0x2FB8B0;
    }

    @Override
    public void tick() {
        if (!level().isClientSide && !placed) {
            placed = true;
            hang();
        }
        if (!level().isClientSide && hanging()) {
            setDeltaMovement(Vec3.ZERO);
            getNavigation().stop();
        }
        super.tick();
    }

    /** Up under the ceiling within five blocks, its chain reaching it (the model's chain runs three blocks over its feet). */
    private void hang() {
        BlockPos p = blockPosition();
        for (int i = 3; i <= 7; i++) {
            if (!level().getBlockState(p.above(i)).isAir()) {
                setPos(getX(), p.getY() + i - 3.0, getZ());
                setNoGravity(true);
                entityData.set(HANGING, true);
                return;
            }
        }
    }

    private void cut() {
        entityData.set(HANGING, false);
        setNoGravity(false);
        play(SoundEvents.CHAIN_BREAK, 1.5f, 0.7f);
        particles(ParticleTypes.CRIT, position().add(0, 2.5, 0), 12, 0.2, 0.2);
        refreshDimensions();
        start("drop", getTarget());
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (!hanging() && !"drop".equals(doing())) super.approach(target, dist);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && !level().isClientSide && isAlive() && hanging() && (src.getDirectEntity() instanceof Projectile || amount >= 6)) cut();
        return hit;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return hanging() ? super.getDimensions(pose) : EntityDimensions.scalable(1.1f, 0.7f);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (HANGING.equals(key)) refreshDimensions();
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(HANGING, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Hanging", hanging());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        placed = true;
        entityData.set(HANGING, tag.getBoolean("Hanging"));
        setNoGravity(hanging());
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(hanging() ? "idle" : "crawl");
    }

    @Override
    protected int deathTicks() {
        return 24;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return hanging() ? SoundEvents.CHAIN_STEP : SoundEvents.ZOMBIE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.ZOMBIE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ZOMBIE_DEATH;
    }
}
