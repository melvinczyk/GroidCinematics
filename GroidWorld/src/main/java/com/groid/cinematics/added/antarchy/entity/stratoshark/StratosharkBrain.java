package com.groid.cinematics.added.antarchy.entity.stratoshark;

import com.groid.cinematics.added.antarchy.brain.Mind;
import com.groid.cinematics.added.antarchy.brain.TargetRead;
import com.groid.cinematics.added.antarchy.fx.AntarchyProp;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: a Stratoshark's mind (docs/ANTARCHY_OVERHAUL.md: a pack of sky sharks). Sharks after the same target are a pack: the oldest is the bait
 * (it holds in front at eye level, snaps and throws its halo), the rest flank (they dive from the side the target is not looking at). Moves: the
 * dive (its own), Snap, Halo throw (its halo flies out as a spinning blade to where the target is going and comes back), Breach (from high above,
 * a vertical barrel-roll dive), Feeding spiral (three or more: the bait calls it; the pack winds down round the target in a tightening helix and
 * all bite at once) and, while there is blood (the target under half health, or just bitten), a frenzy: its cooldowns run twice as fast.
 */
final class StratosharkBrain {
    static final int NONE = 0, SNAP = 1, HALO = 2, BREACH = 3, SPIRAL = 4;

    private final StratosharkEntity s;
    final TargetRead read;
    final Mind mind;
    private @Nullable String forced;
    private int move = NONE, ticks, role = 0, packSize = 1, lastBlood = -1000;
    // halo
    private @Nullable AntarchyProp halo;
    private @Nullable Vec3 haloFrom, haloTo;
    private final Set<Integer> haloHit = new HashSet<>();
    // spiral
    private int spiralSlot, spiralOf;
    private double spiralPhase;
    private boolean bit;

    StratosharkBrain(StratosharkEntity shark) {
        this.s = shark;
        this.read = new TargetRead(shark);
        this.mind = new Mind(shark.getRandom(), 1.5);
        mind.runs(2, 3);
        mind.add("dive", r -> s.brainCanDive(r.target()) ? (role == 0 && packSize > 1 ? 1 : 4) + (onBlindSide() ? 4 : 0) : 0, r -> s.brainDive(r.target())).cooldown(30);
        mind.add("snap", r -> r.distance() <= 4.5 && r.target() != null && s.hasLineOfSight(r.target()) ? 3 + (role == 0 ? 3 : 0) : 0, r -> startSnap()).cooldown(26);
        // the halo is the bait's (or a lone shark's): four sharks all throwing halos was a firing line, not a pack (in game, 2026-11-11)
        mind.add("halo_throw", r -> canHalo(r) && (role == 0 || packSize == 1) ? 3 + (r.ranged() ? 3 : 0) + (r.fleeing() ? 2 : 0) : 0, r -> startHalo(r.target())).cooldown(140);
        mind.add("breach", r -> canBreach(r) ? 6 + (r.aloft() ? 3 : 0) : 0, r -> startBreach()).cooldown(100);
        mind.add("feeding_spiral", r -> role == 0 && packSize >= 3 && r.distance() < 16 ? 3 : 0, r -> callSpiral(r.target())).cooldown(400);
    }

    Set<String> moveNames() { return mind.names(); }

    boolean busy() { return move != NONE; }

    /** The pack's intent for the strafe: the bait holds in front, the flankers ride the blind side; repositioning climbs high (for a breach). */
    @Nullable
    Vec3 strafeGoal(LivingEntity t) {
        if (mind.intent() == Mind.Intent.REPOSITION) return t.position().add(0, 9, 0).add(read.blindSide(5).subtract(t.position()));
        if (role == 0 && packSize > 1) {
            Vec3 look = t.getViewVector(1).multiply(1, 0, 1);
            if (look.lengthSqr() < 1e-4) return null;
            return t.position().add(look.normalize().scale(5)).add(0, t.getEyeHeight(), 0);
        }
        if (role > 0) {
            Vec3 side = read.blindSide(6);
            double a = s.tickCount * 0.05 + role * 1.3;
            return side.add(Math.cos(a) * 2.5, 3 + Math.sin(a) * 1.5, Math.sin(a) * 2.5);
        }
        return null;
    }

    private boolean onBlindSide() {
        LivingEntity t = read.target();
        if (t == null) return false;
        Vec3 look = t.getViewVector(1).multiply(1, 0, 1);
        Vec3 to = s.position().subtract(t.position()).multiply(1, 0, 1);
        return look.lengthSqr() > 1e-4 && to.lengthSqr() > 1e-4 && look.normalize().dot(to.normalize()) < -0.2;
    }

    void tick(@Nullable LivingEntity target) {
        read.tick(target);
        mind.tick();
        if (target != null && (target.getHealth() < target.getMaxHealth() * 0.5F || s.tickCount - lastBlood < 60)) mind.tick();     // blood in the air: a frenzy
        if (target != null && s.tickCount % 20 == 0) regroup(target);
    }

    /** The pack: sharks within 24 blocks after the same target, oldest first. */
    private List<StratosharkEntity> pack(LivingEntity t) {
        List<StratosharkEntity> all = s.level().getEntitiesOfClass(StratosharkEntity.class, s.getBoundingBox().inflate(24), o -> o.isAlive() && o.getTarget() == t);
        all.sort(Comparator.comparingInt(o -> o.getId()));
        return all;
    }

    private void regroup(LivingEntity t) {
        List<StratosharkEntity> p = pack(t);
        packSize = p.size();
        role = Math.max(0, p.indexOf(s));
    }

    void blood() { lastBlood = s.tickCount; }

    boolean act(@Nullable LivingEntity target) {
        if (target == null || busy()) return false;
        String f = forced;
        forced = null;
        return mind.act(read, f) != null;
    }

    boolean force(String name) {
        if (!mind.names().contains(name) || s.getTarget() == null) return false;
        cancel();
        forced = name;
        return act(s.getTarget());
    }

    void hurt(DamageSource source, float dealt) {
        read.hurtBy(source, dealt);
        if (move == SPIRAL) {
            // struck out of the spiral: it peels away
            cancel();
            mind.recover(30);
        }
    }

    void tickMove(@Nullable LivingEntity t) {
        if (!(s.level() instanceof ServerLevel level)) return;
        ticks++;
        switch (move) {
            case SNAP -> tickSnap(level, t);
            case HALO -> tickHalo(level, t);
            case BREACH -> tickBreach(level, t);
            case SPIRAL -> tickSpiral(level, t);
            default -> cancel();
        }
    }

    void cancel() {
        if (move == HALO && halo != null && !halo.isRemoved()) {
            halo.discard();
            s.brainClip("halo_catch");
        }
        halo = null;
        move = NONE;
        ticks = 0;
        bit = false;
    }

    private void finish(int recover) {
        cancel();
        if (recover > 0) mind.recover(recover);
    }

    // ---- Snap

    private void startSnap() {
        move = SNAP;
        ticks = 0;
        s.brainClip("snap");
    }

    private void tickSnap(ServerLevel level, @Nullable LivingEntity t) {
        if (t != null) {
            s.brainFlyTo(t.getEyePosition(), 1.3);
            s.brainFace(t.position());
            if ((ticks == 4 || ticks == 8) && s.distanceToSqr(t) < 4.5 * 4.5 && s.hasLineOfSight(t)) {
                if (t.hurt(s.brainDamage(), s.brainAttackDamage() * 0.5F)) blood();
                level.playSound(null, s.getX(), s.getY(), s.getZ(), SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 1.0F, 1.4F);
            }
        }
        if (ticks >= 12) finish(4);
    }

    // ---- Halo throw

    private boolean canHalo(TargetRead r) {
        LivingEntity t = r.target();
        return t != null && r.distance() >= 5 && r.distance() <= 18 && s.hasLineOfSight(t);
    }

    private void startHalo(@Nullable LivingEntity t) {
        if (t == null) return;
        move = HALO;
        ticks = 0;
        haloHit.clear();
        s.brainClip("halo_throw");
        s.playSound(SoundEvents.TRIDENT_THROW, 1.2F, 1.4F);
    }

    private void tickHalo(ServerLevel level, @Nullable LivingEntity t) {
        if (t != null) s.brainFace(t.position());
        Vec3 head = s.position().add(0, 1.2, 0);
        if (ticks == 7) {
            haloFrom = head;
            haloTo = t != null ? read.aim(head, 14, 1.5).add(0, 1.0, 0) : head.add(s.getLookAngle().scale(10));
            halo = AntarchyProp.spawn(level, "stratoshark_halo", head, 0, 0, 1.5F, 60, s).play("~spin");
        }
        if (halo != null && haloFrom != null && haloTo != null && !halo.isRemoved()) {
            int out = 14, back = 20;
            int k = ticks - 7;
            Vec3 at;
            if (k <= out) at = haloFrom.lerp(haloTo, k / (double) out);
            else {
                at = haloTo.lerp(s.position().add(0, 1.2, 0), Math.min(1, (k - out) / (double) back));
                if (k == out + 1) haloHit.clear();          // it can cut again on the way back
            }
            halo.setPos(at.x, at.y, at.z);
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(1.0), s::brainFoe)) {
                if (haloHit.add(v.getId()) && v.hurt(s.brainDamage(), s.brainAttackDamage() * 0.6F)) {
                    blood();
                    level.sendParticles(ParticleTypes.CRIT, v.getX(), v.getY(0.6), v.getZ(), 8, 0.3, 0.3, 0.3, 0.2);
                }
            }
            if (k % 4 == 0) level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.6F, 1.8F);
            if (k >= out + back) {
                halo.discard();
                halo = null;
                s.brainClip("halo_catch");
                finish(8);
            }
        }
        if (ticks > 60) finish(8);
    }

    // ---- Breach

    private boolean canBreach(TargetRead r) {
        LivingEntity t = r.target();
        if (t == null || !s.hasLineOfSight(t)) return false;
        double up = s.getY() - t.getY();
        return up >= 5 && s.position().subtract(t.position()).horizontalDistance() <= 7;
    }

    private void startBreach() {
        move = BREACH;
        ticks = 0;
        bit = false;
        read.tell(s.position());
        s.brainClip("breach");
        s.playSound(SoundEvents.PHANTOM_SWOOP, 1.6F, 0.8F);
    }

    private void tickBreach(ServerLevel level, @Nullable LivingEntity t) {
        if (t == null) {
            finish(10);
            return;
        }
        if (ticks < 9) {
            s.brainFlyTo(s.position().add(0, 0.6, 0), 0.6);            // rears
            return;
        }
        Vec3 aim = read.aim(s.position(), 6, 1.0).add(0, t.getBbHeight() * 0.5, 0);
        Vec3 d = aim.subtract(s.position());
        s.setDeltaMovement(d.normalize().scale(1.6));
        s.hasImpulse = true;
        if (!bit && s.distanceToSqr(aim) < 2.6 * 2.6) {
            bit = true;
            read.resolve();
            if (t.hurt(s.brainDamage(), s.brainAttackDamage() * 1.4F)) {
                blood();
                t.setDeltaMovement(t.getDeltaMovement().add(0, -0.6, 0));
                t.hurtMarked = true;
            }
            level.sendParticles(ParticleTypes.CLOUD, s.getX(), s.getY(), s.getZ(), 12, 0.6, 0.6, 0.6, 0.1);
            level.playSound(null, s.getX(), s.getY(), s.getZ(), SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 1.6F, 0.6F);
            finish(16);
        }
        if (ticks > 30) {
            read.resolve();
            finish(20);
        }
    }

    // ---- Feeding spiral (the pack)

    private void callSpiral(@Nullable LivingEntity t) {
        if (t == null) return;
        List<StratosharkEntity> p = pack(t);
        for (int i = 0; i < p.size(); i++) p.get(i).brainJoinSpiral(i, p.size());
        level(t).playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.HOSTILE, 0.6F, 1.8F);
    }

    private static net.minecraft.world.level.Level level(LivingEntity t) { return t.level(); }

    void joinSpiral(int slot, int of) {
        cancel();
        move = SPIRAL;
        ticks = 0;
        spiralSlot = slot;
        spiralOf = Math.max(1, of);
        spiralPhase = 2 * Math.PI * slot / spiralOf;
        bit = false;
    }

    private void tickSpiral(ServerLevel level, @Nullable LivingEntity t) {
        if (t == null || !t.isAlive()) {
            finish(10);
            return;
        }
        int total = 40;
        if (ticks <= total) {
            double u = ticks / (double) total;
            double r = Mth.lerp(u, 8, 2.2), h = Mth.lerp(u, 7, 1.0);
            double a = spiralPhase + u * Math.PI * 3;
            Vec3 at = t.position().add(Math.cos(a) * r, h, Math.sin(a) * r);
            s.brainFlyTo(at, 1.5);
            s.brainFace(t.position());
            if (ticks % 10 == 0) level.sendParticles(ParticleTypes.CLOUD, s.getX(), s.getY(), s.getZ(), 2, 0.2, 0.2, 0.2, 0.02);
        } else if (!bit) {
            // all at once
            bit = true;
            s.brainClip("snap");
            s.brainFlyTo(t.getEyePosition(), 1.8);
            if (s.distanceToSqr(t) < 4.5 * 4.5 && t.hurt(s.brainDamage(), s.brainAttackDamage() * 0.8F)) blood();
        }
        if (ticks > total + 10) finish(20);
    }
}
