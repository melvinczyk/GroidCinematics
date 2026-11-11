package com.groid.cinematics.added.mebahel.dwarven.entity.custom;

import java.util.ArrayList;
import java.util.List;
import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityArmorConfig;
import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityDamageConfig;
import com.groid.cinematics.added.mebahel.dwarven.config.ModEntityHealthConfig;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.CustomRevengeGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_spider.DwarvenSpiderMeleeAttackGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_spider.DwarvenSpiderWanderFarGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.dwarven_spider.MineOreGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.summon.FollowOwnerGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.summon.OwnerHurtByTargetGoal;
import com.groid.cinematics.added.mebahel.dwarven.entity.ai.summon.OwnerHurtTargetGoal;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.entity.Entity.RemovalReason;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animatable.instance.SingletonAnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.ClientUtils;

public class DwemerSpiderEntity extends DwemerEntity implements GeoEntity {
   private final List<ItemStack> minedResources = new ArrayList();
   double rand;
   public static final EntityDataAccessor<Boolean> SHOOTING = SynchedEntityData.defineId(DwemerSpiderEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> SWINGING = SynchedEntityData.defineId(DwemerSpiderEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Float> COOLDOWN = SynchedEntityData.defineId(DwemerSpiderEntity.class, EntityDataSerializers.FLOAT);
   public static final EntityDataAccessor<String> ATTACK_NAME = SynchedEntityData.defineId(DwemerSpiderEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> IS_MINING = SynchedEntityData.defineId(DwemerSpiderEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> MINING_COOLDOWN = SynchedEntityData.defineId(DwemerSpiderEntity.class, EntityDataSerializers.INT);
   private final AnimatableInstanceCache factory = new SingletonAnimatableInstanceCache(this);
   public static final EntityDataAccessor<String> CURRENT_ANIMATION = SynchedEntityData.defineId(DwemerSpiderEntity.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Integer> DATA_ID_TYPE_VARIANT = SynchedEntityData.defineId(DwemerSpiderEntity.class, EntityDataSerializers.INT);

   public DwemerSpiderEntity(EntityType<? extends DwemerEntity> entityType, Level world) {
      super(entityType, world);
      this.ambientSoundTime = -this.getAmbientSoundInterval();
   }

   public float getCooldown() {
      return this.entityData.get(COOLDOWN);
   }

   public void setCooldown(float cooldown) {
      this.entityData.set(COOLDOWN, cooldown);
   }

   public boolean isShooting() {
      return this.entityData.get(SHOOTING);
   }

   public void setSwinging(boolean swinging) {
      this.entityData.set(SWINGING, swinging);
   }

   public boolean isSwinging() {
      return this.entityData.get(SWINGING);
   }

   public void setShooting(boolean shooting) {
      this.entityData.set(SHOOTING, shooting);
   }

   public void setAttackName(String attackName) {
      this.entityData.set(ATTACK_NAME, attackName);
   }

   public String getAttackName() {
      return (String)this.entityData.get(ATTACK_NAME);
   }

   public boolean shouldDespawnInPeaceful() {
      return this.level().getDifficulty() == Difficulty.PEACEFUL;
   }

   public String getCurrentAnimation() {
      return (String)this.entityData.get(CURRENT_ANIMATION);
   }

   public void setCurrentAnimation(String animation) {
      this.entityData.set(CURRENT_ANIMATION, animation);
   }

   public void tick() {
      super.tick();
      if (this.shouldDespawnInPeaceful()) {
         this.remove(RemovalReason.DISCARDED);
      }

      if (this.entityData.get(MINING_COOLDOWN) > 0) {
         this.entityData.set(MINING_COOLDOWN, this.entityData.get(MINING_COOLDOWN) - 1);
      }

   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOTING, false);
      this.entityData.define(SWINGING, false);
      this.entityData.define(COOLDOWN, 0.0F);
      this.entityData.define(DATA_ID_TYPE_VARIANT, 0);
      this.entityData.define(ATTACK_NAME, "attack");
      this.entityData.define(CURRENT_ANIMATION, "idle");
      this.entityData.define(IS_MINING, false);
      this.entityData.define(MINING_COOLDOWN, 200);
   }

   public static AttributeSupplier.Builder setAttributes() {
      return Monster.createMobAttributes().add(Attributes.FOLLOW_RANGE, 20.0D).add(Attributes.MAX_HEALTH, (double)ModEntityHealthConfig.dwemerSpiderEntityHealth).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.ARMOR, (double)ModEntityArmorConfig.dwemerSpiderEntityArmor).add(Attributes.ATTACK_DAMAGE, (double)ModEntityDamageConfig.dwemerSpiderEntityMeleeDamage).add(Attributes.KNOCKBACK_RESISTANCE, (double)0.6F).add(Attributes.ATTACK_KNOCKBACK, (double)0.15F);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new DwarvenSpiderMeleeAttackGoal(this, 1.0D, 0));
      this.goalSelector.addGoal(0, new FollowOwnerGoal(this, 1.0D, 7.0F, 5.0F, 20.0F));
      this.goalSelector.addGoal(3, new DwemerEntity.ConditionalGoal(new MineOreGoal(this), this::isWild));
      this.goalSelector.addGoal(5, new DwemerEntity.ConditionalGoal(new DwarvenSpiderWanderFarGoal(this, 1.0D, 1.0F), this::isWild));
      this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
      this.targetSelector.addGoal(3, new CustomRevengeGoal(this, DwemerEntity.class));
      this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Player.class, true, (player) -> this.shouldTargetPlayers() && !this.isOwner(player)));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Villager.class, true, (target) -> this.shouldTargetOverworldTargets() && !this.isAlliedTo(target)));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, IronGolem.class, true, (target) -> this.shouldTargetOverworldTargets() && !this.isAlliedTo(target)));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Raider.class, true, (target) -> this.shouldTargetOverworldTargets() && !this.isAlliedTo(target)));
      this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Zombie.class, true, (target) -> this.shouldTargetOverworldTargets() && !this.isAlliedTo(target)));
      this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, Monster.class, true, (target) -> this.isOwnedByPlayer() && !(target instanceof Creeper) && !(target instanceof EnderMan) && !(target instanceof Endermite) && !this.isAlliedTo(target)));
   }

   public void collectDroppedItems(BlockPos pos) {
      Level world = this.level();
      BlockState blockState = world.getBlockState(pos);

      for(ItemStack drop : Block.getDrops(blockState, (ServerLevel)world, pos, (BlockEntity)null)) {
         this.minedResources.add(drop);
         System.out.println("\ud83d\udce6 Dwarven Spider a récupéré : " + String.valueOf(drop));
      }

   }

   public void die(DamageSource source) {
      super.die(source);

      for(ItemStack stack : this.minedResources) {
         this.spawnAtLocation(stack);
      }

      this.minedResources.clear();
   }

   private <E extends GeoAnimatable> PlayState predicate(AnimationState<E> event) {
      if (!this.getHasSpawned()) {
         return PlayState.STOP;
      } else if (event.isMoving() && !this.isSwinging()) {
         event.getController().setAnimation(RawAnimation.begin().then("walk", LoopType.LOOP));
         this.setCurrentAnimation("walk");
         return PlayState.CONTINUE;
      } else {
         if (this.getEntityData().get(IS_MINING) && !this.isSwinging()) {
            this.setCurrentAnimation("mine");
            event.getController().setAnimation(RawAnimation.begin().then("mine", LoopType.LOOP));
         } else if (!this.isSwinging()) {
            this.setCurrentAnimation("idle");
            event.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
         }

         return PlayState.CONTINUE;
      }
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "spawning", 0, (event) -> {
         if (!this.getHasSpawned()) {
            event.getController().setAnimation(RawAnimation.begin().then("summon", LoopType.PLAY_ONCE));
            return PlayState.CONTINUE;
         } else {
            return PlayState.STOP;
         }
      })});
      controllers.add(new AnimationController[]{(new AnimationController(this, "controller", 4, this::predicate)).setSoundKeyframeHandler((state) -> {
         Player player = ClientUtils.getClientPlayer();
         if (player != null) {
            this.level().playSound(player, this.getX(), this.getY(), this.getZ(), ModSounds.DWARVEN_SPIDER_MINING, this.getSoundSource(), 0.5F, 0.6F);
         }

      })});
      controllers.add(new AnimationController[]{(new AnimationController(this, "attacking", 4, (state) -> PlayState.CONTINUE)).triggerableAnim("attack1", RawAnimation.begin().then("attack1", LoopType.PLAY_ONCE)).triggerableAnim("attack2", RawAnimation.begin().then("attack2", LoopType.PLAY_ONCE)).triggerableAnim("attack3", RawAnimation.begin().then("attack3", LoopType.PLAY_ONCE))});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.factory;
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      this.rand = Math.random();
      return this.rand < 0.5D ? ModSounds.DWARVEN_SPIDER_INJURED_1 : ModSounds.DWARVEN_SPIDER_INJURED_1;
   }

   protected SoundEvent getDeathSound() {
      this.rand = Math.random();
      return this.rand < 0.5D ? ModSounds.DWARVEN_SPIDER_DEATH_1 : ModSounds.DWARVEN_SPIDER_DEATH_1;
   }

   protected void playHurtSound(DamageSource source) {
      SoundEvent hurtSound = this.getHurtSound(source);
      if (hurtSound != null) {
         this.playSound(hurtSound, 0.45F, 1.0F);
      }

   }

   protected PathNavigation createNavigation(Level world) {
      return new GroundPathNavigation(this, world) {
         protected PathFinder createPathFinder(int range) {
            this.nodeEvaluator = new WalkNodeEvaluator();
            this.nodeEvaluator.setCanPassDoors(true);
            return new PathFinder(this.nodeEvaluator, range) {
               protected float distance(Node a, Node b) {
                  return a.distanceToXZ(b);
               }
            };
         }
      };
   }

   public int getAmbientSoundInterval() {
      return 240;
   }

   protected SoundEvent getAmbientSound() {
      return ModSounds.DWARVEN_SPIDER_AMBIENT_1;
   }

   public void playAmbientSound() {
      SoundEvent soundEvent = this.getAmbientSound();
      if (soundEvent != null) {
         this.playSound(soundEvent, 0.35F, 1.0F);
      }

   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putInt("Variant", this.getTypeVariant());
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.entityData.set(DATA_ID_TYPE_VARIANT, nbt.getInt("Variant"));
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType spawnReason, @Nullable SpawnGroupData entityData, @Nullable CompoundTag entityNbt) {
      return super.finalizeSpawn(world, difficulty, spawnReason, entityData, entityNbt);
   }

   private int getTypeVariant() {
      return this.entityData.get(DATA_ID_TYPE_VARIANT);
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(ModSounds.DWARVEN_SPIDER_WALK, 0.15F, 1.0F);
   }

   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         private static final float BODY_TURN_SPEED = 8.0F;
         private static final float HEAD_TURN_SPEED = 12.0F;

         public void clientTick() {
            if (DwemerSpiderEntity.this.isSwinging()) {
               float desired = DwemerSpiderEntity.this.getYRot();
               float newBody = Mth.approachDegrees(DwemerSpiderEntity.this.yBodyRot, desired, 8.0F);
               float newHead = Mth.approachDegrees(DwemerSpiderEntity.this.yHeadRot, desired, 12.0F);
               DwemerSpiderEntity.this.setYBodyRot(newBody);
               DwemerSpiderEntity.this.setYHeadRot(newHead);
            } else {
               super.clientTick();
            }
         }
      };
   }
}
