package com.groid.cinematics.added.beast;

/**
 * GROID: how much bigger every ported beast (M3H, Unnamed Monster) is than its original: they are meant to be huge. One number scales everything that
 * has a size: the renderer's model scale and shadow, the entity's box, the {@link BeastBody} profile, the {@link BeastParts} zones, the
 * {@link BeastKit} moves' reach and areas and the Unnamed skills' reach clocks. Change it here only.
 */
public final class BeastScale {
    private BeastScale() {}

    public static final float K = 1.75F;
}
