package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Dev ({@code -Pautoshot=refrooms -Prefrooms=<file.nbt,...>}): structure templates read straight from files (other mods' rooms, studied as references
 * for the delve's), each placed alone in a flat world and shot from inside, from two corners at head height, then from above with everything over
 * its floor plus five cut away. Frames: {@code ref_<name>_a|b|c.png}. Blocks of mods not in the dev run come out as air.
 */
final class RefShots {
    private static final int GAP = 160;
    private static volatile boolean done = true;

    private RefShots() {}

    static void plan() {
        String[] files = System.getProperty("groidcine.refrooms", "").split(",");
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "gamemode spectator");
            if (!Boolean.getBoolean("groidcine.reflit")) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1_000_000, 0, false, false));
            return true;
        });
        AutoShot.wait(40);
        for (int i = 0; i < files.length; i++) {
            if (files[i].isBlank()) continue;
            File f = new File(files[i].trim());
            String name = f.getName().replace(".nbt", "");
            BlockPos at = new BlockPos(i * GAP, -20, 0);
            int[] view = new int[10];                                                 // size x, y, z, floor y; doorways' cells (x, y, z) twice
            AutoShot.step((mc, p) -> {
                done = false;
                p.getServer().execute(() -> {
                    try {
                        place(p.serverLevel(), f, at, view);
                    } catch (Exception e) {
                        GroidCinematics.LOG.warn("[refshots] {}: {}", f, e.toString());
                    } finally {
                        done = true;
                    }
                });
                return true;
            });
            AutoShot.step((mc, p) -> done);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, view[4] >= 0 ? look(at, view, 4) : String.format("tp @s %.1f %.1f %.1f -45 18", at.getX() + 1.5, at.getY() + view[3] + 1.8, at.getZ() + 1.5));
                return true;
            });
            AutoShot.wait(70);
            AutoShot.step((mc, p) -> { AutoShot.grab(mc, "ref_" + name + "_a.png"); return true; });
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, view[7] >= 0 ? look(at, view, 7) : String.format("tp @s %.1f %.1f %.1f 135 18", at.getX() + view[0] - 1.5, at.getY() + view[3] + 1.8, at.getZ() + view[2] - 1.5));
                return true;
            });
            AutoShot.wait(40);
            AutoShot.step((mc, p) -> { AutoShot.grab(mc, "ref_" + name + "_b.png"); return true; });
            AutoShot.step((mc, p) -> {
                done = false;
                p.getServer().execute(() -> {
                    try {
                        cut(p.serverLevel(), at, view);
                    } finally {
                        done = true;
                    }
                });
                return true;
            });
            AutoShot.step((mc, p) -> done);
            AutoShot.step((mc, p) -> {
                double d = Math.max(view[0], view[2]);
                AutoShot.cmd(p, String.format("tp @s %.1f %.1f %.1f -45 52", at.getX() - d * 0.35, at.getY() + view[3] + d * 0.85, at.getZ() - d * 0.35));
                return true;
            });
            AutoShot.wait(50);
            AutoShot.step((mc, p) -> { AutoShot.grab(mc, "ref_" + name + "_c.png"); return true; });
        }
    }

    /** Places the file's template at {@code at}; view gets its size and its main floor height (the commonest height with room to stand over it). */
    private static void place(ServerLevel level, File f, BlockPos at, int[] view) throws Exception {
        CompoundTag tag = NbtIo.readCompressed(f);
        StructureTemplate t = level.getStructureManager().readStructure(tag);
        var s = t.getSize();
        t.placeInWorld(level, at, at, new StructurePlaceSettings().setIgnoreEntities(true), level.random, 2);
        view[0] = s.getX(); view[1] = s.getY(); view[2] = s.getZ();
        int[] count = new int[s.getY()];
        for (int x = 1; x < s.getX() - 1; x++)
            for (int z = 1; z < s.getZ() - 1; z++)
                for (int y = 0; y < s.getY() - 2; y++) {
                    BlockPos q = at.offset(x, y, z);
                    if (!level.getBlockState(q).isAir() && level.getBlockState(q.above()).isAir() && level.getBlockState(q.above(2)).isAir()) count[y + 1]++;
                }
        int best = 1;
        for (int y = 1; y < count.length; y++) if (count[y] > count[best]) best = y;
        view[3] = best;
        view[4] = view[7] = -1;                                                       // the first two doorways (jigsaws), when it has them: shot from there
        int n = 0;
        for (int x = 0; x < s.getX() && n < 2; x++)
            for (int z = 0; z < s.getZ() && n < 2; z++)
                for (int y = 0; y < s.getY() && n < 2; y++)
                    if (level.getBlockState(at.offset(x, y, z)).is(Blocks.JIGSAW)) {
                        view[4 + n * 3] = x; view[5 + n * 3] = y; view[6 + n * 3] = z; n++;
                    }
        GroidCinematics.LOG.info("[refshots] {} {}x{}x{} floor at {}", f.getName(), s.getX(), s.getY(), s.getZ(), best);
    }

    /** From a doorway's cell, a step in and at head height, looking at the room's middle. */
    private static String look(BlockPos at, int[] view, int i) {
        double x = view[i] + 0.5, y = view[i + 1] + 2.6, z = view[i + 2] + 0.5;
        double cx = view[0] / 2.0, cz = view[2] / 2.0;
        double dx = cx - x, dz = cz - z, len = Math.max(1, Math.sqrt(dx * dx + dz * dz));
        x += dx / len * 1.5; z += dz / len * 1.5;
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        return String.format("tp @s %.2f %.2f %.2f %.1f 12", at.getX() + x, at.getY() + y, at.getZ() + z, yaw);
    }

    private static void cut(ServerLevel level, BlockPos at, int[] view) {
        for (int x = -1; x <= view[0]; x++)
            for (int z = -1; z <= view[2]; z++)
                for (int y = view[3] + 5; y < view[1] + 2; y++) level.setBlock(at.offset(x, y, z), Blocks.AIR.defaultBlockState(), 2 | 16);
    }
}
