package com.groid.cinematics.added.mechmonstrosity.procedures;

import com.groid.cinematics.added.mechmonstrosity.MechmonstrosityMod;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModAttributes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class A09SETProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (entity.isAlive()) {
            if (entity instanceof Mob) {
               Mob _entity = (Mob)entity;
               _entity.getNavigation().stop();
            }

            MechmonstrosityMod.queueServerWork(1, () -> {
               MBLOOKProcedure.execute(world, entity);
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(9.0);
            });
            MechmonstrosityMod.queueServerWork(5, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(9.0);
            });
            MechmonstrosityMod.queueServerWork(6, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a09fire")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                  } else {
                     _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a09fire")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                  }
               }

            });
            MechmonstrosityMod.queueServerWork(8, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(0.0);
            });
            MechmonstrosityMod.queueServerWork(12, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(0.0);
            });
            MechmonstrosityMod.queueServerWork(33, () -> {
               entity.setDeltaMovement(new Vec3(entity.getLookAngle().x * 6.5, entity.getDeltaMovement().y() - 1.0, entity.getLookAngle().z * 6.5));
            });
            MechmonstrosityMod.queueServerWork(36, () -> {
               A09Procedure.execute(world, entity);
            });
            MechmonstrosityMod.queueServerWork(46, () -> {
               MBLOOKProcedure.execute(world, entity);
            });
            MechmonstrosityMod.queueServerWork(58, () -> {
               entity.getPersistentData().putDouble("MBTICK", 0.0);
            });
         }

      }
   }
}
