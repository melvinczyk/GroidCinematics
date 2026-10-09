package com.groid.cinematics.lore.helvar.army;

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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

/**
 * What the host's workings look like, drawn with sprites out of other mods' own art (Block Factory's Bosses' souls and danger zone, the
 * game's soul fire; see client/SoulFxRenderer), never with particles. One small invisible entity, so every client that tracks it sees it:
 * <ul>
 * <li>{@link #STREAM}: souls flowing from one entity to another (a grab's drain, a thread, the knights' draw);</li>
 * <li>{@link #DECAL}: a danger zone drawn on the ground that closes in until it lands (what will be struck);</li>
 * <li>{@link #FLAME}: soul fire standing on the ground.</li>
 * </ul>
 */
public class SoulFx extends Entity implements HostEntities.Ephemeral {
    public static final int STREAM = 0, DECAL = 1, FLAME = 2;
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(SoulFx.class, EntityDataSerializers.INT),
            FROM = SynchedEntityData.defineId(SoulFx.class, EntityDataSerializers.INT), TO = SynchedEntityData.defineId(SoulFx.class, EntityDataSerializers.INT),
            LIFE = SynchedEntityData.defineId(SoulFx.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(SoulFx.class, EntityDataSerializers.FLOAT);
    private int ttl = 40;

    public SoulFx(EntityType<?> type, Level level) {
        super(type, level);
        noCulling = true;
        noPhysics = true;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(KIND, STREAM);
        entityData.define(FROM, -1);
        entityData.define(TO, -1);
        entityData.define(LIFE, 40);
        entityData.define(RADIUS, 2F);
    }

    public int kind() {
        return entityData.get(KIND);
    }

    public int from() {
        return entityData.get(FROM);
    }

    public int to() {
        return entityData.get(TO);
    }

    public int life() {
        return entityData.get(LIFE);
    }

    public float radius() {
        return entityData.get(RADIUS);
    }

    /** 0..1 how far through its life. */
    public float progress(float partial) {
        return Math.min(1F, (tickCount + partial) / Math.max(1, life()));
    }

    private static SoulFx make(ServerLevel level, int kind, Vec3 at, int ticks, float radius) {
        SoulFx e = new SoulFx(HostEntities.SOUL_FX.get(), level);
        e.entityData.set(KIND, kind);
        e.entityData.set(LIFE, ticks);
        e.entityData.set(RADIUS, radius);
        e.ttl = ticks;
        e.setPos(at);
        level.addFreshEntity(e);
        return e;
    }

    /** Souls flowing from {@code from} to {@code to} for {@code ticks}. */
    public static SoulFx stream(ServerLevel level, Entity from, Entity to, int ticks) {
        SoulFx e = make(level, STREAM, from.position(), ticks, 0);
        e.entityData.set(FROM, from.getId());
        e.entityData.set(TO, to.getId());
        return e;
    }

    /** A danger zone of {@code radius} on the ground at {@code at}, closing in over {@code ticks}. */
    public static SoulFx decal(ServerLevel level, Vec3 at, float radius, int ticks) {
        return make(level, DECAL, at, ticks, radius);
    }

    /** Soul fire standing over {@code radius} for {@code ticks}. */
    public static SoulFx flame(ServerLevel level, Vec3 at, float radius, int ticks) {
        return make(level, FLAME, at, ticks, radius);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (--ttl <= 0) {
            discard();
            return;
        }
        if (kind() == STREAM) {
            Entity a = level().getEntity(from()), b = level().getEntity(to());
            if (a == null || b == null || !a.isAlive() || !b.isAlive()) {
                discard();
                return;
            }
            setPos(a.position().add(b.position()).scale(0.5));
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {}

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
