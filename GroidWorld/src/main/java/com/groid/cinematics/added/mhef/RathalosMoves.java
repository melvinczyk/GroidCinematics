package com.groid.cinematics.added.mhef;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID 0.258: Rathalos' moves that make things (docs/beasts/RATHALOS.md). Its fire is real: a fireball is a mass of fire round a magma core
 * ({@link BlockProp#jet}) that strikes what it hits and bursts into a wide patch of burning ground ({@link BlockProp#flame}); its breath is a stream
 * of such gouts swept with its jaws, every one leaving the ground it lands on burning; its
 * landings throw up the real ground ({@link BlockProp#debris}). Never particles alone. Timings are its clips' authored seconds at the move tempo
 * (1.7): {@link #T}.
 */
public final class RathalosMoves {
    private RathalosMoves() {}

    /** Authored seconds to ticks at the move tempo. */
    static int T(double s) {
        return (int) Math.round(s * 20 / 1.7);
    }

    /** One fireball (a mass of fire round a magma core) from its jaws at where its prey will be, turned {@code deg} off the line; it bursts into
     * burning ground. */
    static void spit(ServerLevel level, Mob mob, double deg, double size) {
        LivingEntity t = mob.getTarget();
        Vec3 m = AnjanathMoves.mouth(mob);
        Vec3 lead = t != null ? t.position().add(t.getDeltaMovement().multiply(1, 0, 1).scale(10)) : m.add(BeastBody.forward(mob).scale(14)).add(0, -3, 0);
        lob(level, mob, m, lead, deg, 1.5, (float) size);
        level.sendParticles(ParticleTypes.FLAME, m.x, m.y, m.z, 30, 0.5, 0.5, 0.5, 0.08);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, m.x, m.y, m.z, 8, 0.4, 0.4, 0.4, 0.02);
        level.playSound(null, BlockPos.containing(m), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.5F, 0.55F);
    }

    /** A mass of fire thrown from {@code from} to land at {@code to} (turned {@code deg}), at {@code speed} blocks a tick across the ground. */
    static void lob(ServerLevel level, Mob mob, Vec3 from, Vec3 to, double deg, double speed, float size) {
        Vec3 aim = to.subtract(from);
        double yaw = Math.atan2(aim.z, aim.x) + Math.toRadians(deg);
        double dist = Math.sqrt(aim.x * aim.x + aim.z * aim.z), time = Mth.clamp(dist / speed, 3, 40);
        double vh = dist / time, vy = (aim.y + 0.5 * 0.02 * time * time) / time;
        BlockProp.jet(level, mob, from, new Vec3(Math.cos(yaw) * vh, vy, Math.sin(yaw) * vh), size);
    }

    /** Its facing turned {@code deg} (+ to its right), on the ground plane. */
    static Vec3 dir(Mob mob, double deg) {
        double th = Math.toRadians(mob.yBodyRot), a = Math.toRadians(deg);
        Vec3 f = new Vec3(-Math.sin(th), 0, Math.cos(th)), r = new Vec3(-Math.cos(th), 0, -Math.sin(th));
        return f.scale(Math.cos(a)).add(r.scale(Math.sin(a)));
    }

    /** Fireball: one big fireball. */
    public static void fireball(Mob mob) {
        if (mob.level() instanceof ServerLevel level) spit(level, mob, 0, 2.4);
    }

    /** Backstep Fireball: a wingbeat carries it back (now), then it spits down at its prey (the impact). */
    public static void backstep(Mob mob) {
        Vec3 back = BeastBody.forward(mob).scale(-0.55);
        BeastKit.push(mob, new Vec3(back.x, 0.25, back.z), T(0.7));
        gust(mob, 7, 1.2);
    }

    /** Crown Inferno: three fireballs fanned left, centre, right (the impact is the first; the others on its clip's next two throws). */
    public static void crown(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        spit(level, mob, -22, 2.4);
        BeastKit.later(level, T(0.55), () -> { if (mob.isAlive()) spit(level, mob, 0, 2.4); });
        BeastKit.later(level, T(1.1), () -> { if (mob.isAlive()) spit(level, mob, 22, 2.4); });
        mob.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, T(1.4), 1, false, false));
    }

    /** Fire Breath: a stream of fire poured from its jaws as they sweep from its right to its left across the ground before it (its clip's
     * sweep): every gout strikes whoever it passes through and the ground it lands on burns. */
    public static void breath(Mob mob) {
        sweep(mob, T(0.9), 44, 5, 10);
    }

    /** Inferno Breath: the long, wide sweep: a whole arc of ground set burning. */
    public static void inferno(Mob mob) {
        sweep(mob, T(1.6), 57, 5, 14);
    }

    private static void sweep(Mob mob, int ticks, double arc, double near, double far) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        for (int k = 0; k < ticks; k++) {
            double a = arc - 2 * arc * k / Math.max(1, ticks - 1);
            BeastKit.later(level, 1 + k, () -> {
                if (!mob.isAlive()) return;
                Vec3 m = AnjanathMoves.mouth(mob);
                for (int j = 0; j < 2; j++) {
                    double d = near + level.random.nextDouble() * (far - near);
                    Vec3 to = mob.position().add(dir(mob, a + (level.random.nextDouble() - 0.5) * 8).scale(d));
                    lob(level, mob, m, to, 0, 1.1, 0.8F + level.random.nextFloat() * 0.3F);
                }
                level.sendParticles(ParticleTypes.FLAME, m.x, m.y, m.z, 6, 0.3, 0.3, 0.3, 0.05);
            });
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 3.0F, 0.4F);
        level.playSound(null, mob.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    // ---------------------------------------------------------------------------------------------------------------- the air

    /** Air Fireball: a big fireball down at its prey from the air. */
    public static void airFireball(Mob mob) {
        if (mob.level() instanceof ServerLevel level) spit(level, mob, 0, 2.8);
    }

    /** Fireball Barrage: three fireballs fanned across its prey in quick succession (its clip's three throws). */
    public static void barrage(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        for (int i = 0; i < 3; i++) {
            double deg = (i - 1) * 16;
            BeastKit.later(level, 1 + T(0.55) * i, () -> { if (mob.isAlive()) spit(level, mob, deg, 2.4); });
        }
    }

    /** Hellfire Rain (enraged): five fireballs hurled down all round its prey, one after another, closing the ways out. */
    public static void hellfire(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        Vec3 c = t != null ? t.position() : mob.position().add(0, -8, 0);
        double off = level.random.nextDouble() * Math.PI * 2;
        for (int i = 0; i < 5; i++) {
            double a = off + i * Math.PI * 2 / 5, r = i == 0 ? 0 : 5;
            Vec3 at = c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
            BeastKit.later(level, 1 + T(0.4) * i, () -> {
                if (!mob.isAlive()) return;
                Vec3 m = AnjanathMoves.mouth(mob);
                lob(level, mob, m, at, 0, 1.6, 2.6F);
                level.playSound(null, BlockPos.containing(m), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.5F, 0.5F);
            });
        }
    }

    /** Hover Gale: one enormous downstroke from the air: everyone under it within 12 is thrown down and out, the ground's dust and blocks with them. */
    public static void airGale(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        BlockPos g = AnjanathMoves.ground(level, mob.getX(), mob.getY() - 9, mob.getZ());
        double gy = g != null ? g.getY() + 1 : mob.getY() - 9;
        Vec3 c = new Vec3(mob.getX(), gy, mob.getZ());
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(12, 16, 12), q -> q.isAlive() && !q.isSpectator())) {
            Vec3 out = p.position().subtract(c).multiply(1, 0, 1);
            out = out.lengthSqr() < 0.01 ? BeastBody.forward(mob) : out.normalize();
            p.setDeltaMovement(out.x * 2.2, -0.6, out.z * 2.2);
            p.hurtMarked = true;
            hurt(mob, p, BeastDamage.Move.WAVE);
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
        }
        level.sendParticles(ParticleTypes.CLOUD, c.x, c.y + 0.3, c.z, 80, 6, 0.3, 6, 0.25);
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8, d = 3 + level.random.nextDouble() * 7;
            Vec3 o = new Vec3(Math.cos(a), 0, Math.sin(a));
            AnjanathMoves.fling(level, mob, c.x + o.x * d, c.z + o.z * d, o.scale(0.6).add(0, 0.3, 0), 0.5F);
        }
        level.playSound(null, BlockPos.containing(c), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 4.0F, 0.5F);
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, c, 30F, 0.7F, 12);
    }

    /** Blaze Down: it pours fire straight down as it wheels round (its clip's turn): a ring of burning ground round the spot beneath it. */
    public static void blaze(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        int from = T(0.45), to = T(2.5);
        Vec3 c0 = mob.position();
        for (int k = from; k < to; k++) {
            double a = Math.toRadians(-60 + 360.0 * (k - from) / (to - from)) + Math.toRadians(mob.yBodyRot);
            BeastKit.later(level, k, () -> {
                if (!mob.isAlive()) return;
                BlockPos g = AnjanathMoves.ground(level, c0.x, mob.getY() - 9, c0.z);
                double gy = g != null ? g.getY() + 1 : mob.getY() - 9;
                Vec3 at = new Vec3(c0.x + Math.cos(a) * 5, gy, c0.z + Math.sin(a) * 5);
                lob(level, mob, AnjanathMoves.mouth(mob), at, 0, 1.4, 1.0F);
            });
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 3.0F, 0.4F);
    }

    /** Sky Grab: if its talons closed on its prey (the impact), it is carried up clutched under it, poisoned, and dropped high above the ground. */
    public static void grab(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        if (t == null) return;
        Vec3 feet = mob.position().add(0, -1.2, 0);
        if (t.position().distanceTo(feet) > 5.5) return;   // missed: the pass goes on
        hurt(mob, t, BeastDamage.Move.GRAB);
        poison(t);
        int carry = T(2.6) - T(0.65);
        for (int k = 1; k <= carry; k++) {
            int tick = k;
            BeastKit.later(level, k, () -> {
                if (!mob.isAlive() || !t.isAlive()) return;
                Vec3 under = mob.position().add(0, -2.0, 0).add(BeastBody.forward(mob).scale(0.8));
                t.teleportTo(under.x, under.y, under.z);
                t.setDeltaMovement(Vec3.ZERO);
                t.hurtMarked = true;
                if (tick % 10 == 0) hurt(mob, t, BeastDamage.Move.COMBO);
                if (tick == carry) {   // let go
                    t.setDeltaMovement(BeastBody.forward(mob).scale(0.6).add(0, -0.4, 0));
                    level.playSound(null, mob.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 2.0F, 1.2F);
                }
            });
        }
        if (mob instanceof MhefRathalos r) r.carrying(carry);
    }

    /** Sky Scorch: the strafing run: for as long as its jaws pour (its clip, 0.45 to 2.2 s), fire rains on the ground under and ahead of it. */
    public static void scorch(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        int from = T(0.45), to = T(2.2);
        for (int k = from; k < to; k++) {
            BeastKit.later(level, k, () -> {
                if (!mob.isAlive()) return;
                Vec3 m = AnjanathMoves.mouth(mob);
                Vec3 ahead = mob.position().add(mob.getDeltaMovement().multiply(1, 0, 1).scale(8));
                BlockPos g = AnjanathMoves.ground(level, ahead.x, mob.getY() - 6, ahead.z);
                double gy = g != null ? g.getY() + 1 : mob.getY() - 8;
                for (int j = 0; j < 2; j++)
                    lob(level, mob, m, new Vec3(ahead.x + (level.random.nextDouble() - 0.5) * 4, gy, ahead.z + (level.random.nextDouble() - 0.5) * 4), 0, 1.4, 0.9F);
            });
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 3.0F, 0.4F);
    }

    /** Tail Slam: where the spiked club comes down the ground breaks and burns. */
    public static void tailSlam(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 tip = BeastKit.zone(mob, "tail_tip");
        if (tip == null) return;
        crash(mob, new Vec3(tip.x, mob.getY(), tip.z), 10, 2.5);
        BlockPos g = AnjanathMoves.ground(level, tip.x, mob.getY(), tip.z);
        if (g != null) BlockProp.flame(level, mob, new Vec3(tip.x, g.getY() + 1, tip.z), 1.6F, 90);
    }

    /** Talon Dive's impact: the ground broken round its feet, poison and fire on whoever is near. */
    public static void diveImpact(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        crash(mob, mob.position(), 18, 5);
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3;
            BlockProp.flame(level, mob, mob.position().add(Math.cos(a) * 3, 0, Math.sin(a) * 3), 1.0F, 80);
        }
    }

    /** A wingbeat's gust: everyone within {@code r} thrown out, and the ground's dust and loose blocks with them. */
    static void gust(Mob mob, double r, double k) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        for (Player p : level.getEntitiesOfClass(Player.class, mob.getBoundingBox().inflate(r, 3, r), q -> q.isAlive() && !q.isSpectator())) {
            Vec3 out = p.position().subtract(mob.position()).multiply(1, 0, 1);
            out = out.lengthSqr() < 0.01 ? BeastBody.forward(mob) : out.normalize();
            p.push(out.x * k, 0.35 * k, out.z * k);
            p.hurtMarked = true;
        }
        Vec3 c = mob.position();
        level.sendParticles(ParticleTypes.CLOUD, c.x, c.y + 0.3, c.z, 40, r * 0.4, 0.2, r * 0.4, 0.15);
        for (int i = 0; i < 8; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, d = 2 + level.random.nextDouble() * (r - 2);
            Vec3 o = new Vec3(Math.cos(a), 0, Math.sin(a));
            AnjanathMoves.fling(level, mob, c.x + o.x * d, c.z + o.z * d, o.scale(0.4 * k).add(0, 0.35, 0), 0.4F + level.random.nextFloat() * 0.3F);
        }
    }

    /** Wing Gale: the great downstroke. */
    public static void gale(Mob mob) {
        gust(mob, 11, 2.2);
        if (mob.level() instanceof ServerLevel level) level.playSound(null, mob.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 3.0F, 0.6F);
    }

    /** A heavy landing (the wing slam, the pounce, the backflip): the ground breaks and is thrown up round it. */
    static void crash(Mob mob, Vec3 c, int n, double r) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        for (int i = 0; i < n; i++) {
            double a = (i + level.random.nextDouble() * 0.6) * Math.PI * 2 / n, d = 1.5 + level.random.nextDouble() * r;
            Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a));
            AnjanathMoves.fling(level, mob, c.x + out.x * d, c.z + out.z * d, out.scale(0.15 + level.random.nextDouble() * 0.25).add(0, 0.5 + level.random.nextDouble() * 0.4, 0),
                    0.5F + level.random.nextFloat() * 0.5F);
        }
        level.playSound(null, BlockPos.containing(c), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.0F, 0.55F);
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, c, 30F, 0.6F, 10);
    }

    public static void wingSlam(Mob mob) {
        crash(mob, mob.position(), 18, 5);
    }

    /** Talon Pounce (the take-off): it lands talons first and the ground breaks. */
    public static void pounce(Mob mob) {
        if (mob.level() instanceof ServerLevel level)
            BeastKit.later(level, T(0.55), () -> { if (mob.isAlive()) crash(mob, mob.position().add(BeastBody.forward(mob).scale(2)), 12, 3.5); });
    }

    /** Flame Backflip: the club came over (the impact); as it lands it spits three fireballs in a fan, and the ground breaks where it comes down. */
    public static void backflip(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        BeastKit.later(level, T(0.55), () -> {
            if (!mob.isAlive()) return;
            crash(mob, mob.position(), 12, 4);
            for (int i = -1; i <= 1; i++) spit(level, mob, 18 * i, 2.0);
        });
    }

    // ---------------------------------------------------------------------------------------------------------------- Sky Dive

    private static final java.util.Map<java.util.UUID, Vec3> DIVE = new java.util.HashMap<>();

    /** Sky Dive, at its start: where its prey stands is marked; at the top of its leap (its clip carries it ~22 blocks up) it glides over the mark. */
    public static void skyStart(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        Vec3 to = t != null ? t.position() : mob.position().add(BeastBody.forward(mob).scale(10));
        DIVE.put(mob.getUUID(), to);
        BeastKit.later(level, T(0.8), () -> gust(mob, 9, 1.6));
        int glide = T(3.4) - T(2.3);
        BeastKit.later(level, T(2.3), () -> {
            if (!mob.isAlive()) return;
            LivingEntity q = mob.getTarget();
            Vec3 aim = q != null && q.isAlive() ? q.position() : DIVE.getOrDefault(mob.getUUID(), to);   // it adjusts at the top of its leap
            DIVE.put(mob.getUUID(), aim);
            Vec3 d = aim.subtract(mob.position()).multiply(1, 0, 1);
            BeastKit.push(mob, d.scale(1.0 / Math.max(1, glide)), glide);
        });
    }

    /** Sky Dive, the impact: talons first, burning: a crater of thrown ground, a ring of fire pillars, poison and fire on whoever is near. */
    public static void skyImpact(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        DIVE.remove(mob.getUUID());
        Vec3 c = mob.position();
        crash(mob, c, 24, 6);
        for (int i = 0; i < 10; i++) {
            double a = i * Math.PI / 5;
            Vec3 at = c.add(Math.cos(a) * 5, 0, Math.sin(a) * 5);
            BeastKit.later(level, 2 + i % 3, () -> {
                BlockPos g = AnjanathMoves.ground(level, at.x, mob.getY(), at.z);
                if (g != null) {
                    BlockProp.pillar(level, mob, new Vec3(at.x, g.getY() + 1, at.z), 0.9F, 30);
                    BlockProp.flame(level, mob, new Vec3(at.x, g.getY() + 1, at.z), 1.4F, 120);
                }
            });
        }
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(7, 3, 7), q -> q.isAlive() && !q.isSpectator())) {
            p.setSecondsOnFire(5);
            p.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
        }
    }

    /** Charging Bite: a driving step into each of its three snaps. */
    public static void rush(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        for (int k = 0; k < 3; k++)
            BeastKit.later(level, 1 + T(0.4) * k, () -> {
                LivingEntity t = mob.getTarget();
                Vec3 dir = t != null ? new Vec3(t.getX() - mob.getX(), 0, t.getZ() - mob.getZ()).normalize() : BeastBody.forward(mob);
                BeastKit.push(mob, dir.scale(0.8), 3);
            });
    }

    /** Its poisoned talons and tail spikes (Rathalos' poison). */
    public static void poison(LivingEntity v) {
        v.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
    }

    static boolean hurt(Mob mob, LivingEntity v, BeastDamage.Move m) {
        return mob.level() instanceof ServerLevel level && BeastDamage.hurtDirect(v, level.damageSources().mobAttack(mob), mob, m);
    }
}
