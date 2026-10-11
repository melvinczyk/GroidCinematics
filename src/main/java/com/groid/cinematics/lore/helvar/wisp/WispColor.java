package com.groid.cinematics.lore.helvar.wisp;

import net.minecraft.world.entity.player.Player;

import java.util.Locale;

/** The colours a Wisp can be, kept few on purpose. A player picks one ("wisp, turn red", "I like you green"); it is kept on them and every player sees it. */
public enum WispColor {
    BLUE("", 0x8FF0F2, 0x0A2E30, 0.36F, 0.89F, 0.92F),                      // the cyan of Jaden's Nether Expansion wisp (named BLUE: it is what saved players already have)
    GREEN("_green", 0x8FFFA0, 0x0A3C1C, 0.45F, 1.0F, 0.55F),
    RED("_red", 0xFF8F8F, 0x3C0A0A, 1.0F, 0.35F, 0.35F),
    YELLOW("_yellow", 0xFFF08F, 0x3C340A, 1.0F, 0.93F, 0.4F),
    ORANGE("_orange", 0xFFC08F, 0x3C240A, 1.0F, 0.6F, 0.25F),
    BLACK("_black", 0x9A9AA8, 0x08080C, 0.35F, 0.35F, 0.42F),
    WHITE("_white", 0xFFFFFF, 0x24283C, 1.0F, 1.0F, 1.0F),
    PURPLE("_purple", 0xD08FFF, 0x240A3C, 0.8F, 0.4F, 1.0F);

    private static final String KEY = "GroidWispColor";

    /** Texture suffix, bubble border and fill (RGB), and the particle colour (0..1). */
    public final String suffix;
    public final int border, fill;
    public final float r, g, b;

    WispColor(String suffix, int border, int fill, float r, float g, float b) {
        this.suffix = suffix;
        this.border = border;
        this.fill = fill;
        this.r = r;
        this.g = g;
        this.b = b;
    }

    public String lower() {
        return this == BLUE ? "cyan" : name().toLowerCase(Locale.ROOT);
    }

    public static WispColor of(int i) {
        WispColor[] v = values();
        return i < 0 || i >= v.length ? BLUE : v[i];
    }

    /** The colour they chose (cyan until they say otherwise). */
    public static WispColor of(Player p) {
        String s = p.getPersistentData().getString(KEY);
        for (WispColor c : values()) if (c.name().equals(s)) return c;
        return BLUE;
    }

    public static void set(Player p, WispColor c) {
        p.getPersistentData().putString(KEY, c.name());
    }

    /** The colour a word names, or null. */
    public static WispColor word(String w) {
        return switch (w) {
            case "blue", "cyan", "teal", "turquoise", "aqua" -> BLUE;
            case "green" -> GREEN;
            case "red" -> RED;
            case "yellow" -> YELLOW;
            case "orange" -> ORANGE;
            case "black" -> BLACK;
            case "white" -> WHITE;
            case "purple", "violet" -> PURPLE;
            default -> null;
        };
    }

    private static final java.util.List<String> OTHER = java.util.List.of("pink", "brown", "gray", "grey", "gold", "golden", "silver", "magenta", "lime", "rainbow", "maroon", "beige", "indigo", "lavender", "crimson");

    /** Colours it knows nobody can ask for: it says which ones it can be. */
    public static boolean other(String w) {
        return OTHER.contains(w);
    }

    /** Every colour word it knows, the ones it can be first: what a {@code {color}} slot in the phrasebook stands for. */
    public static final java.util.List<String> WORDS;

    static {
        java.util.List<String> w = new java.util.ArrayList<>(java.util.List.of("blue", "cyan", "teal", "turquoise", "aqua", "green", "red", "yellow", "orange", "black", "white", "purple", "violet"));
        w.addAll(OTHER);
        WORDS = java.util.List.copyOf(w);
    }

    public static final String LIST = "cyan, green, red, yellow, orange, black, white or purple";
}
