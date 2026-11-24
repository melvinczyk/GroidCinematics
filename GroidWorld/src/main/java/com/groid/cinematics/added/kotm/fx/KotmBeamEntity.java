package com.groid.cinematics.added.kotm.fx;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: a breath beam (the Tremorzilla's, drawn by KotmBeamRenderer from Alex's Caves' and Ben's Titans' beam textures). It sits at the owner's mouth
 * and turns after the owner's target at most {@code turn} degrees a tick, so it sweeps and can be outrun; it builds for {@code charge} ticks, then burns
 * along its length (through armour) and blows the ground apart where it lands. The owner faces along it while it burns.
 * Synced: A = length now, B = width, C = yaw, D = pitch.
 */
public class KotmBeamEntity extends KotmFxEntity {
    private double forward, up, side;
    private boolean fixed, steer = true;
    private float spin;

    /** Turns {@code degPerTick} round every tick instead of following the target (a beam swept round a full circle). */
    public KotmBeamEntity spinning(float degPerTick) {
        this.spin = degPerTick;
        return this;
    }
    private int charge;
    private float range, dps, turn;

    public KotmBeamEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    void set(double forward, double up, int charge, float width, float range, float dps, float turn) {
        this.forward = forward;
        this.up = up;
        this.charge = charge;
        this.range = range;
        this.dps = dps;
        this.turn = turn;
        entityData.set(B, width);
    }

    @Override
    protected boolean ownerBound() {
        return true;
    }

    public float length() {
        return a();
    }

    public float width() {
        return b();
    }

    public float yaw() {
        return c();
    }

    public float pitch() {
        return d();
    }

    /** 0 while building to 1 once it burns, then down to 0 over its last 8 ticks. */
    public float strength(float pt) {
        float t = tickCount + pt;
        float in = Mth.clamp(t / Math.max(1, chargeTicks()), 0, 1);
        float out = Mth.clamp((life() - t) / 8F, 0, 1);
        return Math.min(in, out);
    }

    private int chargeTicks() {
        return Math.max(1, charge > 0 ? charge : 12);
    }

    public boolean burning() {
        return tickCount >= chargeTicks();
    }

    /** Puts it at the mouth and aims it once (called when it is made). */
    void place() {
        if (owner == null) return;
        float yaw = owner.getYHeadRot();
        entityData.set(C, yaw);
        entityData.set(D, 0F);
        LivingEntity t = owner instanceof Mob m ? m.getTarget() : null;
        if (t != null) {
            Vec3 to = t.getBoundingBox().getCenter().subtract(mouth());
            entityData.set(C, (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90F);
            entityData.set(D, (float) -(Mth.atan2(to.y, to.horizontalDistance()) * Mth.RAD_TO_DEG));
        }
        setPos(mouth());
    }

    private Vec3 mouth() {
        if (side == 0 && owner instanceof com.groid.cinematics.added.kotm.KotmBeast kb) {   // the posed jaws, not an offset from the hitbox
            Vec3 m = kb.mouthNow();
            if (m != null) return m;
        }
        float br = owner.yBodyRot * Mth.DEG_TO_RAD;
        double sx = -Mth.sin(br), sz = Mth.cos(br);
        return owner.position().add(sx * forward - sz * side, up, sz * forward + sx * side);
    }

    /** From a point {@code side} blocks to the owner's right (one of several heads or guns); such a beam does not turn the owner. */
    public KotmBeamEntity side(double side) {
        this.side = side;
        this.steer = false;
        place();
        return this;
    }

    /** Fixed where it is, aimed along {@code yaw}/{@code pitch}, never turning (a beam from the sky, a gun's line). */
    public KotmBeamEntity fixed(Vec3 from, float yaw, float pitch) {
        this.fixed = true;
        this.steer = false;
        setPos(from);
        entityData.set(C, yaw);
        entityData.set(D, pitch);
        return this;
    }

    public Vec3 dir() {
        return Vec3.directionFromRotation(pitch(), yaw());
    }

    @Override
    protected void serverTick() {
        if (owner == null || !owner.isAlive()) {
            discard();
            return;
        }
        if (!fixed) setPos(mouth());
        // turn after the target
        LivingEntity t = owner instanceof Mob m ? m.getTarget() : null;
        if (spin != 0 && burning()) entityData.set(C, yaw() + spin);
        else if (t != null && !fixed) {
            Vec3 to = t.getBoundingBox().getCenter().subtract(position());
            float wantYaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90F;
            float wantPitch = (float) -(Mth.atan2(to.y, to.horizontalDistance()) * Mth.RAD_TO_DEG);
            float k = burning() ? turn : turn * 2.5F;
            entityData.set(C, yaw() + Mth.clamp(Mth.wrapDegrees(wantYaw - yaw()), -k, k));
            entityData.set(D, Mth.clamp(pitch() + Mth.clamp(wantPitch - pitch(), -k, k), -70F, 80F));
        }
        if (steer) {
            owner.setYRot(yaw());
            owner.setYHeadRot(yaw());
            owner.yBodyRot = Mth.approachDegrees(owner.yBodyRot, yaw(), 6F);
            if (owner instanceof Mob m) m.getNavigation().stop();
        }
        Vec3 from = position(), d = dir();
        Vec3 to = from.add(d.scale(range));
        BlockHitResult hit = level().clip(new ClipContext(from.add(d.scale(fixed ? 0.5 : 2)), to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        double len = hit.getType() == HitResult.Type.BLOCK ? hit.getLocation().distanceTo(from) : range;
        entityData.set(A, (float) len);
        if (!burning()) {
            if (tickCount == 1) level().playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 4F, 0.5F);
            return;
        }
        ServerLevel s = (ServerLevel) level();
        if (tickCount == chargeTicks()) {
            s.playSound(null, getX(), getY(), getZ(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 5F, 0.6F);
            s.playSound(null, getX(), getY(), getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.5F);
        }
        if (tickCount % 10 == 0) s.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 5F, 0.6F);
        // the burn: every other tick, a capsule along it
        if (tickCount % 2 == 0) {
            Vec3 end = from.add(d.scale(len));
            double w = width() * 0.9 + 0.6;
            for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, new AABB(from, end).inflate(w), KotmFx.foe(owner))) {
                Vec3 c = v.getBoundingBox().getCenter();
                double along = Mth.clamp(c.subtract(from).dot(d), 0, len);
                if (c.distanceTo(from.add(d.scale(along))) <= w + v.getBbWidth() * 0.5) {
                    KotmFx.hit(owner, v, dps / 10F, true);
                    v.setSecondsOnFire(4);
                }
            }
        }
        // where it lands
        if (hit.getType() == HitResult.Type.BLOCK && tickCount % 5 == 0) {
            Vec3 at = hit.getLocation();
            KotmFx.blast(owner, at, width() * 2.5, dps / 6F, false, palette());
            KotmFx.crater(s, at, width() * 1.6, 3);
            if (tickCount % 15 == 0) KotmFx.wave(owner, at, width() * 6, 0.9, 1.6, dps / 5F, palette());
        }
    }

    @Override
    protected void clientTick() {
        if (!burning() || tickCount % 4 != 0) return;
        Vec3 end = position().add(dir().scale(length()));
        KotmFx.screen.shake(end, 40F, 0.35F * width(), 6);
    }
}
