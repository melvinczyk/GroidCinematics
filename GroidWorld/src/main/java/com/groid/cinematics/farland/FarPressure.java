package com.groid.cinematics.farland;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.DoubleUnaryOperator;

/**
 * Far Pressure (docs/proposals/FAR_PRESSURE.md section 2): past the Overworld's square border the player's own stats are capped. Gear is never touched: the cap is a
 * transient MULTIPLY_TOTAL modifier on the player's attributes, recomputed twice a second so it follows what they wear, eased in over {@code farRampBlocks} before the
 * border and gone the moment they step back out. Two kinds (config/groidcinematics-far.json): hard ceilings on the stats that let a player stand still and win, and
 * soft curves on damage and armor so better gear still counts for more. The client draws the border and the warp from {@link CineNetwork.FarBorder}.
 */
public final class FarPressure {
    private static final UUID HARD = UUID.fromString("9a4e7c12-5b63-4d08-b1f7-2c8d03e6a954");
    private static final UUID SOFT = UUID.fromString("c1d86f3b-7e24-4a95-8b0c-e5a2194d7f60");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    record Soft(double knee, double span) {}
    record Rules(Map<ResourceLocation, Double> hard, Map<ResourceLocation, Soft> soft) {}

    private static Rules rules = defaults();
    private static long stamp = Long.MIN_VALUE;
    private static long checked;
    private static final Map<UUID, Integer> SENT = new HashMap<>();
    private static final Set<UUID> INSIDE = new HashSet<>();

    private FarPressure() {}

    // ---- the file ----

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("groidcinematics-far.json");
    }

    private static Rules defaults() {
        Map<ResourceLocation, Double> h = new LinkedHashMap<>();
        h.put(new ResourceLocation("attributeslib", "crit_chance"), 0.6);
        h.put(new ResourceLocation("attributeslib", "crit_damage"), 2.5);
        h.put(new ResourceLocation("attributeslib", "life_steal"), 0.1);
        h.put(new ResourceLocation("attributeslib", "healing_received"), 1.5);
        h.put(new ResourceLocation("attributeslib", "overheal"), 0.0);
        h.put(new ResourceLocation("attributeslib", "ghost_health"), 0.0);
        h.put(new ResourceLocation("attributeslib", "current_hp_damage"), 0.0);
        h.put(new ResourceLocation("attributeslib", "armor_pierce"), 15.0);
        h.put(new ResourceLocation("attributeslib", "armor_shred"), 0.3);
        h.put(new ResourceLocation("attributeslib", "prot_pierce"), 15.0);
        h.put(new ResourceLocation("attributeslib", "prot_shred"), 0.3);
        h.put(new ResourceLocation("attributeslib", "dodge_chance"), 0.3);
        h.put(new ResourceLocation("attributeslib", "fire_damage"), 6.0);
        h.put(new ResourceLocation("attributeslib", "cold_damage"), 6.0);
        h.put(new ResourceLocation("minecraft", "generic.attack_speed"), 3.5);
        Map<ResourceLocation, Soft> s = new LinkedHashMap<>();
        s.put(new ResourceLocation("minecraft", "generic.attack_damage"), new Soft(400, 400));
        s.put(new ResourceLocation("minecraft", "generic.armor"), new Soft(400, 300));
        return new Rules(h, s);
    }

    /** The rules, read from the file (written with the defaults the first time); re-read when the file changes, checked every few seconds. */
    private static Rules rules() {
        long now = System.currentTimeMillis();
        if (Math.abs(now - checked) < 5000 && stamp != Long.MIN_VALUE) return rules;
        checked = now;
        Path f = file();
        try {
            if (!Files.exists(f)) {
                rules = defaults();
                save(f, rules);
                stamp = Files.getLastModifiedTime(f).toMillis();
                return rules;
            }
            long m = Files.getLastModifiedTime(f).toMillis();
            if (m == stamp) return rules;
            JsonObject root = GSON.fromJson(Files.readString(f), JsonObject.class);
            Map<ResourceLocation, Double> hard = new LinkedHashMap<>();
            if (root.has("hard_ceiling")) for (var e : root.getAsJsonObject("hard_ceiling").entrySet()) {
                ResourceLocation id = ResourceLocation.tryParse(e.getKey());
                if (id != null) hard.put(id, e.getValue().getAsDouble());
            }
            Map<ResourceLocation, Soft> soft = new LinkedHashMap<>();
            if (root.has("soft_curve")) for (var e : root.getAsJsonObject("soft_curve").entrySet()) {
                ResourceLocation id = ResourceLocation.tryParse(e.getKey());
                if (id == null || !e.getValue().isJsonObject()) continue;
                JsonObject o = e.getValue().getAsJsonObject();
                soft.put(id, new Soft(o.get("knee").getAsDouble(), o.get("span").getAsDouble()));
            }
            rules = new Rules(hard, soft);
            stamp = m;
            GroidCinematics.LOG.info("[far] rules read: {} hard ceilings, {} soft curves", hard.size(), soft.size());
        } catch (Exception e) {
            stamp = Long.MAX_VALUE - 1;                                                             // do not retry (and spam) until the file changes again
            try { stamp = Files.getLastModifiedTime(f).toMillis(); } catch (Exception ignored) {}
            GroidCinematics.LOG.warn("[far] {} could not be read ({}): the far rules stay as they were", f.getFileName(), e.toString());
        }
        return rules;
    }

    private static void save(Path f, Rules r) {
        JsonObject root = new JsonObject();
        root.addProperty("_help", "The far lands' stat cap (docs/proposals/FAR_PRESSURE.md), re-read when this file changes. hard_ceiling: attribute id -> the most a player past the border has of it "
                + "(0 takes it all; leave an attribute out to leave it alone). soft_curve: attribute id -> {knee, span}: untouched up to knee, then each point counts for less, never past knee + span. "
                + "The cap fades in over farRampBlocks (groidcinematics-common.toml) before the border. Gear is never changed: only the effective value.");
        JsonObject h = new JsonObject();
        r.hard().forEach((k, v) -> h.addProperty(k.toString(), v));
        root.add("hard_ceiling", h);
        JsonObject s = new JsonObject();
        r.soft().forEach((k, v) -> {
            JsonObject o = new JsonObject();
            o.addProperty("knee", v.knee());
            o.addProperty("span", v.span());
            s.add(k.toString(), o);
        });
        root.add("soft_curve", s);
        try {
            Files.writeString(f, GSON.toJson(root));
        } catch (Exception e) {
            GroidCinematics.LOG.warn("[far] {} could not be written ({})", f.getFileName(), e.toString());
        }
    }

    // ---- the zone ----

    /** The border's distance in this level, or 0 when it has none (only the Overworld, and only while the setting is on). */
    public static int borderFor(Level level) {
        return CineConfig.FAR_BORDER.get() && level.dimension().equals(Level.OVERWORLD) ? CineConfig.FAR_BORDER_OVERWORLD.get() : 0;
    }

    /** Past the border, in a level that has one. */
    public static boolean inside(ServerPlayer p) {
        int d = borderFor(p.level());
        return d > 0 && FarMath.depth(p.getX(), p.getZ(), d) >= 0;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 10 != 3) return;
        int border = borderFor(p.level());
        int ramp = CineConfig.FAR_RAMP.get();
        int sent = border == 0 ? 0 : border * 31 + ramp;                                           // changes when either does
        if (!Integer.valueOf(sent).equals(SENT.put(p.getUUID(), sent)))
            CineNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new CineNetwork.FarBorder(border, ramp));
        double depth = border == 0 ? -1e9 : FarMath.depth(p.getX(), p.getZ(), border);
        double t = border == 0 ? 0 : FarMath.strength(depth, ramp);
        apply(p, t, rules());
        boolean in = t >= 1;
        if (in != INSIDE.contains(p.getUUID())) {
            if (in) {
                INSIDE.add(p.getUUID());
                p.displayClientMessage(Component.literal("§5The far lands bind your strength."), true);
            } else {
                INSIDE.remove(p.getUUID());
                p.displayClientMessage(Component.literal("§7Your strength returns."), true);
            }
        }
    }

    @SubscribeEvent
    public static void left(PlayerEvent.PlayerLoggedOutEvent e) {
        SENT.remove(e.getEntity().getUUID());
        INSIDE.remove(e.getEntity().getUUID());
    }

    private static void apply(ServerPlayer p, double t, Rules r) {
        for (var e : r.hard().entrySet()) scale(p, e.getKey(), HARD, t, v -> FarMath.hard(v, e.getValue(), t));
        for (var e : r.soft().entrySet()) scale(p, e.getKey(), SOFT, t, v -> FarMath.softEased(v, e.getValue().knee(), e.getValue().span(), t));
    }

    private static void scale(ServerPlayer p, ResourceLocation id, UUID mod, double t, DoubleUnaryOperator target) {
        Attribute a = ForgeRegistries.ATTRIBUTES.getValue(id);
        AttributeInstance in = a == null || !p.getAttributes().hasAttribute(a) ? null : p.getAttribute(a);
        if (in == null) return;
        boolean had = in.getModifier(mod) != null;
        if (t <= 0 && !had) return;
        if (had) in.removeModifier(mod);
        if (t <= 0) return;
        double v = in.getValue(), amount = FarMath.scale(v, target.applyAsDouble(v));
        if (amount != 0) in.addTransientModifier(new AttributeModifier(mod, "far lands", amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }
}
