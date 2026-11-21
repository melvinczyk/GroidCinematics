package com.groid.cinematics.cinema.dev;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.added.antarchy.entity.portal.DimensionalTearEntity;
import com.groid.cinematics.ecology.Habitats;
import com.groid.cinematics.ecology.Roaming;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Dev test for the wilds ({@code -Pautoshot=wilds}): a normal world, the player taken into the far-out lands; {@code /groid roam check}; natural
 * arrivals tried where the player stands (logged); a few roamers brought in by name and shot; then a null crack opened and shot as it opens, lets its
 * mobs through and closes. Read it with {@code grep wildstest run/logs/latest.log}; frames are {@code wilds_*}.
 */
final class WildsShots {
    private WildsShots() {}

    private static void log(String s) {
        GroidCinematics.LOG.info("[wildstest] {}", s);
    }

    private static void run(ServerPlayer p, String c) {
        p.getServer().execute(() -> p.getServer().getCommands().performPrefixedCommand(
                p.createCommandSourceStack().withPermission(4).withCallback((ctx, ok, res) -> log("/" + c + " -> " + (ok ? "ok" : "failed"))), c));
    }

    /** Turns the player to look at the entity (server side; the client follows the teleport). */
    private static void face(ServerPlayer p, Entity e, double up) {
        double dx = e.getX() - p.getX(), dz = e.getZ() - p.getZ(), dy = e.getY() + up - p.getEyeY();
        float yaw = (float) (Math.atan2(dz, dx) * 180 / Math.PI) - 90F;
        float pitch = (float) -(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180 / Math.PI);
        p.connection.teleport(p.getX(), p.getY(), p.getZ(), yaw, pitch);
    }

    private static Entity nearest(ServerPlayer p, java.util.function.Predicate<Entity> f) {
        Entity best = null;
        for (Entity e : p.serverLevel().getEntities((Entity) null, p.getBoundingBox().inflate(120), f))
            if (best == null || e.distanceToSqr(p) < best.distanceToSqr(p)) best = e;
        return best;
    }

    static void plan() {
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "time set 1000");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "effect give @s minecraft:resistance infinite 255 true");
            AutoShot.cmd(p, "spreadplayers 26000 26000 0 40 false @s");
            return true;
        });
        AutoShot.wait(300);
        AutoShot.step((mc, p) -> {
            run(p, "groid roam check");
            p.getServer().execute(() -> {
                log("far out: " + Roaming.farOut(p) + " biome " + p.serverLevel().getBiome(p.blockPosition()).unwrapKey().map(k -> k.location().toString()).orElse("?"));
                for (int i = 0; i < 6; i++) log("natural arrival " + i + ": " + Roaming.arrive(p, null).orElse("nothing fits here"));
            });
            return true;
        });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            p.getServer().execute(() -> {
                int n = 0;
                for (Entity e : p.serverLevel().getAllEntities()) if (e.getTags().contains(Roaming.TAG)) { n++; log("roamer " + e.getType().getDescriptionId() + " at " + e.blockPosition().toShortString()); }
                log("roamers in the world: " + n);
            });
            AutoShot.cmd(p, "kill @e[tag=" + Roaming.TAG + "]");
            return true;
        });
        // a few by name, one at a time, shot from where they land
        for (String b : new String[]{"popo", "bulldrome", "arzuros", "stratoshark", "rathalos", "great_girros"}) {
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> log(b + ": " + Roaming.arrive(p, Habitats.named(b)).orElse("no spot")));
                return true;
            });
            AutoShot.wait(60);
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> {
                    Entity e = nearest(p, en -> en.getTags().contains(Roaming.TAG + "_lead"));
                    if (e != null) face(p, e, e.getBbHeight() * .5);
                });
                return true;
            });
            AutoShot.wait(10);
            AutoShot.step((mc, p) -> { AutoShot.grab(mc, "wilds_roam_" + b + ".png"); return true; });
            AutoShot.step((mc, p) -> { AutoShot.cmd(p, "kill @e[tag=" + Roaming.TAG + "]"); return true; });
            AutoShot.wait(20);
        }
        // the null crack: open it, face it, shoot it opening, releasing and closing
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "spreadplayers 26300 26000 0 40 false @s");
            return true;
        });
        AutoShot.wait(120);
        AutoShot.step((mc, p) -> { run(p, "groid null crack"); return true; });
        AutoShot.wait(2);
        int[] at = {12, 45, 75, 110, 160, 196, 230};
        int last = 0;
        for (int t : at) {
            AutoShot.wait(t - last);
            last = t;
            AutoShot.step((mc, p) -> {
                p.getServer().execute(() -> {
                    Entity e = nearest(p, en -> en instanceof DimensionalTearEntity);
                    Entity mob = nearest(p, en -> en.getType().getDescriptionId().contains("latcher") || en.getType().getDescriptionId().contains("winged") || en.getType().getDescriptionId().contains("whettled"));
                    long mobs = p.serverLevel().getEntities((Entity) null, p.getBoundingBox().inflate(80), en -> en.getType().getDescriptionId().matches(".*(latcher|winged|whettled).*")).size();
                    log("crack t=" + t + ": tear " + (e == null ? "gone" : e.blockPosition().toShortString()) + ", null mobs " + mobs);
                    if (e != null) face(p, e, 1.5); else if (mob != null) face(p, mob, 1);
                });
                return true;
            });
            AutoShot.wait(3);
            AutoShot.step((mc, p) -> { AutoShot.grab(mc, "wilds_crack_" + t + ".png"); return true; });
        }
        AutoShot.step((mc, p) -> {
            GroidCinematics.LOG.info("[autoshot] done");
            mc.stop();
            return true;
        });
    }
}
