package com.groid.cinematics.lore.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * One or two dim, italic lines of in-world history on items, read from {@code assets/groidcinematics/lore/tooltips.json}
 * ({@code "namespace:item": "line"} or {@code ["line", "line"]}). Always last, never a mechanic or an instruction.
 */
public final class LoreTooltips {
    private static final ResourceLocation FILE = GroidCinematics.id("lore/tooltips.json");
    private static final Style STYLE = Style.EMPTY.withColor(0x8E8AA0).withItalic(true);
    private static volatile Map<ResourceLocation, List<String>> lines = Map.of();
    private static volatile Map<String, List<String>> gems = Map.of();
    /** Share of Apotheosis gems that carry a lore line at all (decided per stack, so it never flickers). */
    private static final int GEM_CHANCE = 45;

    private LoreTooltips() {}

    public static void registerReload(RegisterClientReloadListenersEvent e) {
        e.registerReloadListener(new SimplePreparableReloadListener<Map<ResourceLocation, List<String>>>() {
            @Override
            protected Map<ResourceLocation, List<String>> prepare(ResourceManager rm, ProfilerFiller p) {
                Map<ResourceLocation, List<String>> out = new HashMap<>();
                for (var res : rm.getResourceStack(FILE)) {
                    try (var in = new InputStreamReader(res.open(), StandardCharsets.UTF_8)) {
                        JsonObject o = JsonParser.parseReader(in).getAsJsonObject();
                        for (var en : o.entrySet()) {
                            if (en.getKey().startsWith("_")) continue;
                            ResourceLocation id = ResourceLocation.tryParse(en.getKey());
                            if (id == null) continue;
                            JsonElement v = en.getValue();
                            if (v.isJsonArray()) {
                                List<String> l = new java.util.ArrayList<>();
                                v.getAsJsonArray().forEach(x -> l.add(x.getAsString()));
                                out.put(id, l);
                            } else out.put(id, List.of(v.getAsString()));
                        }
                    } catch (Exception ex) {
                        GroidCinematics.LOG.warn("Bad lore tooltip file in {}", res.sourcePackId(), ex);
                    }
                }
                return out;
            }

            @Override
            protected void apply(Map<ResourceLocation, List<String>> m, ResourceManager rm, ProfilerFiller p) {
                lines = m;
                Map<String, List<String>> g = new HashMap<>();
                try (var in = new InputStreamReader(rm.open(GroidCinematics.id("lore/gems.json")), StandardCharsets.UTF_8)) {
                    for (var en : JsonParser.parseReader(in).getAsJsonObject().entrySet()) {
                        if (en.getKey().startsWith("_")) continue;
                        List<String> l = new java.util.ArrayList<>();
                        en.getValue().getAsJsonArray().forEach(x -> l.add(x.getAsString()));
                        g.put(en.getKey(), l);
                    }
                } catch (Exception ex) {
                    GroidCinematics.LOG.warn("Could not load gem lore", ex);
                }
                gems = g;
            }
        });
    }

    public static void onTooltip(ItemTooltipEvent e) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(e.getItemStack().getItem());
        if (id != null && id.getNamespace().equals("apotheosis") && id.getPath().equals("gem")) {
            gem(e);
            return;
        }
        List<String> l = id == null ? null : lines.get(id);
        if (l == null) return;
        for (String s : l) e.getToolTip().add(Component.literal(s).withStyle(STYLE));
    }

    /** Some gems, not all: a line about where the stone came from. Which gems and which line come from the stack's own ids. */
    private static void gem(ItemTooltipEvent e) {
        var tag = e.getItemStack().getTag();
        if (tag == null) return;
        List<String> l = gems.get(tag.getString("gem"));
        if (l == null || l.isEmpty()) return;
        int h = (tag.contains("uuids") ? tag.get("uuids").toString() : tag.getString("gem")).hashCode() & 0x7fffffff;
        if (h % 100 >= GEM_CHANCE) return;
        e.getToolTip().add(Component.literal(l.get((h / 100) % l.size())).withStyle(STYLE));
    }
}
