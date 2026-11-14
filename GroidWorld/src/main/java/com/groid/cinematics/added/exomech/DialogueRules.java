/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.exomech;

public final class DialogueRules {
    public static final int CANCEL = 0;
    public static final int START = 1;
    public static final int VICTORY = 8;
    public static final int ESCAPE = 9;

    private DialogueRules() {
    }

    public static boolean valid(int event) {
        return event >= 0 && event <= 9;
    }

    public static int pages(int event) {
        return event == 8 ? 9 : (DialogueRules.valid(event) && event > 1 ? 1 : 0);
    }

    public static String[] keys(int event, int page) {
        if (page < 0 || page >= DialogueRules.pages(event)) {
            return new String[0];
        }
        if (event == 8) {
            return new String[]{"dialogue.starmech.victory." + (page + 1)};
        }
        if (event == 9) {
            return new String[]{"dialogue.starmech.escape"};
        }
        int count = event == 7 ? 3 : 2;
        String[] keys = new String[count];
        for (int i = 0; i < count; ++i) {
            keys[i] = "dialogue.starmech.phase" + event + "." + (i + 1);
        }
        return keys;
    }

    public static int revealTicks(int glyphs) {
        return 6 + (int)Math.ceil((double)glyphs * 1.15);
    }

    public static int duration(int glyphs) {
        return DialogueRules.revealTicks(glyphs) + Math.max(80, (int)Math.ceil((double)glyphs * 0.8)) + 20;
    }

    public static boolean escaped(double previous, double current, double reach) {
        return previous <= reach && current > reach;
    }
}

