package com.groid.cinematics.compat.vzling.wraith.config;

import java.util.function.Supplier;

/** GROID: their config, fixed at its defaults (the legacy model, the squash render mixin and the black hole are not ported). */
public final class AnkaMobsConfig {
    public static final Supplier<Boolean> SQUASH_EFFECT = () -> false;
    public static final Supplier<Boolean> LEGACY_MODEL = () -> false;
    public static final Supplier<Boolean> SLASH_TRAIL = () -> true;
    public static final Supplier<Integer> SLASH_TRAIL_LENGTH = () -> 4;
    public static final Supplier<Integer> SLASH_TRAIL_RETRACT = () -> 1;
    public static final Supplier<Integer> SQUASH_DURATION = () -> 40;
    public static final Supplier<Boolean> SMASH_WARING = () -> true;
    public static final Supplier<Integer> SMASH_WARNING_R = () -> 6;
    public static final Supplier<Integer> SMASH_WARNING_G = () -> 232;
    public static final Supplier<Integer> SMASH_WARNING_B = () -> 248;

    private AnkaMobsConfig() {}
}
