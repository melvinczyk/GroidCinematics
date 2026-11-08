package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.TornadoEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

public class TornadoOnInitialEntitySpawnProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world instanceof Level) {
            Level _level = (Level)world;
            if (!_level.isClientSide()) {
               _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_wind")), SoundSource.AMBIENT, 4.0F, 0.5F);
            } else {
               _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_wind")), SoundSource.AMBIENT, 4.0F, 0.5F, false);
            }
         }

         if (entity instanceof TornadoEntity) {
            ((TornadoEntity)entity).setAnimation("spawn");
         }

         M3hBoot.queueServerWork(160, () -> {
            if (entity instanceof TornadoEntity) {
               ((TornadoEntity)entity).setAnimation("disappear");
            }

            M3hBoot.queueServerWork(15, () -> {
               if (!entity.level().isClientSide()) {
                  entity.discard();
               }

            });
         });
      }
   }
}
