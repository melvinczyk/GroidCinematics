package com.groid.cinematics.added.archaion.entities;

import com.groid.cinematics.added.archaion.api.client.animation.ACAnimation;
import com.groid.cinematics.added.archaion.api.client.animation.EntityAnimationManager;
import com.groid.cinematics.added.archaion.api.entity.ActionManager;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.Archaic;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import com.groid.cinematics.added.archaion.entities.ai.actions.BraveJumpOnAction;
import com.groid.cinematics.added.archaion.entities.ai.goals.BraveDistanceAwayGoal;
import com.groid.cinematics.added.archaion.entities.ai.goals.BraveSpreadTargetGoal;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class Brave
extends Monster
implements ACEntity<Brave>,
Archaic,
PowerableMob {
    public static final EntityDataAccessor<Boolean> IS_CHARGED = SynchedEntityData.defineId(Brave.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    public final EntityAnimationManager animationManager = new EntityAnimationManager((Entity)this);
    public final ActionManager<Brave> attackManager = new ActionManager<Brave>(this);
    public final ACAnimation jumpingAnim = new ACAnimation((Entity)this);
    public final ACAnimation shootingAnim = new ACAnimation((Entity)this);
    @Nullable
    private UUID ownerUUID;

    public Brave(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(BlockPathTypes.TRAPDOOR, -1.0f);
        this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, -1.0f);
        this.xpReward = 20;
        this.attackManager.addAction((ManagedAction<Brave>)new BraveJumpOnAction(this), 100);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, (double)0.35f).add(Attributes.MAX_HEALTH, 55.0).add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.ATTACK_DAMAGE, 12.0);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, (Goal)new FloatGoal((Mob)this));
        this.goalSelector.addGoal(2, (Goal)new BraveDistanceAwayGoal(this, 1.1, 18.0));
        this.targetSelector.addGoal(1, (Goal)new BraveSpreadTargetGoal(this));
        this.targetSelector.addGoal(2, (Goal)new HurtByTargetGoal((PathfinderMob)this, new Class[0]));
        this.targetSelector.addGoal(3, (Goal)new NearestAttackableTargetGoal((Mob)this, IronGolem.class, true));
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

    public boolean mustRetreat(Vec3 target) {
        Vec3 ourPosition = this.blockPosition().getCenter();
        return Math.hypot(target.x - ourPosition.x, target.z - ourPosition.z) < 15.0 && Math.abs(target.y - ourPosition.y) < 15.0;
    }

    @Override
    public EntityAnimationManager getAnimationManager() {
        return this.animationManager;
    }

    @Override
    public List<ActionManager<Brave>> getActionManagers() {
        return List.of(this.attackManager);
    }

    public boolean canAttack(LivingEntity target) {
        return (target.getType() == EntityType.PLAYER || target.getType() == EntityType.IRON_GOLEM) && super.canAttack(target);
    }

    public int getMaxHeadYRot() {
        return 30;
    }

    @Nullable
    protected SoundEvent getAmbientSound() {
        return (SoundEvent)ACSounds.BRAVE_AMBIENT.get();
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return (SoundEvent)ACSounds.BRAVE_HURT.get();
    }

    protected SoundEvent getDeathSound() {
        return (SoundEvent)ACSounds.BRAVE_DEATH.get();
    }

    protected void checkFallDamage(double ya, boolean onGround, BlockState onState, BlockPos pos) {
    }

    protected void playStepSound(BlockPos pos, BlockState blockState) {
    }

    protected void playMuffledStepSound(BlockState blockState, BlockPos pos) {
    }

    protected void playCombinationStepSounds(BlockState primaryStepSound, BlockState secondaryStepSound, BlockPos primaryPos, BlockPos secondaryPos) {
    }

    /** GROID: 1.21's EntityType eyeHeight, which 1.20.1 has no builder call for. */
    @Override
    protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions dimensions) {
        return 1.3452f;
    }
}
