package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

import java.util.TreeSet;

/**
 * Dev test for {@code /groid reset} on bosses that come in their own structure ({@code -Pautoshot=bossresetstruct}), in a normal generated world:
 * each structure is placed, the boss the structure made is recorded whole (position, facing, every saved field but its stats), then disturbed
 * (moved, hurt, woken, its mod's flags flipped), and put back first by the ten-minute idle rule and then by {@code /groid reset <boss>}. The log says
 * which saved fields differ from how the structure made it; frames (spectator, so no scene starts) show the pose before and after.
 * {@code grep structtest run/logs/latest.log}; frames in run/screenshots/struct_*.png.
 */
final class StructShots {
    /** name, entity type, how it is placed ({@code @X}/{@code @Z} filled in), the y to stand at while placing, and a placement to try if the first made no boss. */
    private static final String[][] BOSSES = {
            {"paladin", "legendary_monsters:posessed_paladin", "place template legendary_monsters:collapsed_kingdom_arena @X 12 @Z", "60", ""}};

    /** The parts of a saved boss that are its numbers, a fight, or the world's: never compared (BossReset keeps the pack's stats as they are). */
    private static final String[] SKIP = {"Attributes", "Health", "HealF", "AbsorptionAmount", "ActiveEffects", "ForgeData", "DeathTime", "HurtTime",
            "HurtByTimestamp", "Motion", "FallDistance", "Fire", "Air", "OnGround", "PortalCooldown", "Brain", "LastHurtByMob", "LastHurtByPlayer"};

    private StructShots() {}

    /** A step that runs on the server thread and holds the plan until it has finished (a read of the world must be done before the next step acts on it). */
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
                    }
                    state.set(2);
                });
            }
            return state.get() == 2;
        });
    }

    private static void log(String s) {
        GroidCinematics.LOG.info("[structtest] {}", s);
    }

    private static Entity find(ServerPlayer p, String type, double x, double z) {
        var t = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation(type));
        Entity best = null;
        for (var e : p.serverLevel().getEntities(t, new AABB(x - 400, -64, z - 400, x + 400, 320, z + 400), Entity::isAlive))
            if (best == null || e.distanceToSqr(x, e.getY(), z) < best.distanceToSqr(x, best.getY(), z)) best = e;
        return best;
    }

    private static CompoundTag saved(Entity e) {
        CompoundTag t = e.saveWithoutId(new CompoundTag());
        for (String k : SKIP) t.remove(k);
        return t;
    }

    private static String shorten(Object o) {
        String s = String.valueOf(o);
        return s.length() > 48 ? s.substring(0, 45) + "..." : s;
    }

    /** What differs between two saved states, field by field, on one line ("same" when nothing does). */
    private static String diff(CompoundTag a, CompoundTag b) {
        TreeSet<String> keys = new TreeSet<>(a.getAllKeys());
        keys.addAll(b.getAllKeys());
        StringBuilder sb = new StringBuilder();
        for (String k : keys) {
            Tag x = a.get(k), y = b.get(k);
            if (x == null || y == null || !x.equals(y)) sb.append(sb.length() == 0 ? "" : " | ").append(k).append(' ').append(shorten(x)).append(" -> ").append(shorten(y));
        }
        return sb.length() == 0 ? "SAME as found" : sb.toString();
    }

    private static String vitals(Entity e) {
        if (!(e instanceof LivingEntity l)) return "";
        return String.format("hp %.0f/%.0f target %s resistance %s", l.getHealth(), l.getMaxHealth(),
                l instanceof net.minecraft.world.entity.Mob m && m.getTarget() != null ? "PLAYER" : "none", l.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE));
    }

    private static String where(Entity e) {
        return String.format("at %.2f %.2f %.2f yaw %.1f", e.getX(), e.getY(), e.getZ(), e.getYRot());
    }

    private static String scenes() {
        StringBuilder sb = new StringBuilder();
        for (var s : com.groid.cinematics.cinema.scene.SceneManager.active()) sb.append(s.key).append(' ');
        return sb.length() == 0 ? "none" : sb.toString().trim();
    }

    /** Waits for a scene to begin and end: once one has played, until none has for 80 ticks in a row; with none in {@code min} ticks, it stops waiting. */
    private static void scenesOver(int min, int max) {
        int[] t = {0, 0, 0};
        AutoShot.step((mc, p) -> {
            t[0]++;
            boolean on = !com.groid.cinematics.cinema.scene.SceneManager.active().isEmpty();
            if (on) t[2] = 1;
            t[1] = on ? 0 : t[1] + 1;
            return t[0] >= max || (t[2] == 1 && t[1] >= 80) || (t[2] == 0 && t[0] >= min * 3);
        });
    }

    /** The command that puts the player 14 blocks in front of the boss (the way it faced when found: where a player walking in meets it), looking at it. */
    private static String enter(double[] at) {
        double yaw = Math.toRadians(at[3]);
        return String.format("tp @s %.2f %.2f %.2f %.1f 8", at[0] - Math.sin(yaw) * 14, at[1] + 1, at[2] + Math.cos(yaw) * 14, at[3] + 180F);
    }

    /** A real fight: the boss set on the player and hurt by the player ({@code fraction} of its health a blow), twice. */
    private static void fight(String name, String type, int x, int z, double fraction) {
        for (int blow = 0; blow < 2; blow++) {
            final int hitNo = blow;
            srv(p -> {
                    Entity e = find(p, type, x, z);
                    if (e instanceof net.minecraft.world.entity.Mob m) {
                        m.setTarget(p);
                        m.setLastHurtByMob(p);
                    }
                    if (e instanceof LivingEntity l) {
                        boolean hit = l.hurt(l.damageSources().playerAttack(p), (float) (l.getMaxHealth() * fraction));
                        if (l.getHealth() > l.getMaxHealth() * 0.9F) l.setHealth((float) (l.getMaxHealth() * (hitNo == 0 ? 0.65 : 0.40)));   // the blows did nothing: hurt by hand
                        log(name + ": player hits it (" + (hit ? "landed" : "shrugged off, health set by hand") + ")  " + vitals(l));
                    }
            });
            AutoShot.wait(80);
        }
        scenesOver(60, 2400);   // a phase scene the damage started plays out
    }

    private static void report(String name, String what, String type, int x, int z, CompoundTag[] first) {
        srv(p -> {
                Entity e = find(p, type, x, z);
                log(name + ": " + what + "  " + (e == null ? "BOSS GONE" : where(e) + "  " + vitals(e) + "  scenes: " + scenes() + "  vs found: " + diff(first[0], saved(e))));
        });
        AutoShot.wait(5);
    }

    static void plan() {
        // why a boss leaves the world, when it does: the reason, its health, where it was and how long it had lived
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.EntityLeaveLevelEvent ev) -> {
            Entity e = ev.getEntity();
            for (String[] b : BOSSES)
                if (!ev.getLevel().isClientSide && net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(e.getType()).toString().equals(b[1]))
                    log(b[0] + ": LEFT THE WORLD  reason " + e.getRemovalReason() + "  " + where(e) + "  lived " + e.tickCount + " ticks  " + vitals(e));
        });
        AutoShot.shots("helvar_intro", 60, 200, 400, 700, 1000, 1400, 1800, 2200);
        AutoShot.shots(com.groid.cinematics.compat.legendary.paladin.PaladinBeats.WAKE, 60, 200, 400, 700, 1000, 1400, 1800, 2200);
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set midnight");
            p.getServer().execute(() -> p.setInvulnerable(true));   // the fight is the boss's, not the player's
            return true;
        });
        int n = 0;
        for (String[] b : BOSSES) {
            String name = b[0], type = b[1];
            int x = 4000 + 700 * n++, z = 4000;
            String place = b[2].replace("@X", String.valueOf(x)).replace("@Z", String.valueOf(z));
            String retry = b[4].replace("@X", String.valueOf(x + 20)).replace("@Z", String.valueOf(z + 20));
            double[] at = new double[4];
            CompoundTag[] first = new CompoundTag[1];
            // load the ground and place the structure whole, the way it is met
            AutoShot.step((mc, p) -> {
                log(name + ": placing  " + place);
                AutoShot.cmd(p, "gamemode spectator");
                AutoShot.cmd(p, "tp @s " + x + " " + b[3] + " " + z);
                for (int dx : new int[] {-192, 0}) for (int dz : new int[] {-192, 0})
                    AutoShot.cmd(p, String.format("forceload add %d %d %d %d", x + dx, z + dz, x + dx + 191, z + dz + 191));
                return true;
            });
            AutoShot.wait(name.equals("helvar") ? 400 : 240);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "kill @e[type=" + type + "]");
                AutoShot.cmd(p, place);
                return true;
            });
            AutoShot.wait(260);
            if (!retry.isEmpty()) {
                srv(p -> {
                        if (find(p, type, x, z) == null) {
                            log(name + ": no boss from the structure alone, placing its mob piece  " + retry);
                            AutoShot.cmd(p, retry);
                        }
                });
                AutoShot.wait(120);
            }
            // found: the boss the way the structure leaves it, asleep or seated, the player not near
            srv(p -> {
                    Entity e = find(p, type, x, z);
                    if (e == null) {
                        log(name + ": NO BOSS came with the structure");
                        return;
                    }
                    at[0] = e.getX();
                    at[1] = e.getY();
                    at[2] = e.getZ();
                    at[3] = e.getYRot();
                    first[0] = saved(e);
                    log(name + ": FOUND " + where(e) + "  " + vitals(e) + "  saved " + first[0].getAllKeys());
            });
            AutoShot.wait(10);
            shot(name + "_1_found", at);
            // walk in as a player: the wake scene plays, the boss comes alive
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "gamemode survival");
                if (at[1] != 0) AutoShot.cmd(p, enter(at));
                log(name + ": player walks in");
                return true;
            });
            scenesOver(200, 4200);
            report(name, "AWAKE, scenes over  ", type, x, z, first);
            fight(name, type, x, z, 0.35);
            shot(name + "_2_fighting", at);
            report(name, "FIGHTING, damaged   ", type, x, z, first);
            // the command, the player gone so no scene starts again under the comparison
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "tp @s " + (x + 120) + " " + b[3] + " " + (z + 120));
                return true;
            });
            AutoShot.wait(20);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "groid reset " + name);
                return true;
            });
            AutoShot.wait(60);
            report(name, "AFTER /groid reset  ", type, x, z, first);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "gamemode spectator");
                return true;
            });
            shot(name + "_3_after_reset", at);
            // and the scene must play again for the next player to walk in
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "tp @s " + (x + 120) + " " + b[3] + " " + (z + 120));
                return true;
            });
            AutoShot.wait(40);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "gamemode survival");
                if (at[1] != 0) AutoShot.cmd(p, enter(at));
                return true;
            });
            AutoShot.wait(100);
            report(name, "WALKED IN AGAIN     ", type, x, z, first);
            scenesOver(200, 4200);
            // the ten-minute rule: fought again, the player gone, the boss left unhit
            fight(name, type, x, z, 0.35);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "gamemode spectator");
                AutoShot.cmd(p, "tp @s " + (x + 120) + " " + b[3] + " " + (z + 120));
                p.getServer().execute(() -> {
                    Entity e = find(p, type, x, z);
                    if (e != null) e.getPersistentData().putLong("GroidCineActive", -20000L);
                });
                return true;
            });
            AutoShot.wait(100);
            report(name, "AFTER 10 MIN UNHIT  ", type, x, z, first);
            AutoShot.step((mc, p) -> {
                AutoShot.cmd(p, "forceload remove all");
                AutoShot.cmd(p, "kill @e[type=" + type + "]");
                return true;
            });
            AutoShot.wait(20);
        }
    }

    /** Spectator beside the boss, looking at it, for a frame. */
    private static void shot(String name, double[] at) {
        AutoShot.step((mc, p) -> {
            if (at[1] != 0) AutoShot.cmd(p, enter(at));
            return true;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            AutoShot.grab(mc, "struct_" + name + ".png");
            return true;
        });
        AutoShot.wait(5);
    }
}
