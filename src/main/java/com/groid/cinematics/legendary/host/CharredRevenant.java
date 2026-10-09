package com.groid.cinematics.legendary.host;

import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.CollapsedKingdom.ResurrectedKnight.ResurrectedKnightEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/** The Charred Revenant: a Resurrected Knight of the Builders, burned black in Helvar's service (see {@link Charred}). */
public class CharredRevenant extends ResurrectedKnightEntity {
    private final long[] nextScorch = {260};

    public CharredRevenant(EntityType<? extends ResurrectedKnightEntity> type, Level level) {
        super((EntityType) type, level);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType how, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData out = super.finalizeSpawn(level, diff, how, data, tag);
        setSleepIfPresent();
        return out;
    }

    private void setSleepIfPresent() {
        try {
            getClass().getMethod("setSleep", boolean.class).invoke(this, false);
        } catch (ReflectiveOperationException ignored) {
            // the Revenant has no sleep of its own in this version
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) Charred.ambient(this);
        else Charred.tick(this, nextScorch);
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        boolean hit = super.doHurtTarget(e);
        if (hit) Charred.brand(e);
        return hit;
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return Charred.allied(other) || super.isAlliedTo(other);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }
}
