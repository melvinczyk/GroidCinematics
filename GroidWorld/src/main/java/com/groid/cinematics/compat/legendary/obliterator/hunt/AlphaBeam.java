package com.groid.cinematics.compat.legendary.obliterator.hunt;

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
import net.minecraftforge.network.NetworkHooks;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The Annihilation Alpha's eye laser as the world sees it ({@link AlphaLaser} moves it): a GeckoLib body from
 * {@code entity/hunt/alpha_laser} (tools/host_mobs/alpha_laser.py) placed between the Alpha's eyes and turned along the aim. The renderer stretches its two
 * beams to {@link #getLength} blocks and puts the impact flare on the far end. It does nothing and is saved nowhere: it lives only while a shot does.
 */
public class AlphaBeam extends Entity implements GeoEntity {
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(AlphaBeam.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> LENGTH = SynchedEntityData.defineId(AlphaBeam.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> AIM_YAW = SynchedEntityData.defineId(AlphaBeam.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> AIM_PITCH = SynchedEntityData.defineId(AlphaBeam.class, EntityDataSerializers.FLOAT);
    private static final RawAnimation CHARGE = RawAnimation.begin().thenLoop("animation.alpha_laser.charge"), FIRE = RawAnimation.begin().thenLoop("animation.alpha_laser.fire");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public AlphaBeam(EntityType<? extends AlphaBeam> type, Level level) {
        super(type, level);
        noPhysics = true;
        noCulling = true;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(PHASE, 1);
        entityData.define(LENGTH, 1F);
        entityData.define(AIM_YAW, 0F);
        entityData.define(AIM_PITCH, 0F);
    }

    /**
     * Where it points (a yaw and pitch as an entity's, degrees): synced as data, not as the entity's own rotation, which a client eases over several
     * ticks, so that a beam sweeping after a moving player drew well behind where it hit.
     */
    public float getAimYaw() {
        return entityData.get(AIM_YAW);
    }

    public float getAimPitch() {
        return entityData.get(AIM_PITCH);
    }

    /** 1 charging (the thin aim line), 2 firing. */
    public int getPhase() {
        return entityData.get(PHASE);
    }

    public float getLength() {
        return entityData.get(LENGTH);
    }

    public void set(int phase, float length, float yaw, float pitch) {
        entityData.set(PHASE, phase);
        entityData.set(LENGTH, length);
        entityData.set(AIM_YAW, yaw);
        entityData.set(AIM_PITCH, pitch);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide() && tickCount > 100) discard();                  // a shot is over long before this: it was left behind
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(Math.max(8, getLength()));
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 256 * 256;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "fx", 0, state -> state.setAndContinue(getPhase() == 2 ? FIRE : CHARGE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
