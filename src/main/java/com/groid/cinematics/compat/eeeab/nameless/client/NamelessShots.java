package com.groid.cinematics.compat.eeeab.nameless.client;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityNamelessGuardian;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.dev.AutoShot;
import com.groid.cinematics.compat.eeeab.nameless.NamelessBeats;
import com.groid.cinematics.compat.eeeab.nameless.NamelessDirector;
import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * Dev: AutoShot's {@code nameless} mode, in the Nameless Guardian's own chamber: a normal world, the pack's "Nameless Guardian Returns"
 * chamber placed whole ({@code /place structure eeeabsmobs:nameless_guardian_chamber}, underground at y -20 where the datapack puts it;
 * its jar in {@code run/mods}), the Guardian its spawner summons found in the middle, the player put in the chamber in front of it.
 * Filmed: its waking (started by the player coming into the chamber: the arena gate itself); its moves; its first madness (its health
 * put under 60%, so the mod's own roar starts it); the mad moves; its death.
 */
public final class NamelessShots {
    /** Where it stands (x y z yaw) and where the player stands (x y z yaw), once the chamber is placed. */
    private static final double[] G = new double[4], P = new double[4];

    private NamelessShots() {}

    private static void srv(Consumer<ServerPlayer> body) {
        AtomicInteger state = new AtomicInteger();
        AutoShot.step((mc, p) -> {
            if (state.get() == 0) {
                state.set(1);
                p.getServer().execute(() -> {
                    try {
                        body.accept(p);
                    } catch (Throwable t) {
                        GroidCinematics.LOG.error("[autoshot] nameless step threw", t);
                    }
                    state.set(2);
                });
            }
            return state.get() == 2;
        });
    }

    private static EntityNamelessGuardian guardian(ServerPlayer p) {
        return p.serverLevel().getEntitiesOfClass(EntityNamelessGuardian.class, new AABB(-200, -64, -200, 200, 80, 200)).stream().findFirst().orElse(null);
    }

    private static String at(double[] a) {
        return String.format("%.2f %.2f %.2f %.1f", a[0], a[1], a[2], a[3]);
    }

    /** It back in the middle, the player back at their spot. */
    private static void reset() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "tp @e[type=eeeabsmobs:nameless_guardian] " + at(G) + " 0");
            AutoShot.cmd(p, "tp @s " + at(P) + " 10");
            p.getServer().execute(p::clearFire);
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = true;
            return true;
        });
    }

    /** One of its moves, frames at those ticks, through the player's eyes. */
    private static void move(String name, String mv, int... frames) {
        reset();
        AutoShot.wait(6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid nameless move " + mv);
            return true;
        });
        int last = 0;
        for (int k = 0; k < frames.length; k++) {
            AutoShot.wait(frames[k] - last);
            last = frames[k];
            String file = "nameless_move_" + name + "_" + (char) ('a' + k) + ".png";
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, file);
                return true;
            });
        }
        AutoShot.wait(60);
    }

    /**
     * The chamber placed as world generation places it, which {@code /place structure} does not: its one piece is a legacy element,
     * which never places its air (world generation clears the room through the structure's {@code beard_box}, so the box is emptied
     * first here), and the start is recorded in its chunks (start and references), so the arena gate finds it.
     */
    private static void place(ServerPlayer p) {
        var level = p.serverLevel();
        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE, new net.minecraft.resources.ResourceLocation("eeeabsmobs", "nameless_guardian_chamber"));
        var structure = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).get(key);
        if (structure == null) {
            GroidCinematics.LOG.error("[autoshot] nameless: no {} (is the Nameless Guardian Returns jar in run/mods?)", key.location());
            return;
        }
        var gen = level.getChunkSource().getGenerator();
        var origin = new net.minecraft.world.level.ChunkPos(0, 0);
        var start = structure.generate(level.registryAccess(), gen, gen.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(),
                level.getSeed(), origin, 0, level, b -> true);
        if (!start.isValid()) {
            GroidCinematics.LOG.error("[autoshot] nameless: the chamber did not generate");
            return;
        }
        // the room's own box (the start's is the jigsaw's wider reach)
        var box = start.getPieces().get(0).getBoundingBox();
        var air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        var pos = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (int x = box.minX(); x <= box.maxX(); x++)
            for (int z = box.minZ(); z <= box.maxZ(); z++)
                for (int y = box.minY(); y <= box.maxY(); y++) level.setBlock(pos.set(x, y, z), air, 2);
        box = start.getBoundingBox();
        var rand = net.minecraft.util.RandomSource.create(level.getSeed());
        for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++)
            for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) {
                var cp = new net.minecraft.world.level.ChunkPos(cx, cz);
                start.placeInChunk(level, level.structureManager(), gen, rand,
                        new net.minecraft.world.level.levelgen.structure.BoundingBox(cp.getMinBlockX(), level.getMinBuildHeight(), cp.getMinBlockZ(), cp.getMaxBlockX(), level.getMaxBuildHeight(), cp.getMaxBlockZ()), cp);
                var chunk = level.getChunk(cx, cz);
                if (cp.equals(origin)) chunk.setStartForStructure(structure, start);
                chunk.addReferenceForStructure(structure, origin.toLong());
            }
        GroidCinematics.LOG.info("[autoshot] nameless: chamber placed {}", box);
    }

    public static void plan() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            // its own laser (between our moves) breaks the grates over the lava: clean frames
            AutoShot.cmd(p, "gamerule mobGriefing false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s 0 120 0");
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "forceload add -64 -64 63 63");
            return true;
        });
        int[] waited = {0};
        AutoShot.step((mc, p) -> {
            var level = p.serverLevel();
            boolean all = true;
            for (int cx = -4; cx < 4 && all; cx++)
                for (int cz = -4; cz < 4 && all; cz++) all = level.hasChunk(cx, cz);
            return all || ++waited[0] > 3000;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            return true;
        });
        AutoShot.wait(5);
        srv(NamelessShots::place);
        // the datapack's spawner (a pig in the middle) is turned into the Guardian within its 5-second tick
        int[] looked = {0};
        AutoShot.step((mc, p) -> {
            if (++looked[0] % 20 != 0) return false;
            return guardian(p) != null || looked[0] > 400;
        });
        AutoShot.wait(20);
        srv(p -> {
            EntityNamelessGuardian m = guardian(p);
            if (m == null) {
                GroidCinematics.LOG.error("[autoshot] nameless: the chamber made no Nameless Guardian");
                return;
            }
            G[0] = m.getX();
            G[1] = m.getY();
            G[2] = m.getZ();
            G[3] = m.getYRot();
            // the player in the chamber: the most open way out from it (up to 13 blocks), facing it
            Vec3 eye = m.position().add(0, 1.6, 0);
            double best = -1;
            Vec3 dir = new Vec3(0, 0, 1);
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2 * i / 16;
                Vec3 d = new Vec3(Math.sin(a), 0, Math.cos(a));
                HitResult hr = p.level().clip(new ClipContext(eye, eye.add(d.scale(20)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
                double clear = hr.getType() == HitResult.Type.MISS ? 20 : hr.getLocation().distanceTo(eye);
                if (clear > best) {
                    best = clear;
                    dir = d;
                }
            }
            Vec3 spot = m.position().add(dir.scale(Math.max(6, Math.min(13, best - 2))));
            P[0] = spot.x;
            P[1] = m.getY();
            P[2] = spot.z;
            P[3] = Math.toDegrees(Math.atan2(dir.x, -dir.z));
            GroidCinematics.LOG.info("[autoshot] nameless: Guardian at {} (active {}, open {} blocks); player at {}", at(G), m.isActive(), String.format("%.1f", best), at(P));
        });
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "tp @s " + at(P) + " 5");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:saturation 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:fire_resistance 100000 0 true");
            mc.options.hideGui = true;
            return true;
        });
        AutoShot.wait(30);
        // the arena gate: on the surface over its chamber it does not count
        srv(p -> {
            EntityNamelessGuardian m = guardian(p);
            if (m == null) return;
            p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            p.teleportTo(P[0], p.serverLevel().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, (int) P[0], (int) P[2]), P[2]);
            boolean over = NamelessDirector.arenaPlayer(p.serverLevel(), m);
            p.teleportTo(P[0], P[1], P[2]);
            boolean in = NamelessDirector.arenaPlayer(p.serverLevel(), m);
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            GroidCinematics.LOG.info("[autoshot] nameless gate: in its chamber {}, on the surface over it {}", in, over);
        });
        AutoShot.wait(10);
        // ---- its waking: the player comes into the chamber (survival) and the gate starts it
        NamelessBeats.Wake b = new NamelessBeats.Wake();
        AutoShot.shots(NamelessBeats.WAKE, 4, 26, b.stir + 3, b.flicker + 2, b.runes + 14, b.climb + 14, b.eyes - 6, b.eyes + 14, b.release + 6, b.release + 26,
                b.stand - 1, b.stand + 4, b.title + 20, b.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode survival");
            return true;
        });
        AutoShot.waitScene(NamelessBeats.WAKE);
        AutoShot.wait(40);
        srv(p -> {
            EntityNamelessGuardian m = guardian(p);
            if (m != null) GroidCinematics.LOG.info("[autoshot] nameless after waking: active {}, target {}, noAI {}", m.isActive(), m.getTarget(), m.isNoAi());
        });
        // ---- its moves
        move("1fan", "fan", 10, 25, 32);
        move("2rupture", "rupture", 14, 28, 34);
        move("3lunge", "lunge", 8, 16, 22);
        move("4leap", "leap", 8, 20, 31, 36);
        move("5sweep", "sweep", 14, 30, 44);
        // ---- its first madness: its health under 60%, the mod's own roar starts it
        NamelessBeats.Madness d = new NamelessBeats.Madness();
        AutoShot.shots(NamelessBeats.MADNESS, 6, d.crack + 4, d.surge - 4, d.surge + 12, d.roar + 10, d.roar + 26, d.blast + 1, d.blast + 6, d.title + 20, d.end - 6);
        reset();
        srv(p -> {
            EntityNamelessGuardian m = guardian(p);
            if (m == null) return;
            // held in the middle for its roar (its own check runs in its tick, not its AI): the scene films it there
            m.teleportTo(G[0], G[1], G[2]);
            m.setNoAi(true);
            m.setHealth(m.getMaxHealth() * 0.55F);
            m.setTarget(p);
            GroidCinematics.LOG.info("[autoshot] nameless: health set to {}", m.getHealth());
        });
        int[] madWait = {0};
        AutoShot.step((mc, p) -> {
            if (madWait[0]++ == 160) AutoShot.cmd(p, "groid nameless madness");
            return madWait[0] > 0 && (madWait[0] > 160 || com.groid.cinematics.cinema.scene.SceneManager.active().stream().anyMatch(s -> s.key.equals(NamelessBeats.MADNESS)));
        });
        AutoShot.waitScene(NamelessBeats.MADNESS);
        AutoShot.wait(40);
        srv(p -> {
            EntityNamelessGuardian m = guardian(p);
            if (m == null) return;
            m.setNoAi(false);
            GroidCinematics.LOG.info("[autoshot] nameless after madness: powered {}", m.isPowered());
        });
        // ---- mad
        move("6edges", "edges", 10, 24, 32, 38);
        move("7storm", "storm", 12, 34, 48, 62);
        move("8sky", "sky", 8, 22, 40, 60, 80);
        move("9fan_mad", "fan", 8, 18, 28);
        move("9sweep_mad", "sweep", 20, 50, 80);
        // ---- its death
        NamelessBeats.Death e = new NamelessBeats.Death();
        AutoShot.shots(NamelessBeats.DEATH, 6, e.build + 6, e.blast - 8, e.blast + 1, e.blast + 8, e.settle - 6, e.title + 20, e.dark, e.end - 30);
        reset();
        AutoShot.wait(10);
        srv(p -> {
            EntityNamelessGuardian m = guardian(p);
            if (m == null) return;
            m.setHealth(1F);
            m.hurt(m.damageSources().playerAttack(p), 1000F);
            if (m.isAlive()) {
                m.setHealth(0F);
                m.die(m.damageSources().playerAttack(p));
            }
            GroidCinematics.LOG.info("[autoshot] nameless: Guardian killed (alive now: {})", m.isAlive());
        });
        AutoShot.waitScene(NamelessBeats.DEATH);
        AutoShot.wait(40);
        GroidCinematics.LOG.info("[autoshot] nameless filmed");
    }
}
