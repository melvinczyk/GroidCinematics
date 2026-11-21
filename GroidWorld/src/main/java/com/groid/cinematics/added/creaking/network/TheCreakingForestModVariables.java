package com.groid.cinematics.added.creaking.network;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

/**
 * GROID: by hand, in place of The Creaking Forest's MCreator variables (the ported procedures read and write them by these names). Map and world
 * variables are held per level, in memory only: a memory fight is short and never saved half way. Nothing is synced: the client never read them in what
 * is ported. The player variables (its pale dimension's camera roll, contamination, where you entered from) are never attached to a player here, so
 * {@code getCapability(...).orElse(new PlayerVariables())} reads the defaults and {@code ifPresent} does nothing: the Cruncher fights without them.
 */
public class TheCreakingForestModVariables {
    public static final Capability<PlayerVariables> PLAYER_VARIABLES_CAPABILITY = CapabilityManager.get(new CapabilityToken<>() {});

    private TheCreakingForestModVariables() {}

    public static class MapVariables {
        private static final Map<LevelAccessor, MapVariables> BY_LEVEL = new WeakHashMap<>();
        public double camera_roll = 0.0D;
        public double R = 0.0D;
        public double G = 255.0D;
        public double B = 0.0D;
        public double A = 150.0D;
        public boolean Boss_Fight = false;
        public double boss_damage = 0.0D;
        public boolean Creaking_Spawned = false;
        public boolean Boss_Kiled = false;

        public void syncData(LevelAccessor world) {}

        public static synchronized MapVariables get(LevelAccessor world) {
            return BY_LEVEL.computeIfAbsent(world, w -> new MapVariables());
        }
    }

    public static class WorldVariables {
        private static final Map<LevelAccessor, WorldVariables> BY_LEVEL = new WeakHashMap<>();
        public double Distance = 0.0D;

        public void syncData(LevelAccessor world) {}

        public static synchronized WorldVariables get(LevelAccessor world) {
            return BY_LEVEL.computeIfAbsent(world, w -> new WorldVariables());
        }
    }

    public static class PlayerVariables {
        public boolean Taegeted = false;
        public double roll_ader = 0.0D;
        public double oxygen = 0.0D;
        public boolean Camera = false;
        public double X_P_Location = 0.0D;
        public double Y_P_Location = 0.0D;
        public double Z_P_Location = 0.0D;
        public double cantamination_tick = 0.0D;
        public double contamination_level = 0.0D;
        public double X_enter_location = 0.0D;
        public double Y_enter_location = 0.0D;
        public double Z_enter_location = 0.0D;
        public boolean Dimenzion_position = false;
        public double fov = 70.0D;
        public double fov_adder = 0.0D;

        public void syncPlayerVariables(Entity entity) {}
    }
}
