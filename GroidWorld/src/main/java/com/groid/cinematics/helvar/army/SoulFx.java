package com.groid.cinematics.helvar.army;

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
 * Helvar's own fight draws with the rest ({@link #SEAL} and on, drawn by client/HelvarFxDraw): his seal under what is about to land, pillars,
 * waves, a fissure, falling candle-fire, soul blades, a lance, the nova, the candles' chains, his stolen souls, his ward, the maw of "Hold
 * still.", the rift he sinks into, bursts, and the dead climbing out. {@code radius}, {@code param} and {@code aim} (a yaw) mean what each
 * kind says.
 */
public class SoulFx extends Entity implements HostEntities.Ephemeral {
    public static final int STREAM = 0, DECAL = 1, FLAME = 2;
    public static final int SEAL = 3, PILLAR = 4, WAVE = 5, FISSURE = 6, METEOR = 7, BLADE = 8, LANCE = 9, NOVA = 10, CHAIN = 11, ORBIT = 12,
            WARD = 13, VORTEX = 14, RIFT = 15, BURST = 16, RISE = 17;
    /** How long his lance's line is shown before it strikes through (a {@link #LANCE}'s {@code radius}: its wind, ticks). */
    public static final int LANCE_WIND = 12;
    /** For what lasts until it is taken away. */
    public static final int FOREVER = 20 * 60 * 60;
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(SoulFx.class, EntityDataSerializers.INT),
            FROM = SynchedEntityData.defineId(SoulFx.class, EntityDataSerializers.INT), TO = SynchedEntityData.defineId(SoulFx.class, EntityDataSerializers.INT),
            LIFE = SynchedEntityData.defineId(SoulFx.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(SoulFx.class, EntityDataSerializers.FLOAT),
            PARAM = SynchedEntityData.defineId(SoulFx.class, EntityDataSerializers.FLOAT), AIM = SynchedEntityData.defineId(SoulFx.class, EntityDataSerializers.FLOAT);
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
        entityData.define(PARAM, 0F);
        entityData.define(AIM, 0F);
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

    public float param() {
        return entityData.get(PARAM);
    }

    /** A yaw, degrees. */
    public float aim() {
        return entityData.get(AIM);
    }

    /** Changes what it shows while it lasts (how many souls circle him, how strong his ward). */
    public void setRadius(float r) {
        entityData.set(RADIUS, r);
    }

    public void setParam(float p) {
        entityData.set(PARAM, p);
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

    /** One of Helvar's: {@code kind} at {@code at} for {@code ticks}. */
    public static SoulFx fx(ServerLevel level, int kind, Vec3 at, int ticks, float radius, float param, float aim) {
        SoulFx e = new SoulFx(HostEntities.SOUL_FX.get(), level);
        e.entityData.set(KIND, kind);
        e.entityData.set(LIFE, ticks);
        e.entityData.set(RADIUS, radius);
        e.entityData.set(PARAM, param);
        e.entityData.set(AIM, aim);
        e.ttl = ticks;
        e.setPos(at);
        return e;
    }

    public static SoulFx spawn(ServerLevel level, int kind, Vec3 at, int ticks, float radius, float param, float aim) {
        SoulFx e = fx(level, kind, at, ticks, radius, param, aim);
        level.addFreshEntity(e);
        return e;
    }

    /** One of Helvar's that goes with {@code on} (his souls, his ward, the maw): gone when it is. */
    public static SoulFx follow(ServerLevel level, int kind, Entity on, int ticks, float radius, float param) {
        SoulFx e = fx(level, kind, on.position(), ticks, radius, param, 0);
        e.entityData.set(FROM, on.getId());
        level.addFreshEntity(e);
        return e;
    }

    /** A candle's chain from {@code from} to {@code to}: gone when either is. */
    public static SoulFx chain(ServerLevel level, Entity from, Entity to, int ticks) {
        SoulFx e = fx(level, CHAIN, from.position(), ticks, 0, 0, 0);
        e.entityData.set(FROM, from.getId());
        e.entityData.set(TO, to.getId());
        level.addFreshEntity(e);
        return e;
    }

    /** A soul blade thrown from {@code at} along {@code velocity} (blocks a tick); it flies by itself on every side, and is put out where it strikes. */
    public static SoulFx blade(ServerLevel level, Vec3 at, Vec3 velocity, int ticks) {
        SoulFx e = fx(level, BLADE, at, ticks, 1, 0, 0);
        e.setDeltaMovement(velocity);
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
        // a blade hangs where it was made for its hover ({@code param} ticks), then flies: in step with its hits (HelvarAttacks.fly)
        if (kind() == BLADE && tickCount >= param()) setPos(position().add(getDeltaMovement()));
        if (level().isClientSide()) return;
        if (--ttl <= 0) {
            discard();
            return;
        }
        if (kind() == ORBIT || kind() == WARD || kind() == VORTEX) {
            Entity a = level().getEntity(from());
            if (a == null || !a.isAlive()) {
                discard();
                return;
            }
            setPos(a.position());
        }
        if (kind() == STREAM || kind() == CHAIN) {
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
