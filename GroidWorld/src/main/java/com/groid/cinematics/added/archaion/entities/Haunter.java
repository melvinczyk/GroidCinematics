package com.groid.cinematics.added.archaion.entities;

import com.groid.cinematics.added.archaion.api.client.animation.ACAnimation;
import com.groid.cinematics.added.archaion.api.client.animation.EntityAnimationManager;
import com.groid.cinematics.added.archaion.api.entity.ActionManager;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.Archaic;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import com.groid.cinematics.added.archaion.entities.ai.actions.HaunterExplodeAction;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class Haunter
extends Monster
implements ACEntity<Haunter>,
Archaic,
PowerableMob {
    public static final EntityDataAccessor<Boolean> IS_CHARGED = SynchedEntityData.defineId(Haunter.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> IS_SWELLING = SynchedEntityData.defineId(Haunter.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    public final EntityAnimationManager animationManager = new EntityAnimationManager((Entity)this);
    public final ActionManager<Haunter> attackManager = new ActionManager<Haunter>(this);
    public final ACAnimation explodingAnim = new ACAnimation((Entity)this);
    public int explodingCooldown;
    @Nullable
    private UUID ownerUUID;

    public Haunter(EntityType<? extends Haunter> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 12;
        this.attackManager.addAction((ManagedAction<Haunter>)new HaunterExplodeAction(this), 100);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(IS_CHARGED, false);
        this.entityData.define(IS_SWELLING, false);
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide() && this.explodingCooldown > 0) {
            --this.explodingCooldown;
        }
    }

    public boolean isSwelling() {
        return (Boolean)this.entityData.get(IS_SWELLING);
    }

    public void setSwelling(boolean swelling) {
        this.entityData.set(IS_SWELLING, swelling);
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
    public void setOwnerUUID(@Nullable UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
    }

    @Override
    @Nullable
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    @Nullable
    public LivingEntity getOwner() {
        if (this.ownerUUID == null) {
            return null;
        }
        Level level = this.level();
        if (level instanceof ServerLevel) {
            LivingEntity living;
            ServerLevel serverLevel = (ServerLevel)level;
            Entity entity = serverLevel.getEntity(this.ownerUUID);
            return entity instanceof LivingEntity ? (living = (LivingEntity)entity) : null;
        }
        return null;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 32.0);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(4, (Goal)new MeleeAttackGoal((PathfinderMob)this, 1.0, false));
        this.goalSelector.addGoal(2, (Goal)new LookAtPlayerGoal((Mob)this, Player.class, 8.0f));
        this.targetSelector.addGoal(1, (Goal)new NearestAttackableTargetGoal((Mob)this, Player.class, true));
    }

    @Override
    public EntityAnimationManager getAnimationManager() {
        return this.animationManager;
    }

    @Override
    public List<ActionManager<Haunter>> getActionManagers() {
        return List.of(this.attackManager);
    }

    public boolean canAttack(LivingEntity target) {
        return (target.getType() == EntityType.PLAYER || target.getType() == EntityType.IRON_GOLEM) && super.canAttack(target);
    }

    public boolean doHurtTarget(Entity target) {
        return false;
    }

    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        this.setCharged(input.getBoolean("isCharged"));
        this.explodingCooldown = input.getInt("explodingCooldown");
        if (input.contains("ownerUUID")) {
            this.ownerUUID = UUID.fromString(input.getString("ownerUUID"));
        }
    }

    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("isCharged", this.isCharged());
        output.putInt("explodingCooldown", this.explodingCooldown);
        if (this.ownerUUID != null) {
            output.putString("ownerUUID", this.ownerUUID.toString());
        }
    }

    protected void dropExperience() {
        this.xpReward = this.archaicXpReward(this.xpReward);
        super.dropExperience();
    }

    @Nullable
    protected SoundEvent getAmbientSound() {
        return (SoundEvent)ACSounds.HAUNTER_AMBIENT.get();
    }

    @Nullable
    protected SoundEvent getHurtSound(DamageSource source) {
        return (SoundEvent)ACSounds.HAUNTER_HURT.get();
    }

    @Nullable
    protected SoundEvent getDeathSound() {
        return (SoundEvent)ACSounds.HAUNTER_HURT.get();
    }

    /** GROID: 1.21's EntityType eyeHeight, which 1.20.1 has no builder call for. */
    @Override
    protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions dimensions) {
        return 2.2f;
    }
}
