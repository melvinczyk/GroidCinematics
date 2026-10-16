package com.groid.cinematics.compat.dnl.client;

import com.groid.cinematics.cinema.client.CineFx;
import com.groid.cinematics.cinema.client.CineHud;
import com.groid.cinematics.cinema.client.CineScript;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.cinema.client.Shot;
import com.groid.cinematics.compat.dnl.FairkeeperBeats;
import dev.hexnowloading.dungeonnowloading.entity.boss.FairkeeperBorosEntity;
import dev.hexnowloading.dungeonnowloading.entity.boss.FairkeeperOurosEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * The Duel of Duality (see {@link FairkeeperBeats.Wake}): the Redstone Idol takes in the Serpent Caller and the temple shakes; the dust comes
 * down; the two stone serpents are driven in through the walls and cross over the caller, one low and one high; and rear up to hold the room.
 * The mod's own awakening is what is filmed: the camera follows the real Boros and Ouros. Wordless: they are stone.
 */
public final class FairkeeperWakeScript implements CineScript {
    private static final int RED = 0xFF3A2A, STONE = 0xE8DCC0;
    private final FairkeeperBeats.Wake b = new FairkeeperBeats.Wake();
    @Nullable private Vec3 boros, ouros;

    private static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    /** Where the two serpents are this frame (their heads), or null before they exist. */
    private void track(SceneCtx c) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        AABB box = new AABB(c.anchor, c.anchor).inflate(70, 60, 70);
        var bs = level.getEntitiesOfClass(FairkeeperBorosEntity.class, box);
        var os = level.getEntitiesOfClass(FairkeeperOurosEntity.class, box);
        boros = bs.isEmpty() ? null : bs.get(0).getEyePosition();
        ouros = os.isEmpty() ? null : os.get(0).getEyePosition();
    }

    @Override
    public @Nullable Shot shot(SceneCtx c) {
        track(c);
        float t = c.time(Minecraft.getInstance().getFrameTime());
        Vec3 a = c.anchor;
        // the caller stands on the room's floor (anchor height); Boros comes in high on the left wall, Ouros up through the floor on the right
        if (t < b.spawn) {
            // low on the floor before the caller as the idol takes, pushing in as the room begins to stir
            float k = ramp(t, 0, b.spawn);
            return new Shot(c.at(8 - 3.2 * k, 0.4, 0.5), a.add(0, 1.9, 0), 60 - 8 * k, 0, t <= 0).asFree();
        }
        Vec3 bo = boros != null ? boros : c.at(0, -20, 18), ou = ouros != null ? ouros : c.at(0, 20, -22);
        if (t < b.diveEnd) {
            // BOROS wakes: across the room and up, on the wall it is breaking out of, following it down
            return new Shot(c.at(13, 12, 7), bo, 64, 0, t < b.spawn + 1).asFree();
        }
        if (t < b.burst - 12) {
            // it is under the floor: low on the stone, the floor humping and cracking over it
            Vec3 under = new Vec3(bo.x, a.y + 0.4, bo.z);
            return new Shot(c.at(9, -3, 1.0), under, 62, 0, t < b.diveEnd + 1).asFree();
        }
        if (t < b.cross) {
            // OUROS wakes: low on the left, looking up as it comes out of the floor, following it
            return new Shot(c.at(11, -12, 0.8), ou, 62, 0, t < b.burst - 11).asFree();
        }
        // the crossing: low at the end of the room, both over the caller, following the pair
        Vec3 mid = bo2(a);
        float k = ramp(t, b.cross, b.title);
        if (t < b.title - 24) return new Shot(c.at(17 - 2 * k, 0, 1.4), mid.add(0, 0.5, 0), 72, 0, t < b.cross + 1).asFree();
        // reared up, holding the room: one long pull back
        float z = ramp(t, b.title - 24, b.end);
        return new Shot(c.at(15 + 10 * z, 0, 1.6 + 1.2 * z), a.add(0, 4 + 2 * z, 0), 74, 0, t < b.title - 23).asFree();
    }

    /** The middle of the two serpents over the floor (their x and z, Boros low and Ouros high), or the caller. */
    private Vec3 bo2(Vec3 a) {
        if (boros == null || ouros == null) return a.add(0, 4, 0);
        return new Vec3((boros.x + ouros.x) / 2, a.y + 5, (boros.z + ouros.z) / 2);
    }

    @Override
    public void tick(SceneCtx c, int t) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        track(c);
        Vec3 a = c.anchor;
        RandomSource rnd = c.random(t);
        CineFx.vignette(t < b.title ? 0.45F : 0.2F);
        if (t == b.idol) {
            // the idol takes: red through the stone
            CineFx.flash(RED, 0.5F, 0.06F);
            CineFx.shake(a, 80, 0.25F, 14);
            CineSound.flat("minecraft:block.respawn_anchor.charge", 0.8F, 0.5F);
            CineSound.flat("minecraft:block.stone.break", 0.9F, 0.5F);
        }
        // the stone starting to move: a low grind under the whole scene, harder as it goes
        if (t >= b.rumble && t < b.title && t % 6 == 0) CineFx.shake(a, 90, 0.03F + 0.1F * ramp(t, b.rumble, b.cross), 6);
        if (t >= b.rumble && t < b.title && t % 22 == 0) CineSound.flat("minecraft:block.deepslate.break", 0.7F, 0.5F + 0.1F * rnd.nextFloat());
        if (t >= b.rumble && t < b.title && t % 31 == 5) CineSound.flat("minecraft:entity.warden.heartbeat", 0.9F, 0.5F);
        // dust sifting down off the ceiling
        if (t >= 6 && t < b.title + 20 && t % 2 == 0) {
            double ang = rnd.nextDouble() * Math.PI * 2, r = 2 + rnd.nextDouble() * 24;
            dust(a.add(Math.cos(ang) * r, 4 + rnd.nextDouble() * 14, Math.sin(ang) * r), rnd);
        }
        if (t == b.spawn) {
            // Boros: a stone head through the wall, high up
            CineSound.flat("minecraft:entity.iron_golem.death", 1.0F, 0.5F);
            CineSound.flat("minecraft:entity.ravager.roar", 0.8F, 0.5F);
            CineFx.flash(RED, 0.18F, 0.1F);
            if (boros != null) burst(boros, rnd, 36);
        }
        if (t == b.diveEnd) CineSound.flat("minecraft:block.deepslate.break", 1.0F, 0.4F);
        // Boros tunnelling under the floor, and Ouros coming up: the stone humping and breaking over each
        if (t >= b.diveEnd && t < b.cross && t % 2 == 0) {
            if (boros != null && t < b.burst + 30) floorCrack(boros, a, rnd);
            if (ouros != null && t >= b.burst - 40) floorCrack(ouros, a, rnd);
        }
        if (t == b.burst) {
            // Ouros comes out of the floor
            CineSound.flat("minecraft:entity.ravager.roar", 0.9F, 0.42F);
            CineSound.flat("minecraft:block.stone.break", 1.0F, 0.4F);
            CineFx.flash(RED, 0.18F, 0.1F);
            if (ouros != null) burst(ouros, rnd, 44);
        }
        // the serpents driving through stone: dust and rock thrown off them, and the room shaking about them
        for (Vec3 s : new Vec3[]{boros, ouros}) {
            if (s == null || t < b.spawn) continue;
            if (t % 3 == 0) {
                for (int i = 0; i < 4; i++) {
                    level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSSY_STONE_BRICKS.defaultBlockState()), true,
                            s.x + (rnd.nextDouble() - 0.5) * 4, s.y + (rnd.nextDouble() - 0.5) * 3, s.z + (rnd.nextDouble() - 0.5) * 4,
                            (rnd.nextDouble() - 0.5) * 0.4, rnd.nextDouble() * 0.3, (rnd.nextDouble() - 0.5) * 0.4);
                }
                level.addParticle(ParticleTypes.POOF, true, s.x, s.y, s.z, 0, 0.02, 0);
            }
            if (t % 8 == 0) CineFx.shake(s, 40, 0.12F, 5);
        }
        if (t == b.cross) {
            CineFx.shake(a, 100, 0.3F, 16);
            CineSound.flat("minecraft:entity.ravager.roar", 0.9F, 0.5F);
        }
        if (t == b.title) {
            // they rear up and hold the room
            CineFx.flash(RED, 0.3F, 0.08F);
            CineFx.shake(a, 100, 0.35F, 20);
            CineSound.flat("minecraft:entity.ender_dragon.growl", 0.8F, 0.5F);
            CineSound.flat("minecraft:block.bell.resonate", 0.8F, 0.45F);
            CineHud.title(new CineHud.Title(Component.translatable("cine.groidcinematics.fairkeepers.title"),
                    Component.translatable("cine.groidcinematics.fairkeepers.epithet"), STONE, 0xB04A2A, 14, 56, 24));
        }
    }

    private static void burst(Vec3 at, RandomSource rnd, int n) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        for (int i = 0; i < n; i++) {
            level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSSY_STONE_BRICKS.defaultBlockState()), true,
                    at.x + (rnd.nextDouble() - 0.5) * 3, at.y + (rnd.nextDouble() - 0.5) * 3, at.z + (rnd.nextDouble() - 0.5) * 3,
                    (rnd.nextDouble() - 0.5) * 0.9, rnd.nextDouble() * 0.7, (rnd.nextDouble() - 0.5) * 0.9);
        }
        for (int i = 0; i < 5; i++) level.addParticle(ParticleTypes.POOF, true, at.x, at.y, at.z, (rnd.nextDouble() - 0.5) * 0.3, 0.1, (rnd.nextDouble() - 0.5) * 0.3);
    }

    /** Dust and rubble thrown up from the floor over a serpent moving under it. */
    private static void floorCrack(Vec3 under, Vec3 a, RandomSource rnd) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        for (int i = 0; i < 3; i++) {
            level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE_BRICKS.defaultBlockState()), true,
                    under.x + (rnd.nextDouble() - 0.5) * 3, a.y + 0.3, under.z + (rnd.nextDouble() - 0.5) * 3, 0, 0.25 + rnd.nextDouble() * 0.2, 0);
        }
        level.addParticle(ParticleTypes.POOF, true, under.x, a.y + 0.4, under.z, 0, 0.05, 0);
    }

    private static void dust(Vec3 at, RandomSource rnd) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        ParticleOptions o = new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.STONE_BRICKS.defaultBlockState());
        level.addParticle(o, true, at.x, at.y, at.z, 0, -0.02, 0);
        if (rnd.nextInt(4) == 0) level.addParticle(ParticleTypes.ASH, true, at.x, at.y, at.z, 0, -0.03, 0);
    }

    @Override
    public @Nullable Fog fog(SceneCtx c, float partial) {
        float time = c.time(partial);
        // the room dims and fills with dust as it shakes, and clears as they settle
        float k = ramp(time, 8, b.spawn) * (1F - ramp(time, b.title, b.end));
        return new Fog(0.55F * k, 58, 0.05F, 0.045F, 0.04F);
    }

    @Override
    public void end(SceneCtx c) {
        CineFx.vignette(0);
    }
}
