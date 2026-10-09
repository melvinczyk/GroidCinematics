package com.groid.cinematics.client;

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
            }
        });
    }

    public static void onTooltip(ItemTooltipEvent e) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(e.getItemStack().getItem());
        List<String> l = id == null ? null : lines.get(id);
        if (l == null) return;
        for (String s : l) e.getToolTip().add(Component.literal(s).withStyle(STYLE));
    }
}
