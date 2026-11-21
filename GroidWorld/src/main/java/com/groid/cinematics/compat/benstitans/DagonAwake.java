package com.groid.cinematics.compat.benstitans;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** The world remembers that a Tremorzilla has fallen and the Drowned Father (Dagonzilla) has woken. No Ben's Titans classes here. */
public final class DagonAwake extends SavedData {
    private static final String KEY = "groid_dagon_awake";
    private boolean awake;

    private static DagonAwake get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(DagonAwake::load, DagonAwake::new, KEY);
    }

    private static DagonAwake load(CompoundTag tag) {
        DagonAwake d = new DagonAwake();
        d.awake = tag.getBoolean("awake");
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("awake", awake);
        return tag;
    }

    public static boolean isAwake(ServerLevel level) {
        return get(level).awake;
    }

    public static void set(ServerLevel level, boolean on) {
        DagonAwake d = get(level);
        d.awake = on;
        d.setDirty();
    }
}
