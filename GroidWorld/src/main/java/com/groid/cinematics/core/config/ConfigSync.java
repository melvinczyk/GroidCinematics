package com.groid.cinematics.core.config;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.gear.armor.power.MoveDamage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * The server's settings as an operator sees them in {@code /groid config}: every value of {@link CineConfig} (with its section, comment, default and range)
 * and every move's damage ({@link MoveDamage}), sent to the screen, and changed one at a time as the screen asks. A change is written to the config file
 * at once and read by the game the next time it asks (no setting is held anywhere, see {@code CineConfig}), unless it is on {@link #RESTART}.
 */
public final class ConfigSync {
    public static final int BOOL = 0, INT = 1, DOUBLE = 2, STRING = 3, LIST = 4, MOVE = 5;
    /** Settings whose change only takes hold after the world is reloaded or the game restarted (none yet: all are read where they are used). */
    private static final java.util.Set<String> RESTART = java.util.Set.of();
    /** The section a move is listed under. */
    public static final String MOVES = "Move damage";

    /** One setting, in the form the screen draws it. {@code path} is the setting's path (or {@code moves.<key>}); numbers and lists travel as text. */
    public record Entry(String path, String category, String name, int type, String value, String def, String comment, String min, String max, boolean restart) {}

    /** The tabs, in the order they are shown, with what each is for. */
    public static final String[][] TABS = {
            {"Cinematics", "Boss cutscenes and the voices in the fights."},
            {"Helvar's world", "His nights, host, riders, envoys, camps and clones."},
            {"World events", "The Open Hand (the Calling, caravans, Paimon), the Hunt, the titans, the wilds."},
            {"Wisp", "The Wisp companion: visits, voice and brain."},
            {"Memory", "Memory orbs, the Hall and the Delve."},
            {"Armor & weapons", "How hard each armor and weapon move hits."},
            {"Boss fights", "Damage caps, fight reworks, move strength, fight tracking."},
            {"Server", "What its creatures may break, and the log."},
            {"Other", "Anything not placed above."}};

    /**
     * Where each setting is listed: "Tab > Group", then the settings' names. Placed by what a setting does, not by the mod or boss it came from.
     * Every switch is listed; of the numbers, only the ones an operator reaches for (how often, how long between, how hard). The rest (multipliers,
     * seconds, ranges, lists) are tuning: they stay in the config file and are not shown ({@link #shown}).
     */
    private static final String[][] PLACES = {
            {"Cinematics > All cutscenes", "scenes.enabled", "range", "barks"},
            {"Cinematics > Boss cutscenes", "ignis", "monstrosity", "harbinger", "remnant", "roaring", "kaizo", "scylla", "maledictus", "leviathan", "immortal", "realm_warden",
                    "nameless_guardian", "twisted_warden", "luxtructosaurus", "tremorzilla", "obliterator", "paladin", "azazel", "azazel_true", "dragon", "fairkeepers", "hadean",
                    "block_factorys_bosses.helvar"},
            {"Cinematics > Helvar's voice", "helvarFace", "helvarWatches"},
            {"Helvar's world > Nights", "regardRequired", "eye", "eyeChance", "fetching", "fetchingChance", "fetchingCooldownDays", "heralds", "heraldChance", "kingStirs",
                    "kingStirMinutes", "dawnLedger", "ledgerDreams"},
            {"Helvar's world > Host and banners", "helvarHostChance", "hostCooldownMinutes", "helvarBannerChance", "helvarRogueChance", "armySizeMultiplier", "armyHardness",
                    "armyVanishOnBannerFall"},
            {"Helvar's world > Soul riders", "helvarRiderChance", "riderCooldownMinutes", "riderMinHeat", "riderHounds", "paleRider", "paleRiderMinHeat",
                    "paleRiderCooldownMinutes", "paleRiderOmen"},
            {"Helvar's world > Envoys", "envoyCooldownOverworldMinutes", "envoyCooldownNetherMinutes", "sanctumEnvoyCooldownMinutes", "sanctumEnvoyChanceMultiplier"},
            {"Helvar's world > Camps", "helvarCampClaims", "campMax", "helvarClaimOneIn", "helvarClaimFirstDay"},
            {"Helvar's world > Soul clones", "soulClones", "soulCloneStrength"},
            {"World events > The Calling", "calling", "callingChance", "callingMax", "handHardness"},
            {"World events > Caravans and pilgrims", "caravans", "caravanChance", "pilgrims", "pilgrimChance", "dawnBells"},
            {"World events > Paimon and the cult", "openHand.paimon", "paimonStrength", "skyWheel", "holyCult"},
            {"World events > The Hunt", "hunt"},
            {"World events > Titans", "tremorzilla_spawn_chance", "dagonzilla_spawn_chance", "tremorzilla_size", "dagonzilla_size"},
            {"World events > Wilds", "beastRoaming", "beastRoamChance", "nullCracks", "nullCrackChance", "nullCrackCooldownMinutes"},
            {"Wisp > Visits and manner", "wisp", "wispVisitMinutes", "wispSenses", "wispRevenge"},
            {"Wisp > Voice and brain", "wispVoice", "wispVoiceNoiseGate", "wispBrain", "wispLogUnknown"},
            {"Memory > Orbs", "requireAzazelDead", "orbCreativeTab", "orbChestChance", "orbUnquietChance"},
            {"Memory > What an orb opens", "labyrinthChance", "delveChance"},
            {"Armor & weapons > Damage scaling", "powerScaling", "powerReference", "powerMax"},
            {"Boss fights > Damage caps", "damageCaps.enabled"},
            {"Boss fights > Fight reworks", "realm_warden_fight", "nameless_guardian_fight", "twisted_warden_fight", "azazel_hard", "azazel_tithe"},
            {"Boss fights > Fight tracking", "soloHud", "fightResults", "abandonMinutes"},
            {"Server > Griefing", "modMobGriefing"},
            {"Server > Log", "deathTrace"}};

    /** name (or section.name, where a name is used twice) to its place in {@link #PLACES}, and the groups in the order they are written there. */
    private static final java.util.Map<String, String> PLACE = new java.util.HashMap<>();
    private static final List<String> GROUPS = new ArrayList<>();
    private static final java.util.Map<String, Integer> RANK = new java.util.HashMap<>();

    static {
        for (String[] row : PLACES) {
            GROUPS.add(row[0].substring(row[0].indexOf(" > ") + 3));
            for (int i = 1; i < row.length; i++) {
                PLACE.put(row[i], row[0]);
                RANK.put(row[i], RANK.size());
            }
        }
        GROUPS.add("Boss move strength");
    }

    /** A setting's tab and group, or null when it is tuning that the screen does not list. A switch nobody placed yet shows under Other. */
    @javax.annotation.Nullable
    static String[] group(String section, String name, Object def) {
        String at = PLACE.getOrDefault(section + "." + name, PLACE.get(name));
        if (at == null) return def instanceof Boolean ? new String[] {"Other", section.isEmpty() ? "General" : section} : null;
        return at.split(" > ");
    }

    private static int groupRank(Entry e) {
        int i = GROUPS.indexOf(e.category().substring(e.category().indexOf(" > ") + 3));
        return i < 0 ? GROUPS.size() : i;
    }

    private static final String[] SLOT_NAMES = {"Primary move", "Ultimate move", "Third move", "Fourth move"};
    private static final java.util.Map<String, String> ARMOR_NAMES = java.util.Map.ofEntries(java.util.Map.entry("paladin", "Possessed Paladin armor (blue)"),
            java.util.Map.entry("orion", "Orion's armor (red)"), java.util.Map.entry("holy", "Paladin of Justice's armor (gold)"), java.util.Map.entry("harbinger", "Harbinger armor"),
            java.util.Map.entry("roaring", "Roaring Knight armor"), java.util.Map.entry("helvar", "Helvar armor"), java.util.Map.entry("ouros", "Ouros helm"), java.util.Map.entry("boros", "Boros helm"),
            java.util.Map.entry("nameless", "Nameless Guardian armor"), java.util.Map.entry("realm", "Realm Warden armor"), java.util.Map.entry("lux", "Luxtructosaurus armor"),
            java.util.Map.entry("tremor", "Tremorzilla armor (green)"), java.util.Map.entry("tremor_ash", "Tremorzilla armor (charred)"),
            java.util.Map.entry("twisted", "Twisted Warden armor"),
            java.util.Map.entry("sandworm", "Sandworm helm"), java.util.Map.entry("dragon", "Infernal Dragon armor"), java.util.Map.entry("dragon_bone", "Infernal Dragon armor (burnt)"),
            java.util.Map.entry("paimon", "Paimon armor"), java.util.Map.entry("paimon_gem", "Paimon armor (gem dust)"),
            java.util.Map.entry("enforcer", "Hadean Enforcer armor"));
    /** Each boss weapon's name, and its moves by form: right-click, then sneak + right-click. */
    private static final java.util.Map<String, String> WEAPON_NAMES = java.util.Map.of("soul_great_sword", "Soul Great Sword", "knights_sword", "Knight's Sword",
            "knight_sword", "Helvar's sword", "ember", "Ember", "roaring_blade_tool", "Roaring Blade");
    private static final java.util.Map<String, String[]> WEAPON_MOVES = java.util.Map.of(
            "soul_great_sword", new String[] {"Soul Spin", "Soul Leap", "Omen: Double Slash", "Omen: Thrown Daggers"},
            "knights_sword", new String[] {"Double Slash", "Flip Smash"},
            "knight_sword", new String[] {"Steel: Rending Fissure", "Steel: Leaping Ruin", "Souls: Soul Blades", "Souls: Spectral Lance"},
            "ember", new String[] {"Hadean Sweep", "Ember Rupture"},
            "roaring_blade_tool", new String[] {"Dark Slash", "Final Cut"});

    private ConfigSync() {}

    private static String text(Object o) {
        if (o instanceof List<?> l) {
            StringBuilder sb = new StringBuilder();
            for (Object x : l) sb.append(sb.length() == 0 ? "" : ", ").append(x);
            return sb.toString();
        }
        if (o instanceof Double || o instanceof Float) return new java.math.BigDecimal(String.valueOf(o)).stripTrailingZeros().toPlainString().replaceAll("^(-?\\d+)$", "$1.0");
        return String.valueOf(o);
    }

    private static int typeOf(Object def) {
        if (def instanceof Boolean) return BOOL;
        if (def instanceof Integer || def instanceof Long) return INT;
        if (def instanceof Double || def instanceof Float) return DOUBLE;
        if (def instanceof List) return LIST;
        return STRING;
    }

    /** Every setting of {@link CineConfig}, in the order the file lists them. */
    public static List<Entry> settings() {
        List<Entry> out = new ArrayList<>();
        walk(CineConfig.SPEC.getSpec(), CineConfig.SPEC.getValues(), new ArrayList<>(), out);
        return out;
    }

    private static void walk(UnmodifiableConfig spec, UnmodifiableConfig values, List<String> path, List<Entry> out) {
        for (var e : spec.valueMap().entrySet()) {
            List<String> p = new ArrayList<>(path);
            p.add(e.getKey());
            if (e.getValue() instanceof UnmodifiableConfig sub) {
                walk(sub, values, p, out);
                continue;
            }
            if (!(e.getValue() instanceof ForgeConfigSpec.ValueSpec vs) || !(values.get(p) instanceof ForgeConfigSpec.ConfigValue<?> cv)) continue;
            Object def = vs.getDefault();
            String min = "", max = "";
            if (vs.getRange() != null) {
                min = String.valueOf(vs.getRange().getMin());
                max = String.valueOf(vs.getRange().getMax());
            }
            String key = String.join(".", p);
            String comment = vs.getComment() == null ? "" : vs.getComment();
            String[] g = group(path.isEmpty() ? "" : path.get(0), e.getKey(), def);
            if (g == null) continue;
            out.add(new Entry(key, g[0] + " > " + g[1], e.getKey(), typeOf(def), text(cv.get()), text(def),
                    comment.length() > 900 ? comment.substring(0, 897) + "..." : comment, min, max, vs.needsWorldRestart() || RESTART.contains(key)));
        }
    }

    /** Every move of the armors and weapons and what it is set to (-1: as its own numbers), listed by the armor or weapon it belongs to. */
    public static List<Entry> moves() {
        List<Entry> out = new ArrayList<>();
        for (var m : MoveDamage.all().entrySet()) {
            String key = m.getKey();
            String[] part = key.split("\\.");
            String group, name, comment;
            if (part[0].equals("armor")) {
                group = ARMOR_NAMES.getOrDefault(part[1], part[1]);
                int slot = java.util.Arrays.asList(MoveDamage.SLOTS).indexOf(part[2]);
                name = slot >= 0 ? SLOT_NAMES[slot] : part[2];
                comment = "Percent of the wearer's real hit that every blow of this move deals; -1 leaves the move's own written numbers.";
            } else {
                group = "Weapon: " + WEAPON_NAMES.getOrDefault(part[1], part[1].replace('_', ' '));
                int form = Integer.parseInt(part[2]), move = Integer.parseInt(part[3]);
                String[] moves = WEAPON_MOVES.get(part[1]);
                String how = move == 0 ? "right-click" : "sneak + right-click";
                name = moves != null && form * 2 + move < moves.length ? moves[form * 2 + move] + " (" + how + ")" : "Form " + (form + 1) + ", " + how;
                comment = "Percent of the weapon's own hit (its damage with every buff, from the holder's last few swings with it) that every blow of this move deals: "
                        + "125 = a quarter more than a swing. -1 leaves the move's own written numbers.";
            }
            out.add(new Entry("moves." + key, "Armor & weapons > " + group, name, MOVE, String.valueOf(m.getValue()), String.valueOf(MoveDamage.defaultOf(key)),
                    comment, "-1", "1000000", false));
        }
        return out;
    }

    /** The prefix of the damage-cap paths: {@code caps.<entity id>.<field>}, {@code caps.add} (value: an entity id) and {@code caps.remove}. */
    public static final String CAPS = "caps.";
    private static final String[][] CAP_FIELDS = {
            {"enabled", "This boss's caps are on. Off: it takes whatever it is dealt."},
            {"max_per_hit", "The most health ONE blow can take, after armor, Resistance and protection are counted: a 100,000 hit that armor brings down to 2,000 costs a boss capped at 1,000 exactly 1,000. 0 = no limit."},
            {"invulnerability_window", "The invulnerability window: once the boss has lost Max per window health, further blows do nothing until the window has passed (a rolling window, so it works like a damage-per-time counter). Off: only the per-hit cap applies."},
            {"window_ticks", "How long the invulnerability window is, in ticks (20 ticks = 1 second). 20 = the boss can lose at most Max per window in any one second."},
            {"max_per_window", "The most health the boss can lose inside one window, however many blows land. 0 = no limit."}};

    /** Every capped boss and its five settings, listed under Boss fights > Damage caps > the boss. */
    public static List<Entry> caps() {
        List<Entry> out = new ArrayList<>();
        for (var e : com.groid.cinematics.core.caps.CapRules.all().entrySet()) {
            var r = e.getValue();
            String id = e.getKey().toString();
            String cat = "Boss fights > Damage caps > " + (r.name().equals(id) ? id : r.name() + " (" + id + ")");
            Object[] now = {r.enabled(), r.maxPerHit(), r.window(), r.windowTicks(), r.maxPerWindow()};
            Object[] def = {true, com.groid.cinematics.core.caps.CapRules.NEW.maxPerHit(), true, 20, com.groid.cinematics.core.caps.CapRules.NEW.maxPerWindow()};
            int[] type = {BOOL, DOUBLE, BOOL, INT, DOUBLE};
            String[] min = {"", "0", "", "1", "0"}, max = {"", "1000000000", "", "12000", "1000000000"};
            for (int i = 0; i < CAP_FIELDS.length; i++)
                out.add(new Entry(CAPS + id + "." + CAP_FIELDS[i][0], cat, CAP_FIELDS[i][0], type[i], text(now[i]), text(def[i]), CAP_FIELDS[i][1], min[i], max[i], false));
        }
        return out;
    }

    private static Result applyCap(String rest, String value) {
        if (rest.equals("add")) {
            String why = com.groid.cinematics.core.caps.CapRules.add(value);
            return new Result(why == null, why == null ? "Added " + value.trim() + " (1000 per hit, 1000 per second to start; change them below)" : why, value, false);
        }
        if (rest.equals("remove")) {
            var id = net.minecraft.resources.ResourceLocation.tryParse(value.trim());
            boolean ok = id != null && com.groid.cinematics.core.caps.CapRules.remove(id);
            return new Result(ok, ok ? "Removed " + value.trim() + " from the caps" : "No such boss in the caps", value, false);
        }
        int dot = rest.lastIndexOf('.');
        var id = dot < 0 ? null : net.minecraft.resources.ResourceLocation.tryParse(rest.substring(0, dot));
        String field = dot < 0 ? "" : rest.substring(dot + 1);
        String v = value.trim();
        Object parsed;
        switch (field) {
            case "enabled", "invulnerability_window" -> {
                if (!v.equalsIgnoreCase("true") && !v.equalsIgnoreCase("false")) return new Result(false, "Not on or off", v, false);
                parsed = Boolean.parseBoolean(v);
            }
            case "window_ticks" -> {
                int n = Integer.parseInt(v);
                if (n < 1 || n > 12000) return new Result(false, "Not allowed here (1 to 12000)", v, false);
                parsed = n;
            }
            case "max_per_hit", "max_per_window" -> {
                double d = Double.parseDouble(v);
                if (!(d >= 0) || d > 1.0e9) return new Result(false, "Not allowed here (0 to 1000000000)", v, false);
                parsed = d;
            }
            default -> {
                return new Result(false, "No such setting", v, false);
            }
        }
        if (id == null || !com.groid.cinematics.core.caps.CapRules.set(id, field, parsed)) return new Result(false, "No such boss", v, false);
        return new Result(true, "Saved", text(parsed), false);
    }

    /** The prefix of the boss-move strength paths: {@code bossdmg.<entity id>}. */
    public static final String BOSSDMG = "bossdmg.";

    /** Every boss whose written-number moves follow its attack ({@code boss.BossScale}), with its strength, under Boss fights > Boss move strength. */
    public static List<Entry> bossDamage() {
        List<Entry> out = new ArrayList<>();
        for (String id : com.groid.cinematics.boss.BossScale.listed())
            out.add(new Entry(BOSSDMG + id, "Boss fights > Boss move strength", id, DOUBLE, text(com.groid.cinematics.boss.BossStrength.get(id)), "1.0",
                    "How hard this boss's written-number moves land (its moves that are not its attack damage): times its attack as the pack's datapack sets it "
                            + "over its mod's own attack, times this. 1 = that rule, 0.5 = half, 2 = double. A share of the victim's health is never changed.",
                    "0", "100", false));
        return out;
    }

    /** Opens the settings screen for {@code p} (an operator). */
    public static void open(ServerPlayer p) {
        List<Entry> all = new ArrayList<>(settings());
        all.addAll(moves());
        all.addAll(caps());
        all.addAll(bossDamage());
        List<String> order = new ArrayList<>();
        for (String[] t : TABS) order.add(t[0]);
        all.sort(java.util.Comparator.<Entry>comparingInt(e -> order.indexOf(e.category().substring(0, e.category().indexOf(" > ")))).thenComparingInt(ConfigSync::groupRank)
                .thenComparingInt(e -> RANK.getOrDefault(e.path(), RANK.getOrDefault(e.name(), Integer.MAX_VALUE))));   // stable: the rest keep the file's order
        CineNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new CineNetwork.ConfigData(all, p.hasPermissions(2)));
    }

    /** What came of a change: whether it was made, a line for the screen, the value now, and whether it needs a restart to take hold. */
    public record Result(boolean ok, String message, String value, boolean restart) {}

    /**
     * Sets {@code path} to {@code value} (text), if {@code p} is an operator. {@code moves.<key>} is a move (or {@code moves.*<prefix>}: every move
     * whose key starts with the prefix, {@code moves.*} all of them).
     */
    public static Result apply(ServerPlayer p, String path, String value) {
        if (!p.hasPermissions(2)) return new Result(false, "Operators only", value, false);
        try {
            if (path.startsWith("moves.")) return applyMove(path.substring(6), value);
            if (path.startsWith(BOSSDMG)) {
                String id = path.substring(BOSSDMG.length());
                double d = Double.parseDouble(value.trim());
                if (!com.groid.cinematics.boss.BossScale.listed().contains(id)) return new Result(false, "No such boss", value, false);
                if (!(d >= 0) || d > 100) return new Result(false, "Not allowed here (0 to 100)", value, false);
                com.groid.cinematics.boss.BossStrength.set(id, d);
                GroidCinematics.LOG.info("[cine] {} set {} = {}", p.getGameProfile().getName(), path, d);
                return new Result(true, "Saved", text(d), false);
            }
            if (path.startsWith(CAPS)) {
                Result r = applyCap(path.substring(CAPS.length()), value);
                if (r.ok()) GroidCinematics.LOG.info("[cine] {} set {} = {}", p.getGameProfile().getName(), path, value.trim());
                return r;
            }
            List<String> parts = List.of(path.split("\\."));
            if (!(CineConfig.SPEC.getSpec().get(parts) instanceof ForgeConfigSpec.ValueSpec vs) || !(CineConfig.SPEC.getValues().get(parts) instanceof ForgeConfigSpec.ConfigValue<?> cv))
                return new Result(false, "No such setting", value, false);
            Object parsed = parse(typeOf(vs.getDefault()), value.trim());
            if (!vs.test(parsed)) return new Result(false, "Not allowed here" + (vs.getRange() != null ? " (" + vs.getRange().getMin() + " to " + vs.getRange().getMax() + ")" : ""), text(cv.get()), false);
            @SuppressWarnings("unchecked") ForgeConfigSpec.ConfigValue<Object> set = (ForgeConfigSpec.ConfigValue<Object>) cv;
            set.set(parsed);
            set.save();
            GroidCinematics.LOG.info("[cine] {} set {} = {}", p.getGameProfile().getName(), path, text(parsed));
            return new Result(true, "Saved", text(parsed), vs.needsWorldRestart() || RESTART.contains(path));
        } catch (RuntimeException e) {
            return new Result(false, "Could not read '" + value + "'", value, false);
        }
    }

    private static Result applyMove(String key, String value) {
        float v = Float.parseFloat(value.trim());
        if (key.startsWith("*")) {
            int n = MoveDamage.setAll(key.substring(1), v);
            return new Result(n > 0, n > 0 ? n + " move(s) set" : "No moves there", value, false);
        }
        if (!MoveDamage.set(key, v)) return new Result(false, "No such move", value, false);
        return new Result(true, "Saved", String.valueOf(v < 0 ? -1F : v), false);
    }

    private static Object parse(int type, String s) {
        return switch (type) {
            case BOOL -> {
                if (!s.equalsIgnoreCase("true") && !s.equalsIgnoreCase("false")) throw new IllegalArgumentException(s);
                yield Boolean.parseBoolean(s);
            }
            case INT -> Integer.parseInt(s);
            case DOUBLE -> Double.parseDouble(s);
            case LIST -> {
                List<String> l = new ArrayList<>();
                for (String x : s.split(",")) if (!x.trim().isEmpty()) l.add(x.trim());
                yield l;
            }
            default -> s;
        };
    }
}
