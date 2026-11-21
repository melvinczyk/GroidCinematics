package com.groid.cinematics.compat.azazel;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * What the Divine Chariot's fight looks like on the floor and in the air: gold light, not particles. One small invisible entity (so
 * every client that tracks it sees it), drawn by {@code client/AzazelFxRenderer} with the cutscenes' tools. {@code radius}, {@code param}
 * and {@code aim} (a world angle in radians, atan2(z, x)) mean what each kind says:
 * <ul>
 * <li>{@link #SIGIL}: a danger circle on the floor of {@code radius}, closing until it lands (the spike, the strike, the statue standing).</li>
 * <li>{@link #RUNE}: the same, standing (a fallen statue's sigil: stand in it).</li>
 * <li>{@link #PILLAR}: a column of gold light rising from the floor, {@code param} high, fading.</li>
 * <li>{@link #WAVE}: a shockwave running out across the floor to {@code param}.</li>
 * <li>{@link #FAN} / {@link #FAN_FLASH}: a sector of reach {@code param}, half-angle {@code radius}, towards {@code aim}: the warning, and the cut.</li>
 * <li>{@link #LANE} / {@link #LANE_FLASH}: a lane {@code param} long and {@code radius} wide towards {@code aim}: the warning, and the charge.</li>
 * <li>{@link #CHAIN}: a chain of light from one entity to another.</li>
 * <li>{@link #ORB}: power gathering into an entity from {@code radius} out.</li>
 * <li>{@link #FIRE}: gold fire on the floor of {@code radius}; shown as a warning until tick {@code param}, then burning.</li>
 * <li>{@link #MARK}: a shaft of light standing over an entity (the Gem-Keeper) for as long as it lives.</li>
 * <li>{@link #BIND}: a red chain from an entity (at {@code param} of its height, a wrist or an ankle) to where this stands (his trial holding a player in the air).</li>
 * </ul>
 */
public class AzazelFx extends Entity {
    public static final int SIGIL = 0, RUNE = 1, PILLAR = 2, WAVE = 3, FAN = 4, FAN_FLASH = 5, LANE = 6, LANE_FLASH = 7, CHAIN = 8, ORB = 9, FIRE = 10, MARK = 11, BIND = 12;
    public static final int FOREVER = 20 * 60 * 20;

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, GroidCinematics.MOD_ID);
    public static final RegistryObject<EntityType<AzazelFx>> TYPE = ENTITIES.register("azazel_fx", () -> EntityType.Builder.<AzazelFx>of(AzazelFx::new, MobCategory.MISC)
            .sized(0.1F, 0.1F).noSave().fireImmune().clientTrackingRange(16).updateInterval(2).build("groidcinematics:azazel_fx"));
    /** A player again in gem dust, for his trial ({@link GemCopy}). */
    public static final RegistryObject<EntityType<GemCopy>> GEM_COPY = ENTITIES.register("gem_copy", () -> EntityType.Builder.<GemCopy>of(GemCopy::new, MobCategory.MONSTER)
            .sized(0.6F, 1.8F).noSave().clientTrackingRange(10).build("groidcinematics:gem_copy"));
    /** One of his Mirror Chariots, from the Mask Falls ({@link MirrorChariot}). */
    public static final RegistryObject<EntityType<MirrorChariot>> MIRROR = ENTITIES.register("mirror_chariot", () -> EntityType.Builder.<MirrorChariot>of(MirrorChariot::new, MobCategory.MONSTER)
            .sized(3.0F, 4.5F).noSave().fireImmune().clientTrackingRange(10).build("groidcinematics:mirror_chariot"));

    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(AzazelFx.class, EntityDataSerializers.INT),
            FROM = SynchedEntityData.defineId(AzazelFx.class, EntityDataSerializers.INT), TO = SynchedEntityData.defineId(AzazelFx.class, EntityDataSerializers.INT),
            LIFE = SynchedEntityData.defineId(AzazelFx.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(AzazelFx.class, EntityDataSerializers.FLOAT),
            PARAM = SynchedEntityData.defineId(AzazelFx.class, EntityDataSerializers.FLOAT), AIM = SynchedEntityData.defineId(AzazelFx.class, EntityDataSerializers.FLOAT);
    private int ttl = 40;

    public AzazelFx(EntityType<?> type, Level level) {
        super(type, level);
        noCulling = true;
        noPhysics = true;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(KIND, SIGIL);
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

    public float aim() {
        return entityData.get(AIM);
    }

    /** 0..1 how far through its life. */
    public float progress(float partial) {
        return Math.min(1F, (tickCount + partial) / Math.max(1, life()));
    }

    private static AzazelFx make(ServerLevel level, int kind, Vec3 at, int ticks, float radius, float param, float aim) {
        AzazelFx e = new AzazelFx(TYPE.get(), level);
        e.entityData.set(KIND, kind);
        e.entityData.set(LIFE, ticks);
        e.entityData.set(RADIUS, radius);
        e.entityData.set(PARAM, param);
        e.entityData.set(AIM, aim);
        e.ttl = ticks;
        e.setPos(at);
        return e;
    }

    public static AzazelFx spawn(ServerLevel level, int kind, Vec3 at, int ticks, float radius, float param, float aim) {
        AzazelFx e = make(level, kind, at, ticks, radius, param, aim);
        level.addFreshEntity(e);
        return e;
    }

    /** One that goes with {@code on} (power gathering into him, the shaft over the Keeper): gone when it is. */
    public static AzazelFx follow(ServerLevel level, int kind, Entity on, int ticks, float radius, float param) {
        AzazelFx e = make(level, kind, on.position(), ticks, radius, param, 0);
        e.entityData.set(FROM, on.getId());
        level.addFreshEntity(e);
        return e;
    }

    public static AzazelFx chain(ServerLevel level, Entity from, Entity to, int ticks) {
        AzazelFx e = make(level, CHAIN, from.position(), ticks, 0, 0, 0);
        e.entityData.set(FROM, from.getId());
        e.entityData.set(TO, to.getId());
        level.addFreshEntity(e);
        return e;
    }

    /** A red chain from {@code from} (at {@code height} of its height) to {@code anchor}, standing there until discarded or {@code from} is gone. */
    public static AzazelFx bind(ServerLevel level, Entity from, Vec3 anchor, float height, int ticks) {
        AzazelFx e = make(level, BIND, anchor, ticks, 0, height, 0);
        e.entityData.set(FROM, from.getId());
        level.addFreshEntity(e);
        return e;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        if (--ttl <= 0) {
            discard();
            return;
        }
        int k = kind();
        if (k == BIND) {
            Entity a = level().getEntity(from());
            if (a == null || !a.isAlive()) discard();
            return;
        }
        if (k == ORB || k == MARK) {
            Entity a = level().getEntity(from());
            if (a == null || !a.isAlive()) {
                discard();
                return;
            }
            setPos(a.position());
        }
        if (k == CHAIN) {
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
