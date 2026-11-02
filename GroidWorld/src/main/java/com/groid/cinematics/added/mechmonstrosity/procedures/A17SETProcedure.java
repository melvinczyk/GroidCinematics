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

public class A17SETProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (entity.isAlive()) {
            if (entity instanceof Mob) {
               Mob _entity = (Mob)entity;
               _entity.getNavigation().stop();
            }

            MechmonstrosityMod.queueServerWork(1, () -> {
               MBLOOKProcedure.execute(world, entity);
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(17.0);
            });
            MechmonstrosityMod.queueServerWork(5, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(17.0);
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
            MechmonstrosityMod.queueServerWork(14, () -> {
               entity.setDeltaMovement(new Vec3(entity.getLookAngle().x * (entity.getPersistentData().getDouble("MODEJUMPNUM") / 4.0), 0.7, entity.getLookAngle().z * (entity.getPersistentData().getDouble("MODEJUMPNUM") / 4.0)));
            });
            MechmonstrosityMod.queueServerWork(15, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a07fire")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                  } else {
                     _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a07fire")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                  }
               }

               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a07fire02")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                  } else {
                     _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a07fire02")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                  }
               }

            });
            MechmonstrosityMod.queueServerWork(20, () -> {
               entity.setDeltaMovement(new Vec3(entity.getDeltaMovement().x(), entity.getDeltaMovement().y() - 2.0, entity.getDeltaMovement().z()));
            });
            MechmonstrosityMod.queueServerWork(28, () -> {
               if (entity.onGround() && world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_walk")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                  } else {
                     _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_walk")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                  }
               }

            });
            MechmonstrosityMod.queueServerWork(30, () -> {
               MBLOOKProcedure.execute(world, entity);
            });
            MechmonstrosityMod.queueServerWork(36, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).setBaseValue(0.0);
               entity.getPersistentData().putDouble("MBTICK", 0.0);
            });
         }

      }
   }
}
