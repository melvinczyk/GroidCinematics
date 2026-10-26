package com.groid.cine.fx;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cine.CinematicEngine;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A real player as an {@link Actor}: a client-only player body in their own skin (bundled, so it never waits on the network) wearing the gear
 * they wear on the server. The cast is read from the cast files mods register ({@link #cast}, e.g. {@code assets/groidcinematics/opening/players.json}:
 * each item as its full NBT, enchantments and trims included; an item whose mod is missing is left off, a missing weapon falls back to the entry's
 * {@code fallback}).
 */
public final class PlayerActor extends RemotePlayer {
    private static final java.util.List<ResourceLocation> CASTS = new java.util.ArrayList<>();
    private static final Map<String, Entry> ENTRIES = new LinkedHashMap<>();
    private static final Map<String, PlayerActor> ACTORS = new HashMap<>();

    private record Entry(String name, UUID uuid, ResourceLocation skin, boolean slim, Map<EquipmentSlot, String> gear, String fallback) {}

    private final ResourceLocation skin;
    private final boolean slim;

    private PlayerActor(ClientLevel level, Entry e) {
        super(level, new GameProfile(e.uuid, e.name));
        this.skin = e.skin;
        this.slim = e.slim;
        for (var g : e.gear.entrySet()) {
            ItemStack s = stack(g.getValue());
            if (s.isEmpty() && g.getKey() == EquipmentSlot.MAINHAND) s = stack("{id:\"" + e.fallback + "\",Count:1b}");
            setItemSlot(g.getKey(), s);
        }
    }

    /** The actor for player {@code name} (case-insensitive), made once per level; null if they are not in the cast. */
    @Nullable
    public static PlayerActor get(String name) {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        load();
        String k = name.toLowerCase(java.util.Locale.ROOT);
        PlayerActor a = ACTORS.get(k);
        if (a != null && a.level() == level) return a;
        Entry e = ENTRIES.get(k);
        if (e == null) return null;
        try {
            a = new PlayerActor(level, e);
        } catch (Throwable ex) {
            CinematicEngine.LOG.warn("[cine] could not make player actor {}: {}", name, ex.toString());
            return null;
        }
        ACTORS.put(k, a);
        return a;
    }

    /** The cast's names, in the file's order. */
    public static java.util.List<String> names() {
        load();
        java.util.List<String> out = new java.util.ArrayList<>();
        for (Entry e : ENTRIES.values()) out.add(e.name);
        return out;
    }

    /** A cast file ({@code {"players": [{name, uuid, skin, slim?, head?, chest?, legs?, feet?, mainhand?, offhand?, fallback?}]}}) to read actors from. */
    public static void cast(ResourceLocation file) {
        if (!CASTS.contains(file)) CASTS.add(file);
        ENTRIES.clear();
    }

    public static void forget() {
        ACTORS.clear();
    }

    private static void load() {
        if (!ENTRIES.isEmpty()) return;
        for (ResourceLocation cast : CASTS) load(cast);
    }

    private static void load(ResourceLocation cast) {
        try {
            var res = Minecraft.getInstance().getResourceManager().getResource(cast);
            if (res.isEmpty()) return;
            try (var in = new InputStreamReader(res.get().open(), StandardCharsets.UTF_8)) {
                JsonObject root = JsonParser.parseReader(in).getAsJsonObject();
                for (var el : root.getAsJsonArray("players")) {
                    JsonObject o = el.getAsJsonObject();
                    Map<EquipmentSlot, String> gear = new LinkedHashMap<>();
                    put(gear, EquipmentSlot.HEAD, o, "head");
                    put(gear, EquipmentSlot.CHEST, o, "chest");
                    put(gear, EquipmentSlot.LEGS, o, "legs");
                    put(gear, EquipmentSlot.FEET, o, "feet");
                    put(gear, EquipmentSlot.MAINHAND, o, "mainhand");
                    put(gear, EquipmentSlot.OFFHAND, o, "offhand");
                    String name = o.get("name").getAsString();
                    ENTRIES.put(name.toLowerCase(java.util.Locale.ROOT), new Entry(name, UUID.fromString(o.get("uuid").getAsString()),
                            new ResourceLocation(o.get("skin").getAsString()), o.has("slim") && o.get("slim").getAsBoolean(), gear,
                            o.has("fallback") ? o.get("fallback").getAsString() : "minecraft:netherite_sword"));
                }
            }
        } catch (Exception ex) {
            CinematicEngine.LOG.warn("[cine] could not read the cast {}: {}", cast, ex.toString());
        }
    }

    private static void put(Map<EquipmentSlot, String> gear, EquipmentSlot slot, JsonObject o, String key) {
        if (o.has(key) && !o.get(key).isJsonNull()) gear.put(slot, o.get(key).getAsString());
    }

    private static ItemStack stack(String snbt) {
        try {
            var tag = TagParser.parseTag(snbt);
            if (!ForgeRegistries.ITEMS.containsKey(new ResourceLocation(tag.getString("id")))) return ItemStack.EMPTY;
            return ItemStack.of(tag);
        } catch (Exception ex) {
            return ItemStack.EMPTY;
        }
    }

    /** Their offhand shield raised (the vanilla block pose) or lowered, until set again. */
    public void block(boolean on) {
        setLivingEntityFlag(1, on);
        setLivingEntityFlag(2, on);
        useItem = on ? getOffhandItem() : ItemStack.EMPTY;
        useItemRemaining = on ? 72000 : 0;
    }

    @Override
    public ResourceLocation getSkinTextureLocation() {
        return skin;
    }

    @Override
    public String getModelName() {
        return slim ? "slim" : "default";
    }

    @Override
    public boolean isSkinLoaded() {
        return true;
    }

    @Override
    public boolean isModelPartShown(PlayerModelPart part) {
        return part != PlayerModelPart.CAPE;
    }

    @Override
    public boolean isSpectator() {
        return false;
    }

    @Override
    public boolean isCreative() {
        return false;
    }
}
