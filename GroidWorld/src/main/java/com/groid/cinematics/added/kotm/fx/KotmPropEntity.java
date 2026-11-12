package com.groid.cinematics.added.kotm.fx;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * GROID: a beast's own piece of attack art: a Blockbench model with its texture and animation, named by kind (files
 * {@code geo/kotm_fx/<kind>.geo.json}, {@code animations/kotm_fx/<kind>.animation.json}, {@code textures/kotm/fx/<kind>.png}; kind may hold a
 * folder, "grump/sonic_ring"). It only shows: the move that spawns it does the harm. Its animation plays once from birth (or loops, as the file says).
 * Synced: A = scale, B = yaw, C = pitch, D = 1 to glow (fullbright, translucent). It can drift ({@link #drift}) or ride its owner.
 */
public class KotmPropEntity extends KotmFxEntity implements GeoEntity {
    private static final EntityDataAccessor<String> KIND = SynchedEntityData.defineId(KotmPropEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> ANIM = SynchedEntityData.defineId(KotmPropEntity.class, EntityDataSerializers.STRING);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private Vec3 drift = Vec3.ZERO;
    private Vec3 rideOffset;

    public KotmPropEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(KIND, "");
        entityData.define(ANIM, "play");
        entityData.set(A, 1F);
    }

    public KotmPropEntity set(String kind, String anim, float scale, float yaw, float pitch, boolean glow) {
        entityData.set(KIND, kind);
        entityData.set(ANIM, anim);
        entityData.set(A, scale);
        entityData.set(B, yaw);
        entityData.set(C, pitch);
        entityData.set(D, glow ? 1F : 0F);
        return this;
    }

    /** Blocks a tick it moves (a thrown thing, a creeping one). */
    public KotmPropEntity drift(Vec3 v) {
        this.drift = v;
        return this;
    }

    /** Kept at this offset from its owner (in the owner's facing) every tick: a charge in the mouth, a glow on the rails. */
    public KotmPropEntity ride(Vec3 offset) {
        this.rideOffset = offset;
        return this;
    }

    public String kind() { return entityData.get(KIND); }
    public float scale() { return a(); }
    public float yaw() { return b(); }
    public float pitch() { return c(); }
    public boolean glow() { return d() > 0.5F; }

    @Override
    protected void serverTick() {
        if (rideOffset != null && owner != null) {
            Vec3 o = rideOffset;
            float r = -owner.getYRot() * ((float) Math.PI / 180F);
            Vec3 w = new Vec3(o.x * Math.cos(r) + o.z * Math.sin(r), o.y, o.z * Math.cos(r) - o.x * Math.sin(r));
            setPos(owner.position().add(w));
            entityData.set(B, owner.getYRot());
        } else if (drift != Vec3.ZERO) {
            setPos(position().add(drift));
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>(this, "main", 0, s -> s.setAndContinue(RawAnimation.begin().thenPlay(entityData.get(ANIM)))));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
