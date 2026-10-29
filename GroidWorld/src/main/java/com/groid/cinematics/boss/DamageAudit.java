package com.groid.cinematics.boss;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Dev only ({@code ./gradlew runServer -Pdamageaudit}): spawns every boss we touched with the pack's attribute makers loaded (Auto Leveling,
 * AttributeSetter, Apothic Attributes, the datapacks in the world's datapacks folder), and checks that
 * <ol>
 * <li>its live ATTACK_DAMAGE is what the datapack and Auto Leveling say it should be, and</li>
 * <li>its moves' damage follows that attribute: a blow of ours at multiplier 1 measured on a clean target, or the number our code gives, against the
 * live attack; numbers written in the code that never read the attribute are listed as hardcoded.</li>
 * </ol>
 * Writes {@code run/damage_audit.txt} and the log ({@code [audit]}), then stops the server.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID)
public final class DamageAudit {
    private static final String[] BOSSES = {"alexscaves:luxtructosaurus", "alexscaves:tremorzilla", "benstitans:dagonzilla", "benstitans:dagonzilla_evolved",
            "block_factorys_bosses:underworld_knight", "netherman:azazel", "netherman:azazel_human", "ydtwo:twisted_warden", "eeeabsmobs:realm_warden",
            "eeeabsmobs:nameless_guardian", "groidcinematics:hierophant", "groidcinematics:paimon", "roaring:roaring_knight",
            "legendary_monsters:annihilation_pursuer", "groidcinematics:annihilation_alpha", "minecraft:ender_dragon", "hadean_breathe:hadean_enforcer"};
    /** Numbers our code writes down for a boss that never read its attack damage (see the compat folders): what each is. */
    private static final Map<String, Map<String, Double>> HARDCODED = new LinkedHashMap<>();

    static {
        HARDCODED.put("alexscaves:tremorzilla", map("stomp ring (TremorAttacks, x power 1-1.6)", 24, "ring (x power)", 16, "roar wave (TremorBoss)", 20, "ultra roar wave", 30, "beam (TremorAttacks)", 100, "swim bite", 24));
        HARDCODED.put("benstitans:dagonzilla", map("pillar (DagonAttacks)", 20, "pillar ring", 22));
        HARDCODED.put("benstitans:dagonzilla_evolved", map("pillar (DagonAttacks)", 20, "pillar ring", 22));
        HARDCODED.put("groidcinematics:paimon", map("Royal Cleave chain", 12.5, "Crown Breaker", 12, "Facet Cut", 9, "Shardfall", 10, "Starfall Chain", 13, "Heavenbreaker impact", 10,
                "Crimson Horizon eruption", 12.5, "Apotheosis Nova burst", 16, "Imperial Halo spear", 10.5, "Black Sun spirit", 18, "Crimson Horizon Max final explosion", 34, "Severing Steps", 10));
        HARDCODED.put("roaring:roaring_knight", map("knight blow (KaizoCombat)", 12));
        HARDCODED.put("minecraft:ender_dragon", map("every move: its number x dragon_damage config", 1));
    }

    private static Map<String, Double> map(Object... kv) {
        Map<String, Double> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], ((Number) kv[i + 1]).doubleValue());
        return m;
    }

    private static int wait = -1;

    /** The pack's datapacks (-Dgroid.audit.packs=a.zip;b.zip, default the three that set attributes), loaded as required packs into the audit world. */
    @Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Packs {
        @SubscribeEvent
        public static void onFinders(net.minecraftforge.event.AddPackFindersEvent event) {
            if (System.getProperty("groid.damageaudit") == null || event.getPackType() != net.minecraft.server.packs.PackType.SERVER_DATA) return;
            for (String f : packPath().split(";")) {
                java.io.File file = new java.io.File(f);
                String id = "audit/" + file.getName();
                var pack = net.minecraft.server.packs.repository.Pack.readMetaAndCreate(id, net.minecraft.network.chat.Component.literal(file.getName()), true,
                        s -> new net.minecraft.server.packs.FilePackResources(s, file, false), net.minecraft.server.packs.PackType.SERVER_DATA,
                        net.minecraft.server.packs.repository.Pack.Position.TOP, net.minecraft.server.packs.repository.PackSource.WORLD);
                if (pack != null) event.addRepositorySource(c -> c.accept(pack));
            }
        }
    }

    private DamageAudit() {}

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        GroidCinematics.LOG.info("[audit] server started, audit {}", System.getProperty("groid.damageaudit") != null ? "on" : "off");
        if (System.getProperty("groid.damageaudit") != null) wait = 100;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || wait < 0 || --wait >= 0) return;
        MinecraftServer server = event.getServer();
        try {
            run(server);
        } catch (Throwable t) {
            GroidCinematics.LOG.error("[audit] failed", t);
        }
        server.halt(false);
        if (!server.isDedicatedServer()) {
            try {
                Class<?> mc = Class.forName("net.minecraft.client.Minecraft");
                mc.getMethod("stop").invoke(mc.getMethod("getInstance").invoke(null));
            } catch (Throwable t) {
                GroidCinematics.LOG.warn("[audit] client left running: {}", t.toString());
            }
        }
    }

    private static void run(MinecraftServer server) throws Exception {
        server.setDifficulty(Difficulty.NORMAL, true);
        ServerLevel level = server.overworld();
        Vec3 base = Vec3.atBottomCenterOf(level.getSharedSpawnPos());
        List<String> out = new ArrayList<>();
        out.add("Damage audit: live attack damage against the datapack and Auto Leveling, and what our moves do with it.");
        out.add("Difficulty normal; target is a cow with 10,000,000 health. Datapack: " + packPath());
        out.add("");
        Map<String, JsonObject> pack = readPack();
        Mob cow = (Mob) EntityType.COW.create(level);
        cow.setNoAi(true);
        cow.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1e7);
        cow.setHealth(1e7F);
        cow.moveTo(base.x + 3, base.y, base.z + 3);
        level.addFreshEntity(cow);
        int n = 0;
        for (String id : BOSSES) {
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(id));
            if (type == null || !ForgeRegistries.ENTITY_TYPES.containsKey(new ResourceLocation(id))) {
                out.add("== " + id + ": not in this game (mod absent or id different)");
                out.add("");
                continue;
            }
            Vec3 at = base.add(60 + 12 * n++, 0, 0);
            SummonQuiet.mark(level, at);
            var e = type.create(level);
            if (!(e instanceof LivingEntity boss)) {
                out.add("== " + id + ": not a living entity");
                continue;
            }
            if (boss instanceof Mob mob) mob.setNoAi(true);
            boss.setInvulnerable(true);
            boss.moveTo(at.x, base.y + 1, at.z);
            level.getChunkAt(boss.blockPosition());
            level.addFreshEntity(boss);
            for (int i = 0; i < 40; i++) server.tickServer(() -> true);          // let its joins, scenes run out and its constructors settle
            try {
                audit(level, id, boss, cow, pack.get(id), out);
            } catch (Throwable t) {
                Throwable c = t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null ? t.getCause() : t;
                out.add("   (a probe failed: " + c + ")");
            }
            try {
                fight(server, level, id, boss, base.add(60 + 12 * (n - 1), 0, 0), out);
            } catch (Throwable t) {
                out.add("   (live fight failed: " + t + ")");
                GroidCinematics.LOG.error("[audit] live fight {}", id, t);
            }
            boss.discard();
            out.add("");
        }
        Path file = Path.of("damage_audit.txt");
        Files.write(file, out);
        out.forEach(l -> GroidCinematics.LOG.info("[audit] {}", l));
        GroidCinematics.LOG.info("[audit] written to {}", file.toAbsolutePath());
    }

    private static void audit(ServerLevel level, String id, LivingEntity boss, Mob cow, JsonObject entry, List<String> out) throws Exception {
        AttributeInstance atk = boss.getAttribute(Attributes.ATTACK_DAMAGE);
        double live = atk == null ? Double.NaN : atk.getValue();
        int lvl = levelOf(boss);
        double exp = expected(boss, entry, lvl);
        String verdict = Double.isNaN(live) || Double.isNaN(exp) ? "NO DATA" : Math.abs(live - exp) <= Math.max(0.01, exp * 0.01) ? "MATCH" : "MISMATCH";
        out.add("== " + id + "  level " + lvl);
        out.add(String.format("   attack damage: live %.2f, datapack + Auto Leveling say %.2f  [%s]%s", live, exp, verdict,
                entry == null ? "  (the datapack has no entry for it)" : ""));
        out.add(String.format("   health %.0f  armor %.1f  toughness %.1f  %s", boss.getMaxHealth(), boss.getAttributeValue(Attributes.ARMOR),
                boss.getAttributeValue(Attributes.ARMOR_TOUGHNESS), shred(boss)));
        Map<String, Double> fixed = HARDCODED.get(id);
        if (fixed != null) {
            for (var e : fixed.entrySet()) out.add(String.format("   %-48s %8.2f   = %.3f x attack   [HARDCODED: never reads the attribute]", e.getKey(), e.getValue(), e.getValue() / live));
        }
        switch (id) {
            case "alexscaves:luxtructosaurus" -> {
                String c = "com.groid.cinematics.compat.alexscaves.lux.LuxFight";
                measure(out, "Lux blow x1 (LuxFight.hurt)", live, boss, cow, c, "hurt", level, boss, cow, 1F);
                measure(out, "Lux magma hit x1 (LuxFight.magmaHurt)", live, boss, cow, c, "magmaHurt", level, boss, cow, 1F);
            }
            case "ydtwo:twisted_warden" -> measure(out, "Twisted blow x1 (TwistedFight.strike)", live, boss, cow, "com.groid.cinematics.compat.ydtwo.twisted.TwistedFight", "strike", boss, cow, 1F);
            case "eeeabsmobs:realm_warden" -> measure(out, "Realm blow x1 (RealmFight.strike)", live, boss, cow, "com.groid.cinematics.compat.eeeab.realm.RealmFight", "strike", boss, cow, 1F, false);
            case "eeeabsmobs:nameless_guardian" -> measure(out, "Nameless blow x1 (NamelessFight.strike; adds a share of the target's health)", live, boss, cow,
                    "com.groid.cinematics.compat.eeeab.nameless.NamelessFight", "strike", boss, cow, 1F, false);
            case "groidcinematics:hierophant" -> value(out, "Hierophant blow x1 (Hierophant.dmg)", live, call(boss, "dmg", 1.0));
            case "netherman:azazel", "netherman:azazel_human" -> {
                for (int p = 0; p <= 2; p++) {
                    Object v = callStatic("com.groid.cinematics.compat.azazel.AzazelFight", "damage", boss, p);
                    value(out, "Azazel damage phase " + p + " (expect attack x " + String.format("%.2f", 0.45 + 0.15 * p) + ")", live * (0.45 + 0.15 * p), v);
                }
            }
            case "block_factorys_bosses:underworld_knight" -> value(out, "Helvar damage (HelvarAttacks.damage(0); BASE 9)", live, callStatic("com.groid.cinematics.compat.bfb.helvar.HelvarAttacks", "damage", 0));
            case "legendary_monsters:annihilation_pursuer", "groidcinematics:annihilation_alpha" ->
                    value(out, "Alpha slash (Pursuers.slash(): 18 x the mod's config)", live, callStatic("com.groid.cinematics.compat.legendary.obliterator.hunt.Pursuers", "slash"));
            default -> {
                if (fixed == null) out.add("   (its moves are the mod's own: they read the attribute themselves)");
            }
        }
    }

    // ------------------------------------------------------------------ the live fight

    private static final int FIGHT_TICKS = 700;
    private static LivingEntity watched;
    private static final Map<String, double[]> HITS = new LinkedHashMap<>();       // key -> {max amount before armor, count}

    /** Every blow the watched boss lands, as it stands before armor and Resistance (after every other mod has had its say). */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void onHurt(net.minecraftforge.event.entity.living.LivingHurtEvent e) {
        if (watched == null) return;
        var src = e.getSource();
        var by = src.getEntity();
        var direct = src.getDirectEntity();
        if (by != watched && direct != watched) return;
        String via = direct == null ? "-" : direct == watched ? "self" : String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(direct.getType()));
        String key = src.typeHolder().unwrapKey().map(k -> k.location().toString()).orElse("?") + " via " + via;
        HITS.merge(key, new double[]{e.getAmount(), 1}, (a, b) -> new double[]{Math.max(a[0], b[0]), a[1] + 1});
    }

    /** The boss fights the real player twice, with its attack damage as the pack set it and then doubled; each kind of blow's biggest hit is compared. */
    private static void fight(MinecraftServer server, ServerLevel level, String id, LivingEntity boss1, Vec3 at, List<String> out) throws Exception {
        var players = server.getPlayerList().getPlayers();
        if (players.isEmpty() || !(boss1 instanceof Mob)) {
            out.add("   LIVE: no player or not a mob, not fought");
            return;
        }
        var player = players.get(0);
        boss1.discard();
        Map<String, double[]>[] pass = new Map[2];
        double[] live = new double[2];
        for (int run = 0; run < 2; run++) {
            LivingEntity boss = (LivingEntity) ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(id)).create(level);
            boss.moveTo(at.x, level.getSharedSpawnPos().getY() + 1, at.z);
            if (boss instanceof Mob m) m.setNoAi(false);
            boss.setInvulnerable(true);
            SummonQuiet.mark(level, at);
            level.getChunkAt(boss.blockPosition());
            level.addFreshEntity(boss);
            for (int i = 0; i < 40; i++) server.tickServer(() -> true);
            AttributeInstance atk = boss.getAttribute(Attributes.ATTACK_DAMAGE);
            if (run == 1 && atk != null) atk.setBaseValue(atk.getBaseValue() * 2);
            live[run] = atk == null ? Double.NaN : atk.getValue();
            player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1e6);
            HITS.clear();
            watched = boss;
            for (int t = 0; t < FIGHT_TICKS; t++) {
                if (t % 10 == 0) {
                    player.teleportTo(level, boss.getX() + 6, boss.getY(), boss.getZ(), java.util.Set.of(), 90F, 0F);
                    if (boss instanceof Mob m) m.setTarget(player);
                }
                if (t == FIGHT_TICKS / 3 || t == 2 * FIGHT_TICKS / 3) boss.setHealth(boss.getMaxHealth() * (t < FIGHT_TICKS / 2 ? 0.6F : 0.25F));
                player.setHealth(1e6F);
                player.getFoodData().setFoodLevel(20);
                server.tickServer(() -> true);
            }
            watched = null;
            pass[run] = new LinkedHashMap<>(HITS);
            boss.discard();
            for (int i = 0; i < 20; i++) server.tickServer(() -> true);
        }
        double scale = live[1] / live[0];
        out.add(String.format("   LIVE fight (%d ticks, boss attack %.2f then %.2f = x%.2f; biggest blow of each kind before armor):", FIGHT_TICKS, live[0], live[1], scale));
        var keys = new java.util.TreeSet<String>();
        keys.addAll(pass[0].keySet());
        keys.addAll(pass[1].keySet());
        if (keys.isEmpty()) out.add("      (it landed no blows: out of reach, or its moves need a script of ours)");
        for (String k : keys) {
            double[] a = pass[0].get(k), b = pass[1].get(k);
            String v;
            double r = a != null && b != null ? b[0] / a[0] : Double.NaN;
            if (a == null || b == null) v = "SEEN IN ONE PASS ONLY";
            else if (Math.abs(r - scale) <= 0.12 * scale) v = "SCALES with attack";
            else if (Math.abs(r - 1) <= 0.05) v = "HARDCODED (did not move)";
            else v = "PARTIAL";
            out.add(String.format("      %-58s %8.2f -> %8.2f  (x%s, %d/%d hits, %.2f x attack)  [%s]", k, a == null ? 0 : a[0], b == null ? 0 : b[0],
                    Double.isNaN(r) ? "?" : String.format("%.2f", r), a == null ? 0 : (int) a[1], b == null ? 0 : (int) b[1], (a != null ? a[0] : b[0]) / (a != null ? live[0] : live[1]), v));
        }
    }

    // ------------------------------------------------------------------ what the attribute should be

    private static double expected(LivingEntity boss, JsonObject entry, int level) {
        if (entry == null) return Double.NaN;
        @SuppressWarnings("unchecked")
        var supplier = DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) boss.getType());
        double base = supplier != null && supplier.hasAttribute(Attributes.ATTACK_DAMAGE) ? supplier.getBaseValue(Attributes.ATTACK_DAMAGE) : 0;
        double add = 0, mb = 0, mt = 1;
        for (JsonElement el : entry.getAsJsonArray("attack")) {
            JsonObject o = el.getAsJsonObject();
            double v = o.get("value").getAsDouble();
            switch (o.get("operation").getAsString()) {
                case "base" -> base = v;
                case "addition" -> add += v;
                case "multiply_base" -> mb += v;
                case "multiply_total" -> mt *= 1 + v;
                default -> { }
            }
        }
        double bonus = levelBonus();
        return (base + add) * (1 + mb) * mt * (1 + bonus * level);
    }

    /** Auto Leveling's attack damage bonus per level, from its own config. */
    private static double levelBonus() {
        try {
            Class<?> cfg = Class.forName("daripher.autoleveling.config.Config");
            Map<?, ?> m = (Map<?, ?>) cfg.getMethod("getAttributeBonuses").invoke(null);
            for (var e : m.entrySet()) {
                Object k = e.getKey();
                String key = k instanceof Attribute a ? String.valueOf(ForgeRegistries.ATTRIBUTES.getKey(a)) : String.valueOf(k);
                if (key.contains("attack_damage")) return ((Number) e.getValue()).doubleValue();
            }
        } catch (Throwable t) {
            GroidCinematics.LOG.warn("[audit] Auto Leveling's bonuses unreadable: {}", t.toString());
        }
        return 0;
    }

    private static int levelOf(LivingEntity boss) {
        try {
            return (Integer) Class.forName("daripher.autoleveling.event.MobsLevelingEvents").getMethod("getLevel", LivingEntity.class).invoke(null, boss);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static String shred(LivingEntity boss) {
        StringBuilder sb = new StringBuilder();
        for (String a : new String[]{"armor_shred", "armor_pierce", "prot_shred", "prot_pierce"}) {
            Attribute at = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("attributeslib", a));
            if (at != null && boss.getAttribute(at) != null) sb.append(a).append(' ').append(String.format("%.2f  ", boss.getAttributeValue(at)));
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ the datapack

    private static String packPath() {
        return System.getProperty("groid.audit.packs", System.getProperty("user.home") + "/Documents/curseforge/minecraft/Instances/Groid Pack OG/global_packs/required_data/Boss Base Armor.zip;"
                + System.getProperty("user.home") + "/Documents/curseforge/minecraft/Instances/Groid Pack OG/global_packs/required_data/Nether Attributes.zip");
    }

    /** entity id -> {"attack": [the datapack's operations on attack damage]} */
    private static Map<String, JsonObject> readPack() throws Exception {
        Map<String, JsonObject> out = new LinkedHashMap<>();
        for (String path : packPath().split(";")) try (ZipFile zip = new ZipFile(path)) {
            var en = zip.entries();
            while (en.hasMoreElements()) {
                ZipEntry z = en.nextElement();
                if (!z.getName().contains("attributesetter/entity/") || !z.getName().endsWith(".json")) continue;
                try (InputStream in = zip.getInputStream(z)) {
                    JsonObject root = JsonParser.parseReader(new java.io.InputStreamReader(in)).getAsJsonObject();
                    for (var e : root.entrySet()) {
                        JsonArray attack = new JsonArray();
                        for (JsonElement el : e.getValue().getAsJsonArray()) if (el.getAsJsonObject().get("attribute").getAsString().endsWith("attack_damage")) attack.add(el);
                        JsonObject o = new JsonObject();
                        o.add("attack", attack);
                        out.put(e.getKey(), o);
                    }
                }
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ probes

    private static void measure(List<String> out, String what, double live, LivingEntity boss, Mob cow, String cls, String method, Object... args) throws Exception {
        float before = cow.getHealth();
        cow.invulnerableTime = 0;
        invoke(Class.forName(cls), null, method, args);
        float loss = before - cow.getHealth();
        cow.setHealth(before);
        verdict(out, what, live, loss);
    }

    private static void value(List<String> out, String what, double expect, Object got) {
        verdict(out, what, expect, got instanceof Number n ? n.doubleValue() : Double.NaN);
    }

    private static void verdict(List<String> out, String what, double expect, double got) {
        String v = Double.isNaN(got) ? "NO DATA" : Math.abs(got - expect) <= Math.max(0.01, expect * 0.01) ? "MATCH" : got > expect ? "ABOVE" : "BELOW";
        out.add(String.format("   %-60s %9.2f  expected %9.2f  [%s]", what, got, expect, v));
    }

    private static Object call(Object target, String method, Object... args) throws Exception {
        return invoke(target.getClass(), target, method, args);
    }

    private static Object callStatic(String cls, String method, Object... args) throws Exception {
        return invoke(Class.forName(cls), null, method, args);
    }

    private static Object invoke(Class<?> c, Object target, String name, Object[] args) throws Exception {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            for (Method m : k.getDeclaredMethods()) {
                if (!m.getName().equals(name) || m.getParameterCount() != args.length) continue;
                m.setAccessible(true);
                try {
                    return m.invoke(target, args);
                } catch (IllegalArgumentException wrong) {
                    // another overload: next
                }
            }
        }
        throw new NoSuchMethodException(c.getName() + "." + name);
    }
}
