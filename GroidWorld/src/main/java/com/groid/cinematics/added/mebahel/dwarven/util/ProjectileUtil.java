package com.groid.cinematics.added.mebahel.dwarven.util;

import com.groid.cinematics.added.mebahel.dwarven.entity.projectile.SteamProjectileEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ProjectileUtil {
   public void shootSteamProjectile(Level world, LivingEntity actor, Vec3 shootDirection, float damage) {
      double speed = 1.5D;
      SteamProjectileEntity projectile = new SteamProjectileEntity(world, actor, damage);
      Vec3 nozzleOffset = new Vec3(0.3D, 0.3D, -0.6D);
      Vec3 origin = actor.position().add(nozzleOffset.yRot(-actor.getYRot() * ((float)Math.PI / 180F))).add(0.0D, (double)(actor.getBbHeight() - 0.95F), 0.0D);
      projectile.setDeltaMovement(shootDirection.normalize().scale(speed));
      projectile.setPos(origin.x, origin.y, origin.z);
      world.addFreshEntity(projectile);
   }
}
