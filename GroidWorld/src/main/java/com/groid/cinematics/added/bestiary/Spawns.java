/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.Codec
 *  net.minecraft.core.Holder
 *  net.minecraft.core.registries.BuiltInRegistries
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.tags.TagKey
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.MobCategory
 *  net.minecraft.world.level.biome.Biome
 *  net.minecraft.world.level.biome.MobSpawnSettings$SpawnerData
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$ConfigValue
 *  net.minecraftforge.common.ForgeConfigSpec$IntValue
 *  net.minecraftforge.common.world.BiomeModifier
 *  net.minecraftforge.common.world.BiomeModifier$Phase
 *  net.minecraftforge.common.world.MobSpawnSettingsBuilder
 *  net.minecraftforge.common.world.ModifiableBiomeInfo$BiomeInfo$Builder
 *  net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries$Keys
 */
package com.groid.cinematics.added.bestiary;

import com.mojang.serialization.Codec;
import com.groid.cinematics.added.bestiary.MobConfig;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.MobSpawnSettingsBuilder;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class Spawns {
    private static final Map<String, Setting> ALL = new LinkedHashMap<String, Setting>();
    private static final String T = "skarrn.configuration.mobs.";
    private static final DeferredRegister<Codec<? extends BiomeModifier>> MODIFIERS = DeferredRegister.create((ResourceKey)ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, (String)"bestiary");

    private Spawns() {
    }

    static void define(ForgeConfigSpec.Builder b, String key, ForgeConfigSpec.BooleanValue spawning, int weight, int min, int max, String ... biomes) {
        ForgeConfigSpec.IntValue w = b.comment("How often they come against the others of their kind in a biome (a zombie has 100, a cow 8). 0 for never.").translation("skarrn.configuration.mobs.weight").defineInRange("weight", weight, 0, 1000);
        ForgeConfigSpec.IntValue lo = b.comment("Smallest group.").translation("skarrn.configuration.mobs.minGroup").defineInRange("minGroup", min, 1, 32);
        ForgeConfigSpec.IntValue hi = b.comment("Largest group (never below minGroup).").translation("skarrn.configuration.mobs.maxGroup").defineInRange("maxGroup", max, 1, 32);
        ForgeConfigSpec.ConfigValue in = b.comment(new String[]{"Where they come: a biome (minecraft:desert) or a tag (#minecraft:is_overworld). An entry with numbers", "after it (bestiary:rotmire_edge 15 1 2) has its own weight and group there; the rest take the ones above."}).translation("skarrn.configuration.mobs.biomes").defineListAllowEmpty(List.of("biomes"), () -> List.of(biomes), o -> o instanceof String);
        ALL.put(key, new Setting(spawning, w, lo, hi, (ForgeConfigSpec.ConfigValue<List<? extends String>>)in));
    }

    private static boolean in(Holder<Biome> biome, String where) {
        ResourceLocation id = ResourceLocation.tryParse((String)(where.startsWith("#") ? where.substring(1) : where));
        if (id == null) {
            return false;
        }
        return where.startsWith("#") ? biome.is(TagKey.create((ResourceKey)Registries.BIOME, (ResourceLocation)id)) : biome.is(id);
    }

    private static int number(String s, int or) {
        try {
            return Math.max(0, Integer.parseInt(s));
        }
        catch (NumberFormatException e) {
            return or;
        }
    }

    static void register(Object bus) {
        MODIFIERS.register(FMLJavaModLoadingContext.get().getModEventBus());
    }

    static {
        MODIFIERS.register("mob_spawns", () -> Modifier.CODEC);
    }

    private record Setting(ForgeConfigSpec.BooleanValue spawning, ForgeConfigSpec.IntValue weight, ForgeConfigSpec.IntValue min, ForgeConfigSpec.IntValue max, ForgeConfigSpec.ConfigValue<List<? extends String>> biomes) {
    }

    public record Modifier() implements BiomeModifier
    {
        public static final Codec<Modifier> CODEC = Codec.unit(Modifier::new);

        public void modify(Holder<Biome> biome, BiomeModifier.Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
            if (phase != BiomeModifier.Phase.MODIFY || !MobConfig.SPEC.isLoaded()) {
                return;
            }
            MobSpawnSettingsBuilder spawns = builder.getMobSpawnSettings();
            block0: for (Map.Entry<String, Setting> e : ALL.entrySet()) {
                EntityType type = (EntityType)BuiltInRegistries.ENTITY_TYPE.get(new ResourceLocation("bestiary", e.getKey()));
                MobCategory category = type.getCategory();
                spawns.getSpawner(category).removeIf(d -> d.type == type);
                Setting s = e.getValue();
                if (!((Boolean)s.spawning().get()).booleanValue() || (Integer)s.weight().get() <= 0) continue;
                for (String entry : (List<String>)(List)s.biomes().get()) {
                    int max;
                    String[] f = entry.trim().split(" +");
                    if (f[0].isEmpty() || !Spawns.in(biome, f[0])) continue;
                    boolean own = f.length >= 4;
                    int weight = own ? Spawns.number(f[1], (Integer)s.weight().get()) : (Integer)s.weight().get();
                    int min = Math.max(1, own ? Spawns.number(f[2], (Integer)s.min().get()) : (Integer)s.min().get());
                    int n = max = own ? Spawns.number(f[3], (Integer)s.max().get()) : (Integer)s.max().get();
                    if (weight <= 0) continue block0;
                    spawns.addSpawn(category, new MobSpawnSettings.SpawnerData(type, weight, min, Math.max(min, max)));
                    continue block0;
                }
            }
        }

        public Codec<? extends BiomeModifier> codec() {
            return CODEC;
        }
    }
}

