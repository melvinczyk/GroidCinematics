package com.groid.cinematics.added.kotm.fx;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * GROID: a modelled thing an attack throws, plants or leaves behind (docs/beasts/KOTM.md): one entity type that draws any Blockbench model under
 * {@code geo/kotm/prop/<model>.geo.json} with {@code textures/kotm/prop/<model>.png} (and {@code <model>_glow.png} if there is one) and loops an animation of
 * {@code animations/kotm/prop/<model>.animation.json}. It flies on its motion, falls, points along its flight, and stops where it lands; what it does on
 * the way, on a body and on the ground is given by its attack (server side, never saved). A: its scale.
 */
public class KotmPropEntity extends KotmFxEntity implements GeoEntity {
    private static final EntityDataAccessor<String> MODEL = SynchedEntityData.defineId(KotmPropEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> ANIM = SynchedEntityData.defineId(KotmPropEntity.class, EntityDataSerializers.STRING);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private double gravity;
    private double hitRadius = -1;
    private boolean landed, pointing = true;
    private int landedAt;
    private Consumer<KotmPropEntity> onTick, onLand, onEnd;
    private BiConsumer<KotmPropEntity, LivingEntity> onHit;

    public KotmPropEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(MODEL, "");
        entityData.define(ANIM, "");
    }

    public String model() { return entityData.get(MODEL); }
    public float scale() { return a(); }
    public boolean landed() { return landed; }
    /** Ticks since it landed. */
    public int rested() { return landed ? tickCount - landedAt : 0; }
    public LivingEntity by() { return owner; }

    KotmPropEntity set(String model, float scale) {
        entityData.set(MODEL, model);
        entityData.set(A, scale);
        return this;
    }

    /** Loops this animation of its file from now on ("" for none; "!name" plays it as its file's loop setting says: once, or held on its last frame). */
    public KotmPropEntity anim(String name) {
        entityData.set(ANIM, name);
        return this;
    }

    public KotmPropEntity motion(Vec3 v) {
        setDeltaMovement(v);
        point(v);
        return this;
    }

    public KotmPropEntity falling(double g) {
        this.gravity = g;
        return this;
    }

    /** Keeps the facing it was given instead of pointing along its flight. */
    public KotmPropEntity fixedFacing(float yaw, float pitch) {
        pointing = false;
        setYRot(yaw);
        setXRot(pitch);
        yRotO = yaw;
        xRotO = pitch;
        return this;
    }

    /** Every server tick, flying or landed. */
    public KotmPropEntity tick(Consumer<KotmPropEntity> f) {
        this.onTick = f;
        return this;
    }

    /** When it meets the ground or a wall: it stays there unless this discards it. */
    public KotmPropEntity land(Consumer<KotmPropEntity> f) {
        this.onLand = f;
        return this;
    }

    /** When it flies into a foe within {@code radius}. */
    public KotmPropEntity hit(double radius, BiConsumer<KotmPropEntity, LivingEntity> f) {
        this.hitRadius = radius;
        this.onHit = f;
        return this;
    }

    /** When its life runs out (not when discarded before). */
    public KotmPropEntity end(Consumer<KotmPropEntity> f) {
        this.onEnd = f;
        return this;
    }

    /** Thrown again from where it rests (kicked, torn up): it flies and lands anew. */
    public KotmPropEntity relaunch(Vec3 v) {
        landed = false;
        return motion(v);
    }

    private void point(Vec3 v) {
        if (!pointing || v.lengthSqr() < 1e-6) return;
        setYRot((float) (Mth.atan2(v.x, v.z) * Mth.RAD_TO_DEG));
        setXRot((float) (Mth.atan2(v.y, v.horizontalDistance()) * Mth.RAD_TO_DEG));
    }

    @Override
    public void tick() {
        if (!level().isClientSide && !landed) {
            Vec3 v = getDeltaMovement().add(0, -gravity, 0);
            setDeltaMovement(v);
            if (v.lengthSqr() > 1e-6) {
                Vec3 from = position(), to = from.add(v);
                HitResult h = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                if (h.getType() == HitResult.Type.BLOCK) {
                    point(v);
                    setPos(h.getLocation());
                    setDeltaMovement(Vec3.ZERO);
                    landed = true;
                    landedAt = tickCount;
                    if (onLand != null) onLand.accept(this);
                } else {
                    if (onHit != null)
                        for (Entity e : level().getEntities(this, new AABB(from, to).inflate(hitRadius), e -> e instanceof LivingEntity l && KotmFx.foe(owner).test(l))) {
                            onHit.accept(this, (LivingEntity) e);
                            if (isRemoved()) return;
                        }
                    point(v);
                    setPos(to);
                }
            }
        }
        if (isRemoved()) return;
        if (!level().isClientSide && tickCount >= life() && onEnd != null) {
            Consumer<KotmPropEntity> f = onEnd;
            onEnd = null;
            f.accept(this);
            if (isRemoved()) return;
        }
        super.tick();
    }

    @Override
    protected void serverTick() {
        if (onTick != null) onTick.accept(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>(this, "loop", 2, e -> {
            String a = entityData.get(ANIM);
            if (a.isEmpty()) return PlayState.STOP;
            // "!name" plays it as its file says (a rise held on its last frame, a burst played once); a bare name loops
            return e.setAndContinue(a.startsWith("!") ? RawAnimation.begin().then(a.substring(1), software.bernie.geckolib.core.animation.Animation.LoopType.DEFAULT)
                    : RawAnimation.begin().thenLoop(a));
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
