package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.CkBoot;
import com.groid.cinematics.added.creaking.entity.CreakingBossfightEntity;
import com.groid.cinematics.added.creaking.CkEntities;
import com.groid.cinematics.added.creaking.network.TheCreakingForestModVariables;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class CreakingBossfightOnInitialEntitySpawnProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         boolean var10000;
         label32: {
            if (entity instanceof CreakingBossfightEntity) {
               CreakingBossfightEntity _datEntL0 = (CreakingBossfightEntity)entity;
               if (_datEntL0.getEntityData().get(CreakingBossfightEntity.DATA_Death)) {
                  var10000 = true;
                  break label32;
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            if (entity instanceof CreakingBossfightEntity) {
               CreakingBossfightEntity _datEntSetL = (CreakingBossfightEntity)entity;
               _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Spawning, true);
            }

            if (world instanceof Level) {
               Level _pm1 = (Level)world;
               if (!_pm1.isClientSide()) {
                  _pm1.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_spawn")), SoundSource.NEUTRAL, 1.0F, 1.0F);
               } else {
                  _pm1.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_spawn")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
               }
            }

            CkBoot.queueServerWork(124, () -> {
               if (entity instanceof CreakingBossfightEntity _datEntSetL) {
                  _datEntSetL.getEntityData().set(CreakingBossfightEntity.DATA_Spawning, false);
               }

               TheCreakingForestModVariables.MapVariables.get(world).Boss_Fight = true;
               TheCreakingForestModVariables.MapVariables.get(world).syncData(world);
               if (world instanceof ServerLevel _pm1) {
                  Entity entityToSpawn = ((EntityType)CkEntities.BOSS_HITENTITY.get()).spawn(_pm1, BlockPos.containing(entity.getX(), entity.getY() + 3.5D, entity.getZ()), MobSpawnType.MOB_SUMMONED);
                  if (entityToSpawn != null) {
                  }
               }

            });
            TheCreakingForestModVariables.MapVariables.get(world).boss_damage = 500.0D;
            TheCreakingForestModVariables.MapVariables.get(world).syncData(world);
            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.getServer().getCommands().performPrefixedCommand((new CommandSourceStack(CommandSource.NULL, new Vec3(x, y, z), Vec2.ZERO, _level, 4, "", Component.literal(""), _level.getServer(), (Entity)null)).withSuppressedOutput(), "/kill @e[type= groidcinematics:ck_the_cruncher]");
            }
         }

      }
   }
}
