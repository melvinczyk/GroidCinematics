package com.groid.cinematics;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Moving classes between packages must not change a single string the mod uses: registry ids, NBT and SavedData keys,
 * command names, resource paths, lang keys, dialogue. This pins the multiset of every string literal in src/main/java
 * (minus our own package names, which a move rewrites), and checks every class name written in a string still exists.
 */
class LiteralsTest {
    static final Path SRC = Path.of("GroidWorld/src/main/java");
    static final Pattern OUR_CLASS = Pattern.compile("com\\.groid\\.cinematics(\\.[A-Za-z0-9_$]+)+");

    @Test void literalsUnchanged() throws IOException {
        TreeMap<String, Integer> count = new TreeMap<>();
        for (String s : literals()) if (!s.contains("com.groid.cinematics") && !s.contains("com/groid/cinematics")) count.merge(s, 1, Integer::sum);
        StringBuilder out = new StringBuilder();
        count.forEach((s, n) -> out.append(n).append('\t').append(s.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r")).append('\n'));
        Golden.check("literals", out.toString());
    }

    @Test void classNamesInStringsResolve() throws IOException {
        List<String> missing = new ArrayList<>();
        for (String s : literals()) {
            Matcher m = OUR_CLASS.matcher(s);
            while (m.find()) {
                String name = m.group();
                if (!Character.isUpperCase(name.charAt(name.lastIndexOf('.') + 1))) continue;   // a package, a log prefix
                if (!exists(name)) missing.add(name);
            }
        }
        assertTrue(missing.isEmpty(), "class names in strings that no longer exist: " + missing);
    }

    static boolean exists(String name) {
        for (String n = name; n.contains("."); n = n.substring(0, n.lastIndexOf('.'))) {      // Outer.Inner, Class.method
            if (Files.exists(SRC.resolve(n.replace('.', '/') + ".java"))) return true;
        }
        return false;
    }

    static List<String> literals() throws IOException {
        List<String> out = new ArrayList<>();
        try (Stream<Path> files = Files.walk(SRC)) {
            for (Path p : files.filter(f -> f.toString().endsWith(".java")).sorted().toList()) scan(Files.readString(p), out);
        }
        return out;
    }

    /** A small Java lexer: string literals and text blocks, skipping comments and char literals. */
    static void scan(String src, List<String> out) {
        int i = 0, n = src.length();
        while (i < n) {
            char c = src.charAt(i);
            if (c == '/' && i + 1 < n && src.charAt(i + 1) == '/') { while (i < n && src.charAt(i) != '\n') i++; }
            else if (c == '/' && i + 1 < n && src.charAt(i + 1) == '*') { int e = src.indexOf("*/", i + 2); i = e < 0 ? n : e + 2; }
            else if (c == '\'') { i++; while (i < n && src.charAt(i) != '\'') i += src.charAt(i) == '\\' ? 2 : 1; i++; }
            else if (src.startsWith("\"\"\"", i)) { int e = src.indexOf("\"\"\"", i + 3); out.add(src.substring(i + 3, e)); i = e + 3; }
            else if (c == '"') {
                StringBuilder b = new StringBuilder();
                i++;
                while (i < n && src.charAt(i) != '"') {
                    if (src.charAt(i) == '\\') { b.append(src, i, i + 2); i += 2; } else b.append(src.charAt(i++));
                }
                out.add(b.toString());
                i++;
            } else i++;
        }
    }
}
