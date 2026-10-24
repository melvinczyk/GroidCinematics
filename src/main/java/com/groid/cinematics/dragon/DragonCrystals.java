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
 * The pillars' crystals. Each is warded (it cannot be hurt, and throws back anyone who climbs to it) until its pillar's sigil, a ring on
 * the ground at the pillar's foot facing the portal, is held: stand in it until the ring closes (the dragon comes for whoever does). The
 * ward then falls for 20 seconds. The shorter pillars' sigils answer from the start, the taller ones' from the second phase. A destroyed
 * crystal regrows (the dragon latches onto its pillar and breathes it back) unless its sigil is held once more, which seals it for good.
 * Each crystal still standing takes 7% off every blow the dragon is dealt (at most 70%). Every new phase brings the wards back.
 */
final class DragonCrystals {
    private static final Vector3f OPEN = new Vector3f(0.75F, 0.3F, 1F);
    private static final Vector3f SHUT = new Vector3f(0.3F, 0.28F, 0.35F);
    private static final Vector3f DONE = new Vector3f(0.95F, 0.95F, 1F);
    private static final int EXPOSED = 400;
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
        List<EndCrystal> list = b.level.getEntitiesOfClass(EndCrystal.class, new AABB(top, top).inflate(2.5, 3, 2.5));
        return list.isEmpty() ? null : list.get(0);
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

    /** Whether its sigil answers now: in the air phase, the shorter pillars at once, the taller ones after the middle breath. */
    private boolean open(Pillar p) {
        if (b.stage != DragonBrain.Stage.FIGHT || b.phase != DragonBrain.AIR || p.latching) return false;
        return p.tier == 1 || b.middleDone;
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
        for (Pillar p : pillars) {
            EndCrystal c = crystal(p);
            if (c != null) {
                boolean warded = p.exposed <= 0;
                c.setInvulnerable(warded);
                if (p.exposed > 0 && --p.exposed == 0) {
                    b.sound(p.top, SoundEvents.BEACON_ACTIVATE, 3F, 1.4F);
                    p.hold = 0;
                }
                if (warded) {
                    ward(p);
                    turret(p, c, now);
                }
                else if (now % 4 == 0) b.particles(ParticleTypes.ELECTRIC_SPARK, p.top.add(0, 1, 0), 3, 1.2, 0.05);
            }
            sigil(p, c, now);
        }
    }

    /** The ward: a shell of light round the crystal, and anyone up on the pillar thrown off it. */
    private void ward(Pillar p) {
        long now = b.level.getGameTime();
        if (now % 3 == 0) {
            DustParticleOptions dust = new DustParticleOptions(OPEN, 1.4F);
            for (int i = 0; i < 6; i++) {
                double a = b.level.random.nextDouble() * Math.PI * 2, u = b.level.random.nextDouble() * 2 - 1;
                double r = Math.sqrt(1 - u * u) * 2.4;
                b.level.sendParticles(dust, p.top.x + Math.cos(a) * r, p.top.y + 1 + u * 2.4, p.top.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
            }
        }
        if (now % 30 == 0) {
            for (Player pl : b.near(p.top, 6)) {
                Vec3 out = pl.position().subtract(p.top).multiply(1, 0, 1).normalize();
                if (out.lengthSqr() < 1e-4) out = new Vec3(1, 0, 0);
                b.hit(pl, 6, out.scale(1.8).add(0, 0.6, 0));
                b.sound(p.top, SoundEvents.AMETHYST_BLOCK_RESONATE, 3F, 0.5F);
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

    private void sigil(Pillar p, @Nullable EndCrystal c, long now) {
        boolean wantsHold = c != null ? p.exposed <= 0 : !p.sealed;
        if (!wantsHold) {
            if (c == null && p.sealed && now % 20 == 0) b.ring(p.sigil, 2.5, 1, DONE, 1F);
            return;
        }
        boolean open = open(p);
        if (now % 5 == 0) b.ring(p.sigil, 2.5, 1, open ? OPEN : SHUT, 1F);
        if (!open) {
            p.hold = 0;
            return;
        }
        Player holder = null;
        for (Player pl : b.near(p.sigil, 2.6)) {
            if (Math.abs(pl.getY() - p.sigil.y) < 3) {
                holder = pl;
                break;
            }
        }
        int need = c == null ? 60 : b.phase == 3 ? 70 : b.phase == 2 ? 85 : 100;
        if (holder == null) {
            p.hold = Math.max(0, p.hold - 2);
            return;
        }
        if (p.hold == 0 && now - p.defendedAt > 200) {
            p.defendedAt = now;
            b.defend(holder);
        }
        p.hold++;
        float k = (float) p.hold / need;
        if (now % 2 == 0) b.ring(p.sigil, 2.5 * (1 - k) + 0.3, 1, DONE, 1.3F);
        if (p.hold % 20 == 0) b.sound(p.sigil, SoundEvents.NOTE_BLOCK_CHIME.value(), 2F, 0.5F + k * 1.4F);
        if (p.hold < need) return;
        p.hold = 0;
        if (c != null) {
            p.exposed = EXPOSED;
            c.setInvulnerable(false);
            b.sound(p.top, SoundEvents.GLASS_BREAK, 4F, 0.6F);
            b.sound(p.sigil, SoundEvents.BEACON_DEACTIVATE, 3F, 1F);
            b.particles(ParticleTypes.END_ROD, p.top.add(0, 1, 0), 40, 2, 0.15);
        } else {
            p.sealed = true;
            b.sound(p.sigil, SoundEvents.END_PORTAL_FRAME_FILL, 3F, 0.6F);
            b.particles(ParticleTypes.END_ROD, p.sigil.add(0, 0.5, 0), 30, 1.5, 0.08);
        }
    }

    void destroyed(EndCrystal crystal, @Nullable Player by) {
        for (Pillar p : pillars) if (crystal.getUUID().equals(p.crystal)) died(p);
    }

    /** A dead, unsealed crystal whose time to regrow has come (and nothing is already regrowing it). */
    @Nullable
    Pillar regrowDue() {
        long now = b.level.getGameTime();
        for (Pillar p : pillars) {
            if (p.crystal == null && !p.sealed && !p.latching && p.diedAt >= 0 && now - p.diedAt > REGROW) return p;
        }
        return null;
    }

    void regrow(Pillar p) {
        if (p.crystal != null || p.sealed) return;
        BlockPos base = BlockPos.containing(p.top).below();
        if (b.level.getBlockState(base).isAir()) b.level.setBlockAndUpdate(base, Blocks.BEDROCK.defaultBlockState());
        EndCrystal c = new EndCrystal(b.level, p.top.x, p.top.y, p.top.z);
        c.setShowBottom(true);
        c.setInvulnerable(true);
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
