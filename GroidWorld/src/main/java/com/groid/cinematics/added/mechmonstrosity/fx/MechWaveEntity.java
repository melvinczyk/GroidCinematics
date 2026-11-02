package com.groid.cinematics.added.mechmonstrosity.fx;

import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/** GROID: a ring of blue energy on the ground that grows to a radius over a few ticks (the EMP, a strike's blast) or shrinks onto a point (a warning). Drawn by client/fx/MechWaveRenderer. */
public class MechWaveEntity extends Entity {
    private static final EntityDataAccessor<Float> MAXR = SynchedEntityData.defineId(MechWaveEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(MechWaveEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> SHRINK = SynchedEntityData.defineId(MechWaveEntity.class, EntityDataSerializers.BOOLEAN);

    public MechWaveEntity(EntityType<? extends MechWaveEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public static void spawn(ServerLevel level, Vec3 at, float radius, int life, boolean shrink) {
        MechWaveEntity w = new MechWaveEntity(MechmonstrosityModEntities.MECH_WAVE.get(), level);
        w.setPos(at);
        w.entityData.set(MAXR, radius);
        w.entityData.set(LIFE, life);
        w.entityData.set(SHRINK, shrink);
        level.addFreshEntity(w);
    }

    protected void defineSynchedData() {
        this.entityData.define(MAXR, 8.0f);
        this.entityData.define(LIFE, 20);
        this.entityData.define(SHRINK, false);
    }

    public float maxRadius() { return this.entityData.get(MAXR); }

    public int life() { return this.entityData.get(LIFE); }

    public boolean shrinks() { return this.entityData.get(SHRINK); }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount >= life() + 3) this.discard();
    }

    public AABB getBoundingBoxForCulling() {
        double r = maxRadius() + 2;
        return new AABB(getX() - r, getY() - 1, getZ() - r, getX() + r, getY() + 4, getZ() + r);
    }

    public boolean shouldRenderAtSqrDistance(double d) { return true; }

    public boolean isPickable() { return false; }

    protected void readAdditionalSaveData(CompoundTag tag) {}

    protected void addAdditionalSaveData(CompoundTag tag) {}

    public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
