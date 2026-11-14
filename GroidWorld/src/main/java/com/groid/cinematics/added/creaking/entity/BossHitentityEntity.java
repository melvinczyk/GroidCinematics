package com.groid.cinematics.added.creaking.entity;

import com.groid.cinematics.added.creaking.CkEntities;
import com.groid.cinematics.added.creaking.procedures.BossHitentityEntityDiesProcedure;
import com.groid.cinematics.added.creaking.procedures.BossHitentityEntityIsHurtProcedure;
import com.groid.cinematics.added.creaking.procedures.BossHitentityOnEntityTickUpdateProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;

public class BossHitentityEntity extends PathfinderMob {
   public BossHitentityEntity(PlayMessages.SpawnEntity packet, Level world) {
      this((EntityType)CkEntities.BOSS_HITENTITY.get(), world);
   }

   public BossHitentityEntity(EntityType<BossHitentityEntity> type, Level world) {
      super(type, world);
      this.setMaxUpStep(0.0F);
      this.xpReward = 20;
      this.setNoAi(true);
      this.setPersistenceRequired();
      this.moveControl = new FlyingMoveControl(this, 10, true);
   }

   public Packet<ClientGamePacketListener> getAddEntityPacket() {
      return NetworkHooks.getEntitySpawningPacket(this);
   }

   protected PathNavigation createNavigation(Level world) {
      return new FlyingPathNavigation(this, world);
   }

   public MobType getMobType() {
      return MobType.UNDEFINED;
   }

   public boolean removeWhenFarAway(double distanceToClosestPlayer) {
      return false;
   }

   public double getMyRidingOffset() {
      return -0.35D;
   }

   public boolean causeFallDamage(float l, float d, DamageSource source) {
      return false;
   }

   public boolean hurt(DamageSource damagesource, float amount) {
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      Level world = this.level();
      Entity sourceentity = damagesource.getEntity();
      Entity immediatesourceentity = damagesource.getDirectEntity();
      BossHitentityEntityIsHurtProcedure.execute(world, x, y, z, this);
      if (damagesource.is(DamageTypes.IN_FIRE)) {
         return false;
      } else if (damagesource.is(DamageTypes.FALL)) {
         return false;
      } else if (damagesource.is(DamageTypes.CACTUS)) {
         return false;
      } else if (damagesource.is(DamageTypes.DROWN)) {
         return false;
      } else if (damagesource.is(DamageTypes.LIGHTNING_BOLT)) {
         return false;
      } else if (!damagesource.is(DamageTypes.EXPLOSION) && !damagesource.is(DamageTypes.PLAYER_EXPLOSION)) {
         if (damagesource.is(DamageTypes.TRIDENT)) {
            return false;
         } else if (damagesource.is(DamageTypes.FALLING_ANVIL)) {
            return false;
         } else if (damagesource.is(DamageTypes.DRAGON_BREATH)) {
            return false;
         } else {
            return !damagesource.is(DamageTypes.WITHER) && !damagesource.is(DamageTypes.WITHER_SKULL) ? super.hurt(damagesource, amount) : false;
         }
      } else {
         return false;
      }
   }

   public boolean ignoreExplosion() {
      return true;
   }

   public boolean fireImmune() {
      return true;
   }

   public void die(DamageSource source) {
      super.die(source);
      BossHitentityEntityDiesProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ());
   }

   public void baseTick() {
      super.baseTick();
      BossHitentityOnEntityTickUpdateProcedure.execute(this.level(), this.getX(), this.getY(), this.getZ());
   }

   public boolean isPushable() {
      return false;
   }

   protected void doPush(Entity entityIn) {
   }

   protected void pushEntities() {
   }

   protected void checkFallDamage(double y, boolean onGroundIn, BlockState state, BlockPos pos) {
   }

   public void setNoGravity(boolean ignored) {
      super.setNoGravity(true);
   }

   public void aiStep() {
      super.aiStep();
      this.setNoGravity(true);
   }

   public static void init() {
   }

   public static AttributeSupplier.Builder createAttributes() {
      AttributeSupplier.Builder builder = Mob.createMobAttributes();
      builder = builder.add(Attributes.MOVEMENT_SPEED, 0.0D);
      builder = builder.add(Attributes.MAX_HEALTH, 500.0D);
      builder = builder.add(Attributes.ARMOR, 0.0D);
      builder = builder.add(Attributes.ATTACK_DAMAGE, 0.0D);
      builder = builder.add(Attributes.FOLLOW_RANGE, 16.0D);
      return builder.add(Attributes.FLYING_SPEED, 0.0D);
   }
}
