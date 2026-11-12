package com.groid.cinematics.cinema.dev;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;

/**
 * GROID: {@code -Pautoshot=m3hall}: every attack of every ported M3H monster (added/m3h), filmed from the side. The originals pick their attacks themselves (a
 * timer, a landed hit, a roar on taking a target), so nothing is forced: an iron golem that cannot move or die stands as the target (the golem provokes it), and
 * the player, a spectator, is the camera, kept square to the fight and back for the monster's size. Each attack animation the monster starts (read off its animationprocedure, or the swing for Bulldrome and Popo, which only swing) is shot four times as it
 * plays: {@code m3hall_<mob>_<animation>_<1-4>.png}. A monster is done when every attack in its list has been seen, or after {@link #TIMEOUT} ticks; the log names
 * what was not seen ({@code [m3hall]}). {@code -Pm3honly=arzuros,barioth} films a few.
 */
final class M3hShots {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int TIMEOUT = 3600;
    private static final int[] FRAMES = {6, 18, 32, 50};

    /** mob, how far off it is summoned, the attack animations to see (from its animation file: attacks, roar, leap, wild assault, projectile). */
    private static final String[][] MOBS = {
            {"arzuros", "14", "arzurosattack1,arzurosattack2,arzurosattack3,arzurosroar,arzuroswildassault,leap"},
            {"barioth", "16", "bariothattack1,bariothattack2,bariothattack3,bariothattack4,bariothattack5,bariothattack6,bariothprojectile,bariothroar,bariothwildassault,leap"},
            {"basarios", "14", "basariosattack1,basariosattack2,basariosattack3,basariosattack4,basariosattack5,basariosattack6,basariosprojectile,basariosroar,basarioswildassault,leap"},
            {"bulldrome", "10", "attack"},
            {"nargacuga", "18", "nargaattack1,nargaattack2,nargaattack3,nargaattack4,nargaattack5,nargaroar,nargawildassault,leap"},
            {"plesioth", "22", "plesiothattack1,plesiothattack2,plesiothattack3,plesiothattack4,plesiothattack5,plesiothattack6,plesiothroar,plesiothwildassault"},
            {"popo", "10", "attack"},
            {"rhenokaika", "14", "rhenokaikaattack1,rhenokaikaattack2,rhenokaikaattack3,rhenokaikaattack4,rhenokaikaroar,rhenokaikawildassault,leap"},
            {"tetsucabra", "16", "tetsucabraattack1,tetsucabraattack2,tetsucabraattack3,tetsucabraattack4,tetsucabraroar,TETSUCABRAWILDASSAULT,leap"},
            {"uragaan", "20", "uragaanattack1,uragaanattack2,uragaanattack3,uragaanattack4,uragaanattack5,uragaanroar,uragaanwildassault,leap"},
            {"zamtrios", "16", "zamtriosattack1,zamtriosattack2,zamtriosattack3,zamtriosattack4,zamtriosattack5,zamtriosroar,zamtrioswildassault,leap"},
    };

    private M3hShots() {}

    private static void log(String s) {
        LOG.info("[m3hall] " + s);
    }

    static void plan() {
        String only = System.getProperty("m3h.only", "");
        List<String> want = only.isEmpty() ? null : List.of(only.split(","));
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "gamerule sendCommandFeedback false");
            AutoShot.cmd(p, "gamerule doDaylightCycle false");
            AutoShot.cmd(p, "gamerule mobGriefing true");
            AutoShot.cmd(p, "time set noon");
            AutoShot.cmd(p, "gamemode survival");
            AutoShot.cmd(p, "effect give @s resistance infinite 255 true");
            AutoShot.cmd(p, "effect give @s regeneration infinite 255 true");
            AutoShot.cmd(p, "effect give @s saturation infinite 255 true");
            AutoShot.cmd(p, "effect give @s fire_resistance infinite 0 true");
            mc.options.setCameraType(CameraType.FIRST_PERSON);   // a spectator's eye is the camera
            mc.getEntityRenderDispatcher().setRenderHitBoxes(true);   // the boxes drawn, to check them against the models
            return true;
        });
        boolean brutal = AutoShot.mode().equals("m3hbrutal");
        for (String[] m : MOBS) if (want == null || want.contains(m[0])) {
            if (AutoShot.mode().equals("m3htrace")) trace(m);
            else if (brutal) brutal(m);
            else mob(m);
        }
        AutoShot.step((mc, p) -> { log("done"); return true; });
    }

    private static void mob(String[] m) {
        String name = m[0], type = "groidcinematics:m3h_" + name;
        Set<String> expect = new LinkedHashSet<>(List.of(m[2].split(",")));
        Set<String> seen = new LinkedHashSet<>();
        List<int[]> pending = new ArrayList<>();          // {ticks left to frame 1.., index into names}
        List<String> names = new ArrayList<>();
        String[] last = {""};
        int[] t = {0};
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!player]");
            AutoShot.cmd(p, "gamemode spectator");       // the camera: no monster takes a spectator for its target
            // the target: an iron golem that cannot move, fight back or die. The monster's blows on it start its attacks (LivingAttackEvent), as on a player
            AutoShot.cmd(p, "summon minecraft:iron_golem 0.5 -60 0.5 {NoAI:1b,Tags:[\"m3hdummy\"],PersistenceRequired:1b,Rotation:[0f,0f]}");
            AutoShot.cmd(p, "effect give @e[tag=m3hdummy] resistance infinite 255 true");
            AutoShot.cmd(p, "effect give @e[tag=m3hdummy] regeneration infinite 255 true");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            log("summon " + name);
            AutoShot.cmd(p, "execute positioned 0.5 -60 " + (0.5 + Integer.parseInt(m[1])) + " run groid m3h summon " + name);
            return true;
        });
        AutoShot.wait(10);
        // provoked by the golem: its hurt-by goal takes the golem for its target (the roar comes with it)
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "damage @e[type=" + type + ",limit=1] 1 minecraft:mob_attack by @e[tag=m3hdummy,limit=1]"); return true; });
        AutoShot.step((mc, p) -> {
            t[0]++;
            Entity e = p.serverLevel().getEntities((Entity) null, new net.minecraft.world.phys.AABB(-200, -100, -200, 200, 100, 200), x -> x.getType().builtInRegistryHolder().key().location().toString().equals(type))
                    .stream().findFirst().orElse(null);
            Entity dummy = p.serverLevel().getEntities((Entity) null, new net.minecraft.world.phys.AABB(-200, -100, -200, 200, 100, 200), x -> x.getTags().contains("m3hdummy"))
                    .stream().findFirst().orElse(null);
            if (e == null || dummy == null) {
                log(name + ": " + (e == null ? "monster" : "dummy") + " gone after " + t[0] + " ticks; seen " + seen);
                return true;
            }
            if (e instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() == null && t[0] % 40 == 0)
                AutoShot.cmd(p, "damage @e[type=" + type + ",limit=1] 1 minecraft:mob_attack by @e[tag=m3hdummy,limit=1]");
            if (dummy.distanceToSqr(0.5, -60, 0.5) > 400) dummy.teleportTo(0.5, -60, 0.5);   // flung too far: back to the middle
            camera(p, e, dummy);
            mc.gui.getChat().clearMessages(false);
            String anim = anim(e);
            if (!anim.equals(last[0])) {
                last[0] = anim;
                if (expect.contains(anim) && seen.add(anim)) {
                    log(name + " " + anim + " at " + t[0]);
                    names.add(anim);
                    pending.add(new int[] {0, names.size() - 1});
                }
            }
            for (int[] s : new ArrayList<>(pending)) {
                s[0]++;
                for (int i = 0; i < FRAMES.length; i++)
                    if (s[0] == FRAMES[i]) AutoShot.grab(mc, "m3hall_" + name + "_" + names.get(s[1]) + "_" + (i + 1) + ".png");
                if (s[0] >= FRAMES[FRAMES.length - 1]) pending.remove(s);
            }
            boolean all = seen.containsAll(expect) && pending.isEmpty();
            if (all || t[0] >= TIMEOUT) {
                Set<String> missing = new LinkedHashSet<>(expect);
                missing.removeAll(seen);
                log(name + (all ? ": every attack seen" : ": timed out") + " after " + t[0] + " ticks; not seen " + missing);
                return true;
            }
            return false;
        });
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "kill @e[type=!player]"); return true; });
        AutoShot.wait(20);
    }

    /**
     * {@code -Pautoshot=m3hbrutal}: each monster's brutal moves (added/m3h/brutal), forced in turn on the golem with the same side camera, frames at a fifth,
     * two fifths, three fifths and four fifths of the move ({@code m3hbrutal_<mob>_<move>_<n>.png}).
     */
    private static void brutal(String[] m) {
        String name = m[0], type = "groidcinematics:m3h_" + name;
        List<String> moves = new ArrayList<>();
        int[] st = {0, -1, 0};                  // move index, tick in move, frames taken
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!player]");
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "summon minecraft:iron_golem 0.5 -60 0.5 {NoAI:1b,Tags:[\"m3hdummy\"],PersistenceRequired:1b}");
            AutoShot.cmd(p, "effect give @e[tag=m3hdummy] resistance infinite 255 true");
            AutoShot.cmd(p, "effect give @e[tag=m3hdummy] regeneration infinite 255 true");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "execute positioned 0.5 -60 " + (0.5 + Integer.parseInt(m[1])) + " run groid m3h summon " + name); return true; });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "damage @e[type=" + type + ",limit=1] 1 minecraft:mob_attack by @e[tag=m3hdummy,limit=1]"); return true; });
        AutoShot.wait(60);
        AutoShot.step((mc, p) -> {
            Entity e = p.serverLevel().getEntities((Entity) null, new net.minecraft.world.phys.AABB(-200, -100, -200, 200, 100, 200), x -> x.getType().builtInRegistryHolder().key().location().toString().equals(type)).stream().findFirst().orElse(null);
            Entity dummy = p.serverLevel().getEntities((Entity) null, new net.minecraft.world.phys.AABB(-200, -100, -200, 200, 100, 200), x -> x.getTags().contains("m3hdummy")).stream().findFirst().orElse(null);
            if (e == null || dummy == null) { log(name + ": gone"); return true; }
            if (moves.isEmpty()) {
                moves.addAll(com.groid.cinematics.added.m3h.brutal.Brutal.names((LivingEntity) e));
                log(name + " brutal moves " + moves);
                if (moves.isEmpty()) return true;
            }
            camera(p, e, dummy);
            mc.gui.getChat().clearMessages(false);
            if (st[1] == -1) {
                if (st[0] >= moves.size()) return true;
                // the move from where the monster stands now: the golem a fair distance off for the ranged ones
                AutoShot.cmd(p, "groid m3h brutal " + moves.get(st[0]));
                log(name + " brutal " + moves.get(st[0]));
                st[1] = 0;
                return false;
            }
            st[1]++;
            int len = 150;
            for (int i = 1; i <= 4; i++) if (st[1] == len * i / 5) AutoShot.grab(mc, "m3hbrutal_" + name + "_" + moves.get(st[0]) + "_" + i + ".png");
            if (st[1] >= len) {
                AutoShot.cmd(p, "effect clear @e[type=" + type + "] minecraft:slowness");
                st[0]++;
                st[1] = -1;
            }
            return false;
        });
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "kill @e[type=!player]"); return true; });
        AutoShot.wait(20);
    }

    /**
     * {@code -Pautoshot=m3htrace}: a fixed camera on one fight for 600 ticks, a frame every 4 ({@code m3htrace_<mob>_<tick>.png}), and a line a tick of what the
     * monster did ({@code [m3htrace]}: position, step, horizontal speed, the one-shot it plays, its root-motion run, busy, invisible, on ground), to find where
     * it slides, jumps or vanishes.
     */
    private static void trace(String[] m) {
        String name = m[0], type = "groidcinematics:m3h_" + name;
        int[] t = {0};
        double[] last = {Double.NaN, 0, 0};
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!player]");
            AutoShot.cmd(p, "gamemode spectator");
            AutoShot.cmd(p, "summon minecraft:iron_golem 0.5 -60 0.5 {NoAI:1b,Tags:[\"m3hdummy\"],PersistenceRequired:1b}");
            AutoShot.cmd(p, "effect give @e[tag=m3hdummy] resistance infinite 255 true");
            AutoShot.cmd(p, "effect give @e[tag=m3hdummy] regeneration infinite 255 true");
            AutoShot.cmd(p, "tp @s 30.5 -52 0.5 90 15");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "execute positioned 0.5 -60 " + (0.5 + Integer.parseInt(m[1])) + " run groid m3h summon " + name); return true; });
        AutoShot.wait(5);
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "damage @e[type=" + type + ",limit=1] 1 minecraft:mob_attack by @e[tag=m3hdummy,limit=1]"); return true; });
        AutoShot.step((mc, p) -> {
            t[0]++;
            Entity e = p.serverLevel().getEntities((Entity) null, new net.minecraft.world.phys.AABB(-200, -100, -200, 200, 100, 200), x -> x.getType().builtInRegistryHolder().key().location().toString().equals(type)).stream().findFirst().orElse(null);
            if (e == null) { log(name + " trace: gone at " + t[0]); return true; }
            double step = Double.isNaN(last[0]) ? 0 : Math.sqrt(Math.pow(e.getX() - last[0], 2) + Math.pow(e.getZ() - last[2], 2));
            last[0] = e.getX(); last[1] = e.getY(); last[2] = e.getZ();
            String anim = anim(e);
            Entity ce = mc.level == null ? null : mc.level.getEntity(e.getId());      // what the player sees: the client's copy
            String canim = ce == null ? "?" : anim(ce);
            LOG.info(String.format("[m3htrace] %s t=%d pos=%.2f,%.2f,%.2f step=%.3f v=%.3f anim=%s client=%s busy=%s inv=%s ground=%s yaw=%.0f", name, t[0], e.getX(), e.getY(), e.getZ(), step,
                    e.getDeltaMovement().horizontalDistance(), anim, canim, com.groid.cinematics.added.m3h.M3hBoot.busy((LivingEntity) e), e.isInvisible(), e.onGround(), ((LivingEntity) e).yBodyRot));
            mc.gui.getChat().clearMessages(false);
            if (t[0] % 4 == 0) AutoShot.grab(mc, String.format("m3htrace_%s_%04d.png", name, t[0]));
            return t[0] >= 600;
        });
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "kill @e[type=!player]"); return true; });
        AutoShot.wait(20);
    }

    /** The camera from the side of the fight: square to the line between monster and golem, far enough back for the monster's size, a little above. */
    private static void camera(ServerPlayer p, Entity e, Entity dummy) {
        double mx = (e.getX() + dummy.getX()) / 2, my = Math.min(e.getY(), dummy.getY()), mz = (e.getZ() + dummy.getZ()) / 2;
        double dx = e.getX() - dummy.getX(), dz = e.getZ() - dummy.getZ(), len = Math.sqrt(dx * dx + dz * dz);
        if (len < 1) {           // on top of each other: square to the monster's own facing
            double r = Math.toRadians(e.getYRot());
            dx = -Math.sin(r);
            dz = Math.cos(r);
            len = 1;
        }
        double back = Math.max(12, e.getBbWidth() * 2.5 + 6);
        double cx = mx - dz / len * back, cz = mz + dx / len * back, cy = my + e.getBbHeight() * 0.6 + 4;
        double fx = mx - cx, fy = my + e.getBbHeight() * 0.5 - cy, fz = mz - cz;
        float yaw = (float) (Math.toDegrees(Math.atan2(fz, fx)) - 90), pitch = (float) -Math.toDegrees(Math.atan2(fy, Math.sqrt(fx * fx + fz * fz)));
        p.teleportTo(p.serverLevel(), cx, cy, cz, yaw, pitch);
    }

    /** The animation it is playing: the originals' synced animation, or "attack" while Bulldrome and Popo swing. */
    private static String anim(Entity e) {
        if (e instanceof LivingEntity l && l.swinging) return "attack";
        try {
            Object a = e.getClass().getField("animationprocedure").get(e);   // the synced value is cleared the next tick (M3hAnimations)
            return a == null ? "" : a.toString();
        } catch (ReflectiveOperationException ex) {
            return "";
        }
    }
}
