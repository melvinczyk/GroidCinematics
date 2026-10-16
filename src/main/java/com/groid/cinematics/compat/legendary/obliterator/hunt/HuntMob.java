package com.groid.cinematics.compat.legendary.obliterator.hunt;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.UUID;

/**
 * What the Hunt's own bodies share (the Sky Lance, the Seeker Drone): a GeckoLib body from assets/groidcinematics/{geo,textures,animations}/entity/hunt/&lt;name&gt;
 * (tools/host_mobs/hunt_mobs.py) with an idle and a move loop, named one-shot moves on an "act" controller, a death that plays out, and an owner: the
 * player it was sent for. It is not part of the Helvar host and answers to nothing of his.
 */
public abstract class HuntMob extends Monster implements GeoEntity {
    public static final String OWNER = "GroidHuntOwner";
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    protected final String ident;
    private final RawAnimation idle, move, death;

    protected HuntMob(EntityType<? extends Monster> type, Level level, String ident) {
        super(type, level);
        this.ident = ident;
        idle = RawAnimation.begin().thenLoop("animation." + ident + ".idle");
        move = RawAnimation.begin().thenLoop("animation." + ident + "." + moveName());
        death = RawAnimation.begin().thenPlayAndHold("animation." + ident + ".death");
        xpReward = 10;
        noCulling = true;
    }

    protected String moveName() {
        return "idle";
    }

    // ------------------------------------------------------------------ the beam it lays (drawn on the client, the cutscene's own scan beam)

    private static final EntityDataAccessor<Float> BEAM = SynchedEntityData.defineId(HuntMob.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Vector3f> BEAM_FROM = SynchedEntityData.defineId(HuntMob.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3f> BEAM_TO = SynchedEntityData.defineId(HuntMob.class, EntityDataSerializers.VECTOR3);

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BEAM, 0F);
        entityData.define(BEAM_FROM, new Vector3f());
        entityData.define(BEAM_TO, new Vector3f());
    }

    /** Lays the beam from {@code from} to {@code to} at {@code strength} 0 to 1 (0 puts it out). */
    protected void beam(Vec3 from, Vec3 to, float strength) {
        entityData.set(BEAM, strength);
        if (strength <= 0F) return;
        entityData.set(BEAM_FROM, from.toVector3f());
        entityData.set(BEAM_TO, to.toVector3f());
    }

    public float beamStrength() {
        return entityData.get(BEAM);
    }

    public Vec3 beamFrom() {
        return new Vec3(entityData.get(BEAM_FROM));
    }

    public Vec3 beamTo() {
        return new Vec3(entityData.get(BEAM_TO));
    }

    /** True if the beam makes rings where it lands, as the cutscene's does on you. */
    public boolean beamRings() {
        return false;
    }

    protected static AttributeSupplier.Builder base(double hp, double speed) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, hp).add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.FOLLOW_RANGE, 64).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ATTACK_DAMAGE, 0);
    }

    @Override
    protected void registerGoals() {}

    /** The one-shot moves this body can play on the "act" controller. */
    protected abstract String[] moves();

    protected int deathTicks() {
        return 30;
    }

    public void act(String name) {
        triggerAnim("act", name);
    }

    // ------------------------------------------------------------------ the one it was sent for

    public void setOwner(ServerPlayer p) {
        getPersistentData().putString(OWNER, p.getStringUUID());
    }

    /** Its quarry if they are here, alive, in this world; else null. */
    protected ServerPlayer owner() {
        if (!(level() instanceof ServerLevel level) || !getPersistentData().contains(OWNER)) return null;
        ServerPlayer p = level.getServer().getPlayerList().getPlayer(UUID.fromString(getPersistentData().getString(OWNER)));
        return p != null && p.isAlive() && !p.isSpectator() && p.level() == level ? p : null;
    }

    public boolean ownedBy(ServerPlayer p) {
        return p.getStringUUID().equals(getPersistentData().getString(OWNER));
    }

    protected void sound(SoundEvent s, float vol, float pitch) {
        level().playSound(null, blockPosition(), s, SoundSource.HOSTILE, vol, pitch);
    }

    // ------------------------------------------------------------------ what it is

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean causeFallDamage(float distance, float mult, DamageSource source) {
        return false;
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return other instanceof HuntMob || super.isAlliedTo(other);
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void tickDeath() {
        ++deathTime;
        if (deathTime >= deathTicks() && !level().isClientSide() && !isRemoved()) {
            level().broadcastEntityEvent(this, (byte) 60);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    protected float getSoundVolume() {
        return 0.7F;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.AMETHYST_BLOCK_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.AMETHYST_CLUSTER_BREAK;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {}

    // ------------------------------------------------------------------ animation

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "body", 4, s -> {
            if (isDeadOrDying()) return s.setAndContinue(death);
            return s.setAndContinue(s.isMoving() ? move : idle);
        }));
        var act = new AnimationController<>(this, "act", 3, s -> PlayState.STOP);
        for (String m : moves()) act.triggerableAnim(m, RawAnimation.begin().thenPlay("animation." + ident + "." + m));
        controllers.add(act);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
