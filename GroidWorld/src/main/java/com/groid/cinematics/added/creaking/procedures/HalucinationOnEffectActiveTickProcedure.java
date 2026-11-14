package com.groid.cinematics.added.creaking.procedures;

import java.text.DecimalFormat;
import com.groid.cinematics.added.creaking.CkParticles;
import com.groid.cinematics.added.creaking.network.TheCreakingForestModVariables;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;

public class HalucinationOnEffectActiveTickProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double Random_Voice = 0.0D;
         boolean Sound_Playing = false;
         if (Math.random() < 0.2D && world instanceof ServerLevel) {
            ServerLevel _level = (ServerLevel)world;
            ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CkParticles.EYE.get(), x + (double)Mth.nextInt(RandomSource.create(), -6, 6), y + (double)Mth.nextInt(RandomSource.create(), -2, 2), z + (double)Mth.nextInt(RandomSource.create(), -6, 6), 1, 0.1D, 0.1D, 0.1D, 0.0D);
         }

         double _setval = Mth.nextDouble(RandomSource.create(), 0.1D, 1.0D);
         entity.getCapability(TheCreakingForestModVariables.PLAYER_VARIABLES_CAPABILITY, (Direction)null).ifPresent((capability) -> {
            capability.roll_ader = _setval;
            capability.syncPlayerVariables(entity);
         });
         if (entity instanceof LivingEntity) {
            LivingEntity _pm1 = (LivingEntity)entity;
            if (!_pm1.level().isClientSide()) {
               _pm1.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 120, 2, false, false));
            }
         }

         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 1, false, false));
            }
         }

         if (!Sound_Playing) {
            Sound_Playing = true;
         }

         if (Sound_Playing) {
            entity.getPersistentData().putDouble("Plaing_noise", entity.getPersistentData().getDouble("Plaing_noise") + 1.0D);
            if (entity.getPersistentData().getDouble("Plaing_noise") == 1.0D && !entity.level().isClientSide() && entity.getServer() != null) {
               entity.getServer().getCommands().performPrefixedCommand(new CommandSourceStack(CommandSource.NULL, entity.position(), entity.getRotationVector(), entity.level() instanceof ServerLevel ? (ServerLevel)entity.level() : null, 4, entity.getName().getString(), entity.getDisplayName(), entity.level().getServer(), entity), "/playsound groidcinematics:ck_halucination_noise voice @p");
            }

            if (entity.getPersistentData().getDouble("Plaing_noise") == 110.0D) {
               entity.getPersistentData().putDouble("Plaing_noise", 0.0D);
               Sound_Playing = false;
            }

            if (Math.random() < 0.08D) {
               Random_Voice = (double)Mth.nextInt(RandomSource.create(), 1, 6);
               if (!entity.level().isClientSide() && entity.getServer() != null) {
                  entity.getServer().getCommands().performPrefixedCommand(new CommandSourceStack(CommandSource.NULL, entity.position(), entity.getRotationVector(), entity.level() instanceof ServerLevel ? (ServerLevel)entity.level() : null, 4, entity.getName().getString(), entity.getDisplayName(), entity.level().getServer(), entity), "/playsound groidcinematics:ck_halucination_voice" + (new DecimalFormat("##.##")).format(Random_Voice) + " voice @p");
               }
            }
         }

      }
   }
}
