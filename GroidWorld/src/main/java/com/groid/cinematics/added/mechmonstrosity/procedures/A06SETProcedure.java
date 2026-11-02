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
import net.minecraftforge.registries.ForgeRegistries;

public class A06SETProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (entity.isAlive()) {
            if (entity instanceof Mob) {
               Mob _entity = (Mob)entity;
               _entity.getNavigation().stop();
            }

            MechmonstrosityMod.queueServerWork(1, () -> {
               MBLOOKProcedure.execute(world, entity);
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(6.0);
            });
            MechmonstrosityMod.queueServerWork(5, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(6.0);
            });
            MechmonstrosityMod.queueServerWork(6, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a12fire")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                  } else {
                     _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a12fire")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                  }
               }

            });
            MechmonstrosityMod.queueServerWork(8, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(0.0);
            });
            MechmonstrosityMod.queueServerWork(12, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(0.0);
            });
            MechmonstrosityMod.queueServerWork(19, () -> {
               A06Procedure.execute(world, entity);
            });
            MechmonstrosityMod.queueServerWork(20, () -> {
               if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).getBaseValue() == 4.0) {
                  MechmonstrosityMod.queueServerWork(5, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a12fire")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                        } else {
                           _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a12fire")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                        }
                     }

                  });
                  MechmonstrosityMod.queueServerWork(6, () -> {
                     ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).setBaseValue(7.0);
                  });
                  MechmonstrosityMod.queueServerWork(11, () -> {
                     A061Procedure.execute(world, entity);
                  });
                  MechmonstrosityMod.queueServerWork(30, () -> {
                     MBLOOKProcedure.execute(world, entity);
                  });
                  MechmonstrosityMod.queueServerWork(42, () -> {
                     ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).setBaseValue(0.0);
                     entity.getPersistentData().putDouble("MBTICK", 0.0);
                  });
               } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).getBaseValue() == 5.0) {
                  MechmonstrosityMod.queueServerWork(12, () -> {
                     ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).setBaseValue(6.0);
                  });
                  MechmonstrosityMod.queueServerWork(17, () -> {
                     MBLOOKProcedure.execute(world, entity);
                  });
                  MechmonstrosityMod.queueServerWork(32, () -> {
                     ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).setBaseValue(0.0);
                     entity.getPersistentData().putDouble("MBTICK", 0.0);
                  });
               }

            });
         }

      }
   }
}
