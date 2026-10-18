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
 */
public final class TremorAttacks {
    private enum Move {TAIL, STOMP, RUSH, GRAB, BEAM, ROAR, SWIPE}

    private static final class State {
        Move move;
        int t;
        int gcd = 60;
        final int[] cd = new int[Move.values().length];
        Vec3 dir = Vec3.ZERO;
        @Nullable UUID victim;
        float hpAtGrab;
        long staggerUntil;
        boolean sawBeam;
        long reprisalAt;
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
        if (s.move != null) {
            run(level, m, s, target, phase, ultra);
            return s.move != null;
        }
        if (target == null || !target.isAlive() || s.gcd > 0 || m.isVehicle() || m.isTame()) return false;
        double reach = m.getBbWidth() * 0.5, edge = m.distanceTo(target) - reach;
        Move pick = pick(level, s, edge, phase, m);
        if (pick == null) return false;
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
            if (s.cd[mv.ordinal()] <= 0) for (int i = 0; i < w; i++) pool.add(mv);
        };
        // swimming: no feet under it (no stomp, no rush; it surges instead, TremorSwim)
        boolean swim = m.isTremorzillaSwimming();
        if (edge < 12) {
            add.accept(Move.SWIPE, 3);
            if (!swim) add.accept(Move.TAIL, 3);
            if (!swim) add.accept(Move.STOMP, 3);
            if (phase >= 2) add.accept(Move.GRAB, 3);
            add.accept(Move.BEAM, phase >= 2 ? 2 : 1);
            if (pool.isEmpty()) return Move.SWIPE;
        } else if (swim) {
            // in the water at range it closes in itself (swimming, surging); only now and then does it stop to breathe fire
            if (edge < 100 && level.random.nextFloat() < 0.04F) add.accept(Move.BEAM, 1);
        } else if (edge < 40) {
            if (!m.isInWaterOrBubble()) add.accept(Move.RUSH, 4);
            add.accept(Move.BEAM, 3);
            add.accept(Move.ROAR, 1);
            if (edge < 22 && !swim) add.accept(Move.STOMP, 1);
        } else if (edge < 100) {
            add.accept(Move.BEAM, 4);
            if (!m.isInWaterOrBubble()) add.accept(Move.RUSH, 3);
            add.accept(Move.ROAR, 1);
        }
        return pool.isEmpty() ? null : pool.get(level.random.nextInt(pool.size()));
    }

    /** Ends the move: the shared rest, and its own cooldown. */
    private static void end(ServerLevel level, State s, boolean ultra, int moveCd) {
        if (s.move != null) s.cd[s.move.ordinal()] = moveCd;
        Move was = s.move;
        s.move = null;
        s.gcd = (ultra ? 4 : 10) + level.random.nextInt(ultra ? 8 : 14);
        // melee moves chain into one another
        if ((was == Move.TAIL || was == Move.STOMP || was == Move.SWIPE) && level.random.nextFloat() < (ultra ? 0.6F : 0.4F)) s.gcd = 1;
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
        float k = ultra ? 1.4F : 1F;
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
                if (t == 0) anim(m, level.random.nextBoolean() ? TremorzillaEntity.ANIMATION_RIGHT_STOMP : TremorzillaEntity.ANIMATION_LEFT_STOMP);
                if (t == 9) {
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
                        e.hurt(m.damageSources().mobAttack(m), 24F * k);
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
            case BEAM -> {
                if (!gone) face(m, target.position(), 12F);
                m.setDeltaMovement(m.getDeltaMovement().multiply(0.1, 1, 0.1));
                if (t == 0) {
                    anim(m, TremorzillaEntity.ANIMATION_ROAR_1);
                    level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 10F, 0.8F);
                }
                if (t < 40) {
                    m.setCharge(Math.round(1000F * t / 40F));
                    // the spines light tail to head over the wind-up (left to itself Alex's Caves takes ten seconds over it)
                    m.setSpikesDownAmount(Math.max(m.getSpikesDownAmount(), t / 40F));
                }
                if (t == 40) {
                    m.setCharge(1000);
                    m.wantsToUseBeamFromServer = true;
                    if (!gone) m.setTarget(target);
                }
                if (t > 40) {
                    m.setCharge(1000);
                    if (m.isFiring()) s.sawBeam = true;
                    if ((s.sawBeam && !m.isFiring()) || t > 280) {
                        m.wantsToUseBeamFromServer = false;
                        s.sawBeam = false;
                        end(level, s, ultra, phase >= 2 ? 200 : 300);
                    }
                }
            }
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
                        e.hurt(m.damageSources().mobAttack(m), 16F * k);
                        Vec3 dir = dd < 1e-3 ? look : to.scale(1 / dd);
                        e.push(dir.x * 1.8, 0.5, dir.z * 1.8);
                        e.hurtMarked = true;
                    }
                    level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_stomp_attack"), SoundSource.HOSTILE, 7F, 1.4F);
                }
                if (t >= 16) end(level, s, ultra, 8);
            }
            case ROAR -> roar(level, m, s, target, ultra, t, gone);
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
        if (s.hpAtGrab - m.getHealth() >= m.getMaxHealth() * 0.04F) {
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
            victim.hurt(com.github.alexmodguy.alexscaves.server.misc.ACDamageTypes.causeTremorzillaBeamDamage(level.registryAccess(), m), 100F);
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
            e.hurt(m.damageSources().mobAttack(m), dmg);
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
