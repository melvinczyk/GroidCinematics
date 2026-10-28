package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBeats;
import com.groid.cinematics.cinema.dev.AutoShot;

/**
 * Dev: AutoShot's Tremorzilla modes. {@code tremor}: its scenes on land, filmed as a viewer: it rises (walks in), the Ultra scene, its
 * death, the Drowned Father's eyes, then the meltdown and the blast from far out. {@code tremorsea}: the sea scene, in a basin of water
 * built on the flat world. {@code tremormoves}: every move played off {@code /groid tremor move} at a stand-in, from spots that follow it.
 */
public final class TremorShots {
    private static final int X = 2000, Y = 3, Z = 2000;
    /** The flat world's floor (1.20 superflat stands at -60). */
    private static final int G = -61;
    private static final String TZ = "@e[type=alexscaves:tremorzilla,limit=1]";

    private TremorShots() {}

    private static int[] every(int from, int to, int gap) {
        int n = Math.max(1, (to - from) / gap + 1);
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = from + i * gap;
        return a;
    }

    public static void plan() {
        setup();
        AutoShot.wait(30);
        TremorBeats.Wake w = new TremorBeats.Wake();
        AutoShot.shots(TremorBeats.WAKE, every(10, w.end - 4, 16));
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (G + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.waitScene(TremorBeats.WAKE);
        AutoShot.wait(20);
        TremorBeats.Ultra u = new TremorBeats.Ultra();
        AutoShot.shots(TremorBeats.ULTRA, every(4, u.end - 4, 12));
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute at " + TZ + " run tp @s ~ ~ ~48 180 5");
            AutoShot.cmd(p, "groid tremor hp 30");
            return true;
        });
        AutoShot.waitScene(TremorBeats.ULTRA);
        AutoShot.wait(20);
        death();
    }

    /** It is killed where it stands: its death, the eyes, the meltdown and the blast. */
    private static void death() {
        TremorBeats.Death d = new TremorBeats.Death();
        AutoShot.shots(TremorBeats.DEATH, every(2, d.end - 2, 12));
        TremorBeats.Awaken a = new TremorBeats.Awaken();
        AutoShot.shots(TremorBeats.AWAKEN, every(20, a.end - 4, 12));
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute at " + TZ + " run tp @s ~ ~ ~48 180 5");
            AutoShot.cmd(p, "groid tremor death");
            return true;
        });
        AutoShot.waitScene(TremorBeats.DEATH);
        AutoShot.waitScene(TremorBeats.AWAKEN);
        // the meltdown, from far out (as a spectator, so the blast films and does not end the run)
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "execute at " + TZ + " run tp @s ~110 ~45 ~110 facing ~ ~10 ~");
            return true;
        });
        int[] n = {0};
        for (int i = 0; i < 26; i++) grabAfter(n, 20);
    }

    /**
     * {@code tremorsea}: a basin of water 160 across and 36 deep built on the flat floor, the player on a pillar at its edge, and one
     * summoned on its bottom as if it had come up out of the deep ocean.
     */
    public static void seaPlan() {
        setup();
        int r = 80, top = G + 36;
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "tp @s " + X + " " + (top + 4) + " " + (Z + 70));
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            // walled, so the water stands instead of pouring out over the flat world (and an island of land on its west side)
            int w0 = X - r - 1, w1 = X + r, z0 = Z - r - 1, z1 = Z + r, y1 = top + 2;
            AutoShot.cmd(p, "fill " + w0 + " " + (G + 1) + " " + z0 + " " + w1 + " " + y1 + " " + z0 + " minecraft:stone");
            AutoShot.cmd(p, "fill " + w0 + " " + (G + 1) + " " + z1 + " " + w1 + " " + y1 + " " + z1 + " minecraft:stone");
            AutoShot.cmd(p, "fill " + w0 + " " + (G + 1) + " " + z0 + " " + w0 + " " + y1 + " " + z1 + " minecraft:stone");
            AutoShot.cmd(p, "fill " + w1 + " " + (G + 1) + " " + z0 + " " + w1 + " " + y1 + " " + z1 + " minecraft:stone");
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            for (int x = X - r; x < X + r; x += 16)
                for (int y = G + 1; y <= top; y += 12)
                    AutoShot.cmd(p, "fill " + x + " " + y + " " + (Z - r) + " " + (x + 15) + " " + Math.min(top, y + 11) + " " + (Z + r) + " minecraft:water");
            AutoShot.cmd(p, "fill " + (X - 1) + " " + (G + 1) + " " + (Z + 49) + " " + (X + 1) + " " + (top + 1) + " " + (Z + 51) + " minecraft:stone");
            for (int y = G + 1; y <= top + 1; y += 10)
                AutoShot.cmd(p, "fill " + (X - r) + " " + y + " " + (Z - 16) + " " + (X - r + 24) + " " + Math.min(top + 1, y + 9) + " " + (Z + 16) + " minecraft:stone");
            return true;
        });
        // the fills run one after another on the server: let them finish
        AutoShot.wait(1800);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (top + 2) + " " + (Z + 50) + ".5 180 5");
            AutoShot.cmd(p, "gamemode survival");
            return true;
        });
        AutoShot.wait(30);
        TremorBeats.Sea s = new TremorBeats.Sea();
        AutoShot.shots(TremorBeats.SEA, every(10, s.end - 4, 14));
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (G + 1) + " " + Z + ".5 {ForgeData:{GroidTzSea:1b}}");
            return true;
        });
        AutoShot.waitScene(TremorBeats.SEA);
        AutoShot.wait(40);
        GroidCinematics.LOG.info("[autoshot] tremor sea filmed");
    }

    /**
     * {@code tremorswim}, after the sea scene in the basin: it hunts the player, who is moved from pillar to pillar across the water so
     * it must turn and chase; the camera stays with the player, turned on it. Its position, speed and swimming are logged each frame.
     */
    public static void swimPlan() {
        int top = G + 36, r = 80;
        // the server runs behind the client here (the basin, the size of it): let the scene finish there first
        AutoShot.wait(400);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "effect give @s minecraft:water_breathing 100000 0 true");
            return true;
        });
        int[] n = {0};
        // in the water off the east side (it hunts them through the water), then up on the island (land: it must climb out after them)
        String[] pillars = {(X + 60) + ".5 " + (top - 3) + " " + (Z - 30) + ".5", (X - r + 12) + ".5 " + (top + 3) + " " + Z + ".5", X + ".5 " + (top + 2) + " " + (Z + 50) + ".5"};
        for (String at : pillars) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "tp @s " + at);
                return true;
            });
            for (int i = 0; i < 14; i++) {
                AutoShot.step((mc, p) -> {
                    AutoShot.cmd(p, "execute as @s at @s run tp @s ~ ~ ~ facing entity " + TZ + " eyes");
                    var tz = mc.level == null ? null : java.util.stream.StreamSupport.stream(mc.level.entitiesForRendering().spliterator(), false)
                            .filter(e -> e instanceof com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity).findFirst().orElse(null);
                    if (tz instanceof com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity t)
                        GroidCinematics.LOG.info("[autoshot] swim frame {} at {} {} {} speed {} swimming {} amount {} pitch {}", n[0], Math.round(t.getX()), Math.round(t.getY()), Math.round(t.getZ()),
                                String.format("%.2f", t.getDeltaMovement().length()), t.isTremorzillaSwimming(), String.format("%.2f", t.getSwimAmount(1F)), Math.round(t.getXRot()));
                    return true;
                });
                grabAfter(n, 14);
            }
        }
    }

    /** {@code tremormoves}: its moves, each played now at an iron golem it cannot hurt, framed from spots that follow it. */
    public static void movesPlan() {
        setup();
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (G + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.waitScene(TremorBeats.WAKE);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "summon minecraft:iron_golem " + X + ".5 " + (G + 1) + " " + (Z + 30) + ".5 {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b}");
            return true;
        });
        AutoShot.wait(20);
        int[] n = {0};
        // its hitboxes (the legs' own, the tail parts) with the game's (F3+B)
        AutoShot.step((mc, p) -> {
            mc.getEntityRenderDispatcher().setRenderHitBoxes(true);
            return true;
        });
        film(n, "~48 ~14 ~6", 4, 4);
        move(n, "quake", "~-55 ~22 ~30", 6, 12);
        move(n, "rake", "~50 ~30 ~-20", 8, 12);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor topple");
            return true;
        });
        film(n, "~40 ~12 ~30", 10, 8);
        AutoShot.step((mc, p) -> {
            mc.getEntityRenderDispatcher().setRenderHitBoxes(false);
            return true;
        });
        AutoShot.wait(100);
        move(n, "tail", "~52 ~20 ~18", 6, 7);
        move(n, "stomp", "~-49 ~15 ~24", 6, 7);
        move(n, "roar", "~14 ~30 ~63", 6, 11);
        move(n, "rush", "~66 ~25 ~0", 6, 10);
        move(n, "beam", "~-63 ~35 ~42", 10, 18);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor hp 60");
            return true;
        });
        film(n, "~45 ~25 ~50", 6, 18);
        AutoShot.wait(40);
        move(n, "grab", "~38 ~30 ~31", 6, 12);
        move(n, "volley", "~-40 ~40 ~50", 8, 10);
        move(n, "beam", "~63 ~30 ~-28", 10, 18);
        GroidCinematics.LOG.info("[autoshot] tremor moves filmed");
    }

    /**
     * Dev: AutoShot's {@code tremorhard} mode: the harder fight's breath. A target that will not stand still (a horse, running), the
     * snap and the tracked beam on it in the green, then two thirds health (the ash), and the cross and the snap again.
     */
    public static void hardPlan() {
        setup();
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (G + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.waitScene(TremorBeats.WAKE);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "summon minecraft:iron_golem " + X + ".5 " + (G + 1) + " " + (Z + 34) + ".5 {Invulnerable:1b,PersistenceRequired:1b}");
            return true;
        });
        AutoShot.wait(20);
        int[] n = {0};
        move(n, "snap", "~-50 ~30 ~45", 6, 10);
        move(n, "beam", "~55 ~30 ~40", 8, 14);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor hp 60");
            return true;
        });
        film(n, "~45 ~25 ~50", 15, 8);
        move(n, "cross", "~0 ~45 ~70", 5, 14);
        move(n, "snap", "~-50 ~30 ~45", 5, 10);
        GroidCinematics.LOG.info("[autoshot] tremor hard filmed");
    }

    /**
     * Dev: AutoShot's {@code dagonhard} mode: Dagonzilla's moves of ours. The rake in its first form, half health (it evolves where it
     * stands: the dark, the rings), then the eruption, the hunt and the Evolved rake, at an iron golem 60 blocks off.
     */
    /**
     * {@code dagonpace}: a real fight on the flat, each form in turn, the player (unhurtable, survival) standing off at 40 blocks: the
     * log says each beam of its own and each move of ours ({@code [dagon]}), so how often it breathes can be counted.
     */
    public static void dagonPacePlan() {
        setup();
        for (String id : new String[]{"benstitans:dagonzilla", "benstitans:dagonzillaevolved"}) {
            AutoShot.step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] dagon pace {}", id);
                AutoShot.cmd(p, "kill @e[type=#groidcinematics:dagonzillas]");
                AutoShot.cmd(p, "summon " + id + " " + X + ".5 " + (G + 1) + " " + Z + ".5 {Rotation:[0f,0f]}");
                AutoShot.cmd(p, "gamemode survival");
                AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 255 true");
                AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 255 true");
                return true;
            });
            for (int i = 0; i < 15; i++) {
                AutoShot.step((mc, p) -> {
                    AutoShot.cmd(p, "tp @s " + X + ".5 " + (G + 1) + " " + (Z + 40) + ".5 180 0");
                    return true;
                });
                AutoShot.wait(100);
            }
        }
    }

    public static void dagonHardPlan() {
        setup();
        String dz = "@e[type=#groidcinematics:dagonzillas,limit=1]";
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon benstitans:dagonzilla " + X + ".5 " + (G + 1) + " " + Z + ".5 {Rotation:[0f,0f]}");
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "summon minecraft:iron_golem " + X + ".5 " + (G + 1) + " " + (Z + 60) + ".5 {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b}");
            return true;
        });
        AutoShot.wait(60);
        int[] n = {0};
        // its drawn body, then its hitboxes on it (F3+B): side on, then from behind for the tail
        dagonFilm(n, dz, "~70 ~20 ~-10", 4, 1, "~ ~20 ~-10");
        dagonFilm(n, dz, "~45 ~50 ~-80", 4, 1, "~ ~15 ~-20");
        hitboxes(true);
        dagonFilm(n, dz, "~70 ~20 ~-10", 4, 1, "~ ~20 ~-10");
        dagonFilm(n, dz, "~45 ~50 ~-80", 4, 1, "~ ~15 ~-20");
        // the beam from its jaw, side on
        dagonMove(n, dz, "rake", "~110 ~40 ~25", 6, 10, "~ ~35 ~25");
        hitboxes(false);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid dagon hp 49");
            return true;
        });
        dagonFilm(n, dz, "~120 ~80 ~150", 6, 12, "~ ~20 ~30");
        AutoShot.wait(60);
        hitboxes(true);
        dagonFilm(n, dz, "~100 ~30 ~0", 10, 2, "~ ~30 ~");
        dagonFilm(n, dz, "~45 ~60 ~-90", 10, 2, "~ ~20 ~-20");
        hitboxes(false);
        dagonMove(n, dz, "erupt", "~-75 ~35 ~55", 5, 20, "~ ~5 ~25");
        dagonMove(n, dz, "hunt", "~75 ~40 ~55", 6, 16, "~ ~5 ~30");
        dagonMove(n, dz, "rake", "~110 ~40 ~25", 6, 12, "~ ~35 ~25");
        GroidCinematics.LOG.info("[autoshot] dagon hard filmed");
    }

    private static void hitboxes(boolean on) {
        AutoShot.step((mc, p) -> {
            mc.getEntityRenderDispatcher().setRenderHitBoxes(on);
            mc.gui.getChat().clearMessages(false);
            return true;
        });
    }

    private static void dagonMove(int[] n, String dz, String move, String at, int gap, int count, String look) {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid dagon move " + move);
            return true;
        });
        dagonFilm(n, dz, at, gap, count, look);
        AutoShot.wait(40);
    }

    /** Frames from {@code at} (relative to it), looking at {@code look} (relative to it too). */
    private static void dagonFilm(int[] n, String dz, String at, int gap, int count, String look) {
        for (int i = 0; i < count; i++) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "execute at " + dz + " run tp @s " + at + " facing " + look);
                return true;
            });
            final String name = "dagon_" + String.format("%03d", n[0]++) + ".png";
            AutoShot.wait(gap);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
    }

    /** The stone floor at 2000 -61 2000, noon, and the player in survival 50 blocks south of its middle. */
    private static void setup() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamerule mobGriefing false");
            AutoShot.cmd(p, "gamerule sendCommandFeedback false");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + X + " " + (G + 1) + " " + Z);
            return true;
        });
        AutoShot.wait(260);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "fill " + (X - 48) + " " + G + " " + (Z - 48) + " " + (X + 48) + " " + G + " " + (Z + 48) + " minecraft:stone");
            AutoShot.cmd(p, "fill " + (X - 48) + " " + (G + 1) + " " + (Z - 48) + " " + (X + 48) + " " + (G + 40) + " " + (Z + 48) + " minecraft:air");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (G + 1) + " " + (Z + 50) + ".5 180 5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            return true;
        });
        AutoShot.wait(30);
    }

    /**
     * Dev: AutoShot's {@code tremoregg} mode: the player sets a Tremorzilla egg down on the floor in front of them (a real placement, so
     * the summoning sees it), the egg cracks and bursts (frames {@code tremor_*}), and the boss's rise plays.
     */
    public static void eggPlan() {
        setup();
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "item replace entity @s weapon.mainhand with alexscaves:tremorzilla_egg");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (G + 1) + " " + (Z + 6) + ".5 180 40");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            net.minecraft.core.BlockPos floor = new net.minecraft.core.BlockPos(X, G, Z + 3);
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(floor).add(0, 0.5, 0), net.minecraft.core.Direction.UP, floor, false);
            var r = mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
            GroidCinematics.LOG.info("[autoshot] egg set down: {}", r);
            return true;
        });
        int[] n = {0};
        for (int i = 0; i < 6; i++) grabAfter(n, 14);
        TremorBeats.Wake w = new TremorBeats.Wake();
        AutoShot.shots(TremorBeats.WAKE, every(10, w.end - 4, 24));
        AutoShot.waitScene(TremorBeats.WAKE);
        AutoShot.wait(20);
        GroidCinematics.LOG.info("[autoshot] tremor egg filmed");
    }

    /** Dev: AutoShot's {@code tremorawaken} mode: summoned, then killed at once: its death, the eyes, the meltdown and the blast. */
    public static void awakenPlan() {
        setup();
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (G + 1) + " " + Z + ".5");
            return true;
        });
        AutoShot.waitScene(TremorBeats.WAKE);
        AutoShot.wait(20);
        death();
        GroidCinematics.LOG.info("[autoshot] tremor awaken filmed");
    }

    /** Dev: AutoShot's {@code dagon} mode: Dagonzilla (Ben's Titans) summoned on the floor and filmed from four sides, as a spectator. */
    public static void dagonPlan() {
        setup();
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon benstitans:dagonzilla " + X + ".5 " + (G + 1) + " " + Z + ".5");
            AutoShot.cmd(p, "gamemode spectator");
            return true;
        });
        AutoShot.wait(60);
        int[] n = {0};
        String dz = "@e[type=benstitans:dagonzilla,limit=1]";
        AutoShot.step((mc, p) -> {
            mc.getEntityRenderDispatcher().setRenderHitBoxes(true);
            return true;
        });
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "execute at " + dz + " run tp @s ~70 ~20 ~10 facing ~ ~12 ~");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "dagon_hitbox.png");
            AutoShot.cmd(p, "groid dagon topple");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "dagon_down.png");
            mc.getEntityRenderDispatcher().setRenderHitBoxes(false);
            return true;
        });
        String[] at = {"~0 ~30 ~140", "~140 ~40 ~0", "~-100 ~20 ~-100", "~0 ~120 ~10", "~0 ~12 ~60"};
        for (String where : at) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "execute at " + dz + " run tp @s " + where + " facing ~ ~30 ~");
                return true;
            });
            AutoShot.wait(30);
            final String name = "dagon_" + String.format("%02d", n[0]++) + ".png";
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
        GroidCinematics.LOG.info("[autoshot] dagon filmed");
    }

    /** One move, played now, framed from {@code at} (relative to it, aimed at its middle), a frame every {@code gap} ticks. */
    private static void move(int[] n, String move, String at, int gap, int count) {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor move " + move);
            return true;
        });
        film(n, at, gap, count);
        AutoShot.wait(40);
    }

    private static void film(int[] n, String at, int gap, int count) {
        for (int i = 0; i < count; i++) {
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "execute at " + TZ + " run tp @s " + at + " facing ~ ~22 ~");
                return true;
            });
            grabAfter(n, gap);
        }
    }

    private static void grabAfter(int[] n, int gap) {
        final String name = "tremor_" + String.format("%03d", n[0]++) + ".png";
        AutoShot.wait(gap);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, name);
            return true;
        });
    }

    /** Dev: AutoShot's {@code tremorwalk} mode: it walks at a player standing 60 blocks off, a frame every 10 ticks, for its steps. */
    public static void walkPlan() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + X + " " + (Y + 1) + " " + Z);
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "fill " + (X - 48) + " " + Y + " " + (Z - 48) + " " + (X + 48) + " " + Y + " " + (Z + 48) + " minecraft:stone");
            AutoShot.cmd(p, "tp @s " + X + ".5 " + (Y + 1) + " " + (Z + 40) + ".5 180 -5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (Y + 1) + " " + (Z - 30) + ".5");
            return true;
        });
        AutoShot.waitScene(TremorBeats.WAKE);
        // side on, its hitboxes shown (the legs' own boxes should stay on its feet)
        AutoShot.step((mc, p) -> {
            mc.getEntityRenderDispatcher().setRenderHitBoxes(true);
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "tp @s " + (X + 34) + ".5 " + (Y + 8) + " " + Z + ".5 90 10");
            AutoShot.cmd(p, "summon minecraft:iron_golem " + X + ".5 " + (Y + 1) + " " + (Z + 44) + ".5 {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b}");
            AutoShot.cmd(p, "execute as @e[type=alexscaves:tremorzilla] run data merge entity @s {}");
            return true;
        });
        for (int i = 0; i < 30; i++) {
            final String name = "tremorwalk_" + String.format("%02d", i);
            AutoShot.wait(8);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
        GroidCinematics.LOG.info("[autoshot] tremor walk filmed");
    }

    /** Dev: AutoShot's {@code tremorside} mode: it walks past a creative player at its feet, seen from the side, with stands in its path. */
    public static void sidePlan() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s " + X + " " + (Y + 1) + " " + Z);
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "fill " + (X - 48) + " " + Y + " " + (Z - 48) + " " + (X + 48) + " " + Y + " " + (Z + 48) + " minecraft:stone");
            AutoShot.cmd(p, "tp @s " + (X + 46) + ".5 " + (Y + 1) + " " + (Z + 5) + ".5 90 -2");
            for (int dx = -9; dx <= 9; dx += 3) AutoShot.cmd(p, "summon minecraft:armor_stand " + (X + dx) + ".5 " + (Y + 1) + " " + (Z + 12) + ".5");
            AutoShot.cmd(p, "summon alexscaves:tremorzilla " + X + ".5 " + (Y + 1) + " " + (Z - 40) + ".5");
            return true;
        });
        AutoShot.waitScene(TremorBeats.WAKE);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid tremor walkto " + X + " " + (Z + 40));
            return true;
        });
        for (int i = 0; i < 70; i++) {
            final String name = "tremorside_" + String.format("%02d", i);
            AutoShot.wait(4);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, name);
                return true;
            });
        }
        GroidCinematics.LOG.info("[autoshot] tremor side filmed");
    }

}
