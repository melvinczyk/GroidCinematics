package com.groid.cinematics.compat.vzling.wraith.entity;

import com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.StrafeAroundTargetGoal;
import com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.skeleton.ShootSkill;
import com.groid.cinematics.compat.vzling.wraith.entity.ai.skill.skeleton.SlashSkill;
import com.groid.cinematics.compat.vzling.wraith.init.ModEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import vzling.lib.animation.VzlingAnimation;
import vzling.lib.entity.mob.AbstractSkillEntity;
import vzling.lib.entity.mob.ISkillEntity;
import vzling.lib.entity.mob.ai.VzlingPathNavigateGround;
import vzling.lib.entity.mob.ai.goal.FreezeGoal;
import vzling.lib.entity.mob.ai.goal.MoveToTargetGoal;
import vzling.lib.entity.mob.ai.skill.SkillManager;

public class SoulSkeletonEntity extends AbstractSkillEntity {
    public static final EntityDataAccessor<Boolean> HAS_SPAWN_PROCESS = SynchedEntityData.defineId(SoulSkeletonEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> SPAWNED = SynchedEntityData.defineId(SoulSkeletonEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Optional<UUID>> OWNER_UNIQUE_ID = SynchedEntityData.defineId(SoulSkeletonEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    public final VzlingAnimation IDLE = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "soul_skeleton_idle"));
    public final VzlingAnimation SLASH = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "soul_skeleton_slash"));
    public final VzlingAnimation SPIKE = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "soul_skeleton_spike"));
    public final VzlingAnimation SHOOT = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "soul_skeleton_shoot"));
    public final VzlingAnimation SPAWN = VzlingAnimation.register(this, ResourceLocation.fromNamespaceAndPath("groidcinematics", "soul_skeleton_spawn"));
    public int spawnTick = 0;
    public final SkillManager<SoulSkeletonEntity> skillManager = new SkillManager(this, List.of(new SlashSkill(), new ShootSkill(), new ShootSkill()));

    public SoulSkeletonEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public SoulSkeletonEntity(Level level, boolean hasSpawnProcess) {
        this((EntityType)ModEntity.SOUL_SKELETON.get(), level);
        this.setHasSpawnProcess(hasSpawnProcess);
        if (hasSpawnProcess) {
            this.setSpawned(false);
            this.spawnTick = 0;
        } else {
            this.setSpawned(true);
        }

    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(OWNER_UNIQUE_ID, Optional.empty());
        this.entityData.define(SPAWNED, true);
        this.entityData.define(HAS_SPAWN_PROCESS, false);
    }

    public @Nullable SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor levelAccessor, @NotNull DifficultyInstance instance, @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData groupData, @Nullable CompoundTag tag) {
        this.applyRandomEquipment();
        return groupData;
    }

    public void applyRandomEquipment() {
        int equipmentSet = this.random.nextInt(4);
        switch (equipmentSet) {
            case 0:
                this.setItemSlot(EquipmentSlot.HEAD, Items.IRON_HELMET.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.CHEST, Items.IRON_CHESTPLATE.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.LEGS, Items.IRON_LEGGINGS.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.FEET, Items.IRON_BOOTS.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.MAINHAND, Items.BOW.getDefaultInstance());
                break;
            case 1:
                this.setItemSlot(EquipmentSlot.HEAD, Items.IRON_HELMET.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.CHEST, Items.IRON_CHESTPLATE.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.LEGS, Items.IRON_LEGGINGS.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.FEET, Items.IRON_BOOTS.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.MAINHAND, Items.IRON_SWORD.getDefaultInstance());
                break;
            case 2:
                this.setItemSlot(EquipmentSlot.HEAD, Items.CHAINMAIL_HELMET.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.CHEST, Items.CHAINMAIL_CHESTPLATE.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.LEGS, Items.CHAINMAIL_LEGGINGS.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.FEET, Items.CHAINMAIL_BOOTS.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.MAINHAND, Items.BOW.getDefaultInstance());
                break;
            case 3:
                this.setItemSlot(EquipmentSlot.HEAD, Items.CHAINMAIL_HELMET.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.CHEST, Items.CHAINMAIL_CHESTPLATE.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.LEGS, Items.CHAINMAIL_LEGGINGS.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.FEET, Items.CHAINMAIL_BOOTS.getDefaultInstance());
                this.setItemSlot(EquipmentSlot.MAINHAND, Items.DIAMOND_SWORD.getDefaultInstance());
        }

    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 22.0D).add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.ATTACK_DAMAGE, 3.0D).add(Attributes.FOLLOW_RANGE, 48.0D).add(Attributes.ARMOR, 0.0D);
    }

    public List<Integer> getSkillPool() {
        return this.isHolding((item) -> item.getItem() instanceof BowItem) ? List.of(1) : List.of(0);
    }

    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    public boolean doHurtTarget(Entity target) {
        boolean flag = super.doHurtTarget(target);
        if (flag && target instanceof LivingEntity livingTarget) {
            if (livingTarget instanceof Mob mobTarget) {
                mobTarget.setTarget(this);
                mobTarget.setLastHurtByMob(this);
            }
        }

        return flag;
    }

    public SkillManager<? extends ISkillEntity> getSkillManager() {
        return this.skillManager;
    }

    public void setTarget(@Nullable LivingEntity target) {
        if (target == null || this.getOwner() == null || !target.getUUID().equals(this.getOwner().getUUID())) {
            super.setTarget(target);
        }
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.SKELETON_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SKELETON_HURT;
    }

    public SoundEvent getDeathSound() {
        return SoundEvents.SKELETON_DEATH;
    }

    protected SoundEvent getStepSound() {
        return SoundEvents.SKELETON_STEP;
    }

    public void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
    }

    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FreezeGoal(() -> !this.isSpawned() && this.hasSpawnProcess()));
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(3, new StrafeAroundTargetGoal(this, 1.0D, 8.0F));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new MoveToTargetGoal(this, 1.0D, false));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Mob.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal(this, Player.class, true));
    }

    public boolean hurt(DamageSource source, float amount) {
        if (!this.isSpawned()) {
            return false;
        } else {
            if (source.getEntity() instanceof LivingEntity livingAttacker) {
                LivingEntity owner = this.getOwner();
                if (owner != null && livingAttacker.getUUID().equals(owner.getUUID())) {
                    return false;
                }

                if (livingAttacker instanceof SoulSkeletonEntity) {
                    SoulSkeletonEntity soulSkeletonAttacker = (SoulSkeletonEntity)livingAttacker;
                    LivingEntity attackerOwner = soulSkeletonAttacker.getOwner();
                    if (owner != null && attackerOwner != null && owner.getUUID().equals(attackerOwner.getUUID())) {
                        return false;
                    }
                }
            }

            return super.hurt(source, amount);
        }
    }

    public void tick() {
        super.tick();
        if (this.hasSpawnProcess() && !this.isSpawned()) {
            this.playAnimationIfStopped(this.SPAWN);
        } else {
            this.playAnimationIfStopped(this.IDLE);
        }

        if (!this.level().isClientSide && this.hasSpawnProcess() && !this.isSpawned()) {
            ++this.spawnTick;
            if (this.spawnTick >= 50) {
                this.setSpawned(true);
            }
        }

        if (this.level().isClientSide && this.hasSpawnProcess() && !this.isSpawned()) {
            this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, this.getX() + (this.random.nextDouble() - 0.5D) * 2.0D, this.getY() + 0.5D + (this.random.nextDouble() - 0.5D), this.getZ() + (this.random.nextDouble() - 0.5D) * 2.0D, 0.0D, 0.05D, 0.0D);

            for(int i = 0; i < 2; ++i) {
                this.level().addParticle(ParticleTypes.SOUL, this.getX() + (this.random.nextDouble() - 0.5D) * 2.0D, this.getY() + 0.5D + (this.random.nextDouble() - 0.5D), this.getZ() + (this.random.nextDouble() - 0.5D) * 2.0D, 0.0D, 0.1D, 0.0D);
            }
        }

        if (!this.level().isClientSide && this.isSpawned() && this.getOwner() != null) {
            if (this.getOwner() instanceof Mob mobOwner) {
                LivingEntity ownerTarget = mobOwner.getTarget();
                if (ownerTarget != null && this.getTarget() != ownerTarget) {
                    this.setTarget(ownerTarget);
                }
            }
        }

    }

    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide && this.isSpawned() && !this.isUsingSkill() && this.getTarget() != null) {
            if (this.isHolding((item) -> item.getItem() instanceof BowItem)) {
                this.setSkillType(1);
            } else {
                this.setSkillType(0);
            }
        }

    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        if (accessor.equals(USING_SKILL) && this.isUsingSkill()) {
            this.stopAllAnimStates();
            switch (this.getSkillType()) {
                case 0:
                    if (this.random.nextBoolean()) {
                        this.playAnimation(this.SLASH);
                    } else {
                        this.playAnimation(this.SPIKE);
                    }
                    break;
                case 1:
                    this.playAnimation(this.SHOOT);
            }
        }

        super.onSyncedDataUpdated(accessor);
    }

    private void stopAllAnimStates() {
        this.stopAnimation(this.SLASH);
        this.stopAnimation(this.SHOOT);
        this.stopAnimation(this.SPAWN);
    }

    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        return new VzlingPathNavigateGround(this, level);
    }

    public boolean isSpawned() {
        return this.entityData.get(SPAWNED);
    }

    public void setSpawned(boolean spawned) {
        this.entityData.set(SPAWNED, spawned);
    }

    public boolean hasSpawnProcess() {
        return this.entityData.get(HAS_SPAWN_PROCESS);
    }

    public void setHasSpawnProcess(boolean hasSpawnProcess) {
        this.entityData.set(HAS_SPAWN_PROCESS, hasSpawnProcess);
    }

    public void setOwner(@Nullable LivingEntity owner) {
        if (owner != null) {
            this.entityData.set(OWNER_UNIQUE_ID, Optional.of(owner.getUUID()));
        } else {
            this.entityData.set(OWNER_UNIQUE_ID, Optional.empty());
        }

    }

    public @Nullable LivingEntity getOwner() {
        Optional<UUID> ownerUUID = (Optional)this.entityData.get(OWNER_UNIQUE_ID);
        return ownerUUID.isPresent() && !this.level().isClientSide ? (LivingEntity)((ServerLevel)this.level()).getEntity((UUID)ownerUUID.get()) : null;
    }

    public void setOwnerId(@Nullable UUID ownerUUID) {
        if (ownerUUID != null) {
            this.entityData.set(OWNER_UNIQUE_ID, Optional.of(ownerUUID));
        } else {
            this.entityData.set(OWNER_UNIQUE_ID, Optional.empty());
        }

    }

    public @Nullable UUID getOwnerUUID() {
        return (UUID)((Optional)this.entityData.get(OWNER_UNIQUE_ID)).orElse((Object)null);
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.getOwnerUUID() != null) {
            tag.putUUID("Owner", this.getOwnerUUID());
        }

        tag.putBoolean("Spawned", this.isSpawned());
        tag.putBoolean("HasSpawnProcess", this.hasSpawnProcess());
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            this.setOwnerId(tag.getUUID("Owner"));
        }

        if (tag.contains("Spawned")) {
            this.setSpawned(tag.getBoolean("Spawned"));
        }

        if (tag.contains("HasSpawnProcess")) {
            this.setHasSpawnProcess(tag.getBoolean("HasSpawnProcess"));
        }

    }
}
