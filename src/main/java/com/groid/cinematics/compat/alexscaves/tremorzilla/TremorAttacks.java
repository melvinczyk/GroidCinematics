package com.groid.cinematics.compat.alexscaves.tremorzilla;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.github.alexthe666.citadel.animation.Animation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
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
    private enum Move {TAIL, STOMP, RUSH, GRAB, BEAM, ROAR}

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
        boolean tailSide;
        float weak;
        final List<Wave> waves = new ArrayList<>();

        State() {
            cd[Move.ATOMIC.ordinal()] = 240;
        }
    }

    private static final Map<TremorzillaEntity, State> STATES = new WeakHashMap<>();

    private TremorAttacks() {}

    static boolean staggered(TremorzillaEntity m) {
        State s = STATES.get(m);
        return s != null && s.staggerUntil > m.level().getGameTime();
    }

    /** 0 hide only, 1 the lit part of the spines, 2 spines and belly core all open (discharge, stagger). */
    private static int exposure(TremorzillaEntity m, State s) {
        if (s == null) return 0;
        if (s.staggerUntil > m.level().getGameTime()) return 2;
        if (s.move == Move.ATOMIC) return s.t > atomicWindow(m) ? 2 : 1;
        if (s.move == Move.GRAB && s.t >= 8) return 1;
        return 0;
    }

    private static float lit(TremorzillaEntity m, State s) {
        if (exposure(m, s) == 2) return 1F;
        return Mth.clamp(m.getCharge() / 1000F, 0F, 1F);
    }

    private static int atomicWindow(TremorzillaEntity m) {
        int ph = TremorBoss.phase(m);
        return ph >= 3 ? 80 : ph == 2 ? 90 : 100;
    }

    private static Vec3 fwd(TremorzillaEntity m) {
        float y = m.yBodyRot * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(y), 0, Mth.cos(y));
    }

    /** The dorsal spines as points, tail (0) to neck (1). */
    private static Vec3 spine(TremorzillaEntity m, double k) {
        double w = m.getBbWidth(), h = m.getBbHeight();
        double f = Mth.lerp(k, -0.45, 0.2) * w, u = Mth.lerp(k, 0.12, 0.8) * h + 0.1 * h * Math.sin(k * Math.PI);
        return m.position().add(fwd(m).scale(f)).add(0, u, 0);
    }

    private static Vec3 core(TremorzillaEntity m) {
        return m.position().add(fwd(m).scale(0.3 * m.getBbWidth())).add(0, 0.4 * m.getBbHeight(), 0);
    }

    /** Where a blow landed: the projectile itself, or the first point of its box a melee attacker's aim crosses. */
    private static Vec3 impact(TremorzillaEntity m, DamageSource src) {
        Entity direct = src.getDirectEntity();
        if (direct == null) return null;
        if (direct != src.getEntity() || !(direct instanceof LivingEntity att)) return direct.position();
        Vec3 eye = att.getEyePosition(), to = eye.add(att.getLookAngle().scale(40));
        AABB box = m.getBoundingBox();
        Optional<Vec3> hit = box.clip(eye, to);
        return hit.orElse(new Vec3(Mth.clamp(eye.x, box.minX, box.maxX), Mth.clamp(eye.y, box.minY, box.maxY), Mth.clamp(eye.z, box.minZ, box.maxZ)));
    }

    private static boolean weakSpot(TremorzillaEntity m, State s, DamageSource src) {
        int ex = exposure(m, s);
        if (ex == 0) return false;
        Vec3 at = impact(m, src);
        if (at == null) return false;
        double r = 1 + 0.14 * m.getBbHeight();
        if (ex == 2 && at.distanceTo(core(m)) <= r + 0.06 * m.getBbHeight()) return true;
        float lit = lit(m, s);
        for (int i = 0; i <= 12; i++) {
            double k = i / 12.0;
            if (k <= lit + 1e-6 && at.distanceTo(spine(m, k)) <= r) return true;
        }
        return false;
    }

    /**
     * The armored hide: a blow lands at a fifth of its force anywhere but a glowing spine (or, open, the belly core).
     * Lit spines hit during an atomic charge add up toward breaking it.
     */
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof TremorzillaEntity m) || !TremorBoss.isBoss(m) || TremorBoss.inScene(m)) return;
        DamageSource src = event.getSource();
        if (src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || src.getEntity() instanceof TremorzillaEntity) return;
        State s = STATES.get(m);
        boolean open = staggered(m);
        boolean weak = weakSpot(m, s, src);
        float amount = event.getAmount();
        if (weak) {
            if (open) amount *= 1.5F;
            if (s != null && s.move == Move.ATOMIC && s.t <= atomicWindow(m)) s.weak += amount;
            if (m.level() instanceof ServerLevel level) {
                Vec3 at = impact(m, src);
                if (at != null && level.getGameTime() % 2 == 0) {
                    level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 8, 0.4, 0.4, 0.4, 0.3);
                    level.playSound(null, BlockPos.containing(at), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 1.5F, 1.4F);
                }
            }
        } else {
            amount *= exposure(m, s) == 2 ? ARMOR_OPEN : ARMOR;
            if (m.level() instanceof ServerLevel level && level.getGameTime() % 3 == 0) {
                Vec3 at = impact(m, src);
                if (at != null) {
                    level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 2, 0.2, 0.2, 0.2, 0.05);
                    level.playSound(null, BlockPos.containing(at), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.35F, 1.9F);
                }
            }
        }
        event.setAmount(amount);
    }

    /** The form's light, for the telegraphs: green, violet, ash-white. */
    private static Vector3f tint(TremorzillaEntity m) {
        return switch (TremorBoss.phase(m)) {
            case 2 -> new Vector3f(0.62F, 0.2F, 1F);
            case 3 -> new Vector3f(0.97F, 0.97F, 1F);
            default -> new Vector3f(0.3F, 1F, 0.15F);
        };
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
        waves(level, m, s, now);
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
        double d = m.distanceTo(target), reach = m.getBbWidth() * 0.5;
        RandomSourceHolder r = new RandomSourceHolder(level);
        Move pick = null;
        if (d < 110 && s.cd[Move.ATOMIC.ordinal()] <= 0 && r.chance(0.6)) pick = Move.ATOMIC;
        else if (phase >= 2 && d < reach + 8 && s.cd[Move.GRAB.ordinal()] <= 0 && r.chance(0.45)) pick = Move.GRAB;
        else if (d < reach + 6) pick = r.chance(0.5) && s.cd[Move.TAIL.ordinal()] <= 0 ? Move.TAIL : s.cd[Move.STOMP.ordinal()] <= 0 ? Move.STOMP : null;
        else if (d < 70 && !m.isInWaterOrBubble() && s.cd[Move.RUSH.ordinal()] <= 0 && r.chance(0.5)) pick = Move.RUSH;
        else if (d > reach + 16 && d < 90 && s.cd[Move.BEAM.ordinal()] <= 0 && r.chance(phase >= 2 ? 0.35 : 0.2)) pick = Move.BEAM;
        else if (d < reach + 40 && s.cd[Move.ROAR.ordinal()] <= 0 && r.chance(0.25)) pick = Move.ROAR;
        if (pick == null) return false;
        s.move = pick;
        s.t = 0;
        run(level, m, s, target, phase, ultra);
        return s.move != null;
    }

    private record RandomSourceHolder(ServerLevel level) {
        boolean chance(double p) {
            return level.random.nextDouble() < p;
        }
    }

    /** Ends the move: the shared rest, and its own cooldown. */
    private static void end(ServerLevel level, State s, boolean ultra, int moveCd) {
        if (s.move != null) s.cd[s.move.ordinal()] = moveCd;
        s.move = null;
        s.gcd = (ultra ? 12 : 24) + level.random.nextInt(ultra ? 14 : 22);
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
                if (t == 0) {
                    s.tailSide = level.random.nextBoolean();
                    anim(m, s.tailSide ? TremorzillaEntity.ANIMATION_RIGHT_TAIL : TremorzillaEntity.ANIMATION_LEFT_TAIL);
                }
                if (t == 11 || (phase >= 2 && t == 29)) {
                    ring(level, m, reach + 7, 18F * k, 2.2, 0.55, false);
                    level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_stomp_attack"), SoundSource.HOSTILE, 8F, 1.1F);
                }
                // phase two on: the whip comes back the other way
                if (phase >= 2 && t == 18) anim(m, s.tailSide ? TremorzillaEntity.ANIMATION_LEFT_TAIL : TremorzillaEntity.ANIMATION_RIGHT_TAIL);
                if (t >= (phase >= 2 ? 40 : 22)) end(level, s, ultra, 50);
            }
            case STOMP -> {
                if (!gone) face(m, target.position(), 25F);
                m.setDeltaMovement(m.getDeltaMovement().multiply(0.2, 1, 0.2));
                if (t == 0) anim(m, level.random.nextBoolean() ? TremorzillaEntity.ANIMATION_RIGHT_STOMP : TremorzillaEntity.ANIMATION_LEFT_STOMP);
                if (t == 9) {
                    ring(level, m, reach + 12, 20F * k, 1.0, 1.0, true);
                    level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_stomp_attack"), SoundSource.HOSTILE, 10F, 0.7F);
                    level.sendParticles(ParticleTypes.EXPLOSION, m.getX(), m.getY() + 0.5, m.getZ(), 10, reach * 0.6, 0.3, reach * 0.6, 0);
                    // phase two on: shock waves roll out across the ground behind it (jump them)
                    if (phase >= 2) for (int i = 1; i <= (ultra ? 3 : 2); i++) s.waves.add(new Wave(m.position(), now(level) + i * 12L, 70, 14F * k));
                }
                if (t >= 20) end(level, s, ultra, 70);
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
            case ATOMIC -> atomic(level, m, s, target, phase, ultra, t, gone);
            case BARRAGE -> {
                if (!gone) face(m, target.position(), 10F);
                m.setDeltaMovement(m.getDeltaMovement().multiply(0.1, 1, 0.1));
                int bolts = ultra ? 12 : 8;
                if (t == 0) {
                    anim(m, TremorzillaEntity.ANIMATION_ROAR_1);
                    level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 10F, 1.1F);
                }
                if (t >= 20 && t % 6 == 2 && (t - 20) / 6 < bolts && !gone) {
                    Vec3 lead = target.position().add(target.getDeltaMovement().scale(22)).add((level.random.nextDouble() - 0.5) * 8, 0, (level.random.nextDouble() - 0.5) * 8);
                    TremorBoss.strike(level, lead, now(level) + 24, m);
                }
                if (t >= 20 + bolts * 6 + 10) end(level, s, ultra, 360);
            }
            case GRAB -> grab(level, m, s, target, ultra, t, gone);
            case BEAM -> {
                if (!gone) face(m, target.position(), 12F);
                m.setDeltaMovement(m.getDeltaMovement().multiply(0.1, 1, 0.1));
                if (t == 0) {
                    anim(m, TremorzillaEntity.ANIMATION_ROAR_1);
                    level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 10F, 0.8F);
                }
                if (t < 40) m.setCharge(Math.round(1000F * t / 40F));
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
                        end(level, s, ultra, phase >= 2 ? 300 : 480);
                    }
                }
            }
            case ROAR -> roar(level, m, s, target, ultra, t, gone);
        }
    }


    private static long now(ServerLevel level) {
        return level.getGameTime();
    }

    /** Stomp shock waves: a ring running out across the ground that hurts and throws whatever is standing in its band. */
    private static void waves(ServerLevel level, TremorzillaEntity m, State s, long now) {
        for (var it = s.waves.iterator(); it.hasNext(); ) {
            Wave w = it.next();
            if (now < w.start) continue;
            double r = 4 + (now - w.start) * 1.6;
            if (r > w.max) {
                it.remove();
                continue;
            }
            for (int i = 0; i < 36; i++) {
                double a = Math.PI * 2 * i / 36;
                level.sendParticles(ParticleTypes.POOF, w.c.x + Math.cos(a) * r, w.c.y + 0.3, w.c.z + Math.sin(a) * r, 0, 0, 0.25, 0, 1);
            }
            if (now % 2 == 0) level.playSound(null, BlockPos.containing(w.c), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 1.4F);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(w.c, w.c).inflate(r + 3, 6, r + 3), e -> !(e instanceof TremorzillaEntity) && e.isAlive() && e.onGround())) {
                double d = Math.sqrt(e.distanceToSqr(w.c.x, e.getY(), w.c.z));
                if (Math.abs(d - r) > 2.2) continue;
                e.hurt(m.damageSources().mobAttack(m), w.dmg);
                Vec3 out = e.position().subtract(w.c).multiply(1, 0, 1).normalize();
                e.push(out.x * 1.2, 0.7, out.z * 1.2);
                e.hurtMarked = true;
            }
        }
    }

    /**
     * The atomic charge: it plants itself and roars, the spines light tail to head over the window. Lit spines taken for
     * 3% of its health break the charge (it staggers). Left alone it lets go: a radiation blast that cover blocks absorb,
     * then it stands open for a moment, spent.
     */
    private static void atomic(ServerLevel level, TremorzillaEntity m, State s, @Nullable LivingEntity target, int phase, boolean ultra, int t, boolean gone) {
        int win = atomicWindow(m);
        m.setDeltaMovement(m.getDeltaMovement().multiply(0.05, 1, 0.05));
        if (t <= win && !gone) face(m, target.position(), 6F);
        if (t == 0) {
            anim(m, TremorzillaEntity.ANIMATION_ROAR_1);
            s.weak = 0;
            level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_charge_normal"), SoundSource.HOSTILE, 12F, ultra ? 0.7F : 0.85F);
        }
        if (t <= win) {
            float k = t / (float) win;
            m.setCharge(Math.round(1000F * k));
            if (t % 2 == 0) {
                DustParticleOptions dust = new DustParticleOptions(tint(m), 2.5F);
                for (int i = 0; i <= 12; i++) {
                    double p = i / 12.0;
                    if (p > k) break;
                    Vec3 v = spine(m, p);
                    level.sendParticles(dust, v.x, v.y, v.z, 2, 0.6, 0.6, 0.6, 0);
                }
            }
            if (t == win - 14) level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_charge_complete"), SoundSource.HOSTILE, 12F, 0.8F);
            if (t % 20 == 10) level.playSound(null, m.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 6F, 0.5F + 1.2F * k);
            if (s.weak >= m.getMaxHealth() * INTERRUPT) {
                // broken: the charge goes out of it
                m.setCharge(0);
                Vec3 c = core(m);
                level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 2, 2, 2, 2, 0);
                level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 10F, 0.7F);
                level.playSound(null, m.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 10F, 0.6F);
                anim(m, TremorzillaEntity.ANIMATION_ROAR_2);
                stagger(level, m, s, 70);
                end(level, s, ultra, 520);
                s.cd[Move.ATOMIC.ordinal()] += 120;
            }
            return;
        }
        if (t == win + 1) {
            m.setCharge(1000);
            anim(m, TremorzillaEntity.ANIMATION_ROAR_2);
            blast(level, m, ultra);
        }
        m.setCharge(Math.max(0, 1000 - 25 * (t - win - 1)));
        if (t >= win + DISCHARGE) {
            m.setCharge(0);
            end(level, s, ultra, ultra ? 380 : phase >= 2 ? 480 : 600);
        }
    }

    /** The release: a radiation blast out of the core. Solid blocks between it and a target soak it up (and the first one is scorched away). */
    private static void blast(ServerLevel level, TremorzillaEntity m, boolean ultra) {
        blast(level, m, ultra, 110, 1F);
    }

    /** Its death: the same blast, far bigger, then the ground blown out around it. Cover blocks still soak it. */
    static void meltdownBlast(ServerLevel level, TremorzillaEntity m) {
        blast(level, m, true, 200, 2F);
        TremorBoss.release(level, m, true, null);
        chain(level, m, 24, 2);
    }

    private static void blast(ServerLevel level, TremorzillaEntity m, boolean ultra, double range, float dmgMul) {
        Vec3 c = core(m);
        level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_beam_start"), SoundSource.HOSTILE, 16F, 0.5F);
        level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 16F, 0.4F);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 6, m.getBbWidth() * 0.3, 2, m.getBbWidth() * 0.3, 0);
        DustParticleOptions dust = new DustParticleOptions(tint(m), 6F);
        for (int ring = 1; ring <= 10; ring++) {
            double r = ring * range / 10;
            for (int i = 0; i < 60; i++) {
                double a = Math.PI * 2 * i / 60;
                level.sendParticles(dust, m.getX() + Math.cos(a) * r, m.getY() + 1, m.getZ() + Math.sin(a) * r, 1, 0.3, 0.8, 0.3, 0);
            }
        }
        net.minecraft.world.effect.MobEffect irradiated = net.minecraftforge.registries.ForgeRegistries.MOB_EFFECTS.getValue(new net.minecraft.resources.ResourceLocation("alexscaves", "irradiated"));
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(range), e -> !(e instanceof TremorzillaEntity) && e.isAlive())) {
            double d = e.getEyePosition().distanceTo(c);
            if (d > range) continue;
            float open = 1F - Math.min(1F, soak(level, m, c, e.getEyePosition()) / 12F);
            if (open <= 0.02F) continue;
            float falloff = (float) (1 - 0.5 * d / range);
            e.hurt(m.damageSources().mobAttack(m), (ultra ? 150F : 110F) * dmgMul * falloff * open);
            Vec3 out = e.position().subtract(m.position()).multiply(1, 0, 1).normalize();
            e.push(out.x * 2.5 * open, 0.9 * open, out.z * 2.5 * open);
            e.hurtMarked = true;
            if (irradiated != null && open > 0.5F) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(irradiated, 400, 1));
        }
    }

    /** What the blocks between {@code from} and {@code to} absorb: each costs by how hard it is to blow up; the first is blasted away. */
    private static float soak(ServerLevel level, TremorzillaEntity m, Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        int steps = (int) Math.ceil(d.length());
        float cost = 0F;
        BlockPos first = null;
        BlockPos last = null;
        for (int i = 1; i < steps; i++) {
            BlockPos p = BlockPos.containing(from.add(d.scale(i / (double) steps)));
            if (p.equals(last) || new AABB(p).intersects(m.getBoundingBox())) continue;
            last = p;
            BlockState st = level.getBlockState(p);
            if (st.isAir() || !st.isSolidRender(level, p)) continue;
            float res = st.getBlock().getExplosionResistance();
            cost += 0.5F + Math.min(res, 15F) * 0.4F;
            if (first == null && res < 20F) first = p;
            if (cost >= 12F) break;
        }
        if (first != null && cost > 0 && net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(level, m)) level.destroyBlock(first, false);
        return cost;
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
            victim.hurt(m.damageSources().mobAttack(m), 100F);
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
