package com.groid.cinematics.openhand.calling;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * A statue of Azazel on an altar (the Cult of Azazel's own statue, NOTICE-occult.txt): the great one on the dais's pillar and small ones on the eye columns, in
 * place of the old eye blocks. Pure scenery: it does not move, cannot be hurt or pushed, and is removed with the altar ({@link Calling}). Its scale is synced.
 */
public final class AltarStatue extends Entity implements GeoEntity {
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(AltarStatue.class, EntityDataSerializers.FLOAT);
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public AltarStatue(EntityType<?> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public float scale() {
        return entityData.get(SCALE);
    }

    public void setScale(float s) {
        entityData.set(SCALE, s);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(SCALE, 1F);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("StatueScale")) setScale(tag.getFloat("StatueScale"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("StatueScale", scale());
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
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
    public void tick() {
        super.tick();                                                    // no motion: it stands where it was set
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "idle", 0, s -> s.setAndContinue(IDLE)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
