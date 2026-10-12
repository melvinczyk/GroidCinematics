package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What the Wisp knows of how far a player has come, and the hints it will give about what is left. It keeps the bosses the player has felled (by group, on the player, so it
 * survives a restart) and, asked "who's next" or "what's left", it never names one: it lets slip one small thing it has heard, in its own voice, from the lore bible's own
 * descriptions of that boss. Where the bible says nothing of a boss, the hint is a plain one about its rank. The ranks are the pack's tiers (Lesser 1 ... Mythic 5).
 */
final class WispProgress {
    private static final String FELLED = "GroidWispFelled", ROTATE = "GroidWispHintN";
    private static final String[] RANK = {"", "lesser", "greater", "elite", "apex", "mythic"};

    /** One boss, or a few of a kind: what its registry name contains, its tier, and one hint that gives away neither its name nor its place. */
    private record Boss(String id, String[] keys, int tier, String hint) {}

    private static final List<Boss> BOSSES = new ArrayList<>();

    private static void b(String id, int tier, String hint, String... keys) {
        BOSSES.add(new Boss(id, keys, tier, hint));
    }

    static {
        // Mythic: the Wards, the Titans' jailers and the old seals
        b("harbinger", 5, "There's an ancient mech hidden below. I wonder where it lives. It looks like someone's unfinished idea of something much older.", "harbinger");
        b("leviathan", 5, "Something huge was sealed in the deep, and the one who sealed it still keeps the water. I'd stay out of the abyss until you're sure.", "leviathan");
        b("remnant", 5, "A titan of the dry earth sleeps out there, and a king of the desert worships it.", "ancient_remnant");
        b("scylla", 5, "A guardian of the ocean is neutral to you for now. Her soul isn't hers, though.", "scylla");
        b("ender_guardian", 5, "The End has a great ward. It is not the dragon.", "ender_guardian", "enderguardian");
        b("immortal", 5, "The Overworld has a ward too, and it doesn't stay dead.", "immortal");
        b("monstrosity", 5, "The Nether's ward is somebody's lock now. Look at what it keeps shut.", "netherite_monstrosity", "monstrosity");
        b("roaring", 5, "The first ward of the Overworld went mad, and a Builder's blade holds it in a dark world.", "roaring");
        b("maledictus", 5, "A Builder spirit is sealed away. It remembers only one person, and that person sealed it.", "maledictus");
        b("ignis", 5, "The Nether has a true ruler. He's scarred and sealed, and someone has the key.", "ignis");
        b("azazel", 5, "A teacher has his mind in one place and his body in another. Find both.", "azazel");
        b("obliterator", 5, "There's a tyrant in the End's sea of nothing, and the dragon is its jailer.", "obliterator");
        // Apex: the Titans and the strange
        b("helvar", 4, "Whoever is behind all of this keeps a ledger, and your name is not in it yet.", "helvar");
        b("titans", 4, "A titan sleeps or walks somewhere you haven't been yet. They're not all in the same place.", "luxtructosaurus", "tremorzilla", "void_worm", "sandworm", "kraken", "infernal_dragon");
        b("dragon", 4, "The End's titan is a jailer. Ask yourself what it's guarding.", "ender_dragon");
        b("wither", 4, "The great power the Builders tried to copy is something you can summon yourself.", "wither");
        b("fairkeepers", 4, "Two stone guardians in the jungle are pretending to be something bigger, to scare searchers off.", "fairkeeper", "boros", "ouros");
        b("enforcer", 4, "One of the Nether ruler's loyalists was sealed by someone else.", "hadean_enforcer");
        b("husks", 4, "There are three husks. They're not what they were.", "chesed", "geburah", "malkuth");
        b("pursuer", 4, "A tyrant's hound is loose somewhere in the End.", "annihilation_pursuer", "pursuer");
        b("builderguard", 4, "Some Builder guardians have gone wrong. They still guard, they just don't know what.", "realm_warden", "nameless_guardian", "twisted_warden");
        // Elite
        b("pharaoh", 3, "Someone took the desert and bends bones to his will. He worships something much bigger.", "cursed_pharaoh");
        b("urghast", 3, "The Nether has a gatekeeper that grows back.", "ur_ghast", "urghast");
        b("paladin", 3, "A Builder warrior serves a curse that isn't his.", "paladin", "posessed", "orion");
        b("chaos", 3, "A Builder spawner has been cursed by the Teacher.", "chaos_spawner");
        b("construct", 3, "Someone built a clumsy copy of something greater, and it didn't turn out well.", "grave_construct");
        b("warlock", 3, "An apprentice is learning to raise the dead at an altar in the Nether.", "corpse_warlock");
        b("builderthings", 3, "The Builders left machines and golems behind. Some of them are still on duty.", "dune_sentinel", "cloud_golem", "relic_annihilator", "cumulonimbus");
        b("warden", 3, "A silence-keeper from the Builders' age lives in the old cities.", "warden");
        b("unbreakable", 3, "The Piglins have a champion. They'd like you to leave him alone.", "unbreakable");
        b("raiders", 3, "Raiders have champions of their own, with names nobody remembers.", "freakager", "magispeller", "ragno", "spiritcaller");
        b("aether_king", 3, "The Aether has a king.", "aerwhale");
        b("beasts", 3, "Some beasts and guardians stay near their own places and never wander.", "endersent", "shulker_mimic", "chorusent", "skor");
        // Greater
        b("champion", 2, "A noble Builder warrior was dragged back up by a curse that wasn't his.", "corrupted_champion");
        b("golems2", 2, "Builder golems have slept thousands of years. Some were never meant to be woken.", "frostbitten_golem", "ancient_guardian");
        b("aether2", 2, "The Aether has queens and sliders and other old things that guard it.", "valkyrie_queen", "slider");
        b("others2", 2, "There are shamans and druids and hydras out there, if you're thorough.", "dark_shaman", "savage_druid", "hydra", "shelterer", "better_minoshroomtaur", "warlock");
        // Lesser
        b("twilight", 1, "There's a twilit land with a few small kings in it. One of them doesn't belong there at all.", "naga", "minoshroom", "knight_phantom", "alpha_yeti", "snow_queen", "lich");
        b("colossus", 1, "Something the Builders made is wearing a coat of moss somewhere.", "overgrown_colossus");
        b("captain", 1, "A captain went wrong after the sea got into her head. She ended up somewhere cold.", "captain_cornelia");
        b("lesser", 1, "There are lesser lords out there you haven't met: in the sun, in the Nether's dark, among the beasts.", "sun_spirit", "awful_ghast", "nether_keeper", "berserker");
    }

    private WispProgress() {}

    // ------------------------------------------------------------------ the pack's own boss list and what each player has killed
    // wisp_boss_roster.tsv is the pack's kubejs/exported/bosses.json (id, name, tier; tier 0 = miniboss); wisp_boss_kills.json is boss_kills.json by player uuid, a one-time backfill of
    // what they felled before this was tracked. The full registry ids a player has beaten are kept on them, beside the group ids above.

    record Entry(String id, String name, int tier) {}

    private static final String BEATEN = "GroidWispBeaten", SYNCED = "GroidWispBeatenSync";
    private static java.util.Map<String, Entry> roster;
    private static java.util.Map<String, List<String>> kills;

    static synchronized java.util.Map<String, Entry> roster() {
        if (roster != null) return roster;
        roster = new java.util.LinkedHashMap<>();
        try (var in = WispProgress.class.getResourceAsStream("/assets/groidcinematics/wisp_boss_roster.tsv")) {
            if (in != null) for (String ln : new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).split("\\R")) {
                String[] f = ln.split("\t");
                if (ln.startsWith("#") || f.length < 3) continue;
                roster.put(f[0], new Entry(f[0], f[1], Integer.parseInt(f[2].trim())));
            }
        } catch (Exception ignored) {}
        return roster;
    }

    static boolean isRosterMiniboss(net.minecraft.resources.ResourceLocation key) {
        if (key == null || "minecraft".equals(key.getNamespace())) return false;
        Entry e = roster().get(key.toString());
        return e != null && e.tier == 0;
    }

    static boolean isRosterBoss(net.minecraft.resources.ResourceLocation key) {
        if (key == null || "minecraft".equals(key.getNamespace())) return false;
        Entry e = roster().get(key.toString());
        return e != null && e.tier > 0;
    }

    private static synchronized java.util.Map<String, List<String>> kills() {
        if (kills != null) return kills;
        kills = new java.util.HashMap<>();
        try (var in = WispProgress.class.getResourceAsStream("/assets/groidcinematics/wisp_boss_kills.json")) {
            if (in != null) for (var e : com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject().entrySet()) {
                List<String> ids = new ArrayList<>();
                e.getValue().getAsJsonArray().forEach(j -> ids.add(j.getAsString()));
                kills.put(e.getKey(), ids);
            }
        } catch (Exception ignored) {}
        return kills;
    }

    private static boolean beaten(ServerPlayer p, String id) {
        ListTag l = p.getPersistentData().getList(BEATEN, Tag.TAG_STRING);
        for (int i = 0; i < l.size(); i++) if (l.getString(i).equals(id)) return true;
        return false;
    }

    private static void markBeaten(ServerPlayer p, String id) {
        if (beaten(p, id)) return;
        ListTag l = p.getPersistentData().getList(BEATEN, Tag.TAG_STRING);
        l.add(StringTag.valueOf(id));
        p.getPersistentData().put(BEATEN, l);
        int c = id.indexOf(':');
        Boss bs = groupOf((c < 0 ? id : id.substring(c + 1)).toLowerCase(Locale.ROOT));
        if (bs != null && !has(p, bs.id)) {
            ListTag f = felled(p);
            f.add(StringTag.valueOf(bs.id));
            p.getPersistentData().put(FELLED, f);
        }
    }

    /** Once per player: what the pack's records say they had already felled becomes what the Wisp knows. */
    private static void sync(ServerPlayer p) {
        if (p.getPersistentData().getBoolean(SYNCED)) return;
        p.getPersistentData().putBoolean(SYNCED, true);
        for (String id : kills().getOrDefault(p.getUUID().toString(), List.of())) markBeaten(p, id);
    }

    /** Names of the pack's bosses (tier 1+) or minibosses (tier 0) this player has felled, strongest first. */
    private static List<Entry> beatenList(ServerPlayer p) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : roster().values()) if (beaten(p, e.id)) out.add(e);
        out.sort(java.util.Comparator.comparingInt((Entry e) -> -e.tier));
        return out;
    }

    private static String names(List<Entry> l, int max) {
        List<String> n = new ArrayList<>();
        for (Entry e : l) if (!n.contains(e.name)) n.add(e.name);
        String more = n.size() > max ? ", and " + (n.size() - max) + " more" : "";
        return String.join(", ", n.subList(0, Math.min(max, n.size()))) + more;
    }

    private static Boss groupOf(String path) {
        for (Boss bs : BOSSES) for (String k : bs.keys) if (path.contains(k)) return bs;
        return null;
    }

    private static ListTag felled(ServerPlayer p) {
        return p.getPersistentData().getList(FELLED, Tag.TAG_STRING);
    }

    /** Has this player felled the boss with this group id ("ignis", "helvar"...)? */
    static boolean felled(ServerPlayer p, String id) {
        return has(p, id);
    }

    private static boolean has(ServerPlayer p, String id) {
        sync(p);
        ListTag l = felled(p);
        for (int i = 0; i < l.size(); i++) if (l.getString(i).equals(id)) return true;
        return false;
    }

    /** They brought something down: if it is one of the bosses above, it is remembered. */
    static void felled(ServerPlayer p, LivingEntity dead) {
        var key = ForgeRegistries.ENTITY_TYPES.getKey(dead.getType());
        if (key == null) return;
        sync(p);
        if (roster().containsKey(key.toString())) markBeaten(p, key.toString());
        Boss bs = groupOf(key.getPath().toLowerCase(Locale.ROOT));
        if (bs == null || has(p, bs.id)) return;
        ListTag l = felled(p);
        l.add(StringTag.valueOf(bs.id));
        p.getPersistentData().put(FELLED, l);
    }

    private static String much(int part, int whole) {
        if (whole == 0 || part == 0) return "none";
        double f = (double) part / whole;
        return f >= 1 ? "all" : f > 0.8 ? "nearly all" : f > 0.55 ? "most" : f > 0.4 ? "about half" : f > 0.2 ? "a fair few" : "only a few";
    }

    /** "Who's next", "what's left", "what should I do": one small hint about something not yet felled, from the lowest rank that still has any. */
    static List<String> next(ServerPlayer p) {
        int low = 0;
        List<Boss> left = new ArrayList<>();
        for (int t = 1; t <= 5 && left.isEmpty(); t++) {
            for (Boss bs : BOSSES) if (bs.tier == t && !has(p, bs.id)) left.add(bs);
            low = t;
        }
        if (left.isEmpty()) return List.of("You've felled everything I know of. If there's more out there, it isn't talking to me.");
        int n = p.getPersistentData().getInt(ROTATE);
        p.getPersistentData().putInt(ROTATE, n + 1);
        Boss pick = left.get(n % left.size());
        List<String> out = new ArrayList<>();
        out.add("Still ahead of you, among the " + WispText.k(RANK[low]) + " ones: " + pick.hint);
        if (left.size() > 1 && n % 2 == 1) out.add("There's more of them; ask again and I might remember another.");
        return out;
    }

    /** "How many bosses have I beaten": a feel for it, not a list. */
    static List<String> count(ServerPlayer p, String text) {
        sync(p);
        String said = " " + String.join(" ", WispTalk.tokens(text)) + " ";
        for (Entry e : roster().values()) {                                                // "did I beat the wither": a yes or a not yet, by the pack's own name for it
            String n = String.join(" ", WispTalk.tokens(e.name));
            if (n.length() >= 5 && said.contains(" " + n + " ")) {
                return List.of(beaten(p, e.id) ? "Yes. You've felled " + e.name + "." : "Not yet. " + e.name + " is still out there.");
            }
        }
        List<Entry> got = beatenList(p);
        List<String> out = new ArrayList<>(count(p));
        if (got.isEmpty()) return out;
        for (int t = 5; t >= 0; t--) {
            final int tier = t;
            List<Entry> g = got.stream().filter(e -> e.tier == tier).toList();
            if (!g.isEmpty()) out.add((t == 0 ? "Minibosses" : WispText.k(RANK[Math.min(t, 5)]).substring(0, 1).toUpperCase() + WispText.k(RANK[Math.min(t, 5)]).substring(1)) + ": " + names(g, 8) + ".");
        }
        return out;
    }

    static List<String> count(ServerPlayer p) {
        int done = 0, all = BOSSES.size();
        for (Boss bs : BOSSES) if (has(p, bs.id)) done++;
        if (done == 0) return List.of("You haven't felled any of the ones I keep track of yet. Everyone starts somewhere.");
        StringBuilder rank = new StringBuilder();
        for (int t = 5; t >= 1; t--) {
            int d = 0, a = 0;
            for (Boss bs : BOSSES) if (bs.tier == t) {
                a++;
                if (has(p, bs.id)) d++;
            }
            if (d > 0) rank.append(rank.length() == 0 ? "" : ", ").append(much(d, a)).append(" of the ").append(WispText.k(RANK[t])).append(" ones");
        }
        return List.of("Of everything I know to look for, you've felled " + much(done, all) + ": " + rank + ".", "Ask 'who's next' for a hint at what's still waiting.");
    }
}
