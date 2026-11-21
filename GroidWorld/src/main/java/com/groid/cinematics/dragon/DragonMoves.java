package com.groid.cinematics.dragon;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything the dragon does in the fight, one move at a time. bbv's own (its timings and blows, from its code): Smack, Stomp, Tail Whip,
 * Leap (bbv's "slide": a real leap here, not a teleport), Roar Volley, Ground Breath, the snap during its cooldown, the strafing run, the
 * middle breath and the final dive. Ours on top: Dive Bomb, Void Meteors, Gravity Well, the Guardian Dive (someone at a sigil), the Pillar
 * Latch (a dead crystal regrowing), the Stagger (the bell, a broken latch). Every blow is shown first; nothing is written on screen.
 */
final class DragonMoves {
    private DragonMoves() {}

    abstract static class Move {
        final DragonBrain b;
        final String name;
        int t;

        Move(DragonBrain b, String name) {
            this.b = b;
            this.name = name;
        }

        void begin() {}

        /** One tick; true when the move is over. */
        final boolean tick() {
            return step(t++);
        }

        abstract boolean step(int t);

        /** Over on its own: it may start the next move (the ground blows after a dive). */
        void end() {}

        /** Cut short by another move. */
        void cancel() {}

        /** Whether a sigil being held may cut it short. */
        boolean interruptible() {
            return false;
        }

        /** Damage it takes during the move, as a share of what it is dealt. */
        float damageTaken() {
            return 1;
        }

        /** Whether its periodic roar may sound over this move. */
        boolean quietRoarOk() {
            return true;
        }
    }

    // ============================================================================================================== choosing

    @Nullable
    static Move chooseAir(DragonBrain b) {
        Player p = b.target();
        if (p == null) return null;
        DragonCrystals.Pillar regrow = b.crystals.regrowDue();
        if (regrow != null && b.level.random.nextFloat() < 0.6F) return new PillarLatch(b, regrow);
        List<Move> pool = new ArrayList<>();
        add(pool, 4, new StrafeRun(b, p));
        add(pool, 3, new DiveBomb(b, p));
        add(pool, 2, new SkyLance(b, p));
        add(pool, 2, new Snatch(b, p));
        add(pool, 1, new ShulkerVolley(b));
        if (b.middleDone) add(pool, 3, new VoidMeteors(b));
        if (b.middleDone) add(pool, 2, new GravityWell(b));
        if (b.middleDone) add(pool, 3, new VoidNova(b, false));
        return pool.get(b.level.random.nextInt(pool.size()));
    }

    /** bbv: within reach, one of its blows (three in the opening, all of them at the end), by where the player stands. */
    static Move chooseGround(DragonBrain b, Player p, double d) {
        Vec3 to = p.position().subtract(b.pos()).multiply(1, 0, 1).normalize();
        double front = to.dot(b.forward());
        float r = b.level.random.nextFloat();
        // under its chest, where its jaws and claws cannot reach: it stamps, or beats them out with its wings
        if (d < 4.5) return r < 0.6F ? new Stomp(b) : new WingGust(b);
        if (front < -0.3) return new TailWhip(b);
        if (b.phase == DragonBrain.FINAL) {
            if (r < 0.1F) return new RoarVolley(b, p);
            if (r < 0.2F) return new GroundBreath(b, p);
            if (r < 0.28F) return new Leap(b, p);
            if (r < 0.38F) return new VoidBeam(b, p);
            if (r < 0.46F) return new Eruption(b);
            if (r < 0.54F) return new TailSpin(b);
            if (r < 0.66F) return new RuneWall(b, p);
            if (r < 0.76F) return new VoidNova(b, true);
        }
        if (r > 0.9F) return new WingGust(b);
        if (b.near(b.pos(), 7.5).size() >= 2 || r < 0.35F) return new Stomp(b);
        if (Math.abs(front) < 0.55) return new Smack(b, p);
        return r < 0.7F ? new Smack(b, p) : new Bite(b, p);
    }

    /**
     * The blow that follows the one just done, with no rest between: they chain, more and more as the fight goes on (a quarter of the time
     * in the opening, most of the time in its last stand). Null: it rests.
     */
    @Nullable
    static Move follow(DragonBrain b, Move was) {
        float chance = b.lastStand() ? 0.85F : b.phase == DragonBrain.FINAL ? 0.7F : b.grounded() ? 0.5F : b.middleDone ? 0.45F : 0.3F;
        if (b.level.random.nextFloat() >= chance) return null;
        Player p = b.target();
        if (p == null) return null;
        boolean last = b.phase == DragonBrain.FINAL, mid = b.middleDone, front = Math.abs(p.position().subtract(b.pos()).multiply(1, 0, 1).normalize().dot(b.forward())) > 0.5;
        float r = b.level.random.nextFloat();
        return switch (was.name) {
            case "smack" -> front && r < 0.6F ? new Bite(b, p) : new Stomp(b);
            case "stomp" -> r < 0.5F ? new Smack(b, p) : new TailWhip(b);
            case "tail" -> new Smack(b, p);
            case "bite" -> new Stomp(b);
            case "leap" -> last ? new Eruption(b) : new Smack(b, p);
            case "charge" -> front ? new Bite(b, p) : new TailWhip(b);
            case "roar_volley" -> last ? new VoidBeam(b, p) : new Smack(b, p);
            case "ground_breath" -> last ? new RuneWall(b, p) : new Stomp(b);
            case "void_beam" -> last ? (r < 0.5F ? new Eruption(b) : new RuneWall(b, p)) : null;
            case "eruption" -> last ? new VoidNova(b, true) : null;
            case "rune_wall" -> r < 0.5F ? new Leap(b, p) : new Smack(b, p);
            case "strafe" -> r < 0.5F ? new SkyLance(b, p) : new Snatch(b, p);
            case "sky_lance" -> mid && r < 0.5F ? new VoidMeteors(b) : new StrafeRun(b, p);
            case "snatch" -> mid ? new VoidMeteors(b) : new DiveBomb(b, p);
            case "void_meteors" -> mid && r < 0.5F ? new GravityWell(b) : new StrafeRun(b, p);
            case "gravity_well" -> new VoidNova(b, false);
            case "shulker_volley" -> new DiveBomb(b, p);
            case "void_nova" -> b.grounded() ? new Stomp(b) : new StrafeRun(b, p);
            default -> null;
        };
    }

    private static void add(List<Move> pool, int weight, Move m) {
        for (int i = 0; i < weight; i++) pool.add(m);
    }

    /** A move by name, for the test command; null if there is none. */
    @Nullable
    static Move named(DragonBrain b, String name, Player p) {
        return switch (name) {
            case "takeoff" -> new TakeOff(b, false);
            case "strafe" -> new StrafeRun(b, p);
            case "dive_bomb" -> new DiveBomb(b, p);
            case "guardian_dive" -> new GuardianDive(b, p);
            case "void_meteors" -> new VoidMeteors(b);
            case "gravity_well" -> new GravityWell(b);
            case "stagger" -> new Stagger(b, 120);
            case "middle_breath" -> new MiddleBreath(b);
            case "final_dive" -> new FinalDive(b, true);
            case "land" -> new FinalDive(b, false);
            case "pillar_latch" -> b.crystals.pillars().isEmpty() ? null : new PillarLatch(b, b.crystals.pillars().get(0));
            case "smack" -> new Smack(b, p);
            case "stomp" -> new Stomp(b);
            case "tail" -> new TailWhip(b);
            case "leap" -> new Leap(b, p);
            case "charge" -> new Charge(b, p);
            case "roar_volley" -> new RoarVolley(b, p);
            case "ground_breath" -> new GroundBreath(b, p);
            case "bite" -> new Bite(b, p);
            case "void_beam" -> new VoidBeam(b, p);
            case "eruption" -> new Eruption(b);
            case "sky_lance" -> new SkyLance(b, p);
            case "wing_gust" -> new WingGust(b);
            case "tail_spin" -> new TailSpin(b);
            case "snatch" -> new Snatch(b, p);
            case "shulker_volley" -> new ShulkerVolley(b);
            case "void_nova" -> new VoidNova(b, b.grounded());
            case "rune_wall" -> new RuneWall(b, p);
            default -> null;
        };
    }

    static final String[] NAMES = {"takeoff", "strafe", "dive_bomb", "guardian_dive", "void_meteors", "gravity_well", "stagger", "middle_breath",
            "final_dive", "land", "pillar_latch", "smack", "stomp", "tail", "leap", "charge", "roar_volley", "ground_breath", "bite", "void_beam", "eruption", "sky_lance", "wing_gust", "tail_spin", "snatch",
            "shulker_volley", "void_nova", "rune_wall"};

    // ================================================================================================================ helpers

    static boolean sees(DragonBrain b, Vec3 from, Player p) {
        return b.level.clip(new ClipContext(from, p.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, b.dragon)).getType() == HitResult.Type.MISS;
    }

    static void fireball(DragonBrain b, Vec3 from, Vec3 at) {
        Vec3 d = at.subtract(from);
        DragonFireball fb = new DragonFireball(b.level, b.dragon, d.x, d.y, d.z);
        fb.moveTo(from.x, from.y, from.z, 0, 0);
        b.level.addFreshEntity(fb);
        b.sound(from, SoundEvents.ENDER_DRAGON_SHOOT, 4F, 0.8F + b.level.random.nextFloat() * 0.2F);
    }

    static void cloud(DragonBrain b, Vec3 at, float radius, int ticks) {
        AreaEffectCloud c = new AreaEffectCloud(b.level, at.x, at.y, at.z);
        c.setOwner(b.dragon);
        c.setParticle(ParticleTypes.DRAGON_BREATH);
        c.setRadius(radius);
        c.setDuration(ticks);
        c.setRadiusPerTick(-radius / (ticks * 1.5F));
        c.addEffect(new MobEffectInstance(MobEffects.HARM, 1, 1));
        b.level.addFreshEntity(c);
    }

    static Vec3 groundUnder(DragonBrain b, Vec3 p) {
        double y = b.groundY(p.x, p.z);
        return new Vec3(p.x, Double.isNaN(y) ? b.home.y : y, p.z);
    }

    // =========================================================================================================== on the ground

    /**
     * bbv's Smack (state 2, at 0.75×): it rears and slams head and claw down in front of it. The slam is drawn 24 ticks in (measured), and
     * lands there: anyone within 4.5 of a spot 6 ahead of its middle, thrown back.
     */
    static final class Smack extends Move {
        private final Player p;

        Smack(DragonBrain b, Player p) {
            super(b, "smack");
            this.p = p;
        }

        @Override
        void begin() {
            b.anim("smack", 0.75F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 3F, 1.1F);
        }

        @Override
        boolean step(int t) {
            b.stand();
            if (t < 16) b.face(p.position(), 6F);
            if (t == 24) {
                Vec3 c = groundUnder(b, b.pos().add(b.forward().scale(6)));
                b.sound(c, SoundEvents.GENERIC_EXPLODE, 3F, 0.8F);
                b.shake(c, 0.6F);
                b.particles(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.add(0, 0.4, 0), 14, 1.5, 0.02);
                for (Player q : b.near(c, 4.5)) b.hit(q, 55, b.forward().scale(2.2).add(0, 1.2, 0));
            }
            return t >= 32;
        }
    }

    /** bbv's Stomp (state 3, at 0.75×): a ring closes round its front claws, which land 24 ticks in (measured): everything within 7 is thrown. Jump it. */
    static final class Stomp extends Move {
        Stomp(DragonBrain b) {
            super(b, "stomp");
        }

        @Override
        void begin() {
            b.anim("stomp", 0.75F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 4F, 0.8F);
        }

        @Override
        boolean step(int t) {
            b.stand();
            Vec3 c = groundUnder(b, b.pos().add(b.forward().scale(3)));
            if (t >= 4 && t < 24) b.ring(c, 7, 1F - (t - 4) / 20F, DragonBrain.VOID, 2F);
            if (t == 24) {
                b.sound(SoundEvents.GENERIC_EXPLODE, 5F, 0.5F);
                b.shake(c, 1.1F);
                b.particles(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.add(0, 0.5, 0), 40, 3.5, 0.02);
                for (int r = 2; r <= 7; r += 2) b.ring(c, r, 1, DragonBrain.PALE, 2.5F);
                for (Player q : b.near(c, 7)) {
                    if (!q.onGround()) continue;
                    Vec3 out = q.position().subtract(c).multiply(1, 0, 1).normalize();
                    b.hit(q, 42, out.scale(1.6).add(0, 1.3, 0));
                }
            }
            return t >= 32;
        }
    }

    /**
     * bbv's Tail Whip (state 8): the tail sweeps from behind it, round its right side, to its front, ticks 4 to 14 (measured): anyone within
     * 9.5 there is struck once. Then it turns round (bbv flips; here it turns).
     */
    static final class TailWhip extends Move {
        private final java.util.Set<Player> struck = new java.util.HashSet<>();
        private float turnTo;

        TailWhip(DragonBrain b) {
            super(b, "tail_whip");
        }

        @Override
        void begin() {
            b.anim("tail", 1);
            turnTo = b.dragon.getYRot() + 180;
        }

        @Override
        boolean step(int t) {
            b.stand();
            if (t == 6) b.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 5F, 0.4F);
            if (t >= 4 && t <= 14) {
                for (Player q : b.near(b.pos(), 9.5)) {
                    Vec3 to = q.position().subtract(b.pos()).multiply(1, 0, 1).normalize();
                    // its front left is the one side the tail never passes
                    if ((to.dot(b.forward()) > 0.3 && to.dot(b.right()) < -0.2) || !struck.add(q)) continue;
                    b.hit(q, 34, to.scale(1.9).add(0, 1.0, 0));
                }
            }
            if (t >= 30) b.turnTo(turnTo, 9F);
            return t >= 50;
        }
    }

    /** bbv's slide: it crouches and leaps so its jaws come down on where the player is: anyone within 6.5 of them. Untouchable in the air. */
    static final class Leap extends Move {
        private final Player p;
        private Vec3 from;
        private Vec3 to;

        Leap(DragonBrain b, Player p) {
            super(b, "leap");
            this.p = p;
        }

        @Override
        void begin() {
            b.anim("slide", 1.4F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 5F, 0.5F);
        }

        @Override
        boolean step(int t) {
            if (t < 24) {
                b.stand();
                b.face(p.position(), 6F);
                if (t >= 14) b.ring(groundUnder(b, p.position()), 6.5, 1F - (t - 14) / 10F, DragonBrain.VOID, 2F);
                return false;
            }
            if (t == 24) {
                from = b.pos();
                // it lands with its jaws on them, not its belly (its head is some 8 blocks ahead of its middle)
                Vec3 at = p.position();
                Vec3 back = at.subtract(from).multiply(1, 0, 1);
                Vec3 stop = back.lengthSqr() > 49 ? at.subtract(back.normalize().scale(7)) : from;
                to = b.overGround(stop) ? groundUnder(b, stop) : b.overGround(at) ? groundUnder(b, at) : from;
                b.grounded = false;
                b.anim("dive", 1);
                b.sound(SoundEvents.ENDER_DRAGON_FLAP, 8F, 0.5F);
            }
            int s = t - 24;
            int len = 22;
            if (s <= len) {
                double k = s / (double) len;
                Vec3 at = from.lerp(to, k).add(0, Math.sin(k * Math.PI) * Math.min(16, 3 + from.distanceTo(to) * 0.4), 0);
                b.dragon.noPhysics = true;
                b.vel = at.subtract(b.pos());
                b.moveBy(b.vel);
                return false;
            }
            if (s == len + 1) {
                b.grounded = true;
                b.anim("land", 1.2F);
                b.sound(SoundEvents.GENERIC_EXPLODE, 6F, 0.55F);
                b.shake(to, 1.3F);
                b.particles(ParticleTypes.EXPLOSION, to.add(0, 1, 0), 6, 3, 0);
                Vec3 jaws = to.add(b.forward().scale(5));
                for (Player q : b.near(jaws, 6.5)) b.hit(q, 50, q.position().subtract(to).multiply(1, 0, 1).normalize().scale(1.8).add(0, 1.4, 0));
            }
            b.stand();
            return s > len + 30;
        }

        @Override
        float damageTaken() {
            return t >= 20 && t <= 46 ? 0 : 1;
        }
    }

    /**
     * Ours: kept at a distance, it drops its head, growls, and runs straight at them at twice its walk; anyone in its path is struck and
     * thrown aside. The line is fixed when it sets off: step out of it.
     */
    static final class Charge extends Move {
        private final Player p;
        private final java.util.Set<Player> struck = new java.util.HashSet<>();
        private Vec3 dir;
        private Vec3 last;
        private int stopped = -1;

        Charge(DragonBrain b, Player p) {
            super(b, "charge");
            this.p = p;
        }

        @Override
        void begin() {
            b.anim("growl", 1.4F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 6F, 1.2F);
        }

        @Override
        boolean step(int t) {
            int wind = b.lastStand() ? 8 : 14;
            if (t < wind) {
                b.stand();
                b.face(p.position(), 12F);
                if (t % 3 == 0) b.particles(ParticleTypes.CAMPFIRE_COSY_SMOKE, b.pos().add(b.forward().scale(-2)), 4, 1.2, 0.02);
                return false;
            }
            if (t == wind) {
                dir = p.position().subtract(b.pos()).multiply(1, 0, 1).normalize();
                b.faceInstant(b.pos().add(dir));
                b.anim("bite", 0.7F);
                b.sound(SoundEvents.RAVAGER_ROAR, 4F, 0.5F);
            }
            int s = t - wind;
            if (stopped < 0 && s < 28) {
                Vec3 was = b.pos();
                b.walk(was.add(dir.scale(12)), Math.max(0.8, b.walkSpeed() * 2));
                if (s % 4 == 0) b.sound(SoundEvents.RAVAGER_STEP, 5F, 0.5F);
                if (s % 2 == 0) b.particles(ParticleTypes.CLOUD, groundUnder(b, was), 3, 1.2, 0.02);
                Vec3 front = b.pos().add(b.forward().scale(5)).add(0, 1, 0);
                for (Player q : b.near(front, 4.5)) {
                    if (!struck.add(q)) continue;
                    Vec3 side = q.position().subtract(b.pos()).multiply(1, 0, 1);
                    Vec3 away = side.subtract(b.forward().scale(side.dot(b.forward()))).normalize();
                    b.hit(q, 48, away.scale(1.6).add(b.forward().scale(1.2)).add(0, 0.9, 0));
                    b.sound(q.position(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, 4F, 0.5F);
                }
                // run into a wall (a pillar, the tower): it stops short
                if (last != null && s > 3 && b.pos().distanceTo(last) < 0.05) {
                    stopped = s;
                    b.shake(b.pos(), 0.8F);
                }
                last = b.pos();
                return false;
            }
            b.stand();
            return s > 40;
        }

        @Override
        boolean quietRoarOk() {
            return false;
        }
    }

    /** bbv's Roar Volley: it roars and spits six fireballs from its mouth, one every 20 ticks, at the player. */
    static final class RoarVolley extends Move {
        private final Player p;

        RoarVolley(DragonBrain b, Player p) {
            super(b, "roar_volley");
            this.p = p;
        }

        @Override
        void begin() {
            b.anim("roar", 0.5F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 10F, 0.5F);
            b.shake(b.pos(), 0.6F);
        }

        @Override
        boolean step(int t) {
            b.stand();
            b.face(p.position(), 2F);
            if (t > 0 && t <= 120 && t % 20 == 0 && p.isAlive()) fireball(b, b.head(), p.position().add(p.getDeltaMovement().scale(8)));
            return t >= 160;
        }

        @Override
        boolean quietRoarOk() {
            return false;
        }
    }

    /** bbv's Ground Breath, with ours: fireballs fall round it every 10 ticks while it sweeps breath across the ground in front. Cover blocks it. */
    static final class GroundBreath extends Move {
        private final Player p;
        private float yaw0;

        GroundBreath(DragonBrain b, Player p) {
            super(b, "ground_breath");
            this.p = p;
        }

        @Override
        void begin() {
            b.anim("ground_breath", 1);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 5F, 0.9F);
        }

        @Override
        boolean step(int t) {
            b.stand();
            // bbv's clip draws the head back until 34 ticks (measured): the breath comes as it swings down
            if (t < 34) {
                b.face(p.position(), 4F);
                yaw0 = b.dragon.getYRot();
                return false;
            }
            if (t % 10 == 0 && t <= 120) {
                Vec3 at = b.pos().add(b.level.random.nextGaussian() * 7, 10, b.level.random.nextGaussian() * 7);
                fireball(b, at, at.add(0, -10, 0));
            }
            if (t < 120) {
                float sweep = Mth.sin((t - 34) * 0.06F) * 45F;
                float y = (yaw0 + sweep) * Mth.DEG_TO_RAD;
                Vec3 dir = new Vec3(Mth.sin(y), 0, -Mth.cos(y));
                Vec3 h = b.pos().add(dir.scale(8.5)).add(0, 2, 0);
                for (int i = 1; i < 6; i++) b.particles(ParticleTypes.DRAGON_BREATH, h.add(dir.scale(i * 2.2)).add(0, -i * 0.45, 0), 3, 0.4, 0.02);
                if (t % 4 == 0) {
                    for (Player q : b.near(h, 15)) {
                        Vec3 to = q.position().subtract(h).multiply(1, 0, 1).normalize();
                        if (to.dot(dir) < 0.88 || !sees(b, h, q)) continue;
                        b.hit(q, 6, dir.scale(0.2));
                    }
                }
                if (t % 12 == 0) cloud(b, groundUnder(b, h.add(dir.scale(7))), 2.6F, 80);
            }
            return t >= 130;
        }
    }

    /** Ours: two snaps of the jaws at whoever is in front; bbv's Bite brings the head down at 10 and 22 ticks (measured). */
    static final class Bite extends Move {
        private final Player p;

        Bite(DragonBrain b, Player p) {
            super(b, "bite");
            this.p = p;
        }

        @Override
        void begin() {
            b.anim("bite", 1);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 4F, 1.3F);
        }

        @Override
        boolean step(int t) {
            b.stand();
            if (t < 8 || (t > 12 && t < 20)) b.face(p.position(), 6F);
            if (t == 10 || t == 22) {
                Vec3 h = b.head().add(0, -1, 0);
                for (Player q : b.near(h, 4)) b.hit(q, 30, b.forward().scale(1.1).add(0, 0.4, 0));
                b.sound(h, SoundEvents.PLAYER_ATTACK_STRONG, 3F, 0.5F);
            }
            return t >= 26;
        }
    }

    /** bbv's cooldown snap: anyone close while it gathers itself is snapped at. */
    static final class Snap extends Move {
        private final Player p;
        private final int restLeft;

        Snap(DragonBrain b, Player p) {
            super(b, "snap");
            this.p = p;
            this.restLeft = b.rest;
        }

        @Override
        void begin() {
            b.anim("bite", 1);
        }

        @Override
        boolean step(int t) {
            b.stand();
            if (t < 8) b.face(p.position(), 6F);
            if (t == 10) {
                b.sound(SoundEvents.PHANTOM_BITE, 3F, 0.3F);
                if (b.head().distanceTo(p.position()) < 4.5) b.hit(p, 18, b.forward().scale(0.8).add(0, 0.3, 0));
            }
            return t >= 13;
        }

        @Override
        void end() {
            // the cooldown goes on where it was
            b.rest = Math.max(1, restLeft - 13);
        }
    }

    // ============================================================================================================== the air

    /** Off the ground (bbv: after its minute on foot, "the crystals wake"; or after blows during the air phase). */
    static final class TakeOff extends Move {
        private final boolean awaken;
        private Vec3 to;

        TakeOff(DragonBrain b, boolean awaken) {
            super(b, "takeoff");
            this.awaken = awaken;
        }

        @Override
        void begin() {
            b.anim(awaken ? "roar" : "fly", 1);
            com.groid.cinematics.GroidCinematics.LOG.info("[dragon] takes off after {} s on foot", b.stintT / 20);
            b.stintT = 0;
            to = b.pos().add(b.forward().scale(30)).add(0, 22, 0);
            if (awaken) {
                b.sound(SoundEvents.ENDER_DRAGON_GROWL, 12F, 0.5F);
                for (DragonCrystals.Pillar p : b.crystals.pillars()) {
                    if (p.crystal == null) continue;
                    b.particles(ParticleTypes.END_ROD, p.top.add(0, 1, 0), 50, 2.2, 0.12);
                    b.sound(p.top, SoundEvents.BEACON_ACTIVATE, 3F, 0.7F);
                }
            } else {
                b.anim("crouch_takeoff", 1);
            }
        }

        @Override
        boolean step(int t) {
            int spring = awaken ? 60 : 18;
            if (awaken && t == 40) b.anim("crouch_takeoff", 1);
            if (t < spring) {
                b.stand();
                return false;
            }
            if (t == spring) {
                b.grounded = false;
                b.anim("fly", 1.3F);
                b.vel = new Vec3(0, 0.6, 0);
                b.sound(SoundEvents.ENDER_DRAGON_FLAP, 6F, 0.5F);
            }
            b.fly(to, 1.1, 2F);
            boolean done = t >= spring + 70;
            if (done && awaken && b.phase == DragonBrain.GROUND) b.setPhase(DragonBrain.AIR);
            return done;
        }
    }

    /** bbv's strafing run: it breaks off the circuit and comes in fast at a player's height + 18, dropping five fireballs on them. */
    static final class StrafeRun extends Move {
        private final Player p;
        private int shot = -1;

        StrafeRun(DragonBrain b, Player p) {
            super(b, "strafe");
            this.p = p;
        }

        @Override
        void begin() {
            b.anim("fire_fly", 2F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 6F, 0.9F);
        }

        @Override
        boolean step(int t) {
            if (!p.isAlive()) return true;
            Vec3 at = p.position().add(0, 18, 0);
            b.fly(at, 1.55 * b.speedScale(), 3F);
            if (shot < 0 && b.flatDistance(p.position()) < 45) shot = t;
            if (shot >= 0) {
                int s = t - shot;
                if (s % 8 == 0 && s / 8 < 5) fireball(b, b.head().add(0, -3, 0), p.position().add(p.getDeltaMovement().scale(10)));
            }
            return t >= 120 || (shot >= 0 && t - shot > 60);
        }

        @Override
        boolean interruptible() {
            return shot < 0;
        }
    }

    /** Ours: up above a player, a ring closing under them, then straight down: the ring is thrown; then a few blows on foot. */
    static final class DiveBomb extends Move {
        private final Player p;
        private Vec3 strike;
        private int stage;
        private int stageT;

        DiveBomb(DragonBrain b, Player p) {
            super(b, "dive_bomb");
            this.p = p;
        }

        @Override
        boolean step(int t) {
            int s = t - stageT;
            switch (stage) {
                case 0 -> {
                    Vec3 above = p.position().add(0, 26, 0);
                    if (b.flatDistance(above) > 8 && s < 120) b.fly(above, 1.5 * b.speedScale(), 3.5F);
                    else next(1, t, "go_dive");
                }
                case 1 -> {
                    int wind = b.middleDone ? 24 : 32;
                    if (s < wind - 10 || strike == null) strike = groundUnder(b, p.position());
                    b.hover(strike.add(0, 26, 0), strike);
                    b.ring(strike, 7, 1F - (float) s / wind, DragonBrain.VOID, 2.2F);
                    if (s % 8 == 0) b.sound(strike, SoundEvents.BEACON_POWER_SELECT, 2F, 0.5F + s * 0.03F);
                    if (s >= wind) {
                        next(2, t, "dive");
                        b.sound(SoundEvents.ENDER_DRAGON_GROWL, 8F, 0.7F);
                    }
                }
                case 2 -> {
                    Vec3 to = strike.subtract(b.pos());
                    double speed = Math.min(2.8, 0.6 + s * 0.22);
                    b.vel = to.normalize().scale(Math.min(speed, to.length()));
                    b.moveBy(b.vel);
                    if (b.pos().y <= strike.y + 0.5 || to.length() < 1.5) {
                        impact();
                        return true;
                    }
                    return s > 60;
                }
            }
            return false;
        }

        private void next(int st, int t, String clip) {
            stage = st;
            stageT = t;
            b.anim(clip, 1);
        }

        private void impact() {
            b.dragon.setPos(strike.x, strike.y, strike.z);
            b.vel = Vec3.ZERO;
            b.landed();
            b.anim("land", 1);
            b.sound(SoundEvents.GENERIC_EXPLODE, 8F, 0.6F);
            b.particles(ParticleTypes.EXPLOSION_EMITTER, strike.add(0, 1, 0), 2, 1.5, 0);
            b.particles(ParticleTypes.REVERSE_PORTAL, strike.add(0, 1, 0), 120, 4, 0.4);
            b.shake(strike, 1.4F);
            for (Player q : b.near(strike, 8)) {
                double d = q.position().distanceTo(strike);
                Vec3 out = q.position().subtract(strike).multiply(1, 0, 1).normalize();
                b.hit(q, (float) Math.max(14, 34 * (1 - d / 9)), out.scale(1.6).add(0, 0.9, 0));
            }
        }

        @Override
        boolean interruptible() {
            return stage == 0;
        }
    }

    /** Someone broke one of its crystals: it breaks off and comes straight at them. */
    static final class GuardianDive extends Move {
        private final Player p;
        private boolean struck;

        GuardianDive(DragonBrain b, Player p) {
            super(b, "guardian_dive");
            this.p = p;
        }

        @Override
        void begin() {
            b.anim("dive", 0.8F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 8F, 1.25F);
        }

        @Override
        boolean step(int t) {
            if (!p.isAlive()) return true;
            if (!struck) {
                Vec3 at = p.position().add(0, 4, 0);
                b.fly(at, 1.9 * b.speedScale(), 6F);
                if (b.head().distanceTo(p.position().add(0, 4, 0)) < 5 || b.pos().distanceTo(at) < 4) {
                    struck = true;
                    Vec3 away = p.position().subtract(b.pos()).multiply(1, 0, 1).normalize();
                    b.hit(p, 24, away.scale(1.7).add(0, 0.7, 0));
                    b.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3F, 0.5F);
                    b.anim("fly", 1.3F);
                }
                return t > 100;
            }
            b.fly(b.pos().add(b.forward().scale(30)).add(0, 20, 0), 1.4, 2F);
            return t > 120 || b.pos().y > p.getY() + 20;
        }
    }

    /** After the middle breath: hovering, it roars, and columns of light mark the players; then void falls down them. */
    static final class VoidMeteors extends Move {
        private record Mark(Vec3 at, int fire) {}

        private final List<Mark> marks = new ArrayList<>();
        private Vec3 at;

        VoidMeteors(DragonBrain b) {
            super(b, "void_meteors");
        }

        @Override
        void begin() {
            b.anim("roar", 1);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 10F, 0.6F);
            at = b.pos().add(b.forward().scale(12));
        }

        @Override
        boolean step(int t) {
            Player near = b.nearest();
            b.hover(at, near != null ? near.position() : b.home);
            // three waves: one on each player, the rest round them; each lands 40 ticks after it is marked
            if (t == 20 || t == 56 || t == 92) {
                int extra = b.lastStand() || b.phase == DragonBrain.FINAL ? 4 : 3;
                for (Player p : b.fighters()) {
                    for (int i = 0; i <= extra; i++) {
                        Vec3 off = i == 0 ? p.getDeltaMovement().multiply(10, 0, 10) : new Vec3(b.level.random.nextGaussian() * 7, 0, b.level.random.nextGaussian() * 7);
                        Vec3 m = p.position().add(off);
                        if (b.overGround(m)) marks.add(new Mark(groundUnder(b, m), t + 40));
                    }
                }
                b.sound(SoundEvents.ENDER_DRAGON_GROWL, 6F, 0.8F);
            }
            for (var it = marks.iterator(); it.hasNext(); ) {
                Mark m = it.next();
                float k = 1 - (m.fire - t) / 40F;
                b.ring(m.at, 4.2, Mth.clamp(k, 0, 1), DragonBrain.PALE, 1.6F);
                if (t % 3 == 0) b.particles(ParticleTypes.END_ROD, m.at.add(0, 2 + k * 10, 0), 2, 0.2, 0.02);
                if (t >= m.fire) {
                    it.remove();
                    b.light.pillar(m.at, 1, 34);
                    DragonPack.rune(b, m.at, 2, 26);
                    b.particles(ParticleTypes.EXPLOSION, m.at.add(0, 1, 0), 4, 1.2, 0);
                    b.particles(ParticleTypes.DRAGON_BREATH, m.at.add(0, 0.5, 0), 40, 1.8, 0.05);
                    b.sound(m.at, SoundEvents.GENERIC_EXPLODE, 3F, 1.1F);
                    for (Player q : b.near(m.at, 4.5)) b.hit(q, 34, q.position().subtract(m.at).normalize().scale(0.9).add(0, 0.7, 0));
                    b.shake(m.at, 0.5F);
                }
            }
            return t >= 150 && marks.isEmpty();
        }

        @Override
        boolean quietRoarOk() {
            return false;
        }
    }

    /** After the middle breath: it hangs low over the island and drags everyone in, then throws them out with a roar. */
    static final class GravityWell extends Move {
        private Vec3 spot;

        GravityWell(DragonBrain b) {
            super(b, "gravity_well");
        }

        @Override
        void begin() {
            spot = b.home.add(0, 16, 0);
        }

        @Override
        boolean step(int t) {
            Player near = b.nearest();
            if (t < 60 && b.pos().distanceTo(spot) > 8) {
                b.fly(spot, 1.5, 4F);
                return false;
            }
            b.hover(spot, near != null ? near.position() : b.home.add(10, 0, 0));
            if (t == 60) {
                b.anim("breath_mid", 1);
                b.sound(SoundEvents.PORTAL_TRIGGER, 4F, 0.5F);
            }
            if (t == 62) DragonPack.vortex(b, groundUnder(b, b.pos()), 70);
            if (t > 60 && t < 130) {
                Vec3 c = b.pos();
                for (Player p : b.near(c, 48)) {
                    Vec3 pull = c.subtract(p.position()).multiply(1, 0.2, 1).normalize().scale(0.085);
                    p.setDeltaMovement(p.getDeltaMovement().add(pull));
                    p.hurtMarked = true;
                }
                b.particles(ParticleTypes.REVERSE_PORTAL, c, 30, 6, 0.6);
            }
            if (t == 130) {
                b.anim("roar", 1.2F);
                b.sound(SoundEvents.ENDER_DRAGON_GROWL, 10F, 0.5F);
                Vec3 g = groundUnder(b, b.pos());
                b.shake(g, 1.2F);
                for (int r = 2; r <= 14; r += 3) b.ring(g, r, 1, DragonBrain.VOID, 2.5F);
                for (Player p : b.near(b.pos(), 16)) {
                    Vec3 out = p.position().subtract(b.pos()).multiply(1, 0, 1).normalize();
                    b.hit(p, 26, out.scale(2.2).add(0, 0.8, 0));
                }
            }
            return t >= 150;
        }

        @Override
        boolean quietRoarOk() {
            return false;
        }
    }

    /**
     * bbv's middle breath, with half the crystals down: it hovers over the portal and spits fifteen fireballs, while its breath sweeps
     * the island (only cover saves you). The wards flare back, and the taller pillars' sigils answer after it.
     */
    static final class MiddleBreath extends Move {
        private Vec3 spot;
        private int started = -1;

        MiddleBreath(DragonBrain b) {
            super(b, "middle_breath");
        }

        @Override
        void begin() {
            spot = b.home.add(0, 22, 0);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 12F, 0.5F);
        }

        @Override
        boolean step(int t) {
            if (started < 0) {
                if (b.pos().distanceTo(spot) > 6 && t < 160) {
                    b.fly(spot, 1.6, 4F);
                    return false;
                }
                started = t;
                b.anim("breath_mid", 1);
                b.crystals.renew();
                b.shake(b.home, 1.2F);
            }
            Player near = b.nearest();
            b.hover(spot, near != null ? near.position() : b.home.add(10, 0, 0));
            int s = t - started;
            Vec3 h = b.head();
            if (s % 10 == 0 && s <= 150) {
                Player p = b.target();
                if (p != null) fireball(b, h, p.position());
            }
            double spin = s * 0.09;
            for (int i = 0; i < 4; i++) {
                double a = spin + i * Math.PI / 2;
                for (int r = 6; r < 55; r += 7)
                    b.level.sendParticles(ParticleTypes.DRAGON_BREATH, b.home.x + Math.cos(a) * r, b.home.y + 2, b.home.z + Math.sin(a) * r, 1, 0.6, 0.3, 0.6, 0.01);
            }
            if (s % 10 == 0) {
                for (Player p : b.near(b.home, 70)) {
                    if (!sees(b, h, p)) continue;
                    b.hit(p, 5, Vec3.ZERO);
                    p.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
                }
            }
            if (s >= 150) {
                b.middleDone = true;
                b.dragon.getPersistentData().putBoolean(DragonBrain.MIDDLE_TAG, true);
                b.anim("fly", 1.3F);
                return true;
            }
            return false;
        }

        @Override
        float damageTaken() {
            return started >= 0 ? 0.25F : 1F;
        }
    }

    /**
     * Down onto the island by the players. {@code last} (bbv's final dive): no crystal stands, so it fights on foot until the end. Otherwise
     * the end of a flight in the crystals' phase: it drops in near them and its time on foot starts.
     */
    static final class FinalDive extends Move {
        private final boolean last;
        private Vec3 spot;
        private int dropping = -1;
        private int landed = -1;
        private int roarAt = -1;

        FinalDive(DragonBrain b, boolean last) {
            super(b, last ? "final_dive" : "land");
            this.last = last;
        }

        @Override
        void begin() {
            Player p = b.nearest();
            Vec3 at = p != null ? p.position().add(b.home.subtract(p.position()).multiply(1, 0, 1).normalize().scale(10)) : b.home;
            // never onto a pillar's top: the island's floor, by the portal if need be
            double gy = b.groundY(at.x, at.z);
            spot = groundUnder(b, !Double.isNaN(gy) && gy < b.home.y + 8 ? at : b.home.add(10, 0, 0));
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, last ? 14F : 8F, 0.45F);
            b.anim("go_dive", 1);
        }

        @Override
        boolean step(int t) {
            if (landed >= 0) {
                b.stand();
                if (t == roarAt) {
                    b.anim("roar", 0.7F);
                    b.sound(SoundEvents.ENDER_DRAGON_GROWL, 14F, 0.4F);
                }
                return t - landed >= (last ? 90 : 24);
            }
            if (dropping < 0) {
                if (b.flatDistance(spot) > 5 && t < 160) {
                    b.fly(spot.add(0, last ? 30 : 20, 0), 1.6, 4F);
                    return false;
                }
                dropping = t;
                b.anim("dive", 1);
            }
            b.vel = new Vec3(0, Math.max(-3, b.vel.y - 0.25), 0);
            b.moveBy(b.vel);
            if (b.dragon.getY() > spot.y + 0.5) return false;
            landed = t;
            roarAt = last ? t + 26 : -1;
            b.dragon.setPos(spot.x, spot.y, spot.z);
            b.vel = Vec3.ZERO;
            b.landed();
            if (last) b.setPhase(DragonBrain.FINAL);
            b.anim("land", 0.8F);
            b.sound(SoundEvents.GENERIC_EXPLODE, last ? 12F : 8F, 0.6F);
            b.particles(ParticleTypes.EXPLOSION_EMITTER, spot.add(0, 1, 0), last ? 3 : 1, 3, 0);
            b.shake(spot, last ? 1.8F : 1.2F);
            for (Player q : b.near(spot, last ? 10 : 8)) {
                Vec3 out = q.position().subtract(spot).multiply(1, 0, 1).normalize();
                b.hit(q, 12, out.scale(2.4).add(0, 1.2, 0));
            }
            return false;
        }
    }

    /** A dead crystal's pillar: it clings to the top and breathes life back into it, unless it is struck hard enough to fall. */
    static final class PillarLatch extends Move {
        private final DragonCrystals.Pillar pillar;
        private Vec3 latch;
        private int latched = -1;

        PillarLatch(DragonBrain b, DragonCrystals.Pillar pillar) {
            super(b, "pillar_latch");
            this.pillar = pillar;
        }

        @Override
        void begin() {
            Vec3 out = pillar.top.subtract(b.home).multiply(1, 0, 1).normalize();
            latch = pillar.top.add(out.scale(10)).add(0, -9, 0);
            pillar.latching = true;
        }

        @Override
        boolean step(int t) {
            if (latched < 0) {
                if (b.pos().distanceTo(latch) > 4 && t < 220) {
                    if (b.flatDistance(latch) > 12) b.fly(latch.add(0, 6, 0), 1.5 * b.speedScale(), 3F);
                    else b.hover(latch, pillar.top);
                    return false;
                }
                latched = t;
                b.vel = Vec3.ZERO;
                b.windowDamage = 0;
                b.anim("latch", 1);
                b.sound(SoundEvents.ENDER_DRAGON_GROWL, 8F, 0.8F);
            }
            b.hover(latch, pillar.top);
            int s = t - latched;
            int need = b.middleDone ? 130 : 170;
            if (s % 25 == 12) {
                Player p = b.target();
                if (p != null) fireball(b, b.head(), p.position());
            }
            float k = (float) s / need;
            b.particles(ParticleTypes.END_ROD, pillar.top.add(0, 1, 0), 2 + (int) (k * 8), 1.5 * (1 - k) + 0.2, 0.01);
            if (s % 20 == 0) b.sound(pillar.top, SoundEvents.BEACON_AMBIENT, 2F, 0.6F + k);
            if (b.windowDamage >= b.dragon.getMaxHealth() * 0.05F) {
                b.sound(SoundEvents.ENDER_DRAGON_HURT, 8F, 0.6F);
                b.start(new Stagger(b, 120));
                return false;
            }
            if (s >= need) {
                b.crystals.regrow(pillar);
                b.anim("roar", 1);
                return true;
            }
            return false;
        }

        @Override
        void end() {
            pillar.latching = false;
        }

        @Override
        void cancel() {
            pillar.latching = false;
        }

        @Override
        float damageTaken() {
            return latched >= 0 ? 1.25F : 1F;
        }
    }

    /** Knocked out of the air (a broken latch, the bell): it falls, lies dazed and open, then gets up into its time on foot. */
    static final class Stagger extends Move {
        private final int lie;
        private int down = -1;

        Stagger(DragonBrain b, int lie) {
            super(b, "stagger");
            this.lie = lie;
        }

        @Override
        void begin() {
            b.anim("look_down", 0.5F);
            b.sound(SoundEvents.ENDER_DRAGON_HURT, 8F, 0.5F);
        }

        @Override
        boolean step(int t) {
            if (down >= 0) {
                b.stand();
                if ((t - down) % 20 == 0) b.particles(ParticleTypes.CRIT, b.head(), 10, 2, 0.1);
                if (t - down == lie - 28) {
                    b.anim("shake_off", 1);
                    b.sound(SoundEvents.ENDER_DRAGON_GROWL, 6F, 0.6F);
                }
                return t - down >= lie;
            }
            if (!b.overGround(b.pos())) {
                // over the void: it glides in toward the island as it falls
                b.fly(b.home.add(0, 4, 0), 1.2, 4F);
                b.vel = b.vel.add(0, -0.1, 0);
                if (t > 200) fall(t, groundUnder(b, b.home));
                return false;
            }
            b.grounded = false;
            b.vel = new Vec3(b.vel.x * 0.9, Math.max(-2.2, b.vel.y - 0.12), b.vel.z * 0.9);
            b.moveBy(b.vel);
            Vec3 g = groundUnder(b, b.pos());
            if (b.dragon.getY() <= g.y + 0.5 || t > 120) fall(t, g);
            return false;
        }

        private void fall(int t, Vec3 g) {
            down = t;
            b.dragon.setPos(g.x, g.y, g.z);
            b.vel = Vec3.ZERO;
            b.landed();
            b.anim("collapsed", 1);
            b.sound(SoundEvents.GENERIC_EXPLODE, 6F, 0.5F);
            b.shake(g, 1.1F);
            b.particles(ParticleTypes.CLOUD, g.add(0, 1, 0), 40, 4, 0.1);
        }


        @Override
        float damageTaken() {
            return down >= 0 ? 1.5F : 1F;
        }
    }

    // ====================================================================================================== the void light

    /**
     * Ground: the void breath beam (as Evolved Dagonzilla's): it gathers light in its jaws, then rakes the beam across the ground at a
     * player and on past them; pillars burst along the line behind it.
     */
    static final class VoidBeam extends Move {
        private final Player p;
        private Vec3 dir;
        private double far;

        VoidBeam(DragonBrain b, Player p) {
            super(b, "void_beam");
            this.p = p;
        }

        private int charge() {
            return b.lastStand() ? 18 : b.phase == DragonBrain.FINAL ? 24 : 32;
        }

        @Override
        void begin() {
            // bbv's clip brings the head back down 34 ticks in (measured): timed to the beam
            b.anim("ground_breath", 34F / charge());
            b.sound(SoundEvents.BEACON_POWER_SELECT, 6F, 0.5F);
        }

        @Override
        boolean step(int t) {
            b.stand();
            int charge = charge();
            int drag = b.phase == DragonBrain.FINAL ? 34 : 44;
            if (t < charge) {
                b.face(p.position(), 4F);
                b.particles(ParticleTypes.REVERSE_PORTAL, b.head(), 12, 2.5, 0.25);
                if (t % 8 == 0) b.sound(SoundEvents.BEACON_AMBIENT, 4F, 0.6F + t * 0.03F);
                return false;
            }
            if (t == charge) {
                Vec3 to = p.position();
                dir = to.subtract(b.pos()).multiply(1, 0, 1).normalize();
                far = b.flatDistance(to) + 20;
                b.sound(SoundEvents.ENDER_DRAGON_GROWL, 10F, 0.7F);
                b.shake(b.pos(), 0.8F);
            }
            int u = t - charge;
            if (u < drag) {
                double near = 7;
                double along = Mth.lerp(u / (double) drag, near, Math.max(near + 12, far));
                Vec3 at = groundUnder(b, b.pos().add(dir.scale(along)));
                b.light.beam(at, 4.2F);
                if (u % 2 == 0) b.light.pillar(at, 8, 28);
                return false;
            }
            b.light.beamOff();
            return u > drag + 10;
        }

        @Override
        void cancel() {
            b.light.beamOff();
        }
    }

    /** Final phase: it drives the beam into the ground before it and holds it; rings of pillars race out, then pillars come up under everyone. */
    static final class Eruption extends Move {
        private Vec3 c;

        Eruption(DragonBrain b) {
            super(b, "eruption");
        }

        @Override
        void begin() {
            b.anim("roar", 0.8F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 12F, 0.5F);
        }

        @Override
        boolean step(int t) {
            b.stand();
            int charge = 30, hold = 60;
            if (t < charge) {
                b.particles(ParticleTypes.REVERSE_PORTAL, b.head(), 16, 3, 0.3);
                return false;
            }
            if (t == charge) {
                c = groundUnder(b, b.pos().add(b.forward().scale(10)));
                b.anim("ground_breath", 1.2F);
                b.shake(c, 1.4F);
                b.sound(c, SoundEvents.GENERIC_EXPLODE, 10F, 0.5F);
            }
            int u = t - charge;
            if (u < hold) b.light.beam(c, 4F);
            if (u >= 6 && u < 28 && u % 2 == 0) {
                int k = (u - 6) / 2;
                double r = 5 + k * 3.2;
                int n = 6 + k * 2;
                double off = b.level.random.nextDouble() * Math.PI;
                for (int i = 0; i < n; i++) {
                    double a = off + Math.PI * 2 * i / n;
                    Vec3 at = c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
                    if (b.overGround(at)) {
                        b.light.pillar(groundUnder(b, at), 6, 30);
                        if (i % 2 == 0) DragonPack.rune(b, groundUnder(b, at.add(Math.cos(a + 0.2) * 1.5, 0, Math.sin(a + 0.2) * 1.5)), 8, 24);
                    }
                }
            }
            if (u >= 20 && u < hold && u % 4 == 0) {
                for (Player v : b.fighters()) {
                    Vec3 at = v.position().add(v.getDeltaMovement().multiply(8, 0, 8));
                    if (b.overGround(at)) b.light.pillar(groundUnder(b, at), 10, 30);
                }
            }
            if (u == hold) b.light.beamOff();
            return u >= hold + 12;
        }

        @Override
        void cancel() {
            b.light.beamOff();
        }

        @Override
        boolean quietRoarOk() {
            return false;
        }
    }

    /** Air: it hangs high over a player and drags the beam straight down after them, a little slower than a sprint; pillars spring up in its track. */
    static final class SkyLance extends Move {
        private final Player p;
        private Vec3 at;
        private Vec3 spot;

        SkyLance(DragonBrain b, Player p) {
            super(b, "sky_lance");
            this.p = p;
        }

        @Override
        void begin() {
            b.anim("fire_fly", 1.5F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 8F, 0.6F);
        }

        @Override
        boolean step(int t) {
            if (!p.isAlive()) {
                b.light.beamOff();
                return true;
            }
            if (spot == null) spot = p.position().add(0, 30, 0).add(b.pos().subtract(p.position()).multiply(1, 0, 1).normalize().scale(16));
            if (at == null && t < 60 && b.pos().distanceTo(spot) > 6) {
                b.fly(spot, 1.5, 4F);
                return false;
            }
            b.hover(spot, p.position());
            if (at == null) {
                at = groundUnder(b, p.position().add(b.pos().subtract(p.position()).multiply(1, 0, 1).normalize().scale(10)));
                b.sound(SoundEvents.BEACON_POWER_SELECT, 6F, 0.6F);
            }
            Vec3 step = groundUnder(b, p.position()).subtract(at).multiply(1, 0, 1);
            double speed = b.lastStand() ? 0.3 : 0.24;
            if (step.length() > speed) step = step.normalize().scale(speed);
            at = groundUnder(b, at.add(step));
            b.light.beam(at, 3.8F);
            if (t % 4 == 0) b.light.pillar(at, 4, 24);
            if (t > 150) {
                b.light.beamOff();
                return true;
            }
            return false;
        }

        @Override
        void cancel() {
            b.light.beamOff();
        }
    }

    // ============================================================================================================ the body

    /** One huge wingbeat: everyone near is blown back and every arrow and projectile in the air is swept away. */
    static final class WingGust extends Move {
        WingGust(DragonBrain b) {
            super(b, "wing_gust");
        }

        @Override
        void begin() {
            b.anim("crouch_takeoff", 1);
        }

        @Override
        boolean step(int t) {
            if (b.grounded) b.stand();
            else b.hover(b.pos(), b.pos().add(b.forward()));
            if (t < 16) {
                b.particles(ParticleTypes.CLOUD, b.pos().add(0, 5, 0), 3, 5, 0.02);
                return false;
            }
            if (t == 16) {
                b.sound(SoundEvents.ENDER_DRAGON_FLAP, 12F, 0.35F);
                b.shake(b.pos(), 0.7F);
                Vec3 c = b.pos();
                for (Player q : b.near(c, 22)) {
                    Vec3 out = q.position().subtract(c).multiply(1, 0, 1).normalize();
                    double k = 1 - q.position().distanceTo(c) / 26;
                    b.hit(q, 6, out.scale(2.8 * k + 0.6).add(0, 0.5, 0));
                }
                for (var e : b.level.getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class, b.dragon.getBoundingBox().inflate(26))) {
                    if (e.getOwner() == b.dragon) continue;
                    e.setDeltaMovement(e.position().subtract(c).normalize().scale(2));
                    e.hurtMarked = true;
                }
                for (int r = 4; r <= 22; r += 6) b.ring(groundUnder(b, c), r, 1, DragonBrain.PALE, 2F);
            }
            return t >= 34;
        }
    }

    /** Final phase: it spins round, its tail sweeping a full circle (jump it). */
    static final class TailSpin extends Move {
        private float yaw0;
        private final java.util.Set<Player> struck = new java.util.HashSet<>();

        TailSpin(DragonBrain b) {
            super(b, "tail_spin");
        }

        @Override
        void begin() {
            yaw0 = b.dragon.getYRot();
            b.anim("tail", 1.6F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 6F, 0.9F);
        }

        @Override
        boolean step(int t) {
            b.stand();
            Vec3 c = groundUnder(b, b.pos());
            if (t < 14) {
                b.ring(c, 12, 1F - t / 14F, DragonBrain.VOID, 2F);
                return false;
            }
            int s = t - 14;
            if (s <= 24) {
                b.turnTo(yaw0 + s * 15F, 15F);
                if (s % 4 == 0) b.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 5F, 0.4F);
                for (Player q : b.near(c, 12)) {
                    if (!q.onGround() || !struck.add(q)) continue;
                    Vec3 out = q.position().subtract(c).multiply(1, 0, 1).normalize();
                    b.hit(q, 36, out.scale(2.2).add(0, 0.7, 0));
                }
            }
            return s > 34;
        }
    }

    /** Air: it swoops on a player and carries them up in its jaws, then lets go over the island; enough damage makes it drop them sooner. */
    static final class Snatch extends Move {
        private final Player p;
        private int held = -1;
        private Vec3 up;

        Snatch(DragonBrain b, Player p) {
            super(b, "snatch");
            this.p = p;
        }

        @Override
        void begin() {
            b.anim("dive", 0.8F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 8F, 1.1F);
        }

        @Override
        boolean step(int t) {
            if (!p.isAlive() || p.isSpectator()) return true;
            if (held < 0) {
                b.fly(p.position().add(0, 4, 0), 1.8 * b.speedScale(), 6F);
                if (b.head().distanceTo(p.position().add(0, 1, 0)) < 4.5) {
                    held = t;
                    b.windowDamage = 0;
                    up = b.home.add(p.position().subtract(b.home).multiply(1, 0, 1).normalize().scale(20)).add(0, 36, 0);
                    b.hit(p, 10, Vec3.ZERO);
                    b.anim("bite", 1);
                    b.sound(SoundEvents.PLAYER_ATTACK_STRONG, 4F, 0.4F);
                }
                return t > 120;
            }
            b.fly(up, 1.1, 4F);
            Vec3 jaws = b.head().add(0, -1.5, 0);
            p.teleportTo(jaws.x, jaws.y, jaws.z);
            p.setDeltaMovement(Vec3.ZERO);
            p.fallDistance = 0;
            if (t % 15 == 0) b.hit(p, 4, Vec3.ZERO);
            boolean struck = b.windowDamage >= b.dragon.getMaxHealth() * 0.03F;
            if (struck || t - held > 70) {
                if (struck) b.sound(SoundEvents.ENDER_DRAGON_HURT, 8F, 0.6F);
                b.anim("roar", 1.2F);
                return true;
            }
            return false;
        }

        @Override
        float damageTaken() {
            return held >= 0 ? 1.2F : 1F;
        }
    }

    /** It spits a burst of the End's own seeking bullets at everyone (they lift you into the air), then beats its wings at whoever is floating. */
    static final class ShulkerVolley extends Move {
        ShulkerVolley(DragonBrain b) {
            super(b, "shulker_volley");
        }

        @Override
        void begin() {
            b.anim("roar", 1);
            b.sound(SoundEvents.SHULKER_SHOOT, 6F, 0.5F);
        }

        @Override
        boolean step(int t) {
            if (b.grounded) b.stand();
            else b.hover(b.pos(), b.pos().add(b.forward()));
            if (t == 10 || t == 20) {
                net.minecraft.core.Direction.Axis[] axes = net.minecraft.core.Direction.Axis.values();
                Vec3 h = b.head();
                for (Player q : b.fighters()) {
                    var bullet = new net.minecraft.world.entity.projectile.ShulkerBullet(b.level, b.dragon, q, axes[b.level.random.nextInt(3)]);
                    bullet.moveTo(h.x, h.y, h.z);
                    b.level.addFreshEntity(bullet);
                }
                b.sound(h, SoundEvents.SHULKER_SHOOT, 5F, 0.7F);
            }
            return t >= 70;
        }

        @Override
        void end() {
            b.start(new WingGust(b));
        }
    }

    // ================================================================================================================= bigger blows

    /**
     * The void nova: it gathers the void over its own body, then rings of pillars race out from under it to the island's edge, each with
     * one gap, towards the nearest player, that is wide enough to run through.
     */
    static final class VoidNova extends Move {
        private static final double[] RADII = {6, 11, 16, 21, 27, 33};
        private final boolean ground;
        private Vec3 c;
        private Vec3 spot;
        private double gap;

        VoidNova(DragonBrain b, boolean ground) {
            super(b, "void_nova");
            this.ground = ground;
        }

        @Override
        void begin() {
            b.anim("roar", 0.8F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 14F, 0.45F);
            spot = b.pos().add(0, 4, 0);
        }

        @Override
        boolean step(int t) {
            if (ground) b.stand();
            else b.hover(spot, b.home);
            if (c == null) c = groundUnder(b, b.pos());
            int charge = b.lastStand() ? 34 : 48;
            if (t < charge) {
                float k = t / (float) charge;
                b.particles(ParticleTypes.REVERSE_PORTAL, b.head(), 16, 3.5, 0.3);
                for (double r : RADII) if (t % 6 == 0) b.ring(c, r, k, DragonBrain.VOID, 2F);
                if (t % 8 == 0) b.sound(SoundEvents.BEACON_AMBIENT, 5F, 0.5F + k * 0.8F);
                if (t == 4) DragonPack.shake(b, c, 60, 0.6F, charge);
                return false;
            }
            if (t == charge) {
                Player p = b.nearest();
                gap = p == null ? 0 : Math.atan2(p.getZ() - c.z, p.getX() - c.x);
                b.anim("ground_breath", 1.2F);
                b.sound(SoundEvents.ENDER_DRAGON_GROWL, 16F, 0.4F);
                b.sound(c, SoundEvents.GENERIC_EXPLODE, 12F, 0.5F);
                b.shake(c, 2F);
            }
            int u = t - charge;
            if (u % 6 == 0 && u / 6 < RADII.length) {
                double r = RADII[u / 6];
                int n = (int) Math.ceil(Math.PI * 2 * r / 5.2);
                double half = 3.2 / r;
                for (int i = 0; i < n; i++) {
                    double a = Math.PI * 2 * i / n;
                    if (Math.abs(Mth.wrapDegrees((float) Math.toDegrees(a - gap))) < Math.toDegrees(half)) continue;
                    Vec3 at = c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
                    if (b.overGround(at)) b.light.pillar(groundUnder(b, at), 5, 34);
                }
            }
            return u >= RADII.length * 6 + 14;
        }

        @Override
        boolean quietRoarOk() {
            return false;
        }
    }

    /** On the ground: a fan of void runes races out in front of it, three lanes wide, and rises in turn. */
    static final class RuneWall extends Move {
        private final Player p;
        private Vec3 dir;

        RuneWall(DragonBrain b, Player p) {
            super(b, "rune_wall");
            this.p = p;
        }

        @Override
        void begin() {
            b.anim("roar", 1.1F);
            b.sound(SoundEvents.ENDER_DRAGON_GROWL, 10F, 0.7F);
        }

        @Override
        boolean step(int t) {
            b.stand();
            int charge = b.lastStand() ? 14 : 22;
            if (t < charge) {
                b.face(p.position(), 5F);
                b.particles(ParticleTypes.REVERSE_PORTAL, b.pos().add(0, 1, 0), 10, 3, 0.2);
                return false;
            }
            if (t == charge) dir = p.position().subtract(b.pos()).multiply(1, 0, 1).normalize();
            int u = t - charge;
            if (u % 2 == 0 && u / 2 < 22) {
                int k = u / 2;
                double along = 4 + k * 2.4;
                for (int lane = -1; lane <= 1; lane++) {
                    double a = lane * 0.2;
                    Vec3 d = new Vec3(dir.x * Math.cos(a) - dir.z * Math.sin(a), 0, dir.x * Math.sin(a) + dir.z * Math.cos(a));
                    Vec3 at = b.pos().add(d.scale(along));
                    if (b.overGround(at)) DragonPack.rune(b, groundUnder(b, at), 12, 30);
                }
                if (k % 4 == 0) b.sound(b.pos().add(dir.scale(along)), SoundEvents.BEACON_POWER_SELECT, 3F, 1.2F);
            }
            return u >= 56;
        }

        @Override
        boolean quietRoarOk() {
            return false;
        }
    }
}
