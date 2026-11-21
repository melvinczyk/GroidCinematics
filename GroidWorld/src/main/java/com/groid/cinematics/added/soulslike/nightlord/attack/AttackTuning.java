package com.groid.cinematics.added.soulslike.nightlord.attack;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.groid.cinematics.added.soulslike.nightlord.attack.NightLordAttacks;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

public final class AttackTuning {
    private static final Logger LOG = LogUtils.getLogger();
    private static volatile Map<String, Map<String, Double>> overrides = Map.of();

    public static double get(String attackId, String key, double fallback) {
        Map<String, Double> forAttack = overrides.get(attackId);
        if (forAttack == null) {
            return fallback;
        }
        Double v = forAttack.get(key);
        return v != null ? v : fallback;
    }

    public static int getInt(String attackId, String key, int fallback) {
        return (int)Math.round(AttackTuning.get(attackId, key, fallback));
    }

    private AttackTuning() {
    }

    public static final class Loader
    extends SimpleJsonResourceReloadListener {
        private static final Gson GSON = new GsonBuilder().create();

        public Loader() {
            super(GSON, "nightlord_tuning");
        }

        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
            HashMap<String, Map<String, Double>> parsed = new HashMap<String, Map<String, Double>>();
            int values = 0;
            for (Map.Entry<ResourceLocation, JsonElement> file : files.entrySet()) {
                if (!file.getValue().isJsonObject()) continue;
                JsonObject root = file.getValue().getAsJsonObject();
                for (Map.Entry attack : root.entrySet()) {
                    if (!((JsonElement)attack.getValue()).isJsonObject()) continue;
                    Map keys = parsed.computeIfAbsent((String)attack.getKey(), k -> new HashMap());
                    for (Map.Entry field : ((JsonElement)attack.getValue()).getAsJsonObject().entrySet()) {
                        try {
                            keys.put((String)field.getKey(), ((JsonElement)field.getValue()).getAsDouble());
                            ++values;
                        }
                        catch (Exception ignored) {
                            LOG.warn("[NightLord] tuning: '{}' -> '{}' is not a number, ignored", attack.getKey(), field.getKey());
                        }
                    }
                }
            }
            overrides = parsed;
            if (parsed.isEmpty()) {
                LOG.debug("[NightLord] Attack tuning: no overrides, using the values from the code.");
                return;
            }
            LOG.warn("[NightLord] Attack tuning active: {} value(s) across {} attack(s) - these override the code!", values, parsed.size());
            List<String> unknown = parsed.keySet().stream().filter(id -> NightLordAttacks.ALL.stream().noneMatch(a -> a.id().equals(id))).sorted().toList();
            if (!unknown.isEmpty()) {
                LOG.warn("[NightLord] Tuning names {} attack(s) that no longer exist - the file is probably from an older version: {}", unknown.size(), unknown);
            }
            for (Map.Entry e : parsed.entrySet()) {
                LOG.warn("[NightLord]   {} -> {}", e.getKey(), e.getValue());
            }
        }
    }
}

