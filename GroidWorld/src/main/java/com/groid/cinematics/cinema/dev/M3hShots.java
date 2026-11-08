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
 * GROID: {@code -Pautoshot=m3hall}: every attack of every ported M3H monster (added/m3h), filmed in third person. The originals pick their attacks themselves (a
 * timer, a landed hit, a roar on taking a target), so nothing is forced: the player stands as an unkillable target, provokes the monster and turns to face it,
 * and each attack animation the monster starts (read off its synced animation, or the swing for Bulldrome and Popo, which only swing) is shot four times as it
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
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            return true;
        });
        for (String[] m : MOBS) if (want == null || want.contains(m[0])) mob(m);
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
            AutoShot.cmd(p, "tp @s 0.5 -60 0.5 0 0");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            log("summon " + name);
            AutoShot.cmd(p, "execute positioned 0.5 -60 " + (0.5 + Integer.parseInt(m[1])) + " run groid m3h summon " + name);
            return true;
        });
        AutoShot.wait(10);
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "damage @e[type=" + type + ",limit=1] 1 minecraft:player_attack by @p"); return true; });   // provoked: Popo only fights back
        AutoShot.step((mc, p) -> {
            t[0]++;
            Entity e = p.serverLevel().getEntities((Entity) null, p.getBoundingBox().inflate(160), x -> x.getType().builtInRegistryHolder().key().location().toString().equals(type))
                    .stream().findFirst().orElse(null);
            if (e == null) {
                log(name + ": gone after " + t[0] + " ticks; seen " + seen);
                return true;
            }
            // keep the player in reach and looking at it: the camera sits behind the player
            if (t[0] % 4 == 0) AutoShot.cmd(p, "tp @s ~ ~ ~ facing entity @e[type=" + type + ",limit=1] feet");
            if (t[0] % 100 == 0 && p.distanceTo(e) > 40) AutoShot.cmd(p, "tp @s " + e.getX() + " " + e.getY() + " " + (e.getZ() - 14) + " 0 0");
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

    /** The animation it is playing: the originals' synced animation, or "attack" while Bulldrome and Popo swing. */
    private static String anim(Entity e) {
        if (e instanceof LivingEntity l && l.swinging) return "attack";
        try {
            Object a = e.getClass().getMethod("getSyncedAnimation").invoke(e);
            return a == null ? "" : a.toString();
        } catch (ReflectiveOperationException ex) {
            return "";
        }
    }
}
