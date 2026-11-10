package com.groid.cinematics.added.antarchy.entity.nightmare;

import com.groid.cinematics.added.antarchy.AntarchyObjects;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class NightmarePortalEntity extends Entity implements GeoEntity {
   private static final int OPEN_TICKS = 10;
   private static final int CLOSE_TICKS = 10;
   private static final EntityDataAccessor<Boolean> CLOSING = SynchedEntityData.defineId(NightmarePortalEntity.class, EntityDataSerializers.BOOLEAN);
   private static final RawAnimation OPEN_ANIM = RawAnimation.begin().thenPlay("open");
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation CLOSE_ANIM = RawAnimation.begin().thenPlay("close");
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private int lifetimeTicks;
   private int ageTicks;
   private UUID ownerId;
   private UUID linkedPortalId;
   private Vec3 fallbackDestination = Vec3.ZERO;

   public NightmarePortalEntity(EntityType<? extends NightmarePortalEntity> entityType, Level level) {
      super(entityType, level);
      this.setInvulnerable(true);
      this.noPhysics = true;
      this.noCulling = true;
   }

   public static NightmarePortalEntity spawnAt(ServerLevel level, Vec3 pos, NightmareEntity owner, Vec3 fallbackDestination, int lifetimeTicks) {
      NightmarePortalEntity portal = new NightmarePortalEntity((EntityType)AntarchyObjects.NIGHTMARE_PORTAL.get(), level);
      portal.moveTo(pos.x, pos.y, pos.z, owner.getYRot(), 0.0F);
      portal.ownerId = owner.getUUID();
      portal.fallbackDestination = fallbackDestination;
      portal.lifetimeTicks = lifetimeTicks;
      level.addFreshEntity(portal);
      level.playSound((Player)null, pos.x, pos.y, pos.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 0.22F, 0.95F + owner.getRandom().nextFloat() * 0.1F);
      return portal;
   }

   protected void defineSynchedData() {
      this.entityData.define(CLOSING, false);
   }

   public boolean isInvulnerableTo(DamageSource damageSource) {
      return true;
   }

   public boolean fireImmune() {
      return true;
   }

   public void lavaHurt() {
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean isPickable() {
      return false;
   }

   public void tick() {
      super.tick();
      ++this.ageTicks;
      if (!this.level().isClientSide) {
         if (this.ageTicks >= this.lifetimeTicks - 10) {
            this.entityData.set(CLOSING, true);
         }

         if (this.ageTicks >= this.lifetimeTicks) {
            this.discard();
         }
      }
   }

   public void linkTo(NightmarePortalEntity other) {
      this.linkedPortalId = other.getUUID();
      this.fallbackDestination = other.position();
   }

   public void closeNow() {
      this.lifetimeTicks = Math.min(this.lifetimeTicks, this.ageTicks + 10);
   }

   public boolean isClosing() {
      return this.getEntityData().get(CLOSING);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      tag.putInt("LifetimeTicks", this.lifetimeTicks);
      tag.putInt("AgeTicks", this.ageTicks);
      if (this.ownerId != null) {
         tag.putUUID("OwnerId", this.ownerId);
      }

      if (this.linkedPortalId != null) {
         tag.putUUID("LinkedPortalId", this.linkedPortalId);
      }

      tag.putDouble("FallbackX", this.fallbackDestination.x);
      tag.putDouble("FallbackY", this.fallbackDestination.y);
      tag.putDouble("FallbackZ", this.fallbackDestination.z);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      this.lifetimeTicks = tag.getInt("LifetimeTicks");
      this.ageTicks = tag.getInt("AgeTicks");
      if (tag.hasUUID("OwnerId")) {
         this.ownerId = tag.getUUID("OwnerId");
      }

      if (tag.hasUUID("LinkedPortalId")) {
         this.linkedPortalId = tag.getUUID("LinkedPortalId");
      }

      this.fallbackDestination = new Vec3(tag.getDouble("FallbackX"), tag.getDouble("FallbackY"), tag.getDouble("FallbackZ"));
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "portal_controller", 0, this::portalController)});
   }

   private PlayState portalController(AnimationState<NightmarePortalEntity> state) {
      state.getController().setAnimationSpeed(!this.isClosing() && this.ageTicks >= 10 ? 1.0D : 4.0D);
      if (this.isClosing()) {
         return state.setAndContinue(CLOSE_ANIM);
      } else {
         return this.ageTicks < 10 ? state.setAndContinue(OPEN_ANIM) : state.setAndContinue(IDLE_ANIM);
      }
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }
}
