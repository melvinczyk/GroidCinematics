package com.groid.cinematics.added.ember.entity;

import com.groid.cinematics.added.ember.EiAttributes;
import com.groid.cinematics.added.ember.EiEntities;
import com.groid.cinematics.added.ember.EiMobEffects;
import com.groid.cinematics.added.ember.EiParticles;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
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

public class ISHighspikeatkEntity extends Monster implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(ISHighspikeatkEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(ISHighspikeatkEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(ISHighspikeatkEntity.class, EntityDataSerializers.STRING);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private boolean swinging;
   private boolean lastloop;
   private long lastSwing;
   public String animationprocedure = "spawnnormal";
   private int lifeTicks = 0;
   private int variant = -1;
   String prevAnim = "empty";

   public ISHighspikeatkEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)EiEntities.IS_HIGHSPIKEATK.get(), world);
   }

   public ISHighspikeatkEntity(EntityType<ISHighspikeatkEntity> type, Level world) {
      super(type, world);
      this.xpReward = 0;
      this.setNoAi(false);
      this.setMaxUpStep(0.6F);
      this.setPersistenceRequired();
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "spawnnormal");
      this.entityData.define(TEXTURE, "ishighicespiketexture");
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

   protected void registerGoals() {
      super.registerGoals();
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   protected void doPush(Entity entityIn) {
   }

   public void push(double x, double y, double z) {
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public boolean hurt(DamageSource source, float amount) {
      return !source.is(DamageTypes.FELL_OUT_OF_WORLD) && !source.is(DamageTypes.GENERIC_KILL) ? false : super.hurt(source, amount);
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putString("Texture", this.getTexture());
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Texture")) {
         this.setTexture(compound.getString("Texture"));
      }

   }

   public void baseTick() {
      super.baseTick();
      this.refreshDimensions();
      if (!this.level().isClientSide()) {
         ++this.lifeTicks;
         if (this.lifeTicks == 1) {
            if (this.level().getBlockState(this.blockPosition().below()).isAir()) {
               this.discard();
               return;
            }

            double rand = Math.random();
            if (rand < 0.33D) {
               this.variant = 0;
               this.setAnimation("spawnnormal");
            } else if (rand < 0.66D) {
               this.variant = 1;
               this.setAnimation("spawnnormalleft");
            } else {
               this.variant = 2;
               this.setAnimation("spawnnormalright");
            }
         }

         Level targets = this.level();
         if (targets instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)targets;
            if (this.lifeTicks == 3) {
               serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ICE.defaultBlockState()), this.getX(), this.getY() + 0.1D, this.getZ(), 25, 0.4D, 0.1D, 0.4D, 0.05D);
            }

            if (this.lifeTicks > 1 && this.lifeTicks <= 70 && Math.random() < 0.3D) {
               serverLevel.sendParticles((SimpleParticleType)EiParticles.CRYO_PARTICLE.get(), this.getX() + (Math.random() - 0.5D) * 1.5D, this.getY() + Math.random() * 2.5D, this.getZ() + (Math.random() - 0.5D) * 1.5D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
         }

         if (this.lifeTicks == 6) {
            if (this.variant == 0) {
               this.setAnimation("normalhold");
            } else if (this.variant == 1) {
               this.setAnimation("normalholdleft");
            } else if (this.variant == 2) {
               this.setAnimation("normalholdright");
            }
         }

         if (this.lifeTicks == 66) {
            if (this.variant == 0) {
               this.setAnimation("despawnnormal");
            } else if (this.variant == 1) {
               this.setAnimation("despawnnormalleft");
            } else if (this.variant == 2) {
               this.setAnimation("despawnnormalright");
            }
         }

         if (this.lifeTicks >= 71) {
            this.discard();
            return;
         }

         if (this.lifeTicks >= 6 && this.lifeTicks <= 65) {
            AABB box = this.getBoundingBox().inflate(0.2D, 0.5D, 0.2D);

            for(LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, box)) {
               if (target != this && !(target instanceof ISHighspikeatkEntity) && !target.getType().getDescriptionId().contains("ice_sentinel")) {
                  target.hurt(this.damageSources().mobAttack(this), 12.0F);
                  double d0 = target.getX() - this.getX();
                  double d1 = target.getZ() - this.getZ();
                  target.knockback(0.4D, -d0, -d1);
                  target.addEffect(new MobEffectInstance((MobEffect)EiMobEffects.CRYO_EFFECT.get(), 100, 0));
               }
            }
         }
      } else {
         String syncAnim = this.getSyncedAnimation();
         if (!syncAnim.equals("undefined") && !syncAnim.equals("empty")) {
            this.animationprocedure = syncAnim;
         }
      }

   }

   public EntityDimensions getDimensions(Pose p_33597_) {
      return super.getDimensions(p_33597_).scale(1.0F);
   }

   public static void init() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3D);
      builder = builder.add(Attributes.MAX_HEALTH, 10.0D);
      builder = builder.add(Attributes.ARMOR, 0.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 0.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 16.0D);
      builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
      return builder.add((Attribute)EiAttributes.CCRESISTANCE.get(), 1.5D);
   }

   private PlayState movementPredicate(AnimationState event) {
      return PlayState.STOP;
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
      data.add(new AnimationController[]{new AnimationController(this, "movement", 0, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 0, this::procedurePredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
