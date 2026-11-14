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

   public static void setAirborneGravityDirection(Entity entity, GravityDirection direction, boolean forced, GravityTransition transition) {
   }

   public static Vec3 getWorldVelocity(Entity entity) {
      return entity.getDeltaMovement();
   }

   public static void setWorldVelocity(Entity entity, Vec3 worldVelocity) {
      entity.setDeltaMovement(worldVelocity);
      entity.hurtMarked = true;
   }

}
