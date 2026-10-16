package com.groid.cinematics.compat.legendary.host;

import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.CollapsedKingdom.BeheadedKnight.BeheadedKnightEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

/** The Charred Knight: a Beheaded Knight of the Builders, burned black in Helvar's service (see {@link Charred}); it draws souls ({@link SoulDraw}). */
public class CharredKnight extends BeheadedKnightEntity {
    private static final EntityDataAccessor<Boolean> DRAWING = SynchedEntityData.defineId(CharredKnight.class, EntityDataSerializers.BOOLEAN);
    /** Client: the pose it takes while it draws. */
    public final AnimationState drawPose = new AnimationState();
    private final SoulDraw draw = new SoulDraw(this, false, 9.5F, on -> entityData.set(DRAWING, on), () -> getAttackState() == 0);

    public CharredKnight(EntityType<? extends BeheadedKnightEntity> type, Level level) {
        super((EntityType) type, level);
        com.groid.cinematics.helvar.army.SoulBlows.mark(this);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(DRAWING, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (key == DRAWING) {
            if (entityData.get(DRAWING)) drawPose.start(tickCount);
            else drawPose.stop();
        }
    }

    public boolean drawing() {
        return entityData.get(DRAWING);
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
        else draw.tick();
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit) draw.hit(amount);
        return hit;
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
