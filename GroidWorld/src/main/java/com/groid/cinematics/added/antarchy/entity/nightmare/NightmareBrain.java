package com.groid.cinematics.added.antarchy.entity.nightmare;

import com.groid.cinematics.added.antarchy.brain.Mind;
import com.groid.cinematics.added.antarchy.brain.Reach;
import com.groid.cinematics.added.antarchy.brain.Rig;
import com.groid.cinematics.added.antarchy.brain.TargetRead;
import com.groid.cinematics.added.antarchy.fx.AntarchyProp;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Nightmare's mind and its new moves (docs/ANTARCHY_OVERHAUL.md, the Nightmare: it comes from where you are not looking). The brain picks
 * every move by its fit to the {@link TargetRead}: the original bite and swoop, Night terror (its portal, from phase one, exiting in the target's blind
 * side ahead of where it is going), Hag ride (it drops onto the target from the air, pins it and bites twice; jumping throws it), Eclipse (its wings
 * close round the target as a cocoon of membrane, then the head lunges into the dark) and Tail spike (a target at its flank is skewered by the hooked
 * tail, hit where the tail's bones really are). Temperament: a stalker. A few moves, then it breaks off and circles to the target's blind side.
 * Server side; the entity keeps its states, clips and the original moves.
 */
final class NightmareBrain {
    static final double SCALE = 1.15;      // NightmareRenderer.withScale
    static final int LAG = 1;              // special_controller has no blend; the trigger reaches the client a tick late

    // brain moves (the entity's own: bite, swoop, portal)
    static final int NONE = 0, HAG_RIDE = 1, ECLIPSE = 2, TAIL = 3;
    // its special clips (NightmareEntity.specialAnimationTrigger)
    static final int ANIM_HAG_RIDE = 11, ANIM_ECLIPSE = 12, ANIM_TAIL_L = 13, ANIM_TAIL_R = 14;

    static final List<Reach.Pt> TAIL_PTS = List.of(new Reach.Pt("Tail", 0, 30, 24), new Reach.Pt("Tail2", 0, 32, 45), new Reach.Pt("Tail3", 0, 33, 66),
            new Reach.Pt("Tail3", 0, 38, 84));

    private final NightmareEntity n;
    final TargetRead read;
    final Mind mind;
    private final Reach reach;
    private @Nullable String forced;
    private int move = NONE, ticks, exposed;
    private float aimYaw = Float.NaN;

    // hag ride
    private int riderOn = -1, latchedAt, jumps;
    private boolean wasGrounded, rising;
    private float rideHurt;
    // eclipse
    private @Nullable AntarchyProp cocoon;
    private @Nullable Vec3 cocoonAt;
    private boolean caught;
    // tail
    private boolean tailLeft;

    NightmareBrain(NightmareEntity nightmare) {
        this.n = nightmare;
        this.read = new TargetRead(nightmare);
        this.mind = new Mind(nightmare.getRandom(), 1.2);
        this.reach = new Reach(nightmare, Rig.of("geo/antarchy/nightmare.geo.json", "animations/antarchy/nightmare.animation.json"), SCALE, LAG, "idle");
        mind.runs(2, 4);
        mind.add("bite", r -> n.brainCanBite(r.target()) ? 5 + (r.standingStill() ? 1 : 0) : 0, r -> n.brainBite(r.target())).cooldown(18)
                .then("tail_spike", 0.3);
        mind.add("swoop", r -> n.brainCanSwoop(r.target()) ? 3 + (r.fleeing() ? 3 : 0) + (r.ranged() ? 2 : 0) : 0, r -> n.brainSwoop()).cooldown(60)
                .then("hag_ride", 0.35);
        mind.add("night_terror", r -> n.brainCanPortal(r.target()) ? 2 + (r.ranged() ? 3 : 0) + (r.covered() ? 3 : 0) + (r.lookingAway() ? 0 : 2)
                + (n.isPhaseTwo() ? 2 : 0) : 0, r -> n.brainPortal(r.target())).cooldown(300);
        mind.add("hag_ride", r -> canRide(r) ? 5 + (r.standingStill() ? 3 : 0) + (r.shielding() ? 4 : 0) : 0, r -> startRide(r.target())).cooldown(220);
        mind.add("eclipse", r -> canEclipse(r) ? 3 + (r.shielding() ? 3 : 0) + (r.habit() != TargetRead.Dodge.STILL ? 2 : 0) : 0,
                r -> startEclipse(r.target())).cooldown(260).then("bite", 0.5);
        mind.add("tail_spike", r -> tailFits(r) ? (r.bearing() == TargetRead.Bearing.FRONT ? 1 : 8) : 0, r -> startTail(r.target())).cooldown(50)
                .then("bite", 0.4);
    }

    Set<String> moveNames() { return mind.names(); }

    boolean busy() { return move != NONE; }

    boolean exposed() { return exposed > 0; }

    /** Hag ride: it sits on the target, not on the ground. */
    boolean holdsAir() { return move == HAG_RIDE; }

    /** The tail lash spins the body into the blow: a target at its side or behind is in reach. */
    private static final int TAIL_TURN = 150;

    float aimYaw() { return aimYaw; }

    void tick(@Nullable LivingEntity target) {
        read.tick(target);
        mind.tick();
        if (exposed > 0) exposed--;
        mind.temperature(n.isPhaseTwo() ? 1.6 : 1.2);
    }

    /** From the entity's goals when it could start something: true if the brain started a move. */
    boolean act(@Nullable LivingEntity target) {
        if (target == null || busy()) return false;
        String f = forced;
        forced = null;
        if (mind.act(read, f) != null) return true;
        // nothing fits: close in, it squares up to the target instead of standing beside it (in-game 2026-11-10)
        if (read.distance() < 7 && mind.intent() == Mind.Intent.PRESS) n.brainFace(target, 14);
        return false;
    }

    boolean force(String name) {
        LivingEntity t = n.getTarget();
        if (!mind.names().contains(name) || t == null) return false;
        n.brainCancel();
        clear();
        forced = name;
        return act(t);
    }

    void hurt(DamageSource source, float dealt) {
        read.hurtBy(source, dealt);
        if (move == HAG_RIDE && riderOn >= 0 && (rideHurt += dealt) >= n.getMaxHealth() * 0.06F) throwOff();
    }

    /** The current brain move, one tick (the entity calls this instead of its own attack ticks while {@link #busy()}). */
    void tickMove(@Nullable LivingEntity target) {
        if (!(n.level() instanceof ServerLevel level)) return;
        ticks++;
        switch (move) {
            case HAG_RIDE -> tickRide(level, target);
            case ECLIPSE -> tickEclipse(level, target);
            case TAIL -> tickTail(level, target);
            default -> clear();
        }
    }

    void clear() {
        if (cocoon != null && !cocoon.isRemoved()) cocoon.play("open").life(cocoon.tickCount + 12);
        cocoon = null;
        cocoonAt = null;
        riderOn = -1;
        move = NONE;
        ticks = 0;
        aimYaw = Float.NaN;
        reach.reset();
    }

    private void finish(int recover) {
        clear();
        n.brainClearClip();
        if (recover > 0) mind.recover(recover);
    }

    // ---- Hag ride: it drops onto the target's back from the air, holds it down and bites twice; three jumps or a hard hit throw it

    private boolean canRide(TargetRead r) {
        LivingEntity t = r.target();
        if (t == null || !t.onGround() || r.covered() || t.isPassenger()) return false;
        double above = n.getY() - t.getY();
        double h = Math.sqrt(n.position().subtract(t.position()).horizontalDistanceSqr());
        // from the air above, or a leap from the target's own level (it rises, then drops on it)
        return above >= -1 && above <= 12 && h >= (above >= 2 ? 0 : 4) && h <= 12;
    }

    private void startRide(@Nullable LivingEntity t) {
        if (t == null) return;
        move = HAG_RIDE;
        ticks = 0;
        riderOn = -1;
        jumps = 0;
        rideHurt = 0;
        rising = n.getY() < t.getY() + 2;
        read.tell(n.position());
        n.brainFlap(1.4F);
    }

    private Vec3 saddle(LivingEntity t) {
        return t.position().add(0, t.getBbHeight() * 0.55, 0);
    }

    private void tickRide(ServerLevel level, @Nullable LivingEntity t) {
        if (t == null || !t.isAlive()) {
            finish(20);
            return;
        }
        if (riderOn < 0 && rising) {
            // the leap: up over the target before the drop
            Vec3 over = t.position().add(0, 5, 0);
            n.setDeltaMovement(over.subtract(n.position()).scale(0.2).add(0, 0.25, 0));
            n.hasImpulse = true;
            n.brainFace(t, 20);
            if (n.getY() >= t.getY() + 4 || ticks >= 10) {
                rising = false;
                ticks = 0;
            }
            return;
        }
        if (riderOn < 0) {
            // the drop: onto where the target will be
            Vec3 aim = read.aim(n.position(), 6, 1.5).add(0, t.getBbHeight() * 0.55, 0);
            Vec3 to = aim.subtract(n.position());
            n.brainFace(t, 30);
            n.setDeltaMovement(to.scale(Math.min(1.0, 0.22 + ticks * 0.04)));
            n.hasImpulse = true;
            if (ticks >= 4 && n.distanceToSqr(saddle(t)) < 3.2 * 3.2 && n.brainCanHit(t)) {
                read.resolve();
                riderOn = t.getId();
                latchedAt = ticks;
                wasGrounded = t.onGround();
                n.brainClip(ANIM_HAG_RIDE);
                level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 1.4F, 0.6F);
                t.hurt(n.brainDamage(), n.brainAttackDamage() * 0.5F);
            } else if (ticks > 16) {
                read.resolve();
                // missed: it hits the ground hard and is open
                level.sendParticles(ParticleTypes.CLOUD, n.getX(), n.getY(), n.getZ(), 12, 1.2, 0.2, 1.2, 0.02);
                exposed = 30;
                finish(30);
            }
            return;
        }
        // riding: on its back, the target held where it stands
        int held = ticks - latchedAt;
        Vec3 seat = saddle(t);
        n.setPos(seat.x, seat.y, seat.z);
        n.setDeltaMovement(Vec3.ZERO);
        n.brainFace(t, 8);
        Vec3 v = t.getDeltaMovement();
        boolean jumped = wasGrounded && !t.onGround() && v.y > 0.2;
        wasGrounded = t.onGround();
        if (jumped && ++jumps >= 3) {
            throwOff();
            return;
        }
        t.setDeltaMovement(0, Math.min(0, v.y), 0);
        t.hurtMarked = true;
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 4, 5, false, false, false));
        if (held == 15 + LAG || held == 31 + LAG) {
            if (t.hurt(n.brainDamage(), n.brainAttackDamage() * 0.85F)) n.brainStrikeEffects(t);
            n.brainBiteSound();
            sparks(level, t.getX(), t.getY(0.7), t.getZ(), 5);
        }
        if (held >= 46) {
            // done: it kicks off and climbs
            n.brainKnock(t, 0.9, 0.2);
            n.setDeltaMovement(0, 0.6, 0);
            n.hasImpulse = true;
            finish(10);
        }
    }

    private void throwOff() {
        n.setDeltaMovement(n.getRandom().nextGaussian() * 0.3, 0.7, n.getRandom().nextGaussian() * 0.3);
        n.hasImpulse = true;
        n.level().playSound(null, n.getX(), n.getY(), n.getZ(), SoundEvents.PHANTOM_HURT, SoundSource.HOSTILE, 1.5F, 0.5F);
        exposed = 40;
        finish(40);
    }

    // ---- Eclipse: its wings close round the target as a cocoon; walk out before it shuts, or the head comes through the dark

    private boolean canEclipse(TargetRead r) {
        LivingEntity t = r.target();
        if (t == null || !t.onGround() || r.distance() > 10 || r.distance() < 2) return false;
        // room for the shell: four blocks clear over the target
        return n.level().noCollision(t, t.getBoundingBox().expandTowards(0, 3, 0).inflate(1.2, 0, 1.2));
    }

    private void startEclipse(@Nullable LivingEntity t) {
        if (t == null) return;
        move = ECLIPSE;
        ticks = 0;
        caught = false;
        cocoonAt = read.aim(n.position(), 4, 1.0);
        cocoonAt = new Vec3(cocoonAt.x, t.getY(), cocoonAt.z);
        read.tell(n.position());
        n.brainClip(ANIM_ECLIPSE);
    }

    private void tickEclipse(ServerLevel level, @Nullable LivingEntity t) {
        if (cocoonAt == null) {
            finish(10);
            return;
        }
        Vec3 c = cocoonAt;
        // stand off three and a half blocks from the shell, facing it: the wings close round it in the clip
        Vec3 back = n.position().subtract(c).multiply(1, 0, 1);
        if (back.lengthSqr() < 1e-4) back = new Vec3(0, 0, 1);
        Vec3 spot = c.add(back.normalize().scale(3.5));
        if (ticks < 12) {
            n.setDeltaMovement(spot.subtract(n.position()).scale(0.25).add(0, n.brainFlying() ? 0 : -0.05, 0));
            n.hasImpulse = true;
        } else n.setDeltaMovement(n.getDeltaMovement().scale(0.5));
        n.brainFaceAt(c, 20);
        if (ticks == 6) {
            cocoon = AntarchyProp.spawn(level, "nightmare_cocoon", c, n.getRandom().nextFloat() * 360, 0, 1, 60, n).play("close").fade(10);
            level.playSound(null, c.x, c.y, c.z, SoundEvents.PHANTOM_FLAP, SoundSource.HOSTILE, 2.0F, 0.5F);
        }
        if (ticks == 20) {
            read.resolve();
            for (LivingEntity v : inside(c, 2.4)) {
                caught = true;
                v.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0));
                v.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0));
            }
            level.playSound(null, c.x, c.y, c.z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.0F, 0.6F);
        }
        if (ticks > 20 && ticks < 28) {
            // shut: the membrane holds them in
            for (LivingEntity v : inside(c, 3.0)) {
                Vec3 off = v.position().subtract(c).multiply(1, 0, 1);
                if (off.lengthSqr() > 1.9 * 1.9) {
                    v.setDeltaMovement(off.normalize().scale(-0.3).add(0, v.getDeltaMovement().y, 0));
                    v.hurtMarked = true;
                }
            }
        }
        if (ticks == 26 + LAG) {
            for (LivingEntity v : inside(c, 2.4))
                if (v.hurt(n.brainDamage(), n.brainAttackDamage() * 1.3F)) {
                    n.brainStrikeEffects(v);
                    sparks(level, v.getX(), v.getY(0.6), v.getZ(), 8);
                }
            n.brainBiteSound();
            level.sendParticles(ParticleTypes.SQUID_INK, c.x, c.y + 1.5, c.z, 30, 1.0, 1.0, 1.0, 0.05);
            if (cocoon != null) cocoon.play("open").life(cocoon.tickCount + 12);
            cocoon = null;
        }
        if (ticks >= 36) {
            if (!caught) exposed = 24;           // it shut on nothing: its head is down in the empty shell
            finish(caught ? 6 : 24);
        }
    }

    private static void sparks(ServerLevel level, double x, double y, double z, int count) {
        level.sendParticles(com.groid.cinematics.added.antarchy.fx.AntarchyParticles.BLACK_SPARK, x, y, z, count, 0.45, 0.4, 0.45, 0.02);
    }

    private List<LivingEntity> inside(Vec3 c, double r) {
        return n.level().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(c, c).inflate(r, 0, r).expandTowards(0, 4, 0),
                e -> e != n && n.brainFoe(e) && e.position().subtract(c).horizontalDistanceSqr() <= r * r);
    }

    // ---- Tail spike: the hooked tail whips round the far side and skewers a target at its flank

    private boolean tailFits(TargetRead r) {
        LivingEntity t = r.target();
        if (t == null || r.distance() > 9 || n.brainFlying()) return false;
        return !Double.isNaN(reach.bestTurn(t, "tail_spike_l", TAIL_PTS, 0.4, 0.62, 1.6, TAIL_TURN))
                || !Double.isNaN(reach.bestTurn(t, "tail_spike_r", TAIL_PTS, 0.4, 0.62, 1.6, TAIL_TURN));
    }

    private void startTail(@Nullable LivingEntity t) {
        if (t == null) return;
        double l = reach.bestTurn(t, "tail_spike_l", TAIL_PTS, 0.4, 0.62, 1.6, TAIL_TURN), r = reach.bestTurn(t, "tail_spike_r", TAIL_PTS, 0.4, 0.62, 1.6, TAIL_TURN);
        tailLeft = !Double.isNaN(l) && (Double.isNaN(r) || Math.abs(l) <= Math.abs(r));
        double turn = tailLeft ? l : r;
        aimYaw = n.yBodyRot + (float) (Double.isNaN(turn) ? 0 : turn);
        move = TAIL;
        ticks = 0;
        reach.reset();
        read.tell(n.position());
        n.brainClip(tailLeft ? ANIM_TAIL_L : ANIM_TAIL_R);
        n.playSound(SoundEvents.PHANTOM_SWOOP, 1.4F, 0.6F);
    }

    private void tickTail(ServerLevel level, @Nullable LivingEntity t) {
        n.setDeltaMovement(n.getDeltaMovement().multiply(0.6, 1, 0.6));
        if (!Float.isNaN(aimYaw) && ticks <= 8 + LAG) n.brainYaw(Mth.approachDegrees(n.getYRot(), aimYaw, 22));     // the spin into the lash
        String clip = tailLeft ? "tail_spike_l" : "tail_spike_r";
        if (ticks == 8 + LAG) read.resolve();
        if (ticks >= 7 + LAG && ticks <= 13 + LAG) {
            for (LivingEntity v : reach.sweep(clip, TAIL_PTS, ticks, 1.6, n::brainFoe)) {
                if (v.hurt(n.brainDamage(), n.brainAttackDamage() * 0.9F)) {
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2));
                    n.brainKnock(v, 1.1, 0.25);
                    sparks(level, v.getX(), v.getY(0.6), v.getZ(), 4);
                    level.playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.TRIDENT_HIT, SoundSource.HOSTILE, 1.2F, 0.7F);
                }
            }
        }
        if (ticks >= 22) finish(4);
    }
}
