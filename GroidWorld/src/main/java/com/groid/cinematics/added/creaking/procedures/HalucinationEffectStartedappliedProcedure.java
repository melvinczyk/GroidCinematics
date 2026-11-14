package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.network.TheCreakingForestModVariables;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class HalucinationEffectStartedappliedProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         TheCreakingForestModVariables.MapVariables.get(world).camera_roll = 0.0D;
         TheCreakingForestModVariables.MapVariables.get(world).syncData(world);
         double _setval0 = 0.0D;
         entity.getCapability(TheCreakingForestModVariables.PLAYER_VARIABLES_CAPABILITY, (Direction)null).ifPresent((capability) -> {
            capability.roll_ader = _setval0;
            capability.syncPlayerVariables(entity);
         });
         double _setval1 = 70.0D;
         entity.getCapability(TheCreakingForestModVariables.PLAYER_VARIABLES_CAPABILITY, (Direction)null).ifPresent((capability) -> {
            capability.fov = _setval1;
            capability.syncPlayerVariables(entity);
         });
         double _setval2 = 0.0D;
         entity.getCapability(TheCreakingForestModVariables.PLAYER_VARIABLES_CAPABILITY, (Direction)null).ifPresent((capability) -> {
            capability.fov_adder = _setval2;
            capability.syncPlayerVariables(entity);
         });
      }
   }
}
