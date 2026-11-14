package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.ecology.den.Dens;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Dev test for the beast dens ({@code -Pautoshot=dens}): for each den, the player is taken past the far-out line of its dimension, the nearest den is
 * found the way /locate does, the player is set over its open (south) side looking in, and it is shot from two heights; the log says where it was and
 * whether its resident is home. {@code grep denstest run/logs/latest.log}; frames {@code dens_*}.
 */
final class DenShots {
    private DenShots() {}

    private static void log(String s) {
        GroidCinematics.LOG.info("[denstest] {}", s);
    }

    static void plan() {
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set 6000");
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "gamerule sendCommandFeedback false");
            return true;
        });
        String[][] dens = {{"rathalos_eyrie", "minecraft:overworld", "26000", "minecraft:windswept_hills"}, {"kinghog_caldera", "minecraft:the_nether", "5000", "minecraft:nether_wastes"}, {"great_cherry", "minecraft:the_end", "9000", "minecraft:end_highlands"}};
        for (String[] d : dens) {
            String name = d[0], dim = d[1];
            int from = Integer.parseInt(d[2]);
            BlockPos[] found = new BlockPos[1];
            boolean[] ready = new boolean[1];
            BlockPos[] focus = new BlockPos[1];
            net.minecraft.world.level.levelgen.structure.Structure[] st = new net.minecraft.world.level.levelgen.structure.Structure[1];
            for (int attempt = 0; attempt < 4; attempt++) {
                int o = from + attempt * 1600;
                BlockPos[] site = new BlockPos[1];
                boolean[] go = new boolean[1];
                AutoShot.step((mc, p) -> {
                    if (found[0] != null) return true;
                    AutoShot.cmd(p, "execute in " + dim + " run tp @s " + o + " 140 " + o);
                    return true;
                });
                AutoShot.wait(60);
                AutoShot.step((mc, p) -> {
                    if (found[0] != null) { go[0] = true; return true; }
                    p.getServer().execute(() -> {
                        ServerLevel level = p.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(dim)));
                        var b = level.findClosestBiome3d(hb -> hb.is(new ResourceLocation(d[3])), new BlockPos(o, 64, o), 3200, 32, 64);
                        if (b == null) log(name + ": no " + d[3] + " near " + o);
                        else {
                            site[0] = b.getFirst();
                            AutoShot.cmd(p, "execute in " + dim + " run tp @s " + site[0].getX() + " 160 " + site[0].getZ());
                        }
                        go[0] = true;
                    });
                    return true;
                });
                AutoShot.step((mc, p) -> go[0]);
                AutoShot.wait(160);
                AutoShot.step((mc, p) -> {
                    if (found[0] != null || site[0] == null) return true;
                    p.getServer().execute(() -> {
                        ServerLevel level = p.serverLevel();
                        var reg = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
                        st[0] = reg.get(new ResourceLocation("groidcinematics", "den/" + name));
                        BlockPos at = site[0];
                        int ok = p.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4),
                                "place structure groidcinematics:den/" + name + " " + at.getX() + " " + at.getY() + " " + at.getZ());
                        log(name + ": " + d[3] + " at " + at.toShortString() + " /place -> " + (ok > 0 ? "placed" : "refused (water, slope or no floor)"));
                        if (ok > 0) found[0] = at;
                    });
                    return true;
                });
                AutoShot.wait(20);
            }
            AutoShot.wait(200);
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> {
                    if (found[0] == null) return;
                    ServerLevel level = p.serverLevel();
                    var start = level.structureManager().getStructureWithPieceAt(found[0], st[0]);
                    var res = level.getEntities((Entity) null, new AABB(found[0]).inflate(64, 128, 64), e -> e.getTags().contains(Dens.RESIDENT_TAG));
                    BlockPos c = found[0];
                    int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, c.getX(), c.getZ());
                    log(name + ": generated " + start.isValid() + (start.isValid() ? " box " + start.getBoundingBox() : "") + "; residents " + res.size()
                            + (res.isEmpty() ? "" : " (" + res.get(0).getType().getDescriptionId() + " at " + res.get(0).blockPosition().toShortString() + ")") + "; top at centre " + top);
                    int y = start.isValid() ? start.getBoundingBox().maxY() : top;
                    BlockPos f = res.isEmpty() ? c.atY(top) : res.get(0).blockPosition();
                    focus[0] = f;
                    AutoShot.cmd(p, "tp @s " + (f.getX() + 0.5) + " " + (f.getY() + 24) + " " + (f.getZ() + 40.5) + " 180 30");
                });
                return true;
            });
            AutoShot.wait(80);
            AutoShot.step((mc, p) -> { AutoShot.grab(mc, "dens_" + name + "_a.png"); return true; });
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> {
                    if (found[0] == null || focus[0] == null) return;
                    BlockPos f = focus[0];
                    AutoShot.cmd(p, "tp @s " + (f.getX() + 0.5) + " " + (f.getY() + 9) + " " + (f.getZ() + 24.5) + " 180 15");
                });
                return true;
            });
            AutoShot.wait(40);
            AutoShot.step((mc, p) -> { AutoShot.grab(mc, "dens_" + name + "_b.png"); return true; });
        }
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] done");
            mc.stop();
            return true;
        });
    }
}
