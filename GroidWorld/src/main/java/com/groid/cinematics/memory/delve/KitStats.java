package com.groid.cinematics.memory.delve;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

/** Dev: the real attributes of every item the classes name (kit, evolutions, weapon paths, curios), written as JSON for tools/audit_kits.py. Run in a client that has the pack's mods. */
public final class KitStats {
    private KitStats() {}

    public static String dump(MinecraftServer server) {
        Set<String> ids = new LinkedHashSet<>();
        for (Classes.Cls c : Classes.all()) {
            ids.addAll(c.armour().values());
            for (String i : c.items()) ids.add(i.split("\\*")[0]);
            ids.addAll(c.curios());
            ids.addAll(c.evolve());
            for (Classes.Branch b : c.alts()) ids.addAll(b.evolve());
        }
        JsonArray out = new JsonArray();
        int missing = 0;
        for (String id : ids) {
            ResourceLocation rl = ResourceLocation.tryParse(id);
            if (rl == null || !ForgeRegistries.ITEMS.containsKey(rl)) {
                missing++;
                JsonObject o = new JsonObject();
                o.addProperty("id", id);
                o.addProperty("missing", true);
                out.add(o);
                continue;
            }
            Item item = ForgeRegistries.ITEMS.getValue(rl);
            ItemStack s = new ItemStack(item);
            JsonObject o = new JsonObject();
            o.addProperty("id", id);
            o.addProperty("name", s.getHoverName().getString());
            o.addProperty("maxDamage", s.getMaxDamage());
            EquipmentSlot slot = item instanceof ArmorItem a ? a.getEquipmentSlot() : EquipmentSlot.MAINHAND;
            o.addProperty("slot", slot.getName());
            JsonObject at = new JsonObject();
            s.getAttributeModifiers(slot).forEach((attr, m) -> {
                var key = ForgeRegistries.ATTRIBUTES.getKey(attr);
                if (key != null) at.addProperty(key + "|" + m.getOperation().name(), at.has(key + "|" + m.getOperation().name()) ? at.get(key + "|" + m.getOperation().name()).getAsDouble() + m.getAmount() : m.getAmount());
            });
            o.add("attributes", at);
            o.addProperty("damageShown", 1.0 + (at.has(ForgeRegistries.ATTRIBUTES.getKey(Attributes.ATTACK_DAMAGE) + "|ADDITION") ? at.get(ForgeRegistries.ATTRIBUTES.getKey(Attributes.ATTACK_DAMAGE) + "|ADDITION").getAsDouble() : 0));
            o.addProperty("speedShown", 4.0 + (at.has(ForgeRegistries.ATTRIBUTES.getKey(Attributes.ATTACK_SPEED) + "|ADDITION") ? at.get(ForgeRegistries.ATTRIBUTES.getKey(Attributes.ATTACK_SPEED) + "|ADDITION").getAsDouble() : 0));
            o.addProperty("bow", item instanceof net.minecraft.world.item.ProjectileWeaponItem);
            out.add(o);
        }
        try {
            Path f = server.getServerDirectory().toPath().resolve("kit_stats.json");
            Files.writeString(f, new com.google.gson.GsonBuilder().setPrettyPrinting().create().toJson(out), StandardCharsets.UTF_8);
            return ids.size() + " items (" + missing + " not installed) to " + f;
        } catch (Exception e) {
            return "cannot write: " + e;
        }
    }
}
