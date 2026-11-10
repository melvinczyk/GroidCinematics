package com.groid.cinematics.added.antarchy.entity.kraken;

import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class TentacleEntity extends Mob implements GeoEntity {
   private static final RawAnimation GRASP_ANIM = RawAnimation.begin().thenLoop("animation");
   private static final float SPAWN_SOUND_VOLUME = 0.35F;
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private int lifetimeTicks;
   private UUID ownerId;

   public TentacleEntity(EntityType<? extends TentacleEntity> entityType, Level level) {
      super(entityType, level);
      this.setNoAi(true);
      this.noPhysics = true;
      this.noCulling = true;
      this.xpReward = 0;
      this.setInvulnerable(true);
   }

   public boolean isInvulnerableTo(DamageSource damageSource) {
      return true;
   }

   public boolean fireImmune() {
      return true;
   }

   public void lavaHurt() {
   }

   public void push(Entity entity) {
   }

   public boolean isPickable() {
      return false;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0D).add(Attributes.MOVEMENT_SPEED, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
   }

   public static void spawnAt(ServerLevel level, Vec3 pos, LivingEntity owner) {
      TentacleEntity tentacle = new TentacleEntity((EntityType)AntarchyObjects.TENTACLE.get(), level);
      tentacle.moveTo(pos.x, pos.y, pos.z, 0.0F, 0.0F);
      if (owner != null) {
         tentacle.ownerId = owner.getUUID();
      }

      level.addFreshEntity(tentacle);
      level.playSound((Player)null, pos.x, pos.y, pos.z, (SoundEvent)AntarchySoundEvents.KRAKEN_ATTACK.get(), SoundSource.HOSTILE, 0.35F, 1.0F);
   }

   protected void registerGoals() {
   }

   protected PathNavigation createNavigation(Level level) {
      return new GroundPathNavigation(this, level);
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   protected boolean shouldDespawnInPeaceful() {
      return false;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         ++this.lifetimeTicks;
         if (this.lifetimeTicks >= AntarchySettings.krakensGraspTentacleDurationTicks()) {
            this.discard();
         } else {
            int refreshTicks = Math.max(1, AntarchySettings.krakensGraspTentacleSlownessRefreshTicks());
            if (this.lifetimeTicks % refreshTicks == 0) {
               this.slowNearbyEntities(refreshTicks);
            }

         }
      }
   }

   private void slowNearbyEntities(int refreshTicks) {
      double radius = AntarchySettings.krakensGraspTentacleRadius();
      AABB area = this.getBoundingBox().inflate(radius, radius * 0.6D, radius);
      List<LivingEntity> victims = this.level().getEntitiesOfClass(LivingEntity.class, area, (entity) -> {
         if (entity.isAlive() && !entity.isSpectator() && !entity.getUUID().equals(this.ownerId)) {
            if (!(entity instanceof Player)) {
               return true;
            }

            Player player = (Player)entity;
            if (!player.isCreative()) {
               return true;
            }
         }

         return false;
      });
      int amplifier = Math.max(0, AntarchySettings.krakensGraspTentacleSlownessAmplifier());

      for(LivingEntity victim : victims) {
         victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, refreshTicks + 4, amplifier, false, true, true));
         Vec3 pull = this.position().subtract(victim.position()).multiply(1.0D, 0.0D, 1.0D);
         if (pull.lengthSqr() > 1.0E-4D) {
            victim.setDeltaMovement(victim.getDeltaMovement().add(pull.normalize().scale(0.12D)));
            victim.hurtMarked = true;
         }
      }

   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "grasp_controller", 0, this::graspAnimController)});
   }

   private PlayState graspAnimController(AnimationState<TentacleEntity> state) {
      return state.setAndContinue(GRASP_ANIM);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }
}
