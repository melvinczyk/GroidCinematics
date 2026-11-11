package com.groid.cinematics.added.antarchy.fx;

import com.groid.cinematics.added.antarchy.AntarchyObjects;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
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
 * GROID: a modelled piece of an Antarchy boss's attack (docs/ANTARCHY_OVERHAUL.md): a tentacle out of the ground, a storm arc, an ink mass, a whirlpool.
 * Draws {@code geo/antarchy/prop/<model>.geo.json} with {@code textures/antarchy/prop/<model>.png} (glow: {@code <model>_glow.png}) and plays clips of
 * {@code animations/antarchy/prop/<model>.animation.json}: {@link #play} a sequence "erupt>hold" (the last one loops), restarted on every call. Facing,
 * size (and a separate length along its own y, for arcs stretched between two points), translucency and a fade-out are synced; what it does is given by
 * its attack on the server and never saved.
 */
public class AntarchyProp extends Entity implements GeoEntity {
    private static final EntityDataAccessor<String> MODEL = SynchedEntityData.defineId(AntarchyProp.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> ANIM = SynchedEntityData.defineId(AntarchyProp.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> SERIAL = SynchedEntityData.defineId(AntarchyProp.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(AntarchyProp.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LENGTH = SynchedEntityData.defineId(AntarchyProp.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(AntarchyProp.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FADE = SynchedEntityData.defineId(AntarchyProp.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> TRANSLUCENT = SynchedEntityData.defineId(AntarchyProp.class, EntityDataSerializers.BOOLEAN);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private @Nullable LivingEntity owner;
    private @Nullable Consumer<AntarchyProp> onTick, onEnd;
    private int seenSerial = -1;

    public AntarchyProp(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.noCulling = true;
        this.setNoGravity(true);
    }

    /** A new prop at {@code pos}, facing {@code yaw} (degrees, Minecraft's) and {@code pitch}, living {@code life} ticks. */
    public static AntarchyProp spawn(ServerLevel level, String model, Vec3 pos, float yaw, float pitch, float size, int life, @Nullable LivingEntity owner) {
        AntarchyProp p = new AntarchyProp(AntarchyObjects.PROP.get(), level);
        p.entityData.set(MODEL, model);
        p.entityData.set(SIZE, size);
        p.entityData.set(LENGTH, 1F);
        p.entityData.set(LIFE, life);
        p.owner = owner;
        p.moveTo(pos.x, pos.y, pos.z, yaw, pitch);
        p.yRotO = yaw;
        p.xRotO = pitch;
        level.addFreshEntity(p);
        return p;
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(MODEL, "");
        entityData.define(ANIM, "");
        entityData.define(SERIAL, 0);
        entityData.define(SIZE, 1F);
        entityData.define(LENGTH, 1F);
        entityData.define(LIFE, 100);
        entityData.define(FADE, 0);
        entityData.define(TRANSLUCENT, false);
    }

    public String model() { return entityData.get(MODEL); }

    public float size() { return entityData.get(SIZE); }

    public float length() { return entityData.get(LENGTH); }

    public int life() { return entityData.get(LIFE); }

    public boolean translucent() { return entityData.get(TRANSLUCENT); }

    @Nullable
    public LivingEntity owner() { return owner; }

    /** Plays this clip sequence from its start: "a" once and holds, "a>b" a then b looping, "~b" b looping. */
    public AntarchyProp play(String sequence) {
        entityData.set(ANIM, sequence);
        entityData.set(SERIAL, entityData.get(SERIAL) + 1);
        return this;
    }

    public AntarchyProp size(float s) { entityData.set(SIZE, s); return this; }

    /** Stretch along the model's own y (its length), on top of its size. */
    public AntarchyProp length(float l) { entityData.set(LENGTH, l); return this; }

    public AntarchyProp life(int ticks) { entityData.set(LIFE, ticks); return this; }

    /** Fades out over its last {@code ticks} (drawn translucent). */
    public AntarchyProp fade(int ticks) {
        entityData.set(FADE, ticks);
        entityData.set(TRANSLUCENT, true);
        return this;
    }

    public AntarchyProp seeThrough() { entityData.set(TRANSLUCENT, true); return this; }

    public AntarchyProp tick(Consumer<AntarchyProp> f) { this.onTick = f; return this; }

    public AntarchyProp end(Consumer<AntarchyProp> f) { this.onEnd = f; return this; }

    public void face(float yaw, float pitch) {
        setYRot(yaw);
        setXRot(pitch);
    }

    /** Points its y axis from where it stands to {@code to} and stretches to reach it (arcs, the reel line). */
    public void spanTo(Vec3 to) {
        Vec3 d = to.subtract(position());
        double len = d.length();
        if (len < 1e-4) return;
        face((float) (Math.atan2(-d.x, d.z) * 180 / Math.PI), (float) (Math.acos(Math.max(-1, Math.min(1, d.y / len))) * 180 / Math.PI));
        length((float) (len / Math.max(0.01, size())));
    }

    /** 0 to 1 opacity for the renderer. */
    public float alpha(float pt) {
        int fade = entityData.get(FADE);
        if (fade <= 0) return 1;
        float left = life() - (tickCount + pt);
        return Math.max(0, Math.min(1, left / fade));
    }

    @Override
    public void tick() {
        xRotO = getXRot();
        yRotO = getYRot();
        super.tick();
        if (level().isClientSide) return;
        Vec3 v = getDeltaMovement();
        if (v.lengthSqr() > 0) setPos(getX() + v.x, getY() + v.y, getZ() + v.z);
        if (onTick != null) onTick.accept(this);
        if (isRemoved()) return;
        if (tickCount >= life()) {
            Consumer<AntarchyProp> f = onEnd;
            onEnd = null;
            if (f != null) f.accept(this);
            discard();
        }
    }

    // ---- client: the clip

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>(this, "main", 3, e -> {
            String seq = entityData.get(ANIM);
            if (seq.isEmpty()) return PlayState.STOP;
            int serial = entityData.get(SERIAL);
            if (serial != seenSerial) {
                seenSerial = serial;
                e.getController().forceAnimationReset();
            }
            RawAnimation raw = RawAnimation.begin();
            String[] parts = seq.split(">");
            for (int i = 0; i < parts.length; i++) {
                String p = parts[i];
                if (p.startsWith("~")) raw = raw.thenLoop(p.substring(1));
                else if (i == parts.length - 1 && parts.length > 1) raw = raw.thenLoop(p);
                else raw = parts.length == 1 ? raw.thenPlayAndHold(p) : raw.thenPlay(p);
            }
            return e.setAndContinue(raw);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) { return d < 256 * 256; }

    @Override
    public boolean isPickable() { return false; }

    @Override
    public boolean isPushable() { return false; }

    @Override
    public boolean shouldBeSaved() { return false; }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {}

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {}

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new net.minecraft.network.protocol.game.ClientboundAddEntityPacket(this);
    }

    /** Whether {@code e} may be hurt by an attack of {@code owner}'s: not itself, its minions, creative players, other props. */
    public static boolean foe(@Nullable LivingEntity owner, Entity e) {
        if (!(e instanceof LivingEntity l) || !l.isAlive() || e == owner) return false;
        if (l instanceof net.minecraft.world.entity.player.Player p) return !p.isCreative() && !p.isSpectator();
        if (owner instanceof net.minecraft.world.entity.Mob m && m.getTarget() == l) return true;
        return !(l instanceof net.minecraft.world.entity.monster.Enemy);
    }
}
