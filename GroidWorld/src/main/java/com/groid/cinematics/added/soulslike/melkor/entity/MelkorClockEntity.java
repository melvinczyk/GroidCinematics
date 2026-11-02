package com.groid.cinematics.added.soulslike.melkor.entity;

import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import java.util.UUID;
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
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MelkorClockEntity
extends Entity
implements GeoAnimatable {
    public static final int MODE_BEHIND_HIGH = 1;
    public static final int MODE_BEHIND_LOW = 3;
    public static final int MODE_FRONT_FLIPPED = 4;
    public static final int VISUAL_IDLE = 0;
    public static final int VISUAL_APPEARING = 1;
    public static final int VISUAL_HIDDEN = 2;
    private static final EntityDataAccessor<Integer> DATA_MODE = SynchedEntityData.defineId(MelkorClockEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_VISUAL = SynchedEntityData.defineId(MelkorClockEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_AGE = SynchedEntityData.defineId(MelkorClockEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    public static final int APPEAR_TICK = 5;
    public static final int EFFECT_FADE_TICK = 61;
    public static final int APPEARING_TICKS = 325;
    private final AnimatableInstanceCache animatableCache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    @Nullable
    private UUID ownerId;
    private static final EntityDataAccessor<Integer> DATA_OWNER_ID = SynchedEntityData.defineId(MelkorClockEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final RawAnimation APPEARING = RawAnimation.begin().thenPlay("clock_appearing_slower").thenLoop("clock_spinning_loop_slower2");
    private static final RawAnimation SPINNING = RawAnimation.begin().thenLoop("clock_spinning_loop_slower2");

    public MelkorClockEntity(EntityType<? extends MelkorClockEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    protected void defineSynchedData() {
        this.entityData.define(DATA_MODE, 1);
        this.entityData.define(DATA_VISUAL, 2);
        this.entityData.define(DATA_OWNER_ID, -1);
        this.entityData.define(DATA_AGE, 0);
    }

    public void setOwner(MelkorEntity boss) {
        this.ownerId = boss.getUUID();
        this.entityData.set(DATA_OWNER_ID, boss.getId());
    }

    @Nullable
    public UUID getOwnerId() {
        return this.ownerId;
    }

    public int getMode() {
        return (Integer)this.entityData.get(DATA_MODE);
    }

    public void setMode(int mode) {
        this.entityData.set(DATA_MODE, mode);
    }

    public int getVisual() {
        return (Integer)this.entityData.get(DATA_VISUAL);
    }

    public void setVisual(int visual) {
        this.entityData.set(DATA_VISUAL, visual);
    }

    public int getAge() {
        return (Integer)this.entityData.get(DATA_AGE);
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        int age = (Integer)this.entityData.get(DATA_AGE);
        this.entityData.set(DATA_AGE, (age + 1));
        if (age == 5) {
            this.setVisual(1);
        } else if (age == 61 && this.getVisual() == 1) {
            this.setVisual(0);
        }
    }

    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        this.setPos(x, y, z);
        this.setYRot(yaw);
        this.setXRot(pitch);
    }

    @Nullable
    public MelkorEntity owner() {
        MelkorEntity boss;
        Entity entity;
        int id = (Integer)this.entityData.get(DATA_OWNER_ID);
        return id >= 0 && (entity = this.level().getEntity(id)) instanceof MelkorEntity ? (boss = (MelkorEntity)entity) : null;
    }

    public double[] followOffset() {
        double[] dArray;
        switch (this.getMode()) {
            case 3: {
                double[] dArray2 = new double[3];
                dArray2[0] = 2.1;
                dArray2[1] = -2.296875;
                dArray = dArray2;
                dArray2[2] = 0.0;
                break;
            }
            case 4: {
                double[] dArray3 = new double[3];
                dArray3[0] = 3.1;
                dArray3[1] = 2.296875;
                dArray = dArray3;
                dArray3[2] = 180.0;
                break;
            }
            default: {
                double[] dArray4 = new double[3];
                dArray4[0] = 3.1;
                dArray4[1] = -2.296875;
                dArray = dArray4;
                dArray4[2] = 0.0;
            }
        }
        return dArray;
    }

    public void followOwner(MelkorEntity boss) {
        double[] off = this.followOffset();
        double yawRad = Math.toRadians(boss.getYRot());
        double fx = -Math.sin(yawRad);
        double fz = Math.cos(yawRad);
        float yaw = boss.getYRot() + (float)off[2];
        this.setPos(boss.getX() + fx * off[1], boss.getY() + off[0], boss.getZ() + fz * off[1]);
        this.setYRot(yaw);
        this.setYHeadRot(yaw);
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) {
            this.ownerId = tag.getUUID("Owner");
        }
        this.entityData.set(DATA_MODE, tag.getInt("Mode"));
        this.entityData.set(DATA_VISUAL, tag.getInt("Visual"));
        this.entityData.set(DATA_AGE, tag.getInt("Age"));
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        if (this.ownerId != null) {
            tag.putUUID("Owner", this.ownerId);
        }
        tag.putInt("Mode", this.getMode());
        tag.putInt("Visual", this.getVisual());
        tag.putInt("Age", this.getAge());
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }

    public boolean isPickable() {
        return false;
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{new AnimationController((GeoAnimatable)this, "main", 0, this::predicate)});
    }

    private PlayState predicate(AnimationState<MelkorClockEntity> state) {
        return state.setAndContinue(this.getAge() < 325 ? APPEARING : SPINNING);
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.animatableCache;
    }

    public double getTick(Object entity) {
        return this.tickCount;
    }
}

