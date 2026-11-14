/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.bestiary;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Properties;

public final class VaskarPrefs {
    public static final String PAUSE_BUTTONS = "pause_buttons";
    public static final String BUTTON_SHOWS = "pause_buttons_shows";
    public static final String MOMENTS = "moments";
    public static final String LOADING_SCREEN = "loading_screen";
    public static final String TITLE_SCENES = "title_scenes";
    private static Properties cache;

    private VaskarPrefs() {
    }

    private static Path file() {
        return Path.of(System.getProperty("user.home"), ".vaskar", "prefs.properties");
    }

    private static synchronized Properties load() {
        if (cache != null) {
            return cache;
        }
        Properties p = new Properties();
        try (BufferedReader in = Files.newBufferedReader(VaskarPrefs.file());){
            p.load(in);
        }
        catch (Exception exception) {
            // empty catch block
        }
        cache = p;
        return cache;
    }

    public static boolean on(String key) {
        return !"off".equals(VaskarPrefs.load().getProperty(key, "on").trim());
    }

    public static synchronized void set(String key, boolean on) {
        Properties p = VaskarPrefs.load();
        p.setProperty(key, on ? "on" : "off");
        try {
            Files.createDirectories(VaskarPrefs.file().getParent(), new FileAttribute[0]);
            try (BufferedWriter out = Files.newBufferedWriter(VaskarPrefs.file(), new OpenOption[0]);){
                p.store(out, "Your own choices for Vaskar's mods (Remains, Opus, Bestiary). Modpacks do not ship this file.");
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }
}

