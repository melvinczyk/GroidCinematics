package com.groid.cinematics.openhand.mob;

import com.groid.cinematics.openhand.HandFx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>The Called Thing.</b> What a half-finished rite drags through (strength 4-6): Metus Oblita's Flayer in the cult's crimson and gold, Azazel's wings on its back and
 * the Gehinnom Guard's ring for a halo (tools/gen_ladder_bodies.py). Quick, long-armed, never where you left it: Paimon's way of fighting, smaller and closer. Its
 * plain blow is a bash. Its workings, every one shown first (gold where it will land, crimson as it lands):
 * <ul>
 * <li><b>The Flaying</b>: three cuts, each a fan re-aimed at you; the third throws.</li>
 * <li><b>The Rake</b>: two fans crossed, left then right, in under a second.</li>
 * <li><b>The Red Rush</b>: a gold line through you; it runs it. Twice, three times once awake.</li>
 * <li><b>Severing Steps</b> (if you keep away): gone, and at your side with a fan drawn; three times (four awake), a different side each time.</li>
 * <li><b>Dragged Through</b>: a crimson ring where you are going; it sinks into the ground and comes up in it.</li>
 * <li><b>The Hook</b>: a gold line to whoever keeps far; they are hauled in and slowed.</li>
 * <li><b>The Spin</b>: a ring about it, two turns, everything near drawn in between them.</li>
 * <li><b>The Horizon Cut</b>: a half-circle at the ground before it; it cuts whoever is standing on the ground. Jump it.</li>
 * <li><b>The Snatch</b>: whoever hangs over it is met in the air and struck down.</li>
 * </ul>
 * At half its life <b>the Unbinding</b>: it howls, untouchable, and the ground about it bursts; after it, quicker, and two more:
 * <ul>
 * <li><b>Phantom Rakes</b>: lines of ash cross where you stand, and its cuts run them one after another.</li>
 * <li><b>The Pounce</b>: it sinks out of sight; a ring follows you, stops, and it comes up through it. Twice.</li>
 * </ul>
 */
public final class CalledThing extends LadderBoss {
    private final Working unbinding;

    public CalledThing(EntityType<? extends Monster> type, Level level) {
        super(type, level, "called_thing", "rise", 35, "death", 24);
        add(new Flaying());
        add(new Rake());
        add(new Rush());
        add(new Steps());
        add(new Through());
        add(new Hook());
        add(new Spin());
        add(new Horizon());
        add(snatch("snatch", "leap"));
        add(new Phantoms());
        add(new Pounce());
        unbinding = new Unbinding();
    }

    public static AttributeSupplier.Builder attributes() {
        return stats(3200, 16, 26, 0.36).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, false));
    }

    @Override
    protected String[] moves() {
        return new String[]{"bash", "attack", "sweep", "lunge", "rake", "leap", "howl", "burrow"};
    }

    @Override
    protected Working awakening() {
        return unbinding;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit) act("bash");
        return hit;
    }

    private static final double CUT_R = 6, CUT_HALF = Math.toRadians(55);

    /** Three cuts, each re-aimed and shown for a wind-up; it steps through each; the third throws. */
    private final class Flaying extends Working {
        Vec3 aim = Vec3.ZERO;

        Flaying() {
            super("flaying", 60, false);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return d < 9;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            act("attack");
            sound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.4F, 0.5F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(9), step = warn + 5, cut = i % step, n = i / step;
            if (n >= 3) return true;
            if (cut == 0) {
                aim = toward(lead(t, 4));
                face(aim);
            }
            if (cut < warn) HandFx.fan(level, position().add(0, 0.15, 0), aim, CUT_R, CUT_HALF, HandFx.GOLD);
            if (cut == warn) {
                HandFx.fan(level, position().add(0, 0.7, 0), aim, CUT_R, CUT_HALF, HandFx.CRIMSON);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F + n * 0.08F);
                setDeltaMovement(aim.scale(0.6).add(0, getDeltaMovement().y, 0));
                for (Player p : fanHit(position(), aim, CUT_R, CUT_HALF, n == 2 ? 1.4 : 1.0)) {
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1));
                    if (n == 2) knock(p, aim, 1.2, 0.7);
                }
            }
            return false;
        }
    }

    /** Two fans crossed, left then right. */
    private final class Rake extends Working {
        Vec3 aim = Vec3.ZERO;

        Rake() {
            super("rake", 40, false);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return d < 6;
        }

        @Override
        protected int weight() {
            return 16;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            aim = toward(t.position());
            face(aim);
            act("rake");
            sound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.2F, 0.8F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            Vec3 left = aim.yRot(0.45F), right = aim.yRot(-0.45F);
            if (i < 4) HandFx.fan(level, position().add(0, 0.15, 0), left, 5, Math.toRadians(40), HandFx.GOLD);
            if (i >= 4 && i < 8) HandFx.fan(level, position().add(0, 0.15, 0), right, 5, Math.toRadians(40), HandFx.GOLD);
            if (i == 4 || i == 8) {
                Vec3 d = i == 4 ? left : right;
                HandFx.fan(level, position().add(0, 0.8, 0), d, 5, Math.toRadians(40), HandFx.CRIMSON);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, i == 4 ? 0.7F : 0.6F);
                for (Player p : fanHit(position(), d, 5, Math.toRadians(40), 0.9)) knock(p, d, 0.5, 0.2);
            }
            return i >= 14;
        }
    }

    /** A gold line through you; it runs it in four ticks, cutting whoever is still on it. Twice, three times awake. */
    private final class Rush extends Working {
        Vec3 from = Vec3.ZERO, to = Vec3.ZERO;

        Rush() {
            super("rush", 80, false);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return d > 4 && d < 20;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            sound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.4F, 0.7F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(12), run = 4, step = warn + run + 4, k = i % step, n = i / step;
            if (n >= (awakened ? 3 : 2)) return true;
            if (k == 0) {
                from = position();
                Vec3 aim = toward(lead(t, 5));
                to = from.add(aim.scale(Math.min(18, from.distanceTo(t.position()) + 3)));
                face(aim);
                act("lunge");
            }
            if (k < warn) HandFx.line(level, from.add(0, 0.15, 0), to.add(0, 0.15, 0), HandFx.GOLD);
            if (k >= warn && k < warn + run) {
                Vec3 a = from.add(to.subtract(from).scale((k - warn) / (double) run)), b = from.add(to.subtract(from).scale((k - warn + 1) / (double) run));
                if (!level.noCollision(CalledThing.this, getBoundingBox().move(b.subtract(position())))) return n + 1 >= (awakened ? 3 : 2);
                teleportTo(b.x, b.y, b.z);
                HandFx.line(level, a.add(0, 1, 0), b.add(0, 1, 0), HandFx.CRIMSON);
                for (Player p : lineHit(a, b, 1.3, 1.1)) {
                    knock(p, to.subtract(from), 0.8, 0.45);
                    p.setSecondsOnFire(3);
                }
                if (k == warn) sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.45F);
            }
            return false;
        }
    }

    /** Gone, and at your side with a fan drawn; three times (four awake). */
    private final class Steps extends Working {
        Vec3 aim = Vec3.ZERO;
        double base;

        Steps() {
            super("steps", 100, false);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return d > 4 && d < 24;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            base = random.nextDouble() * Math.PI * 2;
            sound(SoundEvents.ENDERMAN_TELEPORT, 1.2F, 0.5F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(8), step = warn + 6, k = i % step, n = i / step, count = awakened ? 4 : 3;
            if (n >= count) return true;
            if (k == 0) {
                Vec3 c = lead(t, 6);
                blink(beside(c, 3, base + n * 2.1));
                aim = toward(c);
                face(aim);
                act("bash");
                sound(SoundEvents.ENDERMAN_TELEPORT, 1F, 0.6F + n * 0.08F);
            }
            if (k < warn) HandFx.fan(level, position().add(0, 0.15, 0), aim, 4.5, Math.toRadians(70), HandFx.GOLD);
            if (k == warn) {
                HandFx.fan(level, position().add(0, 0.8, 0), aim, 4.5, Math.toRadians(70), HandFx.CRIMSON);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.6F);
                boolean last = n == count - 1;
                for (Player p : fanHit(position(), aim, 4.5, Math.toRadians(70), last ? 1.4 : 1.0)) knock(p, aim, last ? 1.4 : 0.5, last ? 0.5 : 0.2);
            }
            return false;
        }
    }

    /** A crimson ring where you are going; it sinks and comes up in it. */
    private final class Through extends Working {
        Vec3 at = Vec3.ZERO;

        Through() {
            super("through", 90, false);
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            at = lead(t, 10);
            if (!level.noCollision(CalledThing.this, getBoundingBox().move(at.subtract(position())))) at = t.position();
            act("burrow");
            sound(SoundEvents.ROOTED_DIRT_BREAK, 1.6F, 0.5F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(14);
            HandFx.ring(level, at.add(0, 0.15, 0), 3, 28, HandFx.CRIMSON);
            HandFx.fill(level, at.add(0, 0.15, 0), 3, 4, HandFx.DEEP);
            if (i == 9) {
                HandFx.column(level, position(), 1.2, 4);
                setInvisible(true);
            }
            if (i == warn) {
                teleportTo(at.x, at.y, at.z);
                setInvisible(false);
                act("bash");
                HandFx.column(level, at, 3, 5);
                level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.5, at.z, 3, 1, 0.2, 1, 0);
                sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.6F, 0.5F);
                strike(at, 3, 1.5, 0.9, 4);
            }
            return i >= warn + 8;
        }

        @Override
        protected void end() {
            setInvisible(false);
        }
    }

    /** A gold line to whoever keeps far; hauled in and slowed. */
    private final class Hook extends Working {
        Hook() {
            super("hook", 70, false);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return d > 8 && d < 26 && getSensing().hasLineOfSight(t);
        }

        @Override
        protected int weight() {
            return 14;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.5F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(12);
            face(toward(t.position()));
            if (i < warn) {
                HandFx.line(level, position().add(0, getBbHeight() * 0.6, 0), t.position().add(0, 1, 0), HandFx.GOLD);
                return false;
            }
            if (i == warn) {
                act("lunge");
                if (t instanceof Player p && !p.isCreative() && !p.isSpectator() && distanceTo(p) < 28) {
                    HandFx.line(level, position().add(0, getBbHeight() * 0.6, 0), p.position().add(0, 1, 0), HandFx.CRIMSON);
                    Vec3 in = position().subtract(p.position()).multiply(1, 0, 1);
                    p.setDeltaMovement(in.normalize().scale(Math.min(2.4, in.length() * 0.13)).add(0, 0.35, 0));
                    p.hurtMarked = true;
                    p.hurt(working(), dmg(0.6));
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2));
                    sound(SoundEvents.CHAIN_BREAK, 1.8F, 0.5F);
                }
            }
            return i >= warn + 8;
        }
    }

    /** A ring about it, two turns, everything near drawn in between. */
    private final class Spin extends Working {
        Spin() {
            super("spin", 80, false);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return d < 8;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            sound(SoundEvents.EVOKER_PREPARE_WOLOLO, 1.4F, 0.45F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(14), second = warn + 20;
            Vec3 c = position().add(0, 0.15, 0);
            if (i < warn) {
                HandFx.ring(level, c, 6.5, 44, HandFx.GOLD);
                HandFx.fill(level, c, 6.5, 6, HandFx.GOLD);
            }
            if (i == warn || i == second) act("sweep");
            if (i == warn + 6 || i == second + 6) {
                HandFx.ring(level, c.add(0, 0.8, 0), 6.5, 52, HandFx.CRIMSON);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.4F);
                for (Player p : strike(position(), 6.5, 1.2, 0, 0)) knock(p, p.position().subtract(position()), 0.8, 0.4);
            }
            if (i > warn + 6 && i < second) {
                HandFx.ring(level, c, 10.5, 30, HandFx.DEEP);
                for (Player p : players(10.5)) {
                    Vec3 in = position().subtract(p.position()).multiply(1, 0, 1);
                    if (in.length() > 2) p.setDeltaMovement(p.getDeltaMovement().add(in.normalize().scale(0.08)));
                    p.hurtMarked = true;
                }
            }
            return i >= second + 12;
        }
    }

    /** A half-circle at the ground before it; whoever stands on the ground in it is cut. Jump it. */
    private final class Horizon extends Working {
        Vec3 aim = Vec3.ZERO;

        Horizon() {
            super("horizon", 90, false);
        }

        @Override
        protected boolean can(LivingEntity t, double d) {
            return d < 8;
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            aim = toward(t.position());
            face(aim);
            sound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.5F, 0.4F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(14);
            Vec3 c = position().add(0, 0.12, 0);
            if (i < warn) {
                HandFx.fan(level, c, aim, 8, Math.PI / 2, HandFx.CRIMSON);
                HandFx.fan(level, c, aim, 8, Math.PI / 2, HandFx.DEEP);
            }
            if (i == warn - 4) act("sweep");
            if (i == warn) {
                HandFx.fan(level, c.add(0, 0.3, 0), aim, 8, Math.PI / 2, HandFx.GOLD);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2F, 0.35F);
                sound(SoundEvents.GENERIC_EXPLODE, 0.8F, 1.2F);
                for (Player p : playersNear(position(), 8)) {
                    if (!p.onGround()) continue;                                   // jumped it
                    Vec3 to = p.position().subtract(position()).multiply(1, 0, 1);
                    if (to.lengthSqr() > 0.25 && to.normalize().dot(aim) < 0) continue;
                    p.hurt(working(), dmg(1.5));
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
                    knock(p, to, 0.6, 0.3);
                }
            }
            return i >= warn + 8;
        }
    }

    /** Lines of ash cross where you stand; its cuts run them one after another. */
    private final class Phantoms extends Working {
        final List<Vec3[]> lines = new ArrayList<>();

        Phantoms() {
            super("phantoms", 130, true);
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            lines.clear();
            Vec3 c = lead(t, 6);
            double a0 = random.nextDouble() * Math.PI;
            for (int k = 0; k < 4; k++) {
                double a = a0 + k * Math.PI / 4;
                Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a)).scale(7);
                lines.add(new Vec3[]{c.subtract(d), c.add(d)});
            }
            act("howl");
            sound(SoundEvents.SOUL_ESCAPE, 2F, 0.5F);
            sound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.6F, 0.6F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int warn = w(14);
            for (int k = 0; k < lines.size(); k++) {
                Vec3[] l = lines.get(k);
                int at = warn + k * 4;
                if (i < at) {
                    HandFx.line(level, l[0].add(0, 0.12, 0), l[1].add(0, 0.12, 0), HandFx.DEEP);
                    if (i % 3 == 0) level.sendParticles(ParticleTypes.ASH, (l[0].x + l[1].x) / 2, l[0].y + 0.4, (l[0].z + l[1].z) / 2, 12, 3, 0.2, 3, 0);
                }
                if (i == at) {
                    HandFx.line(level, l[0].add(0, 1, 0), l[1].add(0, 1, 0), HandFx.CRIMSON);
                    level.sendParticles(ParticleTypes.SOUL, l[0].x, l[0].y + 1, l[0].z, 6, 0.3, 0.5, 0.3, 0.02);
                    sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F + k * 0.1F);
                    for (Player p : lineHit(l[0], l[1], 1.1, 1.1)) knock(p, l[1].subtract(l[0]), 0.6, 0.35);
                }
            }
            return i >= warn + lines.size() * 4 + 6;
        }
    }

    /** It sinks out of sight; a ring follows you, stops, and it comes up through it. Twice. */
    private final class Pounce extends Working {
        Vec3 ring = Vec3.ZERO;

        Pounce() {
            super("pounce", 150, true);
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            act("burrow");
            sound(SoundEvents.ROOTED_DIRT_BREAK, 1.8F, 0.4F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            int follow = w(16), lock = 7, step = follow + lock + 10, k = i % step, n = i / step;
            if (n >= 2) return true;
            if (k == 0 && n == 0) {
                HandFx.column(level, position(), 1.4, 4);
            }
            if (k == 6 && n == 0) setInvisible(true);
            if (k < follow) ring = lead(t, 3);
            if (k < follow + lock) {
                HandFx.ring(level, ring.add(0, 0.15, 0), 3.2, 30, k < follow ? HandFx.GOLD : HandFx.CRIMSON);
                if (k >= follow) HandFx.fill(level, ring.add(0, 0.15, 0), 3.2, 5, HandFx.DEEP);
            }
            if (k == follow) sound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.4F, 0.4F);
            if (k == follow + lock) {
                teleportTo(ring.x, ring.y, ring.z);
                setInvisible(false);
                act("leap");
                HandFx.column(level, ring, 3, 6);
                level.sendParticles(ParticleTypes.EXPLOSION, ring.x, ring.y + 0.5, ring.z, 4, 1.2, 0.2, 1.2, 0);
                sound(SoundEvents.GENERIC_EXPLODE, 1.6F, 0.7F);
                strike(ring, 3.2, 1.6, 1.0, 4);
            }
            if (n == 0 && k == step - 4) {
                act("burrow");
                setInvisible(true);
            }
            return false;
        }

        @Override
        protected void end() {
            setInvisible(false);
        }
    }

    /** The Unbinding: it howls, untouchable; the ground about it bursts and throws everyone near off it. */
    private final class Unbinding extends Working {
        Unbinding() {
            super("unbinding", 0, true);
        }

        @Override
        protected void start(ServerLevel level, LivingEntity t) {
            act("howl");
            sound(SoundEvents.RAVAGER_ROAR, 2.2F, 0.5F);
            HandFx.bell(level, blockPosition(), 3F, 0.4F);
        }

        @Override
        protected boolean tick(ServerLevel level, LivingEntity t, int i) {
            Vec3 c = position().add(0, 0.15, 0);
            if (i < 18) HandFx.ring(level, c, 1 + i * 0.4, 30, HandFx.GOLD);
            if (i == 18) {
                HandFx.column(level, position(), 4, 7);
                HandFx.ring(level, c.add(0, 0.5, 0), 8, 64, HandFx.CRIMSON);
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y + 0.5, c.z, 1, 0, 0, 0, 0);
                sound(SoundEvents.GENERIC_EXPLODE, 2.4F, 0.5F);
                for (Player p : strike(position(), 8, 1.2, 0, 4)) knock(p, p.position().subtract(position()), 1.6, 0.7);
            }
            return i >= 28;
        }
    }
}
