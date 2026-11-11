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
 * and each attack animation the monster starts (read off the client's animationprocedure, or the swing for Bulldrome and Popo, which only swing) is shot four times as it
 * plays: {@code m3hall_<mob>_<animation>_<1-4>.png}. Each monster fights for {@link #TIMEOUT} ticks ({@code -Pm3htimeout}); the log names
 * what was not seen ({@code [m3hall]}). {@code -Pm3honly=arzuros,barioth} films a few. {@code -Pautoshot=umall} does the same for the Unnamed Monster ports
 * (added/unnamed): {@code umall_<mob>_<animation>_<1-4>.png}, log {@code [umall]}.
 */
final class M3hShots {
    private static final Logger LOG = LogUtils.getLogger();
    private static final int TIMEOUT = Integer.getInteger("m3h.timeout", 3600);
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

    /** The Unnamed Monster ports: their skills' animations (what the procedures setAnimation). */
    private static final String[][] UM_MOBS = {
            {"anjanath", "14", "animation.anjanath.hit,animation.anjanath.hit2,animation.anjanath.hit3,animation.anjanath.roar"},
            {"barroth", "12", "animation.barroth.hit1,animation.barroth.hit2,animation.barroth.hit3"},
            {"jade_barroth", "12", "animation.barroth.hit1,animation.barroth.hit2,animation.barroth.hit3,animation.barroth.hit4,animation.barroth.hit5"},
            {"great_girros", "12", "animation.great_girros.hit1,animation.great_girros.hit2,animation.great_girros.hit3,animation.great_girros.roar"},
            {"great_jagras", "12", "animation.great_jagras.hit1,animation.great_jagras.hit2,animation.great_jagras.hit3"},
            {"jyuratodus", "12", "animation.jyuratodus.hit1,animation.jyuratodus.hit2,animation.jyuratodus.hit3"},
            {"rathalos", "14", "animation.rathalos.hit1,animation.rathalos.hit2,animation.rathalos.hit3,animation.rathalos.hit4"},
            {"zinogre", "14", "animation.zinogre.hit1,animation.zinogre.hit2,animation.zinogre.hit3,animation.zinogre.roar"},
            {"stygian_zinogre", "14", "animation.zinogre.hit1,animation.zinogre.hit2,animation.zinogre.hit5,animation.zinogre.roar"},
    };

    /** The gem-fed beasts of MHEF and Dinosauria (added/mhef): every move clip of their kits; the 4th field is the full entity id. */
    private static final String[][] MH_MOBS = {
            {"anjanath", "16", "right_bite,left_bite,headbutt_left,headbutt_right,hip_check,left_back_kick,right_back_kick,left_tail_swipe,right_tail_swipe,tail_sweep,jump_attack,fire,sneeze,slime_sneeze,roar", "groidcinematics:mhef_anjanath"},
            {"rathalos", "16", "bite_left,bite_right,tailspin_first,Fire_ball,charge_running,flying_blaze_around,fly_backwards,fly_stomp", "groidcinematics:mhef_rathalos"},
            {"torvosaurus", "14", "attack.bite,misc.grab_mouth,misc.grab_arms,attack.tail_swing,attack.feet_stomp,move.charge,attack.spit_smoke", "groidcinematics:dino_torvosaurus"},
    };

    /** The run: its frame and log prefix, and the registry and command namespace of its mobs. */
    private static String TAG = "m3hall", NS = "m3h";

    /** Whether the arena is the Plesioth's pool. */
    private static final boolean[] pool = {false};

    private M3hShots() {}

    private static void log(String s) {
        LOG.info("[" + TAG + "] " + s);
    }

    static void plan() {
        plan("m3hall", "m3h", MOBS);
    }

    static void umPlan() {
        plan("umall", "um", UM_MOBS);
    }

    static void mhPlan() {
        plan("mhall", "mh", MH_MOBS);
    }

    private static void plan(String tag, String ns, String[][] mobs) {
        TAG = tag;
        NS = ns;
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
            boolean boxes = Boolean.getBoolean("m3h.boxes");   // the hit zones drawn, seen from the player's eyes
            mc.getEntityRenderDispatcher().setRenderHitBoxes(boxes);
            mc.options.setCameraType(boxes ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK);
            return true;
        });
        for (String[] m : mobs) if (want == null || want.contains(m[0])) mob(m);
        AutoShot.step((mc, p) -> { log("done"); return true; });
    }

    private static void mob(String[] m) {
        String name = m[0], type = m.length > 3 ? m[3] : "groidcinematics:" + NS + "_" + name;
        Set<String> expect = new LinkedHashSet<>(List.of(m[2].split(",")));
        Set<String> seen = new LinkedHashSet<>();
        List<int[]> pending = new ArrayList<>();          // {ticks left to frame 1.., index into names}
        List<String> names = new ArrayList<>();
        String[] last = {""};
        int[] t = {0};
        int[] pace = {0, 0, 0};                             // moves started, longest gap, tick of the last
        int[] under = {0, 0, 0, 0};                         // -Pm3hunder: ticks under it, drops, this stay, longest stay
        AutoShot.step((mc, p) -> {
            AutoShot.cmd(p, "kill @e[type=!player]");
            // the Plesioth is aquatic (water-bound pathing, a crawl on land): it is filmed in a pool, the rest on dry grass
            boolean wet = name.equals("plesioth");
            if (wet != pool[0]) {                       // only on a change: a fill that changes nothing says so in chat, over the frames
                pool[0] = wet;
                AutoShot.cmd(p, "fill -24 -63 -12 24 -59 48 " + (wet ? "water" : "air"));   // the player stands in it, waist deep
                if (!wet) AutoShot.cmd(p, "fill -24 -63 -12 24 -62 48 dirt");
                if (!wet) AutoShot.cmd(p, "fill -24 -61 -12 24 -61 48 grass_block");
            }
            AutoShot.cmd(p, "tp @s 0.5 -60 0.5 0 0");
            return true;
        });
        AutoShot.wait(20);
        AutoShot.step((mc, p) -> {
            log("summon " + name);
            AutoShot.cmd(p, "execute positioned 0.5 -60 " + (0.5 + Integer.getInteger("m3h.dist", Integer.parseInt(m[1]))) + " run groid " + NS + " summon " + name);
            return true;
        });
        AutoShot.wait(10);
        if (!Boolean.getBoolean("m3h.unprovoked")) AutoShot.step((mc, p) -> { AutoShot.cmd(p, "damage @e[type=" + type + ",limit=1] 1 minecraft:player_attack by @p"); return true; });   // provoked: Popo only fights back
        AutoShot.step((mc, p) -> {
            t[0]++;
            Entity e = p.serverLevel().getEntities((Entity) null, p.getBoundingBox().inflate(160), x -> x.getType().builtInRegistryHolder().key().location().toString().equals(type))
                    .stream().findFirst().orElse(null);
            if (e == null && t[0] < 100) return false;   // the server lags the client at a world's start: the summon may not have run yet
            if (e == null) {
                log(name + ": gone after " + t[0] + " ticks; seen " + seen);
                return true;
            }
            // keep the player in reach and looking at it: the camera sits behind the player
            boolean underRun = Boolean.getBoolean("m3h.under");
            if (underRun && t[0] > 60 && t[0] % 100 == 61) {   // -Pm3hunder: every 5 s the player is dropped in under its middle: how long does it stay?
                AutoShot.cmd(p, String.format(java.util.Locale.ROOT, "tp @s %.2f %.2f %.2f", e.getX(), e.getY(), e.getZ()));
                under[1]++;
            }
            double[] in = com.groid.cinematics.added.beast.BeastBody.outOf(e, p);
            if (underRun && t[0] > 62 && in != null && in[2] > 0 && p.getY() < e.getY() + e.getBbHeight() * 0.75) {   // inside its trunk
                under[0]++;
                under[2]++;
                under[3] = Math.max(under[3], under[2]);
            } else under[2] = 0;
            if (!underRun && t[0] % 4 == 0) AutoShot.cmd(p, "tp @s ~ ~ ~ facing entity @e[type=" + type + ",limit=1] feet");
            if (t[0] % 100 == 0 && p.distanceTo(e) > 40) AutoShot.cmd(p, "tp @s " + e.getX() + " " + e.getY() + " " + (e.getZ() - 14) + " 0 0");
            Entity seenBy = mc.level == null ? null : mc.level.getEntity(e.getId());   // what the client plays, not what the server asked for
            String anim = anim(seenBy == null ? e : seenBy, expect.contains("attack"));
            if (t[0] % 50 == 25) AutoShot.grab(mc, TAG + "_" + name + "_gait_" + t[0] + "_" + com.groid.cinematics.added.beast.BeastGait.describe(seenBy).replaceAll("[^a-zA-Z]", "").replaceAll("bsdegt", "") + ".png");   // how it moves between blows
            if (t[0] % 100 == 0) log(name + " state at " + t[0] + ": " + state(e, p) + " gait=" + com.groid.cinematics.added.beast.BeastGait.describe(seenBy));
            var zones = com.groid.cinematics.added.beast.BeastParts.get(e);
            if (zones != null && t[0] == 40) log(name + " zones: " + zones.describe());
            if (zones != null && t[0] == 60 && e instanceof LivingEntity le) {   // one strike on each zone: what it takes
                StringBuilder b = new StringBuilder();
                for (var part : zones.parts()) {
                    le.invulnerableTime = 0;
                    float hp = le.getHealth();
                    part.hurt(p.damageSources().playerAttack(p), 10.0F);
                    b.append(((com.groid.cinematics.added.beast.BeastPart) part).partName()).append(String.format("=%.1f ", hp - le.getHealth()));
                }
                le.invulnerableTime = 0;
                log(name + " strike 10 on each zone: " + b);
            }
            if (!anim.equals(last[0])) {
                last[0] = anim;
                if ((expect.contains(anim) || anim.contains("g_"))) {   // the pace: every move it starts, and the longest wait between two
                    pace[0]++;
                    pace[1] = Math.max(pace[1], t[0] - pace[2]);
                    pace[2] = t[0];
                    log(name + " move " + anim + " at " + t[0]);
                }
                if ((expect.contains(anim) || anim.contains("g_")) && seen.add(anim)) {
                    // how far the player is from the monster's centre, against its half-width: under it means the player stands inside the monster
                    log(name + " " + anim + " at " + t[0] + String.format(" (player %.1f from centre, half-width %.1f, jaws at %.1f)", Math.sqrt(Math.pow(p.getX() - e.getX(), 2) + Math.pow(p.getZ() - e.getZ(), 2)), e.getBbWidth() / 2, com.groid.cinematics.added.beast.BeastBody.standoff(e, p)));
                    names.add(anim);
                    pending.add(new int[] {0, names.size() - 1});
                }
            }
            for (int[] s : new ArrayList<>(pending)) {
                s[0]++;
                for (int i = 0; i < FRAMES.length; i++)
                    if (s[0] == FRAMES[i]) AutoShot.grab(mc, TAG + "_" + name + "_" + names.get(s[1]) + "_" + (i + 1) + ".png");
                if (s[0] >= FRAMES[FRAMES.length - 1]) pending.remove(s);
            }
            boolean all = seen.containsAll(expect) && pending.isEmpty();
            if (t[0] >= TIMEOUT && pending.isEmpty()) {   // the whole time, every monster: the pace is measured over it
                Set<String> missing = new LinkedHashSet<>(expect);
                missing.removeAll(seen);
                log(name + (all ? ": every attack seen" : ": timed out") + " after " + t[0] + " ticks; not seen " + missing
                        + String.format("; %d moves, %.1f a minute, longest wait %d ticks", pace[0], pace[0] * 1200.0 / t[0], Math.max(pace[1], t[0] - pace[2]))
                        + (under[1] > 0 ? String.format("; inside its trunk %d ticks over %d drops (%.0f a drop), longest %d", under[0], under[1], under[0] / (double) under[1], under[3]) : ""));
                return true;
            }
            return false;
        });
        AutoShot.step((mc, p) -> { AutoShot.cmd(p, "kill @e[type=!player]"); return true; });
        AutoShot.wait(20);
    }

    /** What its AI is waiting on: its true DATA_ flags, its timers, its target, how far the player is, its effects, its running goals. */
    private static String state(Entity e, ServerPlayer p) {
        StringBuilder b = new StringBuilder();
        for (java.lang.reflect.Field f : e.getClass().getFields())
            if (f.getName().startsWith("DATA_") && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                try {
                    Object v = e.getEntityData().get((net.minecraft.network.syncher.EntityDataAccessor<?>) f.get(null));
                    if (Boolean.TRUE.equals(v)) b.append(f.getName().substring(5)).append(' ');
                    else if (v instanceof Integer i) b.append(f.getName().substring(5)).append('=').append(i).append(' ');
                } catch (ReflectiveOperationException ignored) {}
            }
        for (String k : e.getPersistentData().getAllKeys()) if (k.contains("Timer")) b.append(k).append('=').append((int) e.getPersistentData().getDouble(k)).append(' ');
        if (e instanceof net.minecraft.world.entity.Mob m) {
            b.append("target=").append(m.getTarget() == null ? "none" : m.getTarget().getType().toShortString());
            m.goalSelector.getRunningGoals().forEach(g -> b.append(" goal=").append(g.getGoal().getClass().getName().replaceAll(".*\\.", "")));
            var path = m.getNavigation().getPath();
            b.append(" path=").append(path == null ? "none" : path.isDone() ? "done" : (path.getNextNodeIndex() + "/" + path.getNodeCount() + "->" + path.getTarget().toShortString()));
            b.append(String.format(" move=%s speed=%.2f v=%.2f yaw=%.0f", m.getMoveControl().hasWanted() ? "wanted" : "idle", m.getSpeed(), m.getDeltaMovement().horizontalDistance(), m.getYRot()));
            m.getActiveEffects().forEach(x -> b.append(" fx=").append(x.getEffect().getDescriptionId().replaceAll(".*\\.", "")).append(x.getAmplifier()));
        }
        b.append(String.format(" player=%.1f,%.1f", p.getX(), p.getZ())); b.append(String.format(" dist=%.1f dy=%.1f", Math.sqrt(Math.pow(p.getX() - e.getX(), 2) + Math.pow(p.getZ() - e.getZ(), 2)), p.getY() - e.getY()));
        return b.toString();
    }

    /** The animation it is playing: the client's {@code animationprocedure} (what its "procedure" controller plays, "empty" between), or "attack" while
     *  Bulldrome and Popo swing. */
    private static String anim(Entity e, boolean swings) {
        if (swings && e instanceof LivingEntity l && l.swinging) return "attack";
        try {
            Object a = e.getClass().getField("animationprocedure").get(e);
            return a == null ? "" : a.toString();
        } catch (ReflectiveOperationException ex) {
            return "";
        }
    }
}
