package com.groid.cinematics.added.antarchy.brain;

import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * GROID: a modelled piece of an Antarchy boss's brain move (docs/ANTARCHY_BEASTS.md): a tentacle out of the ground, a falling sword, a thrown crown, an
 * egg. One entity type that draws any model under {@code geo/antarchy/prop/<model>.geo.json} (made from Antarchy's own art by
 * {@code tools/gen_antarchy_props.py}) with {@code textures/antarchy/prop/<texture>.png} and plays animations of
 * {@code animations/antarchy/prop/<model>.animation.json}. What it does is given by its move, server side; it is never saved.
 */
public class AntPropEntity extends Entity implements GeoEntity {
    private static final EntityDataAccessor<String> MODEL = SynchedEntityData.defineId(AntPropEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> TEX = SynchedEntityData.defineId(AntPropEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> ANIM = SynchedEntityData.defineId(AntPropEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> SEQ = SynchedEntityData.defineId(AntPropEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FLAGS = SynchedEntityData.defineId(AntPropEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(AntPropEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> ROLL = SynchedEntityData.defineId(AntPropEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> W = SynchedEntityData.defineId(AntPropEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> H = SynchedEntityData.defineId(AntPropEntity.class, EntityDataSerializers.FLOAT);
    private static final int ONCE = 1, TRANSLUCENT = 2, BRIGHT = 4, BREAKABLE = 8;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private LivingEntity owner;
    private int life = 100, seenSeq = -1;
    private double gravity;
    private float spin, hp;
    private boolean landed, collide;
    public float rollO;
    private Consumer<AntPropEntity> onTick, onLand, onEnd, onBreak;

    public AntPropEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(MODEL, "");
        entityData.define(TEX, "");
        entityData.define(ANIM, "");
        entityData.define(SEQ, 0);
        entityData.define(FLAGS, 0);
        entityData.define(SCALE, 1F);
        entityData.define(ROLL, 0F);
        entityData.define(W, 0.5F);
        entityData.define(H, 0.5F);
    }

    // ---- what the renderer reads ----

    public String model() { return entityData.get(MODEL); }
    public String texture() { String t = entityData.get(TEX); return t.isEmpty() ? model() : t; }
    public float scale() { return entityData.get(SCALE); }
    public float roll() { return entityData.get(ROLL); }
    public boolean translucent() { return (entityData.get(FLAGS) & TRANSLUCENT) != 0; }
    public boolean bright() { return (entityData.get(FLAGS) & BRIGHT) != 0; }

    // ---- what a move sets ----

    public AntPropEntity set(LivingEntity owner, String model, float scale, int life) {
        this.owner = owner;
        this.life = life;
        entityData.set(MODEL, model);
        entityData.set(SCALE, scale);
        return this;
    }

    public LivingEntity owner() { return owner; }
    public boolean landed() { return landed; }
    public int age() { return tickCount; }

    public AntPropEntity tex(String texture) { entityData.set(TEX, texture); return this; }
    public AntPropEntity scaleTo(float s) { entityData.set(SCALE, s); return this; }
    public AntPropEntity life(int ticks) { this.life = tickCount + ticks; return this; }

    private AntPropEntity flag(int f) { entityData.set(FLAGS, entityData.get(FLAGS) | f); return this; }
    public AntPropEntity seeThrough() { return flag(TRANSLUCENT); }
    public AntPropEntity glowing() { return flag(BRIGHT); }

    /** Loops this animation from now on. */
    public AntPropEntity anim(String name) {
        entityData.set(FLAGS, entityData.get(FLAGS) & ~ONCE);
        entityData.set(ANIM, name);
        entityData.set(SEQ, entityData.get(SEQ) + 1);
        return this;
    }

    /** Plays this animation once from its start and holds its last frame. */
    public AntPropEntity once(String name) {
        flag(ONCE);
        entityData.set(ANIM, name);
        entityData.set(SEQ, entityData.get(SEQ) + 1);
        return this;
    }

    /** Minecraft yaw (0 south) and pitch (above zero: nose up; -90 lays an upright model forward, 180 turns it point down). */
    public AntPropEntity face(float yaw, float pitch) {
        setYRot(yaw);
        setXRot(pitch);
        yRotO = yaw;
        xRotO = pitch;
        return this;
    }

    public AntPropEntity roll(float deg) { entityData.set(ROLL, deg); return this; }
    /** Turns this many degrees of yaw every tick. */
    public AntPropEntity spin(float degPerTick) { this.spin = degPerTick; return this; }
    public AntPropEntity motion(Vec3 v) { setDeltaMovement(v); return this; }
    /** Falls, and stops on the ground ({@link #land}). */
    public AntPropEntity falling(double g) { this.gravity = g; this.collide = true; return this; }
    /** Stops on the ground or a wall ({@link #land}) without falling. */
    public AntPropEntity solid() { this.collide = true; return this; }
    /** Its hit box: what a breakable one is struck through. */
    public AntPropEntity box(float w, float h) { entityData.set(W, w); entityData.set(H, h); return this; }
    public AntPropEntity tick(Consumer<AntPropEntity> f) { this.onTick = f; return this; }
    public AntPropEntity land(Consumer<AntPropEntity> f) { this.onLand = f; return this; }
    /** When its life runs out (not when discarded before). */
    public AntPropEntity end(Consumer<AntPropEntity> f) { this.onEnd = f; return this; }

    /** Can be struck: after {@code hp} of damage it breaks. */
    public AntPropEntity breakable(float hp, Consumer<AntPropEntity> f) {
        this.hp = hp;
        this.onBreak = f;
        return flag(BREAKABLE);
    }

    /** Thrown again from where it rests. */
    public AntPropEntity relaunch(Vec3 v) {
        landed = false;
        return motion(v);
    }

    // ---- entity ----

    @Override
    public void tick() {
        rollO = roll();
        super.tick();
        if (level().isClientSide) return;
        if (owner != null && !owner.isAlive()) {
            discard();
            return;
        }
        if (spin != 0) setYRot(getYRot() + spin);
        if (!landed) {
            Vec3 v = getDeltaMovement().add(0, -gravity, 0);
            setDeltaMovement(v);
            if (v.lengthSqr() > 1e-7) {
                Vec3 from = position(), to = from.add(v);
                HitResult h = collide ? level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)) : null;
                if (h != null && h.getType() == HitResult.Type.BLOCK) {
                    setPos(h.getLocation());
                    setDeltaMovement(Vec3.ZERO);
                    landed = true;
                    if (onLand != null) onLand.accept(this);
                } else setPos(to);
            }
        }
        if (isRemoved()) return;
        if (onTick != null) onTick.accept(this);
        if (isRemoved()) return;
        if (tickCount >= life) {
            if (onEnd != null) onEnd.accept(this);
            discard();
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(entityData.get(W), entityData.get(H));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (W.equals(key) || H.equals(key)) refreshDimensions();
    }

    @Override
    public boolean isPickable() {
        return (entityData.get(FLAGS) & BREAKABLE) != 0;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (level().isClientSide || !isPickable() || isRemoved() || source.getEntity() == owner) return false;
        hp -= amount;
        if (hp <= 0) {
            if (onBreak != null) onBreak.accept(this);
            discard();
        }
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 256 * 256;
    }

    @Override
    public boolean isPushable() { return false; }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        discard();      // a piece of a move that was running when the world closed
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public boolean shouldBeSaved() { return false; }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>(this, "main", 0, e -> {
            String a = entityData.get(ANIM);
            if (a.isEmpty()) return PlayState.STOP;
            int seq = entityData.get(SEQ);
            if (seq != seenSeq) {
                seenSeq = seq;
                e.getController().forceAnimationReset();
            }
            boolean once = (entityData.get(FLAGS) & ONCE) != 0;
            return e.setAndContinue(once ? RawAnimation.begin().thenPlayAndHold(a) : RawAnimation.begin().thenLoop(a));
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
