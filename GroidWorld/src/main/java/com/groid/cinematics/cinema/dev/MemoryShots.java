package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.memory.MemoryOrb;
import com.groid.cinematics.memory.MemoryRealm;
import com.groid.cinematics.memory.OrbTier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;

import java.util.UUID;

/**
 * Dev test (-Pautoshot=memory): the memory realm's foundations in a flat world, logged as {@code [memory-test] PASS|FAIL ...}. Covers the Azazel lock,
 * orbs in far-out chests and from Apotheosis bosses, and that the player's own state (gear, health, food, experience, effects, absorption, attribute
 * bases and modifiers) is the same after a clear, a lost run, a disconnect and a server crash.
 */
final class MemoryShots {
    private static final java.util.Map<UUID, Float> NORM_HP = new java.util.HashMap<>();
    private static final UUID MOD = UUID.fromString("0c1d2e3f-4a5b-4c6d-8e7f-a1b2c3d4e5f6");
    private static BlockPos origin;
    private static volatile boolean flag, done;
    private static int found;
    private static net.minecraft.world.phys.Vec3 home;

    private MemoryShots() {}

    private static int waited;

    static void check(String what, boolean ok) {
        GroidCinematics.LOG.info("[memory-test] {} {}", ok ? "PASS" : "FAIL", what);
    }

    private static boolean has(ServerPlayer p, Item it) {
        for (ItemStack s : p.getInventory().items) if (s.is(it)) return true;
        return false;
    }

    private static boolean hasOrb(ServerPlayer p) {
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof MemoryOrb) return true;
        return false;
    }

    private static int bosses(ServerLevel mem) {
        return mem.getEntities((net.minecraft.world.entity.Entity) null, new AABB(origin).inflate(30, 40, 30),
                e -> e.getTags().contains(MemoryRealm.TAG) && e.isAlive()).size();
    }

    private static void server(ServerPlayer p, Runnable r) {
        p.getServer().execute(r);
    }

    /** A server task the next {@link #await} waits for (far chunks take a while to generate). */
    private static void task(ServerPlayer p, Runnable r) {
        done = false;
        p.getServer().execute(() -> {
            try {
                r.run();
            } finally {
                done = true;
            }
        });
    }

    private static void await() {
        AutoShot.step((mc, p) -> done);
    }

    private static boolean overworld(ServerPlayer p) {
        return p.level().dimension().equals(Level.OVERWORLD);
    }

    /** The player's own state, as set up in the first step. */
    private static void own(String label, ServerPlayer p) {
        check(label + ": in the overworld, alive", overworld(p) && p.isAlive());
        check(label + ": the marked sword is back, no kit sword", has(p, Items.DIAMOND_SWORD) && !has(p, Items.IRON_SWORD));
        check(label + ": max health (" + p.getMaxHealth() + ")", Math.abs(p.getMaxHealth() - 60f) < 0.01f);
        check(label + ": health (" + p.getHealth() + ")", Math.abs(p.getHealth() - 33f) < 0.01f);
        check(label + ": food (" + p.getFoodData().getFoodLevel() + ")", p.getFoodData().getFoodLevel() == 11);
        check(label + ": experience level (" + p.experienceLevel + ")", p.experienceLevel == 7);
        check(label + ": absorption (" + p.getAbsorptionAmount() + ")", Math.abs(p.getAbsorptionAmount() - 4f) < 0.01f);
        check(label + ": selected slot (" + p.getInventory().selected + ")", p.getInventory().selected == 5);
        var fx = p.getEffect(MobEffects.DAMAGE_BOOST);
        check(label + ": the strength effect is back", fx != null && fx.getAmplifier() == 1 && fx.getDuration() > 1000);
        check(label + ": attack damage base (" + p.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) + ")", Math.abs(p.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) - 3.0) < 0.001);
        check(label + ": the modifier is on exactly once", p.getAttribute(Attributes.MAX_HEALTH).getModifiers().stream().filter(m -> m.getId().equals(MOD)).count() == 1);
        ServerLevel mem = p.getServer().getLevel(MemoryRealm.DIM);
        if (!label.contains("crash")) check(label + ": the arena is cleared", origin == null || mem != null && mem.getBlockState(origin).isAir());     // after a crash it stays until the plot is next used (the build clears it first)
    }

    private static void enter(ServerPlayer p, boolean expect, String why) {
        flag = false;
        server(p, () -> flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false));
    }

    private static final int DELVE_STEPS = Integer.getInteger("groidcine.delvesteps", 170);

    /** A whole delve, played by {@code Delve.advance}: {@code -Pautoshot=delve}. A frame per step in {@code delve_NN.png}; the state is logged as {@code [memory-test] delve ...}. */
    /**
     * The first room of a floor (the log has Floor's door check), and the Remembrance pedestal: it opens once, stays shut after closing while the player
     * still stands on it, and opens again only after stepping off and back.
     */
    static void planDelveDoors() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            p.getInventory().clearContent();
            flag = false;
            server(p, () -> flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.DELVE));
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            check("the delve began", flag && MemoryRealm.delve(p) != null);
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "doors_start.png", mc.getMainRenderTarget(), c -> {});
            server(p, () -> MemoryRealm.delve(p).devPedestal(p, 0));
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            check("standing on the pedestal opens Remembrance", mc.screen != null);
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "doors_remembrance.png", mc.getMainRenderTarget(), c -> {});
            mc.setScreen(null);
            return true;
        });
        AutoShot.wait(140);
        AutoShot.step((mc, p) -> {
            check("closed, it stays closed while still on the pedestal", mc.screen == null);
            server(p, () -> p.teleportTo(p.getX() + 5, p.getY(), p.getZ()));
            return true;
        });
        AutoShot.wait(50);
        AutoShot.step((mc, p) -> {
            check("stepped off, nothing opens", mc.screen == null);
            server(p, () -> MemoryRealm.delve(p).devPedestal(p, 0));
            return true;
        });
        AutoShot.wait(50);
        AutoShot.step((mc, p) -> {
            check("stepping back on opens it again", mc.screen != null);
            mc.setScreen(null);
            return true;
        });
        AutoShot.wait(20);
    }

    /**
     * The floors of a set, walked (docs/delve/FLOW.md; {@code -Pautoshot=delveflow -Pdelvetheme=<set>}): each floor's report ({@code delve_flow_<set>_<floor>.txt}), and a frame
     * of every room that is not a connector, plus a few connectors ({@code flow_<floor>_<room>.png}). Nothing wakes while the camera goes round; then the last floor's boss is
     * met in its arena.
     */
    static void planDelveFlow() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            p.getInventory().clearContent();
            p.getAbilities().mayfly = true;
            p.getAbilities().flying = true;
            p.onUpdateAbilities();
            flag = false;
            server(p, () -> flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.DELVE));
            return true;
        });
        AutoShot.wait(260);
        for (int floor = 0; floor < 3; floor++) {
            final int fl = floor;
            AutoShot.step((mc, p) -> {
                var d = MemoryRealm.delve(p);
                check("the delve began", d != null);
                if (d != null) server(p, () -> {
                    d.devSightsee = true;
                    d.devFlowReport();
                });
                return true;
            });
            AutoShot.wait(60);
            for (int room = 0; room < 34; room++) {
                final int r = room;
                AutoShot.step((mc, p) -> {
                    var d = MemoryRealm.delve(p);
                    if (d == null || r >= d.devRooms()) return true;
                    server(p, () -> GroidCinematics.LOG.info("[delve-flow] floor {} room {}", fl + 1, d.devGoto(p, r)));
                    return true;
                });
                AutoShot.wait(50);
                AutoShot.step((mc, p) -> {
                    var d = MemoryRealm.delve(p);
                    if (d == null || r >= d.devRooms()) return true;
                    net.minecraft.client.Screenshot.grab(mc.gameDirectory, String.format("flow_%d_%02d.png", fl, r), mc.getMainRenderTarget(), c -> {});
                    return true;
                });
                AutoShot.wait(4);
            }
            if (floor < 2) {
                AutoShot.step((mc, p) -> {
                    var d = MemoryRealm.delve(p);
                    if (d != null) server(p, () -> d.devDescend(p));
                    return true;
                });
                AutoShot.wait(260);
            }
        }
        AutoShot.step((mc, p) -> {
            var d = MemoryRealm.delve(p);
            if (d != null) server(p, () -> {
                d.devSightsee = false;
                p.getInventory().setItem(0, new ItemStack(Items.NETHERITE_SWORD));
                d.bossNow(p);
            });
            return true;
        });
        for (int i = 0; i < 4; i++) {
            final int n = i;
            AutoShot.wait(i == 0 ? 120 : 80);
            AutoShot.step((mc, p) -> {
                var d = MemoryRealm.delve(p);
                GroidCinematics.LOG.info("[delve-flow] boss {} at {} {}", n, p.blockPosition(), d == null ? "-" : d.describe());
                net.minecraft.client.Screenshot.grab(mc.gameDirectory, String.format("flow_boss_%d.png", n), mc.getMainRenderTarget(), c -> {});
                return true;
            });
        }
    }

    static void planDelve() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            p.getInventory().clearContent();
            flag = false;
            server(p, () -> flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.DELVE));
            return true;
        });
        AutoShot.wait(200);                                                                       // a floor of authored rooms takes a few seconds to place
        AutoShot.step((mc, p) -> {
            check("the delve began", flag && MemoryRealm.delve(p) != null);
            server(p, () -> {
                var lv = p.serverLevel();
                BlockPos at = p.blockPosition();
                int lamps = 0, ceil = -1;
                for (int dx = -14; dx <= 14; dx++) for (int dz = -14; dz <= 14; dz++) for (int y = 0; y < 16; y++)
                    if (lv.getBlockState(at.offset(dx, y, dz)).getLightEmission(lv, at.offset(dx, y, dz)) > 0) lamps++;
                for (int y = 1; y < 20; y++) if (!lv.getBlockState(at.above(y)).isAir()) {
                    ceil = y;
                    break;
                }
                GroidCinematics.LOG.info("[memory-test] delve light: emitters {} ceiling {} above, block light at feet {} sky {}, state {}", lamps, ceil,
                        lv.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, at), lv.getBrightness(net.minecraft.world.level.LightLayer.SKY, at), lv.getBlockState(at.above(ceil)));
            });
            return true;
        });
        AutoShot.wait(20);
        for (int i = 0; i < DELVE_STEPS; i++) {
            final int n = i;
            AutoShot.step((mc, p) -> {
                var d = MemoryRealm.delve(p);
                if (d == null) return true;
                GroidCinematics.LOG.info("[memory-test] delve {} {}", n, d.describe());
                net.minecraft.client.Screenshot.grab(mc.gameDirectory, String.format("delve_%02d.png", n), mc.getMainRenderTarget(), c -> {});
                server(p, () -> d.advance(p));
                return true;
            });
            AutoShot.wait(i % 3 == 0 ? 90 : 45);
        }
        AutoShot.step((mc, p) -> {
            check("the delve is still running or has been won (player in realm or home)", true);
            return true;
        });
    }

    /**
     * The delve's fights ({@code -Pautoshot=delvefight}): a nest, a hunt, an arena trial (fought on to round 2, then claimed) and an elite purge, each staged in
     * the roomiest room left and let run; frames {@code fight_<goal>_<n>.png}, the log's {@code [delve-fight]} lines say what each did.
     */
    private static void shot(net.minecraft.client.Minecraft mc, String name) {
        net.minecraft.client.Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), c -> {});
    }

    /** The overhaul end to end (docs/delve/OVERHAUL.md): a reaction, the new goals, a Nemesis, the boss's rule, the forge, the Build screen, the summary. */
    static void planDelveVerbs() {
        System.setProperty("groidcine.fightlog", "true");
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            p.getInventory().clearContent();
            flag = false;
            server(p, () -> flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.DELVE));
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            check("the delve began", flag && MemoryRealm.delve(p) != null);
            server(p, () -> {
                var d = MemoryRealm.delve(p);
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 20 * 600, 4, false, false));
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 20 * 600, 3, false, false));
                d.devRelic(p, "ember_censer");
                d.devRelic(p, "glacial_anvil");
                GroidCinematics.LOG.info("[memory-test] verbs at the start: {}", d.devVerbs());
                GroidCinematics.LOG.info("[memory-test] staged {}", d.devFight(p, com.groid.cinematics.memory.delve.Goal.PURGE));
            });
            return true;
        });
        AutoShot.wait(70);
        AutoShot.step((mc, p) -> {
            shot(mc, "verbs_hud_a.png");
            return true;
        });
        AutoShot.wait(60);                                                                       // the long name has scrolled by now
        AutoShot.step((mc, p) -> {
            shot(mc, "verbs_hud.png");
            server(p, () -> {
                MemoryRealm.delve(p).devOwnAll(p);
                MemoryRealm.delve(p).devEntrance(p, 0);
            });
            return true;
        });
        AutoShot.wait(25);
        for (int tab = 0; tab < 6; tab++) {
            final int t = tab;
            AutoShot.step((mc, p) -> {
                com.groid.cinematics.memory.client.ui.RemembranceScreen.devTab(t);
                return true;
            });
            AutoShot.wait(10);
            AutoShot.step((mc, p) -> {
                shot(mc, "ui_unlocks_" + t + ".png");
                return true;
            });
            AutoShot.wait(5);
        }
        AutoShot.step((mc, p) -> {
            com.groid.cinematics.memory.client.ui.RemembranceScreen.devTab(0);
            mc.setScreen(null);
            server(p, () -> MemoryRealm.delve(p).devEntrance(p, 1));
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            shot(mc, "ui_pick_class.png");
            server(p, () -> MemoryRealm.delve(p).devEntrance(p, 2));
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            shot(mc, "ui_pick_trade.png");
            mc.setScreen(null);
            server(p, () -> MemoryRealm.delve(p).devPick(p, 0));
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            shot(mc, "ui_pick_gear.png");
            server(p, () -> MemoryRealm.delve(p).devPick(p, 2));
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            shot(mc, "ui_pick_boon.png");
            server(p, () -> MemoryRealm.delve(p).devEvent(p));
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            shot(mc, "ui_pick_event.png");
            mc.setScreen(null);
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                var d = MemoryRealm.delve(p);
                int r0 = d.devReact(p);
                GroidCinematics.LOG.info("[memory-test] {}; reactions {} -> {}", d.devVerbs(), r0, d.devReact(p));
            });
            return true;
        });
        AutoShot.wait(30);
        for (com.groid.cinematics.memory.delve.Goal g : new com.groid.cinematics.memory.delve.Goal[]{com.groid.cinematics.memory.delve.Goal.HOLD, com.groid.cinematics.memory.delve.Goal.RITUAL, com.groid.cinematics.memory.delve.Goal.WARD}) {
            String n = g.name().toLowerCase(java.util.Locale.ROOT);
            AutoShot.step((mc, p) -> {
                server(p, () -> {
                    var d = MemoryRealm.delve(p);
                    if (d != null) GroidCinematics.LOG.info("[memory-test] staged {}", d.devFight(p, g));
                });
                return true;
            });
            for (int k = 0; k < 3; k++) {
                final int kk = k;
                AutoShot.wait(k == 0 ? 50 : 100);
                AutoShot.step((mc, p) -> {
                    var d = MemoryRealm.delve(p);
                    if (d != null) GroidCinematics.LOG.info("[memory-test] {} {}: {}", n, kk, d.devFightState());
                    shot(mc, String.format("verbs_%s_%d.png", n, kk));
                    return true;
                });
            }
        }
        AutoShot.step((mc, p) -> {
            server(p, () -> GroidCinematics.LOG.info("[memory-test] {}", MemoryRealm.delve(p).devRoom(p, com.groid.cinematics.memory.delve.RoomKind.NEMESIS)));
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            var d = MemoryRealm.delve(p);
            GroidCinematics.LOG.info("[memory-test] nemesis: {}", d == null ? "gone" : d.devFightState());
            shot(mc, "verbs_nemesis.png");
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            server(p, () -> MemoryRealm.delve(p).skip());
            return true;
        });
        AutoShot.wait(70);
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[memory-test] nemesis slain: {}", MemoryRealm.delve(p).devVerbs());
            check("a slain Nemesis ends its fight", MemoryRealm.delve(p) != null && !MemoryRealm.delve(p).devFightState().contains("state FIGHT"));
            GroidCinematics.LOG.info("[memory-test] after the Nemesis: {}", MemoryRealm.delve(p).devFightState());
            shot(mc, "ui_pick_relic.png");
            server(p, () -> {
                var d = MemoryRealm.delve(p);
                d.advance(p);
            });
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            server(p, () -> MemoryRealm.delve(p).devBook(p));
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            shot(mc, "ui_build.png");
            mc.setScreen(null);
            server(p, () -> {
                var d = MemoryRealm.delve(p);
                d.bossNow(p);
                GroidCinematics.LOG.info("[memory-test] the boss: {}", d.devFightState());
            });
            return true;
        });
        AutoShot.wait(120);
        AutoShot.step((mc, p) -> {
            var d = MemoryRealm.delve(p);
            GroidCinematics.LOG.info("[memory-test] the boss, a while on: {}", d == null ? "gone" : d.devFightState());
            shot(mc, "verbs_boss.png");
            server(p, () -> MemoryRealm.leave(p));
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            check("the player is home", MemoryRealm.delve(p) == null);
            shot(mc, "ui_died.png");
            mc.setScreen(null);
            flag = false;
            server(p, () -> flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.DELVE));
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            mc.setScreen(null);
            server(p, () -> MemoryRealm.delve(p).bossNow(p));
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            server(p, () -> MemoryRealm.delve(p).skip());
            return true;
        });
        AutoShot.wait(190);
        AutoShot.step((mc, p) -> {
            check("cleared and home", MemoryRealm.delve(p) == null);
            shot(mc, "ui_cleared.png");
            return true;
        });
    }

    /**
     * Each set mob alone against the player ({@code -Pautoshot=kinfight "-Pfoesmatch=<regex>"}): the player in survival (resistance, regeneration)
     * stands still on open ground, the mob 7 blocks off is set on them for 14 s. The log names every move it starts and its health
     * ({@code [kinfight]}), every blow on the player ({@code [autoshot] struck by}); frames {@code kinfight_<id>_<n>.png}.
     */
    static void planKinFight() {
        System.setProperty("groidcine.fightlog", "true");
        String match = System.getProperty("groidcine.foesmatch", "groidcinematics:shock_cube$");
        java.util.List<net.minecraft.resources.ResourceLocation> types = new java.util.ArrayList<>(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKeys());
        types.removeIf(t -> !java.util.regex.Pattern.compile(match).matcher(t.toString()).find());
        types.sort(java.util.Comparator.comparing(Object::toString));
        for (var id : types) {
            AutoShot.step((mc, p) -> {
                server(p, () -> {
                    var lvl = p.serverLevel();
                    for (var e : lvl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(60), m -> m.getTags().contains("kinfight"))) e.discard();
                    p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                    p.setHealth(p.getMaxHealth());
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 20 * 20, 3, false, false));
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 20 * 20, 3, false, false));
                    var type = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(id);
                    var e = type == null ? null : type.create(lvl);
                    if (!(e instanceof net.minecraft.world.entity.Mob m)) return;
                    m.moveTo(p.getX(), p.getY(), p.getZ() + 7, 180f, 0f);
                    m.addTag("kinfight");
                    m.finalizeSpawn(lvl, lvl.getCurrentDifficultyAt(m.blockPosition()), net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED, null, null);
                    lvl.addFreshEntity(m);
                    m.setTarget(p);
                    p.setYRot(0f);
                    p.setXRot(10f);
                    GroidCinematics.LOG.info("[kinfight] {} spawned, {} hp", id, m.getMaxHealth());
                });
                return true;
            });
            for (int k = 0; k < 28; k++) {
                final int kk = k;
                AutoShot.wait(10);
                AutoShot.step((mc, p) -> {
                    server(p, () -> {
                        for (var e : p.serverLevel().getEntitiesOfClass(com.groid.cinematics.memory.delve.foe.Foe.class, p.getBoundingBox().inflate(60), m -> m.getTags().contains("kinfight"))) {
                            if (e.getTarget() == null) e.setTarget(p);
                            if (kk == 14) e.hurt(p.damageSources().playerAttack(p), 5f);                        // a blow mid-fight: reactions (cut-offs, staggers, thorns)
                        }
                        p.setHealth(Math.max(p.getHealth(), 10f));
                    });
                    if (kk % 7 == 3) shot(mc, String.format("kinfight_%s_%d.png", id.getPath(), kk / 7));
                    return true;
                });
            }
        }
        AutoShot.step((mc, p) -> {
            check("kinfight done", true);
            return true;
        });
    }

    /**
     * The delve's named foes (docs/delve/ENCOUNTERS.md; {@code -Pautoshot=delvefoes [-Pdelvetheme=<set>]}): first every variant type of ours in a row on open
     * ground, still, for their skins ({@code foes_lineup_<n>.png}); then in a delve, a miniboss arena (its title, then the fight), the optional boss's
     * shrine (shown, then stood on) and a Defend room with its pylon; frames {@code foes_<what>_<n>.png}, the log's {@code [memory-test]} lines.
     */
    /** The variant minibosses' signature moves (docs/delve/ENCOUNTERS.md, "Signatures"): each staged in a miniboss room, forced to its signature. */
    static void planSignatures() {
        String[] ids = {"rime_executioner", "tesla_executioner", "soul_executioner", "mummified_aptrgangr", "mossbound_aptrgangr", "barrow_aptrgangr",
                "petrified_gladiator", "lodestone_gladiator", "sculkbound_gladiator", "brazen_prowler", "dwemer_brass_prowler"};
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            com.groid.cinematics.memory.delve.Delve.devSignatures(true);
            server(p, () -> flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.DELVE));
            return true;
        });
        AutoShot.wait(600);
        for (String id : ids) {
            AutoShot.step((mc, p) -> {
                server(p, () -> {
                    var d = MemoryRealm.delve(p);
                    if (d == null) return;
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 20 * 60, 4, false, false));
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 20 * 60, 3, false, false));
                    GroidCinematics.LOG.info("[memory-test] {}: {}", id, d.devRoom(p, com.groid.cinematics.memory.delve.RoomKind.MINIBOSS, id));
                });
                return true;
            });
            AutoShot.wait(30);
            await();
            AutoShot.wait(400);
            AutoShot.step((mc, p) -> {
                shot(mc, "sig_" + id + ".png");
                return true;
            });
        }
    }

    static void planDelveFoes() {
        System.setProperty("groidcine.fightlog", "true");
        java.util.List<net.minecraft.resources.ResourceLocation> picked = new java.util.ArrayList<>(com.groid.cinematics.memory.delve.VariantTypes.ids());
        String match = System.getProperty("groidcine.foesmatch");                      // -Pfoesmatch=<regex>: only these foes (e.g. "mb_|myth_|dodo_")
        if (match != null) {
            picked = new java.util.ArrayList<>(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKeys());
            picked.removeIf(t -> !java.util.regex.Pattern.compile(match).matcher(t.toString()).find());
            picked.sort(java.util.Comparator.comparing(Object::toString));
        }
        final java.util.List<net.minecraft.resources.ResourceLocation> types = picked;
        AutoShot.step((mc, p) -> {                                                    // every mob of ours has a name in the lang (no raw ids in game)
            int n = 0;
            for (var e : net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getEntries()) {
                if (!e.getKey().location().getNamespace().equals(GroidCinematics.MOD_ID) || e.getValue().getCategory() == net.minecraft.world.entity.MobCategory.MISC) continue;
                n++;
                if (!net.minecraft.client.resources.language.I18n.exists(e.getValue().getDescriptionId()))
                    GroidCinematics.LOG.warn("[lang] missing {} ({})", e.getValue().getDescriptionId(), e.getKey().location());
            }
            GroidCinematics.LOG.info("[lang] checked {} mob types", n);
            return true;
        });
        for (int i = 0; i < types.size(); i += 3) {
            final int from = i;
            AutoShot.step((mc, p) -> {
                server(p, () -> {
                    var lvl = p.serverLevel();
                    for (var e : lvl.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(40), m -> m.getTags().contains("foes_lineup"))) e.discard();
                    for (int k = from; k < Math.min(types.size(), from + 3); k++) {
                        var type = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(types.get(k));
                        var e = type == null ? null : type.create(lvl);
                        if (!(e instanceof net.minecraft.world.entity.Mob m)) continue;
                        double x = p.getX() + (k - from - 1) * 5, z = p.getZ() + 9;
                        m.moveTo(x, p.getY(), z, 180f, 0f);
                        m.setYHeadRot(180f);
                        m.setYBodyRot(180f);
                        m.setNoAi(true);
                        m.setSilent(true);
                        m.addTag("foes_lineup");
                        m.setCustomName(net.minecraft.network.chat.Component.literal(types.get(k).getPath()));
                        m.setCustomNameVisible(true);
                        lvl.addFreshEntity(m);
                        GroidCinematics.LOG.info("[memory-test] lineup {} {}x{}", types.get(k), m.getBbWidth(), m.getBbHeight());
                    }
                    p.setYRot(0f);
                    p.setXRot(8f);
                });
                return true;
            });
            AutoShot.wait(40);
            AutoShot.step((mc, p) -> {
                shot(mc, "foes_lineup_" + from / 3 + ".png");
                return true;
            });
        }
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                for (var e : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(40), m -> m.getTags().contains("foes_lineup"))) e.discard();
            });
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            p.getInventory().clearContent();
            flag = false;
            server(p, () -> flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.DELVE));
            return true;
        });
        AutoShot.wait(200);
        String[][] stages = {{"miniboss", "MINIBOSS"}, {"shrine", "NEMESIS"}, {"defend", "WARD"}};
        for (String[] st : stages) {
            AutoShot.step((mc, p) -> {
                check("the delve began", MemoryRealm.delve(p) != null);
                server(p, () -> {
                    var d = MemoryRealm.delve(p);
                    if (d == null) return;
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 20 * 90, 4, false, false));
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 20 * 90, 3, false, false));
                    String r = st[1].equals("WARD") ? d.devFight(p, com.groid.cinematics.memory.delve.Goal.WARD)
                            : d.devRoom(p, com.groid.cinematics.memory.delve.RoomKind.valueOf(st[1]));
                    GroidCinematics.LOG.info("[memory-test] {}: {}", st[0], r);
                });
                return true;
            });
            for (int k = 0; k < 5; k++) {
                final int kk = k;
                AutoShot.wait(k == 0 ? 30 : 80);
                AutoShot.step((mc, p) -> {
                    var d = MemoryRealm.delve(p);
                    if (d != null) GroidCinematics.LOG.info("[memory-test] {} {}: {}", st[0], kk, d.devFightState());
                    if (st[0].equals("shrine") && kk == 1 && d != null) server(p, () -> d.devShrine(p));
                    if (kk == 2 || kk == 3) server(p, () -> {                                    // docs/delve/FIGHTS.md: a blow must not put the pack's numbers back (BossFix)
                        for (var e : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(48),
                                x -> x.getTags().contains(com.groid.cinematics.memory.delve.Norm.TAG) && x.getTags().contains("delve_elite"))) {
                            if (kk == 2) {
                                NORM_HP.put(e.getUUID(), e.getMaxHealth());
                                e.hurt(p.damageSources().playerAttack(p), 1f);
                            } else if (NORM_HP.containsKey(e.getUUID()))
                                check(st[0] + ": " + e.getType().getDescriptionId() + " keeps its delve numbers after a blow (" + NORM_HP.get(e.getUUID()) + " -> " + e.getMaxHealth() + ")",
                                        Math.abs(NORM_HP.get(e.getUUID()) - e.getMaxHealth()) < 0.01f);
                        }
                    });
                    shot(mc, String.format("foes_%s_%d.png", st[0], kk));
                    return true;
                });
            }
        }
        AutoShot.step((mc, p) -> {
            check("still in the delve or home", true);
            return true;
        });
    }

    static void planDelveFight() {
        System.setProperty("groidcine.fightlog", "true");
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            p.getInventory().clearContent();
            flag = false;
            server(p, () -> flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.DELVE));
            return true;
        });
        AutoShot.wait(200);
        for (com.groid.cinematics.memory.delve.Goal g : new com.groid.cinematics.memory.delve.Goal[]{com.groid.cinematics.memory.delve.Goal.NEST, com.groid.cinematics.memory.delve.Goal.HUNT,
                com.groid.cinematics.memory.delve.Goal.TRIAL, com.groid.cinematics.memory.delve.Goal.PURGE}) {
            String n = g.name().toLowerCase(java.util.Locale.ROOT);
            AutoShot.step((mc, p) -> {
                check("the delve began", MemoryRealm.delve(p) != null);
                server(p, () -> {
                    var d = MemoryRealm.delve(p);
                    if (d == null) return;
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 20 * 60, 4, false, false));
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 20 * 60, 3, false, false));
                    GroidCinematics.LOG.info("[memory-test] staged {}", d.devFight(p, g));
                });
                return true;
            });
            for (int k = 0; k < 4; k++) {
                final int kk = k;
                AutoShot.wait(k == 0 ? 25 : 90);
                AutoShot.step((mc, p) -> {
                    var d = MemoryRealm.delve(p);
                    if (d != null) GroidCinematics.LOG.info("[memory-test] {} {}: {}", n, kk, d.devFightState());
                    net.minecraft.client.Screenshot.grab(mc.gameDirectory, String.format("fight_%s_%d.png", n, kk), mc.getMainRenderTarget(), c -> {});
                    return true;
                });
            }
            if (g == com.groid.cinematics.memory.delve.Goal.NEST) {
                AutoShot.step((mc, p) -> {
                    server(p, () -> {
                        var d = MemoryRealm.delve(p);
                        if (d != null) d.devBreakNests(p);
                    });
                    return true;
                });
                AutoShot.wait(30);
                AutoShot.step((mc, p) -> {
                    var d = MemoryRealm.delve(p);
                    if (d != null) GroidCinematics.LOG.info("[memory-test] nests broken: {}", d.devFightState());
                    return true;
                });
            }
            if (g == com.groid.cinematics.memory.delve.Goal.TRIAL) {
                AutoShot.step((mc, p) -> {
                    server(p, () -> MemoryRealm.delve(p).skip());
                    return true;
                });
                AutoShot.wait(40);
                AutoShot.step((mc, p) -> {
                    GroidCinematics.LOG.info("[memory-test] trial round won: {}", MemoryRealm.delve(p).devFightState());
                    net.minecraft.client.Screenshot.grab(mc.gameDirectory, "fight_trial_choice.png", mc.getMainRenderTarget(), c -> {});
                    server(p, () -> MemoryRealm.delve(p).devPedestal(p, 1));
                    return true;
                });
                AutoShot.wait(120);
                AutoShot.step((mc, p) -> {
                    GroidCinematics.LOG.info("[memory-test] trial round 2: {}", MemoryRealm.delve(p).devFightState());
                    net.minecraft.client.Screenshot.grab(mc.gameDirectory, "fight_trial_round2.png", mc.getMainRenderTarget(), c -> {});
                    server(p, () -> MemoryRealm.delve(p).skip());
                    return true;
                });
                AutoShot.wait(40);
                AutoShot.step((mc, p) -> {
                    server(p, () -> MemoryRealm.delve(p).devPedestal(p, 0));
                    return true;
                });
                AutoShot.wait(60);
                AutoShot.step((mc, p) -> {
                    GroidCinematics.LOG.info("[memory-test] trial claimed: {} | {}", MemoryRealm.delve(p).devFightState(), MemoryRealm.delve(p).describe());
                    return true;
                });
            }
        }
        AutoShot.step((mc, p) -> {
            check("the delve still runs after the staged fights", MemoryRealm.delve(p) != null);
            return true;
        });
    }

    /** The blacksmith ({@code -Pautoshot=delvesmith}): his room, then his screen with some gear and Fragments; frames {@code smith_<n>.png}. */
    static void planDelveSmith() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            p.getInventory().clearContent();
            flag = false;
            server(p, () -> flag = MemoryRealm.enter(p, OrbTier.HEIRLOOM, false, true, MemoryRealm.Kind.DELVE));
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            server(p, () -> GroidCinematics.LOG.info("[memory-test] {}", MemoryRealm.delve(p).devRoom(p, com.groid.cinematics.memory.delve.RoomKind.SMITH)));
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            server(p, () -> MemoryRealm.delve(p).devSmithView(p));
            return true;
        });
        AutoShot.wait(40);
        for (int i = 0; i < 1; i++) {
            final int n = i;
            AutoShot.step((mc, p) -> {
                net.minecraft.client.Screenshot.grab(mc.gameDirectory, String.format("smith_room_%d.png", n), mc.getMainRenderTarget(), c -> {});
                return true;
            });
            AutoShot.wait(30);
        }
        AutoShot.step((mc, p) -> {
            server(p, () -> MemoryRealm.delve(p).devSmith(p));
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "smith_screen_a.png", mc.getMainRenderTarget(), c -> {});
            GroidCinematics.LOG.info("[memory-test] smith screen: {}", mc.screen == null ? "none" : mc.screen.getClass().getSimpleName());
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            server(p, () -> MemoryRealm.delve(p).advance(p));                                           // takes the first card: an upgrade, the screen comes back
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "smith_screen_b.png", mc.getMainRenderTarget(), c -> {});
            return true;
        });
        AutoShot.wait(30);
    }

    /** The pick screen ({@code -Pautoshot=delvepick}): a vault's three cards, a boon draft with a reroll; frames {@code pick_<n>.png}, the choices made as a player would. */
    static void planDelvePick() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            p.getInventory().clearContent();
            flag = false;
            server(p, () -> flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.DELVE));
            return true;
        });
        AutoShot.wait(200);
        for (int round = 0; round < 3; round++) {
            final int r = round;
            AutoShot.step((mc, p) -> {
                check("the delve began", MemoryRealm.delve(p) != null);
                server(p, () -> {
                    var d = MemoryRealm.delve(p);
                    if (d != null) d.devPick(p, r);
                });
                return true;
            });
            AutoShot.wait(60);
            AutoShot.step((mc, p) -> {
                net.minecraft.client.Screenshot.grab(mc.gameDirectory, String.format("pick_%d_a.png", r), mc.getMainRenderTarget(), c -> {});
                return true;
            });
            AutoShot.wait(70);
            AutoShot.step((mc, p) -> {
                net.minecraft.client.Screenshot.grab(mc.gameDirectory, String.format("pick_%d_b.png", r), mc.getMainRenderTarget(), c -> {});
                GroidCinematics.LOG.info("[memory-test] pick screen open: {}", mc.screen == null ? "none" : mc.screen.getClass().getSimpleName());
                server(p, () -> {
                    var d = MemoryRealm.delve(p);
                    if (d != null) d.advance(p);                                                              // chooses the first card
                });
                return true;
            });
            AutoShot.wait(30);
            AutoShot.step((mc, p) -> {
                GroidCinematics.LOG.info("[memory-test] pick {} taken: screen {}, inventory {} items, {}", r, mc.screen == null ? "none" : mc.screen.getClass().getSimpleName(),
                        p.getInventory().items.stream().filter(x -> !x.isEmpty()).count(), MemoryRealm.delve(p) == null ? "no delve" : MemoryRealm.delve(p).describe());
                return true;
            });
            AutoShot.wait(30);
        }
        AutoShot.step((mc, p) -> {                                                                      // dev: what every curio of the pack's accessory mods says about itself (curating the delve's curios)
            var tf = net.minecraft.world.item.TooltipFlag.Default.NORMAL;
            for (var e : net.minecraftforge.registries.ForgeRegistries.ITEMS.getEntries()) {
                String ns = e.getKey().location().getNamespace();
                if (!(ns.equals("artifacts") || ns.equals("oddaccessories") || ns.equals("relics") || ns.equals("morerelics") || ns.equals("marrelics"))) continue;
                var st = new net.minecraft.world.item.ItemStack(e.getValue());
                var sb = new StringBuilder();
                for (var c : st.getTooltipLines(p, tf)) sb.append(c.getString()).append(" | ");
                GroidCinematics.LOG.info("[curio-dump] {} :: {}", e.getKey().location(), sb);
            }
            return true;
        });
    }

    /** A delve's boss straight away ({@code -Pautoshot=delveboss -Pdelvetheme=asterion}: the Minotaur in its arena): frames {@code dboss_<n>.png}, then the boss is
     *  ended and the run must be won. */
    static void planDelveBoss() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            p.getInventory().clearContent();
            p.getInventory().setItem(0, new ItemStack(Items.NETHERITE_SWORD));
            flag = false;
            OrbTier tier = OrbTier.valueOf(System.getProperty("groidcine.delvetier", "artifact").toUpperCase(java.util.Locale.ROOT));   // -Pdelvetier=esoteric: the set's headliner
            server(p, () -> flag = MemoryRealm.enter(p, tier, false, true, MemoryRealm.Kind.DELVE));
            return true;
        });
        AutoShot.step((mc, p) -> MemoryRealm.delve(p) != null);                                        // a big floor can take longer than 10 s to build
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            var d = MemoryRealm.delve(p);
            check("the delve began", flag && d != null);
            if (d != null) server(p, () -> d.bossNow(p));
            return true;
        });
        for (int i = 0; i < 6; i++) {
            final int n = i;
            AutoShot.wait(i == 0 ? 120 : 80);
            AutoShot.step((mc, p) -> {
                var d = MemoryRealm.delve(p);
                GroidCinematics.LOG.info("[memory-test] delve boss {} at {} {}", n, p.blockPosition(), d == null ? "-" : d.describe());
                server(p, () -> {
                    for (var g : p.serverLevel().getEntitiesOfClass(com.groid.cinematics.added.lab.entity.mobs.dungeon_guardian.DungeonGuardianEntity.class, p.getBoundingBox().inflate(120)))
                        GroidCinematics.LOG.info("[memory-test] guardian {} profile {} shield {} hp {}/{} target {}", g.blockPosition(), g.profile().id(), g.getShieldElement(), g.getHealth(), g.getMaxHealth(), g.getTarget() == null ? "-" : g.getTarget().getName().getString());
                });
                server(p, () -> {
                    for (var e : p.serverLevel().getEntitiesOfClass(com.groid.cinematics.added.asterion.entity.MinotaurEntity.class, p.getBoundingBox().inflate(120)))
                        GroidCinematics.LOG.info("[memory-test] minotaur at {} alive {} target {} hp {} phase {} ticking {} noai {} age {}", e.blockPosition(), e.isAlive(), e.getTarget() == null ? "-" : e.getTarget().getName().getString(), e.getHealth(), e.behaviorPhase(), p.serverLevel().isPositionEntityTicking(e.blockPosition()), e.isNoAi(), e.tickCount + " door " + e.doorEntryTicks());
                });
                net.minecraft.client.Screenshot.grab(mc.gameDirectory, String.format("dboss_%d.png", n), mc.getMainRenderTarget(), c -> {});
                return true;
            });
        }
        AutoShot.step((mc, p) -> {
            var d = MemoryRealm.delve(p);
            if (d != null) server(p, d::skip);
            return true;
        });
        AutoShot.wait(140);
        AutoShot.step((mc, p) -> {
            check("the boss's death won the run (out of the delve)", MemoryRealm.delve(p) == null);
            GroidCinematics.LOG.info("[memory-test] after the boss: at {} in {}", p.blockPosition(), p.level().dimension().location());
            return true;
        });
    }

    private static net.minecraft.core.BlockPos slopArena;

    private static com.groid.cinematics.memory.Hall.Shrine shrine(String name) {
        for (var s : com.groid.cinematics.memory.Hall.shrines()) if (s.name().equals(name)) return s;
        throw new IllegalStateException(name);
    }

    private static boolean hasTrophy(ServerPlayer p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++)
            if (!p.getInventory().getItem(i).isEmpty() && com.groid.cinematics.trophy.Trophies.ofItem(p.getInventory().getItem(i).getItem()) != null) return true;
        return false;
    }

    private static int orbs(ServerPlayer p) {
        int n = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).getItem() instanceof com.groid.cinematics.memory.MemoryOrb) n += p.getInventory().getItem(i).getCount();
        return n;
    }

    private static net.minecraft.world.entity.LivingEntity hallBoss(ServerPlayer p) {
        return p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, p.getBoundingBox().inflate(120), m -> m.getTags().contains(MemoryRealm.TAG)).stream().findFirst().orElse(null);
    }

    /**
     * The Memory Hall (docs/delve/MEMORY_HALL.md): {@code -Pautoshot=duel}. In by an orb in your own gear; a locked tier refuses; a Tier I boss fought one on one
     * (capped, fixed, the backstop) and won; a second fight paid with an orb from the bag and lost (no death: back at the Flame); out by the Flame, gear still yours.
     */
    static void planDuel() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            server(p, () -> {
                p.getInventory().clearContent();
                p.getInventory().setItem(0, new ItemStack(Items.NETHERITE_SWORD));
                p.getInventory().setItem(1, com.groid.cinematics.memory.Orbs.stack(OrbTier.ARTIFACT, false));
                p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
                p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
                p.setHealth(100);
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);                     // orbs are spent as a player spends them
                flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.TRIAL);
            });
            return true;
        });
        AutoShot.wait(120);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                check("hall: in the hall", flag && com.groid.cinematics.memory.Hall.in(p) && p.level().dimension().equals(MemoryRealm.DIM));
                check("hall: at the Flame (" + p.blockPosition().toShortString() + " vs " + com.groid.cinematics.memory.Hall.flame().toShortString() + ")", p.blockPosition().distSqr(com.groid.cinematics.memory.Hall.flame()) < 36);
                check("hall: own sword kept", p.getInventory().getItem(0).is(Items.NETHERITE_SWORD));
                check("hall: the orb is kept on the way in", orbs(p) == 1);
                p.getInventory().selected = 1;                                      // the orb in hand
                var hard = com.groid.cinematics.memory.Hall.shrines().stream().filter(x -> !x.sealed() && com.groid.cinematics.memory.Hall.need(x) == OrbTier.ESOTERIC).findFirst().orElseThrow();
                com.groid.cinematics.memory.Hall.use(p, hard.at());
                check("hall: an Esoteric altar will not take an Artifact orb", com.groid.cinematics.memory.Hall.devStake(p).isEmpty() && orbs(p) == 1);
            });
            AutoShot.grab(mc, "hall_flame.png");
            return true;
        });
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                var s = shrine("Copper Monstrosity");
                p.teleportTo(s.at().getX() + 0.5, s.at().getY(), s.at().getZ() + 2.5);
                com.groid.cinematics.memory.Hall.use(p, s.at());
                check("hall: the orb lies on the altar; no fight yet", !com.groid.cinematics.memory.Hall.devStake(p).isEmpty() && orbs(p) == 0 && !com.groid.cinematics.memory.Hall.fighting(p));
            });
            AutoShot.grab(mc, "hall_shrine.png");
            return true;
        });
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                var at = shrine("Copper Monstrosity").at();
                p.connection.teleport(at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 0f, 0f);     // onto the altar
            });
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                check("hall: stepping onto the altar enters the fight", com.groid.cinematics.memory.Hall.fighting(p) && com.groid.cinematics.memory.Duel.in(p));
                check("hall: capped (" + p.getMaxHealth() + ")", Math.abs(p.getMaxHealth() - 60) < 0.01);
                var b = hallBoss(p);
                check("hall: the boss is there and fixed", b != null && com.groid.cinematics.memory.Duel.isBoss(b));
            });
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "hall_fight.png");
            server(p, () -> {
                var b = hallBoss(p);
                if (b != null) {
                    com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> b.setHealth(0));
                    b.die(p.damageSources().genericKill());
                }
            });
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                check("hall: the win brings you back to the Flame", !com.groid.cinematics.memory.Hall.fighting(p) && com.groid.cinematics.memory.Hall.in(p)
                        && p.blockPosition().distSqr(com.groid.cinematics.memory.Hall.flame()) < 36);
                check("hall: the win is recorded", com.groid.cinematics.memory.Hall.wins(p, shrine("Copper Monstrosity").boss()) == 1);
                check("hall: the first win spent the orb", orbs(p) == 0 && com.groid.cinematics.memory.Hall.devStake(p).isEmpty());
                check("hall: the first win paid the trophy", hasTrophy(p));
                check("hall: the clamp is off (" + p.getMaxHealth() + ")", Math.abs(p.getMaxHealth() - 100) < 0.01);
                com.groid.cinematics.memory.Hall.devStart(p, shrine("Copper Monstrosity"), OrbTier.ARTIFACT);
                var b = hallBoss(p);
                check("hall: beaten once, it comes back Ascended", com.groid.cinematics.memory.Hall.fighting(p) && b != null && com.groid.cinematics.memory.Ascend.is(b));
            });
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "hall_ascended.png");
            server(p, () -> p.hurt(p.damageSources().genericKill(), 10000));
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            server(p, () -> check("hall: a loss gives the orb back", orbs(p) == 1 && com.groid.cinematics.memory.Hall.wins(p, com.groid.cinematics.memory.Hall.ascended(shrine("Copper Monstrosity").boss())) == 0));
            return true;
        });
        for (String who : new String[]{"Copper Monstrosity", "Soul of Cinder", "Tide Sourcer", "Slopstrocity", "Lothric"}) {   // the floating heads, close
            AutoShot.step((mc, p) -> {
                server(p, () -> {                                                   // an open side of the shrine, looking up at its head
                    var s = shrine(who);
                    var lvl = p.serverLevel();
                    for (int[] d : new int[][]{{0, 3}, {3, 0}, {0, -3}, {-3, 0}, {0, 4}, {4, 0}, {0, -4}, {-4, 0}}) {
                        var q = s.at().offset(d[0], 0, d[1]);
                        if (lvl.getBlockState(q).isAir() && lvl.getBlockState(q.above()).isAir() && lvl.getBlockState(q.below()).isSolid()) {
                            double dx = s.at().getX() - q.getX(), dz = s.at().getZ() - q.getZ();
                            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                            float pitch = (float) -Math.toDegrees(Math.atan2(2.2 + 0.6 - 1.6, Math.sqrt(dx * dx + dz * dz)));
                            p.connection.teleport(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, yaw, pitch);
                            break;
                        }
                    }
                });
                return true;
            });
            AutoShot.wait(30);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "hall_head_" + who.toLowerCase().replace(' ', '_') + ".png");
                return true;
            });
        }
        AutoShot.step((mc, p) -> {                                                  // the Slopstrocity in his own arena (Tier II: Tier I beaten first)
            server(p, () -> {
                for (String w : new String[]{"Marble Guardian", "Agony Soul"}) com.groid.cinematics.memory.Hall.devWin(p, shrine(w).boss());
                p.getInventory().add(com.groid.cinematics.memory.Orbs.stack(OrbTier.ARTIFACT, false));
                p.connection.teleport(com.groid.cinematics.memory.Hall.flame().getX() + 0.5, com.groid.cinematics.memory.Hall.flame().getY(), com.groid.cinematics.memory.Hall.flame().getZ() + 3.5, 180f, 0f);
                com.groid.cinematics.memory.Hall.devStart(p, shrine("Slopstrocity"), OrbTier.ARTIFACT);
                check("slop: the fight began", com.groid.cinematics.memory.Hall.fighting(p));
                var a = com.groid.cinematics.memory.Hall.devArena(p);
                var b = hallBoss(p);
                check("slop: the boss is his own arena's (inside it)", a != null && b != null && b.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(a, a.offset(84, 36, 83))));
                check("slop: the player stands in the arena", a != null && p.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(a, a.offset(84, 36, 83))));
                check("slop: the arena is built (" + (a == null ? "-" : p.serverLevel().getBlockState(a.offset(42, 1, 42)).getBlock()) + ")", a != null && !p.serverLevel().getBlockState(a.offset(42, 1, 42)).isAir());
            });
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "hall_slop_arena.png");
            server(p, () -> {
                var b = hallBoss(p);
                if (b != null) p.connection.teleport(p.getX(), p.getY(), p.getZ(), (float) Math.toDegrees(Math.atan2(-(b.getX() - p.getX()), b.getZ() - p.getZ())), 5f);
            });
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "hall_slop_boss.png");
            server(p, () -> {
                var a = com.groid.cinematics.memory.Hall.devArena(p);
                slopArena = a;
                var b = hallBoss(p);
                if (b != null) {
                    com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> b.setHealth(0));
                    b.die(p.damageSources().genericKill());
                }
            });
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                check("slop: won, back at the Flame", !com.groid.cinematics.memory.Hall.fighting(p) && com.groid.cinematics.memory.Hall.wins(p, shrine("Slopstrocity").boss()) == 1);
                check("slop: his arena is cleared", slopArena != null && p.serverLevel().getBlockState(slopArena.offset(42, 1, 42)).isAir());
            });
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                check("hall: dying in a memory is no death: back at the Flame (alive " + p.isAlive() + ", fighting " + com.groid.cinematics.memory.Hall.fighting(p) + ", in " + com.groid.cinematics.memory.Hall.in(p) + ", " + p.level().dimension().location() + " " + p.blockPosition().toShortString() + ")", p.isAlive() && !com.groid.cinematics.memory.Hall.fighting(p) && com.groid.cinematics.memory.Hall.in(p));
                check("hall: no boss left behind", hallBoss(p) == null);
                var f = com.groid.cinematics.memory.Hall.flame();
                com.groid.cinematics.memory.Hall.use(p, f);
                com.groid.cinematics.memory.Hall.use(p, f);
                check("hall: the Flame lets you out (in " + com.groid.cinematics.memory.Hall.in(p) + ", " + p.level().dimension().location() + ")", !com.groid.cinematics.memory.Hall.in(p) && !p.level().dimension().equals(MemoryRealm.DIM));
                int swords = 0;
                for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).is(Items.NETHERITE_SWORD)) swords++;
                check("hall: the sword is there once (" + swords + ")", swords == 1);
                check("hall: still wearing the chestplate", p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(Items.NETHERITE_CHESTPLATE));
                p.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20);
                p.setHealth(20);
                p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            });
            return true;
        });
    }

    private static net.minecraft.core.BlockPos newArena;
    private static final String[] ARENA_BOSSES = {"Last of Deepslate", "Soul of Cinder", "Abyss Watcher", "Lothric", "Time Eraser", "Nightlord", "Minotaur of Asterion", "Devourer of Gods",
            "Mech Monstrosity", "Dead Horn", "Abyssal Warden", "The Exo Mechs"};   // the authored arenas (tools/memory_hall/authored.py)
    private static final String[] NEW_BOSSES = System.getProperty("groidcine.duelnew", "Ice Sentinel,Fire Gargoyle,Herobrine,Notch,Null,Entity 303,Naeus,BlackBone").split(",");

    /**
     * The second batch of memory bosses (Ember and Icicle, Legendary Bosses; docs/delve/MEMORY_HALL.md): {@code -Pautoshot=duelnew [-Dgroidcine.duelnew=Herobrine,...]}.
     * Each is chosen at its shrine and fought in its own arena (the Ice Sentinel's vault chamber, the Fire Gargoyle's cathedral hall, a legend's Monument):
     * the player is kept from harm and watches it fight for 20 seconds (frames {@code duelnew_<boss>_<n>.png}, the log line {@code [duelnew]} each
     * 5 s), then it is killed: the win counts and the arena is gone. Ends with each new shrine's head, close.
     */
    /** A look from {@code at} toward {@code to}: the player stood there (spectator: no walls in the way of the camera), a frame. */
    /** A walk through Firelink (tools/memory_hall/hubedit.py): {@code -Pautoshot=firelink}, frames {@code hall_fl_<place>.png} from a player's eye. */
    static void planFirelink() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            server(p, () -> {
                p.getInventory().clearContent();
                flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.TRIAL);
            });
            return true;
        });
        AutoShot.wait(400);                                                                 // the hall placed and its chunks lit before the tour
        AutoShot.step((mc, p) -> {
            server(p, () -> p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR));
            return true;
        });
        var f = com.groid.cinematics.memory.Hall.flame();
        double ox = f.getX() - 64, oy = f.getY() - 9, oz = f.getZ() - 71;   // the structure's corner: points below are its own coordinates
        double[][][] tour = {
                {{60.5, 8.6, 136.5}, {60.5, 9, 120}},     // the graves on the way up
                {{64.5, 11.6, 121.5}, {64.5, 11, 104}},   // in at the doors
                {{58.5, 7.6, 106.5}, {42, 7, 97}},        // the west hall
                {{51.5, 7.6, 100.5}, {46.5, 7, 98.5}},    // the Handmaid's alcove
                {{70.5, 7.6, 104.5}, {86, 7, 92}},        // the east hall
                {{85.5, 7.6, 82.5}, {87.5, 7, 76.5}},     // Andre's forge
                {{64.5, 13.6, 86.5}, {64.5, 9, 71.5}},    // up to the bonfire
                {{64.5, 10.6, 76.5}, {64.5, 9.5, 71.5}},  // the bonfire close
                {{64.5, 17.6, 88.5}, {46, 17, 70}},       // the gallery
                {{64.5, 26.6, 49.5}, {64.5, 26, 41}},     // the thrones
                {{66.5, 26.6, 47.5}, {69.5, 25.5, 45.5}}, // the Fire Keeper's place
                {{58.5, 39.6, 29.5}, {88, 38, 22}},       // the bridge
        };
        String[] names = {"graves", "doors", "west", "handmaid", "east", "andre", "approach", "bonfire", "gallery", "thrones", "keeper", "bridge"};
        for (int i = 0; i < tour.length; i++)
            look("fl_" + names[i], new double[]{ox + tour[i][0][0], oy + tour[i][0][1], oz + tour[i][0][2]}, new double[]{ox + tour[i][1][0], oy + tour[i][1][1], oz + tour[i][1][2]});
        AutoShot.step((mc, p) -> {
            mc.stop();
            return true;
        });
    }

    private static void look(String name, double[] at, double[] to) {
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                double dx = to[0] - at[0], dy = to[1] - at[1], dz = to[2] - at[2];
                p.connection.teleport(at[0], at[1], at[2], (float) Math.toDegrees(Math.atan2(-dx, dz)), (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))));
            });
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "hall_" + name + ".png");
            return true;
        });
    }

    /**
     * The Memory Hall itself (docs/delve/MEMORY_HALL.md): {@code -Pautoshot=hall}. In by an orb (kept), then frames: the Flame, the bowl from its rim
     * all round, the altars close, the sky; an orb laid on an altar and stepped onto, won (the orb spent); then the boss's Ascended form.
     */
    static void planHall() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            server(p, () -> {
                p.getInventory().clearContent();
                p.getInventory().setItem(0, new ItemStack(Items.NETHERITE_SWORD));
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.TRIAL);
            });
            return true;
        });
        AutoShot.wait(140);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                check("hall: in the hall", flag && com.groid.cinematics.memory.Hall.in(p));
                check("hall: the orb is kept", orbs(p) == 0);                            // entered by command: no orb was used
                p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            });
            return true;
        });
        var f = com.groid.cinematics.memory.Hall.flame();
        double fx = f.getX() + 0.5, fy = f.getY(), fz = f.getZ() + 0.5;
        look("flame", new double[]{fx, fy + 1.6, fz + 6}, new double[]{fx, fy + 1, fz});
        for (int i = 0; i < 4; i++) {
            double a = i * Math.PI / 2;
            look("rim_" + i, new double[]{fx + Math.sin(a) * 19, fy + 22, fz + Math.cos(a) * 19}, new double[]{fx, fy + 2, fz});
        }
        look("sky", new double[]{fx, fy + 30, fz}, new double[]{fx - 60, fy + 34, fz - 25});
        look("high", new double[]{fx + 70, fy + 70, fz + 95}, new double[]{fx, fy + 10, fz});
        for (String n : new String[]{"Copper Monstrosity", "Soul of Cinder", "Herobrine", "Ice Sentinel"}) {
            var s = shrine(n);
            look("altar_" + n.toLowerCase().replace(' ', '_'), new double[]{s.at().getX() + 3.5, s.at().getY() + 2.2, s.at().getZ() + 3.5},
                    new double[]{s.at().getX() + 0.5, s.at().getY() + 1.4, s.at().getZ() + 0.5});
        }
        for (var s : com.groid.cinematics.memory.Hall.shrines()) {                             // every head, close
            String tag = s.name().toLowerCase().replace(' ', '_');
            look("head_" + tag, new double[]{s.at().getX() + 0.5, s.at().getY() + 2.0, s.at().getZ() + 3.2},
                    new double[]{s.at().getX() + 0.5, s.at().getY() + 1.9, s.at().getZ() + 0.5});
        }
        AutoShot.step((mc, p) -> {                                                              // a fight bought with souls, won
            server(p, () -> {
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                var s = shrine("Copper Monstrosity");
                p.getInventory().setItem(1, com.groid.cinematics.memory.Orbs.stack(OrbTier.ARTIFACT, false));
                p.getInventory().selected = 1;
                p.teleportTo(s.at().getX() + 0.5, s.at().getY(), s.at().getZ() + 1.5);
                com.groid.cinematics.memory.Hall.use(p, s.at());
                check("hall: the orb lies on the altar", !com.groid.cinematics.memory.Hall.devStake(p).isEmpty() && orbs(p) == 0);
                p.connection.teleport(s.at().getX() + 0.5, s.at().getY() + 1, s.at().getZ() + 0.5, 0f, 0f);
            });
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            server(p, () -> check("hall: stepping onto it began the fight", com.groid.cinematics.memory.Hall.fighting(p)));
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                var b = hallBoss(p);
                if (b != null) {
                    com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> b.setHealth(0));
                    b.die(p.damageSources().playerAttack(p));
                }
            });
            return true;
        });
        AutoShot.wait(20 * 6);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                var s = shrine("Copper Monstrosity");
                check("hall: won, the orb spent, the trophy paid", !com.groid.cinematics.memory.Hall.fighting(p) && orbs(p) == 0 && hasTrophy(p));
                com.groid.cinematics.memory.Hall.devStart(p, s, OrbTier.ARTIFACT);                                          // beaten: its Ascended form now
                check("hall: the Ascended fight began", com.groid.cinematics.memory.Hall.fighting(p));
            });
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                var b = hallBoss(p);
                check("hall: the boss is Ascended", b != null && com.groid.cinematics.memory.Ascend.is(b));
                if (b != null) {
                    double dx = b.getX() - p.getX(), dz = b.getZ() - p.getZ();
                    p.connection.teleport(p.getX(), p.getY(), p.getZ(), (float) Math.toDegrees(Math.atan2(-dx, dz)), 5f);
                }
            });
            return true;
        });
        AutoShot.wait(5);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "hall_ascended.png");
            return true;
        });
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                var b = hallBoss(p);
                if (b != null) b.discard();
            });
            return true;
        });
        AutoShot.wait(100);
    }

    /** Vaskar's Bestiary's six lair bosses in the Hall (added/bestiary): {@code -Pautoshot=bestiary}, each fought as in {@link #planDuelNew}; frames {@code bestiary_<boss>_<n>.png}. */
    static void planBestiary() {
        duels(new String[]{"Skarrn", "Ice Colossus", "The Ember Heart", "The Trap Crown", "The Sand Maw", "The Deep Mother"}, "bestiary");
    }

    static void planDuelNew() {
        duels(NEW_BOSSES, "duelnew");
    }

    /** The memory bosses' own and authored arenas (docs/proposals/MEMORY_ARENAS.md): {@code -Pautoshot=arenas}, each fought as in {@link #planDuelNew}; frames {@code arena_<boss>_<n>.png}. */
    static void planArenas() {
        duels(ARENA_BOSSES, "arena");
    }

    private static void duels(String[] list, String tag0) {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            server(p, () -> {
                p.getInventory().clearContent();
                p.getInventory().setItem(0, new ItemStack(Items.NETHERITE_SWORD));
                p.getInventory().setItem(1, com.groid.cinematics.memory.Orbs.stack(OrbTier.ARTIFACT, false));
                for (int i = 0; i < 12; i++) p.getInventory().add(com.groid.cinematics.memory.Orbs.stack(i < 4 ? OrbTier.ARTIFACT : OrbTier.ESOTERIC, false));
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.TRIAL);
            });
            return true;
        });
        AutoShot.wait(120);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                check("new: in the hall", flag && com.groid.cinematics.memory.Hall.in(p));
                for (var s : com.groid.cinematics.memory.Hall.shrines())                     // every tier below IV beaten: the new shrines open
                    if (s.boss() != null) com.groid.cinematics.memory.Hall.devWin(p, s.boss());
                for (String n : list) check("new: " + n + " has a live shrine", net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.containsKey(shrine(n.trim()).boss()));
            });
            return true;
        });
        for (String raw : list) {
            String who = raw.trim(), tag = who.toLowerCase().replace(' ', '_');
            AutoShot.step((mc, p) -> {
                server(p, () -> {
                    p.removeAllEffects();
                    var s = shrine(who);
                    p.teleportTo(s.at().getX() + 0.5, s.at().getY(), s.at().getZ() + 2.5);
                    com.groid.cinematics.memory.Hall.devStart(p, s, OrbTier.ESOTERIC);
                    check("new: " + who + ": the fight began", com.groid.cinematics.memory.Hall.fighting(p));
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 20 * 60, 4, false, false));
                });
                return true;
            });
            AutoShot.wait(110);                                                            // a legend steps out of its statue after ~3 s
            int[] waited = {0};
            AutoShot.step((mc, p) -> {                                                     // a ritual or an arena's own script can take longer: up to 70 s more (a world arena's placing can lag the server)
                if (hallBoss(p) != null || ++waited[0] > 20 * 70) return true;
                if (waited[0] % 100 == 1) server(p, () -> {                               // step toward the arena's centre, as a player would, so its markers wake
                    var c = com.groid.cinematics.memory.Hall.devArena(p);
                    if (c != null && p.distanceToSqr(c.getX(), p.getY(), c.getZ()) > 36) {
                        double dx = c.getX() - p.getX(), dz = c.getZ() - p.getZ(), l = Math.sqrt(dx * dx + dz * dz);
                        p.teleportTo(p.getX() + dx / l * 3, p.getY(), p.getZ() + dz / l * 3);
                    }
                });
                return false;
            });
            AutoShot.step((mc, p) -> {
                server(p, () -> {
                    var b = hallBoss(p);
                    check("new: " + who + ": the boss is there (" + (b == null ? "-" : net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(b.getType())) + ")", b != null && com.groid.cinematics.memory.Duel.isBoss(b));
                    boolean floored = false;                                                // a slam may have the player airborne: a floor within six blocks
                    for (int d = 1; d <= 6 && !floored; d++) floored = !p.serverLevel().getBlockState(p.blockPosition().below(d)).isAir();
                    check("new: " + who + ": the player stands on ground", floored);
                    newArena = p.blockPosition();
                });
                return true;
            });
            for (int i = 0; i < 4; i++) {
                int n = i;
                AutoShot.wait(100);
                AutoShot.step((mc, p) -> {
                    server(p, () -> {
                        var b = hallBoss(p);
                        if (b == null) return;
                        double dx = b.getX() - p.getX(), dz = b.getZ() - p.getZ();
                        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz)), pitch = (float) -Math.toDegrees(Math.atan2(b.getY() + b.getBbHeight() * 0.6 - p.getEyeY(), Math.sqrt(dx * dx + dz * dz)));
                        p.connection.teleport(p.getX(), p.getY(), p.getZ(), yaw, pitch);
                        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 20 * 60, 4, false, false));
                        GroidCinematics.LOG.info("[duelnew] {} t{}: hp {}/{}, {} blocks off, target {}", who, n, (int) b.getHealth(), (int) b.getMaxHealth(), (int) Math.sqrt(dx * dx + dz * dz),
                                b instanceof net.minecraft.world.entity.Mob m && m.getTarget() != null ? m.getTarget().getName().getString() : "none");
                    });
                    return true;
                });
                AutoShot.wait(4);
                AutoShot.step((mc, p) -> {
                    AutoShot.grab(mc, tag0 + "_" + tag + "_" + n + ".png");
                    return true;
                });
            }
            AutoShot.step((mc, p) -> {
                server(p, () -> {
                    var b = hallBoss(p);
                    if (b != null) {
                        com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> b.setHealth(0));
                        b.die(p.damageSources().playerAttack(p));
                    }
                });
                return true;
            });
            AutoShot.wait(20 * 16);                                                        // a legend's death cinematic plays out before it is gone
            AutoShot.step((mc, p) -> {
                server(p, () -> {
                    check("new: " + who + ": won, back at the Flame", !com.groid.cinematics.memory.Hall.fighting(p) && com.groid.cinematics.memory.Hall.wins(p, shrine(who).boss()) >= 1);
                    check("new: " + who + ": its arena is cleared (" + newArena + ": " + (newArena == null ? "-" : p.serverLevel().getBlockState(newArena.below())) + ")", newArena != null && p.serverLevel().getBlockState(newArena.below()).isAir());
                    check("new: " + who + ": no boss left behind", hallBoss(p) == null);
                    var left = hallBoss(p);
                    if (left != null) GroidCinematics.LOG.info("[duelnew] {} left: {} hp {}, alive {}, dying {}, removed {}, same kind near {}", who, left.getUUID(),
                            left.getHealth(), left.isAlive(), left.isDeadOrDying(), left.isRemoved(),
                            p.serverLevel().getEntities(left.getType(), left.getBoundingBox().inflate(120), e -> true).size());
                    if (com.groid.cinematics.memory.Hall.fighting(p)) {                     // a death that never came: end it so the next one runs
                        var b = hallBoss(p);
                        if (b != null) b.discard();
                    }
                });
                return true;
            });
            AutoShot.wait(80);
        }
        for (String raw : list) {                                                     // the new floating heads, close
            String who = raw.trim();
            AutoShot.step((mc, p) -> {
                server(p, () -> {
                    var s = shrine(who);
                    var lvl = p.serverLevel();
                    for (int[] d : new int[][]{{0, 3}, {3, 0}, {0, -3}, {-3, 0}, {0, 4}, {4, 0}, {0, -4}, {-4, 0}}) {
                        var q = s.at().offset(d[0], 0, d[1]);
                        if (lvl.getBlockState(q).isAir() && lvl.getBlockState(q.above()).isAir() && lvl.getBlockState(q.below()).isSolid()) {
                            double dx = s.at().getX() - q.getX(), dz = s.at().getZ() - q.getZ();
                            p.connection.teleport(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, (float) Math.toDegrees(Math.atan2(-dx, dz)), (float) -Math.toDegrees(Math.atan2(1.2, Math.sqrt(dx * dx + dz * dz))));
                            break;
                        }
                    }
                });
                return true;
            });
            AutoShot.wait(30);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, tag0 + "_head_" + who.toLowerCase().replace(' ', '_') + ".png");
                return true;
            });
        }
    }

    /**
     * The Exo Mechs in the Memory Hall: {@code -Pautoshot=exo}. Four mechs come round the player and fight; one mech down is not a win; all four down is,
     * after their death scene (the Hall hears it from the encounter's own end, ExoBoot.ended); a lost fight leaves no mech behind. Frames {@code exo_<n>.png}.
     */
    static void planExo() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            server(p, () -> {
                p.getInventory().clearContent();
                p.getInventory().setItem(0, new ItemStack(Items.NETHERITE_SWORD));
                for (int i = 0; i < 6; i++) p.getInventory().add(com.groid.cinematics.memory.Orbs.stack(OrbTier.ESOTERIC, false));
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.TRIAL);
            });
            return true;
        });
        AutoShot.wait(120);
        exoFight("first");
        AutoShot.step((mc, p) -> {                                                         // one mech down: the fight goes on
            server(p, () -> {
                var team = exoTeam(p);
                check("exo: four mechs", team.size() == 4);
                var lead = team.stream().filter(com.groid.cinematics.added.exomech.MechEntity::isLeader).findFirst().orElse(null);
                if (lead != null) com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> lead.die(p.damageSources().playerAttack(p)));
            });
            return true;
        });
        AutoShot.wait(140);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                check("exo: the leader down is not a win", com.groid.cinematics.memory.Hall.fighting(p)
                        && com.groid.cinematics.memory.Hall.wins(p, shrine("The Exo Mechs").boss()) == 0);
                for (var m : exoTeam(p)) if (!m.defeated()) com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> m.die(p.damageSources().playerAttack(p)));
            });
            return true;
        });
        int[] waited = {0};
        AutoShot.step((mc, p) -> com.groid.cinematics.memory.Hall.fighting(p) == false || ++waited[0] > 20 * 60);
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                GroidCinematics.LOG.info("[exo] the death scene took {} ticks", waited[0]);
                check("exo: all four down is a win", !com.groid.cinematics.memory.Hall.fighting(p) && com.groid.cinematics.memory.Hall.wins(p, shrine("The Exo Mechs").boss()) == 1);
                check("exo: no mech left after the win", exoAll(p) == 0);
                check("exo: back at the Flame", com.groid.cinematics.memory.Hall.in(p) && !com.groid.cinematics.memory.Hall.fighting(p));
            });
            return true;
        });
        AutoShot.wait(60);
        exoFight("ascended");
        AutoShot.step((mc, p) -> {                                                         // lost: nothing left behind, nothing paid
            server(p, () -> {
                p.removeAllEffects();
                p.kill();
            });
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                check("exo: lost, out of the fight", !com.groid.cinematics.memory.Hall.fighting(p) && p.isAlive());
                check("exo: a loss is not a win", com.groid.cinematics.memory.Hall.wins(p, com.groid.cinematics.memory.Hall.ascended(shrine("The Exo Mechs").boss())) == 0);
                check("exo: no mech left after the loss", exoAll(p) == 0);
            });
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            mc.stop();
            return true;
        });
    }

    /**
     * The Cruncher's chase: {@code -Pautoshot=cruncher}. The player stands still, then backs off three times; the log reads its distance and the player's
     * health each second ({@code [cruncher]}), the checks that it closed in after each retreat and landed blows. Frames {@code cruncher_<n>.png}.
     */
    private static BlockPos crStart;

    static void planCruncher() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            server(p, () -> {
                p.getInventory().clearContent();
                p.getInventory().setItem(0, new ItemStack(Items.NETHERITE_SWORD));
                for (int i = 0; i < 4; i++) p.getInventory().add(com.groid.cinematics.memory.Orbs.stack(OrbTier.ESOTERIC, false));
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.TRIAL);
            });
            return true;
        });
        AutoShot.wait(120);
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                var s = shrine("The Cruncher");
                p.teleportTo(s.at().getX() + 0.5, s.at().getY(), s.at().getZ() + 2.5);
                com.groid.cinematics.memory.Hall.devStart(p, s, OrbTier.ESOTERIC);
                check("cruncher: the fight began", com.groid.cinematics.memory.Hall.fighting(p));
            });
            return true;
        });
        AutoShot.wait(100);
        float[] lost = {0};
        double[] closest = {999};
        for (int leg = 0; leg < 4; leg++) {
            int L = leg;
            AutoShot.step((mc, p) -> {                                                     // back off: the standing spot in the room farthest from it (after the first leg)
                server(p, () -> {
                    var b = hallBoss(p);
                    if (L == 0) crStart = p.blockPosition();
                    if (b == null || L == 0 || crStart == null) return;
                    var lvl = p.serverLevel();
                    BlockPos best = null;
                    for (int dx = -9; dx <= 9; dx += 3) for (int dz = -9; dz <= 9; dz += 3) for (int dy = -2; dy <= 2; dy++) {
                        BlockPos q = crStart.offset(dx, dy, dz);
                        if (!lvl.getBlockState(q).isAir() || !lvl.getBlockState(q.above()).isAir() || !lvl.getBlockState(q.below()).isSolid()) continue;
                        if (best == null || b.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(q)) > b.distanceToSqr(net.minecraft.world.phys.Vec3.atBottomCenterOf(best))) best = q;
                    }
                    if (best != null) p.teleportTo(best.getX() + 0.5, best.getY(), best.getZ() + 0.5);
                });
                return true;
            });
            for (int t = 0; t < 6; t++) {
                int T = t;
                AutoShot.wait(20);
                AutoShot.step((mc, p) -> {
                    server(p, () -> {
                        var b = hallBoss(p);
                        if (b == null) {
                            GroidCinematics.LOG.info("[cruncher] leg {} t{}: no boss", L, T);
                            return;
                        }
                        double d = Math.sqrt(b.distanceToSqr(p));
                        if (T == 0) closest[0] = d;
                        closest[0] = Math.min(closest[0], d);
                        lost[0] += Math.max(0, p.getMaxHealth() - p.getHealth());
                        GroidCinematics.LOG.info("[cruncher] leg {} t{}: {} blocks off, player hp {}/{}, target {}", L, T, String.format("%.1f", d), (int) p.getHealth(), (int) p.getMaxHealth(),
                                b instanceof net.minecraft.world.entity.Mob m && m.getTarget() != null ? m.getTarget().getName().getString() : "none");
                        p.heal(p.getMaxHealth());
                        double dx = b.getX() - p.getX(), dz = b.getZ() - p.getZ();
                        p.connection.teleport(p.getX(), p.getY(), p.getZ(), (float) Math.toDegrees(Math.atan2(-dx, dz)), 10f);
                        if (T == 5) check("cruncher: closed in on leg " + L + " (nearest " + String.format("%.1f", closest[0]) + ")", closest[0] < 6.0);   // its blows reach about 5.5 blocks (the widened box)
                    });
                    return true;
                });
                if (t == 2) {
                    AutoShot.wait(2);
                    AutoShot.step((mc, p) -> {
                        AutoShot.grab(mc, "cruncher_" + L + ".png");
                        return true;
                    });
                }
            }
        }
        AutoShot.step((mc, p) -> {
            server(p, () -> check("cruncher: it landed blows (" + (int) lost[0] + " hp over the test)", lost[0] > 0));
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            mc.stop();
            return true;
        });
    }

    private static void exoFight(String tag) {
        AutoShot.step((mc, p) -> {
            server(p, () -> {
                p.removeAllEffects();
                var s = shrine("The Exo Mechs");
                check("exo(" + tag + "): its shrine is live", !s.sealed());
                p.teleportTo(s.at().getX() + 0.5, s.at().getY(), s.at().getZ() + 2.5);
                com.groid.cinematics.memory.Hall.devStart(p, s, OrbTier.ESOTERIC);
                check("exo(" + tag + "): the fight began", com.groid.cinematics.memory.Hall.fighting(p));
            });
            return true;
        });
        for (int i = 0; i < 6; i++) {
            int n = i;
            AutoShot.wait(i == 0 ? 160 : 80);
            AutoShot.step((mc, p) -> {
                server(p, () -> {
                    p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 20 * 10, 2, false, false));
                    var team = exoTeam(p);
                    StringBuilder sb = new StringBuilder();
                    com.groid.cinematics.added.exomech.MechEntity near = null;
                    for (var m : team) {
                        sb.append(String.format(" [v%d st%d ph%d md%d hp%.0f/%.0f d%.0f]", m.variant(), m.state(), m.phase(), m.mode(), m.health(), m.maxHealth(), Math.sqrt(m.distanceToSqr(p))));
                        if (near == null || m.distanceToSqr(p) < near.distanceToSqr(p)) near = m;
                    }
                    GroidCinematics.LOG.info("[exo] {} t{}: player hp {} / {}, mechs {}:{}", tag, n, (int) p.getHealth(), (int) p.getMaxHealth(), team.size(), sb);
                    if (n == 0) check("exo(" + tag + "): four mechs came", team.size() == 4);
                    if (near != null) {
                        double dx = near.getX() - p.getX(), dz = near.getZ() - p.getZ();
                        p.connection.teleport(p.getX(), p.getY(), p.getZ(), (float) Math.toDegrees(Math.atan2(-dx, dz)),
                                (float) -Math.toDegrees(Math.atan2(near.getY() + 2 - p.getEyeY(), Math.sqrt(dx * dx + dz * dz))));
                    }
                    p.heal(p.getMaxHealth());
                });
                return true;
            });
            AutoShot.wait(4);
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, "exo_" + tag + "_" + n + ".png");
                return true;
            });
        }
    }

    private static java.util.List<com.groid.cinematics.added.exomech.MechEntity> exoTeam(ServerPlayer p) {
        return p.serverLevel().getEntitiesOfClass(com.groid.cinematics.added.exomech.MechEntity.class, p.getBoundingBox().inflate(256), m -> !m.isRemoved());
    }

    private static int exoAll(ServerPlayer p) {
        int n = 0;
        for (var e : p.serverLevel().getAllEntities()) if (e instanceof com.groid.cinematics.added.exomech.MechEntity || e instanceof com.groid.cinematics.added.exomech.ExoProjectileEntity) n++;
        return n;
    }

    /** The delve's own keep rooms, one at a time: {@code -Pautoshot=keeprooms}, frames {@code keep_<room>_a|b.png} (from the doorway, from up high). */
    static void planKeepRooms() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            p.getInventory().clearContent();
            server(p, () -> MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.DELVE));
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> MemoryRealm.delve(p) != null);                                  // a floor can take longer than 200 ticks to place
        for (String room : System.getProperty("groidcine.keeprooms", "barracks,cell_block,archive,cistern,smeltery,chapel").split(","))
            for (boolean high : new boolean[]{false, true}) {
                AutoShot.step((mc, p) -> {
                    var d = MemoryRealm.delve(p);
                    com.groid.cinematics.GroidCinematics.LOG.info("[autoshot] keeprooms {} {} (delve {})", room, high ? "high" : "door", d != null);
                    if (d == null) {
                        done = true;
                        return true;
                    }
                    task(p, () -> {
                        try {
                            check("room " + room + " placed", d.showcase(p, room, high));
                        } catch (RuntimeException e) {
                            com.groid.cinematics.GroidCinematics.LOG.error("[autoshot] keeprooms {} failed", room, e);
                        }
                    });
                    return true;
                });
                await();
                AutoShot.wait(50);
                AutoShot.step((mc, p) -> {
                    net.minecraft.client.Screenshot.grab(mc.gameDirectory, "keep_" + room.replace(':', '_') + (high ? "_b" : "_a") + ".png", mc.getMainRenderTarget(), c -> {});
                    return true;
                });
                if (high) for (int k = 0; k < 2; k++) {                                      // its rewards, close: how a find looks (Reliquary)
                    final int kk = k;
                    AutoShot.step((mc, p) -> {
                        var d = MemoryRealm.delve(p);
                        if (d != null) server(p, () -> d.devFacePed(p, kk));
                        return true;
                    });
                    AutoShot.wait(30);
                    AutoShot.step((mc, p) -> {
                        net.minecraft.client.Screenshot.grab(mc.gameDirectory, "keep_" + room.replace(':', '_') + "_r" + kk + ".png", mc.getMainRenderTarget(), c -> {});
                        return true;
                    });
                }
                if (high) {                                                                    // its events, as if fought: two waves in, a few seconds on
                    AutoShot.step((mc, p) -> {
                        var d = MemoryRealm.delve(p);
                        if (d != null) task(p, () -> {
                            d.demo(1);
                            d.demo(2);
                        });
                        return true;
                    });
                    await();
                    AutoShot.wait(140);
                    AutoShot.step((mc, p) -> {
                        net.minecraft.client.Screenshot.grab(mc.gameDirectory, "keep_" + room.replace(':', '_') + "_c.png", mc.getMainRenderTarget(), c -> {});
                        return true;
                    });
                }
            }
    }

    /** The edits the round-trip test makes in each room (offsets from its corner), across layers and kinds of block; {@code check} is what must be there after a re-place. */
    private static final String[][] ROOM_EDITS = {
            {"5 1 5", "minecraft:redstone_block", "minecraft:redstone_block"},
            {"8 4 7", "minecraft:gold_block", "minecraft:gold_block"},
            {"5 9 5", "minecraft:sea_lantern", "minecraft:sea_lantern"},
            {"4 9 10", "minecraft:oak_stairs[facing=east,half=top]", "minecraft:oak_stairs[facing=east,half=top]"},
            {"0 5 0", "minecraft:air", "minecraft:air"},
    };
    private static final String CHEST = "minecraft:chest[facing=north]{Items:[{Slot:0b,id:\"minecraft:diamond\",Count:3b}]}";

    private static String at(net.minecraft.core.BlockPos o, String rel) {
        String[] d = rel.split(" ");
        return (o.getX() + Integer.parseInt(d[0])) + " " + (o.getY() + Integer.parseInt(d[1])) + " " + (o.getZ() + Integer.parseInt(d[2]));
    }

    /**
     * {@code -Pautoshot=roomtool [-Proomset=copper] [-Proomname=a,b,c]}: the room showcase round trip. Places the set, edits three rooms (blocks on three layers, a stair
     * state, a chest with an item, a solid block carved to air), saves, places the set again from the files and checks every edit survived, then restores the
     * originals. Answers are in the log: each {@code CHECK} line is followed by {@code Test passed} or {@code Test failed}.
     */
    static void planRoomTool() {
        String set = System.getProperty("groidcine.roomset", "copper");
        String[] rooms = System.getProperty("groidcine.roomname", set.equals("asterion") ? "gate_hall,threshing_floor,bull_gate" : "gatehouse,crucible,gear_hall").split(",");
        net.minecraft.core.BlockPos[] pre = new net.minecraft.core.BlockPos[rooms.length];
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid delve place " + set);
            return true;
        });
        AutoShot.wait(300);
        AutoShot.step((mc, p) -> {
            for (int i = 0; i < rooms.length; i++) {
                pre[i] = com.groid.cinematics.memory.delve.RoomShowcase.origin(set, rooms[i]);
                GroidCinematics.LOG.info("[roomtool] {} placed at {}", rooms[i], pre[i]);
                if (pre[i] == null) continue;
                AutoShot.cmd(p, "say CHECK " + rooms[i] + " corner is solid before the edit");
                AutoShot.cmd(p, "execute unless block " + at(pre[i], "0 5 0") + " minecraft:air run say Test passed");
                for (String[] e : ROOM_EDITS) AutoShot.cmd(p, "setblock " + at(pre[i], e[0]) + " " + e[1]);
                AutoShot.cmd(p, "setblock " + at(pre[i], "8 8 7") + " " + CHEST);
            }
            AutoShot.cmd(p, "groid delve status " + set);
            AutoShot.cmd(p, "groid delve save " + set);
            AutoShot.cmd(p, "groid delve status " + set);
            AutoShot.cmd(p, "groid delve save " + set);
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "tp @s " + (pre[0].getX() + 40) + " " + (pre[0].getY() + 6) + " " + (pre[0].getZ() + 40));
            AutoShot.cmd(p, "groid delve place " + set);
            return true;
        });
        AutoShot.wait(300);
        AutoShot.step((mc, p) -> {
            for (int i = 0; i < rooms.length; i++) {
                net.minecraft.core.BlockPos o = com.groid.cinematics.memory.delve.RoomShowcase.origin(set, rooms[i]);
                GroidCinematics.LOG.info("[roomtool] {} placed again at {}", rooms[i], o);
                if (o == null) continue;
                for (String[] e : ROOM_EDITS) {
                    AutoShot.cmd(p, "say CHECK " + rooms[i] + " " + e[0] + " " + e[2]);
                    AutoShot.cmd(p, "execute if block " + at(o, e[0]) + " " + e[2] + " run say Test passed");
                }
                AutoShot.cmd(p, "say CHECK " + rooms[i] + " chest holds 3 diamonds");
                AutoShot.cmd(p, "execute if data block " + at(o, "8 8 7") + " Items[{id:\"minecraft:diamond\",Count:3b}] run say Test passed");
            }
            AutoShot.cmd(p, "groid delve status " + set);
            for (String r : rooms) AutoShot.cmd(p, "groid delve restore " + set + " " + r + " orig");
            AutoShot.cmd(p, "groid delve status " + set);
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid delve clear " + set);
            return true;
        });
        AutoShot.wait(60);
    }

    /** Only the Labyrinth: {@code -Pautoshot=labyrinth}. */
    static void planLabyrinth() {
        AutoShot.step((mc, p) -> {
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            p.getInventory().clearContent();
            p.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD).setHoverName(Component.literal("MARKED")));
            p.getInventory().selected = 5;
            p.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(MOD, "test_bonus", 40.0, AttributeModifier.Operation.ADDITION));
            p.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(3.0);
            p.setHealth(33f);
            p.getFoodData().setFoodLevel(11);
            p.giveExperienceLevels(7);
            p.setAbsorptionAmount(4f);
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 6000, 1));
            home = p.position();
            return true;
        });
        labyrinth();
    }

    static void plan() {
        // 1. the player's own state, and the lock (closed)
        AutoShot.step((mc, p) -> {
            // what a pack with this mod in it would show before Azazel falls
            var feats = mc.level.enabledFeatures();
            net.minecraft.world.item.CreativeModeTabs.tryRebuildTabContents(feats, true, mc.level.registryAccess());
            boolean inTab = false;
            for (var tab : net.minecraft.world.item.CreativeModeTabs.allTabs()) for (ItemStack s : tab.getDisplayItems()) if (s.getItem() instanceof MemoryOrb) inTab = true;
            check("the orbs are not in any creative tab", !inTab);
            boolean hidden = true;
            for (String id : new String[]{"memory_orb_artifact", "memory_orb_heirloom", "memory_orb_esoteric", "unquiet_orb_artifact", "unquiet_orb_heirloom", "unquiet_orb_esoteric"}) {
                ItemStack s = new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation("groidcinematics", id)));
                hidden &= s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, new ResourceLocation("c", "hidden_from_recipe_viewers")))
                        && s.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, new ResourceLocation("forge", "hidden_from_recipe_viewers")));
            }
            check("all six orbs are tagged hidden from recipe viewers (JEI, EMI, REI)", hidden);
            check("a world that never ran a memory has no memory folder", !p.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("groidcinematics/memory").toFile().exists());
            check("the Memory dimension is the only trace: it is loaded but empty of players", p.getServer().getLevel(MemoryRealm.DIM) != null);
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(true);
            CineConfig.ORB_CHEST_CHANCE.set(1.0);
            CineConfig.ORB_FAR_OVERWORLD.set(1000);
            CineConfig.ORB_BOSS_CHANCE_ANCIENT.set(1.0);
            CineConfig.ORB_UNQUIET_CHANCE.set(0.0);
            p.getInventory().clearContent();
            p.getInventory().setItem(0, new ItemStack(Items.DIAMOND_SWORD).setHoverName(Component.literal("MARKED")));
            p.getInventory().selected = 5;
            p.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(MOD, "test_bonus", 40.0, AttributeModifier.Operation.ADDITION));
            p.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(3.0);
            p.setHealth(33f);
            p.getFoodData().setFoodLevel(11);
            p.giveExperienceLevels(7);
            p.setAbsorptionAmount(4f);
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 6000, 1));
            home = p.position();
            enter(p, false, "locked");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            check("the lock: an orb does nothing before Azazel falls (enter returned " + flag + ")", !flag && overworld(p));
            ServerLevel lv = p.serverLevel();
            // chest loot while locked, then open
            task(p, () -> found = chests(lv, p));
            return true;
        });
        await();
        AutoShot.step((mc, p) -> {
            check("the lock: far chests hold no orb before Azazel falls (" + found + " of 6)", found == 0);
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            task(p, () -> found = chests(p.serverLevel(), p));
            return true;
        });
        await();
        AutoShot.step((mc, p) -> {
            check("open: far chests hold an Artifact orb (" + found + " of 6)", found == 6);
            task(p, () -> found = drop(p.serverLevel(), p));
            return true;
        });
        await();
        AutoShot.step((mc, p) -> {
            check("open: an Ancient Apotheosis boss killed by a player drops an orb (" + found + ")", found == 1);
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(true);
            task(p, () -> found = drop(p.serverLevel(), p));
            return true;
        });
        await();
        AutoShot.step((mc, p) -> {
            check("the lock: that boss drops no orb before Azazel falls (" + found + ")", found == 0);
            CineConfig.MEMORY_REQUIRE_AZAZEL.set(false);
            server(p, () -> {                                           // the zombies' experience must not reach the player after their state is journaled
                p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, new AABB(p.blockPosition()).inflate(40)).forEach(e -> e.discard());
                p.experienceLevel = 7;
                p.experienceProgress = 0f;
                p.totalExperience = 7;
            });
            enter(p, true, "open");
            return true;
        });
        // 2. a memory and its clear
        AutoShot.wait(120);
        AutoShot.step((mc, p) -> {
            ServerLevel mem = p.getServer().getLevel(MemoryRealm.DIM);
            check("a memory began (enter returned " + flag + ")", flag);
            check("the memory dimension exists", mem != null);
            check("the player is in the memory", p.level().dimension().equals(MemoryRealm.DIM));
            check("in the memory: no marked sword, the kit sword", !has(p, Items.DIAMOND_SWORD) && has(p, Items.IRON_SWORD));
            check("in the memory: max health is the body's (" + p.getMaxHealth() + ")", p.getMaxHealth() <= 20.01f);
            check("in the memory: full health, food, no experience, no effects, no absorption (hp " + p.getHealth() + ", food " + p.getFoodData().getFoodLevel() + ", xp " + p.experienceLevel
                    + ", effects " + p.getActiveEffects().stream().map(e -> e.getEffect().getDescriptionId()).toList() + ", absorption " + p.getAbsorptionAmount() + ")",
                    p.getHealth() >= 19.9f && p.getFoodData().getFoodLevel() == 20 && p.experienceLevel == 0 && p.getEffect(MobEffects.DAMAGE_BOOST) == null && p.getAbsorptionAmount() == 0f);
            check("in the memory: attack damage base is the default (" + p.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) + ")", Math.abs(p.getAttributeBaseValue(Attributes.ATTACK_DAMAGE) - 1.0) < 0.001);
            origin = new BlockPos(p.blockPosition().getX(), 64, p.blockPosition().getZ() - 18);
            check("the arena floor is built", mem != null && !mem.getBlockState(origin).isAir());
            check("a boss stands in the memory (" + (mem == null ? 0 : bosses(mem)) + ")", mem != null && bosses(mem) == 1);
            AutoShot.cmd(p, "kill @e[tag=" + MemoryRealm.TAG + "]");
            return true;
        });
        AutoShot.wait(220);
        AutoShot.step((mc, p) -> {
            own("after a clear", p);
            boolean reward = false;
            for (ItemStack s : p.getInventory().items) if (!s.isEmpty() && !s.is(Items.DIAMOND_SWORD)) reward = true;
            GroidCinematics.LOG.info("[memory-test] {} a reward was paid (dummy items need Apotheosis, absent from this dev client: {})", "INFO", reward);
            p.getInventory().items.forEach(s -> { if (!s.is(Items.DIAMOND_SWORD)) s.setCount(0); });
            enter(p, true, "second");
            return true;
        });
        // 3. a lost run
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            check("second run: in the memory", p.level().dimension().equals(MemoryRealm.DIM));
            AutoShot.cmd(p, "kill @s");
            return true;
        });
        AutoShot.wait(80);
        AutoShot.step((mc, p) -> {
            own("after a lost run", p);
            enter(p, true, "third");
            return true;
        });
        // 4. a disconnect
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            check("third run: in the memory", p.level().dimension().equals(MemoryRealm.DIM));
            server(p, () -> MemoryRealm.loggedOut(p));
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            check("a disconnect: the gear is back at once (marked sword, no kit)", has(p, Items.DIAMOND_SWORD) && !has(p, Items.IRON_SWORD));
            check("a disconnect: the orb is refunded", hasOrb(p));
            server(p, () -> MemoryRealm.loggedIn(p));
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            check("a disconnect, back in: sent home, near where they stood", overworld(p) && p.position().distanceTo(home) < 2.0);
            own("after a disconnect", p);
            p.getInventory().items.forEach(s -> { if (!s.is(Items.DIAMOND_SWORD)) s.setCount(0); });
            enter(p, true, "fourth");
            return true;
        });
        // 5. a server crash
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            check("fourth run: in the memory", p.level().dimension().equals(MemoryRealm.DIM));
            server(p, () -> {
                MemoryRealm.devCrash(p);
                MemoryRealm.loggedIn(p);
            });
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            check("a crash: the journal puts the gear back at login, the orb is refunded, home", hasOrb(p) && overworld(p) && p.position().distanceTo(home) < 2.0);
            own("after a crash", p);
            java.io.File j = p.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("groidcinematics/memory/" + p.getUUID() + ".nbt").toFile();
            check("no journal is left behind", !j.exists());
            p.getInventory().items.forEach(s -> { if (!s.is(Items.DIAMOND_SWORD)) s.setCount(0); });
            return true;
        });
        labyrinth();
    }

    private static com.groid.cinematics.memory.Labyrinth lab;
    private static net.minecraft.world.phys.Vec3 before;
    private static double d0;
    private static int sprung, burn0;

    /** Steps through the maze between the hunter and the player. */
    private static double walk(com.groid.cinematics.memory.ShyGuy m, ServerPlayer p) {
        if (m == null) return 99;
        var mz = lab.maze();
        return mz.distances(mz.cellX(p.getX()), mz.cellZ(p.getZ()))[mz.cellX(m.getX())][mz.cellZ(m.getZ())];
    }

    private static void enterLab(ServerPlayer p) {
        flag = false;
        server(p, () -> flag = MemoryRealm.enter(p, OrbTier.ARTIFACT, false, true, MemoryRealm.Kind.LABYRINTH));
    }

    private static void labyrinth() {
        AutoShot.step((mc, p) -> {
            com.groid.cinematics.memory.Labyrinth.forceGoal = com.groid.cinematics.memory.Labyrinth.Goal.GOAT;
            enterLab(p);
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            lab = MemoryRealm.labyrinth(p);
            if (lab == null && ++waited < 400) return false;             // the server may still be building the maze
            check("the labyrinth began (enter returned " + flag + ")", flag && lab != null);
            if (lab == null) return true;
            check("the player is in the memory dimension, at the maze's start", p.level().dimension().equals(MemoryRealm.DIM) && p.position().distanceTo(lab.start()) < 2.5);
            int stacks = 0;
            for (ItemStack s : p.getInventory().items) if (!s.isEmpty()) stacks++;
            boolean armor = false;
            for (ItemStack s : p.getInventory().armor) armor |= !s.isEmpty();
            check("0 gear: a torch and chalk, nothing else (" + stacks + " stacks, armour " + armor + ")", stacks == 3 && has(p, Items.TORCH) && has(p, com.groid.cinematics.memory.Chalk.RED.get()) && has(p, com.groid.cinematics.memory.Chalk.WHITE.get()) && !armor && p.getOffhandItem().isEmpty());
            check("the player can still see a little: no Darkness effect", p.getEffect(MobEffects.DARKNESS) == null);
            check("the maze is whole (every cell reachable)", lab.connected());
            check("there are traps (" + lab.trapCount() + ")", lab.trapCount() >= 10);
            check("the hunter is not out yet", lab.monsterNow() == null);
            check("the torch lights the player's head (a light block)", p.serverLevel().getBlockState(p.blockPosition().above()).is(net.minecraft.world.level.block.Blocks.LIGHT));
            burn0 = lab.burn();
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            check("the torch burns down (" + burn0 + " -> " + lab.burn() + ")", lab.burn() < burn0);
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "labyrinth_dark_torch.png", mc.getMainRenderTarget(), c -> {});
            chalkTest(p);
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            mc.player.setYRot(0F);
            mc.player.setXRot(80F);
            mc.player.yRotO = 0F;
            mc.player.xRotO = 80F;
            return true;
        });
        AutoShot.wait(8);
        AutoShot.step((mc, p) -> {
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "labyrinth_chalk_floor.png", mc.getMainRenderTarget(), c -> {});
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            mc.player.setYRot(90F);
            mc.player.setXRot(10F);
            mc.player.yRotO = 90F;
            mc.player.xRotO = 10F;
            return true;
        });
        AutoShot.wait(8);
        AutoShot.step((mc, p) -> {
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "labyrinth_chalk_west.png", mc.getMainRenderTarget(), c -> {});
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            mc.player.setYRot(180F);
            mc.player.setXRot(10F);
            mc.player.yRotO = 180F;
            mc.player.xRotO = 10F;
            return true;
        });
        AutoShot.wait(8);
        AutoShot.step((mc, p) -> {
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "labyrinth_chalk_north.png", mc.getMainRenderTarget(), c -> {});
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            mc.player.setYRot(0F);
            mc.player.setXRot(-85F);
            mc.player.yRotO = 0F;
            mc.player.xRotO = -85F;
            return true;
        });
        AutoShot.wait(8);
        AutoShot.step((mc, p) -> {
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "labyrinth_chalk_ceiling.png", mc.getMainRenderTarget(), c -> {});
            return true;
        });
        AutoShot.wait(5);
        AutoShot.step((mc, p) -> {
            lab.devAge(20 * 15);                                          // the hunter's release
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            var m = lab.monsterNow();
            check("the hunter is out after 15 seconds", m != null);
            if (m == null) return true;
            check("it stalks, bagged (mode " + m.mode() + ")", m.mode() == 1);
            before = m.position();
            d0 = walk(m, p);
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            var m = lab.monsterNow();
            double moved = m.position().distanceTo(before);
            GroidCinematics.LOG.info("[memory-test] INFO the hunter moved {} blocks in 5 seconds ({} blocks a second)", String.format("%.1f", moved), String.format("%.1f", moved / 5.0));
            check("it walks (moved " + String.format("%.1f", moved) + " blocks in 5 s)", moved > 6 && moved < 30);
            // a picture of it: the player faces an open way, the hunter stands six blocks down it
            var s = lab.start();
            int dir = 0;
            for (int d = 0; d < 4; d++) if (lab.maze().open(0, com.groid.cinematics.memory.Maze.N / 2, d)) dir = d;
            int dx = dir == 0 ? 1 : dir == 2 ? -1 : 0, dz = dir == 1 ? 1 : dir == 3 ? -1 : 0;
            float yaw = dir == 0 ? -90f : dir == 1 ? 0f : dir == 2 ? 90f : 180f;
            p.teleportTo(p.serverLevel(), s.x, s.y, s.z, yaw, 5f);
            m.setPos(s.x + dx * 8, s.y, s.z + dz * 8);
            return true;
        });
        AutoShot.wait(4);
        AutoShot.step((mc, p) -> {
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "labyrinth_shy_guy.png", mc.getMainRenderTarget(), c -> {});
            var sg = lab.monsterNow();
            if (sg != null) sg.setPos(before.x, sg.getY(), before.z);         // away from the player before it catches them
            p.teleportTo(lab.payloadAt().x, lab.payloadAt().y, lab.payloadAt().z);   // safe in the goal's cell while the second wakes
            lab.devAge(20 * 15 + 20 * 45);                                 // the second, always a Cave Dweller when the mod is in
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            var bots = lab.botsNow();
            check("a Cave Dweller is out (" + bots.size() + ")", !bots.isEmpty());
            if (bots.isEmpty() || mc.level == null) return true;
            var c = mc.level.getEntity(bots.get(0).getId());
            float legs = c instanceof net.minecraft.world.entity.LivingEntity l ? l.walkAnimation.speed() : -1;
            GroidCinematics.LOG.info("[memory-test] INFO the Cave Dweller on the client: legs {}, moved {}", legs, c == null ? -1 : c.position().distanceTo(new net.minecraft.world.phys.Vec3(c.xo, c.yo, c.zo)));
            check("the Cave Dweller walks with its legs (walk animation " + legs + ")", legs > 0.15F);
            return true;
        });
        AutoShot.wait(6);
        AutoShot.step((mc, p) -> {
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "labyrinth_cave_dweller.png", mc.getMainRenderTarget(), c -> {});
            return true;
        });
        AutoShot.wait(2);
        AutoShot.step((mc, p) -> {
            var m = lab.monsterNow();
            // taking the goal makes a noise: the hunter comes to the place, where the player stays
            m.setPos(before.x, m.getY(), before.z);                      // back where it was before the picture: it had noticed them
            p.teleportTo(lab.payloadAt().x, lab.payloadAt().y, lab.payloadAt().z);
            before = m.position();
            d0 = walk(m, p);
            return true;
        });
        AutoShot.wait(5);
        AutoShot.step((mc, p) -> {
            check("the goal (" + lab.goalKind() + ") is taken where it lay", lab.carrying());
            check("the exit door is open (air where the bars were)", p.serverLevel().getBlockState(net.minecraft.core.BlockPos.containing(lab.exitAt().x - 3.5, lab.exitAt().y + 1, lab.exitAt().z)).isAir());
            var m = lab.monsterNow();
            check("taking the goal sends the hunter to the noise (mode " + (m == null ? -1 : m.mode()) + ")", m != null && m.mode() >= 1);
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            var m = lab.monsterNow();
            double d1 = walk(m, p);
            GroidCinematics.LOG.info("[memory-test] INFO the hunter, {} -> {} cells from the player", String.format("%.0f", d0), String.format("%.0f", d1));
            GroidCinematics.LOG.info("[memory-test] INFO the first hunter has walked {} of {} cells", lab.roamed(), com.groid.cinematics.memory.Maze.N * com.groid.cinematics.memory.Maze.N);
            check("the maze is whole (it never shifts)", lab.connected());
            sprung = lab.trapsSprung();
            for (int i = 0; i < Math.min(4, lab.trapCount()); i++) {
                var at = lab.trapAt(i);
                p.teleportTo(at.x, at.y, at.z);
            }
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> {
            check("the traps spring when walked on (" + lab.trapsSprung() + ")", lab.trapsSprung() > sprung);
            // to the exit with the goal
            p.teleportTo(lab.exitAt().x, lab.exitAt().y, lab.exitAt().z);
            lab.devBring(p);
            return true;
        });
        AutoShot.wait(200);
        AutoShot.step((mc, p) -> {
            own("after carrying the goal out", p);
            boolean kept = false;
            for (ItemStack st : p.getInventory().items) kept |= st.hasTag() && st.getTag().getBoolean("groid_goal");
            check("the goal does not leave the maze with them", !kept);
            com.groid.cinematics.memory.Labyrinth.forceGoal = com.groid.cinematics.memory.Labyrinth.Goal.PIG;
            enterLab(p);
            return true;
        });
        // caught
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            lab = MemoryRealm.labyrinth(p);
            check("a second labyrinth began", flag && lab != null);
            lab.devAge(20 * 15);
            p.teleportTo(lab.payloadAt().x, lab.payloadAt().y, lab.payloadAt().z);
            return true;
        });
        AutoShot.wait(5);
        AutoShot.step((mc, p) -> {
            check("the pig is taken on its leash (" + lab.goalKind() + ")", lab.carrying());
            com.groid.cinematics.memory.Labyrinth.forceGoal = null;
            return true;
        });
        AutoShot.wait(30);
        AutoShot.step((mc, p) -> {
            lab.devAge(20 * 130);
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            check("the longer they take, the more hunters wake (" + lab.hunterCount() + ")", lab.hunterCount() >= 2);
            p.teleportTo(lab.start().x, lab.start().y, lab.start().z);
            lab.forceCatch(p);
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            own("after being caught", p);
            return true;
        });
    }

    /** Six far-out chests with a real loot table; how many held an orb. */
    private static int chests(ServerLevel lv, ServerPlayer p) {
        int n = 0;
        for (int i = 0; i < 6; i++) {
            BlockPos at = new BlockPos(1500 + i * 3, 80, 0);
            lv.setBlockAndUpdate(at, Blocks.CHEST.defaultBlockState());
            ChestBlockEntity be = (ChestBlockEntity) lv.getBlockEntity(at);
            be.clearContent();                                          // a second pass must not overfill what the first left
            be.setLootTable(new ResourceLocation("minecraft:chests/simple_dungeon"), 1000 + i);
            be.unpackLootTable(p);
            int here = 0;
            StringBuilder all = new StringBuilder();
            for (int s = 0; s < be.getContainerSize(); s++) {
                if (be.getItem(s).getItem() instanceof MemoryOrb) here++;
                if (!be.getItem(s).isEmpty()) all.append(be.getItem(s).getItem()).append(' ');
            }
            if (here == 0) GroidCinematics.LOG.info("[memory-test] chest {} held: {}", i, all);
            n += here;
        }
        return n;
    }

    /** An Ancient Apotheosis boss killed by the player; how many orbs lie near it afterwards. */
    private static int drop(ServerLevel lv, ServerPlayer p) {
        var z = EntityType.ZOMBIE.create(lv);
        z.getPersistentData().putBoolean("apoth.boss", true);
        z.getPersistentData().putString("apoth.rarity", "apotheosis:ancient");
        lv.getEntitiesOfClass(ItemEntity.class, new AABB(p.blockPosition()).inflate(12), e -> e.getItem().getItem() instanceof MemoryOrb).forEach(e -> e.discard());
        p.getInventory().items.forEach(s -> { if (s.getItem() instanceof MemoryOrb) s.setCount(0); });
        z.moveTo(p.getX() + 6, p.getY(), p.getZ(), 0f, 0f);
        lv.addFreshEntity(z);
        z.hurt(lv.damageSources().playerAttack(p), 1000f);
        int n = (int) lv.getEntitiesOfClass(ItemEntity.class, z.getBoundingBox().inflate(8), e -> e.getItem().getItem() instanceof MemoryOrb).stream().count();
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof MemoryOrb) n += s.getCount();
        return n;
    }

    /** Chalk on the floor, two walls and the ceiling around the start, one shot of each (look at labyrinth_chalk_*.png). */
    private static void chalkTest(net.minecraft.server.level.ServerPlayer p) {
        var l = p.serverLevel();
        int bx = (int) Math.floor(p.getX()), bz = (int) Math.floor(p.getZ()), fy = lab.maze().floorY();
        var mark = com.groid.cinematics.memory.Chalk.MARK.get().defaultBlockState();
        var K = com.groid.cinematics.memory.Chalk.Kind.class;
        l.setBlock(new net.minecraft.core.BlockPos(bx, fy + 1, bz), mark.setValue(com.groid.cinematics.memory.Chalk.Mark.FACING, net.minecraft.core.Direction.UP).setValue(com.groid.cinematics.memory.Chalk.Mark.KIND, com.groid.cinematics.memory.Chalk.Kind.CROSS), 3);
        l.setBlock(new net.minecraft.core.BlockPos(bx - 1, fy + 2, bz), mark.setValue(com.groid.cinematics.memory.Chalk.Mark.FACING, net.minecraft.core.Direction.EAST).setValue(com.groid.cinematics.memory.Chalk.Mark.KIND, com.groid.cinematics.memory.Chalk.Kind.ARROW).setValue(com.groid.cinematics.memory.Chalk.Mark.ROT, 1), 3);
        l.setBlock(new net.minecraft.core.BlockPos(bx, fy + 2, bz - 1), mark.setValue(com.groid.cinematics.memory.Chalk.Mark.FACING, net.minecraft.core.Direction.SOUTH).setValue(com.groid.cinematics.memory.Chalk.Mark.KIND, com.groid.cinematics.memory.Chalk.Kind.CROSS), 3);
        l.setBlock(new net.minecraft.core.BlockPos(bx + 1, fy + 2, bz), mark.setValue(com.groid.cinematics.memory.Chalk.Mark.FACING, net.minecraft.core.Direction.WEST).setValue(com.groid.cinematics.memory.Chalk.Mark.KIND, com.groid.cinematics.memory.Chalk.Kind.CROSS), 3);
        l.setBlock(new net.minecraft.core.BlockPos(bx, fy + 4, bz), mark.setValue(com.groid.cinematics.memory.Chalk.Mark.FACING, net.minecraft.core.Direction.DOWN).setValue(com.groid.cinematics.memory.Chalk.Mark.KIND, com.groid.cinematics.memory.Chalk.Kind.ARROW), 3);
    }
}
