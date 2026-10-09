package com.groid.cinematics.legendary.host;

import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.CollapsedKingdom.BeheadedKnight.BeheadedKnightEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/** The Charred Knight: a Beheaded Knight of the Builders, burned black in Helvar's service (see {@link Charred}). */
public class CharredKnight extends BeheadedKnightEntity {
    private final long[] nextScorch = {200};

    public CharredKnight(EntityType<? extends BeheadedKnightEntity> type, Level level) {
        super((EntityType) type, level);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType how, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData out = super.finalizeSpawn(level, diff, how, data, tag);
        setSleep(false);
        setRGB(0.25F, 0.85F, 0.95F);
        return out;
    }

    @Override
    public void tick() {
        super.tick();
        if (isSleep()) setSleep(false);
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
