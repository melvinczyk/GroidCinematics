package com.groid.cinematics.added.mebahel.draugr.util;

import com.groid.cinematics.added.mebahel.draugr.entity.projectile.FireboltEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.FrostSpikeEntity;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.FrostbiteProjectileEntity;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.sounds.SoundSource;

public class ProjectileUtil {
   public void shootFrostBiteProjectile(LivingEntity target, LivingEntity actor, float frostBiteDamage, Vec3 leftHandOffset) {
      double speed = 1.5D;
      Level world = actor.level();
      FrostbiteProjectileEntity projectile = new FrostbiteProjectileEntity(world, actor, frostBiteDamage);
      Vec3 leftHandPosition = actor.position().add(leftHandOffset.yRot(-actor.getYRot() * ((float)Math.PI / 180F))).add(0.0D, (double)actor.getBbHeight() / 1.6D, 0.0D);
      Vec3 targetPosition = target.getEyePosition();
      Vec3 direction = targetPosition.subtract(leftHandPosition).normalize();
      projectile.shoot(direction.x * speed, direction.y * speed, direction.z * speed, (float)speed, 0.0F);
      projectile.setPos(leftHandPosition.x, leftHandPosition.y, leftHandPosition.z);
      world.addFreshEntity(projectile);
   }

   public void shootProjectile(LivingEntity target, LivingEntity actor, float iceSpikeDamage, Vec3 leftHandOffset) {
      double distanceToTarget = (double)actor.distanceTo(target);
      double speed = distanceToTarget > 12.0D ? 1.1D : 0.85D;
      Level world = actor.level();
      FrostSpikeEntity projectile = new FrostSpikeEntity(world, actor, iceSpikeDamage);
      Vec3 leftHandPosition = actor.position().add(leftHandOffset.yRot(-actor.getYRot() * ((float)Math.PI / 180F))).add(0.0D, (double)actor.getBbHeight() / 1.6D, 0.0D);
      Vec3 targetPosition = target.getEyePosition();
      Vec3 direction = targetPosition.subtract(leftHandPosition).normalize();
      projectile.shoot(direction.x * speed, direction.y * speed, direction.z * speed, (float)speed, 0.0F);
      projectile.setPos(leftHandPosition.x, leftHandPosition.y, leftHandPosition.z);
      world.addFreshEntity(projectile);
   }

   public void shootFirebolt(LivingEntity target, LivingEntity actor, float projectileDamage) {
      double distanceToTarget = (double)actor.distanceTo(target);
      double speed = distanceToTarget > 12.0D ? 1.05D : 0.85D;
      Level world = actor.level();
      FireboltEntity projectile = new FireboltEntity(world, actor, projectileDamage);
      Vec3 eye = actor.getEyePosition();
      Vec3 look = actor.getViewVector(1.0F);
      Vec3 spawn = eye.add(look.scale(0.35D));
      Vec3 dir = target.getEyePosition().subtract(spawn).normalize();
      projectile.setPos(spawn.x, spawn.y, spawn.z);
      projectile.shoot(dir.x, dir.y, dir.z, (float)speed, 0.0F);
      world.addFreshEntity(projectile);
   }

   public void staffIceSpike(Level world, LivingEntity actor, InteractionHand hand, float iceSpikeDamage) {
      FrostSpikeEntity iceSpikeEntity = new FrostSpikeEntity(world, actor, iceSpikeDamage);
      Vec3 direction = actor.getViewVector(1.0F);
      boolean isRightHand = hand == InteractionHand.MAIN_HAND;
      Vec3 upVector = new Vec3(0.0D, 1.0D, 0.0D);
      Vec3 sideOffsetVec = upVector.cross(direction).normalize().scale(isRightHand ? -0.5D : 0.5D);
      double offsetY = actor.getEyeY() - 0.6D;
      double forwardOffset = 0.6D;
      Vec3 frontOffset = direction.scale(forwardOffset);
      Vec3 handPosition = actor.position().add(sideOffsetVec).add(frontOffset).add(0.0D, offsetY - actor.getY(), 0.0D);
      iceSpikeEntity.setPos(handPosition.x, handPosition.y + 0.5D, handPosition.z);
      Vec3 sideVelocityOffset = upVector.cross(direction).normalize().scale(isRightHand ? 0.03D : -0.03D);
      direction = direction.add(sideVelocityOffset).normalize();
      iceSpikeEntity.shoot(direction.x, direction.y, direction.z, 1.0F, 0.0F);
      world.playSound((Player)null, handPosition.x, handPosition.y, handPosition.z, ModSounds.DRAUGR_ICE_SPIKE, SoundSource.NEUTRAL, 0.8F, 1.0F);
      world.addFreshEntity(iceSpikeEntity);
   }

   public void scrollFrostbite(Level world, LivingEntity actor, InteractionHand hand, float iceSpikeDamage) {
      FrostbiteProjectileEntity frostbiteEntity = new FrostbiteProjectileEntity(world, actor, iceSpikeDamage);
      Vec3 direction = actor.getViewVector(1.0F);
      boolean isRightHand = hand == InteractionHand.MAIN_HAND;
      Vec3 upVector = new Vec3(0.0D, 1.0D, 0.0D);
      Vec3 sideOffsetVec = upVector.cross(direction).normalize().scale(isRightHand ? -0.85D : 0.85D);
      double offsetY = actor.getEyeY() - 0.6D;
      double forwardOffset = 0.05D;
      Vec3 frontOffset = direction.scale(forwardOffset);
      Vec3 handPosition = actor.position().add(sideOffsetVec).add(frontOffset).add(0.0D, offsetY - actor.getY(), 0.0D);
      frostbiteEntity.setPos(handPosition.x, handPosition.y + 1.0D, handPosition.z);
      Vec3 sideVelocityOffset = upVector.cross(direction).normalize().scale(isRightHand ? 0.05D : -0.05D);
      direction = direction.add(sideVelocityOffset).normalize();
      frostbiteEntity.shoot(direction.x, direction.y, direction.z, 1.0F, 0.0F);
      world.addFreshEntity(frostbiteEntity);
   }

   public void shootTrapIceSpike(Level world, LivingEntity target, Vec3 spawnPos, float iceSpikeDamage) {
      double distanceToTarget = Math.sqrt(target.distanceToSqr(spawnPos));
      double speed = distanceToTarget > 12.0D ? 1.1D : 0.85D;
      FrostSpikeEntity projectile = new FrostSpikeEntity(world, iceSpikeDamage);
      Vec3 targetPosition = target.getEyePosition();
      Vec3 direction = targetPosition.subtract(spawnPos).normalize();
      projectile.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
      projectile.shoot(direction.x * speed, direction.y * speed, direction.z * speed, (float)speed, 0.0F);
      world.addFreshEntity(projectile);
   }

   public void shootTrapFrostbite(Level world, LivingEntity target, Vec3 spawnPos, float frostBiteDamage) {
      double speed = 1.8D;
      FrostbiteProjectileEntity projectile = new FrostbiteProjectileEntity(world, frostBiteDamage);
      Vec3 targetPosition = target.getEyePosition();
      Vec3 direction = targetPosition.subtract(spawnPos).normalize();
      projectile.setPos(spawnPos.x, spawnPos.y + 0.35D, spawnPos.z);
      projectile.shoot(direction.x * speed, direction.y * speed, direction.z * speed, (float)speed, 0.0F);
      world.addFreshEntity(projectile);
   }

   public void shootTrapFirebolt(Level world, LivingEntity target, Vec3 spawnPos, float projectileDamage) {
      double distanceToTarget = Math.sqrt(target.distanceToSqr(spawnPos));
      double speed = distanceToTarget > 12.0D ? 1.25D : 1.05D;
      FireboltEntity projectile = new FireboltEntity(world, projectileDamage);
      Vec3 dir = target.getEyePosition().subtract(spawnPos).normalize();
      projectile.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
      projectile.shoot(dir.x, dir.y, dir.z, (float)speed, 0.0F);
      world.addFreshEntity(projectile);
   }
}
