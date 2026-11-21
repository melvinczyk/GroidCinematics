package com.groid.cinematics.added.ember.entity;

import com.groid.cinematics.added.ember.EiEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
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

public class ISSpikeBombProjectileEntity extends PathfinderMob implements GeoEntity {
   public static final EntityDataAccessor<Boolean> SHOOT = SynchedEntityData.defineId(ISSpikeBombProjectileEntity.class, EntityDataSerializers.BOOLEAN);
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(ISSpikeBombProjectileEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(ISSpikeBombProjectileEntity.class, EntityDataSerializers.STRING);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public String animationprocedure = "empty";
   String prevAnim = "empty";
   public Entity owner;
   private int flightTicks = 0;
   private boolean hasExploded = false;

   public ISSpikeBombProjectileEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)EiEntities.IS_SPIKE_BOMB_PROJECTILE.get(), world);
   }

   public ISSpikeBombProjectileEntity(EntityType<ISSpikeBombProjectileEntity> type, Level world) {
      super(type, world);
      this.xpReward = 0;
      this.setNoAi(false);
      this.setMaxUpStep(0.6F);
      this.setPersistenceRequired();
      this.setNoGravity(true);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SHOOT, false);
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "isspikebombtexture");
   }

   public void setTexture(String texture) {
      this.entityData.set(TEXTURE, texture);
   }

   public String getTexture() {
      return (String)this.entityData.get(TEXTURE);
   }

   public void baseTick() {
      super.baseTick();
      this.refreshDimensions();
      if (!this.level().isClientSide() && !this.hasExploded) {
         ++this.flightTicks;
         Vec3 motion = this.getDeltaMovement();
         this.setDeltaMovement(motion.x * 0.98D, motion.y - 0.04D, motion.z * 0.98D);
         if (!this.horizontalCollision && !this.verticalCollision && (this.level().getBlockState(this.blockPosition()).isAir() || this.level().getBlockState(this.blockPosition()).canBeReplaced())) {
            if (this.flightTicks >= 30) {
               this.explodeIntoSpikes();
            }
         } else {
            this.explodeIntoSpikes();
         }
      }

   }

   public void tick() {
      super.tick();
      if (!this.hasExploded) {
         Vec3 motion = this.getDeltaMovement();
         if (motion.lengthSqr() > 0.001D) {
            float yaw = (float)(Math.atan2(motion.z, motion.x) * (180D / Math.PI)) - 90.0F;
            float pitch = (float)(-(Math.atan2(motion.y, Math.sqrt(motion.x * motion.x + motion.z * motion.z)) * (180D / Math.PI)));
            this.setYRot(yaw);
            this.yRotO = yaw;
            this.yBodyRot = yaw;
            this.yHeadRot = yaw;
            this.setXRot(pitch);
            this.xRotO = pitch;
         }
      }

   }

   private void explodeIntoSpikes() {
      if (!this.hasExploded) {
         this.hasExploded = true;
         Level _pm1 = this.level();
         if (_pm1 instanceof ServerLevel) {
            ServerLevel sLevel = (ServerLevel)_pm1;
            sLevel.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            sLevel.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY(), this.getZ(), 60, 1.5D, 1.5D, 1.5D, 0.2D);
            sLevel.sendParticles(ParticleTypes.ITEM_SNOWBALL, this.getX(), this.getY(), this.getZ(), 40, 1.0D, 1.0D, 1.0D, 0.3D);
            sLevel.playSound((Player)null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 1.2F);
            sLevel.playSound((Player)null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2.0F, 0.8F);
            int numSpikes = 20;
            double phi = Math.PI * (3.0D - Math.sqrt(5.0D));

            for(int i = 0; i < numSpikes; ++i) {
               ISIceSpikeEntity spike = new ISIceSpikeEntity((EntityType)EiEntities.IS_ICE_SPIKE.get(), sLevel);
               spike.setPos(this.getX(), this.getY() + (double)(this.getBbHeight() / 2.0F), this.getZ());
               spike.setOwner(this.owner);
               spike.setBaseDamage(25.0D);
               double y = (double)(1.0F - (float)i / (float)(numSpikes - 1) * 2.0F);
               double radius = Math.sqrt(1.0D - y * y);
               double theta = phi * (double)i;
               double x = Math.cos(theta) * radius;
               double z = Math.sin(theta) * radius;
               spike.shoot(x, y, z, 1.5F, 0.0F);
               sLevel.addFreshEntity(spike);
            }
         }

         this.discard();
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.MAX_HEALTH, 10.0D);
   }

   private PlayState movementPredicate(AnimationState event) {
      return this.animationprocedure.equals("empty") ? event.setAndContinue(RawAnimation.begin().thenLoop("idle")) : PlayState.STOP;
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

   public void registerControllers(AnimatableManager.ControllerRegistrar data) {
      data.add(new AnimationController[]{new AnimationController(this, "movement", 0, this::movementPredicate)});
      data.add(new AnimationController[]{new AnimationController(this, "procedure", 0, this::procedurePredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   public String getSyncedAnimation() {
      return (String)this.entityData.get(ANIMATION);
   }

   public void setAnimation(String animation) {
      this.entityData.set(ANIMATION, animation);
   }

   public static void init() {
   }
}
