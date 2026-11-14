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
 * Dev tool, off unless the client runs with -Dgroidcine.autoshot (./gradlew runClient -Pautoshot[=ignis]): makes or opens
 * the test world {@code cine_shots}, builds a Burning Arena in the Nether from Cataclysm's own eight templates, then plays
 * Ignis's scenes one after another (the Rekindling, Soulfire, No Quarter, his death) and saves screenshots of their beats to
 * run/screenshots/cine_*.png, then quits. For checking scenes without a person at the keyboard.
 * <p>
 * Modes: {@code ignis} (all four), {@code intro}, {@code soulfire}, {@code berserk}, {@code death}.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class AutoShot {
    private static final String MODE = System.getProperty("groidcine.autoshot", "");
    private static final boolean ENABLED = !MODE.isEmpty() && !MODE.equals("false");
    /** Keep the HUD in frames (F1 off), for shots that are about subtitles or other overlays. */
    private static final boolean SHOW_GUI = Boolean.getBoolean("groidcine.autoshotgui");
    /** The test world (a boss mod may ask for its own, and for it flat). */
    public static String world = "cine_shots";
    public static boolean flat;
    /** With {@link #flat}: the Nether flat too (soul sand valley, black stone, no ceiling), for scenes staged there. */
    public static boolean netherFlat;
    /** With {@link #flat}: a deep superflat (stone up to y 59, desert sand on top), so structures that dig below the surface fit. */
    public static boolean deepFlat;
    /** The arena's corner (its templates' origin) in the Nether; the altar ends up at +42 +44 +42. */
    private static final int OX = 0, OY = 40, OZ = 0;
    private static final int[][] PIECES = {{1, 0, 0, 0}, {2, 0, 0, 38}, {3, 47, 0, 0}, {4, 47, 0, 38}, {5, 0, 48, 0}, {6, 0, 48, 38}, {7, 47, 48, 0}, {8, 47, 48, 38}};

    static {
        if (MODE.startsWith("harbingerarmor")) {  // always a superflat world
            world = "armor_test";
            flat = true;
        }
        if (MODE.equals("battleview")) {     // battle view: a flat world of its own
            world = "view_test";
            flat = true;
        }
        if (MODE.equals("configgui")) {      // the operator's settings screen: the armor test world
            world = "armor_test";
            flat = true;
        }
        if (MODE.equals("armormoves")) {     // the Paladin's armor looks casting their moves: the armor test world
            world = "armor_test";
            flat = true;
        }
        if (MODE.equals("tremorhard") || MODE.equals("dagonhard") || MODE.equals("dagonpace")) {     // the titans' harder fights: a superflat world of their own
            world = "titan_flat";
            flat = true;
        }
        if (MODE.equals("twisted")) {     // the Twisted Warden: its intro and moves on the titans' flat world
            world = "titan_flat";
            flat = true;
        }
        if (MODE.equals("realm")) world = "realm_ruins";   // the Realm Warden in its own arena: a normal world, its Coreforge Ruins placed whole
        if (MODE.equals("nameless")) world = "nameless_chamber";   // the Nameless Guardian in its own chamber (the pack's Nameless Guardian Returns datapack, run/mods): a normal world, the chamber placed whole
        if (MODE.startsWith("bossfix")) {        // BossFix on a summon and a targeted fixstats heal: a flat world of its own
            world = "fix_test";
            flat = true;
        }
        if (MODE.equals("memory") || MODE.equals("labyrinth") || MODE.equals("delve") || MODE.equals("keeprooms") || MODE.equals("roomtool") || MODE.equals("delveboss") || MODE.equals("duel") || MODE.equals("duelnew") || MODE.equals("hall") || MODE.equals("arenas") || MODE.equals("delvepick") || MODE.equals("delvefight") || MODE.equals("delveverbs") || MODE.equals("delvedoors") || MODE.equals("delveflow") || MODE.equals("delvefoes") || MODE.equals("delveskills") || MODE.equals("kinfight") || MODE.equals("delvesmith") || MODE.equals("exo") || MODE.equals("cruncher") || MODE.equals("bestiary") || MODE.equals("firelink")) {         // the memory realm end to end (or only the Labyrinth): a flat world of its own
            world = "memory_test";
            flat = true;
        }
        if (MODE.equals("refrooms")) {       // other mods' rooms placed from files and shot (RefShots): a flat world of its own
            world = "ref_test";
            flat = true;
        }
        if (MODE.equals("bossreset")) {      // /groid reset on each boss: a flat world of its own
            world = "reset_test";
            flat = true;
        }
        if (MODE.equals("ported") || MODE.equals("dwemer") || MODE.equals("draugr") || MODE.equals("portedarenas") || MODE.equals("portedcinder") || MODE.equals("portednew") || MODE.equals("portedmech") || MODE.equals("portedarch") || MODE.equals("portedast") || MODE.equals("portedme") || MODE.equals("portedmem") || MODE.equals("portedant") || MODE.equals("antkraken") || MODE.equals("antking") || MODE.equals("antqueen") || MODE.equals("antnightmare") || MODE.equals("antbasilisk") || MODE.equals("antemperor_scorpion") || MODE.equals("anthercules_beetle") || MODE.equals("antstratoshark") || MODE.equals("antmantis") || MODE.equals("antmanticore") || MODE.equals("antspringbug") || MODE.equals("antspit_bug") || MODE.equals("portedkotm") || MODE.equals("kotmfx") || MODE.equals("kotmall") || MODE.equals("portedshow") || MODE.equals("m3hall") || MODE.equals("umall") || MODE.equals("mhall")) {         // the ported bosses and their arenas (PortShots): a flat world of its own
            world = "ported_test";
            flat = true;
        }
        if (MODE.equals("bossresetstruct")) world = "reset_real";   // the bosses that come in a structure: a normal world, the structures placed whole
        if (MODE.equals("dens")) world = "dens_test";                // beast dens (DenShots): a normal world
        if (MODE.equals("wilds")) world = "wilds_test";              // roaming beasts and null cracks (WildsShots): a normal world, far out
        if (MODE.equals("helvardmg")) world = "helvar_dmg";   // Helvar's damage: a normal world, his Underworld Arena placed whole
        if (MODE.equals("armorpowers") || MODE.equals("weapons") || MODE.equals("solo") || MODE.equals("trophies")
                || MODE.equals("trophystats") || MODE.equals("projector")) {     // the armor powers and boss weapons: a flat world of their own
            world = "power_test";
            flat = true;
        }
        if (MODE.equals("host")) {            // Helvar's host: a flat world of its own
            world = "host_test";
            flat = true;
        }
        if (MODE.equals("hostfx")) {
            world = "host_test";
            flat = true;
        }
        if (MODE.equals("riderfight") || MODE.equals("palerider")) {
            world = "rider_test";
            flat = true;
        }
        if (MODE.equals("clone")) {
            world = "clone_test";
            flat = true;
        }
        if (MODE.equals("hound") || MODE.equals("houndwalk")) {
            world = "hound_test";
            flat = true;
        }
        if (MODE.startsWith("hunt")) {
            world = "hunt_test";
            flat = true;
        }
        if (MODE.equals("envoy")) {
            world = "envoy_test";
            flat = true;
        }
        if (MODE.equals("wisp") || MODE.equals("wisptalk") || MODE.equals("wisptalk2") || MODE.equals("wispcall") || MODE.equals("wispcontext") || MODE.equals("wispcompanion") || MODE.equals("wispsmart") || MODE.equals("wispsmart2") || MODE.equals("wisplisten") || MODE.equals("wispheart") || MODE.equals("wispminiboss") || MODE.equals("wispbattle")) {
            world = "wisp_test";
            flat = true;
        }
        if (MODE.equals("lore")) {            // the world-lore touches: a flat test world of its own
            world = "lore_test";
            flat = true;
        }
        if (MODE.equals("calling") || MODE.equals("callingmobs") || MODE.equals("ladder") || MODE.equals("ageopen") || MODE.equals("caravanwalk") || MODE.equals("holycult")) {     // the Age of the Open Hand: the cult's bodies, the altar, the rite and the Hierophant; its signs
            world = "calling_test";
            flat = true;
        }
        if (MODE.startsWith("paimon")) {                                // Paimon: his body, every working, the ash, an Echo at a full-strength altar
            world = "paimon_test";
            flat = true;
        }
        if (MODE.equals("damageaudit")) {                               // boss.DamageAudit: a flat world, then the audit runs and quits
            world = "audit_test";
            flat = true;
        }
        if (MODE.equals("eye") || MODE.equals("eyeacts")) {             // the post-Enforcer mechanics: the Eye, the dawn ledger, the dream, a Herald, the King
            world = "eye_test";
            flat = true;
        }
    }

    static {
        if (MODE.equals("mansionseal") || MODE.startsWith("mansionseal")) {
            world = "seal_test";
            flat = true;
            netherFlat = true;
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
        return MODE;
    }

    public static int now() {
        return tick;
    }

    public static void grab(Minecraft mc, String name) {
        if (taken.add(name)) Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), m -> {});
    }

    /** The plan for a mode that is not Ignis's; null when no boss mod claims it. */
    @org.jetbrains.annotations.Nullable public static Runnable otherPlan;

    private static void plan() {
        if (MODE.equals("battleview")) {
            ViewShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("configgui")) {
            ConfigShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("armormoves")) {
            LoreShots.armorMovesPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("bossresetstruct")) {
            StructShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.startsWith("bossfix")) {
            FixShots.plan(MODE.equals("bossfixhunt"));
            return;
        }
        if (MODE.equals("dens")) {
            DenShots.plan();
            return;
        }
        if (MODE.equals("wilds")) {
            WildsShots.plan();
            return;
        }
        if (MODE.equals("refrooms")) {
            RefShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("memory") || MODE.equals("labyrinth") || MODE.equals("delve") || MODE.equals("keeprooms") || MODE.equals("roomtool") || MODE.equals("delveboss") || MODE.equals("duel") || MODE.equals("duelnew") || MODE.equals("hall") || MODE.equals("arenas") || MODE.equals("delvepick") || MODE.equals("delvefight") || MODE.equals("delveverbs") || MODE.equals("delvedoors") || MODE.equals("delveflow") || MODE.equals("delvefoes") || MODE.equals("delveskills") || MODE.equals("kinfight") || MODE.equals("delvesmith") || MODE.equals("exo") || MODE.equals("cruncher") || MODE.equals("bestiary") || MODE.equals("firelink")) {
            if (MODE.equals("memory")) MemoryShots.plan();
            else if (MODE.equals("delveboss")) MemoryShots.planDelveBoss();
            else if (MODE.equals("duel")) MemoryShots.planDuel();
            else if (MODE.equals("duelnew")) MemoryShots.planDuelNew();
            else if (MODE.equals("hall")) MemoryShots.planHall();
            else if (MODE.equals("exo")) MemoryShots.planExo();
            else if (MODE.equals("cruncher")) MemoryShots.planCruncher();
            else if (MODE.equals("bestiary")) MemoryShots.planBestiary();
            else if (MODE.equals("firelink")) MemoryShots.planFirelink();
            else if (MODE.equals("arenas")) MemoryShots.planArenas();
            else if (MODE.equals("delvepick")) MemoryShots.planDelvePick();
            else if (MODE.equals("delvefight")) MemoryShots.planDelveFight();
            else if (MODE.equals("delvefoes")) MemoryShots.planDelveFoes();
            else if (MODE.equals("kinfight")) MemoryShots.planKinFight();
            else if (MODE.equals("delvesmith")) MemoryShots.planDelveSmith();
            else if (MODE.equals("delveskills")) SkillHoldShots.plan();
            else if (MODE.equals("delveverbs")) MemoryShots.planDelveVerbs();
            else if (MODE.equals("delve")) MemoryShots.planDelve();
            else if (MODE.equals("delvedoors")) MemoryShots.planDelveDoors();
            else if (MODE.equals("delveflow")) MemoryShots.planDelveFlow();
            else if (MODE.equals("keeprooms")) MemoryShots.planKeepRooms();
            else if (MODE.equals("roomtool")) MemoryShots.planRoomTool();
            else MemoryShots.planLabyrinth();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("portedshow")) {
            PortShots.show();
        } else if (MODE.equals("m3hall")) {
            M3hShots.plan();
        } else if (MODE.equals("umall")) {
            M3hShots.umPlan();
        } else if (MODE.equals("mhall")) {
            M3hShots.mhPlan();
        } else if (MODE.equals("ported") || MODE.equals("dwemer") || MODE.equals("draugr") || MODE.equals("portedarenas") || MODE.equals("portedcinder") || MODE.equals("portednew") || MODE.equals("portedmech") || MODE.equals("portedarch") || MODE.equals("portedast") || MODE.equals("portedme") || MODE.equals("portedmem") || MODE.equals("portedant") || MODE.equals("antkraken") || MODE.equals("antking") || MODE.equals("antqueen") || MODE.equals("antnightmare") || MODE.equals("antbasilisk") || MODE.equals("antemperor_scorpion") || MODE.equals("anthercules_beetle") || MODE.equals("antstratoshark") || MODE.equals("antmantis") || MODE.equals("antmanticore") || MODE.equals("antspringbug") || MODE.equals("antspit_bug") || MODE.equals("portedkotm") || MODE.equals("kotmfx") || MODE.equals("kotmall")) {
            PortShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("bossreset")) {
            ResetShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.startsWith("harbingerarmor")) {
            LoreShots.harbingerArmorPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("trophies") || MODE.equals("trophystats")) {
            if (MODE.equals("trophies")) TrophyShots.plan();
            else TrophyShots.statsOnly();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("projector")) {
            ProjectorShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("solo")) {
            SoloShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("weapons")) {
            WeaponShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("armorpowers")) {
            PowerShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("mansionsealdebug")) {
            SealShots.debugPlan();
            return;
        }
        if (MODE.equals("mansionsealplay")) {
            SealShots.playPlan();
            return;
        }
        if (MODE.equals("mansionseal")) {
            SealShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("host")) {
            LoreShots.hostPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("hostfx")) {
            LoreShots.fxPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("houndwalk")) {
            LoreShots.houndWalkPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("ageopen") || MODE.equals("caravanwalk")) {
            if (MODE.equals("ageopen")) LoreShots.ageOpenPlan();
            else LoreShots.caravanWalkPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.startsWith("paimon")) {
            if (MODE.equals("paimonscenes")) LoreShots.paimonScenesPlan();
            if (MODE.equals("paimonrise")) LoreShots.paimonRisePlan();
            else if (MODE.equals("paimongate")) LoreShots.paimonGatePlan();
            else LoreShots.paimonPlan(MODE.equals("paimonbody"));
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("ladder")) {
            LoreShots.ladderPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("holycult")) {
            LoreShots.holyCultPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("calling") || MODE.equals("callingmobs")) {
            LoreShots.callingPlan(MODE.equals("callingmobs"));
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.startsWith("hunt")) {
            if (MODE.equals("hunt")) LoreShots.huntPlan();
            else if (MODE.equals("huntalpha")) LoreShots.huntAlphaPlan();
            else if (MODE.equals("huntlaser")) LoreShots.huntLaserPlan();
            else if (MODE.equals("huntalphahead")) LoreShots.huntAlphaHeadPlan();
            else LoreShots.huntPackPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("hound")) {
            LoreShots.houndPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("clone")) {
            LoreShots.clonePlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("envoy")) {
            LoreShots.envoyPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("palerider")) {
            LoreShots.paleRiderPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("riderfight")) {
            LoreShots.riderFightPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("wispminiboss")) {
            LoreShots.wispMinibossPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("wispbattle")) {
            LoreShots.wispBattlePlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("wisptalk")) {
            LoreShots.wispTalkPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("wispcall")) {
            LoreShots.wispCallPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("wispheart")) {
            LoreShots.wispHeartPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("wisplisten")) {
            LoreShots.wispListenPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("wispsmart2")) {
            LoreShots.wispSmart2Plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("wispsmart")) {
            LoreShots.wispSmartPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("wispcompanion")) {
            LoreShots.wispCompanionPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("wispcontext")) {
            LoreShots.wispContextPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("wisptalk2")) {
            LoreShots.wispTalk2Plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("wisp")) {
            LoreShots.wispPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("eyeacts")) {
            LoreShots.eyeActsPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("eye")) {
            LoreShots.eyePlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("lore")) {
            LoreShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.startsWith("obliterator")) {
            com.groid.cinematics.compat.legendary.obliterator.client.ObliteratorShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.startsWith("leviathan")) {
            com.groid.cinematics.compat.cataclysm.leviathan.client.LeviathanShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.startsWith("roaring")) {
            com.groid.cinematics.compat.roaring.client.RoaringShots.plan(MODE);
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("harbinger")) {
            com.groid.cinematics.compat.cataclysm.harbinger.client.HarbingerShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.startsWith("scylla")) {
            com.groid.cinematics.compat.cataclysm.scylla.client.ScyllaShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("remnant") || MODE.equals("remnantscout")) {
            com.groid.cinematics.compat.cataclysm.remnant.client.RemnantShots.plan(MODE.equals("remnantscout"));
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.startsWith("maledictus")) {
            if (MODE.equals("maledictus")) com.groid.cinematics.compat.cataclysm.maledictus.client.MaledictusShots.plan();
            else com.groid.cinematics.compat.cataclysm.maledictus.client.MaledictusShots.posePlan(MODE);
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("tremor")) {
            com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("tremorsea") || MODE.equals("tremorswim") || MODE.equals("tremormoves")) {
            if (MODE.equals("tremorsea")) com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.seaPlan();
            else if (MODE.equals("tremorswim")) {
                com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.seaPlan();
                com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.swimPlan();
            } else com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.movesPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("tremorawaken") || MODE.equals("tremoregg")) {
            if (MODE.equals("tremoregg")) com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.eggPlan();
            else com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.awakenPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("tremorhard") || MODE.equals("dagonhard") || MODE.equals("dagonpace")) {
            if (MODE.equals("tremorhard")) com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.hardPlan();
            else if (MODE.equals("dagonpace")) com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.dagonPacePlan();
            else com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.dagonHardPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("dagon")) {
            com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.dagonPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("tremorside")) {
            com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.sidePlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("tremorwalk")) {
            com.groid.cinematics.compat.alexscaves.tremorzilla.client.TremorShots.walkPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("luxfight")) {
            com.groid.cinematics.compat.alexscaves.lux.client.LuxShots.fightPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("luxreact")) {
            com.groid.cinematics.compat.alexscaves.lux.client.LuxShots.reactPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("luxmoves")) {
            com.groid.cinematics.compat.alexscaves.lux.client.LuxShots.movesPlan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("lux")) {
            com.groid.cinematics.compat.alexscaves.lux.client.LuxShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("twisted")) {
            com.groid.cinematics.compat.ydtwo.twisted.client.TwistedShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("realm")) {
            com.groid.cinematics.compat.eeeab.realm.client.RealmShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("nameless")) {
            com.groid.cinematics.compat.eeeab.nameless.client.NamelessShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("immortal")) {
            com.groid.cinematics.compat.eeeab.immortal.client.ImmortalShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (MODE.equals("monstrosity")) {
            com.groid.cinematics.compat.cataclysm.monstrosity.client.MonstrosityShots.plan();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        if (otherPlan != null && !MODE.equals("ignis") && !MODE.equals("true") && !MODE.equals("intro") && !MODE.equals("bare") && !MODE.equals("soulfire")
                && !MODE.equals("berserk") && !MODE.equals("death")) {
            otherPlan.run();
            step((mc, p) -> {
                GroidCinematics.LOG.info("[autoshot] done");
                mc.stop();
                return true;
            });
            return;
        }
        int ax = OX + 42, ay = OY + 44, az = OZ + 42;
        // the arena, built where it would stand: in the Nether
        step((mc, p) -> {
            cmd(p, "gamerule doMobSpawning false");
            cmd(p, "execute in minecraft:the_nether run tp @s " + (ax + 0.5) + " " + (ay + 2) + " " + (az + 14.5) + " 180 10");
            return true;
        });
        wait(80);
        step((mc, p) -> {
            // a bedrock marker under the arena's corner is set once all eight pieces are down
            if (mc.level.getBlockState(new net.minecraft.core.BlockPos(OX, OY - 1, OZ)).is(net.minecraft.world.level.block.Blocks.BEDROCK)) return true;
            for (int[] piece : PIECES) {
                cmd(p, "execute in minecraft:the_nether run place template cataclysm:burning_arena" + piece[0] + " " + (OX + piece[1]) + " " + (OY + piece[2]) + " " + (OZ + piece[3]));
            }
            cmd(p, "execute in minecraft:the_nether run setblock " + OX + " " + (OY - 1) + " " + OZ + " minecraft:bedrock");
            return true;
        });
        wait(40);
        // stood on the floor towards the south gate, looking at the altar; held up by the scenes, unhurt
        step((mc, p) -> {
            cmd(p, "execute in minecraft:the_nether run tp @s " + (ax + 0.5) + " " + (ay) + " " + (az + 13.5) + " 180 5");
            cmd(p, "gamemode survival");
            cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            cmd(p, "effect give @s minecraft:fire_resistance 100000 0 true");
            cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            cmd(p, "kill @e[type=cataclysm:ignis]");
            cmd(p, "time set midnight");
            return true;
        });
        wait(30);
        step((mc, p) -> {
            Screenshot.grab(mc.gameDirectory, "cine_arena.png", mc.getMainRenderTarget(), m -> {});
            return true;
        });
        boolean all = MODE.equals("ignis") || MODE.equals("true");
        if (all || MODE.equals("intro") || MODE.equals("bare")) {
            com.groid.cinematics.compat.cataclysm.ignis.IgnisBeats.Intro b = new com.groid.cinematics.compat.cataclysm.ignis.IgnisBeats.Intro();
            SHOTS.put("ignis_intro", new int[]{4, b.dark + 12, b.ashes + 20, b.helvar + 20, b.helvar + 85, b.veins + 24, b.veins + 40, b.veins + 64, b.vortex + 40, b.ignite - 6,
                    b.ignite + 2, b.ignite + 8, b.forged + 20, b.eyes + 16, b.raise, b.king + 6, b.king + 40, b.domain + 15, b.domain + 40, b.reclaim + 20, b.reclaim + 50,
                    b.you + 25, b.point + 20, b.burn + 6, b.slam + 2, b.slam + 12, b.title + 40});
            step((mc, p) -> {
                cmd(p, MODE.equals("bare") ? "groid ignis bare" : "groid ignis intro");
                return true;
            });
            waitScene("ignis_intro");
            wait(60);
        }
        if (all || MODE.equals("soulfire") || MODE.equals("berserk") || MODE.equals("death")) {
            step((mc, p) -> {
                if (mc.level.getEntitiesOfClass(com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignis_Entity.class,
                        mc.player.getBoundingBox().inflate(64)).isEmpty()) {
                    cmd(p, "execute in minecraft:the_nether run summon cataclysm:ignis " + (ax + 0.5) + " " + (ay + 1) + " " + (az + 0.5) + " {Tags:[\"groidcine_nointro\"]}");
                }
                return true;
            });
            wait(40);
        }
        if (all || MODE.equals("soulfire")) {
            com.groid.cinematics.compat.cataclysm.ignis.IgnisBeats.Soulfire s = new com.groid.cinematics.compat.cataclysm.ignis.IgnisBeats.Soulfire();
            int burst = s.release + 9;
            SHOTS.put("ignis_soulfire", new int[]{8, 40, s.dimmed + 10, s.dimmed + 50, s.behold + 20, s.behold + 55, burst + 1, burst + 10, burst + 24, s.end - 6});
            step((mc, p) -> {
                cmd(p, "groid ignis soulfire");
                return true;
            });
            waitScene("ignis_soulfire");
            wait(60);
        }
        if (all || MODE.equals("berserk")) {
            com.groid.cinematics.compat.cataclysm.ignis.IgnisBeats.Berserk s = new com.groid.cinematics.compat.cataclysm.ignis.IgnisBeats.Berserk();
            int shatter = s.release + 38;
            SHOTS.put("ignis_berserk", new int[]{8, s.enough + 4, s.cast + 20, s.cast + 50, s.release + 10, shatter + 1, shatter + 14, s.burn + 10});
            step((mc, p) -> {
                cmd(p, "groid ignis berserk");
                return true;
            });
            waitScene("ignis_berserk");
            wait(60);
        }
        if (all || MODE.equals("death")) {
            com.groid.cinematics.compat.cataclysm.ignis.IgnisBeats.Death s = new com.groid.cinematics.compat.cataclysm.ignis.IgnisBeats.Death();
            SHOTS.put("ignis_death", new int[]{10, 40, 60, s.quiet + 20, s.thanks + 8, s.title + 20, s.title + 60, s.release + 56});
            step((mc, p) -> {
                cmd(p, "groid ignis death");
                return true;
            });
            waitScene("ignis_death");
            wait(40);
        }
        step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] done");
            mc.stop();
            return true;
        });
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
            GroidCinematics.LOG.info("[autoshot] {} (subject {}{})", name, e == null ? "none" : e.blockPosition().toShortString(),
                    e instanceof com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignis_Entity ig
                            ? " anim " + ig.getAnimationTick() + " phase " + ig.getBossPhase() + " noai " + ig.isNoAi() : "");
        }
    }
}
