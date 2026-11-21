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

public class A04SETProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (entity.isAlive()) {
            if (entity instanceof Mob) {
               Mob _entity = (Mob)entity;
               _entity.getNavigation().stop();
            }

            MechmonstrosityMod.queueServerWork(1, () -> {
               MBLOOKProcedure.execute(world, entity);
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(4.0);
            });
            MechmonstrosityMod.queueServerWork(5, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(4.0);
            });
            MechmonstrosityMod.queueServerWork(6, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a12fire")), SoundSource.NEUTRAL, 4.0F, 1.0F);
                  } else {
                     _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a12fire")), SoundSource.NEUTRAL, 4.0F, 1.0F, false);
                  }
               }

            });
            MechmonstrosityMod.queueServerWork(8, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(0.0);
            });
            MechmonstrosityMod.queueServerWork(12, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(0.0);
            });
            MechmonstrosityMod.queueServerWork(17, () -> {
               MBLOOKProcedure.execute(world, entity);
            });
            MechmonstrosityMod.queueServerWork(29, () -> {
               A04Procedure.execute(world, entity);
            });
            MechmonstrosityMod.queueServerWork(29, () -> {
               if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).getBaseValue() != 1.0) {
                  ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).setBaseValue(3.0);
               }

            });
            MechmonstrosityMod.queueServerWork(30, () -> {
               if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).getBaseValue() == 1.0) {
                  MechmonstrosityMod.queueServerWork(10, () -> {
                     A024Procedure.execute(world, entity);
                  });
                  MechmonstrosityMod.queueServerWork(20, () -> {
                     A024Procedure.execute(world, entity);
                  });
                  MechmonstrosityMod.queueServerWork(30, () -> {
                     A043Procedure.execute(world, entity);
                  });
                  MechmonstrosityMod.queueServerWork(45, () -> {
                     MBLOOKProcedure.execute(world, entity);
                  });
                  MechmonstrosityMod.queueServerWork(55, () -> {
                     ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).setBaseValue(0.0);
                     entity.getPersistentData().putDouble("MBTICK", 0.0);
                  });
               } else if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).getBaseValue() == 3.0) {
                  MechmonstrosityMod.queueServerWork(10, () -> {
                     ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).setBaseValue(2.0);
                  });
                  MechmonstrosityMod.queueServerWork(22, () -> {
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
