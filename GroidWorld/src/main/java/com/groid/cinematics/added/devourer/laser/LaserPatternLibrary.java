package com.groid.cinematics.added.devourer.laser;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.groid.cinematics.added.devourer.Dog;
import com.groid.cinematics.added.devourer.laser.LaserPatternSpec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;

public class LaserPatternLibrary
extends SimpleJsonResourceReloadListener {
    private static final String DIRECTORY = "dog_laser_patterns";
    private static final Gson GSON = new Gson();
    private static final Map<ResourceLocation, LaserPatternSpec> PATTERNS = new TreeMap<ResourceLocation, LaserPatternSpec>();
    private static final List<LaserPatternSpec> ORDERED = new ArrayList<LaserPatternSpec>();

    public LaserPatternLibrary() {
        super(GSON, DIRECTORY);
    }

    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        PATTERNS.clear();
        for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet()) {
            try {
                PATTERNS.put(entry.getKey(), LaserPatternSpec.parse(GsonHelper.convertToJsonObject((JsonElement)entry.getValue(), (String)"pattern")));
            }
            catch (Exception e) {
                Dog.LOGGER.error("Skipping laser pattern {}: {}", entry.getKey(), e.getMessage());
            }
        }
        ORDERED.clear();
        ORDERED.addAll(PATTERNS.values());
        Dog.LOGGER.info("Loaded {} laser pattern(s): {}", ORDERED.size(), PATTERNS.keySet());
    }

    public static int count() {
        return ORDERED.size();
    }

    @Nullable
    public static LaserPatternSpec pick(RandomSource random, boolean phaseTwo, float healthFraction, @Nullable LaserPatternSpec avoid) {
        LaserPatternSpec picked = LaserPatternLibrary.weightedPick(random, phaseTwo, healthFraction, avoid);
        return picked != null ? picked : LaserPatternLibrary.weightedPick(random, phaseTwo, healthFraction, null);
    }

    @Nullable
    private static LaserPatternSpec weightedPick(RandomSource random, boolean phaseTwo, float healthFraction, @Nullable LaserPatternSpec avoid) {
        int total = 0;
        for (LaserPatternSpec spec : ORDERED) {
            if (spec == avoid || !spec.eligible(phaseTwo, healthFraction)) continue;
            total += spec.weight();
        }
        if (total <= 0) {
            return null;
        }
        int roll = random.nextInt(total);
        for (LaserPatternSpec spec : ORDERED) {
            if (spec == avoid || !spec.eligible(phaseTwo, healthFraction) || (roll -= spec.weight()) >= 0) continue;
            return spec;
        }
        return null;
    }

    public static List<LaserPatternSpec> targetSpawned(boolean phaseTwo, float healthFraction) {
        ArrayList<LaserPatternSpec> out = new ArrayList<LaserPatternSpec>();
        for (LaserPatternSpec spec : ORDERED) {
            if (spec.spawn() != LaserPatternSpec.Spawn.TARGET || !spec.eligible(phaseTwo, healthFraction)) continue;
            out.add(spec);
        }
        return out;
    }

    public static Set<ResourceLocation> ids() {
        return Collections.unmodifiableSet(PATTERNS.keySet());
    }

    @Nullable
    public static LaserPatternSpec byId(ResourceLocation id) {
        return PATTERNS.get(id);
    }
}

