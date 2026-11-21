package com.groid.cinematics;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * GROID 0.206 (docs/beasts/KOTM.md "Round five"): the KOTM roster's attacks checked against their assets, read from the sources: every pose a beast
 * plays or strikes with is in its model's animation file, every blow's contact frame lies inside its pose, every modelled prop it throws exists, and
 * no beast harms with an effect alone (the beam, orb, arc, vortex and sky-beam kit, or a shockwave that does damage).
 */
class KotmRosterTest {
    private static final Path SRC = Path.of("src/main/java/com/groid/cinematics/added/kotm");
    private static final Path ASSETS = Path.of("src/main/resources/assets/groidcinematics");

    /** Each beast's source and its model (its renderer's KotmModel). */
    private static final Map<String, String> BEASTS = new LinkedHashMap<>();

    static {
        BEASTS.put("grumpzilla/GrumpzillaEntity", "kc/gumpzilla");
        BEASTS.put("vissiyah/VissiyahEntity", "kc/vissiyah");
        BEASTS.put("jetoxuwar/JetOxuwarEntity", "kc/oxuwar");
        BEASTS.put("dragan/DraganEntity", "sharp/thedragan");
        BEASTS.put("grugantuar/GrugantuarEntity", "grug/grugantuar");
        BEASTS.put("lucimus/LucimusEntity", "kc/lucimus");
        BEASTS.put("fishnectra/FishNectraEntity", "kc/fish_nectra");
        BEASTS.put("caligan/CaliganEntity", "kom/caligan");
        BEASTS.put("skewdan/SkewdanEntity", "kom/edit_skewdan");
        BEASTS.put("titanoserpant/TitanoserpantEntity", "kom/titanoserpant");
        BEASTS.put("titanosalmon/TitanosalmonEntity", "earth/titanosalmon");
        BEASTS.put("nectra/NectraEntity", "sharp/nectra");
        BEASTS.put("kinghog/KinghogEntity", "kc/kinghog");
        BEASTS.put("anglopine/AnglopineEntity", "earth/anglopine");
        BEASTS.put("nostarion/NostarionEntity", "kc/nostarioncompletecherry");
        BEASTS.put("anguirus/AnguirusEntity", "kc/anguirus_fish");
    }

    private static String src(String beast) throws IOException {
        return Files.readString(SRC.resolve(beast + ".java"));
    }

    /** Animation name -> length in ticks. */
    private static Map<String, Integer> anims(String model) throws IOException {
        JsonObject a = JsonParser.parseString(Files.readString(ASSETS.resolve("animations/kotm/" + model + ".animation.json"))).getAsJsonObject().getAsJsonObject("animations");
        Map<String, Integer> out = new LinkedHashMap<>();
        for (String n : a.keySet()) {
            JsonObject o = a.getAsJsonObject(n);
            out.put(n, o.has("animation_length") ? (int) Math.round(o.get("animation_length").getAsDouble() * 20) : 0);
        }
        return out;
    }

    private static List<String> all(Pattern p, String s, int group) {
        List<String> out = new ArrayList<>();
        Matcher m = p.matcher(s);
        while (m.find()) out.add(m.group(group));
        return out;
    }

    @Test void everyPoseAndContactFrameIsInItsModel() throws IOException {
        Pattern played = Pattern.compile("(?:play|move)\\(\"([A-Za-z0-9_\\-]+)\"");
        Pattern named = Pattern.compile("\"(k_[a-z0-9_]+)\"");
        Pattern strike = Pattern.compile("KotmStrike\\.of\\(\"([A-Za-z0-9_\\-]+)\", (\\d+), (\\d+)\\)");
        List<String> bad = new ArrayList<>();
        for (var e : BEASTS.entrySet()) {
            String s = src(e.getKey());
            Map<String, Integer> have = anims(e.getValue());
            for (String n : all(played, s, 1)) if (!have.containsKey(n)) bad.add(e.getKey() + " plays " + n);
            for (String n : all(named, s, 1)) if (!have.containsKey(n)) bad.add(e.getKey() + " names " + n);
            Matcher m = strike.matcher(s);
            while (m.find()) {
                String n = m.group(1);
                int length = Integer.parseInt(m.group(2)), contact = Integer.parseInt(m.group(3));
                if (!have.containsKey(n)) { bad.add(e.getKey() + " strikes with " + n); continue; }
                if (contact >= length) bad.add(e.getKey() + " " + n + ": contact " + contact + " is not before its end " + length);
                if (have.get(n) > 0 && contact > have.get(n)) bad.add(e.getKey() + " " + n + ": contact " + contact + " after its pose ends (" + have.get(n) + ")");
            }
        }
        assertTrue(bad.isEmpty(), String.join("\n", bad));
    }

    @Test void everyPropItThrowsIsModelled() throws IOException {
        Pattern prop = Pattern.compile("KotmFx\\.prop\\(this, \"([a-z0-9_]+)\"");
        List<String> bad = new ArrayList<>();
        for (String beast : BEASTS.keySet())
            for (String n : all(prop, src(beast), 1)) {
                if (!Files.exists(ASSETS.resolve("geo/kotm/prop/" + n + ".geo.json"))) bad.add(beast + ": no model for " + n);
                if (!Files.exists(ASSETS.resolve("textures/kotm/prop/" + n + ".png"))) bad.add(beast + ": no texture for " + n);
            }
        assertTrue(bad.isEmpty(), String.join("\n", bad));
    }

    @Test void noBeastHarmsWithAnEffectAlone() throws IOException {
        // an effect is harmless only with no damage: a dps argument of base() * k is real harm
        Pattern kit = Pattern.compile("KotmFx\\.(beam|orb|arc|vortex|skyBeam)\\((?![^;]*base\\(\\) \\* )|\\bbeamAt\\(|\\blob\\(");
        Pattern wave = Pattern.compile("KotmFx\\.wave\\(([^;]*)\\);");
        List<String> bad = new ArrayList<>();
        List<String> files = new ArrayList<>(BEASTS.keySet());
        files.add("vissiyah/VissiyahPhase");
        files.add("KotmBeast");
        for (String f : files) {
            String s = src(f);
            for (String n : all(kit, s, 0)) bad.add(f + " uses " + n);
            Matcher m = wave.matcher(s);
            while (m.find()) {
                String[] args = m.group(1).split(",");
                if (!args[args.length - 2].trim().equals("0")) bad.add(f + ": a shockwave that harms: " + m.group());
            }
        }
        assertTrue(bad.isEmpty(), String.join("\n", bad));
    }

    @Test void everyBeastAnswersHuggersWithItsOwnBody() throws IOException {
        List<String> bad = new ArrayList<>();
        for (String beast : BEASTS.keySet()) if (!src(beast).contains("protected void answerHug(")) bad.add(beast);
        assertTrue(bad.isEmpty(), "no answer of its own for whoever stands under it: " + bad);
    }
}
