package com.groid.cinematics.added.devourer.world;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public class DevourerWorldData
extends SavedData {
    private static final String NAME = "dog_world_data";
    private static final String KEY_FIRST_KILL = "WitnessedFirstDragonKill";
    private static final String KEY_DEVOURER_SLAIN = "SlainDevourerBefore";
    private boolean witnessedFirstDragonKill = false;
    private boolean slainDevourerBefore = false;

    public static DevourerWorldData get(MinecraftServer server) {
        return (DevourerWorldData)server.overworld().getDataStorage().computeIfAbsent(DevourerWorldData::load, DevourerWorldData::new, NAME);
    }

    private static DevourerWorldData load(CompoundTag tag) {
        DevourerWorldData data = new DevourerWorldData();
        data.witnessedFirstDragonKill = tag.getBoolean(KEY_FIRST_KILL);
        data.slainDevourerBefore = tag.getBoolean(KEY_DEVOURER_SLAIN);
        return data;
    }

    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean(KEY_FIRST_KILL, this.witnessedFirstDragonKill);
        tag.putBoolean(KEY_DEVOURER_SLAIN, this.slainDevourerBefore);
        return tag;
    }

    public boolean hasSlainDevourerBefore() {
        return this.slainDevourerBefore;
    }

    public void recordDevourerSlain() {
        if (!this.slainDevourerBefore) {
            this.slainDevourerBefore = true;
            this.setDirty();
        }
    }

    public void resetDevourerSlain() {
        if (this.slainDevourerBefore) {
            this.slainDevourerBefore = false;
            this.setDirty();
        }
    }

    public boolean witnessFirstDragonKill() {
        if (this.witnessedFirstDragonKill) {
            return false;
        }
        this.witnessedFirstDragonKill = true;
        this.setDirty();
        return true;
    }

    public void resetFirstDragonKill() {
        if (this.witnessedFirstDragonKill) {
            this.witnessedFirstDragonKill = false;
            this.setDirty();
        }
    }
}

