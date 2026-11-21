package com.groid.cinematics.added.kotm.fx;

import net.minecraft.resources.ResourceLocation;

/**
 * GROID: the colours of the KOTM attack kit. Each has a beam (Alex's Caves' Tremorzilla beams, Ben's Titans' Dagonzilla beams, two turned from the green
 * one), a pulse texture for blasts and waves, and a tint for the white sprites (telegraphs, slashes, glows). Textures: tools/port_kotm_fx.py.
 */
public enum FxPalette {
    GREEN(0x8CFF5A), RED(0xFF4626), VIOLET(0xB878FF), BLUE(0x52C8FF), PINK(0xFF62D6), GOLD(0xFFD54A), ORANGE(0xFF8A2E);

    public final int rgb;
    private final ResourceLocation inner, outer, pulse;
    private final ResourceLocation[] ends;

    FxPalette(int rgb) {
        this.rgb = rgb;
        String n = name().toLowerCase();
        this.inner = tex("beam_" + n + "_inner");
        this.outer = tex("beam_" + n + "_outer");
        this.pulse = tex("pulse_" + n);
        this.ends = new ResourceLocation[]{tex("beam_" + n + "_end_0"), tex("beam_" + n + "_end_1"), tex("beam_" + n + "_end_2")};
    }

    public static ResourceLocation tex(String name) {
        return new ResourceLocation("groidcinematics", "textures/kotm/fx/" + name + ".png");
    }

    public ResourceLocation inner() {
        return inner;
    }

    public ResourceLocation outer() {
        return outer;
    }

    public ResourceLocation pulse() {
        return pulse;
    }

    public ResourceLocation end(int tick) {
        return ends[(tick / 2) % 3];
    }

    public float r() {
        return ((rgb >> 16) & 255) / 255F;
    }

    public float g() {
        return ((rgb >> 8) & 255) / 255F;
    }

    public float b() {
        return (rgb & 255) / 255F;
    }

    public static FxPalette of(int i) {
        FxPalette[] v = values();
        return v[Math.floorMod(i, v.length)];
    }
}
