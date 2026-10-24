package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.bfb.helvar.HelvarBeats;
import com.groid.cinematics.cinema.dev.AutoShot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * Dev: AutoShot's Helvar modes. The Underworld Arena is generated whole in the test world's Nether (at {@link #X} {@link #Z},
 * once), Helvar found on his dais, and the scenes filmed.
 * <ul>
 * <li>{@code helvarscout}: the hall from fixed points, then Block Factory's own intro (what we replace), a frame a second.</li>
 * </ul>
 */
public final class HelvarShots {
    static final int X = 2000, Z = 2000;
    private static final ResourceKey<Level> NETHER = Level.OVERWORLD;
    /** Found on the server: his feet and facing, the arena door. */
    static Vec3 at;
    static float yaw;
    static final List<BlockPos> DOORS = new ArrayList<>();

    private HelvarShots() {}

    public static void plan() {
        String mode = AutoShot.mode();
        if (mode.equals("helvarwatcher")) {
            watcher();
            return;
        }
        if (mode.equals("helvarpaladin")) {
            paladinEnd();
            return;
        }
        if (mode.equals("helvarvillain")) {
            villain();
            return;
        }
        if (mode.equals("helvartableau")) {
            tableau();
            return;
        }
        if (mode.startsWith("helvaropening")) {
            opening(mode.substring("helvaropening".length()));
            return;
        }
        arena();
        if (mode.equals("helvarscout")) {
            scout();
            return;
        }
        boolean video = mode.equals("helvarvideo");
        boolean all = mode.equals("helvar") || video;
        // stood well down the aisle, in survival, unhurt; Helvar waiting
        AutoShot.step((mc, p) -> {
            if (at == null) return true;
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:fire_resistance 100000 0 true");
            Vec3 stand = at.add(front().scale(34));
            AutoShot.cmd(p, String.format("execute in minecraft:overworld run tp @s %.2f %.2f %.2f facing %.2f %.2f %.2f", stand.x, at.y, stand.z, at.x, at.y + 4, at.z));
            return true;
        });
        AutoShot.wait(60);
        if (mode.equals("helvarfight")) {
            fight();
            return;
        }
        if (mode.equals("helvarecho")) {
            echoLook();
            return;
        }
        if (all || mode.equals("helvarintro")) {
            HelvarBeats.Intro b = new HelvarBeats.Intro();
            AutoShot.shots(HelvarBeats.INTRO, video ? every(b.end) : new int[]{6, 40, b.hold + 10, b.farmer + 40, b.pull + 20, b.entered + 10,
                    b.orion + 20, b.scylla + 40, b.you + 20, b.iam + 40, b.azazel + 60, b.gift + 40, b.ignis + 60, b.warden + 50, b.kingdom + 30,
                    b.walkin + 60, b.walkin + 150, b.throwT - 4, b.throwT + 4, b.entered2 + 4, b.entered2 + 14, b.entered2 + 24, b.entered2 + 36, b.land - 6, b.land + 20, b.walkin + 260, b.walkin + 300,
                    b.throne + 10, b.levelled - 2, b.levelled + 6, b.title + 30, b.title + 80});
            // walk in: he wakes at 24 blocks
            AutoShot.step((mc, p) -> {
                Vec3 stand = at.add(front().scale(20));
                AutoShot.cmd(p, String.format("execute in minecraft:overworld run tp @s %.2f %.2f %.2f facing %.2f %.2f %.2f", stand.x, at.y, stand.z, at.x, at.y + 4, at.z));
                return true;
            });
            AutoShot.waitScene(HelvarBeats.INTRO);
            // the handoff to the fight: what he does the moment the scene lets him go
            for (int i = 0; i < 12; i++) {
                int k = i;
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, String.format("cine_helvar_after_%02d.png", k));
                    return true;
                });
                AutoShot.wait(4);
            }
            AutoShot.wait(30);
        }
        if (all || mode.equals("helvarfall")) {
            HelvarBeats.Fall b = new HelvarBeats.Fall();
            AutoShot.shots(HelvarBeats.FALL, video ? every(b.end) : new int[]{10, 28, b.silence + 20, b.silence + 70, b.notyet + 2, b.notyet + 16, b.pull + 20, b.pull + 45, b.souls + 10,
                    b.souls + 50, b.rise + 2, b.rise + 8, b.rise + 20, b.stand + 20, b.title + 20, b.end - 6, b.end + 14});
            AutoShot.step((mc, p) -> {
                if (at == null) return true;
                Vec3 stand = at.add(front().scale(12));
                AutoShot.cmd(p, String.format("execute in minecraft:overworld run tp @s %.2f %.2f %.2f facing %.2f %.2f %.2f", stand.x, at.y, stand.z, at.x, at.y + 4, at.z));
                AutoShot.cmd(p, "groid helvar fall");
                return true;
            });
            AutoShot.waitScene(HelvarBeats.FALL);
            AutoShot.wait(60);
        }
        if (all || mode.equals("helvardeath")) {
            HelvarBeats.Death b = new HelvarBeats.Death();
            AutoShot.shots(HelvarBeats.DEATH, video ? every(b.end) : new int[]{10, b.felt + 10, b.teacher + 20, b.sink + 20, b.sink + 45, b.dark + 20, b.rise + 6, b.rise + 20,
                    b.shake + 25, b.erupt + 12, b.ball + 30, b.ball + 70, b.burst + 2, b.burst + 16, b.burst + 34, b.face + 2, b.face + 8, b.speak + 30, b.title + 10, b.title + 40});
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid helvar death");
                return true;
            });
            AutoShot.waitScene(HelvarBeats.DEATH);
            AutoShot.wait(40);
        }
        if (all || mode.equals("helvarfinal")) {
            HelvarBeats.Death b = new HelvarBeats.Death(true);
            AutoShot.shots(HelvarBeats.FINAL, video ? every(b.end) : new int[]{10, b.rage + 10, b.ledger + 30, b.crack + 20, b.burst + 2, b.burst + 14, b.vision2 + 20, b.vision2 + 80, b.vision2 + 118, b.vision2 + 130, b.vision2 + 142, b.vision2 + 165, b.vision2 + 195, b.vision2 + 235, b.vision2 + 280,
                    b.back + 20, b.azazel + 12, b.azazel + 40, b.fool + 10, b.gate + 30, b.craft + 40, b.you + 20, b.come + 40, b.gone - 10, b.title + 10});
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid helvar final");
                return true;
            });
            AutoShot.waitScene(HelvarBeats.FINAL);
            AutoShot.wait(40);
        }
    }

    /** His arena placed clean in the test world and Helvar found waiting on his dais ({@link #at}, {@link #yaw}). */
    private static void arena() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + X + " 110 " + Z);
            return true;
        });
        AutoShot.wait(120);
        // every Helvar (and anything else) gone, then one arena placed clean
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "kill @e[type=block_factorys_bosses:underworld_knight]");
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            // the whole structure's chunks must be loaded for /place (it reaches ~170 blocks from its start)
            for (int dx : new int[]{-192, 0}) for (int dz : new int[]{-192, 0}) {
                AutoShot.cmd(p, String.format("execute in minecraft:overworld run forceload add %d %d %d %d", X + dx, Z + dz, X + dx + 191, Z + dz + 191));
            }
            return true;
        });
        AutoShot.wait(300);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute in minecraft:overworld run place structure block_factorys_bosses:underworld_arena " + X + " 31 " + Z);
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute in minecraft:overworld run forceload remove all");
            ServerLevel nether = p.getServer().getLevel(NETHER);
            p.getServer().execute(() -> {
                List<UnderworldKnightEntity> found = nether.getEntitiesOfClass(UnderworldKnightEntity.class, new AABB(X - 300, -64, Z - 300, X + 300, 320, Z + 300));
                for (UnderworldKnightEntity h : found) {
                    at = h.position();
                    yaw = h.getYRot();
                    GroidCinematics.LOG.info("[autoshot] Helvar at {} yaw {} phase {} state {} home {} facing {}", at, yaw, h.getBossPhase(),
                            h.getState().name(), h.getEntityData().get(UnderworldKnightEntity.DATA_HOME), h.getEntityData().get(UnderworldKnightEntity.DATA_HOME_FACING));
                }
                var door = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("block_factorys_bosses", "underworld_arena_door"));
                BlockPos c = at == null ? new BlockPos(X, 40, Z) : BlockPos.containing(at);
                for (BlockPos q : BlockPos.betweenClosed(c.offset(-80, -20, -80), c.offset(80, 40, 80))) {
                    if (nether.getBlockState(q).is(door)) DOORS.add(q.immutable());
                }
                GroidCinematics.LOG.info("[autoshot] {} door blocks, first {} last {}", DOORS.size(), DOORS.isEmpty() ? "-" : DOORS.get(0), DOORS.isEmpty() ? "-" : DOORS.get(DOORS.size() - 1));
            });
            return true;
        });
        AutoShot.wait(20);
        // back on his dais (a test fight may have left him anywhere), then found again
        AutoShot.step((mc, p) -> {
            if (at == null) return true;
            AutoShot.cmd(p, String.format("execute in minecraft:overworld positioned %.1f %.1f %.1f run groid helvar wait", at.x, at.y, at.z));
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            ServerLevel nether = p.getServer().getLevel(NETHER);
            p.getServer().execute(() -> {
                for (UnderworldKnightEntity h : nether.getEntitiesOfClass(UnderworldKnightEntity.class, new AABB(X - 300, -64, Z - 300, X + 300, 320, Z + 300))) {
                    at = h.position();
                    yaw = com.groid.cinematics.compat.bfb.helvar.HelvarDirector.frontYawOf(h);
                    GroidCinematics.LOG.info("[autoshot] Helvar home {} facing {}", at, yaw);
                }
            });
            return true;
        });
        AutoShot.wait(4);
    }

    /** The opening: open flat ground, midnight, no arena; the viewer facing south. */
    private static void villain() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s 0 -60 0 0 0");
            return true;
        });
        AutoShot.wait(100);
        HelvarBeats.Villain b = new HelvarBeats.Villain();
        AutoShot.shots(HelvarBeats.VILLAIN, new int[]{4, 50, b.warn + 10, b.warn + 60, b.push + 10, b.push + 40, b.push + 64, b.claim + 10, b.claim + 50,
                b.ledger + 6, b.ledger + 24, b.ledger + 50, b.ledger + 90, b.ledger + 120, b.whip + 1, b.whip + 4, b.whip + 8, b.far + 6, b.far + 40});
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid helvar villain");
            return true;
        });
        AutoShot.waitScene(HelvarBeats.VILLAIN);
        AutoShot.wait(40);
    }

    /**
     * Reign of Helvar's opening, part by part ({@code helvaropening}: all; {@code helvaropening<part>_<part>}: some), in a normal generated
     * world: each part where it belongs (his arena placed, the Collapsed Kingdom set in the stone, the Enforcer's gate in the real Nether, the
     * Nether's and the Overworld's own ground, a deep cave found by its biome). A still at the middle of each cut.
     */
    private static void opening(String only) {
        java.util.List<String> want = only.isEmpty() ? java.util.List.of() : java.util.Arrays.asList(only.split("_"));
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:fire_resistance 100000 0 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:water_breathing 100000 0 true");
            return true;
        });
        boolean arenaPlaced = false;
        for (var part : com.groid.cinematics.compat.bfb.helvar.HelvarOpening.Part.values()) {
            String name = part.name().toLowerCase(java.util.Locale.ROOT);
            if (!want.isEmpty() && !want.contains(name)) continue;
            AutoShot.shots(part.key(), openingShots(part));
            switch (part) {
                case THRONE, HALL -> {
                    if (!arenaPlaced) arena();
                    arenaPlaced = true;
                    AutoShot.step((mc, p) -> {
                        if (at == null) return true;
                        Vec3 stand = at.add(front().scale(30));
                        AutoShot.cmd(p, String.format("execute in minecraft:overworld run tp @s %.2f %.2f %.2f facing %.2f %.2f %.2f", stand.x, at.y, stand.z, at.x, at.y + 4, at.z));
                        return true;
                    });
                    settle("minecraft:overworld", 60);
                    run("groid helvar opening " + name);
                }
                case NETHER, BLIND, AZAZEL -> {
                    int cx = part == com.groid.cinematics.compat.bfb.helvar.HelvarOpening.Part.BLIND ? 400 : part == com.groid.cinematics.compat.bfb.helvar.HelvarOpening.Part.AZAZEL ? -300 : 0;
                    // into the Nether, then onto a wide, flat stretch of its own ground (a soul sand valley or the wastes), found by the server
                    AutoShot.step((mc, p) -> {
                        AutoShot.cmd(p, "execute in minecraft:the_nether run tp @s " + cx + " 70 0");
                        return true;
                    });
                    arrive("minecraft:the_nether");
                    AutoShot.step((mc, p) -> {
                        ServerLevel nether = p.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
                        p.getServer().execute(() -> {
                            BlockPos at = flat(nether, new BlockPos(cx, 64, 0), b -> b.is(net.minecraft.world.level.biome.Biomes.SOUL_SAND_VALLEY) || b.is(net.minecraft.world.level.biome.Biomes.NETHER_WASTES), 31, 110);
                            AutoShot.cmd(p, String.format("execute in minecraft:the_nether run tp @s %d.5 %d %d.5 %d 5", at.getX(), at.getY(), at.getZ(), 0));
                        });
                        return true;
                    });
                    settle("minecraft:the_nether", 120);
                    run("groid helvar opening " + name + " here");
                }
                case OVERWORLD, MEX, MELVIN -> {
                    int cx = part == com.groid.cinematics.compat.bfb.helvar.HelvarOpening.Part.MELVIN ? -900 : part == com.groid.cinematics.compat.bfb.helvar.HelvarOpening.Part.MEX ? 1500 : 900;
                    boolean host = part != com.groid.cinematics.compat.bfb.helvar.HelvarOpening.Part.MELVIN;
                    AutoShot.step((mc, p) -> {
                        AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + cx + " 200 " + cx);
                        return true;
                    });
                    arrive("minecraft:overworld");
                    AutoShot.step((mc, p) -> {
                        if (!host) {
                            // melvin: a ridge, high open ground (spreadplayers puts him on the top block)
                            AutoShot.cmd(p, "execute in minecraft:overworld run spreadplayers " + cx + " " + cx + " 0 60 false @s");
                            return true;
                        }
                        // the host, and mex: a wide open stretch of real ground (plains, savanna, meadow)
                        ServerLevel ow = p.getServer().overworld();
                        p.getServer().execute(() -> {
                            BlockPos at = flat(ow, new BlockPos(cx, 70, cx), b -> b.is(net.minecraft.world.level.biome.Biomes.PLAINS) || b.is(net.minecraft.world.level.biome.Biomes.SAVANNA)
                                    || b.is(net.minecraft.world.level.biome.Biomes.MEADOW) || b.is(net.minecraft.world.level.biome.Biomes.SUNFLOWER_PLAINS), 50, 200);
                            AutoShot.cmd(p, String.format("execute in minecraft:overworld run tp @s %d.5 %d %d.5 0 5", at.getX(), at.getY(), at.getZ()));
                        });
                        return true;
                    });
                    settle("minecraft:overworld", 160);
                    run("groid helvar opening " + name + " here");
                }
                case ZERO -> {
                    // a sanctum of Jaden's Nether Expansion, on its own ground in the Nether
                    AutoShot.step((mc, p) -> {
                        AutoShot.cmd(p, "execute in minecraft:the_nether run tp @s 0 70 0");
                        return true;
                    });
                    arrive("minecraft:the_nether");
                    AutoShot.step((mc, p) -> {
                        ServerLevel nether = p.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
                        p.getServer().execute(() -> {
                            // the nearest sanctum the generator would put down (soul sand valleys), else one placed in a soul sand valley
                            BlockPos s0 = null;
                            var reg = nether.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
                            var holder = reg.getHolder(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE, new ResourceLocation("netherexp", "sanctum")));
                            if (holder.isPresent()) {
                                var hit = nether.getChunkSource().getGenerator().findNearestMapStructure(nether, net.minecraft.core.HolderSet.direct(holder.get()), new BlockPos(0, 64, 0), 80, false);
                                if (hit != null) s0 = hit.getFirst();
                            }
                            if (s0 == null) {
                                BlockPos valley = flat(nether, new BlockPos(-600, 64, 300), b -> b.is(net.minecraft.world.level.biome.Biomes.SOUL_SAND_VALLEY), 31, 110);
                                p.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4).withLevel(nether),
                                        "place structure netherexp:sanctum " + valley.getX() + " 64 " + valley.getZ());
                                s0 = valley;
                            }
                            GroidCinematics.LOG.info("[autoshot] a sanctum at {}", s0);
                            BlockPos at = flat(nether, s0, b -> true, 34, 90);
                            AutoShot.cmd(p, String.format("execute in minecraft:the_nether run tp @s %d.5 %d %d.5 0 5", at.getX(), at.getY(), at.getZ()));
                        });
                        return true;
                    });
                    settle("minecraft:the_nether", 160);
                    run("groid helvar opening zero here");
                }
                case PALADIN -> {
                    crypt();
                    AutoShot.step((mc, p) -> {
                        AutoShot.cmd(p, "tp @s " + CRYPT_X + " " + CRYPT_Y + " " + (CRYPT_Z - 12) + " 0 5");
                        return true;
                    });
                    settle("minecraft:overworld", 40);
                    run("execute positioned " + CRYPT_X + " " + CRYPT_Y + " " + CRYPT_Z + " rotated 180 0 run groid helvar opening paladin here");
                }
                case ENFORCER -> {
                    gate();
                    run("execute in minecraft:the_nether positioned " + (GATE_X + 0.5) + " " + (GATE_Y + 1) + " " + (GATE_Z + 0.5) + " rotated 0 0 run groid helvar opening enforcer here");
                }
            }
            // until the scene has been and gone on the server (its own clock, not ours)
            AutoShot.step((mc, p) -> com.groid.cinematics.cinema.scene.SceneManager.active().stream().anyMatch(sc -> sc.key.equals(part.key())));
            AutoShot.step((mc, p) -> com.groid.cinematics.cinema.scene.SceneManager.active().stream().noneMatch(sc -> sc.key.equals(part.key())));
            serverWait(30);
        }
    }

    /** Song ticks at the middle of each cut of a part, made its own scene ticks (after its pre-roll). */
    private static int[] openingShots(com.groid.cinematics.compat.bfb.helvar.HelvarOpening.Part part) {
        java.util.List<Float> song = new java.util.ArrayList<>();
        java.util.function.Function<Float, Float> beat = com.groid.cinematics.compat.bfb.helvar.HelvarOpening::beat;
        switch (part) {
            case THRONE -> { for (int x : new int[]{20, 70, 110, 160, 207, 222, 260, 296, 306, 312}) song.add((float) x); }
            case NETHER, OVERWORLD -> { for (float h : new float[]{1, 3, 5, 7, 8.5F, 9.5F, 11, 14, 17, 19, 20.5F, 21.5F, 23, 26, 29, 31, 32.5F, 33.5F}) song.add(beat.apply(h)); }
            case ZERO, MEX, BLIND, MELVIN -> { for (int u : new int[]{9, 22, 31, 40, 47, 50, 56, 62, 70, 90}) song.add((float) part.from + u); }
            case PALADIN -> {
                for (int n = 0; n < 18; n += 2) song.add(beat.apply(81F + n));
                for (int x : new int[]{1195, 1231, 1314, 1337, 1380, 1400, 1430}) song.add((float) x);
            }
            case ENFORCER -> {
                for (int n = 0; n < 18; n += 2) song.add(beat.apply(81F + n));
                for (int x : new int[]{1213, 1248, 1300, 1323, 1358, 1450, 1470}) song.add((float) x);
            }
            case HALL -> { for (int x : new int[]{1265, 1280, 1495, 1505}) song.add((float) x); }
            case AZAZEL -> { for (int x : new int[]{1520, 1540, 1555}) song.add((float) x); }
        }
        return song.stream().mapToInt(x -> Math.round(x - part.from + part.preroll())).filter(x -> x >= 0 && x < part.length()).toArray();
    }

    /** Waits until the server has the player in {@code dim}, on the ground, then {@code ticks} more of the SERVER's ticks (a first trip to a
     * dimension can freeze the server for a minute; client ticks run on and a plan counting them races ahead of it). */
    private static void settle(String dim, int ticks) {
        int[] seen = {-1};
        AutoShot.step((mc, p) -> {
            if (!p.level().dimension().location().toString().equals(dim) || !p.onGround()) return false;
            int now = p.getServer().getTickCount();
            if (seen[0] < 0) seen[0] = now;
            return now - seen[0] > ticks;
        });
    }

    /**
     * A wide, flat, open stretch of ground near {@code from} in a biome {@code biome} passes, between heights {@code lo} and {@code hi}: the
     * standing spot whose 24 x 24 neighbourhood (sampled every 4 blocks) stays within two blocks of its height, with no lava and room
     * overhead. The best found within 600 blocks; {@code from} if none.
     */
    private static BlockPos flat(ServerLevel level, BlockPos from, java.util.function.Predicate<net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome>> biome, int lo, int hi) {
        var found = level.findClosestBiome3d(biome, from, 1200, 32, 16);
        BlockPos c = found == null ? from : found.getFirst();
        BlockPos best = null;
        int bestScore = Integer.MAX_VALUE;
        for (int r = 0; r <= 160 && bestScore > 4; r += 16) {
            for (int dx = -r; dx <= r; dx += 16) for (int dz = -r; dz <= r; dz += 16) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                BlockPos col = c.offset(dx, 0, dz);
                Integer y = floor(level, col.getX(), col.getZ(), lo, hi);
                if (y == null) continue;
                int score = 0;
                for (int ox = -12; ox <= 12 && score < 999; ox += 4) for (int oz = -12; oz <= 12; oz += 4) {
                    Integer h = floor(level, col.getX() + ox, col.getZ() + oz, y - 4, y + 4);
                    score += h == null ? 999 : Math.abs(h - y);
                }
                if (score < bestScore) {
                    bestScore = score;
                    best = new BlockPos(col.getX(), y, col.getZ());
                }
            }
        }
        GroidCinematics.LOG.info("[autoshot] flat ground at {} (unevenness {})", best, bestScore);
        return best == null ? c : best;
    }

    /** The highest standing floor (solid, not lava, two free over it) in this column between {@code lo} and {@code hi}, or null. */
    @org.jetbrains.annotations.Nullable
    private static Integer floor(ServerLevel level, int x, int z, int lo, int hi) {
        level.getChunk(x >> 4, z >> 4);
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (int y = hi; y > lo; y--) {
            q.set(x, y - 1, z);
            var below = level.getBlockState(q);
            if (below.getCollisionShape(level, q).isEmpty() || !below.getFluidState().isEmpty()) continue;
            q.set(x, y, z);
            if (!level.getBlockState(q).getCollisionShape(level, q).isEmpty() || !level.getBlockState(q).getFluidState().isEmpty()) continue;
            q.set(x, y + 1, z);
            if (!level.getBlockState(q).getCollisionShape(level, q).isEmpty()) continue;
            q.set(x, y + 2, z);
            if (!level.getBlockState(q).getCollisionShape(level, q).isEmpty()) continue;
            return y;
        }
        return null;
    }

    /** Waits until the server has the player in {@code dim} (falling or not), then 100 server ticks. */
    private static void arrive(String dim) {
        int[] seen = {-1};
        AutoShot.step((mc, p) -> {
            if (!p.level().dimension().location().toString().equals(dim)) return false;
            int now = p.getServer().getTickCount();
            if (seen[0] < 0) seen[0] = now;
            return now - seen[0] > 100;
        });
    }

    /** {@code ticks} of the server's own ticks. */
    private static void serverWait(int ticks) {
        int[] seen = {-1};
        AutoShot.step((mc, p) -> {
            int now = p.getServer().getTickCount();
            if (seen[0] < 0) seen[0] = now;
            return now - seen[0] > ticks;
        });
    }

    private static void run(String command) {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, command);
            return true;
        });
    }

    /** The Collapsed Kingdom's arena set in the stone (as a player meets it), its sleeping Paladin and guards cleared; once. */
    static final int CRYPT_OX = 6000, CRYPT_OY = 12, CRYPT_OZ = 6000;
    static final double CRYPT_X = CRYPT_OX + 23.5, CRYPT_Z = CRYPT_OZ + 28.5;
    static final int CRYPT_Y = CRYPT_OY + 4;
    private static boolean cryptPlaced;

    private static void crypt() {
        if (cryptPlaced) return;
        cryptPlaced = true;
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + CRYPT_X + " " + (CRYPT_Y + 60) + " " + CRYPT_Z + " 0 90");
            return true;
        });
        serverWait(300);
        run("forceload add " + (CRYPT_OX - 8) + " " + (CRYPT_OZ - 8) + " " + (CRYPT_OX + 56) + " " + (CRYPT_OZ + 66));
        serverWait(200);
        // the director silenced first: the crypt's own sleeping Paladin must not wake into his scene while we clear him
        run("groid paladin quiet on");
        run("place template legendary_monsters:collapsed_kingdom_arena " + CRYPT_OX + " " + CRYPT_OY + " " + CRYPT_OZ);
        serverWait(160);
        run("kill @e[type=!minecraft:player,distance=..120]");
        serverWait(20);
    }

    /** The Enforcer's gate (Hadean Breathe's enforcer_arena) set in the real Nether, its own mobs cleared. */
    static final int GATE_OX = 4000, GATE_OY = 40, GATE_OZ = 4000, GATE_X = GATE_OX + 57, GATE_Y = GATE_OY + 31, GATE_Z = GATE_OZ + 56;

    private static void gate() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute in minecraft:the_nether run tp @s " + GATE_X + " " + (GATE_Y + 20) + " " + GATE_Z + " 0 90");
            return true;
        });
        settle("minecraft:the_nether", 100);
        run("forceload add " + GATE_OX + " " + GATE_OZ + " " + (GATE_OX + 115) + " " + (GATE_OZ + 113));
        serverWait(120);
        run("groid hadean quiet on");
        run("execute in minecraft:the_nether run place template hadean_breathe:enforcer_arena " + GATE_OX + " " + GATE_OY + " " + GATE_OZ);
        serverWait(200);
        run("kill @e[type=!minecraft:player]");
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute in minecraft:the_nether run tp @s " + GATE_X + ".5 " + (GATE_Y + 1) + " " + (GATE_Z + 11) + ".5 180 10");
            return true;
        });
        settle("minecraft:the_nether", 60);
    }

    /** The Watcher: the Villain's stage, shot at each beat. */
    private static void watcher() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s 0 -60 0 0 0");
            return true;
        });
        AutoShot.wait(100);
        HelvarBeats.Watcher b = new HelvarBeats.Watcher();
        AutoShot.shots(HelvarBeats.WATCHER, new int[]{2, b.kill - 6, b.kill + 3, b.snap + 3, b.snap + 16, b.down - 4, b.down + 18, b.dead + 8, b.dead + 40, b.gate + 20, b.cold + 10, b.cold + 30, b.cold + 56,
                b.wisps + 10, b.wisps + 30, b.wisps + 55, b.wisps + 80, b.allow + 10, b.allow + 28, b.see + 6, b.see + 30, b.see + 56, b.fade - 10, b.fade + 20});
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid helvar watcher");
            return true;
        });
        AutoShot.waitScene(HelvarBeats.WATCHER);
        AutoShot.wait(40);
    }

    /** The Paladin's End: the Watcher's stage, shot at each beat. */
    private static void paladinEnd() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s 0 -60 0 0 0");
            return true;
        });
        AutoShot.wait(100);
        HelvarBeats.Paladin b = new HelvarBeats.Paladin();
        AutoShot.shots(HelvarBeats.PALADIN, new int[]{4, 30, 55, b.castle + 30, b.armour + 20, b.seal + 2, b.seal + 12, b.turn + 10, b.turn + 30, b.drop + 4, b.drop + 20,
                b.back + 20, b.killed - 10, b.killed + 20, b.page + 20, b.name + 20, b.name + 45, b.next + 2, b.next + 25, b.fade - 4, b.fade + 20});
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid helvar paladin");
            return true;
        });
        AutoShot.waitScene(HelvarBeats.PALADIN);
        AutoShot.wait(40);
    }

    /**
     * The War Tableau, and its panorama: a still of each face of a cube (Minecraft's own panorama order: front, right, back, left, up,
     * down; 90 degrees across) from the viewer's mound, taken one tick apart. {@code tools/stitch_panorama.py} makes the one picture.
     */
    private static void tableau() {
        float[] base = {0};
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "execute in minecraft:the_nether run tp @s 0.5 40 0.5 0 0");
            return true;
        });
        AutoShot.wait(160);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute in minecraft:the_nether run groid helvar tableau");
            return true;
        });
        AutoShot.wait(8);
        // a spectator is not admitted to a scene: so only once it has them (the scene is theirs from then on)
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode spectator");
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            base[0] = p.getYRot();
            mc.options.hideGui = true;
            mc.options.fov().set(70);
            AutoShot.cmd(p, String.format("tp @s ~ ~ ~ %.1f %d", base[0] + 0, -3));
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "tableau_0_throne.png");
            mc.options.fov().set(30);
            AutoShot.cmd(p, String.format("tp @s ~ ~ ~ %.1f %d", base[0] + 0, 0));
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "tableau_1_helvar.png");
            mc.options.fov().set(70);
            AutoShot.cmd(p, String.format("tp @s ~ ~ ~ %.1f %d", base[0] + 180, 5));
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "tableau_2_behind.png");
            mc.options.fov().set(60);
            AutoShot.cmd(p, "tp @s 22.5 40 30.5 90 5");
            return true;
        });
        AutoShot.wait(12);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "tableau_3_side.png");
            mc.options.fov().set(90);
            AutoShot.cmd(p, String.format("execute in minecraft:the_nether run tp @s 0.5 42 0.5 %.1f 0", base[0]));
            return true;
        });
        AutoShot.wait(12);
        // the cube
        float[][] faces = {{0, 0}, {90, 0}, {180, 0}, {270, 0}, {0, -90}, {0, 90}};
        for (int i = 0; i < faces.length; i++) {
            int k = i;
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, String.format("tp @s ~ ~ ~ %.1f %.1f", base[0] + faces[k][0], faces[k][1]));
                return true;
            });
            AutoShot.wait(6);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "panorama_" + k + ".png");
                return true;
            });
        }
        AutoShot.wait(20);
    }

    /** Every other tick (video frames at 10 a second). */
    private static int[] every(int end) {
        int[] t = new int[end / 2 + 1];
        for (int i = 0; i < t.length; i++) t[i] = i * 2;
        return t;
    }

    /**
     * {@code helvarfight}: his fight's moves forced one by one ({@code /groid helvar fight <move>}), with stills and the fight's state in the
     * log: his dead rising, "Hold still.", the Clerk, the candles' edict, his second life's banners and their fall, the column, a fallen
     * player's Kept, and the Echo sinking and standing up behind you.
     */
    private static void fight() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule sendCommandFeedback false");
            AutoShot.cmd(p, "groid helvar fight start");
            // hurt enough to show on the hearts (his attacks land), never enough to die of in a run
            AutoShot.cmd(p, "effect clear @s minecraft:resistance");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 2 true");
            AutoShot.cmd(p, "effect give @s minecraft:health_boost 100000 9 true");
            AutoShot.cmd(p, "effect give @s minecraft:instant_health 1 9 true");
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            if (at == null) return true;
            Vec3 stand = at.add(front().scale(16));
            AutoShot.cmd(p, String.format("execute in minecraft:overworld run tp @s %.2f %.2f %.2f facing %.2f %.2f %.2f", stand.x, at.y, stand.z, at.x, at.y + 2, at.z));
            return true;
        });
        move("status", 40);
        // Lord of the Nether
        move("candles", 10, 30, 60);
        move("candlefall", 15, 30, 45);
        move("pillars", 10, 20, 34);
        move("fissure", 4, 10);
        move("open", 5, 20, 60);
        // Undead
        move("second", 40);
        move("muster", 20, 40);
        move("legion", 10, 30, 40, 60);
        move("banners", 20, 60);
        move("open", 5, 20);
        move("clerk", 20);
        move("half", 20, 60);
        move("kept", 30);
        // the Echo
        move("echo", 40);
        move("grab", 10, 30, 52);
        move("grasp", 12, 26);
        move("sink", 10, 25, 34);
        move("souls", 5);
        move("nova", 20, 50, 66, 74);
        move("blades", 6, 14);
        move("lance", 4, 10);
        move("status", 20);
    }

    /** {@code helvarecho}: the Echo's body (his soul: bones under his helmet) from four sides, still, and then in his own blows. */
    private static void echoLook() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule sendCommandFeedback false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "groid helvar fight echo");
            return true;
        });
        AutoShot.wait(40);
        String[] side = {"front", "left", "back", "right", "high"};
        double[][] at = {{0, 2.5, 8}, {8, 2.5, 0}, {0, 2.5, -8}, {-8, 2.5, 0}, {3, 7, 6}};
        for (int i = 0; i < side.length; i++) {
            int k = i;
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, String.format("execute at @e[type=block_factorys_bosses:underworld_knight,limit=1,sort=nearest] run tp @s ~%.1f ~%.1f ~%.1f facing entity @e[type=block_factorys_bosses:underworld_knight,limit=1,sort=nearest] eyes",
                        at[k][0], at[k][1], at[k][2]));
                return true;
            });
            AutoShot.wait(8);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "cine_helvarecho_" + side[k] + ".png");
                return true;
            });
            AutoShot.wait(4);
        }
    }

    private static int moves;

    private static void move(String m, int... shots) {
        int n = ++moves;
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "effect give @s minecraft:instant_health 1 9 true");
            AutoShot.cmd(p, "groid helvar fight " + m);
            return true;
        });
        int t = 0;
        for (int k : shots) {
            AutoShot.wait(k - t);
            t = k;
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "tp @s ~ ~ ~ facing entity @e[type=block_factorys_bosses:underworld_knight,limit=1,sort=nearest] feet");
                return true;
            });
            AutoShot.step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] fight {} +{}: health {}", m, k, p.getHealth());
                AutoShot.grab(mc, String.format("cine_helvarfight_%02d_%s_%03d.png", n, m, k));
                AutoShot.cmd(p, "groid helvar fight status");
                return true;
            });
        }
    }

    private static Vec3 front() {
        return Vec3.directionFromRotation(0, yaw);
    }

    /** A still from {@code eye(f, r)} looking at {@code look(f, r)} ({@code f} his front, {@code r} his right), positions worked out once he is found. */
    private static void view(String name, java.util.function.BiFunction<Vec3, Vec3, Vec3[]> where) {
        AutoShot.step((mc, p) -> {
            if (at == null) return true;
            Vec3 f = front(), r = new Vec3(-f.z, 0, f.x);
            Vec3[] e = where.apply(f, r);
            AutoShot.cmd(p, String.format("execute in minecraft:overworld run tp @s %.2f %.2f %.2f facing %.2f %.2f %.2f", e[0].x, e[0].y - 1.62, e[0].z, e[1].x, e[1].y, e[1].z));
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            if (at != null) AutoShot.grab(mc, "cine_helvar_" + name + ".png");
            return true;
        });
    }

    private static void scout() {
        view("scout_front30", (f, r) -> new Vec3[]{at.add(f.scale(30)).add(0, 4, 0), at.add(0, 5, 0)});
        view("scout_high20", (f, r) -> new Vec3[]{at.add(f.scale(18)).add(0, 17.5, 0), at.add(0, 3, 0)});
        view("scout_side", (f, r) -> new Vec3[]{at.add(f.scale(6)).add(r.scale(17)).add(0, 17.5, 0), at.add(0, 3, 0)});
        view("scout_over", (f, r) -> new Vec3[]{at.add(f.scale(4)).add(0, 17.5, 0), at.add(f.scale(1.5))});
        view("scout_hall", (f, r) -> new Vec3[]{at.add(f.scale(60)).add(0, 12, 0), at.add(0, 4, 0)});
        view("scout_back", (f, r) -> new Vec3[]{at.add(f.scale(-3)).add(0, 17.5, 0), at.add(f.scale(40))});
        view("scout_door", (f, r) -> new Vec3[]{at.add(f.scale(85)).add(0, 4, 0), at.add(f.scale(100)).add(0, 4, 0)});
        // Block Factory's own intro: walk in, a frame a second
        AutoShot.step((mc, p) -> {
            if (at == null) return true;
            Vec3 stand = at.add(front().scale(13));
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, String.format("execute in minecraft:overworld run tp @s %.2f %.2f %.2f facing %.2f %.2f %.2f", stand.x, at.y, stand.z, at.x, at.y + 4, at.z));
            return true;
        });
        for (int i = 0; i < 21; i++) {
            int k = i;
            AutoShot.wait(20);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, String.format("cine_helvar_bfb_%02d.png", k));
                return true;
            });
        }
    }
}
