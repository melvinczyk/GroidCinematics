package com.groid.cinematics.memory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/**
 * The Memory Hall's portal: Tempad's Timedoor (CodexAdrian, the pack's own jar; its open and close squash, its lit edges and the blur and refraction of the
 * world behind it, ported in {@code client/PortalFx}). Nothing but the picture: a gate in the hall holds the one who laid the orb and sends them through when they
 * step into it ({@link Hall}). {@code color} is the orb's colour; {@code closing} is the age at which it began to close (-1: open).
 */
public final class MemoryPortal extends Entity {
    public static final int ANIMATION = 40;
    public static final float WIDTH = 5.0F, HEIGHT = 7.2F, DEPTH = 0.8F;   // a gateway; opens over two seconds
    private static final EntityDataAccessor<Integer> CLOSING = SynchedEntityData.defineId(MemoryPortal.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(MemoryPortal.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(MemoryPortal.class, EntityDataSerializers.FLOAT);

    public MemoryPortal(EntityType<? extends MemoryPortal> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(CLOSING, -1);
        entityData.define(SCALE, 1F);
        entityData.define(COLOR, 0xFF6F00);                                            // Tempad's own orange
    }

    public int closingTime() {
        return entityData.get(CLOSING);
    }

    /** 1 for the Delve's gateway; a boss altar's is smaller. */
    public float scale() {
        return entityData.get(SCALE);
    }

    public void setScale(float k) {
        entityData.set(SCALE, k);
    }

    public int color() {
        return entityData.get(COLOR);
    }

    public void setColor(int rgb) {
        entityData.set(COLOR, rgb);
    }

    public boolean closing() {
        return closingTime() >= 0;
    }

    /** Begins to close; it is gone a moment later. */
    public void close() {
        if (!closing()) entityData.set(CLOSING, tickCount);
    }

    /** Facing south (yaw 0) a player walks in from the south; {@code inside} is true while the player's body is within the doorway. */
    public boolean inside(Entity e) {
        if (tickCount < ANIMATION || closing()) return false;
        double rad = Math.toRadians(getYRot());
        Vec3 d = e.position().subtract(getX(), getY(), getZ());
        double across = d.x * Math.cos(rad) + d.z * Math.sin(rad), along = -d.x * Math.sin(rad) + d.z * Math.cos(rad);   // right and forward of a gate turned by yaw
        return Math.abs(across) < WIDTH * scale() * 0.5 + 0.1 && Math.abs(along) < 1.5 && d.y > -1.8 && d.y < HEIGHT * scale();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && tickCount == 1)
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.groid.cinematics.memory.client.PortalSound.start(this));
        if (!level().isClientSide && closing() && tickCount >= closingTime() + ANIMATION + 2) discard();
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected AABB makeBoundingBox() {
        return new AABB(getX() - 0.2, getY(), getZ() - 0.2, getX() + 0.2, getY() + HEIGHT * scale(), getZ() + 0.2);
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
