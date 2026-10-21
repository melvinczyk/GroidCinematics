package com.groid.cinematics.openhand.caravan;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The cult's procession cart (tools/gen_chariot_assets.py). Scenery that the {@link Caravan} drives by hand along its road: no AI, no gravity, cannot be hurt;
 * the Preacher rides it and the golems are yoked before it. A Mob (not a bare Entity) so that the client smooths its steps between the server's. While
 * {@link #moving()} its wheels turn; it stands still and tolls when the caravan is halted or broken.
 */
public final class CaravanChariot extends Mob implements GeoEntity {
    private static final EntityDataAccessor<Boolean> MOVING = SynchedEntityData.defineId(CaravanChariot.class, EntityDataSerializers.BOOLEAN);
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle"), ROLL = RawAnimation.begin().thenLoop("roll");
    /** Trotting Wagons' Royal Wagon stands in for our own cart when that mod is installed (client/ChariotRenderer). */
    public static boolean royal() {
        return net.minecraftforge.fml.ModList.get().isLoaded("trotting_wagons");
    }

    private static final RawAnimation WAGON_ROLL = RawAnimation.begin().thenLoop("move.forwards");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public CaravanChariot(EntityType<? extends Mob> type, Level level) {
        super(type, level);
        setNoAi(true);
        setNoGravity(true);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    public boolean moving() {
        return entityData.get(MOVING);
    }

    public void setMoving(boolean m) {
        if (m != moving()) entityData.set(MOVING, m);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(MOVING, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(source, amount);   // only /kill and the void
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeLeashed(net.minecraft.world.entity.player.Player player) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double dist) {
        return false;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty();
    }

    /** The Preacher sits on the driver's bench at the wagon's front (Royal Wagon) or stands on the deck of our own cart. */
    @Override
    public double getPassengersRidingOffset() {
        return royal() ? 1.15 : 0.7;
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        if (!hasPassenger(passenger)) return;
        double yaw = Math.toRadians(getYRot()), ahead = royal() ? 1.9 : 0;
        move.accept(passenger, getX() - Math.sin(yaw) * ahead, getY() + getPassengersRidingOffset() + passenger.getMyRidingOffset(), getZ() + Math.cos(yaw) * ahead);
    }

    /** The prisoners' chains hang from the cart's tail, low. */
    @Override
    public net.minecraft.world.phys.Vec3 getRopeHoldPosition(float partialTick) {
        double yaw = Math.toRadians(getYRot());
        return getPosition(partialTick).add(Math.sin(yaw) * 2.6, 0.9, -Math.cos(yaw) * 2.6);
    }

    @Override
    public void knockback(double strength, double x, double z) {}

    @Override
    public void push(double x, double y, double z) {}

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "move", 4, s -> royal() ? (moving() ? s.setAndContinue(WAGON_ROLL) : software.bernie.geckolib.core.object.PlayState.STOP) : s.setAndContinue(moving() ? ROLL : IDLE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
