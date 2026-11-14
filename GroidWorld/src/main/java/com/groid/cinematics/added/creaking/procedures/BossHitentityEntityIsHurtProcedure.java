package com.groid.cinematics.added.creaking.procedures;

import java.util.Comparator;
import com.groid.cinematics.added.creaking.entity.CreakingBossfightEntity;
import com.groid.cinematics.added.creaking.network.TheCreakingForestModVariables;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class BossHitentityEntityIsHurtProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double sound = 0.0D;
         double before_sound = 0.0D;
         if (!world.getEntitiesOfClass(CreakingBossfightEntity.class, AABB.ofSize(new Vec3(x, y - 2.0D, z), 6.0D, 6.0D, 6.0D), (e) -> true).isEmpty()) {
            Entity var14 = (Entity)world.getEntitiesOfClass(CreakingBossfightEntity.class, AABB.ofSize(new Vec3(x, y - 2.0D, z), 6.0D, 6.0D, 6.0D), (e) -> true).stream().sorted(((new Object() {
               Comparator<Entity> compareDistOf(double _x, double _y, double _z) {
                  return Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_x, _y, _z));
               }
            })).compareDistOf(x, y - 2.0D, z)).findFirst().orElse(null);
            if (var14 instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)var14;
               float var10001;
               if (entity instanceof LivingEntity) {
                  LivingEntity _pm1 = (LivingEntity)entity;
                  var10001 = _pm1.getHealth();
               } else {
                  var10001 = -1.0F;
               }

               _entity.setHealth(var10001);
            }

            TheCreakingForestModVariables.MapVariables var10000 = TheCreakingForestModVariables.MapVariables.get(world);
            double var22;
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var22 = (double)_livEnt.getHealth();
            } else {
               var22 = -1.0D;
            }

            var10000.boss_damage = var22;
            TheCreakingForestModVariables.MapVariables.get(world).syncData(world);
            sound = (double)Mth.nextInt(RandomSource.create(), 1, 5);
            if (before_sound != sound) {
               sound = (double)Mth.nextInt(RandomSource.create(), 1, 5);
            }

            if (sound == 1.0D && world instanceof Level) {
               Level _pm2 = (Level)world;
               if (!_pm2.isClientSide()) {
                  _pm2.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_hit1")), SoundSource.NEUTRAL, 1.0F, 1.0F);
               } else {
                  _pm2.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_hit1")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
               }
            }

            if (sound == 2.0D && world instanceof Level) {
               Level _pm3 = (Level)world;
               if (!_pm3.isClientSide()) {
                  _pm3.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_hit2")), SoundSource.NEUTRAL, 1.0F, 1.0F);
               } else {
                  _pm3.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_hit2")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
               }
            }

            if (sound == 3.0D && world instanceof Level) {
               Level _pm4 = (Level)world;
               if (!_pm4.isClientSide()) {
                  _pm4.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_hit3")), SoundSource.NEUTRAL, 1.0F, 1.0F);
               } else {
                  _pm4.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_hit3")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
               }
            }

            if (sound == 4.0D && world instanceof Level) {
               Level _pm5 = (Level)world;
               if (!_pm5.isClientSide()) {
                  _pm5.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_hit4")), SoundSource.NEUTRAL, 1.0F, 1.0F);
               } else {
                  _pm5.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_hit4")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
               }
            }

            if (sound == 5.0D && world instanceof Level) {
               Level _level = (Level)world;
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_hit5")), SoundSource.NEUTRAL, 1.0F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:ck_creaking_boss_hit5")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
               }
            }
         }

      }
   }
}
