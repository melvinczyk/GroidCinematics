package com.groid.cinematics;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.vfx.VfxDef;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * The effect library's files (docs/VFX.md) without the game: every effect parses with the game's own reader, every sprite it names exists and is in
 * the manifest, every beast has its four standard effects, and every effect the code plays exists.
 */
class VfxFilesTest {
    static final Path RES = Path.of("src/main/resources/assets/groidcinematics");
    static final Path VFX = RES.resolve("vfx"), TEX = RES.resolve("textures/vfx");
    static final Path KOTM = Path.of("src/main/java/com/groid/cinematics/added/kotm");

    static List<Path> effects() throws IOException {
        try (Stream<Path> s = Files.walk(VFX)) {
            return s.filter(p -> p.toString().endsWith(".json") && !p.getFileName().toString().startsWith("_")).sorted().toList();
        }
    }

    static String id(Path p) {
        String r = VFX.relativize(p).toString().replace('\\', '/');
        return r.substring(0, r.length() - 5);
    }

    @Test void everyEffectParsesAndItsSpritesExist() throws IOException {
        JsonObject manifest = JsonParser.parseString(Files.readString(VFX.resolve("_sprites.json"))).getAsJsonObject();
        List<String> bad = new ArrayList<>();
        for (Path p : effects()) {
            try {
                VfxDef d = VfxDef.parse(id(p), Files.readString(p));
                for (VfxDef.Layer l : d.layers) {
                    if (!Files.exists(TEX.resolve(l.tex + ".png"))) bad.add(id(p) + ": no sprite " + l.tex);
                    else if (!manifest.has(l.tex)) bad.add(id(p) + ": " + l.tex + " not in _sprites.json");
                    if (l.type == VfxDef.Type.SPRITE && !l.spawned && l.burstAt.length == 0 && l.rate <= 0) bad.add(id(p) + ": a sprite layer that never emits");
                }
                if (d.life > 2400) bad.add(id(p) + ": lives " + d.life + " ticks");
            } catch (RuntimeException e) {
                bad.add(id(p) + ": " + e.getMessage());
            }
        }
        assertTrue(bad.isEmpty(), String.join("\n", bad));
    }

    static final Pattern FX = Pattern.compile("\\bfx(?:On)?\\(\"([a-z0-9_]+)\"");
    static final Pattern AT = Pattern.compile("Vfx\\.(?:at|on)\\([^\"]*\"([a-z0-9_/]+)\"");

    /** Every KOTM beast's own effects exist: the four the base class plays and every one its code names. */
    @Test void everyBeastEffectExists() throws IOException {
        List<String> missing = new ArrayList<>();
        try (Stream<Path> s = Files.walk(KOTM)) {
            for (Path p : s.filter(f -> f.toString().endsWith(".java")).toList()) {
                String src = Files.readString(p);
                String cls = p.getFileName().toString().replace(".java", "");
                if (!Pattern.compile("class " + cls + "\\s+extends KotmBeast").matcher(src).find()) continue;
                String key = cls.replace("Entity", "").toLowerCase(java.util.Locale.ROOT);
                Set<String> names = new java.util.TreeSet<>(List.of("hit", "blast", "death", "enrage"));
                Matcher m = FX.matcher(src);
                while (m.find()) names.add(m.group(1));
                for (String n : names) if (!Files.exists(VFX.resolve("kotm/" + key + "/" + n + ".json"))) missing.add(cls + ": kotm/" + key + "/" + n);
            }
        }
        try (Stream<Path> s = Files.walk(Path.of("src/main/java"))) {
            for (Path p : s.filter(f -> f.toString().endsWith(".java")).toList()) {
                Matcher m = AT.matcher(Files.readString(p));
                while (m.find()) if (!m.group(1).endsWith("/") && !p.getFileName().toString().equals("Vfx.java") && !Files.exists(VFX.resolve(m.group(1) + ".json"))) missing.add(p.getFileName() + ": " + m.group(1));
            }
        }
        assertTrue(missing.isEmpty(), "effects named in code with no file:\n" + String.join("\n", missing));
    }

    /** Fx(...) calls in the helper KotmBeast itself (hit, blast...) use names, not ids; the rest of the code must not hard-code a missing sprite. */
    @Test void spritesManifestMatchesTextures() throws IOException {
        JsonObject manifest = JsonParser.parseString(Files.readString(VFX.resolve("_sprites.json"))).getAsJsonObject();
        Set<String> files;
        try (Stream<Path> s = Files.list(TEX)) {
            files = s.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".png")).map(n -> n.substring(0, n.length() - 4)).collect(Collectors.toSet());
        }
        List<String> bad = new ArrayList<>();
        for (String k : manifest.keySet()) if (!files.contains(k)) bad.add("manifest names a missing sprite: " + k);
        for (String f : files) if (!manifest.has(f)) bad.add("sprite not in the manifest: " + f);
        assertTrue(bad.isEmpty(), String.join("\n", bad));
    }
}
