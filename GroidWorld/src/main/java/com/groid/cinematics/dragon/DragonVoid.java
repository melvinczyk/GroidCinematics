package com.groid.cinematics.dragon;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.core.titan.client.TitanBolts;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The dragon's void light (its answer to Evolved Dagonzilla's beam): the breath beam from its mouth, held on a point and dragged, burning
 * what it crosses; and pillars of the same light bursting up out of the ground, each marked by a stub of the beam a moment before. Drawn by
 * the client ({@code client.DragonBeams}, and the pillars by {@code TitanBolts} with our beam); the damage is here.
 */
final class DragonVoid {
    static final ResourceKey<DamageType> VOID = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics", "dragon_void"));
    static final float PILLAR_HEIGHT = 34F, PILLAR_WIDTH = 2.6F;

    private record Pillar(Vec3 at, long when, float dmg) {}

    private final DragonBrain b;
    private final List<Pillar> pillars = new ArrayList<>();
    private boolean on;
    private Vec3 aim = Vec3.ZERO;
    private float width;

    DragonVoid(DragonBrain b) {
        this.b = b;
    }

    DamageSource source() {
        return new DamageSource(b.level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(VOID), b.dragon);
    }

    /** The beam from its mouth onto {@code at} (call every tick while it burns). */
    void beam(Vec3 at, float width) {
        aim = at;
        this.width = width;
        if (!on || b.age % 2 == 0) DragonNet.beam(b.level, b.dragon.getId(), true, at, width);
        on = true;
    }

    void beamOff() {
        if (!on) return;
        on = false;
        DragonNet.beam(b.level, b.dragon.getId(), false, aim, 0);
    }

    boolean beaming() {
        return on;
    }

    /** A pillar of void light out of the ground at {@code at}, marked until {@code delay} ticks from now. */
    void pillar(Vec3 at, int delay, float dmg) {
        if (pillars.size() > 400) return;
        pillars.add(new Pillar(at, b.level.getGameTime() + delay, dmg));
        CineNetwork.TitanBolt.send(b.level, new CineNetwork.TitanBolt(TitanBolts.DRAGON, b.dragon.getId(), at.x, at.y, at.z, delay, PILLAR_WIDTH, PILLAR_HEIGHT, false));
    }

    /** A bolt from a crystal (or anything) to a point: the beam drawn from {@code from}, its hits along the line now. */
    void bolt(Entity from, Vec3 at, float dmg) {
        DragonNet.beam(b.level, from.getId(), true, at, 1.1F);
        burnLine(from.position().add(0, 1.2, 0), at, 1.5, dmg);
    }

    void boltOff(Entity from) {
        DragonNet.beam(b.level, from.getId(), false, from.position(), 0);
    }

    void tick() {
        if (on) {
            if (b.age % 4 == 0) burnLine(b.head(), aim, width * 0.5 + 1.4, 14);
            if (b.age % 3 == 0) {
                b.particles(ParticleTypes.EXPLOSION, aim.add(0, 0.5, 0), 1, 0.6, 0);
                if (b.age % 9 == 0) b.sound(aim, SoundEvents.GENERIC_EXPLODE, 2F, 1.6F);
            }
            if (b.age % 30 == 0) DragonMoves.cloud(b, aim, 1.8F, 40);
        }
        if (pillars.isEmpty()) return;
        long now = b.level.getGameTime();
        int sounds = 0;
        for (Iterator<Pillar> it = pillars.iterator(); it.hasNext(); ) {
            Pillar p = it.next();
            if (now < p.when) continue;
            it.remove();
            Vec3 c = p.at;
            b.particles(ParticleTypes.END_ROD, c.add(0, 1, 0), 10, 0.8, 0.3);
            b.particles(ParticleTypes.EXPLOSION, c.add(0, 0.5, 0), 1, 0.3, 0);
            if (sounds++ < 3) b.sound(c, SoundEvents.GENERIC_EXPLODE, 3F, 1.4F + b.level.random.nextFloat() * 0.3F);
            for (Player v : b.near(c, 4.2)) {
                if (v.getY() > c.y + PILLAR_HEIGHT || v.getY() < c.y - 2) continue;
                if (v.hurt(source(), (float) (p.dmg * CineConfig.DRAGON_DAMAGE.get()))) {
                    v.setDeltaMovement(v.getDeltaMovement().add(0, 1.1, 0));
                    v.hurtMarked = true;
                }
            }
        }
    }

    /** Everyone within {@code r} of the segment from {@code a} to {@code c}. */
    private void burnLine(Vec3 a, Vec3 c, double r, float dmg) {
        Vec3 d = c.subtract(a);
        double len2 = d.lengthSqr();
        for (Player p : b.fighters()) {
            Vec3 q = p.position().add(0, 1, 0);
            double k = len2 < 1e-6 ? 0 : Math.max(0, Math.min(1, q.subtract(a).dot(d) / len2));
            if (q.distanceTo(a.add(d.scale(k))) > r) continue;
            p.hurt(source(), (float) (dmg * CineConfig.DRAGON_DAMAGE.get()));
        }
    }

    void stop() {
        beamOff();
        pillars.clear();
    }
}
