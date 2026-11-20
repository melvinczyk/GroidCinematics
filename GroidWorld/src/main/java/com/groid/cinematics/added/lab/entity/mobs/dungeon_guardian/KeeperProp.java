package com.groid.cinematics.added.lab.entity.mobs.dungeon_guardian;

import com.groid.cinematics.added.lab.LabEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * A thing the Dungeon Guardians' attacks raise, throw or plant (docs/delve/KEEPERS.md "Props"): an ice spire, a bone tusk, a molten glob, a steam pipe.
 * One small harmless entity per prop; {@code kind} names its geo and texture (geo/keeper/&lt;kind&gt;.geo.json, built by tools/keepers/props.py). It rises out of the
 * floor, stands, then sinks; the renderer does the motion, the server only decides when it goes ({@link #life()}).
 */
public class KeeperProp extends Entity implements GeoEntity {
    public static final int RISE = 7, SINK = 10;
    private static final EntityDataAccessor<String> KIND = SynchedEntityData.defineId(KeeperProp.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(KeeperProp.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(KeeperProp.class, EntityDataSerializers.FLOAT);
    /** 0 rises out of the floor and sinks back; 1 flies (a thrown glob: spins, never sinks, goes with a splash). */
    private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(KeeperProp.class, EntityDataSerializers.INT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public KeeperProp(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
    }

    /** Server: plants {@code kind} at {@code at} for {@code life} ticks, {@code scale} times its modelled size, turned {@code yaw} degrees. */
    public static KeeperProp spawn(Level level, String kind, Vec3 at, int life, float scale, float yaw, int mode) {
        KeeperProp p = new KeeperProp(LabEntities.KEEPER_PROP.get(), level);
        p.entityData.set(KIND, kind);
        p.entityData.set(LIFE, life);
        p.entityData.set(SCALE, scale);
        p.entityData.set(MODE, mode);
        p.setPos(at);
        p.setYRot(yaw);
        p.yRotO = yaw;
        level.addFreshEntity(p);
        return p;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(KIND, "ice_spike");
        entityData.define(LIFE, 40);
        entityData.define(SCALE, 1f);
        entityData.define(MODE, 0);
    }

    public String kind() { return entityData.get(KIND); }
    public int life() { return entityData.get(LIFE); }
    public float scale() { return entityData.get(SCALE); }
    public int mode() { return entityData.get(MODE); }

    /** Server: how long it has left changes (a glob that lands). */
    public void setLife(int ticks) {
        entityData.set(LIFE, Math.max(1, ticks));
        tickCount = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount >= life()) discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {                              // only for /summon (dev): Kind, Life, Scale, Mode; a prop is never saved
        if (t.contains("Kind")) entityData.set(KIND, t.getString("Kind"));
        if (t.contains("Life")) entityData.set(LIFE, t.getInt("Life"));
        if (t.contains("Scale")) entityData.set(SCALE, t.getFloat("Scale"));
        if (t.contains("Mode")) entityData.set(MODE, t.getInt("Mode"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {}

    @Override
    public boolean shouldBeSaved() { return false; }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() { return NetworkHooks.getEntitySpawningPacket(this); }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
