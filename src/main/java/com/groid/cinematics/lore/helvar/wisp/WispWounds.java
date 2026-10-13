package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The Wisp watching what is actually hurting them: it keeps a short memory of every blow (what dealt it, how much, when) so that, asked, it can say where the
 * damage has been coming from and what share each thing dealt ("what's been hitting me", "damage breakdown"); the death report ({@link WispCare#autopsy})
 * borrows the same memory to add what share of the killing each source did. It also keeps an eye on their buffs: when a good effect that had a real duration
 * left is about to run out, it says so once. The memory is in RAM only and lasts two minutes.
 */
public final class WispWounds {
    private WispWounds() {}

    private static final long WINDOW = 20L * 120;                                   // two minutes
    private static final int MAX = 80;

    private record Hit(String who, double amount, long at) {}

    private static final Map<UUID, Deque<Hit>> HITS = new HashMap<>();
    /** Per player and effect: whether it was seen with a real duration left (so its expiry is worth a word). */
    private static final Map<UUID, Map<MobEffect, Boolean>> LONG_ENOUGH = new HashMap<>();
    private static final Map<UUID, Set<MobEffect>> WARNED = new HashMap<>();
    /** The buffs worth telling them about when they ran out. */
    private static final Set<MobEffect> WATCH = Set.of(MobEffects.DAMAGE_BOOST, MobEffects.MOVEMENT_SPEED, MobEffects.DAMAGE_RESISTANCE,
            MobEffects.REGENERATION, MobEffects.FIRE_RESISTANCE, MobEffects.WATER_BREATHING, MobEffects.NIGHT_VISION, MobEffects.ABSORPTION,
            MobEffects.HEALTH_BOOST, MobEffects.DIG_SPEED, MobEffects.JUMP, MobEffects.SLOW_FALLING, MobEffects.CONDUIT_POWER,
            MobEffects.DOLPHINS_GRACE, MobEffects.LUCK, MobEffects.HERO_OF_THE_VILLAGE, MobEffects.INVISIBILITY);

    /** What dealt a blow, named for a sentence: a mob by its display name, a player by theirs, else the kind of harm. */
    static String who(DamageSource src) {
        var k = src.getEntity();
        if (k instanceof Player pl) return pl.getName().getString();
        if (k instanceof LivingEntity le) return WispMind.nameOf(le.getType());
        return switch (src.type().msgId()) {
            case "fall", "flyIntoWall" -> "falling";
            case "lava" -> "lava";
            case "inFire", "onFire", "hotFloor" -> "fire";
            case "drown" -> "drowning";
            case "outOfWorld", "genericKill" -> "the void";
            case "explosion", "explosion.player" -> "explosions";
            case "starve" -> "hunger";
            case "magic", "indirectMagic", "wither" -> "magic";
            case "cactus" -> "cactus";
            case "freeze" -> "the cold";
            case "lightningBolt" -> "lightning";
            case "stalagmite", "fallingStalactite" -> "stalagmites";
            case "sweetBerryBush" -> "berry bushes";
            case "sonic_boom", "sonicboom" -> "the Warden's scream";
            default -> {
                String id = src.type().msgId();
                yield id == null || id.isEmpty() ? "something" : id.replace('_', ' ');
            }
        };
    }

    @SubscribeEvent
    public static void hurt(LivingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getAmount() <= 0) return;
        long now = p.serverLevel().getGameTime();
        Deque<Hit> q = HITS.computeIfAbsent(p.getUUID(), k -> new ArrayDeque<>());
        q.addLast(new Hit(who(e.getSource()), e.getAmount(), now));
        prune(q, now);
    }

    private static void prune(Deque<Hit> q, long now) {
        while (!q.isEmpty() && (now - q.peekFirst().at() > WINDOW || q.size() > MAX)) q.removeFirst();
    }

    /** Where their wounds have been coming from over the last couple of minutes: the biggest source, its share, and the next one if it matters. */
    record Share(String top, int pct, String second, int secondPct, int kinds) {}

    static Share share(ServerPlayer p, long now) {
        Deque<Hit> q = HITS.get(p.getUUID());
        if (q == null) return null;
        prune(q, now);
        if (q.isEmpty()) return null;
        Map<String, Double> sums = new LinkedHashMap<>();
        double total = 0;
        for (Hit h : q) {
            sums.merge(h.who(), h.amount(), Double::sum);
            total += h.amount();
        }
        if (total <= 0) return null;
        var sorted = sums.entrySet().stream().sorted((a, b) -> Double.compare(b.getValue(), a.getValue())).toList();
        int pct = (int) Math.round(100 * sorted.get(0).getValue() / total);
        boolean two = sorted.size() > 1 && sorted.get(1).getValue() / total >= 0.15;
        return new Share(sorted.get(0).getKey(), pct,
                two ? sorted.get(1).getKey() : null,
                two ? (int) Math.round(100 * sorted.get(1).getValue() / total) : 0, sums.size());
    }

    /** The death report is done with this run of blows. */
    static void clear(ServerPlayer p) {
        HITS.remove(p.getUUID());
    }

    /** "What's been hitting me", "damage breakdown": where the damage has come from and how it splits. */
    static List<String> answer(ServerLevel level, ServerPlayer p, Wisp w, String text) {
        Share s = share(p, level.getGameTime());
        if (s == null) return WispMind.L(WispLines.say(p, "wounds_none"));
        if (s.second() != null)
            return WispMind.L(WispLines.say(p, "wounds_report2", "top", s.top(), "pct", String.valueOf(s.pct()),
                    "second", s.second(), "spct", String.valueOf(s.secondPct())));
        return WispMind.L(WispLines.say(p, "wounds_report", "top", s.top(), "pct", String.valueOf(s.pct())));
    }

    /** Once a second per player: a good buff that had a real duration left is about to run out. */
    static void buffs(ServerLevel level, ServerPlayer p) {
        long now = level.getGameTime();
        if (WispBrain.paused(p, WispBrain.WARN, now) || p.isCreative() || p.isSpectator() || !p.isAlive()) return;
        Map<MobEffect, Boolean> longs = LONG_ENOUGH.computeIfAbsent(p.getUUID(), k -> new HashMap<>());
        Set<MobEffect> warned = WARNED.computeIfAbsent(p.getUUID(), k -> new HashSet<>());
        for (MobEffectInstance inst : p.getActiveEffects()) {
            MobEffect fx = inst.getEffect();
            if (!WATCH.contains(fx) || inst.isInfiniteDuration()) continue;
            int secs = inst.getDuration() / 20;
            if (secs > 20) {                                                       // applied or refreshed with real time left: its end will matter
                longs.put(fx, true);
                warned.remove(fx);
                continue;
            }
            if (secs <= 0 || secs > 15 || !Boolean.TRUE.equals(longs.get(fx)) || warned.contains(fx)) continue;
            warned.add(fx);
            String name = fx.getDisplayName().getString();
            String line = WispLines.say(p, "buff_fading", "buff", name, "secs", String.valueOf(secs));
            if (line != null && Wisps.remarkAs(WispBrain.QUIPS, p, 0.5, 45, line)) return;   // one at a time
        }
    }
}
