package com.groid.cinematics.added.specialmobs.entity.ai.goal;

import com.groid.cinematics.added.specialmobs.entity.MobHelper;
import com.groid.cinematics.added.specialmobs.entity.enderman.RunicEndermanEntity;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class RunicEndermanBeamAttackGoal extends Goal {
   private final RunicEndermanEntity mob;
   private final DamageSource beamDamageSource;
   private LivingEntity targetEntity;
   private Vec3 targetPos;
   private int attackTime;

   public RunicEndermanBeamAttackGoal(RunicEndermanEntity entity) {
      this.mob = entity;
      this.beamDamageSource = entity.damageSources().indirectMagic(entity, (Entity)null);
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      if (this.mob.isVehicle()) {
         return false;
      } else {
         LivingEntity target = this.mob.getTarget();
         if (target != null && target.isAlive() && this.mob.getSensing().hasLineOfSight(target) && this.mob.tickCount % 8 <= 1 && this.mob.getRandom().nextInt(10) == 0 && this.isTargetWithinBeamRange(target)) {
            this.targetEntity = target;
            this.updateTargetPos();
            this.attackTime = 0;
            this.mob.setBeamState(RunicEndermanEntity.BeamState.CHARGING);
            if (!this.mob.isSilent()) {
               this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ(), SoundEvents.ENDERMAN_SCREAM, this.mob.getSoundSource(), 1.0F, 1.0F / (this.mob.getRandom().nextFloat() * 0.2F + 1.8F));
            }

            return true;
         } else {
            return false;
         }
      }
   }

   private boolean isTargetWithinBeamRange(LivingEntity target) {
      return target.distanceToSqr(this.mob) <= (double)(this.mob.getSpecialData().getRangedAttackMaxRange() * this.mob.getSpecialData().getRangedAttackMaxRange());
   }

   public boolean canContinueToUse() {
      return (this.mob.getBeamState() == RunicEndermanEntity.BeamState.DAMAGING || this.targetEntity != null && this.targetEntity.isAlive()) && this.attackTime < this.mob.getSpecialData().getRangedAttackMaxCooldown();
   }

   public void stop() {
      this.targetEntity = null;
      this.targetPos = null;
      this.mob.setBeamState(RunicEndermanEntity.BeamState.OFF);
   }

   public void tick() {
      ++this.attackTime;
      switch (this.mob.getBeamState()) {
         case CHARGING:
            this.chargingTick();
            break;
         case DAMAGING:
            this.damagingTick();
      }

   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public boolean isInterruptable() {
      return false;
   }

   private void chargingTick() {
      this.mob.getLookControl().setLookAt(this.targetPos.x, this.targetPos.y, this.targetPos.z, 10.0F, (float)this.mob.getMaxHeadXRot());
      if (this.attackTime >= this.mob.getSpecialData().getRangedAttackCooldown()) {
         this.mob.setBeamState(RunicEndermanEntity.BeamState.DAMAGING);
      }

   }

   private void damagingTick() {
      if (this.targetEntity != null) {
         this.updateTargetPos();
      }

      if (!this.mob.isSilent() && this.attackTime % 10 == 0) {
         this.mob.level().playSound((Player)null, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ(), SoundEvents.ENDERMAN_SCREAM, this.mob.getSoundSource(), 1.0F, 1.0F / (this.mob.getRandom().nextFloat() * 0.4F + 1.0F));
      }

      this.lookTowardTarget(1.7F * this.mob.getSpecialData().getRangedWalkSpeed());
      Vec3 viewVec = this.mob.getViewVector(1.0F).scale(32.0D);
      Vec3 beamStartPos = this.mob.getEyePosition(1.0F);
      Vec3 beamEndPos = beamStartPos.add(viewVec);
      HitResult blockRayTrace = this.mob.level().clip(new ClipContext(beamStartPos, beamEndPos, Block.COLLIDER, Fluid.NONE, this.mob));
      if (blockRayTrace.getType() != Type.MISS) {
         beamEndPos = blockRayTrace.getLocation();
      }

      for(Entity entity : this.rayTraceEntities(beamStartPos, beamEndPos, this.mob.getBoundingBox().expandTowards(viewVec).inflate(1.0D))) {
         if (!(entity instanceof EnderMan) && !(entity instanceof EnderDragon)) {
            if (entity.hurt(this.beamDamageSource, this.mob.getSpecialData().getRangedAttackDamage()) && entity instanceof LivingEntity) {
               MobHelper.knockback((LivingEntity)entity, 1.0F, 1.0F, -viewVec.x, -viewVec.z, 1.0D);
            }
         } else if (this.mob.tickCount % 10 == 0) {
            ((Mob)entity).heal(1.0F);
         }
      }

   }

   private void updateTargetPos() {
      this.targetPos = new Vec3(this.targetEntity.getX(), this.targetEntity.getY(0.5D), this.targetEntity.getZ());
   }

   private void lookTowardTarget(float speed) {
      double dX = this.targetPos.x - this.mob.getX();
      double dY = this.targetPos.y - this.mob.getEyeY();
      double dZ = this.targetPos.z - this.mob.getZ();
      double dH = (double)Mth.sqrt((float)(dX * dX + dZ * dZ));
      float targetXRot = (float)Mth.atan2(dY, dH);
      float clampedXRot = (this.mob.getXRot() + Mth.clamp(Mth.degreesDifference(this.mob.getXRot(), targetXRot * -57.295776F), -speed, speed)) / -57.295776F;
      double clampedDY = dH * (double)Mth.sin(clampedXRot) / (double)Mth.cos(clampedXRot);
      this.targetPos = this.targetPos.add(0.0D, clampedDY - dY, 0.0D);
      this.mob.getLookControl().setLookAt(this.targetPos.x, this.targetPos.y, this.targetPos.z, speed, (float)this.mob.getMaxHeadXRot());
   }

   private List<Entity> rayTraceEntities(Vec3 from, Vec3 to, AABB searchArea) {
      List<Entity> entitiesHit = new ArrayList();

      for(Entity entity : this.mob.level().getEntities(this.mob, searchArea, this::canBeamHitTarget)) {
         Optional<Vec3> hitPos = entity.getBoundingBox().inflate(0.3D).clip(from, to);
         if (hitPos.isPresent()) {
            entitiesHit.add(entity);
         }
      }

      return entitiesHit;
   }

   private boolean canBeamHitTarget(@Nullable Entity entity) {
      return entity != null && !entity.isSpectator() && entity.isAlive() && entity.isPickable() && !entity.isPassengerOfSameVehicle(this.mob);
   }
}
