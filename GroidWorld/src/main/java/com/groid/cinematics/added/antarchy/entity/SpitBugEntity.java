package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.AntarchyPort;
import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.damage.AntarchyDamageSources;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityApi;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityDirection;
import com.groid.cinematics.added.antarchy.lib.gravity.GravityRotationUtil;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class SpitBugEntity extends Monster implements GeoEntity, com.groid.cinematics.added.antarchy.brain.BrainBoss, com.groid.cinematics.added.beast.BeastParts.BeastPartsHolder, com.groid.cinematics.added.beast.HuntActor {
   private static final EntityDataAccessor<Integer> SPIT_ANIM_TICKS = SynchedEntityData.defineId(SpitBugEntity.class, EntityDataSerializers.INT);
   private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
   private static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("walk");
   private static final RawAnimation SPIT_ANIM = RawAnimation.begin().thenPlay("spit");
   private static final double MAX_HEALTH = 50.0D;
   private static final double MOVEMENT_SPEED = 0.23D;
   private static final double ATTACK_DAMAGE = 5.0D;
   private static final double FOLLOW_RANGE = 24.0D;
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
   private int spitCooldownTicks;
   private int spitAnimationTicks;
   private int spitReleaseTicks;
   private int nextChaseRepathTick;
   private Vec3 lastChaseTargetPos;

   // GROID: its mind (SpitBugBrain, docs/beasts/ANTARCHY.md); what the next release throws (a lob's point, a spray's count)
   final SpitBugBrain brain = new SpitBugBrain(this);
   private @Nullable Vec3 lobAt;
   private int spitCount = 1;

   public SpitBugEntity(EntityType<? extends SpitBugEntity> entityType, Level level) {
      super(entityType, level);
      this.xpReward = 10;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 50.0D).add(Attributes.MOVEMENT_SPEED, 0.23D).add(Attributes.ATTACK_DAMAGE, 5.0D).add(Attributes.FOLLOW_RANGE, 24.0D).add(Attributes.ARMOR, 4.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
   }

   public static boolean canSpawn(EntityType<SpitBugEntity> entityType, ServerLevelAccessor level, MobSpawnType spawnReason, BlockPos pos, RandomSource random) {
      if (spawnReason != MobSpawnType.SPAWN_EGG && spawnReason != MobSpawnType.SPAWNER && spawnReason != MobSpawnType.COMMAND) {
         return level.getDifficulty() != Difficulty.PEACEFUL && level.isEmptyBlock(pos) && (level.isEmptyBlock(pos.above()) || level.isEmptyBlock(pos.below())) && Monster.checkMonsterSpawnRules(entityType, level, spawnReason, pos, random);
      } else {
         return true;
      }
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SPIT_ANIM_TICKS, 0);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new SpitBugEntity.SpitAttackGoal());
      this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.9D));
      this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 12.0F));
      this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this, new Class[0]));
      this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
   }

   // ---- GROID: the brain's hands (SpitBugBrain)

   @Override
   public java.util.Set<String> moveNames() {
      return this.brain.moveNames();
   }

   @Override
   public boolean forceMove(String name) {
      return this.brain.force(name);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      float pre = this.getHealth();
      boolean hurt = super.hurt(source, amount);
      if (hurt && !this.level().isClientSide) this.brain.hurt(source, Math.max(0.0F, pre - this.getHealth()));
      return hurt;
   }

   boolean brainCanSpit(@Nullable LivingEntity t, boolean blind) {
      return t != null && this.spitCooldownTicks <= 0 && this.spitAnimationTicks <= 0 && this.distanceToSqr(t) <= 324.0D && (blind || this.getSensing().hasLineOfSight(t));
   }

   /** A spit: at {@code lob} (over cover) when given, else {@code count} gobs at the target. */
   void brainSpit(@Nullable Vec3 lob, int count) {
      this.lobAt = lob;
      this.spitCount = count;
      this.startSpitAttack();
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{(new AnimationController(this, "main_controller", 2, this::mainAnimController)).triggerableAnim("spit", SPIT_ANIM)});
         com.groid.cinematics.added.beast.HuntActor.register(this, controllers);
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }

   public void tick() {
      super.tick();
      CavarynBurrowingMobBehavior.moveOutOfBlocks(this);
      if (!this.level().isClientSide) {
         this.brain.tick(this.getTarget());
         if (this.spitCooldownTicks > 0) {
            --this.spitCooldownTicks;
         }

         if (this.spitAnimationTicks > 0) {
            --this.spitAnimationTicks;
            this.entityData.set(SPIT_ANIM_TICKS, this.spitAnimationTicks);
            if (this.spitReleaseTicks > 0 && --this.spitReleaseTicks == 0) {
               this.fireSpitProjectile();
            }
         }

      }
   }

   public boolean isInWall() {
      return false;
   }

   public boolean doHurtTarget(Entity target) {
      boolean var10000;
      label16: {
         if (target instanceof LivingEntity livingTarget) {
            Level var5 = this.level();
            if (var5 instanceof ServerLevel serverLevel) {
               var10000 = livingTarget.hurt(AntarchyDamageSources.spitBugDisrespect(serverLevel, this, this), (float)this.getAttributeValue(Attributes.ATTACK_DAMAGE));
               break label16;
            }
         }

         var10000 = super.doHurtTarget(target);
      }

      boolean hurt = var10000;
      if (hurt) {
         this.playSound(SoundEvents.SPIDER_HURT, 0.7F, 0.8F + this.random.nextFloat() * 0.2F);
      }

      return hurt;
   }

   protected SoundEvent getAmbientSound() {
      return (SoundEvent)AntarchySoundEvents.SPIT_BUG_IDLE.get();
   }

   protected SoundEvent getHurtSound(DamageSource damageSource) {
      return (SoundEvent)AntarchySoundEvents.SPIT_BUG_HURT.get();
   }

   protected SoundEvent getDeathSound() {
      return (SoundEvent)AntarchySoundEvents.SPIT_BUG_HURT.get();
   }

   protected void playStepSound(BlockPos pos, BlockState blockState) {
      this.playSound(SoundEvents.SPIDER_STEP, 0.18F, 0.95F);
   }

   private PlayState mainAnimController(AnimationState<SpitBugEntity> state) {
      return this.entityData.get(SPIT_ANIM_TICKS) > 0 ? state.setAndContinue(SPIT_ANIM) : state.setAndContinue(state.isMoving() ? WALK_ANIM : IDLE_ANIM);
   }

   private void chaseTarget(LivingEntity target, double speed) {
      if (this.tickCount >= this.nextChaseRepathTick || this.lastChaseTargetPos == null || !(target.distanceToSqr(this.lastChaseTargetPos) <= 1.0D)) {
         this.lastChaseTargetPos = target.position();
         this.nextChaseRepathTick = this.tickCount + (this.getNavigation().moveTo(target, speed) ? 4 : 10);
      }
   }

   private void startSpitAttack() {
      this.spitCooldownTicks = 55;
      this.spitAnimationTicks = 18;
      this.spitReleaseTicks = 8;
      this.entityData.set(SPIT_ANIM_TICKS, this.spitAnimationTicks);
      this.triggerAnim("main_controller", "spit");
   }

   private void fireSpitProjectile() {
      Level target$t = this.level();
      if (target$t instanceof ServerLevel serverLevel) {
         LivingEntity target = this.getTarget();
         if (target != null && target.isAlive()) {
            EntityType<SpitBugProjectileEntity> projectileType = (EntityType)BuiltInRegistries.ENTITY_TYPE.getOptional(AntarchyPort.id("spit_bug_projectile")).orElse(null);
            if (projectileType != null) {
               SpitBugProjectileEntity projectile = new SpitBugProjectileEntity(projectileType, this, serverLevel);
               Vec3 origin = this.position().add(this.toWorld(0.0D, (double)this.getBbHeight() * 0.55D, 0.0D)).add(this.getViewVector(0.0F).scale(1.35D));
               Vec3 aimPoint = target.getEyePosition().add(target.getDeltaMovement().scale(0.45D));
               if (this.lobAt != null) {
                  // GROID: a lob: high over the cover, to where it was last seen
                  Vec3 to = this.lobAt.subtract(origin);
                  double h = to.horizontalDistance();
                  Vec3 v = new Vec3(to.x / Math.max(1.0E-3D, h), 0.0D, to.z / Math.max(1.0E-3D, h)).scale(Math.min(1.1D, 0.18D + h * 0.045D)).add(0.0D, 0.95D, 0.0D);
                  projectile.setPos(origin.x, origin.y, origin.z);
                  projectile.setDeltaMovement(v);
                  serverLevel.addFreshEntity(projectile);
                  this.lobAt = null;
               } else {
                  Vec3 direction = aimPoint.subtract(origin).normalize();
                  for (int i = 0; i < this.spitCount; i++) {
                     SpitBugProjectileEntity p = i == 0 ? projectile : new SpitBugProjectileEntity(projectileType, this, serverLevel);
                     Vec3 d = direction.yRot((float)Math.toRadians(this.spitCount == 1 ? 0 : (i - 1) * 18));
                     if (this.spitCount > 1) p.setPuddleScale(0.6F);
                     p.setPos(origin.x, origin.y, origin.z);
                     p.shoot(d.x, d.y, d.z, 1.05F, 0.0F);
                     serverLevel.addFreshEntity(p);
                  }
                  if (this.spitCount > 1) {
                     // GROID: a spray: and a hop back
                     Vec3 back = this.position().subtract(target.position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(0.7D);
                     this.setDeltaMovement(back.x, 0.45D, back.z);
                     this.hasImpulse = true;
                  }
                  this.spitCount = 1;
               }
               this.playSound((SoundEvent)AntarchySoundEvents.SPIT_BUG_SPIT.get(), 1.0F, 0.85F + this.random.nextFloat() * 0.15F);
            }
         }
      }
   }

   private GravityDirection gravityDirection() {
      return GravityApi.getGravityDirection(this);
   }

   private Vec3 toWorld(double x, double y, double z) {
      return GravityRotationUtil.vecPlayerToWorld(x, y, z, this.gravityDirection());
   }

   private final class SpitAttackGoal extends Goal {
      SpitAttackGoal() {
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      }

      public boolean canUse() {
         LivingEntity target = SpitBugEntity.this.getTarget();
         return target != null && target.isAlive();
      }

      public boolean canContinueToUse() {
         return this.canUse();
      }

      public void tick() {
         LivingEntity target = SpitBugEntity.this.getTarget();
         if (target != null) {
            SpitBugEntity.this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (SpitBugEntity.this.spitAnimationTicks > 0) {
               SpitBugEntity.this.getNavigation().stop();
            } else if (SpitBugEntity.this.brain.act(target)) {
               SpitBugEntity.this.getNavigation().stop();     // GROID: the brain picked (spit, lob, spray)
            } else if (SpitBugEntity.this.brain.keepAway(target) != null) {
               Vec3 away = SpitBugEntity.this.brain.keepAway(target);     // GROID: it keeps its distance
               SpitBugEntity.this.getNavigation().moveTo(away.x, away.y, away.z, 1.15D);
            } else {
               if (!(SpitBugEntity.this.distanceToSqr(target) > 36.0D) && SpitBugEntity.this.getSensing().hasLineOfSight(target)) {
                  SpitBugEntity.this.getNavigation().stop();
               } else {
                  SpitBugEntity.this.chaseTarget(target, 1.0D);
               }

            }
         }
      }
   }

   // GROID: hit zones on the model's own bones (added/beast/BeastParts), wounds and breaks (added/beast/Hunt): docs/beasts/ANTARCHY.md, "The Hunt for the small ten"
   private final com.groid.cinematics.added.beast.BeastParts groidParts = com.groid.cinematics.added.beast.BeastParts.of(this);

   public com.groid.cinematics.added.beast.BeastParts groid$parts() {
      return this.groidParts;
   }

   @Override
   public boolean isMultipartEntity() {
      return this.groidParts != null;
   }

   @Override
   public net.minecraftforge.entity.PartEntity<?>[] getParts() {
      return this.groidParts == null ? null : this.groidParts.parts();
   }

   @Override
   public void setId(int id) {
      super.setId(id);
      if (this.groidParts != null) this.groidParts.setIds(id);
   }

   @Override
   public boolean isPickable() {
      return this.groidParts == null && super.isPickable();   // the zones take the hits
   }
}
