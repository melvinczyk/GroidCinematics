package com.groid.cinematics.compat.ydtwo;

/** Yazz's Dungeons: The Sequel (only loaded with it installed). So far: the Twisted Warden's armor and its moves. */
public final class YdtwoCompat {
    private YdtwoCompat() {}

    public static void init() {
        com.groid.cinematics.gear.armor.power.Powers.register("twisted", new TwistedPower());
    }
}
