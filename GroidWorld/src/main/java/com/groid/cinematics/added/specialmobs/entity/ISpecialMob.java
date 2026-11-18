package com.groid.cinematics.added.specialmobs.entity;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import javax.annotation.Nullable;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;

public interface ISpecialMob<T extends Mob & ISpecialMob<T>> {
   SpecialMobData<T> getSpecialData();

   MobFamily.Species<? extends T> getSpecies();

   int getExperience();

   void setExperience(int var1);

   void setSpecialPathfindingMalus(BlockPathTypes var1, float var2);

   void finalizeSpecialSpawn(ServerLevelAccessor var1, DifficultyInstance var2, @Nullable MobSpawnType var3, @Nullable SpawnGroupData var4);
}
