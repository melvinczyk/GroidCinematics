package com.groid.cinematics.added.antarchy.entity.royal;

import com.groid.cinematics.added.antarchy.AntarchyPort;
import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.AntarchyObjects;
import com.groid.cinematics.added.antarchy.entity.royal.beam.RoyalBeamElement;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEcho;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import com.groid.cinematics.added.antarchy.lib.multipart.MultipartEntityOwner;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class RoyalElementalProjectileEntity extends ThrowableProjectile implements GeoEntity, GlimmerEcho {
   private static final EntityDataAccessor<Integer> ATTACK_TYPE = SynchedEntityData.defineId(RoyalElementalProjectileEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> GLIMMER_ECHO = SynchedEntityData.defineId(RoyalElementalProjectileEntity.class, EntityDataSerializers.BOOLEAN);
   private static final int FIREBALL = 0;
   private static final int ICEBALL = 1;
   private static final int DREAM_FIREBALL = 2;
   private static final int MAX_LIFETIME = 100;
   private static final float FIREBALL_SPEED = 1.5F;
   private static final float ICEBALL_SPEED = 1.2F;
   private static final float DREAM_FIREBALL_SPEED = 1.05F;
   private static final double PROJECTILE_INERTIA = 0.985D;
   private static final float DREAM_FIREBALL_INERTIA = 0.96F;
   private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);

   public RoyalElementalProjectileEntity(EntityType<? extends RoyalElementalProjectileEntity> type, Level level) {
      super(type, level);
      this.noCulling = true;
   }

   public static RoyalElementalProjectileEntity create(Level level, LivingEntity owner, RoyalBeamElement element, Vec3 position, Vec3 direction) {
      RoyalElementalProjectileEntity projectile = new RoyalElementalProjectileEntity((EntityType)AntarchyObjects.ROYAL_ELEMENTAL_PROJECTILE.get(), level);
      projectile.setOwner(owner);
      projectile.setPos(position.x, position.y, position.z);
      projectile.setAttackType(element == RoyalBeamElement.ICE ? 1 : (element == RoyalBeamElement.DREAM_FIRE ? 2 : 0));
      float speed = element == RoyalBeamElement.ICE ? 1.2F : (element == RoyalBeamElement.DREAM_FIRE ? 1.05F : 1.5F);
      projectile.shoot(direction.x, direction.y, direction.z, speed, 0.0F);
      GlimmerEchoes.markSummon(owner, projectile);
      return projectile;
   }

   public static Vec3 aimDirection(Vec3 origin, LivingEntity target, RoyalBeamElement element) {
      double speed = element == RoyalBeamElement.ICE ? (double)1.2F : 1.5D;
      double gravity = element == RoyalBeamElement.ICE ? 0.006D : 0.018D;
      double inertia = 0.985D;
      Vec3 bestDirection = target.getEyePosition().subtract(origin).normalize();
      double bestError = Double.MAX_VALUE;

      for(int ticks = 1; ticks < 100; ++ticks) {
         double dragDistance = (1.0D - Math.pow(inertia, (double)ticks)) / (1.0D - inertia);
         Vec3 predictedTarget = target.getEyePosition().add(target.getDeltaMovement().scale((double)ticks));
         Vec3 displacement = predictedTarget.subtract(origin);
         double gravityCompensation = gravity * ((double)ticks - dragDistance) / (1.0D - inertia);
         Vec3 initialVelocity = new Vec3(displacement.x / dragDistance, (displacement.y + gravityCompensation) / dragDistance, displacement.z / dragDistance);
         double error = Math.abs(initialVelocity.length() - speed);
         if (error < bestError) {
            bestError = error;
            bestDirection = initialVelocity.normalize();
         }
      }

      return bestDirection;
   }

   protected void defineSynchedData() {
      this.entityData.define(ATTACK_TYPE, 0);
      this.entityData.define(GLIMMER_ECHO, false);
   }

   public boolean isGlimmerEcho() {
      return this.entityData.get(GLIMMER_ECHO);
   }

   public void setGlimmerEcho(boolean glimmerEcho) {
      this.entityData.set(GLIMMER_ECHO, glimmerEcho);
   }

   public boolean isIceball() {
      return this.entityData.get(ATTACK_TYPE) == 1;
   }

   public boolean isDreamFireball() {
      return this.entityData.get(ATTACK_TYPE) == 2;
   }

   private void setAttackType(int type) {
      this.entityData.set(ATTACK_TYPE, type);
   }

   protected double getDefaultGravity() {
      return this.isIceball() ? 0.006D : 0.018D;
   }

   protected float getInertia() {
      return this.isDreamFireball() ? 0.96F : 0.985F;
   }

   public void tick() {
      if (!this.level().isClientSide && this.tickCount > 100) {
         this.discard();
      } else {
         super.tick();
         if (this.level().isClientSide) {
            this.level().addParticle(GlimmerEchoes.particle(this, this.getTrailParticle()), this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
         }

      }
   }

   protected boolean canHitEntity(Entity target) {
      Entity owner = this.getOwner();
      if (owner != null && target == owner) {
         return false;
      } else {
         if (owner instanceof MultipartEntityOwner) {
            MultipartEntityOwner multipart = (MultipartEntityOwner)owner;
            Entity[] parts = multipart.anthology$getMultipartParts();
            if (parts != null) {
               for(Entity part : parts) {
                  if (part == target) {
                     return false;
                  }
               }
            }
         }

         return super.canHitEntity(target);
      }
   }

   protected void onHitEntity(EntityHitResult result) {
      if (!this.level().isClientSide) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var3;
            this.impact(level, result.getLocation());
         }
      }

      this.discard();
   }

   protected void onHitBlock(BlockHitResult result) {
      if (!this.level().isClientSide) {
         Level var3 = this.level();
         if (var3 instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)var3;
            this.impact(level, result.getLocation());
         }
      }

      this.discard();
   }

   protected void onHit(HitResult result) {
      super.onHit(result);
      if (!this.level().isClientSide && result.getType() == Type.MISS) {
         this.discard();
      }

   }

   private void impact(ServerLevel level, Vec3 center) {
      if (this.isIceball()) {
         this.impactIce(level, center);
      } else {
         this.impactFire(level, center);
      }

   }

   private void impactFire(ServerLevel level, Vec3 center) {
      DamageSources var10000 = this.damageSources();
      Entity owner$t = this.getOwner();
      LivingEntity var10002;
      if (owner$t instanceof LivingEntity living$t) {
         var10002 = living$t;
      } else {
         var10002 = null;
      }

      DamageSource source = var10000.mobProjectile(this, var10002);

      for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, (new AABB(center, center)).inflate(5.0D), this::canDamageWithImpact)) {
         double distance = Math.max(0.5D, living.position().distanceTo(center));
         float falloff = (float)Math.max(0.25D, 1.0D - distance / 5.0D);
         double damage = AntarchySettings.kingFireballDamage() * (double)falloff;
         Entity var12 = this.getOwner();
         float var15;
         if (var12 instanceof RoyalBossEntity royalBoss) {
            var15 = royalBoss.scaleRoyalDamage(damage);
         } else {
            var15 = (float)damage;
         }

         living.hurt(source, var15);
         living.setRemainingFireTicks(Math.max(living.getRemainingFireTicks(), 120));
      }

      if (!this.isGlimmerEcho() && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
         this.igniteImpact(level, center, this.isDreamFireball());
      }

      level.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.EXPLOSION_EMITTER), center.x, center.y, center.z, 4, 1.5D, 1.5D, 1.5D, 0.0D);
      level.playSound((Player)null, BlockPos.containing(center), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, this.isDreamFireball() ? 1.15F : 1.0F, this.isDreamFireball() ? 0.78F : 0.92F);
   }

   private void igniteImpact(ServerLevel level, Vec3 center, boolean dream) {
      double radius = AntarchySettings.kingFireballRadius();
      int minX = (int)Math.floor(center.x - radius);
      int minY = (int)Math.floor(center.y - radius);
      int minZ = (int)Math.floor(center.z - radius);
      int maxX = (int)Math.floor(center.x + radius);
      int maxY = (int)Math.floor(center.y + radius);
      int maxZ = (int)Math.floor(center.z + radius);
      Block fire = dream ? (Block)BuiltInRegistries.BLOCK.getOptional(AntarchyPort.id("dream_fire")).orElse(Blocks.FIRE) : Blocks.FIRE;

      for(BlockPos pos : BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ)) {
         if (!(pos.distToCenterSqr(center.x, center.y, center.z) > radius * radius) && level.isEmptyBlock(pos)) {
            BlockState state = fire.defaultBlockState();
            if (state.canSurvive(level, pos)) {
               level.setBlockAndUpdate(pos, state);
            }
         }
      }

   }

   private void impactIce(ServerLevel level, Vec3 center) {
      DamageSources var10000 = this.damageSources();
      Entity owner$t = this.getOwner();
      LivingEntity var10002;
      if (owner$t instanceof LivingEntity living$t) {
         var10002 = living$t;
      } else {
         var10002 = null;
      }

      DamageSource source = var10000.mobProjectile(this, var10002);

      for(LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, (new AABB(center, center)).inflate(5.0D), this::canDamageWithImpact)) {
         double damage = AntarchySettings.kingIceballDamage();
         Entity var9 = this.getOwner();
         float var12;
         if (var9 instanceof RoyalBossEntity royalBoss) {
            var12 = royalBoss.scaleRoyalDamage(damage);
         } else {
            var12 = (float)damage;
         }

         living.hurt(source, var12);
         living.setTicksFrozen(Math.min(living.getTicksRequiredToFreeze() + 80, living.getTicksFrozen() + 180));
         living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3));
      }

      if (!this.isGlimmerEcho() && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
         this.coverInIce(level, center, AntarchySettings.kingIceballRadius(), AntarchySettings.kingElementalTerrainCap());
      }

      level.sendParticles(GlimmerEchoes.particle(this, ParticleTypes.SNOWFLAKE), center.x, center.y, center.z, 80, 4.0D, 2.0D, 4.0D, 0.08D);
   }

   private boolean canDamageWithImpact(LivingEntity target) {
      Entity owner = this.getOwner();
      if (target.isAlive() && target != owner) {
         if (owner instanceof RoyalBossEntity) {
            RoyalBossEntity royalBoss = (RoyalBossEntity)owner;
            if (!royalBoss.canDamageWithRoyalAttack(target)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private void coverInIce(ServerLevel level, Vec3 center, double radius, int cap) {
      int changed = 0;
      int minX = (int)Math.floor(center.x - radius);
      int minY = (int)Math.floor(center.y - radius);
      int minZ = (int)Math.floor(center.z - radius);
      int maxX = (int)Math.floor(center.x + radius);
      int maxY = (int)Math.floor(center.y + radius);
      int maxZ = (int)Math.floor(center.z + radius);

      for(BlockPos pos : BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ)) {
         if (changed < cap && !(pos.distToCenterSqr(center.x, center.y, center.z) > radius * radius)) {
            BlockState existing = level.getBlockState(pos);
            if (!existing.isAir() && existing.getFluidState().isEmpty() && !existing.hasBlockEntity() && !(existing.getDestroySpeed(level, pos) < 0.0F) && !(existing.getBlock().getExplosionResistance() > 80.0F)) {
               BlockState frozen = (double)pos.getY() >= center.y + 1.0D ? Blocks.SNOW_BLOCK.defaultBlockState() : Blocks.PACKED_ICE.defaultBlockState();
               if (existing != frozen && level.setBlockAndUpdate(pos, frozen)) {
                  ++changed;
               }
            }
         }
      }

   }

   protected ParticleOptions getTrailParticle() {
      if (this.isIceball()) {
         return ParticleTypes.SNOWFLAKE;
      } else {
         if (this.isDreamFireball()) {
            Object var2 = BuiltInRegistries.PARTICLE_TYPE.get(AntarchyPort.id("dream_fire_flame"));
            if (var2 instanceof ParticleOptions) {
               return (ParticleOptions)var2;
            }
         }

         return ParticleTypes.FLAME;
      }
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
      tag.putInt("AttackType", this.entityData.get(ATTACK_TYPE));
      tag.putBoolean("GlimmerEcho", this.isGlimmerEcho());
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      super.readAdditionalSaveData(tag);
      this.setAttackType(tag.getInt("AttackType"));
      this.setGlimmerEcho(tag.getBoolean("GlimmerEcho"));
   }

   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "elemental_projectile", 0, this::animation)});
   }

   private PlayState animation(AnimationState<RoyalElementalProjectileEntity> state) {
      return state.setAndContinue(RawAnimation.begin().thenLoop(this.isIceball() ? "animation.ice_ball" : "animation.fire_ball"));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.geoCache;
   }
}
