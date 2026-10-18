package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.SceneManager;

/**
 * Dev test for {@code /groid reset} ({@code -Pautoshot=bossreset}): each boss is summoned in a flat world, given time for its director to
 * start a scene, then reset by command; the log says what the command returned and whether a scene was still running before and after.
 * Read it with {@code grep resettest run/logs/latest.log}.
 */
final class ResetShots {
    private static final String[][] BOSSES = {
            {"helvar", "block_factorys_bosses:underworld_knight"}, {"fairkeepers", "dungeonnowloading:fairkeeper_serpent_caller"},
            {"harbinger", "cataclysm:the_harbinger"}, {"remnant", "cataclysm:ancient_remnant"}, {"immortal", "eeeabsmobs:immortal"},
            {"paladin", "legendary_monsters:posessed_paladin"}};

    private ResetShots() {}

    private static void log(String s) {
        GroidCinematics.LOG.info("[resettest] {}", s);
    }

    /** The command as an operator, its result (success, return value) logged. */
    private static void reset(net.minecraft.server.level.ServerPlayer p, String name) {
        p.getServer().execute(() -> p.getServer().getCommands().performPrefixedCommand(
                p.createCommandSourceStack().withPermission(4).withCallback((c, ok, res) -> log("/groid reset " + name + " -> success=" + ok + " bosses=" + res)),
                "groid reset " + name));
    }

    private static net.minecraft.world.entity.Entity find(net.minecraft.server.level.ServerPlayer p, String type) {
        var t = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation(type));
        for (var e : p.serverLevel().getAllEntities())
            if (e.getType() == t) return e;
        return null;
    }

    private static String state(net.minecraft.world.entity.Entity e) {
        return e == null ? "none loaded" : String.format("at %.2f %.2f %.2f yaw %.1f", e.getX(), e.getY(), e.getZ(), e.getYRot())
                + (e instanceof net.minecraft.world.entity.LivingEntity l ? String.format(" hp %.0f/%.0f", l.getHealth(), l.getMaxHealth()) : "");
    }

    static void plan() {
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "tp @s 0.5 -59 0.5 0 0");
            return true;
        });
        AutoShot.wait(60);
        int i = 0;
        for (String[] b : BOSSES) {
            String name = b[0], type = b[1];
            double x = 24 * (i++ - 2.5) + 0.5;
            String[] before = new String[1];
            AutoShot.step((mc, p) -> {
                log(name + ": summon " + type);
                AutoShot.cmd(p, "tp @s " + x + " -59 -16.5 0 0");
                AutoShot.cmd(p, "summon " + type + " " + x + " -60 0.5");
                return true;
            });
            AutoShot.wait(4);
            AutoShot.step((mc, p) -> {   // how it was summoned, before any scene has turned or held it
                p.getServer().execute(() -> {
                    before[0] = state(find(p, type));
                    log(name + ": as summoned          " + before[0]);
                });
                return true;
            });
            AutoShot.wait(420);   // long enough for any scene its summoning starts to play out
            // the idle rule: scenes stopped, the boss walked off and hurt, its last hit set 20 000 ticks back; ten minutes unhit puts it back
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "tp @s " + x + " -59 -70.5 0 0");   // out of every boss's approach range, so no scene starts again meanwhile
                return true;
            });
            AutoShot.wait(20);
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> {
                    var e = find(p, type);
                    if (e == null) return;
                    e.teleportTo(e.getX() + 9, e.getY(), e.getZ() + 9);
                    if (e instanceof net.minecraft.world.entity.LivingEntity l) l.setHealth(1F);
                    e.setYRot(e.getYRot() + 90F);
                    e.getPersistentData().putLong("GroidCineActive", -20000L);
                    if (e instanceof net.minecraft.world.entity.LivingEntity l) {   // the pack's layers: boosted base health and a permanent effect must survive
                        l.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(777);
                        l.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 2000000000, 1, false, false, false));
                        l.setHealth(1F);
                    }
                    log(name + ": disturbed            " + state(e));
                });
                return true;
            });
            AutoShot.wait(60);
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> {
                    var e = find(p, type);
                    String after = state(e);
                    String pos = after.replaceAll(" hp .*", ""), pos0 = before[0].replaceAll(" hp .*", "");
                    String stats = e instanceof net.minecraft.world.entity.LivingEntity l
                            ? String.format("  maxhp %.0f hp %.0f resistance %s", l.getMaxHealth(), l.getHealth(), l.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE)) : "";
                    log(name + ": after the idle reset " + pos + stats + (pos.equals(pos0) ? "  -> SAME SPOT" : "  -> DIFFERS from " + pos0));
                    if (e != null) log(name + ": saved state keys " + e.saveWithoutId(new net.minecraft.nbt.CompoundTag()).getAllKeys());
                });
                return true;
            });
            AutoShot.wait(10);
            AutoShot.step((mc, p) -> {
                log(name + ": scenes before reset = " + SceneManager.active().size() + ", loaded " + p.serverLevel().getEntities().getAll().spliterator().estimateSize() + " entities");
                reset(p, name);
                return true;
            });
            AutoShot.wait(30);
            AutoShot.step((mc, p) -> {
                log(name + ": scenes after reset = " + SceneManager.active().size());
                reset(p, name);   // twice in a row must be harmless
                return true;
            });
            AutoShot.wait(20);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "kill @e[type=" + type + "]");
                AutoShot.cmd(p, "groid scene stop");
                return true;
            });
            AutoShot.wait(30);
        }
        AutoShot.step((mc, p) -> {
            reset(p, "nonesuch");   // an unknown name must say so, not crash
            reset(p, "paladin");   // and with nothing loaded, zero
            return true;
        });
        AutoShot.wait(20);
    }
}
