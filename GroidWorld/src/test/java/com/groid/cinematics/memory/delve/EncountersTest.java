package com.groid.cinematics.memory.delve;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** docs/delve/ENCOUNTERS.md: the rosters name real variants, every variant type has its skin, optional bosses wait only in dead ends, squads fill their roles. */
class EncountersTest {
    /** Our own mobs a variant may name as they are (not variant types, so no skin of their own). */
    private static final Set<String> OURS = Set.of("deepslate_sentinel", "antarchy_hercules_beetle", "antarchy_emperor_scorpion", "mb_draugr_overlord", "myth_automaton",
            "brave", "antarchy_manticore", "sm_armoredblaze", "sm_icyenderman", "mutant_soul_skeleton", "mutant_soul_knight", "mb_infernal_draugr",
            "mb_draugr_scourge", "mb_dwarven_spider_guardian", "prison_sentinel", "zaevorath", "confluct", "dungeon_guardian"); // our ported mobs used as they are: no variant skin

    private static JsonObject data() throws Exception {
        try (var in = EncountersTest.class.getResourceAsStream("/data/groidcinematics/memory/delve/encounters.json")) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    @Test
    void rostersNameRealVariants() throws Exception {
        JsonObject d = data();
        Set<String> ids = new HashSet<>();
        for (JsonElement e : d.getAsJsonArray("variants")) {
            JsonObject v = e.getAsJsonObject();
            assertTrue(ids.add(v.get("id").getAsString()), "two variants called " + v.get("id"));
            assertTrue(d.getAsJsonObject("elements").has(v.get("element").getAsString()), v.get("id") + ": no element " + v.get("element"));
            for (JsonElement m : v.getAsJsonArray("moves")) Encounters.Move.valueOf(m.getAsString().toUpperCase(Locale.ROOT));
            float last = 1;
            for (JsonElement p : v.getAsJsonArray("phases")) {
                float at = p.getAsJsonObject().get("at").getAsFloat();
                assertTrue(at < last && at > 0, v.get("id") + ": phases must fall in order");
                last = at;
            }
        }
        for (var r : d.getAsJsonObject("rosters").entrySet())
            for (String k : List.of("minibosses", "guardians", "bosses", "nemeses"))
                for (JsonElement e : r.getValue().getAsJsonObject().getAsJsonArray(k)) assertTrue(ids.contains(e.getAsString()), r.getKey() + "." + k + ": no variant " + e);
    }

    /** The Groid Tags' tier 5 (Mythic) and tier 4 bosses (global_packs/required_data/Groid Tags.zip, 2026-11-04), and what our variant types are built on. */
    private static final Set<String> TIER5 = Set.of("benstitans:dagonzillaevolved", "cataclysm:ancient_remnant", "cataclysm:ender_guardian", "cataclysm:ignis",
            "cataclysm:maledictus", "cataclysm:netherite_monstrosity", "cataclysm:scylla", "cataclysm:the_harbinger", "cataclysm:the_leviathan", "eeeabsmobs:immortal",
            "legendary_monsters:the_obliterator", "netherman:azazel_human", "roaring:roaring_knight");
    private static final Set<String> TIER4 = Set.of("alexscaves:luxtructosaurus", "alexscaves:tremorzilla", "alexsmobs:void_worm", "block_factorys_bosses:infernal_dragon",
            "block_factorys_bosses:kraken", "block_factorys_bosses:sandworm", "block_factorys_bosses:underworld_knight", "dungeonnowloading:fairkeeper_boros",
            "dungeonnowloading:fairkeeper_ouros", "eeeabsmobs:nameless_guardian", "eeeabsmobs:realm_warden", "fdbosses:chesed", "fdbosses:geburah", "fdbosses:malkuth",
            "hadean_breathe:hadean_enforcer", "legendary_monsters:posessed_paladin", "ydtwo:twisted_warden");

    /** No delve holds a Mythic boss; a tier 4 one only as a hard run's ("hard": true); the sets' own fallback bosses neither. */
    @Test
    void noMythicAndTier4OnlyWhenHard() throws Exception {
        String sources = Files.readString(Path.of("src/main/java/com/groid/cinematics/compat/cataclysm/delve/DelveVariants.java"))
                + Files.readString(Path.of("src/main/java/com/groid/cinematics/compat/legendary/delve/DelveVariants.java"))
                + Files.readString(Path.of("src/main/java/com/groid/cinematics/compat/eeeab/delve/DelveVariants.java"))
                + Files.readString(Path.of("src/main/java/com/groid/cinematics/compat/mutantmonsters/delve/DelveVariants.java"));
        for (String t5 : TIER5) assertFalse(sources.contains("\"" + t5 + "\""), "a variant type built on Mythic " + t5);
        for (JsonElement e : data().getAsJsonArray("variants")) {
            JsonObject v = e.getAsJsonObject();
            String id = v.get("entity").getAsString();
            assertFalse(TIER5.contains(id), v.get("id") + " is Mythic");
            if (TIER4.contains(id)) assertTrue(v.has("hard") && v.get("hard").getAsBoolean(), v.get("id") + " is tier 4 but not marked hard");
        }
        try (var in = EncountersTest.class.getResourceAsStream("/data/groidcinematics/memory/delve/themes.json")) {
            JsonObject t = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (JsonElement e : t.getAsJsonArray("themes")) {
                JsonObject th = e.getAsJsonObject();
                if (th.has("boss")) {
                    String b = th.get("boss").getAsString();
                    assertFalse(TIER5.contains(b) || TIER4.contains(b), th.get("id") + "'s boss is " + b);
                }
                for (JsonElement x : th.getAsJsonArray("elites")) assertFalse(TIER5.contains(x.getAsString()) || TIER4.contains(x.getAsString()), th.get("id") + " elite " + x);
                for (JsonElement x : th.getAsJsonArray("families")) assertFalse(TIER5.contains(x.getAsJsonObject().get("entity").getAsString()), th.get("id") + " family " + x);
            }
        }
    }

    @Test
    void variantTypesHaveSkins() throws Exception {
        for (JsonElement e : data().getAsJsonArray("variants")) {
            ResourceLocation id = new ResourceLocation(e.getAsJsonObject().get("entity").getAsString());
            if (!id.getNamespace().equals("groidcinematics") || OURS.contains(id.getPath())) continue;
            assertTrue(Files.exists(Path.of("src/main/resources/assets/groidcinematics/textures/entity/delve/" + id.getPath() + ".png")), id + " has no skin");
            assertTrue(Files.readString(Path.of("src/main/java/com/groid/cinematics/memory/delve/VariantTypes.java")).contains("add(") , "registry");
        }
    }

    @Test
    void everyRosterSquadParses() {
        for (var r : Encounters.rosters().entrySet())
            for (Encounters.Squad s : r.getValue().squads()) {
                assertFalse(s.slots().isEmpty(), r.getKey() + " " + s.name());
                for (Encounters.Slot sl : s.slots()) assertTrue(sl.min() <= sl.max(), r.getKey() + " " + s.name());
            }
    }

    /** Optional bosses only in dead ends away from the entrance; minibosses only in rooms built for them; neither on the first floor's... first floor never an optional boss. */
    @Test
    void bigRoomsGoWhereTheyBelong() {
        for (long seed = 0; seed < 400; seed++) {
            RandomSource r = RandomSource.create(seed);
            int n = 12;
            List<List<RoomKind>> allowed = new ArrayList<>();
            boolean[] dead = new boolean[n];
            int[] dist = new int[n];
            for (int i = 0; i < n; i++) {
                List<RoomKind> a = new ArrayList<>(List.of(RoomKind.COMBAT, RoomKind.ELITE, RoomKind.AMBUSH, RoomKind.REST, RoomKind.BOON, RoomKind.TREASURE));
                if (i % 3 == 0) a.add(RoomKind.MINIBOSS);
                if (i % 6 == 0) a.add(RoomKind.NEMESIS);
                allowed.add(a);
                dead[i] = i % 2 == 0;
                dist[i] = 1 + i / 3;
            }
            for (int floor = 0; floor < Plan.floors(1); floor++) {
                List<Plan.Part> parts = Plan.assign(floor, Plan.floors(1), allowed, dead, dist, Plan.FIRST, new Plan.Mods(0, false, false, false, false, false, 2), r);
                int nem = 0;
                for (int i = 2; i < n; i++) {
                    RoomKind k = parts.get(i).kind();
                    if (k == RoomKind.NEMESIS) {
                        nem++;
                        assertTrue(dead[i] && dist[i] >= 2, "an optional boss with rooms behind it, seed " + seed);
                        assertTrue(floor > 0, "an optional boss on the first floor, seed " + seed);
                    }
                    if (k == RoomKind.MINIBOSS) assertTrue(allowed.get(i).contains(RoomKind.MINIBOSS), "a miniboss outside an arena, seed " + seed);
                }
                assertTrue(nem <= 1, "two optional bosses on a floor");
                if (floor > 0) assertEquals(1, nem, "a sure optional boss went missing, seed " + seed);
            }
        }
    }

    @Test
    void squadsFillTheirRoles() {
        List<Theme.Family> fam = List.of(
                new Theme.Family(new ResourceLocation("test", "grunt"), Theme.Role.MELEE, 2, 0, 10),
                new Theme.Family(new ResourceLocation("test", "bow"), Theme.Role.RANGED, 3, 0, 10),
                new Theme.Family(new ResourceLocation("test", "wall"), Theme.Role.DEFENDER, 5, 0, 5));
        Theme t = new Theme("frozen", "Test", List.of(), "a", "b", 5, fam, List.of(new ResourceLocation("test", "boss")), null, new ResourceLocation("test", "s"),
                new ResourceLocation("test", "b"), null);
        Director d = new Director();
        d.room = "MEDIUM";
        int named = 0;
        for (long seed = 0; seed < 200; seed++) {
            List<Director.Spawn> l = d.authored(t, 8, 20, false, RandomSource.create(seed));
            if (l == null) continue;
            named++;
            assertNotNull(d.named);
            for (Director.Spawn s : l) {
                if (s.role() == Theme.Role.DEFENDER) assertEquals(Director.Variant.ANCHOR, s.variant(), "a defender without its knack");
                if (s.role() == Theme.Role.SUMMONER) assertEquals(Director.Variant.CONJURER, s.variant());
                if (s.role() == Theme.Role.DISRUPTOR) assertEquals(Director.Variant.HEXER, s.variant());
            }
        }
        assertTrue(named > 50, "the frozen squads are rarely drawn: " + named);
    }

    /** docs/delve/ENCOUNTERS.md, "Forms": every element a roster uses has its four forms; a form names the foe, joins its kit and keeps the phases in order. */
    @Test
    void everyElementHasItsForms() throws Exception {
        JsonObject d = data();
        JsonObject forms = d.getAsJsonObject("forms");
        for (var r : d.getAsJsonObject("rosters").entrySet()) {
            String el = r.getValue().getAsJsonObject().get("element").getAsString();
            assertTrue(forms.has(el) && forms.getAsJsonArray(el).size() == 4, r.getKey() + ": element " + el + " needs four forms");
        }
        Encounters.Variant v = new Encounters.Variant("x", "Foe", "", new ResourceLocation("test", "x"), Encounters.Tier.MINIBOSS, "frost", 1, 1, 1, 0,
                List.of(Encounters.Move.SLAM), 80, List.of(new Encounters.Phase(0.5f, "", List.of(), 0, 0, false, false, 0)), List.of(), true, false, false);
        for (JsonElement e : forms.getAsJsonArray("frost")) {
            Encounters.Form f = Encounters.form(e.getAsJsonObject());
            Encounters.Variant w = Encounters.formed(v, f);
            assertEquals(f.prefix() + " Foe", w.name());
            assertTrue(w.moves().containsAll(f.moves()) && w.moves().contains(Encounters.Move.SLAM));
            for (int k = 1; k < w.phases().size(); k++) assertTrue(w.phases().get(k).at() <= w.phases().get(k - 1).at(), f.id() + ": phases out of order");
            assertTrue(w.every() >= 30 && w.health() > 0.5 && w.health() < 2, f.id());
        }
        assertEquals(v, Encounters.formed(v, null));
    }
}
