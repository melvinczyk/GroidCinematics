package com.groid.cinematics.compat.legendary.host;

import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.CollapsedKingdom.ResurrectedKnight.ResurrectedKnightEntity;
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

/** The Charred Revenant: a Resurrected Knight of the Builders, burned black in Helvar's service (see {@link Charred}); its draw drags you in ({@link SoulDraw}). */
public class CharredRevenant extends ResurrectedKnightEntity {
    private static final EntityDataAccessor<Boolean> DRAWING = SynchedEntityData.defineId(CharredRevenant.class, EntityDataSerializers.BOOLEAN);
    /** Client: the pose it takes while it draws. */
    public final AnimationState drawPose = new AnimationState();
    private final SoulDraw draw = new SoulDraw(this, true, 11F, on -> entityData.set(DRAWING, on), () -> getAttackState() == 0);

    public CharredRevenant(EntityType<? extends ResurrectedKnightEntity> type, Level level) {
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
