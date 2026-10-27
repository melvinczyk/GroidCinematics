package com.groid.cinematics.trophy;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.RegistryObject;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Boss trophies: one placeable statue per boss, from groid_trophies.json (tools/gen_trophies.py writes it and every model, texture and
 * loot table). Given by the pack's boss_rewards.js on every kill; a soloist's trophy carries their name and time (BlockEntityTag Soloist,
 * SoloMs), glints and sheds a few gold motes. Right-click a placed trophy: the boss's sound and particles, and its stats for every player
 * ({@code TrophyStats}). They were KubeJS blocks (kubejs:&lt;id&gt;) until 0.105.0; worlds keep theirs through {@link #remap}.
 */
public final class Trophies {
    public record Row(String id, ResourceLocation boss, int tier, float[] box, String sound, float pitch, List<String> particles) {}

    public static final Map<String, Row> ROWS = new LinkedHashMap<>();
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, GroidCinematics.MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GroidCinematics.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GroidCinematics.MOD_ID);
    private static final List<RegistryObject<Block>> ALL = new ArrayList<>();
    private static final List<RegistryObject<Item>> ALL_ITEMS = new ArrayList<>();
    public static RegistryObject<BlockEntityType<TrophyBlockEntity>> ENTITY;

    private Trophies() {}

    public static void init(IEventBus bus) {
        load();
        for (Row r : ROWS.values()) {
            RegistryObject<Block> b = BLOCKS.register(r.id(), () -> new TrophyBlock(r));
            ALL.add(b);
            ALL_ITEMS.add(ITEMS.register(r.id(), () -> new TrophyItem(b.get(), new Item.Properties().rarity(rarity(r.tier())))));
        }
        ENTITY = TYPES.register("trophy", () -> BlockEntityType.Builder.of(TrophyBlockEntity::new, ALL.stream().map(RegistryObject::get).toArray(Block[]::new)).build(null));
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        bus.addListener(Trophies::tab);
        MinecraftForge.EVENT_BUS.register(Trophies.class);
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.groid.cinematics.trophy.client.TrophyClient.init(bus));
    }

    private static Rarity rarity(int tier) {
        return tier >= 4 ? Rarity.EPIC : tier == 3 ? Rarity.RARE : tier == 2 ? Rarity.UNCOMMON : Rarity.COMMON;
    }

    private static void load() {
        try (var in = Trophies.class.getResourceAsStream("/groid_trophies.json")) {
            JsonArray all = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray();
            for (JsonElement e : all) {
                JsonObject o = e.getAsJsonObject();
                float[] box = new float[6];
                for (int i = 0; i < 6; i++) box[i] = o.getAsJsonArray("box").get(i).getAsFloat();
                List<String> parts = new ArrayList<>();
                o.getAsJsonArray("particles").forEach(p -> parts.add(p.getAsString()));
                Row r = new Row(o.get("id").getAsString(), new ResourceLocation(o.get("boss").getAsString()), o.get("tier").getAsInt(), box,
                        o.get("sound").getAsString(), o.get("pitch").getAsFloat(), parts);
                ROWS.put(r.id(), r);
            }
        } catch (Exception ex) {
            GroidCinematics.LOG.error("[trophy] groid_trophies.json unreadable: {}", ex.toString());
        }
    }

    /** The trophy of a boss, or null. */
    public static Row of(ResourceLocation boss) {
        for (Row r : ROWS.values()) if (r.boss().equals(boss)) return r;
        return null;
    }

    /** A boss's display name as the pack knows it: its trophy's name without " Trophy" (Paimon's entity name is his Echo's), else the entity's. */
    public static String bossName(String boss) {
        ResourceLocation rl = ResourceLocation.tryParse(boss);
        if (rl == null) return boss;
        Row r = of(rl);
        if (r != null) {
            String s = net.minecraft.network.chat.Component.translatable("block." + GroidCinematics.MOD_ID + "." + r.id()).getString();
            if (s.endsWith(" Trophy")) return s.substring(0, s.length() - 7);
        }
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(rl).map(e -> e.getDescription().getString()).orElse(boss);
    }

    private static void tab(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) ALL_ITEMS.forEach(e::accept);
    }

    /** The KubeJS trophies (kubejs:&lt;id&gt;) a world still holds become ours, placed and in inventories alike. */
    @SubscribeEvent
    public static void remap(MissingMappingsEvent e) {
        for (var m : e.getMappings(ForgeRegistries.Keys.BLOCKS, "kubejs"))
            if (ROWS.containsKey(m.getKey().getPath())) m.remap(ForgeRegistries.BLOCKS.getValue(GroidCinematics.id(m.getKey().getPath())));
        for (var m : e.getMappings(ForgeRegistries.Keys.ITEMS, "kubejs"))
            if (ROWS.containsKey(m.getKey().getPath())) m.remap(ForgeRegistries.ITEMS.getValue(GroidCinematics.id(m.getKey().getPath())));
    }
}
