package com.groid.cinematics.added.mythology;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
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
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * GROID: Mobs of Mythology's Automaton (PixelDreamStudios, 3.1.0 Forge), the bronze construct: same body, numbers (100 health, 16 attack, knockback
 * immune, 0.25 speed), two swings that root it for a moment and the smoke it trails when hurt. The original rendered with AzureLib and was a tameable
 * animal fed gears and bronze; here it renders with GeckoLib from the same geo and animations and is always hostile (the original's
 * automatonAlwaysHostile option), a delve foe with no taming. Its animation commands are GeckoLib controllers: the base loop from its movement, the
 * two attacks as triggered animations.
 */
public class AutomatonEntity extends Monster implements GeoEntity {
   private static final EntityDataAccessor<Integer> BASE = SynchedEntityData.defineId(AutomatonEntity.class, EntityDataSerializers.INT);
   private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation RUN = RawAnimation.begin().thenLoop("run");
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public AutomatonEntity(EntityType<? extends Monster> type, Level level) {
      super(type, level);
      this.xpReward = 20;
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(BASE, 0);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
      this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
      this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
      this.targetSelector.addGoal(3, new HurtByTargetGoal(this).setAlertOthers());
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 100.0D).add(Attributes.MOVEMENT_SPEED, 0.25D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
            .add(Attributes.ATTACK_DAMAGE, 16.0D).add(Attributes.FOLLOW_RANGE, 32.0D);
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   private void produceParticles(ParticleOptions p) {
      for (int i = 0; i < 2; ++i) {
         this.level().addParticle(p, this.getRandomX(1.0D), this.getRandomY() + 1.0D, this.getRandomZ(1.0D), this.random.nextGaussian() * 0.02D,
               this.random.nextGaussian() * 0.02D, this.random.nextGaussian() * 0.02D);
      }
   }

   @Override
   public void tick() {
      super.tick();
      // GROID FIX: the original's thresholds were 50 and 25 health whatever its max (always smoking once tamed at 200); half and a quarter of max now.
      if (this.level().isClientSide() && this.getHealth() < this.getMaxHealth() * 0.5F) {
         this.produceParticles(this.getHealth() < this.getMaxHealth() * 0.25F ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.SMOKE);
      }
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (!this.level().isClientSide) {
         boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4D;
         this.entityData.set(BASE, !moving ? 0 : (!this.isAggressive() && this.getTarget() == null ? 1 : 2));
      }
   }

   @Override
   public boolean doHurtTarget(Entity entity) {
      if (!this.level().isClientSide) {
         this.triggerAnim("attack_controller", this.getRandom().nextBoolean() ? "attack" : "attack2");
      }
      this.swing(InteractionHand.MAIN_HAND);
      this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 255, true, true, true));
      return super.doHurtTarget(entity);
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.IRON_GOLEM_HURT;
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return MythologyBoot.ROBOTIC_VOICE.get();
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.IRON_GOLEM_DEATH;
   }

   @Override
   protected void playStepSound(BlockPos pos, BlockState state) {
      this.playSound(SoundEvents.IRON_GOLEM_STEP, 1.0F, 1.0F);
   }

   @Override
   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController<>(this, "base_controller", 0, s -> {
         int b = this.entityData.get(BASE);
         return s.setAndContinue(b == 0 ? IDLE : b == 1 ? WALK : RUN);
      }));
      controllers.add(new AnimationController<>(this, "attack_controller", 5, s -> PlayState.STOP)
            .triggerableAnim("attack", RawAnimation.begin().thenPlay("attack"))
            .triggerableAnim("attack2", RawAnimation.begin().thenPlay("attack2")));
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
