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
     * Reign of Helvar's opening, part by part ({@code helvaropening}: all of them; {@code helvaropening<part>}: one), on flat ground at
     * midnight, the Nether part in the flat Nether; a still at the middle of each cut (song ticks, made the part's own).
     */
    private static void opening(String only) {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "gamemode survival");
            return true;
        });
        // the flat Nether is made on the first trip there and holds the server for minutes: make it now, before anything is filmed
        if (only.isEmpty() || java.util.Arrays.asList(only.split("_")).contains("nether")) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "execute in minecraft:the_nether run tp @s 0.5 33 0.5 0 0");
                return true;
            });
            int[] warm = {-1};
            AutoShot.step((mc, p) -> {
                if (!p.level().dimension().location().toString().equals("minecraft:the_nether") || !p.onGround()) return false;
                if (warm[0] < 0) warm[0] = AutoShot.now();
                return AutoShot.now() - warm[0] > 200;
            });
        }
        float b = com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.BEAT, g0 = com.groid.cinematics.compat.bfb.helvar.client.OpeningKit.GRID0;
        java.util.function.IntFunction<Integer> beat = n -> Math.round(g0 + n * b * 0.5F);
        for (var part : com.groid.cinematics.compat.bfb.helvar.HelvarOpening.Part.values()) {
            if (part == com.groid.cinematics.compat.bfb.helvar.HelvarOpening.Part.FULL) continue;
            String name = part.name().toLowerCase(java.util.Locale.ROOT);
            if (!only.isEmpty() && !java.util.Arrays.asList(only.split("_")).contains(name)) continue;
            List<Integer> song = new ArrayList<>();
            switch (part) {
                case THRONE -> song.addAll(List.of(20, 70, 110, 160, 207, 222, 260, 296, 306, 312));
                case NETHER, OVERWORLD -> { for (int h : new int[]{2, 6, 10, 14, 17, 19, 22, 28, 34, 38, 41, 43, 46, 52, 58, 62, 65, 67}) song.add(beat.apply(h)); }
                case PLAYERS -> {
                    for (int slot = 0; slot < 4; slot += 3) for (int u : new int[]{9, 22, 31, 40, 52, 62, 77, 92}) song.add(Math.round(622 + slot * 101.25F + u));
                }
                default -> {
                    for (int h : new int[]{162, 170, 178, 186, 194, 202, 216, 232, 240, 248, 256, 264, 274, 290, 302, 310, 318, 330}) song.add(beat.apply(h));
                    song.addAll(List.of(1385, 1405, 1430, 1450, 1470, 1500, 1520, 1540, 1555));
                }
            }
            int[] ticks = song.stream().mapToInt(x -> x - part.from).filter(x -> x >= 0 && x < part.length()).toArray();
            AutoShot.shots(part.key(), ticks);
            if (part == com.groid.cinematics.compat.bfb.helvar.HelvarOpening.Part.THRONE) {
                // in his own hall: the arena placed, him waiting on his dais, the operator well down the aisle looking at him
                arena();
                AutoShot.step((mc, p) -> {
                    if (at == null) return true;
                    Vec3 stand = at.add(front().scale(30));
                    AutoShot.cmd(p, String.format("execute in minecraft:overworld run tp @s %.2f %.2f %.2f facing %.2f %.2f %.2f", stand.x, at.y, stand.z, at.x, at.y + 4, at.z));
                    return true;
                });
                AutoShot.wait(80);
                // the real Helvar waiting on his dais, from where the operator stands: what the scene's own must match
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, "cine_helvar_opening_real.png");
                    return true;
                });
                AutoShot.wait(5);
                AutoShot.step((mc, p) -> {
                    AutoShot.cmd(p, "groid helvar opening throne");
                    return true;
                });
                AutoShot.waitScene(part.key());
                AutoShot.wait(30);
                continue;
            }
            String dim = part == com.groid.cinematics.compat.bfb.helvar.HelvarOpening.Part.NETHER ? "minecraft:the_nether" : "minecraft:overworld";
            String y = part == com.groid.cinematics.compat.bfb.helvar.HelvarOpening.Part.NETHER ? "40" : "-60";
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "execute in " + dim + " run tp @s 0.5 " + y + " 0.5 0 0");
                return true;
            });
            // the first trip to a dimension can hold the server for a minute while it is made: on only once the server has them there, landed
            int[] seen = {-1};
            AutoShot.step((mc, p) -> {
                if (!p.level().dimension().location().toString().equals(dim) || !p.onGround()) return false;
                if (seen[0] < 0) seen[0] = AutoShot.now();
                return AutoShot.now() - seen[0] > 140;
            });
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid helvar opening " + name + " here");
                return true;
            });
            AutoShot.waitScene(part.key());
            AutoShot.wait(30);
        }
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
