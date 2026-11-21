package com.groid.cinematics.added.beast;

/**
 * GROID: how much bigger every ported beast (M3H, Unnamed Monster) is than its original: they are meant to be huge. One number scales everything that
 * has a size: the renderer's model scale and shadow, the entity's box, the {@link BeastBody} profile, the {@link BeastParts} zones, the
 * {@link BeastKit} moves' reach and areas and the Unnamed skills' reach clocks. Change it here only.
 */
public final class BeastScale {
    private BeastScale() {}

    public static final float K = 1.0F;   // GROID 0.255: 1.75 -> 1.0 (owner: every beast at its own size for now)

    /** GROID 0.255: a beast drawn at another size than {@link #K} (the owner's call per beast); none now. */
    private static final java.util.Map<Class<?>, Float> OWN = java.util.Map.of();

    /** This beast's scale: everything with a size uses it (renderer, box, body profile, zones, kit reach). */
    public static float of(Class<?> c) {
        return OWN.getOrDefault(c, K);
    }

    public static float of(net.minecraft.world.entity.Entity e) {
        return e == null ? K : of(e.getClass());
    }
}
