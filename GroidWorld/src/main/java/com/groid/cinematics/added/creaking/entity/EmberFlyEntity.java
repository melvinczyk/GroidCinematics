package com.groid.cinematics.added.creaking.entity;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import com.groid.cinematics.added.creaking.CkEntities;
import com.groid.cinematics.added.creaking.procedures.AttackingconditionProcedure;
import com.groid.cinematics.added.creaking.procedures.EmberFlyEntityDiesProcedure;
import com.groid.cinematics.added.creaking.procedures.EmberFlyEntityIsHurtProcedure;
import com.groid.cinematics.added.creaking.procedures.EmberFlyOnEntityTickUpdateProcedure;
import com.groid.cinematics.added.creaking.procedures.EmberFlyOnInitialEntitySpawnProcedure;
import com.groid.cinematics.added.creaking.procedures.TargetingconditionsProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;
import net.minecraftforge.items.wrapper.EntityArmorInvWrapper;
import net.minecraftforge.items.wrapper.EntityHandsInvWrapper;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimationController.State;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class EmberFlyEntity extends Monster implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(EmberFlyEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(EmberFlyEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(EmberFlyEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> DATA_Item_Holding = SynchedEntityData.defineId(EmberFlyEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> DATA_Craried_Item = SynchedEntityData.defineId(EmberFlyEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> DATA_Block_Finding = SynchedEntityData.defineId(EmberFlyEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_Item_inventory_number = SynchedEntityData.defineId(EmberFlyEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_Spawned = SynchedEntityData.defineId(EmberFlyEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Friendli = SynchedEntityData.defineId(EmberFlyEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   private final ItemStackHandler inventory = new ItemStackHandler(1) {
      public int getSlotLimit(int slot) {
         return 64;
      }
   };
   private final CombinedInvWrapper combined = new CombinedInvWrapper(new IItemHandlerModifiable[]{this.inventory, new EntityHandsInvWrapper(this), new EntityArmorInvWrapper(this)});
   String prevAnim = "empty";

   public EmberFlyEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)CkEntities.AMBER_FLY.get(), world);
   }

   public EmberFlyEntity(EntityType<EmberFlyEntity> type, Level world) {
      super(type, world);
      this.xpReward = 0;
      this.setNoAi(false);
      this.setMaxUpStep(0.6F);
      this.setPersistenceRequired();
      this.moveControl = new FlyingMoveControl(this, 10, true);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "letajici_vec");
      this.entityData.define(DATA_Item_Holding, false);
      this.entityData.define(DATA_Craried_Item, "");
      this.entityData.define(DATA_Block_Finding, false);
      this.entityData.define(DATA_Item_inventory_number, 0);
      this.entityData.define(DATA_Spawned, false);
      this.entityData.define(DATA_Friendli, false);
   }

   public void setTexture(String texture) {
      this.entityData.set(TEXTURE, texture);
   }

   public String getTexture() {
      return (String)this.entityData.get(TEXTURE);
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   protected PathNavigation createNavigation(Level world) {
      return new FlyingPathNavigation(this, world);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal(this, Player.class, false, true) {
         public boolean canUse() {
            double x = EmberFlyEntity.this.getX();
            double y = EmberFlyEntity.this.getY();
            double z = EmberFlyEntity.this.getZ();
            Entity entity = EmberFlyEntity.this;
            Level world = EmberFlyEntity.this.level();
            return super.canUse() && TargetingconditionsProcedure.execute(entity);
         }
      });
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false) {
         protected double getAttackReachSqr(LivingEntity entity) {
            return (double)(this.mob.getBbWidth() * this.mob.getBbWidth() + entity.getBbWidth());
         }

         public boolean canUse() {
            double x = EmberFlyEntity.this.getX();
            double y = EmberFlyEntity.this.getY();
            double z = EmberFlyEntity.this.getZ();
            Entity entity = EmberFlyEntity.this;
            Level world = EmberFlyEntity.this.level();
            return super.canUse() && AttackingconditionProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = EmberFlyEntity.this.getX();
            double y = EmberFlyEntity.this.getY();
            double z = EmberFlyEntity.this.getZ();
            Entity entity = EmberFlyEntity.this;
            Level world = EmberFlyEntity.this.level();
            return super.canContinueToUse() && AttackingconditionProcedure.execute(entity);
         }
      });
      this.goalSelector.addGoal(3, new RandomStrollGoal(this, 0.8D, 20) {
         protected Vec3 getPosition() {
            RandomSource random = EmberFlyEntity.this.getRandom();
            double dir_x = EmberFlyEntity.this.getX() + (double)((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double dir_y = EmberFlyEntity.this.getY() + (double)((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            double dir_z = EmberFlyEntity.this.getZ() + (double)((random.nextFloat() * 2.0F - 1.0F) * 16.0F);
            return new Vec3(dir_x, dir_y, dir_z);
         }
      });
      this.targetSelector.addGoal(4, (new HurtByTargetGoal(this) {
         public boolean canUse() {
            double x = EmberFlyEntity.this.getX();
            double y = EmberFlyEntity.this.getY();
            double z = EmberFlyEntity.this.getZ();
            Entity entity = EmberFlyEntity.this;
            Level world = EmberFlyEntity.this.level();
            return super.canUse() && AttackingconditionProcedure.execute(entity);
         }

         public boolean canContinueToUse() {
            double x = EmberFlyEntity.this.getX();
            double y = EmberFlyEntity.this.getY();
            double z = EmberFlyEntity.this.getZ();
            Entity entity = EmberFlyEntity.this;
            Level world = EmberFlyEntity.this.level();
            return super.canContinueToUse() && AttackingconditionProcedure.execute(entity);
         }
      }).setAlertOthers(new Class[0]));
      this.goalSelector.addGoal(5, new LeapAtTargetGoal(this, 0.5F));
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public SoundEvent getHurtSound(DamageSource ds) {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.hurt"));
   }

   public SoundEvent getDeathSound() {
      return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.death"));
   }

   public boolean causeFallDamage(float l, float d, DamageSource source) {
      return false;
   }

   public boolean hurt(DamageSource source, float amount) {
      EmberFlyEntityIsHurtProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ());
      if (source.is(DamageTypes.FALL)) {
         return false;
      } else if (source.is(DamageTypes.WITHER)) {
         return false;
      } else {
         return source.is(DamageTypes.WITHER_SKULL) ? false : super.hurt(source, amount);
      }
   }

   public void die(DamageSource source) {
      super.die(source);
      EmberFlyEntityDiesProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ());
   }

   public SpawnGroupData finalizeSpawn(ServerLevelAccessor world, DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData livingdata, @Nullable CompoundTag tag) {
      SpawnGroupData retval = super.finalizeSpawn(world, difficulty, reason, livingdata, tag);
      EmberFlyOnInitialEntitySpawnProcedure.execute(world, this);
      return retval;
   }

   public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> capability, @Nullable Direction side) {
      return this.isAlive() && capability == ForgeCapabilities.ITEM_HANDLER && side == null ? LazyOptional.of(() -> this.combined).cast() : super.getCapability(capability, side);
   }

   protected void dropEquipment() {
      super.dropEquipment();

      for(int i = 0; i < this.inventory.getSlots(); ++i) {
         ItemStack itemstack = this.inventory.getStackInSlot(i);
         if (!itemstack.isEmpty() && !EnchantmentHelper.hasVanishingCurse(itemstack)) {
            this.spawnAtLocation(itemstack);
         }
      }

   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.put("InventoryCustom", this.inventory.serializeNBT());
      compound.putString("Texture", this.getTexture());
      compound.putBoolean("DataItem_Holding", this.entityData.get(DATA_Item_Holding));
      compound.putString("DataCraried_Item", (String)this.entityData.get(DATA_Craried_Item));
      compound.putBoolean("DataBlock_Finding", this.entityData.get(DATA_Block_Finding));
      compound.putInt("DataItem_inventory_number", this.entityData.get(DATA_Item_inventory_number));
      compound.putBoolean("DataSpawned", this.entityData.get(DATA_Spawned));
      compound.putBoolean("DataFriendli", this.entityData.get(DATA_Friendli));
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      Tag inventoryCustom = compound.get("InventoryCustom");
      if (inventoryCustom instanceof CompoundTag inventoryTag) {
         this.inventory.deserializeNBT(inventoryTag);
      }

      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("DataItem_Holding")) {
         this.entityData.set(DATA_Item_Holding, compound.getBoolean("DataItem_Holding"));
      }

      if (compound.contains("DataCraried_Item")) {
         this.entityData.set(DATA_Craried_Item, compound.getString("DataCraried_Item"));
      }

      if (compound.contains("DataBlock_Finding")) {
         this.entityData.set(DATA_Block_Finding, compound.getBoolean("DataBlock_Finding"));
      }

      if (compound.contains("DataItem_inventory_number")) {
         this.entityData.set(DATA_Item_inventory_number, compound.getInt("DataItem_inventory_number"));
      }

      if (compound.contains("DataSpawned")) {
         this.entityData.set(DATA_Spawned, compound.getBoolean("DataSpawned"));
      }

      if (compound.contains("DataFriendli")) {
         this.entityData.set(DATA_Friendli, compound.getBoolean("DataFriendli"));
      }

   }

   public void baseTick() {
      super.baseTick();
      EmberFlyOnEntityTickUpdateProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ(), this);
      this.refreshDimensions();
   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.0F);
   }

   protected void checkFallDamage(double y, boolean onGroundIn, BlockState state, BlockPos pos) {
   }

   public void setNoGravity(boolean ignored) {
      super.setNoGravity(true);
   }

   public void aiStep() {
      super.aiStep();
      this.setNoGravity(true);
   }

   public static void init() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.4D);
      builder = builder.add(Attributes.MAX_HEALTH, 15.0D);
      builder = builder.add(Attributes.ARMOR, 0.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 4.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 16.0D);
      return builder.add(Attributes.FLYING_SPEED, 0.4D);
   }

   private PlayState movementPredicate(AnimationState event) {
      if (this.animationprocedure.equals("empty")) {
         if (this.isShiftKeyDown()) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("animation.vaska.fly_item"));
         } else {
            return !this.onGround() ? event.setAndContinue(RawAnimation.begin().thenLoop("animation.vaska.fly")) : event.setAndContinue(RawAnimation.begin().thenLoop("animation.vaska.idle"));
         }
      } else {
         return PlayState.STOP;
      }
   }

   private PlayState attackingPredicate(AnimationState event) {
      double d1 = this.getX() - this.xOld;
      double d0 = this.getZ() - this.zOld;
      float velocity = (float)Math.sqrt(d1 * d1 + d0 * d0);
      if (this.getAttackAnim(event.getPartialTick()) > 0.0F && !this.swinging) {
         this.swinging = true;
         this.lastSwing = this.level().getGameTime();
      }

      if (this.swinging && this.lastSwing + 7L <= this.level().getGameTime()) {
         this.swinging = false;
      }

      if (this.swinging && event.getController().getAnimationState() == State.STOPPED) {
         event.getController().forceAnimationReset();
         return event.setAndContinue(RawAnimation.begin().thenPlay("animation.vaska.attack"));
      } else {
         return PlayState.CONTINUE;
      }
   }

   private PlayState procedurePredicate(AnimationState event) {
      if (!this.animationprocedure.equals("empty") && event.getController().getAnimationState() == State.STOPPED || !this.animationprocedure.equals(this.prevAnim) && !this.animationprocedure.equals("empty")) {
         if (!this.animationprocedure.equals(this.prevAnim)) {
            event.getController().forceAnimationReset();
         }

         event.getController().setAnimation(RawAnimation.begin().thenPlay(this.animationprocedure));
         if (event.getController().getAnimationState() == State.STOPPED) {
            this.animationprocedure = "empty";
            event.getController().forceAnimationReset();
         }
      } else if (this.animationprocedure.equals("empty")) {
         this.prevAnim = "empty";
         return PlayState.STOP;
      }

      this.prevAnim = this.animationprocedure;
      return PlayState.CONTINUE;
   }

   protected void tickDeath() {
      ++this.deathTime;
      if (this.deathTime == 20) {
         this.remove(RemovalReason.KILLED);
         this.dropExperience();
      }

   }

   public String getSyncedAnimation() {
      return (String)this.entityData.get(ANIMATION);
   }

   public void setAnimation(String animation) {
      this.entityData.set(ANIMATION, animation);
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar data) {
      data.add(new AnimationController[]{new AnimationController(this, "movement", 4, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "attacking", 4, this::attackingPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 4, this::procedurePredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
