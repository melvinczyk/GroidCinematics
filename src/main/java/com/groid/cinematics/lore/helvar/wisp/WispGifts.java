package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * What the Wisp does for a player who asks: it flies into them and lends them something for a while, each on its own long cooldown (per player, saved).
 * <i>Glow</i> keeps it inside them the whole time, so they shine blue like it (a vanilla Glowing outline; blue by putting a team-less player in a blue team
 * for the length of it: a player who is already on a team keeps their team's colour).
 */
public final class WispGifts {
    /** {@code cool}: seconds before it can be asked again; {@code ask}: what it says as it goes in; {@code done}: as it comes out (one of each, at random). */
    enum Gift {
        GLOW(150, new String[]{"Hold still. Don't mind me.", "Okay, going in. Don't mind the tingle.", "Here I come. Try not to sneeze.", "In I go. Say 'wisp, stop' to get me out."},
                new String[]{"There. All yours again.", "Out I pop.", "And... out. Still shiny?", "That's all the glow I've got."}),
        LANTERN(300, new String[]{"Let me see for you.", "Borrowing my eyes? Here.", "Lights on. Mine, not yours."},
                new String[]{"Better? That'll fade in a minute.", "There. Cats would be jealous.", "See? Dark is just light that hasn't arrived yet."}),
        MEND(360, new String[]{"Stay still.", "Hold on, patching.", "Easy. I've got you."},
                new String[]{"Patched. Mostly.", "Good as... well, better.", "There. Try to keep it that way."}),
        BREATHE(480, new String[]{"Deep breath. Mine, this time.", "Here. Gills, on the house.", "Breathe. I've got air. Somehow."},
                new String[]{"That's the last of my air.", "Go on, you're a fish now. A temporary one.", "Gills deployed. Don't thank me, just surface."}),
        FEATHER(360, new String[]{"Jump. I've got you.", "Light as a feather. Mostly a feather.", "Falling? Not on my watch."},
                new String[]{"Whee. That's all I've got.", "Soft landings. Remember who did that.", "Down you go. Gently."}),
        SWIFT(300, new String[]{"Run. I'll push.", "Go go go.", "Speed incoming."},
                new String[]{"That's the push.", "Off you zoom.", "Fast. Fast fast fast."}),
        CURE(600, new String[]{"Hold still. This might tingle.", "Ew. Out, nasty. Out.", "Cleaning you up. Brace."},
                new String[]{"Clean. Mostly. Don't make a habit of it.", "All gone. You're welcome.", "There. Nothing left but you."});

        final int cool;
        final String[] asks, dones;

        Gift(int cool, String[] asks, String[] dones) {
            this.cool = cool;
            this.asks = asks;
            this.dones = dones;
        }

        String ask(net.minecraft.util.RandomSource r) {
            return asks[r.nextInt(asks.length)];
        }

        String done(net.minecraft.util.RandomSource r) {
            return dones[r.nextInt(dones.length)];
        }
    }

    static final String TEAM = "groid_wisp";
    private record Glowing(String name, long end) {}
    private static final Map<UUID, Glowing> GLOWING = new HashMap<>();

    private WispGifts() {}

    /** May {@code g} be done now (its rest is over)? For the things it does on its own. */
    static boolean ready(ServerPlayer p, Gift g, long now) {
        return now >= p.getPersistentData().getLong("GroidWispGift_" + g.name());
    }

    /** Seconds until {@code g} is ready for this player (0 if it is). */
    static long remaining(ServerPlayer p, Gift g, long now) {
        return Math.max(0, (p.getPersistentData().getLong("GroidWispGift_" + g.name()) - now + 19) / 20);
    }

    /** Says what happened (null: it is doing it, and says so itself). */
    static List<String> give(ServerLevel level, ServerPlayer p, Wisp w, Gift g) {
        if (w.busy()) return List.of("One thing at a time.");
        CompoundTag d = p.getPersistentData();
        String key = "GroidWispGift_" + g.name();
        long now = level.getGameTime(), until = d.getLong(key);
        if (now < until) {
            long m = Math.max(1, Math.round((until - now) / 1200.0));
            return List.of("Not yet. Ask me in about " + m + " minute" + (m == 1 ? "" : "s") + ".");
        }
        if (g == Gift.MEND && p.getHealth() >= p.getMaxHealth() - 1) return List.of("You look fine to me.");
        if (g == Gift.CURE && !p.hasEffect(MobEffects.POISON) && !p.hasEffect(MobEffects.WITHER)) return List.of("Nothing to cure. Not poisoned, not withering. Yet.");
        d.putLong(key, now + Math.round(20L * g.cool * WispFeelings.cooldownFactor(p, now)));
        WispBrain.acted(p, now);
        w.tell(g.ask(w.getRandom()), true);
        if (g == Gift.GLOW) {
            glow(p, 600);
            w.dive(600, 0.8, () -> w.tell(g.done(w.getRandom()), true));
        } else {
            apply(p, g);                                                     // it works the moment it goes in: the rest is for show
            w.dive(8, 0.8, () -> w.tell(g.done(w.getRandom()), true));
        }
        return null;
    }

    private static void apply(ServerPlayer p, Gift g) {
        switch (g) {
            case LANTERN -> p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 60, 0, true, false));
            case MEND -> p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 8, 1, true, true));
            case BREATHE -> p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 20 * 45, 0, true, false));
            case FEATHER -> p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 20, 0, true, false));
            case SWIFT -> p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 25, 0, true, false));
            case CURE -> {                                              // poison and wither only: a lot less than a bucket of milk
                p.removeEffect(MobEffects.POISON);
                p.removeEffect(MobEffects.WITHER);
            }
            default -> {
            }
        }
    }

    static boolean glowing(ServerPlayer p) {
        return GLOWING.containsKey(p.getUUID());
    }

    /** "Stop": the glow ends now, and the blue with it. */
    static void stopGlow(ServerPlayer p) {
        p.removeEffect(MobEffects.GLOWING);
        if (GLOWING.remove(p.getUUID()) != null) unglow(p.getServer(), p.getScoreboardName());
    }

    static void glow(ServerPlayer p, int ticks) {
        p.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0, false, false));
        if (p.getTeam() != null) return;                                   // theirs already: it keeps its colour
        Scoreboard sb = p.getServer().getScoreboard();
        PlayerTeam t = sb.getPlayerTeam(TEAM);
        if (t == null) {
            t = sb.addPlayerTeam(TEAM);
            t.setColor(ChatFormatting.AQUA);
        }
        sb.addPlayerToTeam(p.getScoreboardName(), t);
        GLOWING.put(p.getUUID(), new Glowing(p.getScoreboardName(), p.serverLevel().getGameTime() + ticks));
    }

    private static void unglow(MinecraftServer server, String name) {
        Scoreboard sb = server.getScoreboard();
        PlayerTeam t = sb.getPlayerTeam(TEAM);
        if (t != null && sb.getPlayersTeam(name) == t) sb.removePlayerFromTeam(name, t);
    }

    /** Once a second: the blue goes when the glow does. */
    static void tick(MinecraftServer server) {
        if (GLOWING.isEmpty()) return;
        long now = server.overworld().getGameTime();
        for (Iterator<Map.Entry<UUID, Glowing>> it = GLOWING.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            if (now >= e.getValue().end()) {
                unglow(server, e.getValue().name());
                it.remove();
            }
        }
    }

    /** Logged out or in: no player is left blue. */
    static void sweep(ServerPlayer p) {
        GLOWING.remove(p.getUUID());
        if (p.getTeam() != null && TEAM.equals(p.getTeam().getName())) unglow(p.getServer(), p.getScoreboardName());
    }

    static void stopping(MinecraftServer server) {
        for (var e : new ArrayList<>(GLOWING.values())) unglow(server, e.name());
        GLOWING.clear();
    }

    /** On its own: if it is time it may help again, it does (fire, a long fall...), and says so. */
    static void autoAid(ServerLevel level, ServerPlayer p, Wisp w) {
        if (level.getGameTime() < p.getPersistentData().getLong("GroidWispAid")) return;
        for (String line : aid(level, p, w)) w.tell(line, false);
        WispMind.autoHelped(p, level.getGameTime());
    }

    /** "WISP!!!": it looks them over and does the most useful thing it can (an effect, once a minute), and says what it sees. */
    static List<String> aid(ServerLevel level, ServerPlayer p, Wisp w) {
        return aid(level, p, w, 0.45);
    }

    /** As {@link #aid(ServerLevel, ServerPlayer, Wisp)}, mending them once their health is under {@code hurt} (a fraction): battle mode asks for it sooner. */
    static List<String> aid(ServerLevel level, ServerPlayer p, Wisp w, double hurt) {
        CompoundTag d = p.getPersistentData();
        long now = level.getGameTime();
        boolean ready = now >= d.getLong("GroidWispAid");
        List<String> out = new ArrayList<>();
        double frac = p.getHealth() / p.getMaxHealth();
        MobEffectInstance fx = null;
        boolean cure = false;
        String say = null;
        if (!p.onGround() && p.fallDistance > 5 && !p.isInWater() && !p.getAbilities().flying && !p.isFallFlying()) {
            fx = new MobEffectInstance(MobEffects.SLOW_FALLING, 20 * 10, 0, true, false);
            say = "Falling! I've got you.";
        } else if (p.isEyeInFluid(net.minecraft.tags.FluidTags.WATER) && p.getAirSupply() < 120) {
            fx = new MobEffectInstance(MobEffects.WATER_BREATHING, 20 * 30, 0, true, false);
            say = "Breathe! Mine, for half a minute.";
        } else if (p.isOnFire() || p.isInLava()) {
            fx = new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20 * 20, 0, true, false);
            say = "Fire! Out of it. I've put a ward on you.";
        } else if (p.hasEffect(MobEffects.POISON) || p.hasEffect(MobEffects.WITHER)) {
            cure = true;
            fx = new MobEffectInstance(MobEffects.REGENERATION, 20 * 5, 0, true, true);
            say = "Poison! Out, out, out. There. Cleaned.";
        } else if (frac < hurt) {
            fx = new MobEffectInstance(MobEffects.REGENERATION, 20 * 8, 1, true, true);
            say = "You're hurt! Hold on, I'll patch you.";
        }
        if (fx != null) {
            if (ready) {
                if (cure) {
                    p.removeEffect(MobEffects.POISON);
                    p.removeEffect(MobEffects.WITHER);
                }
                p.addEffect(fx);
                d.putLong("GroidWispAid", now + Math.round(20 * 60 * WispFeelings.cooldownFactor(p, now)));
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1.0, p.getZ(), 6, 0.4, 0.7, 0.4, 0.02);
                out.add(say);
            } else out.add("I've given all I can for now. Get clear!");
        }
        var hunters = level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(20), m -> m instanceof net.minecraft.world.entity.monster.Enemy && m.isAlive() && m.getTarget() == p);
        if (!hunters.isEmpty()) {
            net.minecraft.world.entity.Mob near = hunters.get(0);
            for (var m : hunters) if (m.distanceToSqr(p) < near.distanceToSqr(p)) near = m;
            WispBosses.highlight(p, near, 20 * 8);
            net.minecraft.world.phys.Vec3 v = near.position().subtract(p.position()), look = p.getLookAngle();
            double len = Math.max(0.01, Math.hypot(v.x, v.z)), dot = (look.x * v.x + look.z * v.z) / (len * Math.max(0.01, Math.hypot(look.x, look.z))), cross = look.x * v.z - look.z * v.x;
            String side = dot > 0.5 ? "ahead of you" : dot < -0.5 ? "behind you" : cross < 0 ? "to your left" : "to your right";
            out.add(hunters.size() + " after you; the nearest is " + side + ". I've marked it.");
        }
        if (p.getFoodData().getFoodLevel() <= 4) out.add("You're starving. Eat.");
        if (out.isEmpty()) out.add("I can't see anything wrong. " + Math.round(p.getHealth()) + "/" + Math.round(p.getMaxHealth()) + " health, nothing on you. What's up?");
        return out.size() > 2 ? new ArrayList<>(out.subList(0, 2)) : out;
    }
}
