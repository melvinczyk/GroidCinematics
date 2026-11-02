package com.groid.cinematics.added.mechmonstrosity.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class MBWALKProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double rh = 0.0;
         double DX = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         if (entity.isAlive()) {
            if (entity.getPersistentData().getDouble("MBWALK") > 0.0) {
               entity.setDeltaMovement(new Vec3(entity.getLookAngle().x * 0.2, entity.getDeltaMovement().y(), entity.getLookAngle().z * 0.2));
            }

            dis = 2.0;
            DX = entity.getX() + entity.getLookAngle().x * dis;
            DZ = entity.getZ() + entity.getLookAngle().z * dis;
            if (world.getFluidState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * Mth.nextDouble(RandomSource.create(), 0.6, 1.2), DZ)).createLegacyBlock() != Blocks.AIR.defaultBlockState() || world.getBlockState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * Mth.nextDouble(RandomSource.create(), 0.6, 1.2), DZ)).getBlock() != Blocks.AIR) {
               entity.setYRot(entity.getYRot() - 180.0F);
               entity.setXRot(0.0F);
               entity.setYBodyRot(entity.getYRot());
               entity.setYHeadRot(entity.getYRot());
               entity.yRotO = entity.getYRot();
               entity.xRotO = entity.getXRot();
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  _entity.yBodyRotO = _entity.getYRot();
                  _entity.yHeadRotO = _entity.getYRot();
               }
            }

            entity.getPersistentData().putDouble("MBWALK", entity.getPersistentData().getDouble("MBWALK") - 1.0);
         }

      }
   }
}
