package com.groid.cinematics.added.antarchy.lib.gravity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Anthology's gravity API without its gravity system (thirty-odd mixins letting an entity fall up or sideways, used by Antarchy's Thoraxis underside and
 * its inversion effects; not ported). Gravity is always down here: the queries answer as for a normal entity, setting a direction does nothing, and the world
 * velocity is the entity's motion.
 */
public final class GravityApi {
   private GravityApi() {
   }

   public static GravityDirection getGravityDirection(Entity entity) {
      return GravityDirection.DOWN;
   }

   public static GravityDirection getPrevGravityDirection(Entity entity) {
      return GravityDirection.DOWN;
   }

   public static boolean isGravityForced(Entity entity) {
      return false;
   }

   public static boolean isGravityInverted(Entity entity) {
      return false;
   }

   public static float getGravityFlipProgress(Entity entity, float partialTick) {
      return 0.0F;
   }

   public static void setGravityDirection(Entity entity, GravityDirection direction) {
   }

   public static void setGravityDirection(Entity entity, GravityDirection direction, GravityTransition transition) {
   }

   public static void setGravityDirection(Entity entity, GravityDirection direction, boolean forced) {
   }

   public static void setGravityDirection(Entity entity, GravityDirection direction, boolean forced, GravityTransition transition) {
   }

   public static void setForcedGravityDirection(Entity entity, GravityDirection direction) {
   }

   public static void setAirborneGravityDirection(Entity entity, GravityDirection direction, boolean forced, GravityTransition transition) {
   }

   public static void clearForcedGravity(Entity entity) {
   }

   public static void normalizeProjectileFrame(Projectile projectile) {
   }

   public static Vec3 getWorldVelocity(Entity entity) {
      return entity.getDeltaMovement();
   }

   public static void setWorldVelocity(Entity entity, Vec3 worldVelocity) {
      entity.setDeltaMovement(worldVelocity);
      entity.hurtMarked = true;
   }

   public static double eyeX(Entity entity) {
      return entity.getX();
   }

   public static double eyeY(Entity entity) {
      return entity.getY();
   }

   public static double eyeZ(Entity entity) {
      return entity.getZ();
   }

   public static Vec3 deltaMovement(LivingEntity target) {
      return target.getDeltaMovement();
   }

   public static double projectileSpawnX(LivingEntity shooter) {
      return shooter.getX();
   }

   public static double projectileSpawnY(LivingEntity shooter) {
      return shooter.getEyeY() - 0.1D;
   }

   public static double projectileSpawnZ(LivingEntity shooter) {
      return shooter.getZ();
   }

   public static double rangedBodyTargetX(LivingEntity target) {
      return target.getX();
   }

   public static double rangedBodyTargetY(LivingEntity target, double heightScale) {
      return target.getY(heightScale);
   }

   public static double rangedBodyTargetZ(LivingEntity target) {
      return target.getZ();
   }

   public static double rangedEyeTargetX(LivingEntity target) {
      return target.getX();
   }

   public static double rangedEyeTargetY(LivingEntity target) {
      return target.getEyeY();
   }

   public static double rangedEyeTargetZ(LivingEntity target) {
      return target.getZ();
   }

   public static double rangedSqrt(double value, LivingEntity target) {
      return Math.sqrt(value);
   }
}
