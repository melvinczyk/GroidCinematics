package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.network.TheCreakingForestModVariables;
import net.minecraft.world.level.LevelAccessor;

public class HalucinationEffectExpiresProcedure {
   public static void execute(LevelAccessor world) {
      TheCreakingForestModVariables.MapVariables.get(world).camera_roll = 0.0D;
      TheCreakingForestModVariables.MapVariables.get(world).syncData(world);
   }
}
