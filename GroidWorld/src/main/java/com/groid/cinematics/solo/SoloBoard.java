package com.groid.cinematics.solo;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Who has soloed which boss: the finisher of a fight who also dealt at least 95% of its damage, read from the pack's fight log
 * (kubejs/exported/boss_fights.json by default, {@code soloFile} in the config; boss_kills.json beside it gives each name's uuid). A player
 * within range of such a boss is sent the list, which the client draws top left ({@code SoloHud}). boss_rewards.js awards the Soloist's Sigil by the same rule.
 */
public final class SoloBoard {
    private static final int RANGE = 48;
    /** Fixed: a solo is 95% of the fight's damage (boss_rewards.js SOLO_SHARE is the same). */
    public static final double SHARE = 0.95;
    private static final Map<String, List<String>> SOLOS = new HashMap<>();
    /** Per boss, each soloist's fastest solo in ms (durationMs, or durationSeconds from older entries); absent when no solo was timed. */
    private static final Map<String, Map<String, Long>> BEST = new HashMap<>();
    private static final Map<String, UUID> UUIDS = new HashMap<>();
    private static final Map<UUID, String> SENT = new HashMap<>();
    private static long stamp = -1;

    private SoloBoard() {}

    private static Path file() {
        return FMLPaths.GAMEDIR.get().resolve(CineConfig.SOLO_FILE.get());
    }

    /** Reread when the file changed (the pack rewrites it on every boss death). */
    private static synchronized void load() {
        Path f = file();
        long t;
        try { t = Files.getLastModifiedTime(f).toMillis() ^ Files.size(f); } catch (Exception e) { t = -2; }
        if (t == stamp) return;
        stamp = t;
        SOLOS.clear();
        BEST.clear();
        UUIDS.clear();
        try {
            JsonObject all = JsonParser.parseString(Files.readString(f, StandardCharsets.UTF_8)).getAsJsonObject();
            for (var boss : all.entrySet()) {
                if (!boss.getValue().isJsonArray()) continue;
                Set<String> names = new LinkedHashSet<>();
                Map<String, Long> best = new HashMap<>();
                for (var fight : boss.getValue().getAsJsonArray()) {
                    JsonObject o = fight.getAsJsonObject();
                    if (!o.has("finisher") || o.get("finisher").isJsonNull() || !o.has("participants")) continue;
                    String fin = o.get("finisher").getAsString();
                    JsonObject p = o.getAsJsonObject("participants");
                    if (!p.has(fin) || p.getAsJsonObject(fin).get("share").getAsDouble() < SHARE) continue;
                    names.add(fin);
                    long ms = ms(o);
                    if (ms >= 0) best.merge(fin, ms, Math::min);
                }
                if (!names.isEmpty()) {
                    SOLOS.put(boss.getKey(), new ArrayList<>(names));
                    BEST.put(boss.getKey(), best);
                }
            }
        } catch (Exception ignored) {}                                                                   // no fight log yet: nobody has soloed anything
        try {
            JsonObject kills = JsonParser.parseString(Files.readString(f.resolveSibling("boss_kills.json"), StandardCharsets.UTF_8)).getAsJsonObject();
            for (var e : kills.entrySet())
                if (e.getValue().isJsonObject() && e.getValue().getAsJsonObject().has("uuid"))
                    try { UUIDS.put(e.getKey(), UUID.fromString(e.getValue().getAsJsonObject().get("uuid").getAsString())); } catch (Exception ignored) {}
        } catch (Exception ignored) {}
    }

    /** A fight's length in ms, or -1 when it was not timed. */
    private static long ms(JsonObject o) {
        if (o.has("durationMs") && !o.get("durationMs").isJsonNull()) return o.get("durationMs").getAsLong();
        if (o.has("durationSeconds") && !o.get("durationSeconds").isJsonNull()) return Math.round(o.get("durationSeconds").getAsDouble() * 1000);
        return -1;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 20 != 0) return;
        if (!CineConfig.SOLO_HUD.get()) return;
        load();
        for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
            String boss = SOLOS.isEmpty() ? "" : nearest(p);
            if (boss.equals(SENT.getOrDefault(p.getUUID(), ""))) continue;
            SENT.put(p.getUUID(), boss);
            List<String> names = boss.isEmpty() ? List.of() : SOLOS.get(boss);
            List<UUID> ids = new ArrayList<>();
            List<Long> times = new ArrayList<>();
            Map<String, Long> best = BEST.getOrDefault(boss, Map.of());
            for (String n : names) {
                ids.add(uuid(e.getServer(), n));
                times.add(best.getOrDefault(n, -1L));
            }
            CineNetwork.send(p, new CineNetwork.SoloList(boss, names, ids, times));
        }
    }

    @SubscribeEvent
    public static void leave(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) {
        SENT.remove(e.getEntity().getUUID());
    }

    /** The registry id of a boss within range that someone has soloed, or "". */
    private static String nearest(ServerPlayer p) {
        String best = "";
        double d = Double.MAX_VALUE;
        for (LivingEntity m : p.level().getEntitiesOfClass(LivingEntity.class, new AABB(p.blockPosition()).inflate(RANGE), x -> x != p && !(x instanceof ServerPlayer))) {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).toString();
            double dd = m.distanceToSqr(p);
            if (dd < d && SOLOS.containsKey(id)) { d = dd; best = id; }
        }
        return best;
    }

    private static UUID uuid(net.minecraft.server.MinecraftServer s, String name) {
        UUID u = UUIDS.get(name);
        if (u != null) return u;
        ServerPlayer on = s.getPlayerList().getPlayerByName(name);
        if (on != null) return on.getUUID();
        return s.getProfileCache().get(name).map(com.mojang.authlib.GameProfile::getId).orElseGet(() -> net.minecraft.core.UUIDUtil.createOfflinePlayerUUID(name));
    }
}
