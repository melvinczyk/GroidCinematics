package com.groid.cinematics.added.warden.entity;

import com.groid.cinematics.added.warden.registry.WRSounds;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.animation.Animation.LoopType;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class SculkSpawn extends Monster implements GeoEntity {
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation EMERGE = RawAnimation.begin().thenPlayAndHold("emerge");
   private static final RawAnimation DEATH = RawAnimation.begin().thenPlayAndHold("death");
   private static final RawAnimation LUNGE = RawAnimation.begin().then("lunge", LoopType.PLAY_ONCE);
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private UUID ownerUUID;
   private int orphanTicks;

   public SculkSpawn(EntityType<? extends Monster> type, Level level) {
      super(type, level);
      this.xpReward = 5;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26.0D).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.ATTACK_DAMAGE, 5.0D).add(Attributes.FOLLOW_RANGE, 32.0D);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25D, true));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, false));
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "main", 3, (state) -> {
         if (this.isDeadOrDying()) {
            return state.setAndContinue(DEATH);
         } else {
            return this.tickCount < 20 ? state.setAndContinue(EMERGE) : state.setAndContinue(state.isMoving() ? WALK : IDLE);
         }
      })});
      controllers.add(new AnimationController[]{(new AnimationController(this, "attack", 0, (state) -> PlayState.STOP)).triggerableAnim("lunge", LUNGE)});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   public boolean doHurtTarget(Entity target) {
      boolean hit = super.doHurtTarget(target);
      this.triggerAnim("attack", "lunge");
      return hit;
   }

   public void setOwner(AbyssalWarden owner) {
      this.ownerUUID = owner.getUUID();
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide && this.tickCount % 20 == 0 && this.ownerUUID != null) {
         AbyssalWarden owner = null;
         Level var4 = this.level();
         if (var4 instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)var4;
            Entity var7 = server.getEntity(this.ownerUUID);
            if (var7 instanceof AbyssalWarden) {
               AbyssalWarden found = (AbyssalWarden)var7;
               if (found.isAlive()) {
                  owner = found;
               }
            }
         }

         if (owner == null) {
            this.orphanTicks += 20;
            if (this.orphanTicks > 100) {
               Level var6 = this.level();
               if (var6 instanceof ServerLevel) {
                  ServerLevel server = (ServerLevel)var6;
                  server.sendParticles(ParticleTypes.SCULK_SOUL, this.getX(), this.getY() + 0.4D, this.getZ(), 10, 0.3D, 0.3D, 0.3D, 0.05D);
               }

               this.discard();
            }
         } else {
            this.orphanTicks = 0;
         }
      }

   }

   public void die(DamageSource source) {
      super.die(source);
      if (!this.level().isClientSide) {
         this.level().addFreshEntity(new Shockwave(this.level(), (AbyssalWarden)null, this.position(), 2.5F, 6, 4.0F));
      }

   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      if (this.ownerUUID != null) {
         tag.putUUID("Owner", this.ownerUUID);
      }

   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      if (tag.hasUUID("Owner")) {
         this.ownerUUID = tag.getUUID("Owner");
      }

   }

   protected SoundEvent getAmbientSound() {
      return (SoundEvent)WRSounds.SPAWN_AMBIENT.get();
   }

   protected SoundEvent getHurtSound(DamageSource source) {
      return (SoundEvent)WRSounds.SPAWN_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)WRSounds.SPAWN_DEATH.get();
   }

   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(SoundEvents.SCULK_BLOCK_STEP, 0.4F, 1.4F);
   }
}
