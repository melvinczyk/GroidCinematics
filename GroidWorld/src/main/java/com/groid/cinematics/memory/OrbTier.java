package com.groid.cinematics.memory;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** The three memory tiers, one per dimension: the rarity of material a clear pays, and the colour of the orb. */
public enum OrbTier {
    ARTIFACT("artifact", Level.OVERWORLD, 0xEC996B),
    HEIRLOOM("heirloom", Level.NETHER, 0xBD2323),
    ESOTERIC("esoteric", Level.END, 0x551097);

    public final String id;
    public final ResourceKey<Level> dimension;
    public final int color;

    OrbTier(String id, ResourceKey<Level> dimension, int color) {
        this.id = id;
        this.dimension = dimension;
        this.color = color;
    }

    /** The tier found in {@code dim}, or null (the orb is only found in the three vanilla dimensions). */
    public static OrbTier of(ResourceKey<Level> dim) {
        for (OrbTier t : values()) if (t.dimension.equals(dim)) return t;
        return null;
    }
}
