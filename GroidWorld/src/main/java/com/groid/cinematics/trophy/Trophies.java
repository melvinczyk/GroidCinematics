package com.groid.cinematics.trophy;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Boss trophies, one per boss, all described by groid_trophies.json (tools/gen_trophies.py writes it and every model, texture and
 * loot table; docs/TROPHIES.md). Ours are statues registered here; a row with an {@code item} is another mod's own trophy (Twilight
 * Forest's), which we give and gild but never register. {@link TrophyRewards} hands them out from the fight log; a soloist's is marked
 * ({@link Solo}) and shows the boss's last phase, gilded.
 */
public final class Trophies {
    /** One table row. {@code item} is set for another mod's trophy. */
    public record Row(String id, ResourceLocation boss, int tier, String name, float[] box, String sound, float pitch, List<String> particles,
                      @Nullable ResourceLocation item) {
        public Item asItem() {
            Item it = ForgeRegistries.ITEMS.getValue(item != null ? item : GroidCinematics.id(id));
            return it == null ? Items.AIR : it;
        }

        /** The trophy to give; a soloist's carries their {@link Solo}. */
        public ItemStack stack(@Nullable Solo solo) {
            ItemStack st = new ItemStack(asItem());
            return solo == null || st.isEmpty() ? st : solo.mark(st);
        }

        /** The trophy to give {@code owner}: theirs ({@link Owner}), and a soloist's carries their {@link Solo}. */
        public ItemStack stack(@Nullable Solo solo, Owner owner) {
            ItemStack st = stack(solo);
            return st.isEmpty() ? st : owner.mark(st);
        }
    }

    public static final Map<String, Row> ROWS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, Row> BY_BOSS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, Row> BY_ITEM = new LinkedHashMap<>();
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, GroidCinematics.MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GroidCinematics.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GroidCinematics.MOD_ID);
    private static final List<RegistryObject<Block>> BLOCKS_ALL = new ArrayList<>();
    private static final List<RegistryObject<Item>> ITEMS_ALL = new ArrayList<>();
    public static RegistryObject<BlockEntityType<TrophyBlockEntity>> ENTITY;

    private Trophies() {}

    public static void init(IEventBus bus) {
        load();
        for (Row r : ROWS.values()) {
            if (r.item() != null) continue;                                                         // another mod's: it registers its own
            RegistryObject<Block> b = BLOCKS.register(r.id(), () -> new TrophyBlock(r));
            BLOCKS_ALL.add(b);
            ITEMS_ALL.add(ITEMS.register(r.id(), () -> new TrophyItem(b.get(), new Item.Properties().rarity(rarity(r.tier())))));
        }
        ENTITY = TYPES.register("trophy", () -> BlockEntityType.Builder.of(TrophyBlockEntity::new, BLOCKS_ALL.stream().map(RegistryObject::get).toArray(Block[]::new)).build(null));
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        TrophySoloLoot.register(bus);
        bus.addListener(Trophies::tab);
        MinecraftForge.EVENT_BUS.register(TrophyRewards.class);
        MinecraftForge.EVENT_BUS.register(TrophyHeads.class);
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.groid.cinematics.trophy.client.TrophyClient.init(bus));
    }

    private static Rarity rarity(int tier) {
        return tier >= 4 ? Rarity.EPIC : tier == 3 ? Rarity.RARE : tier == 2 ? Rarity.UNCOMMON : Rarity.COMMON;
    }

    private static void load() {
        try (var in = Trophies.class.getResourceAsStream("/groid_trophies.json")) {
            for (JsonElement e : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonArray()) {
                JsonObject o = e.getAsJsonObject();
                float[] box = {0, 0, 0, 16, 16, 16};
                if (o.has("box")) for (int i = 0; i < 6; i++) box[i] = o.getAsJsonArray("box").get(i).getAsFloat();
                List<String> parts = new ArrayList<>();
                if (o.has("particles")) o.getAsJsonArray("particles").forEach(p -> parts.add(p.getAsString()));
                Row r = new Row(o.get("id").getAsString(), new ResourceLocation(o.get("boss").getAsString()), o.get("tier").getAsInt(),
                        o.has("name") ? o.get("name").getAsString() : "", box, o.has("sound") ? o.get("sound").getAsString() : "",
                        o.has("pitch") ? o.get("pitch").getAsFloat() : 1F, parts, o.has("item") ? new ResourceLocation(o.get("item").getAsString()) : null);
                ROWS.put(r.id(), r);
                BY_BOSS.put(r.boss(), r);
                BY_ITEM.put(r.item() != null ? r.item() : GroidCinematics.id(r.id()), r);
            }
        } catch (Exception ex) {
            GroidCinematics.LOG.error("[trophy] groid_trophies.json unreadable: {}", ex.toString());
        }
    }

    /** The trophy of a boss, or null. */
    @Nullable
    public static Row of(@Nullable ResourceLocation boss) {
        return boss == null ? null : BY_BOSS.get(boss);
    }

    /** The trophy an item or block is (ours or another mod's), or null. */
    @Nullable
    public static Row ofItem(Item item) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
        return key == null ? null : BY_ITEM.get(key);
    }

    /** A boss's name as the pack knows it: its trophy's ("Paimon"; his entity's own name is his Echo's), else the entity's. */
    public static String bossName(String boss) {
        ResourceLocation rl = ResourceLocation.tryParse(boss);
        Row r = of(rl);
        if (r != null && !r.name().isEmpty()) return r.name();
        if (r != null && r.item() == null) {
            String s = Component.translatable("block." + GroidCinematics.MOD_ID + "." + r.id()).getString();
            if (s.endsWith(" Trophy")) return s.substring(0, s.length() - 7);
        }
        return rl == null ? boss : BuiltInRegistries.ENTITY_TYPE.getOptional(rl).map(e -> e.getDescription().getString()).orElse(boss);
    }

    private static void tab(BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) ITEMS_ALL.forEach(e::accept);
    }
}
