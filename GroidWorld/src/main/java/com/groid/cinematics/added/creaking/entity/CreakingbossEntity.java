package com.groid.cinematics.added.creaking.entity;

import com.groid.cinematics.added.creaking.CkEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.AnimationController.State;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CreakingbossEntity extends PathfinderMob implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<Boolean> DATA_Looked = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Targeting = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Nervs_Damage = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Locating = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Scaring = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_Anger_Level = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_Block_Locating = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Watching = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Boss = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Death = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Cealing = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Boolean> DATA_Anger_Player_Locating = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<Integer> DATA_Shild_Cooldown = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.INT);
   public static final EntityDataAccessor<Boolean> DATA_Atackning = SynchedEntityData.defineId(CreakingbossEntity.class, EntityDataSerializers.BOOLEAN);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "empty";
   String prevAnim = "empty";

   public CreakingbossEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)CkEntities.CREAKINGBOSS.get(), world);
   }

   public CreakingbossEntity(EntityType<CreakingbossEntity> type, Level world) {
      super(type, world);
      this.xpReward = 0;
      this.setNoAi(true);
      this.setMaxUpStep(0.6F);
      this.setPersistenceRequired();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "creaking_boss3");
      this.entityData.define(DATA_Looked, false);
      this.entityData.define(DATA_Targeting, false);
      this.entityData.define(DATA_Nervs_Damage, false);
      this.entityData.define(DATA_Locating, false);
      this.entityData.define(DATA_Scaring, false);
      this.entityData.define(DATA_Anger_Level, 0);
      this.entityData.define(DATA_Block_Locating, false);
      this.entityData.define(DATA_Watching, false);
      this.entityData.define(DATA_Boss, false);
      this.entityData.define(DATA_Death, false);
      this.entityData.define(DATA_Cealing, false);
      this.entityData.define(DATA_Anger_Player_Locating, false);
      this.entityData.define(DATA_Shild_Cooldown, 0);
      this.entityData.define(DATA_Atackning, false);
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

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypes.IN_FIRE)) {
         return false;
      } else if (source.getDirectEntity() instanceof AbstractArrow) {
         return false;
      } else if (source.getDirectEntity() instanceof Player) {
         return false;
      } else if (!(source.getDirectEntity() instanceof ThrownPotion) && !(source.getDirectEntity() instanceof AreaEffectCloud)) {
         if (source.is(DamageTypes.FALL)) {
            return false;
         } else if (source.is(DamageTypes.CACTUS)) {
            return false;
         } else if (source.is(DamageTypes.DROWN)) {
            return false;
         } else if (source.is(DamageTypes.EXPLOSION)) {
            return false;
         } else if (source.is(DamageTypes.TRIDENT)) {
            return false;
         } else if (source.is(DamageTypes.FALLING_ANVIL)) {
            return false;
         } else if (source.is(DamageTypes.DRAGON_BREATH)) {
            return false;
         } else if (source.is(DamageTypes.WITHER)) {
            return false;
         } else {
            return source.is(DamageTypes.WITHER_SKULL) ? false : super.hurt(source, amount);
         }
      } else {
         return false;
      }
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
      compound.putBoolean("DataLooked", this.entityData.get(DATA_Looked));
      compound.putBoolean("DataTargeting", this.entityData.get(DATA_Targeting));
      compound.putBoolean("DataNervs_Damage", this.entityData.get(DATA_Nervs_Damage));
      compound.putBoolean("DataLocating", this.entityData.get(DATA_Locating));
      compound.putBoolean("DataScaring", this.entityData.get(DATA_Scaring));
      compound.putInt("DataAnger_Level", this.entityData.get(DATA_Anger_Level));
      compound.putBoolean("DataBlock_Locating", this.entityData.get(DATA_Block_Locating));
      compound.putBoolean("DataWatching", this.entityData.get(DATA_Watching));
      compound.putBoolean("DataBoss", this.entityData.get(DATA_Boss));
      compound.putBoolean("DataDeath", this.entityData.get(DATA_Death));
      compound.putBoolean("DataCealing", this.entityData.get(DATA_Cealing));
      compound.putBoolean("DataAnger_Player_Locating", this.entityData.get(DATA_Anger_Player_Locating));
      compound.putInt("DataShild_Cooldown", this.entityData.get(DATA_Shild_Cooldown));
      compound.putBoolean("DataAtackning", this.entityData.get(DATA_Atackning));
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

      if (compound.contains("DataLooked")) {
         this.entityData.set(DATA_Looked, compound.getBoolean("DataLooked"));
      }

      if (compound.contains("DataTargeting")) {
         this.entityData.set(DATA_Targeting, compound.getBoolean("DataTargeting"));
      }

      if (compound.contains("DataNervs_Damage")) {
         this.entityData.set(DATA_Nervs_Damage, compound.getBoolean("DataNervs_Damage"));
      }

      if (compound.contains("DataLocating")) {
         this.entityData.set(DATA_Locating, compound.getBoolean("DataLocating"));
      }

      if (compound.contains("DataScaring")) {
         this.entityData.set(DATA_Scaring, compound.getBoolean("DataScaring"));
      }

      if (compound.contains("DataAnger_Level")) {
         this.entityData.set(DATA_Anger_Level, compound.getInt("DataAnger_Level"));
      }

      if (compound.contains("DataBlock_Locating")) {
         this.entityData.set(DATA_Block_Locating, compound.getBoolean("DataBlock_Locating"));
      }

      if (compound.contains("DataWatching")) {
         this.entityData.set(DATA_Watching, compound.getBoolean("DataWatching"));
      }

      if (compound.contains("DataBoss")) {
         this.entityData.set(DATA_Boss, compound.getBoolean("DataBoss"));
      }

      if (compound.contains("DataDeath")) {
         this.entityData.set(DATA_Death, compound.getBoolean("DataDeath"));
      }

      if (compound.contains("DataCealing")) {
         this.entityData.set(DATA_Cealing, compound.getBoolean("DataCealing"));
      }

      if (compound.contains("DataAnger_Player_Locating")) {
         this.entityData.set(DATA_Anger_Player_Locating, compound.getBoolean("DataAnger_Player_Locating"));
      }

      if (compound.contains("DataShild_Cooldown")) {
         this.entityData.set(DATA_Shild_Cooldown, compound.getInt("DataShild_Cooldown"));
      }

      if (compound.contains("DataAtackning")) {
         this.entityData.set(DATA_Atackning, compound.getBoolean("DataAtackning"));
      }

   }

   public void baseTick() {
      super.baseTick();
      this.refreshDimensions();
   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.4F);
   }

   public void aiStep() {
      super.aiStep();
      this.updateSwingTime();
   }

   public static void init() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.2D);
      builder = builder.add(Attributes.MAX_HEALTH, 600.0D);
      builder = builder.add(Attributes.ARMOR, 10.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 3.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 16.0D);
      builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 10.0D);
      return builder.add(Attributes.ATTACK_KNOCKBACK, 4.0D);
   }

   private PlayState movementPredicate(AnimationState event) {
      if (!this.animationprocedure.equals("empty")) {
         return PlayState.STOP;
      } else if ((event.isMoving() || !(event.getLimbSwingAmount() > -0.15F) || !(event.getLimbSwingAmount() < 0.15F)) && !this.isAggressive()) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_boss.walk"));
      } else if (this.isDeadOrDying()) {
         return event.setAndContinue(RawAnimation.begin().thenPlay("animation.creaking_boss.death"));
      } else if (this.isShiftKeyDown()) {
         return event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_boss.idle_open"));
      } else {
         return this.isAggressive() && event.isMoving() ? event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_boss.walk_open")) : event.setAndContinue(RawAnimation.begin().thenLoop("animation.creaking_boss.idle"));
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
      if (this.deathTime == 80) {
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
      data.add(new AnimationController[]{new AnimationController(this, "movement", 6, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 6, this::procedurePredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
