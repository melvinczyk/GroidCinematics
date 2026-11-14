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
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Nuclear Slime (Toxic Caves melee): the vanilla slime grown in the reactor's runoff, its gel in Alex's Caves' acid greens round a glowing
 * uranium core. It hops at you and lands hard; every landing
 * leaves a puddle of waste for a few seconds, and whoever strikes it bare-handed close up is splashed (poison). Killed, it splits into two
 * small ones (they do not split again). Answer: fight it from range or across its puddles' gaps, and finish the halves fast.
 */
public class NuclearSlime extends Kin {
    private static final EntityDataAccessor<Integer> SIZE = SynchedEntityData.defineId(NuclearSlime.class, EntityDataSerializers.INT);
    private final Pools pools = new Pools(this, ParticleTypes.ITEM_SLIME);
    private boolean airborne;

    public NuclearSlime(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("hop", "jump", 24, 6, 0, 14, 10, false, e -> onGround(), (tg, t) -> {
            if (t == 3 && tg != null) {
                track(tg);
                Vec3 to = tg.position().subtract(position()).multiply(1, 0, 1);
                double d = Math.min(to.length(), big() ? 4.5 : 3.0);
                Vec3 v = to.lengthSqr() < 1e-3 ? Vec3.ZERO : to.normalize().scale(d * 0.13);
                setDeltaMovement(v.x, big() ? 0.55 : 0.45, v.z);
                hasImpulse = true;
                airborne = true;
                sound(SoundEvents.SLIME_JUMP, 1.0f, big() ? 0.6f : 1.1f);
            }
        });
        move("land", "land", 10, 0, 0, 99, 0, true, e -> false, (tg, t) -> {});
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 34).add(Attributes.ARMOR, 2).add(Attributes.ATTACK_DAMAGE, 7)
                .add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 0.4).add(Attributes.FOLLOW_RANGE, 20);
    }

    public boolean big() {
        return entityData.get(SIZE) >= 2;
    }

    /** The render scale against the full-size slime. */
    public float sizeScale() {
        return big() ? 1f : 0.55f;
    }

    private void makeSmall() {
        entityData.set(SIZE, 1);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(10);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(3);
        setHealth(10);
        refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(sizeScale());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SIZE.equals(key)) refreshDimensions();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        pools.tick();
        if (airborne && onGround() && getDeltaMovement().y <= 0) {
            airborne = false;
            sound(SoundEvents.SLIME_SQUISH, 1.2f, big() ? 0.6f : 1.1f);
            particles(ParticleTypes.ITEM_SLIME, position().add(0, 0.2, 0), big() ? 20 : 8, getBbWidth() * 0.5, 0.1);
            hitAround(position(), getBbWidth() * 0.5 + 0.9, dmg(), 0.5);
            pools.add(position(), big() ? 1.6 : 1.0, 80, 1, e -> !friend(e) && e != this);
            start("land", getTarget());
        }
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        getNavigation().stop();
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && !level().isClientSide && src.getDirectEntity() instanceof LivingEntity a && a.distanceTo(this) < 3.5) {
            a.addEffect(new MobEffectInstance(MobEffects.POISON, 30, 0));
            particles(ParticleTypes.ITEM_SLIME, a.position().add(0, 1, 0), 6, 0.3, 0.05);
        }
        return hit;
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (!big() || !(level() instanceof ServerLevel s)) return;
        for (int i = 0; i < 2; i++) {
            NuclearSlime c = KinFoes.NUCLEAR_SLIME.get().create(s);
            if (c == null) continue;
            c.makeSmall();
            c.moveTo(getX() + (i == 0 ? 0.6 : -0.6), getY() + 0.3, getZ(), random.nextFloat() * 360, 0);
            c.finalizeSpawn(s, s.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
            if (getTarget() != null) c.setTarget(getTarget());
            c.setDeltaMovement((i == 0 ? 0.2 : -0.2), 0.35, 0);
            s.addFreshEntity(c);
        }
    }

    @Override
    protected int tint() {
        return 0x8FD13A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw("idle");
    }

    @Override
    protected int deathTicks() {
        return 22;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SLIME_SQUISH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.SLIME_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SLIME_DEATH;
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(SIZE, 2);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Size", entityData.get(SIZE));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.getInt("Size") == 1) makeSmall();
    }
}
