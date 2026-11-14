package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.network.TheCreakingForestModVariables;
import net.minecraft.world.level.LevelAccessor;

public class CreakingbossEntityDiesProcedure {
   public static void execute(LevelAccessor world) {
      TheCreakingForestModVariables.MapVariables.get(world).Creaking_Spawned = false;
      TheCreakingForestModVariables.MapVariables.get(world).syncData(world);
   }
}
