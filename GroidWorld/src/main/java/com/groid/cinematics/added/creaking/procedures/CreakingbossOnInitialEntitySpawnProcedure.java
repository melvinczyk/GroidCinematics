package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.network.TheCreakingForestModVariables;
import net.minecraft.world.level.LevelAccessor;

public class CreakingbossOnInitialEntitySpawnProcedure {
   public static void execute(LevelAccessor world) {
      TheCreakingForestModVariables.MapVariables.get(world).Creaking_Spawned = true;
      TheCreakingForestModVariables.MapVariables.get(world).syncData(world);
   }
}
