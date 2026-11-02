package com.groid.cinematics.added.soulslike.nightlord.entity.effect;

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
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class EffectEntity
extends Entity
implements GeoEntity {
    public static final int VARIANT_SHOCKWAVE = 0;
    public static final int VARIANT_STRIKE = 1;
    public static final int VARIANT_FIRE_WAVE = 2;
    private static final int LIGHTNING_FRAMES = 15;
    private static final int FIRE_WAVE_FRAMES = 23;
    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(EffectEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FRAME = SynchedEntityData.defineId(EffectEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_IMPACT = SynchedEntityData.defineId(EffectEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_SIZE = SynchedEntityData.defineId(EffectEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    private int lifeTicks = 60;
    private static final RawAnimation SMALL = RawAnimation.begin().thenLoop("small_aoe");
    private static final RawAnimation BIG = RawAnimation.begin().thenLoop("big_aoe");
    private static final RawAnimation GIANT = RawAnimation.begin().thenLoop("giant_aoe");
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");

    public EffectEntity(EntityType<? extends EffectEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    protected void defineSynchedData() {
        this.entityData.define(DATA_VARIANT, 0);
        this.entityData.define(DATA_FRAME, 0);
        this.entityData.define(DATA_IMPACT, false);
        this.entityData.define(DATA_SIZE, 0);
    }

    public void configure(int variant, int sizeStage, int lifeTicks) {
        this.entityData.set(DATA_VARIANT, variant);
        this.entityData.set(DATA_SIZE, sizeStage);
        this.lifeTicks = lifeTicks;
    }

    public void markImpact() {
        this.entityData.set(DATA_IMPACT, true);
    }

    public void setLifeTicks(int ticks) {
        this.lifeTicks = ticks;
    }

    public int variant() {
        return (Integer)this.entityData.get(DATA_VARIANT);
    }

    public int frame() {
        return (Integer)this.entityData.get(DATA_FRAME);
    }

    public boolean isImpact() {
        return (Boolean)this.entityData.get(DATA_IMPACT);
    }

    public int sizeStage() {
        return (Integer)this.entityData.get(DATA_SIZE);
    }

    public static int framesOf(int variant) {
        return variant == 2 ? 23 : 15;
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            return;
        }
        int frames = EffectEntity.framesOf(this.variant());
        int next = (Integer)this.entityData.get(DATA_FRAME) + 1;
        if (next >= frames) {
            next = this.variant() == 2 ? frames - 1 : 0;
        }
        this.entityData.set(DATA_FRAME, next);
        if (--this.lifeTicks <= 0) {
            this.discard();
        }
    }

    public boolean isPickable() {
        return false;
    }

    public boolean isPushable() {
        return false;
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    public boolean isNoGravity() {
        return true;
    }

    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 16384.0;
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController[]{new AnimationController((GeoAnimatable)this, "main", 0, this::predicate)});
    }

    private PlayState predicate(AnimationState<EffectEntity> state) {
        if (this.variant() != 0) {
            return state.setAndContinue(IDLE);
        }
        return state.setAndContinue(switch (this.sizeStage()) {
            case 2 -> GIANT;
            case 1 -> BIG;
            default -> SMALL;
        });
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

