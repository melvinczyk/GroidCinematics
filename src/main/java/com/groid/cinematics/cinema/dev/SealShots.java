package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.azazel.MansionSeal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/** Dev test for the mansion seal ({@code -Pautoshot=mansionseal}): places a mansion in the Nether and checks the rules as a survival player with no apex kills. */
final class SealShots {
    private static BoundingBox box;
    private static BlockPos solid, door;

    private SealShots() {}

    private static void log(String s) {
        GroidCinematics.LOG.info("[sealtest] {}", s);
    }

    private static ServerLevel nether(ServerPlayer p) {
        return p.server.getLevel(Level.NETHER);
    }

    /** A step that runs on the server thread and holds the plan until it has finished. */
    private static void srv(java.util.function.Consumer<ServerPlayer> body) {
        final java.util.concurrent.atomic.AtomicInteger state = new java.util.concurrent.atomic.AtomicInteger();
        AutoShot.step((mc, p) -> {
            if (state.get() == 0) {
                state.set(1);
                p.getServer().execute(() -> {
                    try {
                        body.accept(p);
                    } catch (Throwable t) {
                        log("step threw " + t);
                        t.printStackTrace();
                    }
                    state.set(2);
                });
            }
            return state.get() == 2;
        });
    }

    /** For a person at the keyboard ({@code -Pautoshot=mansionsealplay}): the mansion placed, the player in survival outside it with no apex kills, and the client left open. */
    static void playPlan() {
        stubRoster();
        AutoShot.wait(60);
        srv(p -> {
            locate(p);
            p.setGameMode(GameType.SURVIVAL);
            ServerLevel n = nether(p);
            int x = -104, z = 24, y = 100;
            for (; y > 20; y--) if (!n.getBlockState(new BlockPos(x, y, z)).isAir()) break;
            p.teleportTo(n, x + 0.5, y + 1, z + 0.5, 270, 0);
            p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.NETHERITE_PICKAXE));
            p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.TNT, 16));
            p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.FLINT_AND_STEEL));
            log("ready: survival at " + p.blockPosition() + ", no apex kills; /gamemode creative to compare");
        });
        AutoShot.wait(400);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "seal_veil");
            AutoShot.cmd(p, "tp @s -104 40 24 300 -10");
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "seal_veil_b");
            return true;
        });
    }

    /** Measures the veil: a glowstone column on the border plane and screenshots from three distances, same view direction. */
    static void debugPlan() {
        stubRoster();
        AutoShot.wait(60);
        srv(p -> {
            locate(p);
            p.setGameMode(GameType.SURVIVAL);
            ServerLevel n = nether(p);
            for (int dy = 1; dy <= 10; dy++) n.setBlockAndUpdate(new BlockPos(-97, 31 + dy, 24), net.minecraft.world.level.block.Blocks.GLOWSTONE.defaultBlockState());
            p.teleportTo(n, -118.5, 32, 24.5, 270, 0);
        });
        for (int x : new int[]{-118, -110, -103}) {
            AutoShot.wait(250);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "tp @s " + x + ".5 32 24.5 270 0");
                return true;
            });
            AutoShot.wait(120);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "dbg_" + (-x));
                GroidCinematics.LOG.info("[sealtest] shot at x={} player={} ", x, p.position());
                return true;
            });
        }
    }

    static void plan() {
        stubRoster();
        AutoShot.wait(60);
        srv(p -> {
            p.setGameMode(GameType.CREATIVE);
            locate(p);
        });
        planChecks();
    }

    private static void stubRoster() {
        try {                                                         // a pack roster with one apex boss nobody here has felled
            var f = net.minecraftforge.fml.loading.FMLPaths.GAMEDIR.get().resolve("kubejs").resolve("server_scripts").resolve("boss_rewards.js");
            java.nio.file.Files.createDirectories(f.getParent());
            java.nio.file.Files.writeString(f, "var BOSSES = {\n  'minecraft:wither': 4, // Wither\n}\n");
        } catch (Exception e) {
            log("could not write roster stub " + e);
        }
    }

    private static void planChecks() {
        srv(p -> {                                                    // A: a survival player teleported into the sealed piece is put back out
            if (box == null) return;
            p.setGameMode(GameType.SURVIVAL);
            p.teleportTo(nether(p), -130, 33, 24, 0, 0);
        });
        AutoShot.wait(30);
        srv(p -> {
            if (box == null) return;
            p.teleportTo(nether(p), box.getCenter().getX() + 0.5, box.getCenter().getY(), box.getCenter().getZ() + 0.5, 0, 0);
            log("teleported in at " + p.blockPosition() + " sealed=" + MansionSeal.isSealed(nether(p), p.blockPosition()));
        });
        AutoShot.wait(25);
        srv(p -> {
            if (box == null) return;
            boolean inside = MansionSeal.isSealed(nether(p), p.blockPosition());
            log("A eject: player at " + p.blockPosition() + " in sealed piece=" + inside + " -> " + (inside ? "FAIL" : "PASS"));
        });
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "seal_ejected");
            return true;
        });
        AutoShot.wait(10);
        srv(p -> {                                                    // B/D/C: dig, door, then creative digs
            if (solid == null) {
                log("B: no solid block found in the sealed piece -> FAIL");
                return;
            }
            ServerLevel n = nether(p);
            p.teleportTo(n, solid.getX() + 0.5, solid.getY() + 1, solid.getZ() + 0.5, 0, 0);
            var before = n.getBlockState(solid);
            boolean r = p.gameMode.destroyBlock(solid);
            log("B survival dig: destroyBlock=" + r + " still there=" + (n.getBlockState(solid) == before) + " -> " + (n.getBlockState(solid) == before ? "PASS" : "FAIL"));
            if (door != null) {
                var res = p.gameMode.useItemOn(p, n, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(door), net.minecraft.core.Direction.UP, door, false));
                log("D door use: " + res + " -> " + (res == net.minecraft.world.InteractionResult.FAIL ? "PASS" : "FAIL"));
            } else log("D door: none found in this piece");
            MansionSeal.setOff(p.getServer(), true);                  // gate switched off: the walls must still hold
            boolean r2 = p.gameMode.destroyBlock(solid);
            log("B2 survival dig with the gate OFF: destroyBlock=" + r2 + " still there=" + (n.getBlockState(solid) == before) + " -> " + (n.getBlockState(solid) == before ? "PASS" : "FAIL"));
            MansionSeal.setOff(p.getServer(), false);
            p.setGameMode(GameType.CREATIVE);
            p.teleportTo(n, solid.getX() + 0.5, solid.getY() + 1, solid.getZ() + 0.5, 0, 0);
            boolean c = p.gameMode.destroyBlock(solid);
            log("C creative dig: destroyBlock=" + c + " removed=" + (n.getBlockState(solid) != before) + " -> " + (n.getBlockState(solid) != before ? "PASS" : "FAIL"));
        });
        AutoShot.wait(20);
    }

    /** Builds the mansion the way worldgen does (its start saved in the chunks, so the seal can find it), then picks a sealed piece to test against. */
    private static void locate(ServerPlayer p) {
        ServerLevel n = nether(p);
        var reg = n.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var st = reg.get(new ResourceLocation("netherman", "mansion_nether"));
        var gen = n.getChunkSource().getGenerator();
        var start = st.generate(n.registryAccess(), gen, gen.getBiomeSource(), n.getChunkSource().randomState(), n.getStructureManager(), n.getSeed(),
                new ChunkPos(new BlockPos(0, 60, 0)), 0, n, b -> true);
        if (!start.isValid()) {
            log("structure did not generate a start -> FAIL");
            return;
        }
        BoundingBox bb = start.getBoundingBox();
        ChunkPos c0 = new ChunkPos(bb.minX() >> 4, bb.minZ() >> 4), c1 = new ChunkPos(bb.maxX() >> 4, bb.maxZ() >> 4);
        ChunkPos.rangeClosed(c0, c1).forEach(cp -> {
            var chunk = n.getChunk(cp.x, cp.z, ChunkStatus.FULL, true);
            chunk.addReferenceForStructure(st, start.getChunkPos().toLong());
            if (cp.equals(start.getChunkPos())) chunk.setStartForStructure(st, start);
            chunk.setUnsaved(true);
            start.placeInChunk(n, n.structureManager(), gen, n.getRandom(), new BoundingBox(cp.getMinBlockX(), n.getMinBuildHeight(), cp.getMinBlockZ(), cp.getMaxBlockX(), n.getMaxBuildHeight(), cp.getMaxBlockZ()), cp);
        });
        log("mansion " + bb + ", " + start.getPieces().size() + " pieces");
        for (StructurePiece pc : start.getPieces()) {
            String t = pc instanceof net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece pe ? pe.getElement().toString() : "";
            log("  piece " + t + " " + pc.getBoundingBox());
        }
        var grand = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("netherman", "grand_door"));
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (StructurePiece pc : start.getPieces()) {                          // the sealed piece with a wall to dig and, if any, a door
            if (!(pc instanceof net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece pe)) continue;
            String t = pe.getElement().toString();
            if (!(t.contains("mansion_boss") || t.contains("mansion_cor") || t.contains("mansion_entercity") || t.contains("mansion_cave"))) continue;
            BoundingBox b = pc.getBoundingBox();
            BlockPos s1 = null, d1 = null;
            for (int x = b.minX(); x <= b.maxX(); x++)
                for (int z = b.minZ(); z <= b.maxZ(); z++)
                    for (int y = b.minY(); y <= b.maxY(); y++) {
                        var bl = n.getBlockState(m.set(x, y, z));
                        if (d1 == null && bl.is(grand)) d1 = m.immutable();
                        if (s1 == null && !bl.isAir() && !bl.getFluidState().isSource() && bl.getBlock() != net.minecraft.world.level.block.Blocks.BEDROCK
                                && MansionSeal.isSealed(n, m) && (y - b.minY()) > 4) s1 = m.immutable();
                    }
            if (s1 != null && (box == null || d1 != null && door == null)) {
                box = b;
                solid = s1;
                door = d1;
                log("test piece " + t + " " + b + " solid=" + solid + " (" + n.getBlockState(solid).getBlock() + ") door=" + door);
            }
        }
        if (box == null) log("no testable sealed piece -> FAIL");
    }
}
