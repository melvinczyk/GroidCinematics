package com.groid.cinematics.added.antarchy.lib.gravity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class GravityRotationUtil {
   private GravityRotationUtil() {
   }

   public static Vec3 vecWorldToPlayer(Vec3 vector, GravityDirection direction) {
      return !direction.isInverted() ? vector : new Vec3(-vector.x, -vector.y, vector.z);
   }

   public static Vec3 vecWorldToPlayer(double x, double y, double z, GravityDirection direction) {
      return vecWorldToPlayer(new Vec3(x, y, z), direction);
   }

   public static Vec3 vecPlayerToWorld(Vec3 vector, GravityDirection direction) {
      return !direction.isInverted() ? vector : new Vec3(-vector.x, -vector.y, vector.z);
   }

   public static Vec3 vecPlayerToWorld(double x, double y, double z, GravityDirection direction) {
      return vecPlayerToWorld(new Vec3(x, y, z), direction);
   }

   public static Vec3 getEyeOffset(Entity entity, double eyeHeight) {
      return vecPlayerToWorld(new Vec3(0.0D, eyeHeight, 0.0D), GravityApi.getGravityDirection(entity));
   }

   public static Vec3 getEyeOffset(Entity entity, double eyeHeight, float partialTick) {
      GravityDirection direction = GravityApi.getGravityDirection(entity);
      if (!direction.isInverted() && GravityApi.getGravityFlipProgress(entity, partialTick) <= 0.0F) {
         return new Vec3(0.0D, eyeHeight, 0.0D);
      } else {
         Vector3f offset = new Vector3f(0.0F, (float)eyeHeight, 0.0F);
         offset.rotate(getWorldRotationQuaternion(entity, partialTick));
         return new Vec3((double)offset.x(), (double)offset.y(), (double)offset.z());
      }
   }

   public static Quaternionf getWorldRotationQuaternion(Entity entity, float partialTick) {
      return rotationAroundNegativeZ(180.0F * GravityApi.getGravityFlipProgress(entity, partialTick));
   }

   public static Quaternionf getCameraRotationQuaternion(Entity entity, float partialTick) {
      return rotationAroundNegativeZ(-180.0F * GravityApi.getGravityFlipProgress(entity, partialTick));
   }

   public static Quaternionf getWorldRotationQuaternion(float flipProgress) {
      return rotationAroundNegativeZ(180.0F * flipProgress);
   }

   public static Quaternionf getCameraRotationQuaternion(float flipProgress) {
      return rotationAroundNegativeZ(-180.0F * flipProgress);
   }

   public static Quaternionf getCameraViewRotation(Entity entity, float partialTick) {
      Quaternionf rotation = new Quaternionf();
      if (entity != null && (GravityApi.isGravityInverted(entity) || GravityApi.getGravityFlipProgress(entity, partialTick) > 0.0F)) {
         rotation.premul(getCameraRotationQuaternion(entity, partialTick));
      }

      rotation.premul(rotationAroundNegativeZ(GravityHooks.cameraRollDegrees(partialTick)));
      return rotation;
   }

   public static Quaternionf getCameraViewRotation(float flipProgress, float partialTick) {
      Quaternionf rotation = new Quaternionf();
      if (flipProgress > 0.0F) {
         rotation.premul(getCameraRotationQuaternion(flipProgress));
      }

      rotation.premul(rotationAroundNegativeZ(GravityHooks.cameraRollDegrees(partialTick)));
      return rotation;
   }

   public static Direction getGravityDownDirection(Entity entity) {
      return GravityApi.isGravityInverted(entity) ? Direction.UP : Direction.DOWN;
   }

   private static Quaternionf rotationAroundNegativeZ(float degrees) {
      return (new Quaternionf()).fromAxisAngleDeg(0.0F, 0.0F, -1.0F, degrees);
   }

}
