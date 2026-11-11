package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.brain.Mind;
import com.groid.cinematics.added.antarchy.brain.Reach;
import com.groid.cinematics.added.antarchy.brain.Rig;
import com.groid.cinematics.added.antarchy.brain.TargetRead;
import com.groid.cinematics.added.antarchy.fx.AntarchyProp;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Hercules Beetle's mind and its new moves (docs/ANTARCHY_OVERHAUL.md: a wrestler; it does not hit you, it moves you). The brain picks
 * its horn bite and its charge (the original moves), and: Horn lift (the horns dip under the target, shut on it, and the beetle rears and flicks
 * it back over itself), Wingcase gale (the cases snap open and the wings beat a cone of wind that shoves everything in front away and turns arrows
 * back: its answer to being shot at) and Drop (it flies up over a target that climbs or keeps away and drops its whole body on it; the ground
 * cracks in a star). Temperament: patient until it commits, then two moves back to back.
 */
final class HerculesBeetleBrain {
    static final double SCALE = 1.0;
    static final int LAG = 1;

    static final int NONE = 0, LIFT = 1, GALE = 2, DROP = 3;

    static final List<Reach.Pt> HORNS = List.of(new Reach.Pt("head", 0, 24, -38), new Reach.Pt("upper_mandibule", 0, 45, -70),
            new Reach.Pt("upper_mandibule", 0, 55, -100), new Reach.Pt("lower_mandibule", 0, 18, -90));

    private final HerculesBeetleEntity h;
    final TargetRead read;
    final Mind mind;
    private final Reach reach;
    private @Nullable String forced;
    private int move = NONE, ticks, exposed;
    private float aimYaw = Float.NaN;
    // lift
    private int heldId = -1;
    // drop
    private boolean falling, rising;
    private @Nullable AntarchyProp gale;

    HerculesBeetleBrain(HerculesBeetleEntity beetle) {
        this.h = beetle;
        this.read = new TargetRead(beetle);
        this.mind = new Mind(beetle.getRandom(), 0.9);
        this.reach = new Reach(beetle, Rig.of("geo/antarchy/hercules_beetle.geo.json", "animations/antarchy/hercules_beetle.animation.json"), SCALE, LAG, "idle");
        mind.runs(2, 3);
        mind.add("bite", r -> h.brainCanBite(r.target()) ? 4 : 0, r -> h.brainBite(r.target())).cooldown(18).then("horn_lift", 0.3);
        mind.add("charge", r -> h.brainCanCharge(r.target()) ? 3 + (r.fleeing() ? 3 : 0) + (r.ranged() ? 2 : 0) : 0, r -> h.brainCharge(r.target())).cooldown(160);
        mind.add("horn_lift", r -> canLift(r) ? 4 + (r.standingStill() ? 2 : 0) + (r.shielding() ? 4 : 0) : 0, r -> startLift(r.target())).cooldown(140)
                .then("charge", 0.5);
        mind.add("gale", r -> canGale(r) ? 3 + (r.ranged() ? 5 : 0) + (r.fleeing() ? 2 : 0) : 0, r -> startGale(r.target())).cooldown(220).then("charge", 0.7);
        mind.add("drop", r -> canDrop(r) ? 3 + (r.aloft() ? 5 : 0) + (r.covered() ? 0 : 1) + (r.standingStill() ? 2 : 0) : 0, r -> startDrop(r.target()))
                .cooldown(260);
    }

    Set<String> moveNames() { return mind.names(); }

    boolean busy() { return move != NONE; }

    boolean exposed() { return exposed > 0; }

    /** Rising for the drop: it holds itself in the air. */
    boolean holdsAir() { return move == DROP && rising; }

    void tick(@Nullable LivingEntity target) {
        read.tick(target);
        mind.tick();
        if (exposed > 0) exposed--;
    }

    boolean act(@Nullable LivingEntity target) {
        if (target == null || busy()) return false;
        String f = forced;
        forced = null;
        return mind.act(read, f) != null;
    }

    boolean force(String name) {
        if (!mind.names().contains(name) || h.getTarget() == null) return false;
        cancel();
        forced = name;
        return act(h.getTarget());
    }

    void hurt(DamageSource source, float dealt) {
        read.hurtBy(source, dealt);
    }

    void tickMove(@Nullable LivingEntity target) {
        if (!(h.level() instanceof ServerLevel level)) return;
        ticks++;
        switch (move) {
            case LIFT -> tickLift(level, target);
            case GALE -> tickGale(level, target);
            case DROP -> tickDrop(level, target);
            default -> cancel();
        }
    }

    void cancel() {
        if (gale != null && !gale.isRemoved()) gale.discard();
        gale = null;
        move = NONE;
        ticks = 0;
        heldId = -1;
        falling = rising = false;
        aimYaw = Float.NaN;
        reach.reset();
    }

    private void finish(int recover) {
        cancel();
        if (recover > 0) mind.recover(recover);
    }

    // ---- Horn lift

    private boolean canLift(TargetRead r) {
        LivingEntity t = r.target();
        return t != null && !h.isFlying() && r.edge() <= 4.5 && !r.aloft() && !t.isPassenger() && t.getBbWidth() < 1.5 && r.bearing() == TargetRead.Bearing.FRONT;
    }

    private void startLift(@Nullable LivingEntity t) {
        if (t == null) return;
        move = LIFT;
        ticks = 0;
        heldId = -1;
        reach.reset();
        Vec3 to = t.position().subtract(h.position());
        aimYaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90F;
        read.tell(h.position());
        h.brainClip("horn_lift");
        h.playSound(SoundEvents.RAVAGER_ATTACK, 1.2F, 0.8F);
    }

    private Vec3 hornGrip() {
        Vec3[] p = reach.now("horn_lift", HORNS, ticks, Map.of());
        return p[1].add(p[3]).scale(0.5);
    }

    private void tickLift(ServerLevel level, @Nullable LivingEntity t) {
        h.brainStop();
        if (ticks <= 6 + LAG && !Float.isNaN(aimYaw)) h.brainYaw(Mth.approachDegrees(h.getYRot(), aimYaw, 14));
        if (heldId < 0 && ticks >= 6 + LAG && ticks <= 10 + LAG) {
            for (LivingEntity v : reach.sweep("horn_lift", HORNS, ticks, 1.6, h::brainFoe)) {
                if (v.isPassenger() || v.getBbWidth() >= 1.5) continue;
                heldId = v.getId();
                read.resolve();
                level.playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.7F, 0.6F);
                v.hurt(h.brainDamage(), h.brainAttackDamage() * 0.35F);
                break;
            }
            if (heldId < 0 && ticks == 10 + LAG) {
                read.resolve();
                exposed = 14;
                finish(16);
                return;
            }
        }
        if (heldId >= 0) {
            if (!(level.getEntity(heldId) instanceof LivingEntity v) || !v.isAlive()) {
                finish(8);
                return;
            }
            if (ticks < 20 + LAG) {
                Vec3 grip = hornGrip().subtract(0, v.getBbHeight() * 0.5, 0);
                v.setDeltaMovement(grip.subtract(v.position()).scale(0.6));
                v.hurtMarked = true;
                v.fallDistance = 0;
            } else if (ticks == 20 + LAG) {
                // the flick: over its back
                Vec3 back = Vec3.directionFromRotation(0, h.getYRot()).scale(-1.3);
                v.setDeltaMovement(back.x, 1.05, back.z);
                v.hurtMarked = true;
                v.hurt(h.brainDamage(), h.brainAttackDamage() * 0.7F);
                level.playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.HOSTILE, 1.6F, 0.6F);
                heldId = -1;
            }
        }
        if (ticks >= 32) finish(6);
    }

    // ---- Wingcase gale

    private boolean canGale(TargetRead r) {
        LivingEntity t = r.target();
        return t != null && r.distance() >= 5 && r.distance() <= 20 && h.hasLineOfSight(t);
    }

    private void startGale(@Nullable LivingEntity t) {
        if (t == null) return;
        move = GALE;
        ticks = 0;
        Vec3 to = t.position().subtract(h.position());
        aimYaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90F;
        h.brainClip("gale");
        h.playSound(SoundEvents.ELYTRA_FLYING, 2.0F, 0.6F);
    }

    private void tickGale(ServerLevel level, @Nullable LivingEntity t) {
        h.brainStop();
        if (t != null && ticks < 30) {
            Vec3 to = t.position().subtract(h.position());
            aimYaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90F;
        }
        if (!Float.isNaN(aimYaw)) h.brainYaw(Mth.approachDegrees(h.getYRot(), aimYaw, 4));
        Vec3 f = Vec3.directionFromRotation(0, h.getYRot());
        Vec3 mouth = h.position().add(f.scale(2.0)).add(0, 1.2, 0);
        if (ticks == 8) gale = AntarchyProp.spawn(level, "hercules_gale", mouth, h.getYRot(), 0, 1.6F, 26, h).play("~blow").seeThrough().fade(6);
        if (gale != null && !gale.isRemoved()) {
            gale.setPos(mouth.x, mouth.y, mouth.z);
            gale.face(h.getYRot(), 0);
        }
        if (ticks >= 8 && ticks <= 30) {
            // the cone: 18 blocks, about 35 degrees either side
            AABB box = new AABB(mouth, mouth).inflate(18, 5, 18);
            for (Entity e : level.getEntities(h, box, e -> e != h && !(e instanceof AntarchyProp))) {
                Vec3 d = e.position().subtract(h.position());
                double dist = d.horizontalDistance();
                if (dist < 0.5 || dist > 18) continue;
                double cos = (d.x * f.x + d.z * f.z) / dist;
                if (cos < 0.82) continue;
                double push = 0.22 * (1 - dist / 22);
                if (e instanceof Projectile p) {
                    // shots fired into the wind go back the way they came
                    Vec3 v = p.getDeltaMovement();
                    if (v.dot(f) < 0) {
                        p.setDeltaMovement(v.scale(-0.8));
                        p.setOwner(h);
                    }
                    continue;
                }
                if (e instanceof LivingEntity le && !h.brainFoe(le)) continue;
                e.setDeltaMovement(e.getDeltaMovement().add(f.x * push, 0.02, f.z * push));
                e.hurtMarked = true;
                if (e instanceof LivingEntity le && ticks % 8 == 0) le.fallDistance = 0;
            }
            if (ticks % 4 == 0) level.sendParticles(ParticleTypes.CLOUD, mouth.x, mouth.y, mouth.z, 4, 1.0, 0.6, 1.0, 0.25);
        }
        if (ticks >= 36) finish(10);
    }

    // ---- Drop

    private boolean canDrop(TargetRead r) {
        LivingEntity t = r.target();
        if (t == null || r.distance() > 22 || r.covered()) return false;
        return r.aloft() || r.height() > 2.5 || (r.distance() >= 7 && (r.fleeing() || r.standingStill()));
    }

    private void startDrop(@Nullable LivingEntity t) {
        if (t == null) return;
        move = DROP;
        ticks = 0;
        rising = true;
        falling = false;
        h.brainSetFlying(true);
        h.playSound(SoundEvents.ELYTRA_FLYING, 1.6F, 1.2F);
    }

    private void tickDrop(ServerLevel level, @Nullable LivingEntity t) {
        if (t == null || !t.isAlive()) {
            finish(10);
            return;
        }
        if (rising) {
            // up over where the target will be
            Vec3 over = read.aim(h.position(), 10, 1.0).add(0, 8, 0);
            Vec3 to = over.subtract(h.position());
            h.setDeltaMovement(to.scale(0.16).add(0, 0.04, 0));
            h.hasImpulse = true;
            h.brainYaw(Mth.approachDegrees(h.getYRot(), (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90F, 10));
            if ((to.horizontalDistance() < 1.5 && Math.abs(to.y) < 2.0) || ticks > 40) {
                rising = false;
                ticks = 0;
                read.tell(h.position());
                h.brainClip("drop");
            }
            return;
        }
        if (ticks < 9 + LAG) {
            h.setDeltaMovement(h.getDeltaMovement().scale(0.5));          // hangs, folds its wings
            return;
        }
        if (!falling) {
            falling = true;
            h.brainSetFlying(false);
            h.setDeltaMovement(0, -1.6, 0);
            h.hasImpulse = true;
        }
        h.setDeltaMovement(h.getDeltaMovement().multiply(0.2, 1, 0.2).add(0, -0.25, 0));
        if (h.onGround() || ticks > 60) land(level);
    }

    private void land(ServerLevel level) {
        read.resolve();
        AntarchyProp.spawn(level, "hercules_fracture", h.position(), h.getRandom().nextFloat() * 360, 0, 1.3F, 60, h).play("burst>sink").fade(10);
        BlockState under = level.getBlockState(h.blockPosition().below());
        if (!under.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, under), h.getX(), h.getY() + 0.3, h.getZ(), 60, 3, 0.3, 3, 0.2);
        level.playSound(null, h.getX(), h.getY(), h.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.6F, 0.6F);
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, h.getBoundingBox().inflate(4.5, 1.5, 4.5), h::brainFoe)) {
            double d = v.distanceTo(h);
            boolean under2 = d < 2.6;
            if (v.hurt(h.brainDamage(), h.brainAttackDamage() * (under2 ? 1.1F : 0.5F))) {
                Vec3 out = v.position().subtract(h.position()).multiply(1, 0, 1);
                if (out.lengthSqr() < 1e-4) out = new Vec3(0, 0, 1);
                v.setDeltaMovement(out.normalize().scale(0.8).add(0, under2 ? 0.5 : 0.75, 0));
                v.hurtMarked = true;
            }
        }
        exposed = 30;                 // it lands heavy: a moment to hit it
        finish(30);
    }
}
