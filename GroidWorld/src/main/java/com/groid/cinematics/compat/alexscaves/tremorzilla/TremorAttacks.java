package com.groid.cinematics.compat.alexscaves.tremorzilla;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.github.alexthe666.citadel.animation.Animation;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The boss Tremorzilla's moves, all ours (nothing here needs the angrytremorzilla addon): a tail sweep, a stomp, a charging
 * rush, a grab it blasts point-blank, a roar that staggers everything in front of it, and its atomic breath (Alex's Caves' own beam, started on a long telegraph). It is relentless:
 * one move is picked as soon as the last one's short rest is over, by distance and phase. Every big move shows first (a roar,
 * light gathering). A rush that hits a wall, and a grab broken by damage, leave it staggered: frozen-skinned, taking half
 * again as much.
 * <p>
 * Its breath (the beam, the snap, the cross, the rake, the volley) shares one long rest ({@link #breathRest}): one breath, then
 * its feet, tail and jaws for a good while, so the beam stays its big move and not every move. Three moves reach far past its feet: the <b>quake</b> (it rears and drives both
 * feet down, rings of broken ground running out from it), the <b>rake</b> (its breath dragged across the ground at the target, the
 * ground blowing up along it) and, from its second phase, the <b>volley</b> (breath into the sky, coming down in bolts around the
 * target). Its legs are armored ({@code core.titan.Titans}): it is brought down by breaking one.
 * <p>
 * Its breath hunts: the beam is aimed by us, not left to Alex's Caves' own sweep, and runs after where the target is going (its
 * last few ticks of movement carried forward), faster with each phase. The <b>snap</b> is a short breath on a short charge, at any
 * range; from the second phase the <b>cross</b> drags the beam sideways through the target, the ground blowing up behind it.
 * Every phase hits harder ({@link #power}) and rests less.
 */
public final class TremorAttacks {
    private enum Move {TAIL, STOMP, RUSH, GRAB, BEAM, ROAR, SWIPE, QUAKE, RAKE, VOLLEY, SNAP, CROSS}

    private static final class State {
        Move move;
        int t;
        int gcd = 60;
        /** Ticks until any breath may come again: one rest shared by all of them. */
        int breath = 60;
        final int[] cd = new int[Move.values().length];
        Vec3 dir = Vec3.ZERO;
        @Nullable UUID victim;
        float hpAtGrab;
        /** How far out the rake drags its breath. */
        double far;
        /** The foot a stomp comes down with (0 left, 1 right). */
        int foot;
        long staggerUntil;
        boolean sawBeam;
        long reprisalAt;
        final java.util.Set<Integer> struck = new java.util.HashSet<>();
        int phase = 1;
        /** Where its breath is aimed now, and where the target stood last tick (its pace, to aim ahead of it). */
        @Nullable Vec3 aim, lastSeen;
        Vec3 pace = Vec3.ZERO;
    }

    private static final Map<TremorzillaEntity, State> STATES = new WeakHashMap<>();

    private TremorAttacks() {}

    static boolean staggered(TremorzillaEntity m) {
        State s = STATES.get(m);
        return s != null && s.staggerUntil > m.level().getGameTime();
    }

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof TremorzillaEntity m) || !TremorBoss.isBoss(m)) return;
        if (staggered(m)) event.setAmount(event.getAmount() * 1.5F);
        // hit it and it answers: whoever swings (at its feet too) becomes its target and the next move comes at once
        if (event.getSource().getEntity() instanceof LivingEntity by && by.isAlive() && !(by instanceof TremorzillaEntity) && m.level() instanceof ServerLevel level) {
            State s = STATES.computeIfAbsent(m, k -> new State());
            long now = level.getGameTime();
            if (now < s.reprisalAt) return;
            s.reprisalAt = now + 40;
            if (m.getTarget() == null || !m.getTarget().isAlive() || m.distanceToSqr(by) < m.distanceToSqr(m.getTarget())) m.setTarget(by);
            s.gcd = Math.min(s.gcd, 3);
            for (Move mv : new Move[]{Move.SWIPE, Move.TAIL, Move.STOMP}) s.cd[mv.ordinal()] = 0;
        }
    }

    /** It fell (a leg broken): whatever it was doing stops; anyone in its jaws is let go. */
    public static void interrupt(TremorzillaEntity m) {
        State s = STATES.get(m);
        if (s == null || s.move == null) return;
        if (s.victim != null && m.level() instanceof ServerLevel level && level.getEntity(s.victim) instanceof LivingEntity v) {
            v.push(0, 0.5, 0);
            v.hurtMarked = true;
        }
        s.victim = null;
        s.sawBeam = false;
        s.struck.clear();
        m.wantsToUseBeamFromServer = false;
        if (m.isFiring()) TremorBeam.stop(m, false);
        s.aim = null;
        if (s.move != null) s.cd[s.move.ordinal()] = 60;
        if (s.move != null && breath(s.move)) s.breath = Math.max(s.breath, 200);
        s.move = null;
        s.gcd = 20;
    }

    /** Dev: start the named move now ({@code /groid tremor move}). False if the name is unknown. */
    static boolean force(TremorzillaEntity m, String name) {
        try {
            State s = STATES.computeIfAbsent(m, k -> new State());
            s.move = Move.valueOf(name.toUpperCase(java.util.Locale.ROOT));
            s.t = 0;
            s.staggerUntil = 0;
            // nothing to fight (a spectating dev): the nearest living thing that is not a player looking on
            if (m.getTarget() == null || !m.getTarget().isAlive())
                m.level().getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(80), e -> !(e instanceof TremorzillaEntity) && e.isAlive() && !e.isSpectator())
                        .stream().min(java.util.Comparator.comparingDouble(m::distanceToSqr)).ifPresent(m::setTarget);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    /** Runs a move or picks one. True while it is busy with one (the caller leaves its own steering alone). */
    static boolean tick(ServerLevel level, TremorzillaEntity m, @Nullable LivingEntity target, int phase) {
        State s = STATES.computeIfAbsent(m, k -> new State());
        for (int i = 0; i < s.cd.length; i++) if (s.cd[i] > 0) s.cd[i]--;
        if (s.gcd > 0) s.gcd--;
        if (s.breath > 0 && s.move == null) s.breath--;
        long now = level.getGameTime();
        if (s.staggerUntil > 0) {
            if (now < s.staggerUntil) {
                m.setDeltaMovement(m.getDeltaMovement().multiply(0.1, 1, 0.1));
                if (now % 4 == 0) level.sendParticles(ParticleTypes.CLOUD, m.getX(), m.getY() + m.getBbHeight() * 0.8, m.getZ(), 4, m.getBbWidth() * 0.3, 0.3, m.getBbWidth() * 0.3, 0.02);
                return true;
            }
            s.staggerUntil = 0;
            TremorBoss.applyLook(m);
        }
        boolean ultra = phase >= 3;
        s.phase = phase;
        // the target's pace, for aiming ahead of it (a player's motion is not known on the server: it is measured)
        if (target != null && target.isAlive()) {
            if (s.lastSeen != null) s.pace = s.pace.scale(0.6).add(target.position().subtract(s.lastSeen).scale(0.4));
            s.lastSeen = target.position();
        } else {
            s.lastSeen = null;
            s.pace = Vec3.ZERO;
        }
        if (s.move != null) {
            run(level, m, s, target, phase, ultra);
            return s.move != null;
        }
        if (target == null || !target.isAlive() || s.gcd > 0 || m.isVehicle() || m.isTame()) return false;
        double reach = m.getBbWidth() * 0.5, edge = m.distanceTo(target) - reach;
        Move pick = under(m, target) ? underfoot(level, s, m) : pick(level, s, edge, phase, m);
        if (pick == null) return false;
        if (!net.minecraftforge.fml.loading.FMLEnvironment.production)                                 // dev: how often it breathes, against its other moves
            com.groid.cinematics.GroidCinematics.LOG.info("[tremor] move {} at {} blocks, swimming {}", pick, Math.round(edge), m.isTremorzillaSwimming());
        s.move = pick;
        s.t = 0;
        run(level, m, s, target, phase, ultra);
        return s.move != null;
    }

    /**
     * A real fight: at its feet it is always doing something (swipe, tail, stomp, grab, point-blank breath; a swipe is never on
     * cooldown for long), at mid range it rushes or opens with the breath, far off it breathes or roars. Weighted, whatever is ready.
     */
    @Nullable
    private static Move pick(ServerLevel level, State s, double edge, int phase, TremorzillaEntity m) {
        java.util.List<Move> pool = new java.util.ArrayList<>();
        java.util.function.BiConsumer<Move, Integer> add = (mv, w) -> {
            if (s.cd[mv.ordinal()] <= 0 && (!breath(mv) || s.breath <= 0)) for (int i = 0; i < w; i++) pool.add(mv);
        };
        // swimming: no feet under it (no stomp, no rush; it surges instead, TremorSwim)
        boolean swim = m.isTremorzillaSwimming();
        boolean dry = !swim && !m.isInWaterOrBubble();
        if (edge < 12) {
            add.accept(Move.SWIPE, 3);
            if (!swim) add.accept(Move.TAIL, 3);
            if (!swim) add.accept(Move.STOMP, 3);
            if (dry) add.accept(Move.QUAKE, 2);
            if (phase >= 2 && infront(m, m.getTarget())) add.accept(Move.GRAB, 3);
            add.accept(Move.BEAM, 1);
            add.accept(Move.SNAP, 1);
            if (pool.isEmpty()) return Move.SWIPE;
        } else if (swim) {
            // in the water at range it closes in itself (swimming, surging); once its breath is rested it may stop to breathe
            if (edge < 120) {
                add.accept(Move.BEAM, 1);
                add.accept(Move.SNAP, 2);
            }
        } else if (edge < 40) {
            if (dry) add.accept(Move.RUSH, 3);
            add.accept(Move.BEAM, 4);
            add.accept(Move.SNAP, 3);
            if (phase >= 2 && dry) add.accept(Move.CROSS, 3);
            if (dry) add.accept(Move.RAKE, 3);
            if (dry && edge < 30) add.accept(Move.QUAKE, 3);
            if (phase >= 2) add.accept(Move.VOLLEY, 2);
            add.accept(Move.ROAR, 1);
            if (edge < 22 && !swim) add.accept(Move.STOMP, 1);
        } else if (edge < 100) {
            add.accept(Move.BEAM, 6);
            add.accept(Move.SNAP, 4);
            if (phase >= 2 && dry) add.accept(Move.CROSS, 3);
            if (dry) add.accept(Move.RAKE, 3);
            if (phase >= 2) add.accept(Move.VOLLEY, 3);
            if (dry) add.accept(Move.RUSH, 2);
            add.accept(Move.ROAR, 1);
        } else if (edge < 170) {
            // far off it does not wait to close in: it reaches for them
            add.accept(Move.BEAM, 4);
            add.accept(Move.SNAP, 4);
            if (phase >= 2) add.accept(Move.VOLLEY, 2);
        }
        return pool.isEmpty() ? null : pool.get(level.random.nextInt(pool.size()));
    }

    /** The target is in front of its jaws, where a bite can reach. */
    private static boolean infront(TremorzillaEntity m, @Nullable LivingEntity target) {
        if (target == null) return false;
        Vec3 to = target.position().subtract(m.position()).multiply(1, 0, 1);
        return to.length() > m.getBbWidth() * 0.6 && to.normalize().dot(Vec3.directionFromRotation(0, m.getYRot())) > 0.5;
    }

    /** The target is under it, between its feet: its jaws cannot reach down there (no biting the air over them). */
    static boolean under(TremorzillaEntity m, LivingEntity target) {
        double dx = target.getX() - m.getX(), dz = target.getZ() - m.getZ();
        return dx * dx + dz * dz < Mth.square(m.getBbWidth() * 0.75) && target.getY() < m.getY() + m.getBbHeight() * 0.45;
    }

    /** Under it: it stamps them out (the foot on their side), sweeps its tail round, or shakes the ground. */
    @Nullable
    private static Move underfoot(ServerLevel level, State s, TremorzillaEntity m) {
        if (m.isTremorzillaSwimming()) return null;
        java.util.List<Move> pool = new java.util.ArrayList<>();
        for (int i = 0; i < 4; i++) if (s.cd[Move.STOMP.ordinal()] <= 0) pool.add(Move.STOMP);
        for (int i = 0; i < 3; i++) if (s.cd[Move.QUAKE.ordinal()] <= 0) pool.add(Move.QUAKE);
        if (s.cd[Move.TAIL.ordinal()] <= 0) pool.add(Move.TAIL);
        // nothing ready: a stomp all the same, it never just stands over them
        return pool.isEmpty() ? Move.STOMP : pool.get(level.random.nextInt(pool.size()));
    }

    /** The foot on the target's side (0 left, 1 right). */
    private static int footToward(TremorzillaEntity m, @Nullable LivingEntity target) {
        if (target == null) return m.getRandom().nextInt(2);
        Vec3 d = target.position().subtract(m.position());
        float yaw = m.yBodyRot * Mth.DEG_TO_RAD;
        return d.x * Mth.cos(yaw) + d.z * Mth.sin(yaw) >= 0 ? 0 : 1;
    }

    /** That foot coming down: shake, rubble, crush. */
    private static void footDown(ServerLevel level, TremorzillaEntity m, int foot, float dmg, float shake) {
        net.minecraft.world.phys.AABB box = com.groid.cinematics.core.titan.Titans.legs(m, TremorBoss.scale(), 1F)[foot];
        com.groid.cinematics.core.titan.Titans.impact(level, m, new Vec3(box.getCenter().x, m.getY(), box.getCenter().z), box.getXsize() * 0.8, dmg * TremorBoss.hit(m), shake,
                TremorBoss.sound("tremorzilla_stomp_attack"));
    }

    /** Its breath: the moves that fire its beam, which share one rest. */
    private static boolean breath(Move mv) {
        return mv == Move.BEAM || mv == Move.SNAP || mv == Move.CROSS || mv == Move.RAKE || mv == Move.VOLLEY;
    }

    /** The rest after any breath before the next (ticks): 20 s or so at first, 15 s from the second phase, 11 s Ultra. */
    private static int breathRest(ServerLevel level, int phase) {
        return (phase >= 3 ? 220 : phase >= 2 ? 300 : 400) + level.random.nextInt(60);
    }

    /** Ends the move: the shared rest, and its own cooldown. */
    private static void end(ServerLevel level, State s, boolean ultra, int moveCd) {
        if (s.move != null) s.cd[s.move.ordinal()] = moveCd;
        Move was = s.move;
        if (was != null && breath(was)) s.breath = breathRest(level, s.phase);
        s.move = null;
        s.gcd = s.phase >= 3 ? 1 + level.random.nextInt(4) : s.phase >= 2 ? 2 + level.random.nextInt(6) : 5 + level.random.nextInt(8);
        // melee moves chain into one another
        if ((was == Move.TAIL || was == Move.STOMP || was == Move.SWIPE) && level.random.nextFloat() < (s.phase >= 3 ? 0.75F : s.phase >= 2 ? 0.6F : 0.4F)) s.gcd = 1;
    }

    private static void face(TremorzillaEntity m, Vec3 at, float step) {
        Vec3 d = at.subtract(m.position());
        if (d.horizontalDistanceSqr() < 1e-4) return;
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        m.setYRot(Mth.approachDegrees(m.getYRot(), yaw, step));
        m.setYBodyRot(m.getYRot());
        m.setYHeadRot(m.getYRot());
    }

    private static void run(ServerLevel level, TremorzillaEntity m, State s, @Nullable LivingEntity target, int phase, boolean ultra) {
        int t = s.t++;
        double reach = m.getBbWidth() * 0.5;
        float k = power(phase);
        boolean gone = target == null || !target.isAlive();
        switch (s.move) {
            case TAIL -> {
                if (!gone) face(m, target.position(), 25F);
                m.setDeltaMovement(m.getDeltaMovement().multiply(0.2, 1, 0.2));
                if (t == 0) anim(m, level.random.nextBoolean() ? TremorzillaEntity.ANIMATION_RIGHT_TAIL : TremorzillaEntity.ANIMATION_LEFT_TAIL);
                if (t == 11) {
                    ring(level, m, reach + 7, 18F * k, 2.2, 0.55, false);
                    level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_stomp_attack"), SoundSource.HOSTILE, 8F, 1.1F);
                }
                if (t >= 22) end(level, s, ultra, 36);
            }
            case STOMP -> {
                if (!gone) face(m, target.position(), 25F);
                m.setDeltaMovement(m.getDeltaMovement().multiply(0.2, 1, 0.2));
                if (t == 0) {
                    s.foot = footToward(m, target);
                    anim(m, s.foot == 0 ? TremorzillaEntity.ANIMATION_LEFT_STOMP : TremorzillaEntity.ANIMATION_RIGHT_STOMP);
                }
                if (t == 9) {
                    footDown(level, m, s.foot, 40F * k, 1.3F);
                    ring(level, m, reach + 12, 20F * k, 1.0, 1.0, true);
                    level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_stomp_attack"), SoundSource.HOSTILE, 10F, 0.7F);
                    level.sendParticles(ParticleTypes.EXPLOSION, m.getX(), m.getY() + 0.5, m.getZ(), 10, reach * 0.6, 0.3, reach * 0.6, 0);
                }
                if (t >= 20) end(level, s, ultra, 50);
            }
            case RUSH -> {
                if (t < 14) {
                    // wind-up: low, roaring, the ground kicked up
                    if (!gone) face(m, target.position(), 40F);
                    m.setDeltaMovement(m.getDeltaMovement().multiply(0.1, 1, 0.1));
                    if (t == 0) {
                        anim(m, TremorzillaEntity.ANIMATION_ROAR_1);
                        level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 8F, 1.3F);
                    }
                    level.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 0.2, m.getZ(), 6, reach * 0.5, 0.1, reach * 0.5, 0.04);
                    if (t == 13) s.dir = gone ? m.getLookAngle().multiply(1, 0, 1).normalize() : target.position().subtract(m.position()).multiply(1, 0, 1).normalize();
                    return;
                }
                double speed = ultra ? 1.5 : 1.15;
                m.setDeltaMovement(s.dir.x * speed, m.getDeltaMovement().y, s.dir.z * speed);
                m.hasImpulse = true;
                m.setYRot((float) (Mth.atan2(s.dir.z, s.dir.x) * Mth.RAD_TO_DEG) - 90F);
                m.setYBodyRot(m.getYRot());
                if (t % 2 == 0) {
                    m.breakBlocksInBoundingBox(ultra ? 3.5F : 2.5F);
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(1.5, 0, 1.5), e -> !(e instanceof TremorzillaEntity) && e.isAlive())) {
                        e.hurt(m.damageSources().mobAttack(m), 24F * k * TremorBoss.hit(m));
                        e.push(s.dir.x * 3, 0.9, s.dir.z * 3);
                        e.hurtMarked = true;
                    }
                }
                if (t > 18 && m.horizontalCollision) {
                    level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 10F, 0.6F);
                    level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, m.getX() + s.dir.x * reach, m.getY() + 2, m.getZ() + s.dir.z * reach, 2, 1, 1, 1, 0);
                    stagger(level, m, s, 60);
                    end(level, s, ultra, 140);
                } else if (t >= 44) end(level, s, ultra, 110);
            }
            case GRAB -> grab(level, m, s, target, ultra, t, gone);
            case BEAM -> breath(level, m, s, target, gone, ultra, t, phase >= 3 ? 18 : phase >= 2 ? 26 : 40, phase >= 3 ? 110 : phase >= 2 ? 90 : 70,
                    phase >= 3 ? 0.24 : phase >= 2 ? 0.16 : 0.1, phase >= 3 ? 35 : phase >= 2 ? 55 : 90);
            case SNAP -> breath(level, m, s, target, gone, ultra, t, phase >= 3 ? 8 : phase >= 2 ? 10 : 14, phase >= 3 ? 36 : phase >= 2 ? 30 : 24,
                    phase >= 3 ? 0.3 : phase >= 2 ? 0.22 : 0.15, phase >= 3 ? 30 : phase >= 2 ? 45 : 70);
            case CROSS -> cross(level, m, s, target, ultra, t, gone);
            case SWIPE -> {
                if (!gone) face(m, target.position(), 35F);
                m.setDeltaMovement(m.getDeltaMovement().multiply(0.2, 1, 0.2));
                if (t == 0) anim(m, level.random.nextBoolean() ? TremorzillaEntity.ANIMATION_RIGHT_SCRATCH : TremorzillaEntity.ANIMATION_LEFT_SCRATCH);
                if (t == 8) {
                    Vec3 look = Vec3.directionFromRotation(0, m.getYRot());
                    double rr = reach + 9;
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(rr), e -> !(e instanceof TremorzillaEntity) && e.isAlive())) {
                        Vec3 to = e.position().subtract(m.position()).multiply(1, 0, 1);
                        double dd = to.length();
                        if (dd > rr + e.getBbWidth() || (dd > 1e-3 && to.scale(1 / dd).dot(look) < 0.2)) continue;
                        e.hurt(m.damageSources().mobAttack(m), 16F * k * TremorBoss.hit(m));
                        Vec3 dir = dd < 1e-3 ? look : to.scale(1 / dd);
                        e.push(dir.x * 1.8, 0.5, dir.z * 1.8);
                        e.hurtMarked = true;
                    }
                    level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_stomp_attack"), SoundSource.HOSTILE, 7F, 1.4F);
                }
                if (t >= 16) end(level, s, ultra, 8);
            }
            case ROAR -> roar(level, m, s, target, ultra, t, gone);
            case QUAKE -> quake(level, m, s, target, ultra, t, gone);
            case RAKE -> rake(level, m, s, target, ultra, t, gone);
            case VOLLEY -> volley(level, m, s, target, ultra, t, gone);
        }
    }

    /** The grab: it snatches a player in its jaws, its spines charge, and it blasts them point-blank, unless it is hurt enough to let go. */
    private static void grab(ServerLevel level, TremorzillaEntity m, State s, @Nullable LivingEntity target, boolean ultra, int t, boolean gone) {
        LivingEntity victim = s.victim == null ? null : level.getEntity(s.victim) instanceof LivingEntity le ? le : null;
        if (t < 8) {
            if (!gone) face(m, target.position(), 40F);
            m.setDeltaMovement(m.getDeltaMovement().multiply(0.1, 1, 0.1));
            if (t == 0) anim(m, TremorzillaEntity.ANIMATION_BITE);
            return;
        }
        if (t == 8) {
            if (gone || m.distanceTo(target) > m.getBbWidth() * 0.5 + 10) {
                end(level, s, ultra, 90);
                return;
            }
            s.victim = target.getUUID();
            s.hpAtGrab = m.getHealth();
            victim = target;
            level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 10F, 1.0F);
        }
        if (victim == null || !victim.isAlive()) {
            m.setCharge(0);
            m.wantsToUseBeamFromServer = false;
            s.victim = null;
            end(level, s, ultra, 200);
            return;
        }
        m.setDeltaMovement(m.getDeltaMovement().multiply(0.05, 1, 0.05));
        Vec3 mouth = m.getBeamShootFrom(1F);
        victim.teleportTo(mouth.x, mouth.y - victim.getBbHeight() * 0.5, mouth.z);
        victim.setDeltaMovement(Vec3.ZERO);
        victim.fallDistance = 0;
        victim.hurtMarked = true;
        int blast = t - 8;
        if (blast < 40) m.setCharge(Math.round(1000F * blast / 40F));
        if (blast % 5 == 0) level.sendParticles(ParticleTypes.END_ROD, mouth.x, mouth.y, mouth.z, 6, 0.4, 0.4, 0.4, 0.05);
        // broken free: hurt enough since it grabbed
        if (s.hpAtGrab - m.getHealth() >= m.getMaxHealth() * 0.025F) {
            Vec3 out = victim.position().subtract(m.position()).multiply(1, 0, 1).normalize();
            victim.push(out.x * 2, 0.6, out.z * 2);
            victim.hurtMarked = true;
            m.setCharge(0);
            s.victim = null;
            stagger(level, m, s, 50);
            end(level, s, ultra, 260);
            return;
        }
        if (blast == 40) {
            m.setCharge(1000);
            m.wantsToUseBeamFromServer = true;
            m.setTarget(victim);
            level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_beam_start"), SoundSource.HOSTILE, 10F, 1.0F);
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, mouth.x, mouth.y, mouth.z, 1, 0, 0, 0, 0);
            victim.hurt(com.github.alexmodguy.alexscaves.server.misc.ACDamageTypes.causeTremorzillaBeamDamage(level.registryAccess(), m), 100F * TremorBoss.hit(m));
        }
        if (blast >= 52) {
            m.wantsToUseBeamFromServer = false;
            m.setCharge(0);
            if (victim.isAlive()) {
                Vec3 out = victim.position().subtract(m.position()).multiply(1, 0, 1).normalize();
                victim.push(out.x * 2.5, 0.8, out.z * 2.5);
                victim.hurtMarked = true;
            }
            s.victim = null;
            stagger(level, m, s, 50);
            end(level, s, ultra, 300);
        }
    }

    /**
     * The roar: it rears and lets go at whatever is in front of it. Everything near is blown back off its feet; anyone in
     * the cone it faces is slowed and their sight darkened a moment. Nothing hurt: it is the warning of what comes next.
     */
    private static void roar(ServerLevel level, TremorzillaEntity m, State s, @Nullable LivingEntity target, boolean ultra, int t, boolean gone) {
        if (!gone) face(m, target.position(), 20F);
        m.setDeltaMovement(m.getDeltaMovement().multiply(0.1, 1, 0.1));
        if (t == 0) anim(m, TremorzillaEntity.ANIMATION_ROAR_2);
        if (t == 14) {
            level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_roar"), SoundSource.HOSTILE, 16F, ultra ? 0.7F : 0.85F);
            Vec3 look = Vec3.directionFromRotation(0, m.getYRot());
            Vec3 c = m.position();
            double reach = m.getBbWidth() * 0.5 + 40;
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(reach), e -> !(e instanceof TremorzillaEntity) && e.isAlive())) {
                Vec3 to = e.position().subtract(c).multiply(1, 0, 1);
                double d = to.length();
                if (d > reach) continue;
                Vec3 dir = d < 1e-3 ? look : to.scale(1 / d);
                boolean infront = dir.dot(look) > 0.5;
                double f = 1 - d / reach;
                if (infront || d < m.getBbWidth()) {
                    e.push(dir.x * 2.2 * f, 0.5 * f, dir.z * 2.2 * f);
                    e.hurtMarked = true;
                }
                if (infront) {
                    e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 60, ultra ? 2 : 1));
                    e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 50, 0));
                }
            }
            for (int i = 0; i < 30; i++) {
                double a = Math.toRadians(m.getYRot() + 90 + (i - 15) * 4);
                Vec3 head = m.getBeamShootFrom(1F);
                level.sendParticles(ParticleTypes.CLOUD, head.x, head.y, head.z, 0, Math.cos(a) * 2.5, -0.05, Math.sin(a) * 2.5, 1);
            }
        }
        if (t > 14 && t < 44 && t % 3 == 0) {
            Vec3 head = m.getBeamShootFrom(1F);
            level.sendParticles(ParticleTypes.POOF, head.x, head.y, head.z, 4, 1, 1, 1, 0.2);
        }
        if (t >= 56) end(level, s, ultra, 320);
    }

    /**
     * The quake: it rears and drives one foot down, then the other; each slam sends a ring of broken ground running out from it
     * across 40 blocks. The ring hurts and throws what is standing on the ground as it passes (jump it); the slam itself crushes
     * what is close.
     */
    private static void quake(ServerLevel level, TremorzillaEntity m, State s, @Nullable LivingEntity target, boolean ultra, int t, boolean gone) {
        if (!gone && t < 20) face(m, target.position(), 20F);
        m.setDeltaMovement(m.getDeltaMovement().multiply(0.1, 1, 0.1));
        if (t == 0) {
            anim(m, TremorzillaEntity.ANIMATION_ROAR_2);
            level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_roar"), SoundSource.HOSTILE, 16F, 0.6F);
        }
        float k = power(s.phase);
        double reach = m.getBbWidth() * 0.5;
        int[] slams = {20, 44};
        for (int i = 0; i < slams.length; i++) {
            int at = slams[i];
            if (t == at - 9) anim(m, i == 0 ? TremorzillaEntity.ANIMATION_RIGHT_STOMP : TremorzillaEntity.ANIMATION_LEFT_STOMP);
            if (t == at) {
                s.struck.clear();
                footDown(level, m, i == 0 ? 1 : 0, 40F * k, 1.5F);
                ring(level, m, reach + 6, 26F * k, 1.2, 1.1, true);
                level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_stomp_attack"), SoundSource.HOSTILE, 14F, 0.5F);
                level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 10F, 0.4F);
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, m.getX(), m.getY() + 0.5, m.getZ(), 2, reach * 0.4, 0.2, reach * 0.4, 0);
            }
            // the ring running out, two blocks a tick
            if (t > at && t <= at + 20) wave(level, m, s, reach + 2.0 * (t - at), 14F * k);
        }
        if (t >= 70) end(level, s, ultra, 170);
    }

    /** One tick of a quake's ring at {@code r}: the ground thrown up along it, what stands on it (once a ring) hurt and launched. */
    private static void wave(ServerLevel level, TremorzillaEntity m, State s, double r, float dmg) {
        Vec3 c = m.position();
        int n = (int) Math.min(64, 8 + r * 1.5);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            double x = c.x + Math.cos(a) * r, z = c.z + Math.sin(a) * r;
            int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
            var ground = level.getBlockState(new net.minecraft.core.BlockPos(Mth.floor(x), y - 1, Mth.floor(z)));
            if (!ground.isAir()) level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, ground), x, y + 0.2, z, 3, 0.4, 0.1, 0.4, 0.3);
        }
        if (Mth.floor(r) % 6 == 0) level.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 4F, 0.3F);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(r + 2, 4, r + 2), e -> !(e instanceof TremorzillaEntity) && e.isAlive())) {
            double d = Math.sqrt(e.distanceToSqr(c.x, e.getY(), c.z));
            if (d < r - 2.5 || d > r + 1 || !e.onGround() || !s.struck.add(e.getId())) continue;
            e.hurt(m.damageSources().mobAttack(m), dmg * TremorBoss.hit(m));
            Vec3 out = e.position().subtract(c).multiply(1, 0, 1).normalize();
            e.push(out.x * 0.8, 1.0, out.z * 0.8);
            e.hurtMarked = true;
        }
    }

    /**
     * The rake: its spines light, its head goes back, and its breath comes down on the ground in front of it and is dragged out
     * at the target and past them, the ground blowing up along the line a moment after it passes.
     */
    private static void rake(ServerLevel level, TremorzillaEntity m, State s, @Nullable LivingEntity target, boolean ultra, int t, boolean gone) {
        m.setDeltaMovement(m.getDeltaMovement().multiply(0.1, 1, 0.1));
        int charge = ultra ? 20 : 30, fire = charge + TremorBeats.PREPARE, drag = 44;
        if (t == 0) {
            anim(m, TremorzillaEntity.ANIMATION_ROAR_1);
            level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 10F, 0.9F);
        }
        if (t < charge) {
            if (!gone) face(m, target.position(), 15F);
            TremorBeam.charge(m, t / (float) charge);
            // where it will fall: fixed now, from just ahead of its feet out past the target
            if (t == charge - 1) {
                Vec3 to = gone ? m.position().add(Vec3.directionFromRotation(0, m.getYRot()).scale(40)) : target.position();
                Vec3 dir = to.subtract(m.position()).multiply(1, 0, 1).normalize();
                s.dir = dir;
                s.far = Math.sqrt(to.subtract(m.position()).horizontalDistanceSqr()) + 16;
            }
            return;
        }
        if (t == charge) TremorBeam.prepare(m);
        if (t >= fire && t < fire + drag) {
            float u = (t - fire) / (float) drag;
            double reach = m.getBbWidth() * 0.5 + 3;
            double d = Mth.lerp(u, reach, Math.max(reach + 10, s.far));
            Vec3 p = m.position().add(s.dir.scale(d));
            double y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(p.x), Mth.floor(p.z));
            Vec3 ground = new Vec3(p.x, y, p.z);
            TremorBeam.aim(m, ground);
            level.sendParticles(ParticleTypes.CLOUD, ground.x, ground.y + 0.5, ground.z, 4, 1.2, 0.4, 1.2, 0.1);
            if ((t - fire) % 4 == 0) TremorBoss.strike(level, ground, level.getGameTime() + 6, m);
        }
        if (t == fire + drag) TremorBeam.stop(m, !ultra);
        if (t >= fire + drag + 6) end(level, s, ultra, ultra ? 120 : 180);
    }

    /** The volley (second phase on): its breath straight up into the sky, then bolts of it coming down around the target, each marked first. */
    private static void volley(ServerLevel level, TremorzillaEntity m, State s, @Nullable LivingEntity target, boolean ultra, int t, boolean gone) {
        m.setDeltaMovement(m.getDeltaMovement().multiply(0.1, 1, 0.1));
        int charge = 24, fire = charge + TremorBeats.PREPARE;
        if (t == 0) {
            anim(m, TremorzillaEntity.ANIMATION_ROAR_2);
            level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 10F, 0.7F);
        }
        if (t < charge) {
            if (!gone) face(m, target.position(), 15F);
            TremorBeam.charge(m, t / (float) charge);
        }
        if (t == charge) TremorBeam.prepare(m);
        if (t >= fire && t < fire + 24) TremorBeam.aim(m, TremorBeam.mouth(m).add(Vec3.directionFromRotation(0, m.getYRot()).scale(10)).add(0, 100, 0));
        if (t == fire + 8 && !gone) TremorBoss.barrage(level, m, target, ultra ? 16 : 10, ultra ? 22 : 16);
        if (t == fire + 24) TremorBeam.stop(m, !ultra);
        if (t >= fire + 30) end(level, s, ultra, ultra ? 200 : 260);
    }

    /** How hard its blows land by phase: green, ash, Ultra. */
    private static float power(int phase) {
        return phase >= 3 ? 1.6F : phase >= 2 ? 1.3F : 1F;
    }

    /** Where to aim at the target: its chest, {@code ahead} ticks along at the pace it has been moving. */
    private static Vec3 lead(State s, LivingEntity target, double ahead) {
        return target.position().add(0, target.getBbHeight() * 0.5, 0).add(s.pace.multiply(1, 0, 1).scale(ahead));
    }

    /**
     * Its breath (the beam, and the snap: the same on a shorter charge and burn): the spines light over {@code charge} ticks, the
     * breath is made ready, then the beam burns for {@code burn} ticks. It opens a little short of them and runs after them, the aim
     * closing {@code rate} of the way on where they are going each tick, the body turning with it.
     */
    private static void breath(ServerLevel level, TremorzillaEntity m, State s, @Nullable LivingEntity target, boolean gone, boolean ultra, int t,
                               int charge, int burn, double rate, int cd) {
        m.setDeltaMovement(m.getDeltaMovement().multiply(0.1, 1, 0.1));
        int fire = charge + TremorBeats.PREPARE;
        if (t == 0) {
            if (charge >= 20) anim(m, TremorzillaEntity.ANIMATION_ROAR_1);
            level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 10F, charge >= 20 ? 0.8F : 1.2F);
        }
        if (t < fire && !gone) face(m, target.position(), 15F);
        if (t < charge) TremorBeam.charge(m, t / (float) charge);
        if (t == charge) TremorBeam.prepare(m);
        if (t >= fire && t < fire + burn) {
            if (t == fire) {
                // it opens short of them, between them and its feet, and walks the beam on
                Vec3 at = gone ? TremorBeam.mouth(m).add(Vec3.directionFromRotation(0, m.getYRot()).scale(30)) : lead(s, target, 0);
                s.aim = at.add(m.position().subtract(at).multiply(1, 0, 1).normalize().scale(10)).add(0, -2, 0);
            }
            if (!gone && s.aim != null) s.aim = s.aim.lerp(lead(s, target, 8), rate);
            if (s.aim != null) {
                face(m, s.aim, ultra ? 14F : 9F);
                TremorBeam.aim(m, s.aim);
            }
        }
        if (t == fire + burn) {
            TremorBeam.stop(m, !ultra);
            s.aim = null;
        }
        if (t >= fire + burn + 4) end(level, s, ultra, cd);
    }

    /**
     * The cross (second phase on): its breath comes down on the ground to one side of the target and is dragged across through
     * them and out the other side, the line kept on them as they run; the ground behind it blows up a moment later.
     */
    private static void cross(ServerLevel level, TremorzillaEntity m, State s, @Nullable LivingEntity target, boolean ultra, int t, boolean gone) {
        m.setDeltaMovement(m.getDeltaMovement().multiply(0.1, 1, 0.1));
        int charge = ultra ? 14 : 20, fire = charge + TremorBeats.PREPARE, sweep = ultra ? 28 : 38;
        if (t == 0) {
            anim(m, TremorzillaEntity.ANIMATION_ROAR_1);
            level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 10F, 1.0F);
        }
        if (t < charge) {
            if (!gone) face(m, target.position(), 15F);
            TremorBeam.charge(m, t / (float) charge);
            if (t == charge - 1) {
                Vec3 to = (gone ? m.position().add(Vec3.directionFromRotation(0, m.getYRot()).scale(30)) : target.position()).subtract(m.position()).multiply(1, 0, 1).normalize();
                // across the line to them, from a side picked at random
                s.dir = new Vec3(-to.z, 0, to.x).scale(level.random.nextBoolean() ? 1 : -1);
                s.aim = gone ? m.position().add(to.scale(30)) : target.position();
            }
            return;
        }
        if (t == charge) TremorBeam.prepare(m);
        if (t >= fire && t < fire + sweep && s.aim != null) {
            if (!gone) s.aim = s.aim.lerp(target.position(), 0.35);
            float u = (t - fire) / (float) sweep;
            Vec3 p = s.aim.add(s.dir.scale(Mth.lerp(u, -26.0, 26.0)));
            double y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(p.x), Mth.floor(p.z));
            Vec3 ground = new Vec3(p.x, y, p.z);
            face(m, ground, 25F);
            TremorBeam.aim(m, ground);
            level.sendParticles(ParticleTypes.CLOUD, ground.x, ground.y + 0.5, ground.z, 4, 1.2, 0.4, 1.2, 0.1);
            if ((t - fire) % 3 == 0) TremorBoss.strike(level, ground, level.getGameTime() + 8, m);
        }
        if (t == fire + sweep) {
            TremorBeam.stop(m, !ultra);
            s.aim = null;
        }
        if (t >= fire + sweep + 6) end(level, s, ultra, ultra ? 110 : 160);
    }

    private static void stagger(ServerLevel level, TremorzillaEntity m, State s, int ticks) {
        s.staggerUntil = level.getGameTime() + ticks;
        TremorBoss.applyLook(m);
    }

    private static void anim(TremorzillaEntity m, Animation a) {
        m.setAnimation(a);
        m.setAnimationTick(0);
    }

    /** One blow to everything near it: hurt, thrown. {@code grounded} limits it to what is on the ground (a stomp can be jumped). */
    private static void ring(ServerLevel level, TremorzillaEntity m, double radius, float dmg, double out, double up, boolean grounded) {
        Vec3 c = m.position();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(radius), e -> !(e instanceof TremorzillaEntity) && e.isAlive())) {
            if (Math.sqrt(e.distanceToSqr(m)) > radius + m.getBbWidth() * 0.5) continue;
            if (grounded && !e.onGround()) continue;
            e.hurt(m.damageSources().mobAttack(m), dmg * TremorBoss.hit(m));
            Vec3 dir = e.position().subtract(c).multiply(1, 0, 1).normalize();
            e.push(dir.x * out, up, dir.z * out);
            e.hurtMarked = true;
        }
        for (int i = 0; i < 40; i++) {
            double a = Math.PI * 2 * i / 40;
            level.sendParticles(ParticleTypes.POOF, c.x + Math.cos(a) * 2, c.y + 0.4, c.z + Math.sin(a) * 2, 0, Math.cos(a) * 1.6, 0.05, Math.sin(a) * 1.6, 1);
        }
    }

    /** A chain of blasts walking out around it, {@code gap} ticks apart (the phase change, the meltdown). */
    static void chain(ServerLevel level, TremorzillaEntity m, int blasts, int gap) {
        Vec3 c = m.position();
        float reach = 8 + m.getBbWidth();
        for (int i = 0; i < blasts; i++) {
            double a = Math.PI * 2 * i / blasts + level.random.nextDouble() * 0.4, r = reach * (0.4 + 0.6 * i / blasts);
            TremorBoss.strike(level, new Vec3(c.x + Math.cos(a) * r, c.y, c.z + Math.sin(a) * r), level.getGameTime() + 4L + (long) i * gap, m);
        }
    }
}
