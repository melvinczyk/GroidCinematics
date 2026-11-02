package com.groid.cinematics.added.devourer.client;

import com.groid.cinematics.added.devourer.DogConfig;

public final class DogGlowColor {
    private static final int FALLBACK = 6959008;
    private static String cachedText;
    private static int cached;

    private DogGlowColor() {
    }

    public static int get() {
        String text = (String)DogConfig.CLIENT.bodyGlowColor.get();
        if (!text.equals(cachedText)) {
            cachedText = text;
            cached = DogGlowColor.parse(text);
        }
        return cached;
    }

    public static int parse(String text) {
        String hex = text.trim();
        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        }
        try {
            return Integer.parseInt(hex, 16) & 0xFFFFFF;
        }
        catch (NumberFormatException e) {
            return 6959008;
        }
    }

    public static boolean isValid(String text) {
        String hex;
        String string = hex = text == null ? "" : text.trim();
        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        }
        if (hex.length() != 6) {
            return false;
        }
        for (int i = 0; i < hex.length(); ++i) {
            if (Character.digit(hex.charAt(i), 16) >= 0) continue;
            return false;
        }
        return true;
    }

    static {
        cached = 6959008;
    }
}

