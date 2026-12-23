package com.groid.cine.client.dev;

import com.groid.cine.CinematicEngine;
import com.groid.cine.client.Cam;
import com.groid.cine.client.CineFx;
import com.groid.cine.client.CineScript;
import com.groid.cine.client.ClientScenes;
import com.groid.cine.client.CineSound;
import com.groid.cine.client.SceneCtx;
import com.groid.cine.client.Shot;
import com.groid.cine.client.Storyboard;
import com.groid.cine.scene.ActiveScene;
import com.groid.cine.scene.SceneManager;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.event.sound.PlaySoundSourceEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Dev tool, off unless the client runs with -Dcine.bench ({@code ./gradlew runEngineClient -Pcinebench}): films a few small scenes in a flat world,
 * measures what a viewer would feel and logs it ({@code [bench] ...}), then quits. What it measures: how evenly the lens and the roll move from
 * frame to frame, what the engine costs a frame when a shot is walled in, how long after its cue a sound is first heard, and whether picture
 * and sound agree after the game has hung, what a crowd costs when those behind the camera are left out, and how soon a place far away is there.
 */
@Mod.EventBusSubscriber(modid = CinematicEngine.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class CineBench {
    private static final boolean ON = System.getProperty("cine.bench") != null;
    private static final String WORLD = "cine_bench";
    private static final com.sun.management.ThreadMXBean MEM = (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();
    /** Long vanilla sounds nothing has played yet, a different one for each cue. */
    private static final String[] SOUNDS = {"minecraft:entity.wither.death", "minecraft:entity.ender_dragon.death", "minecraft:block.end_portal.spawn",
            "minecraft:entity.wither.spawn", "minecraft:item.goat_horn.sound.0", "minecraft:item.goat_horn.sound.3"};
    private static final String LONG = "minecraft:item.goat_horn.sound.6";

    private static boolean asked;
    private static int wait, next;
    private static String playing;
    private static ActiveScene scene;
    private static boolean hung, readied;
    private static int whole;
    private static final String only = System.getProperty("cine.bench", "");

    /** Cue -> when it was asked for, and the scene time it was asked at. */
    private static final Map<String, long[]> CUED = new ConcurrentHashMap<>();
    private static final List<String> HEARD = java.util.Collections.synchronizedList(new ArrayList<>());
    private static final List<double[]> FRAMES = new ArrayList<>();
    private static long t0, m0, spent, allotted;
    private static float fov, roll;

    private CineBench() {}

    private static void register() {
        // a zoom with a roll, eased between ticks
        ClientScenes.register("bench_zoom", () -> Storyboard.of().shot(0, 100, "zoom", (c, k, t) ->
                new Shot(c.at(12 - 6 * k, 3, 3), c.anchor.add(0, 2, 0), 80 - 50 * k, 30 * k, false, true)));
        // indoors and walled in on every side: the search for a clear view finds none
        ClientScenes.register("bench_wall", () -> new Storyboard() {
            @Override
            public Shot shot(SceneCtx c) { return frameShot(c, 0); }

            @Override
            public Shot frameShot(SceneCtx c, float partial) {
                float a = c.time(partial) * 0.01F;
                return new Shot(c.anchor.add(Math.cos(a) * 9, 4, Math.sin(a) * 9), c.anchor.add(0, 2, 0), 60, 0, false, false, true);
            }
        });
        Storyboard s = Storyboard.of().preload(p -> p.sounds(SOUNDS));
        for (int i = 0; i < SOUNDS.length; i++) {
            String id = SOUNDS[i];
            s.at(10 + i * 12, (c, t) -> cue(id, t));
        }
        // eighty people round the camera: most of them behind it
        for (boolean all : new boolean[]{true, false}) ClientScenes.register(all ? "bench_crowd" : "bench_seen", () -> new CineScript() {
            private final List<net.minecraft.world.entity.Entity> crowd = new ArrayList<>();

            @Override
            public Shot shot(SceneCtx c) { return Cam.look(c.at(0, 0, 2), c.at(10, 0, 2), 60); }

            @Override
            public void render(SceneCtx c, com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers, Vec3 cam, float pt) {
                while (crowd.size() < 80) crowd.add(net.minecraft.world.entity.EntityType.VILLAGER.create(c.mc().level));
                for (int i = 0; i < 80; i++) {
                    double a = i * Math.PI / 40;
                    Vec3 at = c.at(Math.cos(a) * 9, Math.sin(a) * 9, 0);
                    if (all || CineFx.seen(at.add(0, 1, 0), 2)) com.groid.cine.fx.Actor.draw(crowd.get(i), at, i * 9, 1, c.time(pt), 0xF000F0, 0, pose, buffers, cam, null);
                }
            }
        });
        for (String k : new String[]{"bench_far", "bench_ready"}) ClientScenes.register(k, () -> Storyboard.of().shot(0, 100, "still", (c, u, t) -> still(c)));
        ClientScenes.register("bench_sound", () -> s.shot(0, 200, "still", (c, k, t) -> still(c)));
        ClientScenes.register("bench_stall", () -> Storyboard.of().shot(0, 300, "still", (c, k, t) -> still(c))
                .at(20, (c, t) -> cue(LONG, t))
                .at(60, (c, t) -> cue("minecraft:item.goat_horn.sound.5", t))
                .at(130, (c, t) -> cue("minecraft:item.goat_horn.sound.4", t)));
    }

    private static Shot still(SceneCtx c) { return Cam.look(c.at(12, 3, 3), c.anchor.add(0, 2, 0), 60); }

    private static void cue(String id, int tick) {
        CUED.put(id, new long[]{System.nanoTime(), tick});
        CineSound.flat(id, 1, 1);
    }

    /** The first sound of a cue has started, on the sound thread. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHeard(PlaySoundSourceEvent e) {
        if (!ON || playing == null) return;
        String id = e.getSound().getLocation().toString();
        long[] c = CUED.get(id);
        if (c == null) return;
        double in = 0;
        try {
            in = org.lwjgl.openal.AL10.alGetSourcef(net.minecraftforge.fml.util.ObfuscationReflectionHelper.<Integer, com.mojang.blaze3d.audio.Channel>getPrivateValue(
                    com.mojang.blaze3d.audio.Channel.class, e.getChannel(), "f_83642_"), org.lwjgl.openal.AL11.AL_SEC_OFFSET);
        } catch (Throwable ignored) { }
        HEARD.add(String.format(Locale.ROOT, "%s@%d +%.1f ms, %.2f s in", id.substring(id.indexOf(':') + 1), c[1], (System.nanoTime() - c[0]) / 1e6, in));
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        if (!ON || e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (!asked) {
            if (mc.screen != null && mc.level == null && mc.getOverlay() == null) open(mc);          // (the title, or the welcome of a first run)
            return;
        }
        var server = mc.getSingleplayerServer();
        if (mc.level == null || mc.player == null || server == null || mc.screen != null && mc.screen.isPauseScreen()) return;
        if (wait-- > 0) return;
        if (scene == null) {
            // (a name or a few in -Pcinebench=a,b: only those)
            String[] keys = Arrays.stream(new String[]{"bench_zoom", "bench_wall", "bench_sound", "bench_stall", "bench_crowd", "bench_seen", "bench_far", "bench_ready"})
                    .filter(k -> only.isEmpty() || Arrays.asList(only.split(",")).contains(k.substring(6))).toArray(String[]::new);
            if (next >= keys.length) {
                CinematicEngine.LOG.info("[bench] done");
                mc.stop();
                return;
            }
            String key = keys[next];
            boolean far = key.equals("bench_far") || key.equals("bench_ready");
            Vec3 at = new Vec3(far ? 4008.5 : 8.5, -60, 8.5 + (far ? 1500 : 64) * (next + 1));
            if (key.equals("bench_ready") && !readied) {
                readied = true;
                wait = 60;
                server.execute(() -> com.groid.cine.scene.SceneSpec.of(server.overworld(), key, at, 0, 60).prepare());
                return;
            }
            next++;
            whole = -1;
            FRAMES.clear();
            CUED.clear();
            HEARD.clear();
            hung = false;
            playing = key;
            int length = key.equals("bench_stall") ? 220 : key.equals("bench_zoom") || key.equals("bench_wall") || key.equals("bench_sound") ? 100 : 60;
            scene = server.submit(() -> {
                ServerLevel l = server.overworld();
                if (key.equals("bench_wall")) for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(at).offset(-2, 0, -2), BlockPos.containing(at).offset(2, 5, 2)))
                    if (Math.abs(p.getX() - 8) == 2 || Math.abs(p.getZ() - Math.floor(at.z)) == 2 || p.getY() >= -56) l.setBlockAndUpdate(p, Blocks.STONE.defaultBlockState());
                if (far) return com.groid.cine.scene.SceneSpec.of(l, key, at, 0, length).audience(com.groid.cine.scene.SceneSpec.Audience.SERVER).start();
                server.getPlayerList().getPlayers().forEach(p -> p.teleportTo(l, at.x + 20, at.y, at.z, 90, 0));
                return SceneManager.start(l, key, at, 0, length, null, null);
            }).join();
            return;
        }
        SceneCtx c = ClientScenes.ctx();
        if (c != null && whole < 0 && (playing.equals("bench_far") || playing.equals("bench_ready"))) {
            int have = 0, x = net.minecraft.core.SectionPos.blockToSectionCoord(c.anchor.x), z = net.minecraft.core.SectionPos.blockToSectionCoord(c.anchor.z);
            for (int i = -5; i <= 5; i++) for (int j = -5; j <= 5; j++) if (mc.level.getChunkSource().hasChunk(x + i, z + j)) have++;
            if (have == 121) {
                whole = c.t();
                CinematicEngine.LOG.info("[bench] {}: the place (121 chunks) was there at tick {}", playing, whole);
            }
        }
        if (playing.equals("bench_stall") && c != null) {
            if (c.t() == 40 && !hung) {
                hung = true;
                CinematicEngine.LOG.info("[bench] hanging the game for 2.5 s at tick {} (server {})", c.t(), scene.tick());
                try { Thread.sleep(2500); } catch (InterruptedException ignored) { }
            } else if (hung && c.t() % 10 == 0) {
                long[] cue = CUED.get(LONG);
                double real = (System.nanoTime() - cue[0]) / 5e7, shown = c.t() - cue[1];
                CinematicEngine.LOG.info("[bench] stall: scene tick {}, server {}: the picture is {} ticks behind the sound playing since before it", c.t(), scene.tick(),
                        String.format(Locale.ROOT, "%.1f", real - shown));
            }
        }
        if (scene.stopped && c == null) {
            report();
            scene = null;
            playing = null;
            wait = 30;
        }
    }

    // ------------------------------------------------------------------ what a frame costs, and how the view moves

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void before(TickEvent.RenderTickEvent e) {
        if (!ON || playing == null || e.phase != TickEvent.Phase.START) return;
        m0 = MEM.getThreadAllocatedBytes(Thread.currentThread().getId());
        t0 = System.nanoTime();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void after(TickEvent.RenderTickEvent e) {
        if (!ON || playing == null) return;
        SceneCtx c = ClientScenes.ctx();
        if (e.phase == TickEvent.Phase.START) {
            spent = System.nanoTime() - t0;
            allotted = MEM.getThreadAllocatedBytes(Thread.currentThread().getId()) - m0;
        } else if (c != null && c.t() > 5) FRAMES.add(new double[]{System.nanoTime() / 1e6, c.time(e.renderTickTime), fov, roll, spent / 1e3, allotted});
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFov(ViewportEvent.ComputeFov e) { if (ON && e.usedConfiguredFov()) fov = (float) e.getFOV(); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAngles(ViewportEvent.ComputeCameraAngles e) { if (ON) roll = e.getRoll(); }

    private static void report() {
        int n = FRAMES.size();
        if (n < 3) return;
        double secs = (FRAMES.get(n - 1)[0] - FRAMES.get(0)[0]) / 1000;
        int still = 0, moves = 0;
        double worst = 0, worstRoll = 0;
        for (int i = 1; i < n; i++) {
            double[] a = FRAMES.get(i - 1), b = FRAMES.get(i);
            if (b[1] <= a[1]) continue;
            moves++;
            if (a[2] == b[2]) still++;
            worst = Math.max(worst, Math.abs(b[2] - a[2]));
            worstRoll = Math.max(worstRoll, Math.abs(b[3] - a[3]));
        }
        double[] cost = FRAMES.stream().mapToDouble(f -> f[4]).sorted().toArray(), mem = FRAMES.stream().mapToDouble(f -> f[5]).toArray();
        CinematicEngine.LOG.info("[bench] {}: {} frames, {} fps; camera hook median {} us, 99% {} us, {} bytes a frame", playing, n, String.format(Locale.ROOT, "%.0f", n / secs),
                String.format(Locale.ROOT, "%.1f", cost[n / 2]), String.format(Locale.ROOT, "%.1f", cost[(int) (n * 0.99)]), Math.round(Arrays.stream(mem).average().orElse(0)));
        if (playing.equals("bench_zoom")) CinematicEngine.LOG.info("[bench] zoom: the lens stood still on {} of {} frames, its largest step {} deg; the roll's {} deg", still, moves,
                String.format(Locale.ROOT, "%.3f", worst), String.format(Locale.ROOT, "%.3f", worstRoll));
        if (!HEARD.isEmpty()) CinematicEngine.LOG.info("[bench] {}: heard after its cue: {}", playing, String.join(", ", HEARD));
    }

    // ------------------------------------------------------------------ its world

    private static void open(Minecraft mc) {
        asked = true;
        wait = 60;
        register();
        mc.options.pauseOnLostFocus = false;
        // barely heard: a sound at volume 0 is never started
        mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.02);
        mc.options.framerateLimit().set(120);
        mc.options.enableVsync().set(false);
        if (mc.getLevelSource().levelExists(WORLD)) {
            try (var access = mc.getLevelSource().createAccess(WORLD)) {
                access.deleteLevel();
            } catch (Exception ex) {
                CinematicEngine.LOG.warn("[bench] could not delete the last world: {}", ex.toString());
            }
        }
        GameRules rules = new GameRules();
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
        mc.createWorldOpenFlows().createFreshLevel(WORLD, new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, rules, WorldDataConfiguration.DEFAULT),
                new WorldOptions(1L, false, false), r -> r.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions());
    }
}
