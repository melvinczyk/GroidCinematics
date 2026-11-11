package com.groid.cinematics.added.antarchy.brain;

import java.util.ArrayDeque;
import java.util.Deque;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: what a boss knows of the one it fights (docs/ANTARCHY_OVERHAUL.md, the brain): where it stands against the body, what it is doing (flying,
 * swimming, hiding under a roof, pillared up, behind a shield, running), how it has been fighting (bow or blade), and where it goes when a move is
 * telegraphed. Server side, one per boss, updated every tick with the current target.
 */
public final class TargetRead {
    public enum Bearing { FRONT, LEFT, RIGHT, BEHIND }

    /** Where the target went between a tell and its hit, against the move's line. */
    public enum Dodge { LEFT, RIGHT, BACK, IN, UP, STILL }

    private final Mob boss;
    private @Nullable LivingEntity target;
    private Vec3 lastPos = Vec3.ZERO;
    private Vec3 velocity = Vec3.ZERO;
    private int airborne, swimming, covered, still, fleeing, shielding;
    private double rangedHurt, meleeHurt;
    private final Deque<Dodge> dodges = new ArrayDeque<>();
    private @Nullable Vec3 tellFrom, tellAt;

    public TargetRead(Mob boss) {
        this.boss = boss;
    }

    public void tick(@Nullable LivingEntity t) {
        if (t != target) {
            target = t;
            airborne = swimming = covered = still = fleeing = shielding = 0;
            if (t != null) lastPos = t.position();
        }
        rangedHurt *= 0.995;
        meleeHurt *= 0.995;
        if (t == null) return;
        Vec3 p = t.position();
        velocity = velocity.scale(0.7).add(p.subtract(lastPos).scale(0.3));
        lastPos = p;
        airborne = !t.onGround() && !t.isInWater() && !t.isPassenger() ? airborne + 1 : 0;
        swimming = t.isInWater() ? swimming + 1 : 0;
        if (boss.tickCount % 5 == 0) covered = underRoof(t) ? covered + 5 : 0;
        still = velocity.horizontalDistanceSqr() < 0.0025 ? still + 1 : 0;
        Vec3 away = new Vec3(p.x - boss.getX(), 0, p.z - boss.getZ());
        double radial = away.lengthSqr() < 1e-6 ? 0 : velocity.dot(away.normalize());
        fleeing = radial > 0.12 ? fleeing + 1 : Math.max(0, fleeing - 2);
        shielding = t.isBlocking() ? shielding + 1 : 0;
    }

    /** Called from the boss's hurt: what has been hurting it, decaying over about ten seconds. */
    public void hurtBy(DamageSource source, float amount) {
        if (target == null || source.getEntity() != target) return;
        if (source.getDirectEntity() instanceof Projectile || boss.distanceTo(target) > 12) rangedHurt += amount;
        else meleeHurt += amount;
    }

    public @Nullable LivingEntity target() { return target; }

    public Mob boss() { return boss; }

    public Vec3 velocity() { return velocity; }

    public boolean airborne() { return airborne > 10; }

    /** Higher off the ground than a jump: flying, on elytra, pillared. */
    public boolean aloft() {
        if (target == null) return false;
        BlockPos at = target.blockPosition();
        int ground = target.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ());
        return airborne() && target.getY() - ground > 4;
    }

    public boolean swimming() { return swimming > 10; }

    public boolean covered() { return covered > 20; }

    public boolean standingStill() { return still > 30; }

    public boolean fleeing() { return fleeing > 25; }

    public boolean shielding() { return shielding > 5; }

    /** Fights from range (bow, crossbow, trident, spells) more than up close. */
    public boolean ranged() { return rangedHurt > meleeHurt * 1.5 && rangedHurt > 8; }

    public double distance() { return target == null ? 1e9 : Math.sqrt(boss.distanceToSqr(target)); }

    /** Horizontal distance from the body's edge. */
    public double edge() {
        return target == null ? 1e9 : Math.max(0, Math.sqrt(boss.distanceToSqr(target.getX(), boss.getY(), target.getZ())) - boss.getBbWidth() / 2);
    }

    /** Height of the target over the boss's feet. */
    public double height() { return target == null ? 0 : target.getY() - boss.getY(); }

    public Bearing bearing() {
        if (target == null) return Bearing.FRONT;
        double rel = Mth.wrapDegrees(Mth.atan2(target.getZ() - boss.getZ(), target.getX() - boss.getX()) * Mth.RAD_TO_DEG - 90 - boss.yBodyRot);
        if (Math.abs(rel) <= 50) return Bearing.FRONT;
        if (Math.abs(rel) >= 130) return Bearing.BEHIND;
        return rel > 0 ? Bearing.RIGHT : Bearing.LEFT;     // yaw grows clockwise from above: +90 from the facing is the right hand
    }

    /** Whether the target is looking away from the boss (its back turned or the boss off its screen). */
    public boolean lookingAway() {
        if (target == null) return false;
        Vec3 look = target.getViewVector(1).multiply(1, 0, 1);
        Vec3 to = boss.position().subtract(target.position()).multiply(1, 0, 1);
        return look.lengthSqr() > 1e-6 && to.lengthSqr() > 1e-6 && look.normalize().dot(to.normalize()) < 0.35;
    }

    /** The side behind the target's view at the given distance from it: where a strike it cannot see comes from. */
    public Vec3 blindSide(double distance) {
        if (target == null) return boss.position();
        Vec3 look = target.getViewVector(1).multiply(1, 0, 1);
        if (look.lengthSqr() < 1e-6) look = new Vec3(0, 0, 1);
        return target.position().subtract(look.normalize().scale(distance));
    }

    // ---- dodge memory

    /** A move aimed at the target is telegraphed now from {@code from}. */
    public void tell(Vec3 from) {
        if (target == null) return;
        tellFrom = from;
        tellAt = target.position();
    }

    /** The told move hits (or would hit) now: remember where the target went. */
    public void resolve() {
        if (target == null || tellFrom == null || tellAt == null) return;
        Vec3 line = tellAt.subtract(tellFrom).multiply(1, 0, 1);
        Vec3 moved = target.position().subtract(tellAt);
        tellFrom = tellAt = null;
        Dodge d;
        if (moved.y > 1.5) d = Dodge.UP;
        else if (moved.horizontalDistanceSqr() < 1.5 * 1.5 || line.lengthSqr() < 1e-6) d = Dodge.STILL;
        else {
            Vec3 f = line.normalize();
            Vec3 r = new Vec3(-f.z, 0, f.x);     // the line's right hand (seen from the boss)
            double along = moved.x * f.x + moved.z * f.z, across = moved.x * r.x + moved.z * r.z;
            if (Math.abs(across) >= Math.abs(along)) d = across > 0 ? Dodge.RIGHT : Dodge.LEFT;
            else d = along > 0 ? Dodge.BACK : Dodge.IN;
        }
        dodges.addLast(d);
        while (dodges.size() > 6) dodges.removeFirst();
    }

    /** The way the target has dodged at least twice of its last three, or STILL if it has no habit yet. */
    public Dodge habit() {
        int l = 0, r = 0, b = 0, in = 0, up = 0, n = 0;
        for (var it = dodges.descendingIterator(); it.hasNext() && n < 3; n++) {
            switch (it.next()) {
                case LEFT -> l++;
                case RIGHT -> r++;
                case BACK -> b++;
                case IN -> in++;
                case UP -> up++;
                default -> {}
            }
        }
        if (l >= 2) return Dodge.LEFT;
        if (r >= 2) return Dodge.RIGHT;
        if (b >= 2) return Dodge.BACK;
        if (in >= 2) return Dodge.IN;
        if (up >= 2) return Dodge.UP;
        return Dodge.STILL;
    }

    /**
     * Where to aim a move from {@code from} at the target: its own feet plus its motion over {@code leadTicks}, moved {@code habitShift} blocks toward
     * the side it habitually dodges to (none until it has a habit).
     */
    public Vec3 aim(Vec3 from, int leadTicks, double habitShift) {
        if (target == null) return from;
        Vec3 at = target.position().add(velocity.multiply(1, 0, 1).scale(leadTicks));
        Vec3 line = at.subtract(from).multiply(1, 0, 1);
        if (line.lengthSqr() < 1e-6) return at;
        Vec3 f = line.normalize(), r = new Vec3(-f.z, 0, f.x);
        return switch (habit()) {
            case LEFT -> at.subtract(r.scale(habitShift));
            case RIGHT -> at.add(r.scale(habitShift));
            case BACK -> at.add(f.scale(habitShift));
            case IN -> at.subtract(f.scale(habitShift * 0.6));
            default -> at;
        };
    }

    private static boolean underRoof(LivingEntity t) {
        if (t.level().canSeeSky(t.blockPosition().above())) return false;
        if (t.isInWater() && t.level().getFluidState(t.blockPosition().above()).is(FluidTags.WATER)) return false;     // under water is not under a roof
        return !(t instanceof Player p) || !p.isCreative();
    }
}
