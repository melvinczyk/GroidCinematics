package com.groid.cinematics.added.archaion.entities;

import com.groid.cinematics.added.archaion.api.client.animation.ACAnimation;
import com.groid.cinematics.added.archaion.api.client.animation.EntityAnimationManager;
import com.groid.cinematics.added.archaion.api.entity.ActionManager;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.Archaic;
import com.groid.cinematics.added.archaion.entities.Wight;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import com.groid.cinematics.added.archaion.entities.ai.actions.SentinelChargeAction;
import com.groid.cinematics.added.archaion.entities.ai.controls.pathnav.LargeEntityPathNavigation;
import com.groid.cinematics.added.archaion.entities.ai.goals.PickUpRidersGoal;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class DeepslateSentinel
extends Monster
implements ACEntity<DeepslateSentinel>,
Archaic,
PowerableMob {
    public static final EntityDataAccessor<Boolean> IS_CHARGED = SynchedEntityData.defineId(DeepslateSentinel.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private final EntityAnimationManager animationManager = new EntityAnimationManager((Entity)this);
    private final ActionManager<DeepslateSentinel> attackManager = new ActionManager<DeepslateSentinel>(this);
    public final ACAnimation chargeAnim = new ACAnimation((Entity)this);
    private int chargeCooldownTicks;
    @Nullable
    private UUID ownerUUID;

    public DeepslateSentinel(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.navigation = new LargeEntityPathNavigation((Mob)this, level);
        this.attackManager.addAction((ManagedAction<DeepslateSentinel>)new SentinelChargeAction(this), 100);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(IS_CHARGED, false);
    }

    @Override
    public boolean isCharged() {
        return (Boolean)this.entityData.get(IS_CHARGED);
    }

    public boolean isPowered() {
        return this.isCharged();
    }

    @Override
    public void setCharged(boolean charged) {
        this.entityData.set(IS_CHARGED, charged);
    }

    @Override
    @Nullable
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    @Override
    public void setOwnerUUID(@Nullable UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
    }

    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        this.setCharged(input.getBoolean("isCharged"));
        if (input.contains("ownerUUID")) {
            this.ownerUUID = UUID.fromString(input.getString("ownerUUID"));
        }
    }

    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("isCharged", this.isCharged());
        if (this.ownerUUID != null) {
            output.putString("ownerUUID", this.ownerUUID.toString());
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 100.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 15.0).add(Attributes.ARMOR, 8.0).add(Attributes.ARMOR_TOUGHNESS, 4.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    public EntityAnimationManager getAnimationManager() {
        return this.animationManager;
    }

    @Override
    public List<ActionManager<DeepslateSentinel>> getActionManagers() {
        return List.of(this.attackManager);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, (Goal)new FloatGoal((Mob)this));
        this.goalSelector.addGoal(1, (Goal)new PickUpRidersGoal(this, 1.0, 32.0));
        this.goalSelector.addGoal(2, (Goal)new MoveTowardsTargetGoal((PathfinderMob)this, 1.0, 48.0f));
        this.goalSelector.addGoal(6, (Goal)new LookAtPlayerGoal((Mob)this, Player.class, 0.0f));
        this.targetSelector.addGoal(1, (Goal)new NearestAttackableTargetGoal((Mob)this, Player.class, true));
    }

    public void tick() {
        if (this.chargeCooldownTicks > 0) {
            --this.chargeCooldownTicks;
        }
        super.tick();
    }

    public boolean isChargeOnCooldown() {
        return this.chargeCooldownTicks > 0;
    }

    public void startChargeCooldown() {
        this.chargeCooldownTicks = this.random.nextIntBetweenInclusive(180, 220);
    }

    public boolean hasNearbyRidersToPickup(double searchRadius) {
        if (!this.getPassengers().isEmpty()) {
            return false;
        }
        AABB box = this.getBoundingBox().inflate(searchRadius);
        Predicate<Entity> free = e -> e.isAlive() && !e.isPassenger();
        return !this.level().getEntitiesOfClass(Wight.class, box, free).isEmpty();
    }

    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty() && passenger instanceof Wight;
    }

    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        float forwardOffset = 0.5f;
        float height = dimensions.height * scale;
        return new Vec3(0.0, (double)height, (double)(forwardOffset * scale)).yRot(-this.getYRot() * ((float)Math.PI / 180));
    }

    @Nullable
    public LivingEntity getControllingPassenger() {
        return this.hasNearbyRidersToPickup(32.0) ? null : super.getControllingPassenger();
    }

    @Nullable
    protected SoundEvent getAmbientSound() {
        return (SoundEvent)ACSounds.SENTINEL_AMBIENT.get();
    }

    protected float getSoundVolume() {
        return 2.0f;
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return (SoundEvent)ACSounds.SENTINEL_HURT.get();
    }

    protected SoundEvent getDeathSound() {
        return (SoundEvent)ACSounds.SENTINEL_DEATH.get();
    }

    /** GROID: 1.21's EntityType eyeHeight, which 1.20.1 has no builder call for. */
    @Override
    protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions dimensions) {
        return 1.05f;
    }
}
