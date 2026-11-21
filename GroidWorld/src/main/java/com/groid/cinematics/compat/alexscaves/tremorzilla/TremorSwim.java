package com.groid.cinematics.compat.alexscaves.tremorzilla;

import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The boss in deep water, its home: it swims (Alex's Caves' own swim, the body laid out and the tail driving), under the surface
 * with only its spines out, very fast and turning hard, at whoever is near enough to fight; from a distance it dives and surges at
 * them, ramming up through whatever floats. With nobody near it makes for the nearest land and climbs out onto it. It steers itself here instead of Alex's Caves' water pathing, which leaves it wallowing at the top.
 * <p>
 * It does not stick: making no headway for two seconds while it means to swim, it rises to the surface and turns off to one side
 * for a moment, breaking what it is caught on. Whoever stands on the shore it hauls itself out after; in water too shallow to
 * swim it wades straight at them on its own feet (Alex's Caves' ground pathing cannot steer a body this size through water).
 */
final class TremorSwim {
    /** Cruising speed in blocks a tick by phase (green, ash, Ultra), the surge's, and how hard it turns (degrees a tick). */
    private static final double[] CRUISE = {1.5, 1.75, 2.0};
    private static final double SURGE = 2.8;
    private static final float TURN = 14F;
    /** A target nearer than this (blocks, flat) it goes for in the water; else it makes for the nearest land. */
    private static final double HUNT = 64;
    /** How far out it looks for land. */
    private static final int LAND_RANGE = 192;
    /** Water this deep under it (blocks) is deep enough to swim in. */
    private static final int DEEP = 7;

    private static final class State {
        /** The surge: ticks into it (0 none), and the game time the next may start. */
        int surge;
        long nextSurge;
        Vec3 dir = Vec3.ZERO;
        /** The water's top and how deep it is under it, looked up every few ticks. */
        double top;
        int depth;
        long lookedAt = -100;
        /** The nearest land it found, and when it looked. */
        @Nullable Vec3 land;
        long landAt = -1000;
        /** Where it was at the last check, when, and the ticks left of turning off to free itself ({@code veer}: which way). */
        @Nullable Vec3 was;
        long wasAt;
        int unstick;
        float veer;
    }

    private static final Map<TremorzillaEntity, State> STATES = new WeakHashMap<>();

    private TremorSwim() {}

    private static State state(ServerLevel level, TremorzillaEntity m) {
        State s = STATES.computeIfAbsent(m, k -> new State());
        long now = level.getGameTime();
        if (now - s.lookedAt >= 5) {
            s.lookedAt = now;
            // up to the top of the water from its feet, then down to its floor
            BlockPos.MutableBlockPos p = BlockPos.containing(m.getX(), m.getY() + 0.5, m.getZ()).mutable();
            int top = Integer.MIN_VALUE;
            for (int i = 0; i < 96 && level.getFluidState(p).is(FluidTags.WATER); i++, p.move(0, 1, 0)) top = p.getY();
            if (top == Integer.MIN_VALUE) {
                s.depth = 0;
                return s;
            }
            s.top = top + 0.9;
            p.set(p.getX(), top, p.getZ());
            int d = 0;
            while (d < 96 && level.getFluidState(p).is(FluidTags.WATER)) {
                d++;
                p.move(0, -1, 0);
            }
            s.depth = d;
        }
        return s;
    }

    /**
     * The nearest shore, looked for every few seconds in rings out to {@link #LAND_RANGE}: the first column whose top is solid ground
     * (not water) no lower than a few blocks under the water's top. Null if none is in reach (the open ocean).
     */
    @Nullable
    private static Vec3 land(ServerLevel level, TremorzillaEntity m, State s) {
        long now = level.getGameTime();
        if (now - s.landAt < 80) return s.land;
        s.landAt = now;
        s.land = null;
        int cx = m.getBlockX(), cz = m.getBlockZ();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int r = 8; r <= LAND_RANGE; r += 6) {
            int n = Math.max(16, r / 2);
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n;
                int x = cx + (int) Math.round(Math.cos(a) * r), z = cz + (int) Math.round(Math.sin(a) * r);
                if (!level.hasChunkAt(p.set(x, m.getBlockY(), z))) continue;
                int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (y < s.top - 4 || !level.getFluidState(p.set(x, y - 1, z)).isEmpty()) continue;
                s.land = new Vec3(x + 0.5, y, z + 0.5);
                return s.land;
            }
        }
        return null;
    }

    /** In water deep enough to swim. */
    static boolean deep(ServerLevel level, TremorzillaEntity m) {
        return m.isInWater() && state(level, m).depth >= DEEP;
    }

    /** One tick of its swimming, when it is not busy with a move. False when it is not in deep water (its own legs then). */
    static boolean tick(ServerLevel level, TremorzillaEntity m, @Nullable LivingEntity target, int phase) {
        boolean near = target != null && target.isAlive() && target.distanceToSqr(m.getX(), target.getY(), m.getZ()) < HUNT * HUNT;
        if (!deep(level, m) || m.isVehicle()) {
            State s = STATES.get(m);
            if (s != null) s.surge = 0;
            // in water too shallow to swim, with someone to fight: it wades straight at them, climbing what it walks into
            if (near && m.isInWater() && !m.isVehicle()) {
                ours(m, true);
                Vec3 to = target.position().subtract(m.position()).multiply(1, 0, 1);
                if (to.lengthSqr() > Mth.square(m.getBbWidth() * 0.5 + 4)) {
                    Vec3 d = to.normalize();
                    double sp = 0.55 + 0.1 * Mth.clamp(phase, 1, 3);
                    Vec3 v = m.getDeltaMovement();
                    m.setDeltaMovement(d.x * sp, m.horizontalCollision ? 0.45 : v.y, d.z * sp);
                    face(m, d);
                } else face(m, to.lengthSqr() < 1e-4 ? m.getLookAngle() : to.normalize());
                if (m.tickCount % 6 == 0) m.breakBlocksInBoundingBox(phase >= 3 ? 2.5F : 1.5F);
                return true;
            }
            // in the shallows with nobody to fight: it wades straight up out of the water onto the shore it was making for
            if (s != null && !near && m.isInWater() && s.land != null && !m.isVehicle()) {
                ours(m, true);
                Vec3 to = s.land.subtract(m.position()).multiply(1, 0, 1);
                if (to.lengthSqr() > 4) {
                    Vec3 d = to.normalize();
                    Vec3 v = m.getDeltaMovement();
                    m.setDeltaMovement(d.x * 0.7, m.horizontalCollision ? 0.45 : v.y, d.z * 0.7);
                    face(m, d);
                    if (m.tickCount % 6 == 0) m.breakBlocksInBoundingBox(1.5F);
                    return true;
                }
            }
            ours(m, false);
            return false;
        }
        State s = state(level, m);
        m.setTremorzillaSwimming(true);
        ours(m, true);
        boolean ultra = phase >= 3;
        double w = m.getBbWidth(), h = m.getBbHeight();
        Vec3 c = m.position().add(0, h * 0.5, 0);
        if (!near) {
            // nobody near enough to fight in the water: it makes for the nearest land, fast, under the surface
            Vec3 shore = land(level, m, s);
            Vec3 want;
            if (shore != null) {
                Vec3 to = new Vec3(shore.x - c.x, cruiseY(m, s) + h * 0.5 - c.y, shore.z - c.z);
                want = to.normalize();
            } else {
                want = m.getLookAngle().multiply(1, 0, 1).normalize().add(0, (cruiseY(m, s) - m.getY()) * 0.05, 0);
            }
            s.surge = 0;
            double toShore = shore == null ? 1e9 : Math.sqrt(Mth.square(shore.x - c.x) + Mth.square(shore.z - c.z));
            boolean landing = toShore < w * 0.5 + 10;
            if (!landing && stuck(level, m, s, shore != null)) {
                Vec3 side = Vec3.directionFromRotation(0, m.getYRot() + s.veer);
                want = new Vec3(side.x, 0.3, side.z).normalize();
                if (m.tickCount % 3 == 0) m.breakBlocksInBoundingBox(3F);
            }
            steer(m, want, CRUISE[Mth.clamp(phase, 1, 3) - 1] * (shore == null ? 0.4 : landing ? 0.5 : 1.0), 0.16, TURN);
            if (landing) {
                // at the shore: it hauls itself up out of the water onto it, however steep
                Vec3 v = m.getDeltaMovement();
                if (m.horizontalCollision || m.getY() < shore.y) m.setDeltaMovement(v.x, Math.max(v.y, m.getY() < shore.y - 1 ? 0.6 : 0.3), v.z);
            } else {
                keepUnder(m, s);
            }
            wake(level, m, s);
            if (m.tickCount % 6 == 0) m.breakBlocksInBoundingBox(ultra ? 2.5F : 1.5F);
            return true;
        }
        Vec3 aim = target.position().add(0, target.getBbHeight() * 0.5, 0);
        double flat = Math.sqrt(Mth.square(aim.x - c.x) + Mth.square(aim.z - c.z));
        long now = level.getGameTime();
        // they stand on the shore, close: it hauls itself out after them, however steep, instead of grinding at the water's edge
        boolean ashore = !target.isInWater() && target.getY() > s.top - 1 && flat < w * 0.5 + 16;
        if (ashore) {
            s.surge = 0;
            Vec3 to = new Vec3(aim.x - c.x, 0, aim.z - c.z);
            steer(m, to.lengthSqr() < 1e-4 ? m.getLookAngle() : to.normalize(), CRUISE[Mth.clamp(phase, 1, 3) - 1] * 0.5, 0.25, TURN);
            Vec3 v = m.getDeltaMovement();
            if (m.horizontalCollision || m.getY() < target.getY() - 1) m.setDeltaMovement(v.x, Math.max(v.y, m.getY() < target.getY() - 2 ? 0.6 : 0.35), v.z);
            if (m.tickCount % 4 == 0) m.breakBlocksInBoundingBox(ultra ? 2.5F : 1.5F);
            wake(level, m, s);
            return true;
        }
        double speed;
        Vec3 want;
        if (s.surge > 0) {
            // the surge: straight on, low and then up into them, everything in the way rammed
            int t = s.surge++;
            want = s.dir;
            speed = t < 6 ? Mth.lerp(t / 6.0, 0.6, SURGE) : SURGE * (ultra ? 1.15 : 1.0);
            ram(level, m, ultra);
            boolean past = s.dir.dot(aim.subtract(c).normalize()) < 0.2 && flat < w;
            if (t > 40 || past || m.horizontalCollision && t > 8) {
                s.surge = 0;
                s.nextSurge = now + (ultra ? 70 : 110) + level.random.nextInt(ultra ? 40 : 60);
            }
        } else {
            // hunting: just under the surface far off, down to whatever depth they are at once it is close
            double close = w * 0.5 + 18;
            // never higher than its cruise (it stays in the water, rearing only with its own moves)
            double y = Math.min(cruiseY(m, s), flat > close ? aim.y - h * 0.5 : aim.y - h * 0.35);
            Vec3 to = new Vec3(aim.x - c.x, y + h * 0.5 - c.y, aim.z - c.z);
            want = to.lengthSqr() < 1e-4 ? m.getLookAngle() : to.normalize();
            speed = CRUISE[Mth.clamp(phase, 1, 3) - 1];
            // near enough to slow and let its jaws and claws do it
            if (flat < w * 0.5 + 5) speed *= 0.35;
            if (now >= s.nextSurge && flat > w * 0.5 + 12 && flat < 70) startSurge(level, m, s, aim, c);
        }
        if (stuck(level, m, s, flat > w * 0.5 + 6)) {
            // caught on the bottom or a wall: up to the surface and off to one side, breaking what holds it
            s.surge = 0;
            Vec3 side = Vec3.directionFromRotation(0, m.getYRot() + s.veer);
            want = new Vec3(side.x, (s.top - h * 0.6 - m.getY()) * 0.08 + 0.3, side.z).normalize();
            speed = CRUISE[Mth.clamp(phase, 1, 3) - 1] * 0.7;
            if (m.tickCount % 3 == 0) m.breakBlocksInBoundingBox(3F);
        }
        steer(m, want, speed, s.surge > 0 ? 0.4 : 0.2, s.surge > 0 ? TURN * 0.4F : TURN);
        if (s.surge == 0 && s.unstick == 0) keepUnder(m, s);
        wake(level, m, s);
        if (m.tickCount % 6 == 0) m.breakBlocksInBoundingBox(ultra ? 2.5F : 1.5F);
        return true;
    }

    /**
     * Whether it is freeing itself now: every two seconds it checks how far it got; under three blocks while it meant to go somewhere
     * ({@code going}) and it turns off for a second and a half, to the side away from the last time.
     */
    private static boolean stuck(ServerLevel level, TremorzillaEntity m, State s, boolean going) {
        if (s.unstick > 0) {
            s.unstick--;
            return true;
        }
        long now = level.getGameTime();
        if (s.was == null || now - s.wasAt >= 40) {
            boolean caught = going && s.was != null && now - s.wasAt < 80 && m.position().distanceTo(s.was) < 3;
            s.was = m.position();
            s.wasAt = now;
            if (caught) {
                s.unstick = 30;
                s.veer = s.veer > 0 ? -70F : 70F;
                return true;
            }
        }
        return false;
    }

    /** Never climbing out above its cruise (onto what it bumps, after whoever stands above it): it does not bob at the top. */
    private static void keepUnder(TremorzillaEntity m, State s) {
        Vec3 v = m.getDeltaMovement();
        if (m.getY() > cruiseY(m, s) + 0.5) m.setDeltaMovement(v.x, Math.min(v.y, -0.15), v.z);
    }

    /**
     * While a move holds it (a swipe, a grab, its breath) in deep water: it stays in the water, not hauled up out of it by Alex's Caves'
     * own water pathing towards whoever is above it, and swims on the spot.
     */
    static void holding(ServerLevel level, TremorzillaEntity m) {
        if (!deep(level, m) || m.isVehicle()) return;
        State s = state(level, m);
        m.setTremorzillaSwimming(true);
        ours(m, true);
        Vec3 v = m.getDeltaMovement();
        double y = cruiseY(m, s) - m.getY();
        m.setDeltaMovement(v.x, Mth.clamp(y * 0.1, -0.4, 0.05), v.z);
    }

    /**
     * Whether it steers itself: while it does, Alex's Caves' goals that move it (its attack goal, its wander) are switched off. Left on,
     * its attack goal paths through the water to the target every tick, for a body this size a search costly enough to stall the server.
     */
    static void ours(TremorzillaEntity m, boolean on) {
        if (on) {
            m.goalSelector.disableControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.MOVE);
            m.getNavigation().stop();
        } else {
            m.goalSelector.enableControlFlag(net.minecraft.world.entity.ai.goal.Goal.Flag.MOVE);
        }
    }

    private static void face(TremorzillaEntity m, Vec3 d) {
        float yaw = Mth.approachDegrees(m.getYRot(), (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F, TURN);
        m.setYRot(yaw);
        m.setYBodyRot(yaw);
        m.setYHeadRot(yaw);
    }

    /** Where its feet ride while it cruises: the top of its back a little out of the water, only the spines showing. */
    private static double cruiseY(TremorzillaEntity m, State s) {
        return s.top + 0.6 - m.getBbHeight();
    }

    private static void startSurge(ServerLevel level, TremorzillaEntity m, State s, Vec3 aim, Vec3 c) {
        s.surge = 1;
        // a little under them, so it comes up into them
        Vec3 to = aim.subtract(0, m.getBbHeight() * 0.15, 0).subtract(c);
        s.dir = to.normalize();
        level.playSound(null, m.blockPosition(), TremorBoss.sound("tremorzilla_roar"), SoundSource.HOSTILE, 12F, 1.15F);
        level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 10F, 0.5F);
    }

    /** Velocity towards {@code want} at {@code speed}, turning at most {@code turn} degrees a tick, easing in by {@code ease}; it faces where it goes. */
    private static void steer(TremorzillaEntity m, Vec3 want, double speed, double ease, float turn) {
        // what it moved last tick (Alex's Caves' water drag takes a fifth off after the move)
        Vec3 v = m.getDeltaMovement().scale(1 / 0.8);
        float yaw = m.getYRot();
        float wantYaw = (float) (Mth.atan2(want.z, want.x) * Mth.RAD_TO_DEG) - 90F;
        yaw = Mth.approachDegrees(yaw, wantYaw, turn);
        double hw = Math.sqrt(want.x * want.x + want.z * want.z);
        double pitch = Math.atan2(want.y, Math.max(1e-4, hw));
        pitch = Mth.clamp(pitch, -0.7, 0.7);
        Vec3 dir = Vec3.directionFromRotation((float) (-pitch * Mth.RAD_TO_DEG), yaw);
        // turning hard sheds speed
        float off = Math.abs(Mth.wrapDegrees(wantYaw - yaw));
        double sp = speed * (1.0 - 0.5 * Mth.clamp(off / 90F, 0F, 1F));
        Vec3 nv = v.add(dir.scale(sp).subtract(v).scale(ease));
        m.setDeltaMovement(nv);
        m.hasImpulse = true;
        m.setYRot(yaw);
        m.setYBodyRot(yaw);
        m.setYHeadRot(yaw);
        m.setXRot((float) (-pitch * Mth.RAD_TO_DEG * Mth.clamp(nv.length() / 0.5, 0, 1)));
    }

    /** The surge's ram: what it hits is thrown and hurt, boats smashed. */
    private static void ram(ServerLevel level, TremorzillaEntity m, boolean ultra) {
        Vec3 v = m.getDeltaMovement();
        for (Boat b : level.getEntitiesOfClass(Boat.class, m.getBoundingBox().inflate(2))) b.hurt(m.damageSources().mobAttack(m), 1000F);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(2), e -> !(e instanceof TremorzillaEntity) && e.isAlive())) {
            if (e.invulnerableTime > 10) continue;
            e.hurt(m.damageSources().mobAttack(m), 24F * TremorBoss.hit(m));   // Ultra's +50% attack damage is in hit()
            Vec3 d = v.lengthSqr() < 1e-4 ? m.getLookAngle() : v.normalize();
            e.push(d.x * 2.6, 1.2, d.z * 2.6);
            e.hurtMarked = true;
        }
    }

    /** At the surface: the spines cutting it, spray off the head, a wake; under it, a trail of bubbles. */
    private static void wake(ServerLevel level, TremorzillaEntity m, State s) {
        Vec3 v = m.getDeltaMovement();
        double sp = v.horizontalDistance();
        double w = m.getBbWidth(), h = m.getBbHeight();
        Vec3 c = m.position();
        Vec3 fwd = Vec3.directionFromRotation(0, m.getYRot());
        boolean breaking = c.y + h > s.top - 1.5;
        if (breaking && sp > 0.3) {
            Vec3 nose = c.add(fwd.scale(w * 0.7));
            int n = (int) Math.round(6 + 14 * Math.min(1, sp / 1.2));
            level.sendParticles(ParticleTypes.SPLASH, nose.x, s.top + 0.2, nose.z, n, w * 0.25, 0.1, w * 0.25, 0.4);
            if (m.tickCount % 2 == 0) {
                level.sendParticles(ParticleTypes.CLOUD, nose.x, s.top + 0.4, nose.z, 2, w * 0.2, 0.1, w * 0.2, 0.04);
                for (double f = -1.0; f <= 0.4; f += 0.35) {
                    Vec3 p = c.add(fwd.scale(f * w));
                    level.sendParticles(ParticleTypes.BUBBLE_POP, p.x, s.top + 0.1, p.z, 4, w * 0.4, 0.05, w * 0.4, 0.05);
                }
            }
            if (m.tickCount % 12 == 0) level.playSound(null, m.blockPosition(), SoundEvents.GENERIC_SWIM, SoundSource.HOSTILE, 6F, 0.4F);
        }
        if (sp > 0.2 && m.tickCount % 2 == 0) {
            Vec3 tail = c.add(fwd.scale(-w * 0.8)).add(0, h * 0.4, 0);
            level.sendParticles(ParticleTypes.BUBBLE, tail.x, tail.y, tail.z, 10, w * 0.3, h * 0.2, w * 0.3, 0.1);
        }
    }
}
