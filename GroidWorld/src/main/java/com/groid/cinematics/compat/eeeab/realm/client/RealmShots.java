package com.groid.cinematics.compat.eeeab.realm.client;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.dev.AutoShot;
import com.groid.cinematics.compat.eeeab.realm.RealmBeats;
import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * Dev: AutoShot's {@code realm} mode, in the Realm Warden's own arena: a normal world, EEEAB's Coreforge Ruins placed whole
 * ({@code /place structure}, underground at y -20 where the mod puts it), the dormant Warden its data marker spawned found in its
 * hall, the player standing in the hall in front of it. Filmed: its waking; three moves; its Overload (pushed into its second
 * phase); the overloaded moves (Supernova, Collapsing Stars, Red Eruption, the red beam, lines and dash); its death.
 */
public final class RealmShots {
    /** Where it was found (x y z yaw) and where the player stands (x y z yaw), once the ruins are placed. */
    private static final double[] W = new double[4], P = new double[4];

    private RealmShots() {}

    /** A step on the server thread that holds the plan until it has run. */
    private static void srv(Consumer<ServerPlayer> body) {
        AtomicInteger state = new AtomicInteger();
        AutoShot.step((mc, p) -> {
            if (state.get() == 0) {
                state.set(1);
                p.getServer().execute(() -> {
                    try {
                        body.accept(p);
                    } catch (Throwable t) {
                        GroidCinematics.LOG.error("[autoshot] realm step threw", t);
                    }
                    state.set(2);
                });
            }
            return state.get() == 2;
        });
    }

    private static EntityRealmWarden warden(ServerPlayer p) {
        return p.serverLevel().getEntitiesOfClass(EntityRealmWarden.class, new AABB(-200, -64, -200, 200, 80, 200)).stream().findFirst().orElse(null);
    }

    private static String at(double[] a) {
        return String.format("%.2f %.2f %.2f %.1f", a[0], a[1], a[2], a[3]);
    }

    /** It back where the ruins made it, the player back at their spot. */
    private static void reset(boolean third) {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "tp @e[type=eeeabsmobs:realm_warden] " + at(W) + " 0");
            AutoShot.cmd(p, "tp @s " + at(P) + " 12");
            mc.options.setCameraType(third ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
            mc.options.hideGui = true;
            return true;
        });
    }

    /** One of its moves, frames at those ticks, through the player's eyes (its body in full view). */
    private static void move(String name, String mv, int... frames) {
        reset(false);
        AutoShot.wait(4);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid realm move " + mv);
            return true;
        });
        int last = 0;
        for (int k = 0; k < frames.length; k++) {
            AutoShot.wait(frames[k] - last);
            last = frames[k];
            String file = "realm_move_" + name + "_" + (char) ('a' + k) + ".png";
            AutoShot.step((mc, p) -> {
                AutoShot.grab(mc, file);
                return true;
            });
        }
        AutoShot.wait(70);
    }

    public static void plan() {
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule doMobSpawning false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamemode creative");
            AutoShot.cmd(p, "time set midnight");
            AutoShot.cmd(p, "execute in minecraft:overworld run tp @s 0 120 0");
            return true;
        });
        AutoShot.wait(100);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "forceload add -128 -128 127 127");
            return true;
        });
        // the ground round the ruins generated and loaded first (place refuses unloaded chunks)
        int[] waited = {0};
        AutoShot.step((mc, p) -> {
            var level = p.serverLevel();
            boolean all = true;
            for (int cx = -8; cx < 8 && all; cx++)
                for (int cz = -8; cz < 8 && all; cz++) all = level.hasChunk(cx, cz);
            return all || ++waited[0] > 3000;
        });
        AutoShot.wait(40);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!minecraft:player]");
            AutoShot.cmd(p, "place structure eeeabsmobs:coreforge_ruins 0 0 0");
            return true;
        });
        AutoShot.wait(60);
        srv(p -> {
            EntityRealmWarden m = warden(p);
            if (m == null) {
                GroidCinematics.LOG.error("[autoshot] realm: the ruins made no Realm Warden");
                return;
            }
            W[0] = m.getX();
            W[1] = m.getY();
            W[2] = m.getZ();
            W[3] = m.getYRot();
            // the player in the hall: the most open way out from it (up to 15 blocks), facing it
            Vec3 eye = m.position().add(0, 2.2, 0);
            double best = -1;
            Vec3 dir = new Vec3(0, 0, 1);
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2 * i / 16;
                Vec3 d = new Vec3(Math.sin(a), 0, Math.cos(a));
                HitResult hr = p.level().clip(new ClipContext(eye, eye.add(d.scale(20)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
                double clear = hr.getType() == HitResult.Type.MISS ? 20 : hr.getLocation().distanceTo(eye);
                if (clear > best) {
                    best = clear;
                    dir = d;
                }
            }
            Vec3 spot = m.position().add(dir.scale(Math.max(6, Math.min(15, best - 2))));
            P[0] = spot.x;
            P[1] = m.getY();
            P[2] = spot.z;
            P[3] = Math.toDegrees(Math.atan2(dir.x, -dir.z));
            GroidCinematics.LOG.info("[autoshot] realm: Warden at {} (open {} blocks); player at {}", at(W), String.format("%.1f", best), at(P));
        });
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "tp @s " + at(P) + " 5");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s minecraft:resistance 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:regeneration 100000 4 true");
            AutoShot.cmd(p, "effect give @s minecraft:saturation 100000 4 true");
            return true;
        });
        AutoShot.wait(60);
        // the arena gate: in its hall it counts; straight above its ruin (on the surface) it does not
        srv(p -> {
            EntityRealmWarden m = warden(p);
            if (m == null) return;
            boolean in = com.groid.cinematics.compat.eeeab.realm.RealmDirector.arenaPlayer(p.serverLevel(), m);
            p.teleportTo(P[0], p.serverLevel().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, (int) P[0], (int) P[2]), P[2]);
            boolean over = com.groid.cinematics.compat.eeeab.realm.RealmDirector.arenaPlayer(p.serverLevel(), m);
            p.teleportTo(P[0], P[1], P[2]);
            GroidCinematics.LOG.info("[autoshot] realm gate: in its hall {}, on the surface over it {}", in, over);
        });
        AutoShot.wait(10);
        // ---- its waking
        RealmBeats.Wake b = new RealmBeats.Wake();
        AutoShot.shots("realm_wake", 4, 30, b.console + 16, b.lines + 10, b.lines + 30, b.lines + 50, b.arcs + 14, b.booster + 10, b.booster + 40,
                b.peak + 12, b.release + 4, b.release + 20, b.release + 40, b.fistL + 1, b.fists + 2, b.fists + 12, b.title + 20, b.end - 6);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "groid realm wake");
            return true;
        });
        AutoShot.waitScene("realm_wake");
        AutoShot.wait(40);
        // ---- three of its moves (in the dark of its ruin: night vision for the move frames only)
        AutoShot.step((mc, p) -> {
            mc.options.hideGui = true;
            AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
            return true;
        });
        move("1dash", "dash", 5, 12, 22);
        move("2beam", "beam", 8, 20, 34);
        move("3volley", "volley", 8, 14, 20);
        move("3rain", "rain", 8, 20);
        // ---- its Overload
        RealmBeats.Overload o = new RealmBeats.Overload();
        AutoShot.shots("realm_overload", 4, o.kneel + 6, o.down + 4, o.dark - 10, o.dark + 10, o.cracks + 16, o.geysers + 6, o.geysers + 22, o.column + 10,
                o.eyes + 6, o.rise + 10, o.rise + 40, o.fistL + 1, o.burst + 2, o.burst + 12, o.title + 20, o.end - 6);
        reset(false);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "effect clear @s minecraft:night_vision");
            AutoShot.cmd(p, "groid realm phase");
            return true;
        });
        AutoShot.waitScene("realm_overload");
        AutoShot.wait(40);
        // ---- overloaded
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "effect give @s minecraft:night_vision 100000 0 true");
            return true;
        });
        move("4supernova", "supernova", 8, 30, 55, 58, 66);
        move("5stars", "stars", 8, 14, 30, 40);
        move("6eruption", "eruption", 8, 12, 16, 28);
        move("7beam_red", "beam", 6, 16, 40);
        move("8tesla_red", "tesla", 8, 14, 20);
        move("9nova_red", "nova", 8, 14, 20);
        // ---- its death
        RealmBeats.Death d = new RealmBeats.Death();
        AutoShot.shots("realm_death", 6, d.core - 10, d.core + 12, d.split - 2, d.split + 3, d.split + 12, d.split + 30, d.settle + 10, d.fade + 30,
                d.eyes - 12, d.eyes + 20, d.end - 24);
        reset(false);
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "effect clear @s minecraft:night_vision");
            return true;
        });
        AutoShot.wait(10);
        srv(p -> {
            EntityRealmWarden m = warden(p);
            if (m == null) return;
            m.setHealth(1F);
            m.hurt(m.damageSources().playerAttack(p), 1000F);
            if (m.isAlive()) {
                m.setHealth(0F);
                m.die(m.damageSources().playerAttack(p));
            }
            GroidCinematics.LOG.info("[autoshot] realm: Warden killed (alive now: {})", m.isAlive());
        });
        AutoShot.waitScene("realm_death");
        AutoShot.wait(40);
        GroidCinematics.LOG.info("[autoshot] realm filmed");
    }
}
