package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import com.groid.cine.client.ClientScenes;
import com.groid.cine.client.SceneCtx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Dev tool, off unless the client runs with -Dgroidcine.autoshot (./gradlew runClient -Pautoshot=<mode>): makes a fresh test world, runs the mode's
 * plan (steps on the client tick: commands, waits, screenshots to run/screenshots/), then quits. For checking the game without a person at the
 * keyboard. The modes are the table below ({@link #MODES}) plus each boss compat's own ({@link #otherPlan}).
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class AutoShot {
    /** The modes asked for: one, or several comma separated (-Pautoshot=a,b,c runs them one after another in one launch and one world: the first's). */
    private static final String[] BATCH = System.getProperty("groidcine.autoshot", "").split(",");
    private static final String MODE = BATCH[0].trim();
    private static final boolean ENABLED = !MODE.isEmpty() && !MODE.equals("false");
    /** The mode whose plan is running now ({@link #mode()}): changes as a batch moves on. */
    private static volatile String current = MODE;
    /** -Pautoshot=agent: no plan and no quit; {@link AgentBridge} takes commands from tools/agent.py. Also on with -Pagent after another mode's plan. */
    static final boolean AGENT = MODE.equals("agent") || Boolean.getBoolean("groidcine.agent");
    /** -Pkeepworld: open the last run's world instead of making a fresh one (faster, but leftovers stay). */
    private static final boolean KEEP_WORLD = Boolean.getBoolean("groidcine.keepworld");
    /** Keep the HUD in frames (F1 off), for shots that are about subtitles or other overlays. */
    private static final boolean SHOW_GUI = Boolean.getBoolean("groidcine.autoshotgui");
    /** The test world (a boss mod may ask for its own, and for it flat). */
    public static String world = "cine_shots";
    public static boolean flat;
    /** With {@link #flat}: the Nether flat too (soul sand valley, black stone, no ceiling), for scenes staged there. */
    public static boolean netherFlat;
    /** With {@link #flat}: a deep superflat (stone up to y 59, desert sand on top), so structures that dig below the surface fit. */
    public static boolean deepFlat;

    /** A mode: the test world it runs in and the plan it queues. */
    private record Mode(String world, boolean flat, Runnable plan) {}

    private static final Map<String, Mode> MODES = new HashMap<>();

    private static void modes(String world, boolean flat, Runnable plan, String... names) {
        for (String n : names) MODES.put(n, new Mode(world, flat, plan));
    }

    // Every mode this class runs itself (a boss's own modes come from its compat: otherPlan). Plans are lambdas, so a compat's class loads only when its mode runs.
    static {
        modes("agent_test", true, () -> {}, "agent");                                                     // tools/agent.py drives it (AgentBridge)
        modes("armor_test", true, ConfigShots::plan, "configgui");                                       // the operator's settings screen
        modes("view_test", true, ViewShots::plan, "battleview");                                         // battle view
        modes("power_test", true, SoloShots::plan, "solo");
        modes("power_test", true, TrophyShots::plan, "trophies");
        modes("power_test", true, TrophyShots::statsOnly, "trophystats");
        modes("power_test", true, ProjectorShots::plan, "projector");
        // Simply Swords on the boss weapons: a gem socketed, its power on a blow, awakening (docs/WEAPON_AWAKENING.md)
        modes("power_test", true, com.groid.cinematics.compat.simplyswords.SimplySwordsShots::plan, "ssgear");
        modes("fix_test", true, () -> FixShots.plan(false), "bossfix");                                  // BossFix on a summon and a targeted fixstats heal
        modes("fix_test", true, () -> FixShots.plan(true), "bossfixhunt");
        modes("audit_test", true, () -> {}, "damageaudit");                                              // boss.DamageAudit runs and quits on its own
        modes("ref_test", true, RefShots::plan, "refrooms");                                             // other mods' rooms placed from files and shot
        modes("dens_test", false, DenShots::plan, "dens");                                               // beast dens: a normal world
        modes("wilds_test", false, WildsShots::plan, "wilds");                                           // roaming beasts and null cracks: a normal world, far out
        // the memory realm end to end: a flat world of its own
        modes("memory_test", true, MemoryShots::plan, "memory");
        modes("memory_test", true, MemoryShots::planLabyrinth, "labyrinth");
        modes("memory_test", true, MemoryShots::planDelveBoss, "delveboss");
        modes("memory_test", true, MemoryShots::planDuel, "duel");
        modes("memory_test", true, MemoryShots::planDuelNew, "duelnew");
        modes("memory_test", true, MemoryShots::planHall, "hall");
        modes("memory_test", true, MemoryShots::planExo, "exo");
        modes("memory_test", true, MemoryShots::planCruncher, "cruncher");
        modes("memory_test", true, MemoryShots::planBestiary, "bestiary");
        modes("memory_test", true, MemoryShots::planFirelink, "firelink");
        modes("memory_test", true, MemoryShots::planArenas, "arenas");
        modes("memory_test", true, MemoryShots::planDelvePick, "delvepick");
        modes("memory_test", true, MemoryShots::planDelveFight, "delvefight");
        modes("memory_test", true, MemoryShots::planDelveFoes, "delvefoes");
        modes("memory_test", true, MemoryShots::planSignatures, "signatures");
        modes("memory_test", true, MemoryShots::planKinFight, "kinfight");
        modes("memory_test", true, MemoryShots::planDelveSmith, "delvesmith");
        modes("memory_test", true, SkillHoldShots::plan, "delveskills");
        modes("memory_test", true, MemoryShots::planDelveVerbs, "delveverbs");
        modes("memory_test", true, MemoryShots::planDelve, "delve");
        modes("memory_test", true, MemoryShots::planDelveDoors, "delvedoors");
        modes("memory_test", true, MemoryShots::planDelveFlow, "delveflow");
        modes("memory_test", true, MemoryShots::planKeepRooms, "keeprooms");
        modes("memory_test", true, MemoryShots::planRoomTool, "roomtool");
        // the ported bosses and beasts and their arenas: a flat world of its own
        modes("ported_test", true, PortShots::show, "portedshow");
        modes("ported_test", true, M3hShots::plan, "m3hall");
        modes("ported_test", true, M3hShots::umPlan, "umall");
        modes("ported_test", true, M3hShots::mhPlan, "mhall");
        modes("ported_test", true, PortShots::plan, "ported", "dwemer", "draugr", "portedarenas", "portedcinder", "portednew", "portedmech", "portedarch", "portedast",
                "portedme", "portedmem", "portedant", "antkraken", "antking", "antqueen", "antnightmare", "antbasilisk", "antemperor_scorpion", "anthercules_beetle",
                "antstratoshark", "antmantis", "antmanticore", "antspringbug", "antspit_bug", "portedkotm", "kotmfx", "kotmall");
        // the Age of the Open Hand
        modes("calling_test", true, LoreShots::holyCultPlan, "holycult");
        modes("paimon_test", true, LoreShots::paimonRisePlan, "paimonrise");
        modes("paimon_test", true, LoreShots::paimonGatePlan, "paimongate");
        modes("hunt_test", true, LoreShots::huntLaserPlan, "huntlaser");
        modes("hunt_test", true, LoreShots::huntAlphaHeadPlan, "huntalphahead");
        // bosses
        modes("titan_flat", true, () -> com.groid.cinematics.compat.ydtwo.twisted.client.TwistedShots.plan(), "twisted");
        modes("titan_flat", true, () -> com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.dagonHardPlan(), "dagonhard");
        modes("titan_flat", true, () -> com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.dagonPacePlan(), "dagonpace");
        modes("lux_flat", true, () -> com.groid.cinematics.compat.alexscaves.lux.client.LuxShots.movesPlan(), "luxmoves");
        modes("lux_flat", true, () -> com.groid.cinematics.compat.alexscaves.lux.client.LuxShots.reactPlan(), "luxreact");
        modes("realm_ruins", false, () -> com.groid.cinematics.compat.eeeab.realm.client.RealmShots.plan(), "realm");             // its Coreforge Ruins placed whole
        modes("nameless_chamber", false, () -> com.groid.cinematics.compat.eeeab.nameless.client.NamelessShots.plan(), "nameless");   // its chamber placed whole

        Mode m = MODES.get(MODE);
        if (m != null) {
            world = m.world;
            flat = m.flat;
        }
    }

    private static int tick;
    private static boolean worldAsked;
    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static int waitUntil;
    private static final Set<String> taken = new HashSet<>();
    /** Screenshot ticks per scene key. */
    private static final Map<String, int[]> SHOTS = new HashMap<>();

    public interface Step {
        /** True when done (the next step starts). */
        boolean run(Minecraft mc, ServerPlayer p);
    }

    private AutoShot() {}

    // dev runs only: every blow a boss lands on the player (what struck, how hard), then how the blow moved the player on the next tick
    private static String struckBy;
    private static float struckFor;

    @SubscribeEvent
    public static void onStruck(net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        if (!ENABLED || !(event.getEntity() instanceof ServerPlayer) || event.getSource().getEntity() == null) return;
        struckBy = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(event.getSource().getEntity().getType()) + " (" + event.getSource().getMsgId() + ")";
        struckFor = event.getAmount();
    }

    @SubscribeEvent
    public static void afterStruck(TickEvent.PlayerTickEvent event) {
        if (struckBy == null || event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)) return;
        var v = p.getDeltaMovement();
        GroidCinematics.LOG.info(String.format("[autoshot] struck by %s for %.1f: thrown %.2f across, %.2f up", struckBy, struckFor, Math.hypot(v.x, v.z), v.y));
        struckBy = null;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            if (!worldAsked && mc.screen instanceof TitleScreen) openWorld(mc);
            // kicked or failed to load: no one is watching, so stop rather than sit on the menu
            if (worldAsked && tick > 0 && mc.screen != null && !(mc.screen instanceof net.minecraft.client.gui.screens.ReceivingLevelScreen)) {
                GroidCinematics.LOG.info("[autoshot] left the world ({}); quitting", mc.screen.getClass().getSimpleName());
                mc.stop();
            }
            return;
        }
        if (tick % 100 == 0) GroidCinematics.LOG.info("[autoshot] at {} in {}", mc.player.position(), mc.level.dimension().location());
        if (mc.getSingleplayerServer() == null) return;
        tick++;
        if (tick == 1) {
            mc.options.pauseOnLostFocus = false;                 // a window that loses focus must not pause the server mid-test
            if (!SHOW_GUI) mc.options.hideGui = true;           // F1 from the start: frames without hotbar and chat (-Pautoshotgui keeps them; a plan may still show it per shot)
            if (AGENT) AgentBridge.start();
            if (!MODE.equals("damageaudit")) plan();           // the audit only needs the world: boss.DamageAudit runs and quits on its own
        }
        shoot(mc);
        if (tick < waitUntil || STEPS.isEmpty()) return;
        ServerPlayer p = mc.getSingleplayerServer().getPlayerList().getPlayer(mc.player.getUUID());
        if (p == null) return;
        if (STEPS.peek().run(mc, p)) STEPS.poll();
    }

    private static void openWorld(Minecraft mc) {
        worldAsked = true;
        // a fresh world every run: the last one's leftovers (sleeping bosses, scenes saved mid-way) never leak into this one
        if (KEEP_WORLD && mc.getLevelSource().levelExists(world)) {
            GroidCinematics.LOG.info("[autoshot] opening kept world {}", world);
            mc.createWorldOpenFlows().loadLevel(mc.screen, world);
            return;
        }
        if (mc.getLevelSource().levelExists(world)) {
            try (var access = mc.getLevelSource().createAccess(world)) {
                access.deleteLevel();
                GroidCinematics.LOG.info("[autoshot] deleted old world {}", world);
            } catch (Exception e) {
                GroidCinematics.LOG.warn("[autoshot] could not delete old world {}: {}", world, e.toString());
            }
        }
        GroidCinematics.LOG.info("[autoshot] creating world {}", world);
        {
            GameRules rules = new GameRules();
            rules.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
            rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
            rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
            LevelSettings settings = new LevelSettings(world, GameType.CREATIVE, false, Difficulty.NORMAL, true, rules, WorldDataConfiguration.DEFAULT);
            if (flat) {
                mc.createWorldOpenFlows().createFreshLevel(world, settings, new WorldOptions(20261006L, false, false), reg -> {
                    var dims = reg.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions();
                    if (netherFlat) {
                        var biome = reg.registryOrThrow(net.minecraft.core.registries.Registries.BIOME).getHolderOrThrow(net.minecraft.world.level.biome.Biomes.SOUL_SAND_VALLEY);
                        var fs = new net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings(java.util.Optional.empty(), biome, java.util.List.of());
                        fs.getLayersInfo().add(new net.minecraft.world.level.levelgen.flat.FlatLayerInfo(1, net.minecraft.world.level.block.Blocks.BEDROCK));
                        fs.getLayersInfo().add(new net.minecraft.world.level.levelgen.flat.FlatLayerInfo(30, net.minecraft.world.level.block.Blocks.BLACKSTONE));
                        fs.getLayersInfo().add(new net.minecraft.world.level.levelgen.flat.FlatLayerInfo(1, net.minecraft.world.level.block.Blocks.SOUL_SOIL));
                        fs.updateLayers();
                        var stems = new java.util.HashMap<net.minecraft.resources.ResourceKey<net.minecraft.world.level.dimension.LevelStem>, net.minecraft.world.level.dimension.LevelStem>();
                        for (var en : dims.dimensions().entrySet()) stems.put(en.getKey(), en.getValue());
                        stems.put(net.minecraft.world.level.dimension.LevelStem.NETHER, new net.minecraft.world.level.dimension.LevelStem(
                                reg.registryOrThrow(net.minecraft.core.registries.Registries.DIMENSION_TYPE).getHolderOrThrow(net.minecraft.world.level.dimension.BuiltinDimensionTypes.NETHER),
                                new net.minecraft.world.level.levelgen.FlatLevelSource(fs)));
                        var rg = new net.minecraft.core.MappedRegistry<net.minecraft.world.level.dimension.LevelStem>(net.minecraft.core.registries.Registries.LEVEL_STEM, com.mojang.serialization.Lifecycle.stable());
                        for (var en : stems.entrySet()) rg.register(en.getKey(), en.getValue(), com.mojang.serialization.Lifecycle.stable());
                        dims = new net.minecraft.world.level.levelgen.WorldDimensions(rg);
                    }
                    if (!deepFlat) return dims;
                    var biome = reg.registryOrThrow(net.minecraft.core.registries.Registries.BIOME).getHolderOrThrow(net.minecraft.world.level.biome.Biomes.DESERT);
                    var flatSettings = new net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings(java.util.Optional.empty(), biome, java.util.List.of());
                    flatSettings.getLayersInfo().add(new net.minecraft.world.level.levelgen.flat.FlatLayerInfo(1, net.minecraft.world.level.block.Blocks.BEDROCK));
                    flatSettings.getLayersInfo().add(new net.minecraft.world.level.levelgen.flat.FlatLayerInfo(124, net.minecraft.world.level.block.Blocks.STONE));
                    flatSettings.getLayersInfo().add(new net.minecraft.world.level.levelgen.flat.FlatLayerInfo(1, net.minecraft.world.level.block.Blocks.SAND));
                    flatSettings.updateLayers();
                    return dims.replaceOverworldGenerator(reg, new net.minecraft.world.level.levelgen.FlatLevelSource(flatSettings));
                });
            } else {
                mc.createWorldOpenFlows().createFreshLevel(world, settings, new WorldOptions(20261006L, false, false), WorldPresets::createNormalWorldDimensions);
            }
        }
    }

    public static void cmd(ServerPlayer p, String c) {
        GroidCinematics.LOG.info("[autoshot] /{}", c);
        // on the server's own thread: off it, a level hands out no block entities and teleports race the client
        p.getServer().execute(() -> p.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), c));
    }

    /** Says something in chat as the player (a real chat message, not a command). */
    public static void chat(Minecraft mc, String msg) {
        GroidCinematics.LOG.info("[autoshot] chat: {}", msg);
        if (mc.player != null) mc.player.connection.sendChat(msg);
    }

    public static void step(Step s) {
        STEPS.add(s);
    }

    public static void wait(int ticks) {
        STEPS.add((mc, p) -> {
            waitUntil = tick + ticks;
            return true;
        });
    }

    /** Screenshots of scene {@code key} at these scene ticks. */
    public static void shots(String key, int... ticks) {
        SHOTS.put(key, ticks);
    }

    public static String mode() {
        return current;
    }

    public static int now() {
        return tick;
    }

    public static void grab(Minecraft mc, String name) {
        if (taken.add(name)) Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), m -> {});
    }

    /** The plan for a boss's own modes (helvar*, azaz*, dragon*): set by its compat; null when none claims the mode. */
    @org.jetbrains.annotations.Nullable public static Runnable otherPlan;

    private static void plan() {
        for (String b : BATCH) runMode(b.trim());
        if (AGENT) {
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] plan done; agent bridge stays open");
                return true;
            });
            return;
        }
        step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] done");
            mc.stop();
            return true;
        });
    }

    /**
     * Queues mode {@code name}'s plan behind whatever is queued (a batch, or the agent's "mode" command). False when no such mode. A boss compat's
     * own modes ({@link #otherPlan}) are known only for the launch's first mode.
     */
    static boolean runMode(String name) {
        Mode m = MODES.get(name);
        Runnable plan = m != null ? m.plan : name.equals(MODE) ? otherPlan : null;
        if (plan == null) {
            GroidCinematics.LOG.warn("[autoshot] no such mode: {} (modes: {})", name, new java.util.TreeSet<>(MODES.keySet()));
            return false;
        }
        if (m != null && !m.world.equals(world)) GroidCinematics.LOG.warn("[autoshot] mode {} wants world {}, runs in {}", name, m.world, world);
        step((mc, p) -> {
            current = name;
            GroidCinematics.LOG.info("[autoshot] mode {} begins", name);
            return true;
        });
        String was = current;
        current = name;                                  // a plan may read mode() while it queues
        try {
            plan.run();
        } finally {
            current = was;
        }
        return true;
    }

    static boolean idle() {
        return STEPS.isEmpty() && tick >= waitUntil;
    }

    static boolean showGui() {
        return SHOW_GUI;
    }

    /** Waits for the scene to start, then for it to end (or two minutes). */
    public static void waitScene(String key) {
        int[] since = {-1};
        step((mc, p) -> {
            if (since[0] < 0) since[0] = tick;
            boolean on = ClientScenes.running(key);
            if (on) {
                since[0] = Integer.MAX_VALUE;
                return false;
            }
            // a dev server still building the world can be many seconds behind the client: give a scene that long to begin
            return since[0] == Integer.MAX_VALUE || tick - since[0] > 900;
        });
    }

    private static void shoot(Minecraft mc) {
        SceneCtx c = ClientScenes.ctx();
        if (c == null) return;
        int[] at = SHOTS.get(c.key);
        if (at == null) return;
        int t = c.t();
        for (int i = 0; i < at.length; i++) {
            if (at[i] != t) continue;
            String name = String.format("cine_%s_%02d_t%03d.png", c.key, i, t);
            if (!taken.add(name)) continue;
            Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), m -> {});
            var e = c.subject();
            GroidCinematics.LOG.info("[autoshot] {} (subject {})", name, e == null ? "none" : e.blockPosition().toShortString());
        }
    }
}
