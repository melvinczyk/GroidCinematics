package com.groid.cinematics.added.dodo.entity.etc;

import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.network.PacketDistributor;

public class Animation_Monsters extends Monster implements Enemy {
   protected boolean dropAfterDeathAnim = false;
   public int killDataRecentlyHit;
   public DamageSource killDataCause;
   public Player killDataAttackingPlayer;
   public int attackTicks;
   @OnlyIn(Dist.CLIENT)
   public Vec3[] socketPosArray;

   public Animation_Monsters(EntityType entity, Level world) {
      super(entity, world);
      if (world.isClientSide) {
         this.socketPosArray = new Vec3[0];
      }

   }

   protected void defineSynchedData() {
      super.defineSynchedData();
   }

   public void tick() {
      super.tick();
      // GROID: no boss music (Groid World plays none); the original sent MessageMusic here.
   }

   public void handleEntityEvent(byte id) {
      super.handleEntityEvent(id);
   }

   public boolean canPlayerHearMusic(Player player) {
      return player != null && this.canAttack(player) && this.distanceTo(player) < 2500.0F;
   }

   public static void setConfigattribute(LivingEntity entity, double hpconfig, double dmgconfig) {
      AttributeInstance maxHealthAttr = entity.getAttribute(Attributes.MAX_HEALTH);
      if (maxHealthAttr != null) {
         double difference = maxHealthAttr.getBaseValue() * hpconfig - maxHealthAttr.getBaseValue();
         maxHealthAttr.addTransientModifier(new AttributeModifier(UUID.fromString("9513569b-57b6-41f5-814e-bdc49b81799f"), "Health config multiplier", difference, Operation.ADDITION));
         entity.setHealth(entity.getMaxHealth());
      }

      AttributeInstance attackDamageAttr = entity.getAttribute(Attributes.ATTACK_DAMAGE);
      if (attackDamageAttr != null) {
         double difference = attackDamageAttr.getBaseValue() * dmgconfig - attackDamageAttr.getBaseValue();
         attackDamageAttr.addTransientModifier(new AttributeModifier(UUID.fromString("5b17d7cb-294e-4379-88ab-136c372bec9b"), "Attack config multiplier", difference, Operation.ADDITION));
      }

   }

   public double calculateRange(DamageSource damagesource) {
      return damagesource.getEntity() != null ? this.distanceToSqr(damagesource.getEntity()) : -1.0D;
   }

   public double getAngleBetweenEntities(Entity first, Entity second) {
      return Math.atan2(second.getZ() - first.getZ(), second.getX() - first.getX()) * (180D / Math.PI) + 90.0D;
   }

   public void disableShield(Player player, int ticks) {
      if (player.isBlocking() && !player.level().isClientSide) {
         player.getCooldowns().addCooldown(player.getUseItem().getItem(), ticks);
         player.stopUsingItem();
         player.level().broadcastEntityEvent(this, (byte)30);
      }

   }

   protected boolean canPlayMusic() {
      return !this.isSilent() && this.getTarget() instanceof Player && this.getTarget() != null && this.getTarget().isAlive();
   }

   protected void tickDeath() {
      this.onDeathUpdate(this.deathtimer());
   }

   public SoundEvent getBossMusic() {
      return null;
   }

   public int deathtimer() {
      return 20;
   }

   protected void onDeathAIUpdate() {
   }

   public void onDeathUpdate(int deathDuration) {
      this.onDeathAIUpdate();
      ++this.deathTime;
      if (this.deathTime >= deathDuration && !this.level().isClientSide() && !this.isRemoved()) {
         this.level().broadcastEntityEvent(this, (byte)60);
         this.remove(RemovalReason.KILLED);
      }

   }

   public void die(DamageSource cause) {
      if (!ForgeHooks.onLivingDeath(this, cause)) {
         if (!this.dead) {
            Entity entity = cause.getEntity();
            LivingEntity livingentity = this.getKillCredit();
            if (this.deathScore >= 0 && livingentity != null) {
               livingentity.awardKillScore(this, this.deathScore, cause);
            }

            if (this.isSleeping()) {
               this.stopSleeping();
            }

            this.dead = true;
            this.getCombatTracker().recheckStatus();
            if (this.level() instanceof ServerLevel && (entity == null || entity.killedEntity((ServerLevel)this.level(), this))) {
               this.gameEvent(GameEvent.ENTITY_DIE);
               this.createWitherRose(livingentity);
               this.AfterDefeatBoss(livingentity);
               if (!this.dropAfterDeathAnim) {
                  this.dropAllDeathLoot(cause);
               }
            }

            this.killDataCause = cause;
            this.killDataRecentlyHit = this.lastHurtByPlayerTime;
            this.killDataAttackingPlayer = this.lastHurtByPlayer;
            this.level().broadcastEntityEvent(this, (byte)3);
            this.setPose(Pose.DYING);
         }

      }
   }

   protected void AfterDefeatBoss(@Nullable LivingEntity p_21269_) {
   }

   public void circleEntity(Entity target, float radius, float speed, boolean direction, int circleFrame, float offset, float moveSpeedMultiplier) {
      int directionInt = direction ? 1 : -1;
      double t = (double)(directionInt * circleFrame) * 0.5D * (double)speed / (double)radius + (double)offset;
      Vec3 movePos = target.position().add((double)radius * Math.cos(t), 0.0D, (double)radius * Math.sin(t));
      this.getNavigation().moveTo(movePos.x, movePos.y, movePos.z, (double)(speed * moveSpeedMultiplier));
   }

   protected void repelEntities(float x, float y, float z, float radius) {
      for(Entity entity : this.getEntityLivingBaseNearby((double)x, (double)y, (double)z, (double)radius)) {
         if (entity.isPickable() && !entity.noPhysics) {
            double angle = (this.getAngleBetweenEntities(this, entity) + 90.0D) * Math.PI / 180.0D;
            entity.setDeltaMovement(-0.1D * Math.cos(angle), entity.getDeltaMovement().y, -0.1D * Math.sin(angle));
         }
      }

   }

   @OnlyIn(Dist.CLIENT)
   public void setSocketPosArray(int index, Vec3 pos) {
      if (this.socketPosArray != null && this.socketPosArray.length > index) {
         this.socketPosArray[index] = pos;
      }

   }

   public boolean canBePushedByEntity(Entity entity) {
      return true;
   }

   public void push(Entity entityIn) {
      if (!this.isSleeping() && !this.isPassengerOfSameVehicle(entityIn) && !entityIn.noPhysics && !this.noPhysics) {
         double d0 = entityIn.getX() - this.getX();
         double d1 = entityIn.getZ() - this.getZ();
         double d2 = Mth.absMax(d0, d1);
         if (d2 >= (double)0.01F) {
            d2 = (double)Mth.sqrt((float)d2);
            d0 /= d2;
            d1 /= d2;
            double d3 = 1.0D / d2;
            if (d3 > 1.0D) {
               d3 = 1.0D;
            }

            d0 *= d3;
            d1 *= d3;
            d0 *= (double)0.05F;
            d1 *= (double)0.05F;
            if (!this.isVehicle() && this.canBePushedByEntity(entityIn)) {
               this.push(-d0, 0.0D, -d1);
            }

            if (!entityIn.isVehicle()) {
               entityIn.push(d0, 0.0D, d1);
            }
         }
      }

   }

   public List<LivingEntity> getEntityLivingBaseNearby(double distanceX, double distanceY, double distanceZ, double radius) {
      return this.getEntitiesNearby(LivingEntity.class, distanceX, distanceY, distanceZ, radius);
   }

   public <T extends Entity> List<T> getEntitiesNearby(Class<T> entityClass, double dX, double dY, double dZ, double r) {
      return this.level().getEntitiesOfClass(entityClass, this.getBoundingBox().inflate(dX, dY, dZ), (e) -> e != this && (double)this.distanceTo(e) <= r + (double)(e.getBbWidth() / 2.0F) && e.getY() <= this.getY() + dY);
   }
}
