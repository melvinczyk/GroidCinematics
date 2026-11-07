package com.groid.cinematics.added.kotm.fx;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

/**
 * GROID: the base of the KOTM attack kit's entities: a palette, an owner (the beast; its hits are its own), a life in ticks and a few synced floats the
 * renderer reads ({@link #A} to {@link #D}, each kind says what they are). They are never saved: one found on load goes at once.
 */
public abstract class KotmFxEntity extends Entity {
    private static final EntityDataAccessor<Integer> PALETTE = SynchedEntityData.defineId(KotmFxEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(KotmFxEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(KotmFxEntity.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Float> A = SynchedEntityData.defineId(KotmFxEntity.class, EntityDataSerializers.FLOAT);
    protected static final EntityDataAccessor<Float> B = SynchedEntityData.defineId(KotmFxEntity.class, EntityDataSerializers.FLOAT);
    protected static final EntityDataAccessor<Float> C = SynchedEntityData.defineId(KotmFxEntity.class, EntityDataSerializers.FLOAT);
    protected static final EntityDataAccessor<Float> D = SynchedEntityData.defineId(KotmFxEntity.class, EntityDataSerializers.FLOAT);

    protected LivingEntity owner;

    protected KotmFxEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(PALETTE, 0);
        entityData.define(OWNER, -1);
        entityData.define(LIFE, 20);
        entityData.define(A, 0F);
        entityData.define(B, 0F);
        entityData.define(C, 0F);
        entityData.define(D, 0F);
    }

    public FxPalette palette() {
        return FxPalette.of(entityData.get(PALETTE));
    }

    public KotmFxEntity palette(FxPalette p) {
        entityData.set(PALETTE, p.ordinal());
        return this;
    }

    public int life() {
        return entityData.get(LIFE);
    }

    public KotmFxEntity life(int ticks) {
        entityData.set(LIFE, ticks);
        return this;
    }

    public KotmFxEntity owner(LivingEntity o) {
        this.owner = o;
        entityData.set(OWNER, o == null ? -1 : o.getId());
        return this;
    }

    /** The owner on either side (the client finds it by id). */
    public LivingEntity ownerEntity() {
        if (owner != null) return owner;
        Entity e = level().getEntity(entityData.get(OWNER));
        return e instanceof LivingEntity l ? l : null;
    }

    public float a() {
        return entityData.get(A);
    }

    public float b() {
        return entityData.get(B);
    }

    public float c() {
        return entityData.get(C);
    }

    public float d() {
        return entityData.get(D);
    }

    /** 0 at birth to 1 at the end of its life, with the frame's part tick. */
    public float progress(float pt) {
        return Math.min(1F, (tickCount + pt) / Math.max(1, life()));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            if (tickCount > life() || (owner != null && ownerBound() && !owner.isAlive())) {
                discard();
                return;
            }
            serverTick();
        } else {
            clientTick();
        }
    }

    /** Whether it dies with its owner (a beam does; a blast already fired does not). */
    protected boolean ownerBound() {
        return false;
    }

    protected abstract void serverTick();

    protected void clientTick() {}

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 256 * 256;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
