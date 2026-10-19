package com.groid.cinematics.wisp;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What the Wisp knows of how far a player has come. It keeps the bosses the player has felled (by group, on the player, so it survives a restart) and, asked "who's next" or
 * "what's left", it never names one: it lets slip one small thing it has heard, in its own voice, from the lore bible's own descriptions of that boss, or a plain word about
 * its rank where the bible says nothing. Asked how many minibosses or bosses the player has beaten, or which are left, it reads the pack's own live tables
 * (kubejs/server_scripts/boss_rewards.js and kubejs/exported/boss_kills.json, straight from the game directory, never bundled) and answers in counts; asked "list them" right
 * after, the whole list goes to their chat, one line per rank. The ranks are the pack's tiers (Lesser 1 ... Mythic 5; tier 0 is a miniboss).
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
    // Both are the pack's own live files, read from the game directory (beside the mods folder) because the pack always writes them and may add bosses at any
    // time, so they are never copied into resources: kubejs/server_scripts/boss_rewards.js holds the boss and miniboss tables (id, tier; the trailing comment is
    // the display name), and kubejs/exported/boss_kills.json holds what each player has felled. The full registry ids a player has beaten are kept on them.

    record Entry(String id, String name, int tier) {}

    private static final String BEATEN = "GroidWispBeaten", SYNCED = "GroidWispBeatenSync";
    private static java.util.Map<String, Entry> roster;
    private static java.util.Map<String, List<String>> kills;
    /** The pack's export was read at least once this session (even if this player is not in it): until then a player's one-time merge is left unspent. */
    private static boolean exportSeen;

    /** The pack's own boss and miniboss tables (kubejs/server_scripts/boss_rewards.js): {@code 'id': tier, // name}. Tier 0 is a miniboss. */
    static synchronized java.util.Map<String, Entry> roster() {
        if (roster != null) return roster;
        roster = new java.util.LinkedHashMap<>();
        java.nio.file.Path dir = net.minecraftforge.fml.loading.FMLPaths.GAMEDIR.get().resolve("kubejs").resolve("server_scripts");
        java.nio.file.Path f = dir.resolve("a_boss_roster.js");                                           // the roster's own file; older packs kept the tables in boss_rewards.js
        if (!java.nio.file.Files.exists(f)) f = dir.resolve("boss_rewards.js");
        try {
            String js = java.nio.file.Files.readString(f, java.nio.charset.StandardCharsets.UTF_8);
            var pat = java.util.regex.Pattern.compile("'([^']+)'\\s*:\\s*(\\d+)");                        // 'mod:entity': tier,
            for (String table : new String[]{"BOSSES", "MINIBOSSES"}) {
                int at = js.indexOf("var " + table + " = {");
                if (at < 0) continue;
                int end = js.indexOf("\n}", at);
                for (String ln : js.substring(at, end < 0 ? js.length() : end).split("\\R")) {
                    var m = pat.matcher(ln);
                    if (!m.find()) continue;
                    String id = m.group(1), name = "";
                    int c = ln.indexOf("//");
                    if (c >= 0) name = ln.substring(c + 2).replaceFirst("^\\s*\\*?\\s*", "").trim();      // the display name is the trailing comment
                    roster.put(id, new Entry(id, name.isEmpty() ? pretty(id) : name, Integer.parseInt(m.group(2))));
                }
            }
        } catch (Exception ignored) {}                                                                   // no pack files yet: it knows of no bosses
        return roster;
    }

    /** A readable name from a registry id, for any entry the pack left uncommented ("cataclysm:amethyst_crab" -> "Amethyst Crab"). */
    private static String pretty(String id) {
        int c = id.indexOf(':');
        String path = (c < 0 ? id : id.substring(c + 1)).replace('_', ' ');
        StringBuilder b = new StringBuilder();
        for (String w : path.split(" ")) if (!w.isEmpty())
            b.append(b.length() == 0 ? "" : " ").append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        return b.toString();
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

    /**
     * The pack's live export of what every player has felled (kubejs/exported/boss_kills.json, beside the mods folder): {name: {uuid, minibosses:{id:{...}}, bosses:{id:{...}}}}.
     * Read from the game directory rather than bundled, because the pack always writes it and can add bosses and minibosses at any time, so it is the one unambiguous record.
     */
    private static synchronized java.util.Map<String, List<String>> kills() {
        if (kills != null) return kills;
        kills = new java.util.HashMap<>();
        java.nio.file.Path f = net.minecraftforge.fml.loading.FMLPaths.GAMEDIR.get().resolve("kubejs").resolve("exported").resolve("boss_kills.json");
        try (var in = java.nio.file.Files.newInputStream(f)) {
            for (var e : com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject().entrySet()) {
                var rec = e.getValue().getAsJsonObject();
                List<String> ids = new ArrayList<>();
                for (String section : new String[]{"minibosses", "bosses"})                                   // both count as felled; the roster's tier tells them apart
                    if (rec.has(section) && rec.get(section).isJsonObject())
                        for (var m : rec.getAsJsonObject(section).entrySet()) ids.add(m.getKey());
                kills.put(rec.has("uuid") ? rec.get("uuid").getAsString() : e.getKey(), ids);
            }
            exportSeen = true;
        } catch (Exception ignored) {}                                                                   // no export yet: they have felled nothing the pack knows of
        return kills;
    }

    private static boolean beaten(ServerPlayer p, String id) {
        ListTag l = p.getPersistentData().getList(BEATEN, Tag.TAG_STRING);
        for (int i = 0; i < l.size(); i++) if (l.getString(i).equals(id)) return true;
        return false;
    }

    static boolean beatenBy(ServerPlayer p, String id) {
        return beaten(p, id);
    }

    private static void markBeaten(ServerPlayer p, String id) {
        if (beaten(p, id)) return;
        Entry en = roster().get(id);
        if (en != null && en.tier == 4) WorldApex.record(p.getServer(), id);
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
        List<String> ids = kills().getOrDefault(p.getUUID().toString(), List.of());
        if (!exportSeen) return;                    // the pack's export is not readable yet: leave the one-time merge unspent, for a later session
        p.getPersistentData().putBoolean(SYNCED, true);
        for (String id : ids) markBeaten(p, id);
    }

    /** Dev/operator ({@code /wisp resync}): forget the once-only merge and read the pack's export again. */
    static void resync(ServerPlayer p) {
        p.getPersistentData().remove(SYNCED);
        sync(p);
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

    static final String PAIMON_ID = "groidcinematics:paimon";

    /** Apex bosses (tier 4 on the pack's roster) this player has not yet felled; 0 when they have them all (or the pack lists none). */
    static int apexLeft(ServerPlayer p) {
        sync(p);
        int n = 0;
        for (Entry e : roster().values()) if (e.tier == 4 && !PAIMON_ID.equals(e.id) && !beaten(p, e.id)) n++;   // Paimon is an apex fought before the Mansion: PaimonGate holds that door, so he is not in the count that opens it
        return n;
    }

    /** Has this player felled the boss with this group id ("ignis", "helvar"...)? */
    static boolean felled(ServerPlayer p, String id) {
        return has(p, id);
    }

    /** How many different bosses they have brought down (the deeper tellings wait on this). */
    static int felledCount(ServerPlayer p) {
        sync(p);
        return felled(p).size();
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

    /** What a question about the pack's minibosses or bosses asks, read the same way in both count and list: whether it names minibosses, whether it asks for the ones left, and whether it asks at all. */
    private static Ask ask(String text) {
        String said = " " + WispKnowledge.words(text == null ? "" : text) + " ";                       // words(), not tokens(): it unplurals "minibosses" and "elites" properly
        boolean mini = said.contains(" miniboss ") || said.contains(" mini boss ") || said.contains(" elite ") || said.contains(" sub boss ");
        boolean left = said.contains(" left ") || said.contains(" remaining ") || said.contains(" remain ") || said.contains(" havent ") || said.contains(" haven t ")
                || said.contains(" not beat") || said.contains(" to go ") || said.contains(" missing ");
        boolean got = said.contains(" beat ") || said.contains(" beaten ") || said.contains(" killed ") || said.contains(" slain ") || said.contains(" felled ")
                || said.contains(" done ") || said.contains(" defeated ") || said.contains(" list ") || said.contains(" count ") || said.contains(" many ") || said.contains(" which ");
        return new Ask(mini, left, got);
    }

    private record Ask(boolean mini, boolean left, boolean got) {}

    /**
     * "Which minibosses have I beaten / are left / how many": it reads the pack's own roster (tier 0) and what this player has felled, and says how far along they are.
     * Null if the sentence is not that question. Only the pack's minibosses count: the plain-namespace ones are not the pack's.
     */
    static List<String> minibosses(ServerPlayer p, String text) {
        Ask a = ask(text);
        if (!a.mini || !a.left && !a.got) return null;
        sync(p);
        List<Entry> all = new ArrayList<>(), done = new ArrayList<>(), not = new ArrayList<>();
        for (Entry e : roster().values()) if (e.tier == 0 && !e.id.startsWith("minecraft:")) all.add(e);   // the pack's minibosses, not the plain-namespace ones
        for (Entry e : all) (beaten(p, e.id) ? done : not).add(e);
        if (done.isEmpty() && !not.isEmpty()) return List.of("None of the pack's " + all.size() + " minibosses yet. They sit one rank below the full bosses.", "Ask 'what's left' if you want a hint about a proper boss.");
        if (!not.isEmpty()) return List.of(not.size() + " minibosses left on the pack's list: " + names(not, 8) + ".",
                "That's " + done.size() + " of " + all.size() + " felled. " + (not.size() > 8 ? "More than I can name here." : "Ask again and I'll remember the rest."));
        return List.of("That's every one of the pack's " + all.size() + " minibosses. All felled.", "The pack's miniboss list is empty. The full bosses are a different matter.");
    }

    /**
     * "List them", after a count: the whole list the last answer was about. The bubble only holds a few lines, so the names go to their chat and a short line stays in
     * it. It reads the last question the same way {@link #minibosses} does: minibosses or full bosses, and the ones felled unless they asked what is left.
     */
    static List<String> list(ServerPlayer p, String text) {
        Ask a = ask(text);
        boolean mini = a.mini, left = a.left;
        sync(p);
        List<Entry> l = new ArrayList<>();
        int all = 0;
        for (Entry e : roster().values()) {
            if (e.id.startsWith("minecraft:")) continue;                 // the plain-namespace ones are not the pack's
            if (mini != (e.tier == 0)) continue;                          // miniboss when asked about minibosses, the full bosses otherwise
            all++;
            if (left != beaten(p, e.id)) l.add(e);                        // left: the ones not felled; otherwise the ones felled
        }
        String what = mini ? "minibosses" : "bosses";
        if (l.isEmpty()) return List.of(left
                ? "Nothing on the " + what + " list is left. All of it is down."
                : "None of the pack's " + all + " " + what + " are down yet. Everyone starts somewhere.");
        line(p, cap(what) + (left ? " still out there" : " felled") + " (" + l.size() + " of " + all + "):", l);
        return List.of("That's all " + l.size() + " of them, in your chat.", "I don't repeat myself. Much.");
    }

    /** The whole list, one line per rank, strongest first, straight to chat: a speech bubble would cut it off. */
    private static void line(ServerPlayer p, String head, List<Entry> l) {
        p.sendSystemMessage(Component.literal(head).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
        for (int t = 5; t >= 0; t--) {
            List<String> n = new ArrayList<>();
            for (Entry e : l) if (e.tier == t && !n.contains(e.name)) n.add(e.name);
            if (n.isEmpty()) continue;
            String title = t == 0 ? "Minibosses" : cap(RANK[t]);
            p.sendSystemMessage(Component.literal(title + " (" + n.size() + "): ").withStyle(ChatFormatting.AQUA)
                    .append(Component.literal(String.join(", ", n)).withStyle(ChatFormatting.GRAY)));
        }
    }

    private static String cap(String s) {
        return s == null || s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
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
