package com.groid.cinematics.added.antarchy.lib.beam;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.Nullable;

public final class BeamController {
   private static final int INITIAL_TRACKING_DELAY_TICKS = 8;
   private final LivingEntity owner;
   private Vec3 serverTarget;
   private Vec3 beamEndPosition;
   private int beamTicks;
   private int beamAgeTicks;
   private int trackingDelayTicks;
   private int terrainMutationsThisTick;
   private final Set<Integer> damagedThisTick = new HashSet();
   private static final int ICE_MUTATIONS_PER_TICK = 3;
   private static final float ICE_IMPACT_RADIUS = 2.0F;

   public BeamController(LivingEntity owner) {
      this.owner = owner;
   }

   public BeamController(Mob owner) {
      this((LivingEntity)owner);
   }

   public boolean isFiring() {
      return this.beamTicks > 0;
   }

   public int beamTicks() {
      return this.beamTicks;
   }

   public @Nullable Vec3 beamEndPosition() {
      return this.beamEndPosition;
   }

   public void start(Vec3 shootFrom, Vec3 target, int durationTicks) {
      this.serverTarget = target;
      this.beamEndPosition = target;
      this.beamTicks = Math.max(1, durationTicks);
      this.beamAgeTicks = 0;
      this.trackingDelayTicks = 8;
   }

   public void stop() {
      this.serverTarget = null;
      this.beamEndPosition = null;
      this.beamTicks = 0;
      this.beamAgeTicks = 0;
   }

   public void tick(Vec3 shootFrom, @Nullable LivingEntity target, BeamSettings settings, BeamTerrainMode terrainMode, Consumer<@Nullable Vec3> syncedEndPosition) {
      this.tick(shootFrom, this.owner.getLookAngle(), target, settings, terrainMode, syncedEndPosition);
   }

   public void tick(Vec3 shootFrom, Vec3 shootDirection, @Nullable LivingEntity target, BeamSettings settings, BeamTerrainMode terrainMode, Consumer<@Nullable Vec3> syncedEndPosition) {
      this.tick(shootFrom, shootDirection, target, settings, terrainMode, syncedEndPosition, false);
   }

   public void tick(Vec3 shootFrom, Vec3 shootDirection, @Nullable LivingEntity target, BeamSettings settings, BeamTerrainMode terrainMode, Consumer<@Nullable Vec3> syncedEndPosition, boolean useTrackedTargetAim) {
      if (this.beamTicks <= 0) {
         syncedEndPosition.accept((Object)null);
      } else {
         --this.beamTicks;
         ++this.beamAgeTicks;
         this.terrainMutationsThisTick = 0;
         if (this.trackingDelayTicks > 0) {
            --this.trackingDelayTicks;
         } else if (target != null && target.isAlive()) {
            Vec3 targetEye = target.getEyePosition();
            this.serverTarget = this.serverTarget == null ? targetEye : this.serverTarget.add(targetEye.subtract(this.serverTarget).scale(settings.targetTracking()));
         }

         if (this.serverTarget == null) {
            this.stop();
            syncedEndPosition.accept((Object)null);
         } else {
            Vec3 trackedDirection = this.serverTarget.subtract(shootFrom);
            Vec3 direction = useTrackedTargetAim && trackedDirection.lengthSqr() >= 1.0E-7D ? trackedDirection.normalize() : (shootDirection.lengthSqr() < 1.0E-7D ? this.owner.getLookAngle().normalize() : shootDirection.normalize());
            double committedDistance = Math.min(settings.range(), Math.max(settings.pathStep(), this.serverTarget.subtract(shootFrom).dot(direction)));
            double travelProgress = Mth.clamp((double)this.beamAgeTicks / (double)settings.travelTicks(), 0.0D, 1.0D);
            double currentRange = Math.max(settings.pathStep(), committedDistance * travelProgress);
            Vec3 clipEnd = shootFrom.add(direction.scale(currentRange));
            HitResult hit = this.owner.level().clip(new ClipContext(shootFrom, clipEnd, Block.COLLIDER, Fluid.NONE, this.owner));
            this.beamEndPosition = hit.getLocation();
            syncedEndPosition.accept(this.beamEndPosition);
            if (!this.owner.level().isClientSide && this.beamEndPosition != null) {
               boolean impactedBlock = hit.getType() == Type.BLOCK;
               this.marchDamageAndTerrain(shootFrom, this.beamEndPosition, settings, terrainMode, impactedBlock);
            }

            if (this.beamTicks <= 0) {
               this.stop();
               syncedEndPosition.accept((Object)null);
            }

         }
      }
   }

   private void marchDamageAndTerrain(Vec3 shootFrom, Vec3 beamEnd, BeamSettings settings, BeamTerrainMode terrainMode, boolean impactedBlock) {
      Vec3 direction = beamEnd.subtract(shootFrom).normalize();
      double distance = shootFrom.distanceTo(beamEnd);
      LivingEntity walked = this.owner;
      DamageSource var10000;
      if (walked instanceof Player player) {
         var10000 = player.damageSources().playerAttack(player);
      } else {
         var10000 = this.owner.damageSources().mobAttack(this.owner);
      }

      DamageSource damageSource = var10000;
      this.damagedThisTick.clear();
      boolean pathMutates = terrainMode == BeamTerrainMode.DESTROY;

      for(double walked = settings.pathStep(); walked < Math.min(distance, settings.range()); walked += settings.pathStep()) {
         Vec3 sample = shootFrom.add(direction.scale(walked));
         this.hurtEntitiesAround(sample, settings.pathDamageRadius(), this.scaledDamage(settings.damage()), settings.knockback(), damageSource, settings.requireLineOfSightForDamage(), this.damagedThisTick);
         if (pathMutates && this.shouldMutateTerrain(settings, walked)) {
            this.mutateTerrainAround(sample, settings.pathTerrainRadius(), settings, terrainMode);
         }
      }

      this.hurtEntitiesAround(beamEnd, settings.impactDamageRadius(), this.scaledDamage(settings.damage()), settings.knockback(), damageSource, settings.requireLineOfSightForDamage(), this.damagedThisTick);
      if (this.shouldMutateTerrain(settings, distance)) {
         if (terrainMode == BeamTerrainMode.BUILD_ICE) {
            if (impactedBlock) {
               this.mutateTerrainAround(beamEnd, 2.0F, settings, terrainMode);
            }
         } else {
            this.mutateTerrainAround(beamEnd, settings.impactTerrainRadius(), settings, terrainMode);
         }

      }
   }

   private float scaledDamage(float damage) {
      LivingEntity var3 = this.owner;
      float var10000;
      if (var3 instanceof BeamOwner beamOwner) {
         var10000 = beamOwner.scaleBeamDamage(damage);
      } else {
         var10000 = damage;
      }

      return var10000;
   }

   private boolean shouldMutateTerrain(BeamSettings settings, double distanceFromOwner) {
      return settings.terrainEnabled() && settings.maxTerrainMutationsPerTick() > 0 && this.beamTicks % settings.terrainIntervalTicks() == 0 && distanceFromOwner <= settings.maxTerrainDistance() && this.owner.level().getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
   }

   private boolean hurtEntitiesAround(Vec3 center, float radius, float damageAmount, float knockbackAmount, DamageSource damageSource, boolean requireLineOfSight, Set<Integer> damagedThisTick) {
      if (!(radius <= 0.0F) && !(damageAmount <= 0.0F)) {
         AABB aabb = new AABB(center.subtract((double)radius, (double)radius, (double)radius), center.add((double)radius, (double)radius, (double)radius));
         List<LivingEntity> entities = this.owner.level().getEntitiesOfClass(LivingEntity.class, aabb, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
         boolean hurtAny = false;

         for(LivingEntity living : entities) {
            if (!living.is(this.owner) && !this.owner.isAlliedTo(living) && (this.owner instanceof Player || living.getType() != this.owner.getType())) {
               LivingEntity var14 = this.owner;
               if (var14 instanceof BeamOwner) {
                  BeamOwner beamOwner = (BeamOwner)var14;
                  if (!beamOwner.canBeamDamage(living)) {
                     continue;
                  }
               }

               if (!damagedThisTick.contains(living.getId())) {
                  Vec3 nearest = closestPoint(living.getBoundingBox(), center);
                  if (!(nearest.distanceToSqr(center) > (double)(radius * radius)) && (!requireLineOfSight || this.canEntityBeHurtFrom(center, nearest.lerp(living.getBoundingBox().getCenter(), 0.05D))) && living.hurt(damageSource, damageAmount)) {
                     damagedThisTick.add(living.getId());
                     hurtAny = true;
                     this.knockbackTarget(living, (double)knockbackAmount);
                  }
               }
            }
         }

         return hurtAny;
      } else {
         return false;
      }
   }

   private static Vec3 closestPoint(AABB box, Vec3 point) {
      return new Vec3(Mth.clamp(point.x, box.minX, box.maxX), Mth.clamp(point.y, box.minY, box.maxY), Mth.clamp(point.z, box.minZ, box.maxZ));
   }

   private boolean canEntityBeHurtFrom(Vec3 center, Vec3 target) {
      if (target.distanceToSqr(center) < 1.0E-6D) {
         return true;
      } else {
         return this.owner.level().clip(new ClipContext(center, target, Block.COLLIDER, Fluid.NONE, this.owner)).getType() == Type.MISS;
      }
   }

   private void knockbackTarget(Entity target, double strength) {
      if (!(strength <= 0.0D)) {
         double var10000;
         if (target instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)target;
            var10000 = living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
         } else {
            var10000 = 0.0D;
         }

         double resistance = var10000;
         double appliedStrength = strength * Math.max(0.0D, 1.0D - resistance);
         if (!(appliedStrength <= 0.0D)) {
            Vec3 push = target.position().subtract(this.owner.position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(appliedStrength);
            Vec3 movement = target.getDeltaMovement();
            target.setDeltaMovement(movement.x * 0.5D + push.x, Math.min(0.4D, movement.y * 0.5D + appliedStrength), movement.z * 0.5D + push.z);
            target.hasImpulse = true;
         }
      }
   }

   private void mutateTerrainAround(Vec3 center, float radius, BeamSettings settings, BeamTerrainMode terrainMode) {
      if (terrainMode != BeamTerrainMode.NONE && !(radius <= 0.0F)) {
         Level level = this.owner.level();
         int minX = Mth.floor(center.x - (double)radius);
         int minY = Mth.floor(center.y - (double)radius);
         int minZ = Mth.floor(center.z - (double)radius);
         int maxX = Mth.floor(center.x + (double)radius);
         int maxY = Mth.floor(center.y + (double)radius);
         int maxZ = Mth.floor(center.z + (double)radius);
         float radiusSqr = radius * radius;
         int cap = terrainMode == BeamTerrainMode.BUILD_ICE ? Math.min(3, settings.maxTerrainMutationsPerTick()) : settings.maxTerrainMutationsPerTick();

         for(BlockPos cursor : BlockPos.betweenClosed(minX, minY, minZ, maxX, maxY, maxZ)) {
            if (this.terrainMutationsThisTick >= cap) {
               return;
            }

            BlockPos pos = cursor.immutable();
            if (!(pos.distToCenterSqr(center.x, center.y, center.z) > (double)radiusSqr) && !(this.owner.getRandom().nextFloat() > settings.terrainMutationChance()) && pos.getY() >= level.getMinBuildHeight() && pos.getY() < level.getMaxBuildHeight() && level.getWorldBorder().isWithinBounds(pos)) {
               BlockState existing = level.getBlockState(pos);
               if (terrainMode == BeamTerrainMode.DESTROY) {
                  this.destroyBeamBlock(level, pos, existing, settings);
               } else if (terrainMode == BeamTerrainMode.BUILD_ICE) {
                  this.buildIceBlock(level, pos, existing, settings);
               }
            }
         }

      }
   }

   private void destroyBeamBlock(Level level, BlockPos pos, BlockState existing, BeamSettings settings) {
      if (!existing.isAir() && level.getBlockEntity(pos) == null && !(existing.getDestroySpeed(level, pos) < 0.0F) && !(existing.getBlock().getExplosionResistance() > settings.maxTerrainResistance()) && !existing.getCollisionShape(level, pos).isEmpty()) {
         if (this.owner.getRandom().nextFloat() <= settings.terrainDropChance()) {
            level.destroyBlock(pos, true, this.owner);
         } else {
            level.levelEvent(2001, pos, net.minecraft.world.level.block.Block.getId(existing));
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
         }

         ++this.terrainMutationsThisTick;
      }
   }

   private void buildIceBlock(Level level, BlockPos pos, BlockState existing, BeamSettings settings) {
      boolean replaceable = existing.isAir() || existing.canBeReplaced() || !existing.getFluidState().isEmpty();
      if (replaceable && level.getBlockEntity(pos) == null && !existing.is(BlockTags.ICE)) {
         if (touchesFreezableSurface(level, pos)) {
            level.levelEvent(2001, pos, net.minecraft.world.level.block.Block.getId(existing));
            level.setBlock(pos, this.randomIceBlock().defaultBlockState(), 3);
            ++this.terrainMutationsThisTick;
         }
      }
   }

   private static boolean touchesFreezableSurface(Level level, BlockPos pos) {
      for(Direction direction : Direction.values()) {
         BlockPos neighbor = pos.relative(direction);
         BlockState state = level.getBlockState(neighbor);
         if (!state.is(BlockTags.ICE) && !state.is(Blocks.SNOW_BLOCK) && state.isFaceSturdy(level, neighbor, direction.getOpposite())) {
            return true;
         }
      }

      return false;
   }

   private net.minecraft.world.level.block.Block randomIceBlock() {
      net.minecraft.world.level.block.Block var10000;
      switch (this.owner.getRandom().nextInt(5)) {
         case 0:
            var10000 = Blocks.BLUE_ICE;
            break;
         case 1:
            var10000 = Blocks.PACKED_ICE;
            break;
         case 2:
            var10000 = Blocks.FROSTED_ICE;
            break;
         case 3:
            var10000 = Blocks.SNOW_BLOCK;
            break;
         default:
            var10000 = Blocks.ICE;
      }

      return var10000;
   }
}
