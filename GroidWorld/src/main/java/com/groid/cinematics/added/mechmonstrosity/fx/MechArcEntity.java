package com.groid.cinematics.added.mechmonstrosity.fx;

import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Vector3f;

/** GROID: a bolt of blue lightning from its own position to a point, for a few ticks (the Tesla arcs, the strikes called from the sky). Drawn jagged and flickering by client/fx/MechArcRenderer. */
public class MechArcEntity extends Entity {
    private static final EntityDataAccessor<Vector3f> END = SynchedEntityData.defineId(MechArcEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Float> WIDTH = SynchedEntityData.defineId(MechArcEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(MechArcEntity.class, EntityDataSerializers.INT);

    public MechArcEntity(EntityType<? extends MechArcEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    public static void spawn(ServerLevel level, Vec3 from, Vec3 to, float width, int life) {
        MechArcEntity a = new MechArcEntity(MechmonstrosityModEntities.MECH_ARC.get(), level);
        a.setPos(from);
        a.entityData.set(END, new Vector3f((float) to.x, (float) to.y, (float) to.z));
        a.entityData.set(WIDTH, width);
        a.entityData.set(LIFE, life);
        level.addFreshEntity(a);
    }

    protected void defineSynchedData() {
        this.entityData.define(END, new Vector3f());
        this.entityData.define(WIDTH, 0.3f);
        this.entityData.define(LIFE, 4);
    }

    public Vec3 end() {
        Vector3f e = this.entityData.get(END);
        return new Vec3(e.x(), e.y(), e.z());
    }

    public float width() { return this.entityData.get(WIDTH); }

    public int life() { return this.entityData.get(LIFE); }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount >= life()) this.discard();
    }

    public AABB getBoundingBoxForCulling() {
        return new AABB(position(), end()).inflate(4);
    }

    public boolean shouldRenderAtSqrDistance(double d) { return true; }

    public boolean isPickable() { return false; }

    protected void readAdditionalSaveData(CompoundTag tag) {}

    protected void addAdditionalSaveData(CompoundTag tag) {}

    public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }
}
