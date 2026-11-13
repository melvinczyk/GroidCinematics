package com.groid.cinematics.added.ember.entity;

import com.groid.cinematics.added.ember.EmberCCManager;
import com.groid.cinematics.added.ember.EiEntities;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class FireTornadoFGAEntity extends PathfinderMob implements GeoEntity {
   public static final EntityDataAccessor<String> ANIMATION = SynchedEntityData.defineId(FireTornadoFGAEntity.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(FireTornadoFGAEntity.class, EntityDataSerializers.STRING);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public String animationprocedure = "empty";
   private int ageTicks = 0;

   public FireTornadoFGAEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)EiEntities.FIRE_TORNADO_FGA.get(), world);
   }

   public FireTornadoFGAEntity(EntityType<FireTornadoFGAEntity> type, Level world) {
      super(type, world);
      this.setNoAi(true);
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(ANIMATION, "undefined");
      this.entityData.define(TEXTURE, "fgafiretornadotexture");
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
      return true;
   }

   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   public boolean doHurtTarget(Entity entityIn) {
      return false;
   }

   public boolean isPushable() {
      return false;
   }

   public boolean isPickable() {
      return false;
   }

   protected void doPush(Entity entityIn) {
   }

   protected void pushEntities() {
   }

   private boolean isValidTarget(Entity e) {
      return e instanceof LivingEntity && !(e instanceof FireGargoyleEntity) && !(e instanceof FireTornadoFGAEntity) && !(e instanceof AFGmeteorEntity) && !(e instanceof MagmaGargoyleBallEntity);
   }

   public void baseTick() {
      super.baseTick();
      this.refreshDimensions();
      if (!this.level().isClientSide()) {
         ++this.ageTicks;
         if (this.ageTicks == 1) {
            SoundEvent sound = (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics", "ei_fgfiretornado"));
            if (sound != null) {
               this.playSound(sound, 3.0F, 1.0F);
            }
         }

         if (this.ageTicks >= 160) {
            this.discard();
            return;
         }

         Player target = this.level().getNearestPlayer(this, 32.0D);
         if (target != null) {
            Vec3 dir = target.position().subtract(this.position()).normalize().scale(0.15D);
            this.setDeltaMovement(dir.x, this.getDeltaMovement().y, dir.z);
         }

         AABB hitbox = this.getBoundingBox().inflate(5.0D);

         for(LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, hitbox, this::isValidTarget)) {
            if (this.ageTicks % 5 == 0) {
               Vec3 preHurtVel = e.getDeltaMovement();
               if (e.hurt(this.damageSources().mobAttack(this), 10.0F)) {
                  e.setDeltaMovement(preHurtVel);
                  e.hurtMarked = true;
               }
            }

            double dX = this.getX() - e.getX();
            double dZ = this.getZ() - e.getZ();
            double horizPull = Math.hypot(dX, dZ) * 0.3D;
            EmberCCManager.applyDirectionalPush(this, e, dX, dZ, horizPull, 0.8D, EmberCCManager.VelocityMode.SET, EmberCCManager.CCPolicy.IGNORE_CC, 1.0D, false);
         }
      }

   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 100.0D);
   }

   private PlayState movementPredicate(AnimationState event) {
      return event.setAndContinue(RawAnimation.begin().thenLoop("isidlee"));
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar data) {
      data.add(new AnimationController[]{new AnimationController(this, "movement", 0, this::movementPredicate)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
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
