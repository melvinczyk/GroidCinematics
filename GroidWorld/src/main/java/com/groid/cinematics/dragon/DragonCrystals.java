package com.groid.cinematics.dragon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.SpikeFeature;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * The pillars' crystals: plain crystals, broken the game's way (an arrow, a blow), healing the dragon the game's way while they stand. Each
 * standing crystal is a turret, and the dragon comes for whoever breaks one. Every crystal down brings it to the ground for good. (The
 * wards, the sigils that opened them and the crystals regrowing are gone: in the first fight nobody found the sigils, so the crystals could
 * not be broken and the fight never got past the air.)
 */
final class DragonCrystals {
    private static final Vector3f OPEN = new Vector3f(0.75F, 0.3F, 1F);
    private static final int REGROW = 900;

    static final class Pillar {
        final int index;
        /** Where its crystal floats. */
        final Vec3 top;
        /** Its sigil, on the ground at its foot. */
        final Vec3 sigil;
        final int tier;
        @Nullable UUID crystal;
        /** Held for good after its crystal died: it will not regrow. */
        boolean sealed;
        /** Ticks the ward stays down (0: warded). */
        int exposed;
        int hold;
        long diedAt = -1;
        long defendedAt = -1000;
        boolean latching;
        /** The crystal's bolt: ticks into it (-1: idle), and where it is locked on. */
        int turret = -1;
        Vec3 turretAt;

        Pillar(int index, Vec3 top, Vec3 sigil, int tier) {
            this.index = index;
            this.top = top;
            this.sigil = sigil;
            this.tier = tier;
        }
    }

    private final DragonBrain b;
    private final List<Pillar> pillars = new ArrayList<>();
    private boolean scanned;
    private int scans;

    DragonCrystals(DragonBrain b) {
        this.b = b;
    }

    private void scan() {
        scanned = true;
        List<SpikeFeature.EndSpike> spikes = new ArrayList<>(SpikeFeature.getSpikesForLevel(b.level));
        List<SpikeFeature.EndSpike> byHeight = new ArrayList<>(spikes);
        byHeight.sort(Comparator.comparingInt(SpikeFeature.EndSpike::getHeight));
        for (int i = 0; i < spikes.size(); i++) {
            SpikeFeature.EndSpike s = spikes.get(i);
            Vec3 top = new Vec3(s.getCenterX() + 0.5, s.getHeight() + 1, s.getCenterZ() + 0.5);
            Vec3 in = b.home.subtract(top).multiply(1, 0, 1).normalize();
            Vec3 foot = top.add(in.scale(s.getRadius() + 3.5));
            double gy = b.groundY(foot.x, foot.z);
            Vec3 sigil = new Vec3(foot.x, Double.isNaN(gy) ? b.home.y : gy, foot.z);
            int tier = byHeight.indexOf(s) < spikes.size() / 2 ? 1 : 2;
            EndCrystal c = crystalAt(top);
            // the crystal's own place (Better End Island floats it at its own height over each pillar)
            Pillar p = new Pillar(i, c != null ? c.position() : top, sigil, tier);
            if (c != null) p.crystal = c.getUUID();
            else p.diedAt = b.level.getGameTime() - REGROW / 2;
            pillars.add(p);
        }
    }

    @Nullable
    private EndCrystal crystalAt(Vec3 top) {
        List<EndCrystal> list = b.level.getEntitiesOfClass(EndCrystal.class, new AABB(top, top).inflate(3, 8, 3));
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * A crystal standing on a pillar that the scan missed (floated higher, or put back later): its pillar's again, so it is counted, fought
     * for and kept breakable. A pillar's crystal not counted would hold the dragon in the air and above half health with nothing to break.
     */
    private void adoptStrays() {
        for (EndCrystal c : b.level.getEntitiesOfClass(EndCrystal.class, new AABB(b.home, b.home).inflate(160, 120, 160))) {
            if (!c.isAlive() || tracked(c)) continue;
            for (Pillar p : pillars) {
                if (p.crystal != null || Math.hypot(c.getX() - p.top.x, c.getZ() - p.top.z) > 6) continue;
                p.crystal = c.getUUID();
                p.diedAt = -1;
                break;
            }
        }
    }

    private boolean tracked(EndCrystal c) {
        for (Pillar p : pillars) if (c.getUUID().equals(p.crystal)) return true;
        return false;
    }

    @Nullable
    private EndCrystal crystal(Pillar p) {
        if (p.crystal == null) return null;
        Entity e = b.level.getEntity(p.crystal);
        if (e instanceof EndCrystal c && c.isAlive()) return c;
        died(p);
        return null;
    }

    private void died(Pillar p) {
        p.crystal = null;
        p.exposed = 0;
        p.hold = 0;
        if (p.diedAt < 0) p.diedAt = b.level.getGameTime();
    }

    int alive() {
        int n = 0;
        for (Pillar p : pillars) if (p.crystal != null) n++;
        return n;
    }

    boolean scanned() {
        return scanned;
    }

    int total() {
        return pillars.size();
    }

    /** Pillars whose crystal is gone (dead or sealed). */
    int down() {
        return total() - alive();
    }

    double highestTop() {
        double y = b.home.y + 20;
        for (Pillar p : pillars) y = Math.max(y, p.top.y);
        return y;
    }

    void tick() {
        if (!scanned) {
            if (b.level.getGameTime() % 20 != 0) return;
            scan();
            // the pillars are not all up yet (a ritual still raising them): look again
            if (alive() < pillars.size() / 2 && ++scans < 15) {
                scanned = false;
                pillars.clear();
                return;
            }
        }
        long now = b.level.getGameTime();
        if (now % 40 == 0) adoptStrays();
        for (Pillar p : pillars) {
            EndCrystal c = crystal(p);
            if (c != null) {
                if (c.isInvulnerable()) c.setInvulnerable(false);
                turret(p, c, now);
            }
        }
    }

    /**
     * A warded crystal fights for it: every 18 seconds (the pillars take turns) it locks onto the nearest player within 60, draws a line of
     * light to them for a second and a half, then fires a void bolt down it. Breaking the crystals stops them.
     */
    private void turret(Pillar p, EndCrystal c, long now) {
        if (b.stage != DragonBrain.Stage.FIGHT) return;
        if (p.turret < 0) {
            if ((now + p.index * 36L) % 360 != 0) return;
            Player near = null;
            double best = 60 * 60;
            for (Player pl : b.fighters()) {
                double d = pl.distanceToSqr(c);
                if (d < best) {
                    best = d;
                    near = pl;
                }
            }
            if (near == null) return;
            p.turret = 0;
            p.turretAt = near.position().add(0, 1, 0);
            b.sound(p.top, SoundEvents.BEACON_POWER_SELECT, 3F, 1.6F);
            return;
        }
        int t = p.turret++;
        Vec3 from = p.top.add(0, 1.2, 0);
        if (t < 30) {
            if (t % 2 == 0) {
                Vec3 d = p.turretAt.subtract(from);
                int n = (int) (d.length() / 1.5);
                DustParticleOptions dust = new DustParticleOptions(OPEN, 1.1F);
                for (int i = 0; i <= n; i += 2) {
                    Vec3 q = from.add(d.scale(i / (double) Math.max(1, n)));
                    b.level.sendParticles(dust, q.x, q.y, q.z, 1, 0, 0, 0, 0);
                }
            }
            return;
        }
        if (t == 30) {
            b.light.bolt(c, p.turretAt, 14);
            b.sound(p.turretAt, SoundEvents.GENERIC_EXPLODE, 2F, 1.7F);
        }
        if (t >= 38) {
            b.light.boltOff(c);
            p.turret = -1;
        }
    }

    /** The crystals hold it at half health: a line of their light runs from each standing one to it, and it rings. */
    void shield() {
        Vec3 to = b.pos().add(0, 3, 0);
        DustParticleOptions dust = new DustParticleOptions(OPEN, 1.4F);
        for (Pillar p : pillars) {
            if (p.crystal == null) continue;
            Vec3 from = p.top.add(0, 1.2, 0);
            Vec3 d = to.subtract(from);
            int n = (int) (d.length() / 1.2);
            for (int i = 0; i <= n; i++) {
                Vec3 q = from.add(d.scale(i / (double) Math.max(1, n)));
                b.level.sendParticles(dust, q.x, q.y, q.z, 1, 0, 0, 0, 0);
            }
            b.sound(p.top, SoundEvents.BEACON_POWER_SELECT, 2F, 1.4F);
        }
        b.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 4F, 0.6F);
        b.particles(ParticleTypes.END_ROD, to, 30, 2.5, 0.1);
    }

    void destroyed(EndCrystal crystal, @Nullable Player by) {
        for (Pillar p : pillars) if (crystal.getUUID().equals(p.crystal)) died(p);
        if (by != null) b.defend(by);
    }

    /** Crystals no longer regrow (a broken one stays broken): never. */
    @Nullable
    Pillar regrowDue() {
        return null;
    }

    void regrow(Pillar p) {
        if (p.crystal != null || p.sealed) return;
        BlockPos base = BlockPos.containing(p.top).below();
        if (b.level.getBlockState(base).isAir()) b.level.setBlockAndUpdate(base, Blocks.BEDROCK.defaultBlockState());
        EndCrystal c = new EndCrystal(b.level, p.top.x, p.top.y, p.top.z);
        c.setShowBottom(true);
        b.level.addFreshEntity(c);
        p.crystal = c.getUUID();
        p.diedAt = -1;
        p.exposed = 0;
        b.sound(p.top, SoundEvents.BEACON_ACTIVATE, 4F, 0.6F);
        b.particles(ParticleTypes.END_ROD, p.top.add(0, 1, 0), 60, 1.5, 0.2);
    }

    /** A new phase: every standing crystal is warded again. */
    void renew() {
        for (Pillar p : pillars) {
            p.hold = 0;
            if (p.crystal != null && p.exposed > 0) {
                p.exposed = 0;
                b.sound(p.top, SoundEvents.BEACON_ACTIVATE, 3F, 1F);
            }
        }
    }

    /** The fight is over: crystals are crystals again. */
    void release() {
        for (Pillar p : pillars) {
            if (p.crystal != null && b.level.getEntity(p.crystal) instanceof EndCrystal c) c.setInvulnerable(false);
        }
    }

    List<Pillar> pillars() {
        return pillars;
    }
}
