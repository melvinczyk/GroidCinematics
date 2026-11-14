/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.network.NetworkHooks
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.FarViewRules;
import com.groid.cinematics.added.exomech.GeneratedMod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public final class GeometryEffectEntity
extends Entity {
    public static final int PORTAL = 8;
    public static final int SEGMENT_RUPTURE = 9;
    public static final int DEFEAT_NOVA = 10;
    public static final int CYCLONE_WAKE = 11;
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(GeometryEffectEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(GeometryEffectEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(GeometryEffectEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TINT = SynchedEntityData.defineId(GeometryEffectEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(GeometryEffectEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);

    public GeometryEffectEntity(EntityType<? extends GeometryEffectEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    protected void defineSynchedData() {
        this.entityData.define(KIND, 0);
        this.entityData.define(LIFE, 20);
        this.entityData.define(AGE, 0);
        this.entityData.define(TINT, 0);
        this.entityData.define(SIZE, Float.valueOf(1.0f));
    }

    public static void spawn(Level level, Vec3 pos, int kind, int life, float yaw, float size, int tint) {
        if (level.isClientSide) {
            return;
        }
        GeometryEffectEntity e = (GeometryEffectEntity)((EntityType)GeneratedMod.EFFECT.get()).create(level);
        if (e == null) {
            return;
        }
        e.entityData.set(KIND, kind);
        e.entityData.set(LIFE, life);
        e.entityData.set(SIZE, Float.valueOf(kind == 1 || kind == 2 || kind == 4 || kind == 5 ? size * 1.65f : size));
        e.entityData.set(TINT, tint);
        e.moveTo(pos.x, pos.y, pos.z, yaw, 0.0f);
        level.addFreshEntity((Entity)e);
    }

    public int kind() {
        return (Integer)this.entityData.get(KIND);
    }

    public int life() {
        return (Integer)this.entityData.get(LIFE);
    }

    public int age() {
        return (Integer)this.entityData.get(AGE);
    }

    public float size() {
        return ((Float)this.entityData.get(SIZE)).floatValue();
    }

    public int tint() {
        return (Integer)this.entityData.get(TINT);
    }

    public void tick() {
        super.tick();
        this.entityData.set(AGE, (this.age() + 1));
        if (!this.level().isClientSide && this.age() >= this.life()) {
            this.discard();
        }
    }

    public boolean shouldRenderAtSqrDistance(double d) {
        return FarViewRules.inRange(d);
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }
}

