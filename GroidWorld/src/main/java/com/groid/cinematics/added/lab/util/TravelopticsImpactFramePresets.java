/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.lab.util;

import com.groid.cinematics.added.lab.network.ImpactFramePacket;
import java.util.List;

public class TravelopticsImpactFramePresets {
    public static final int[] NATURE_SHADOWS = new int[]{67072, 202506, 668678};
    public static final int[] NATURE_TONES = new int[]{404483, 404483, 938504, 1407244, 1031680, 7591680, 9240328};
    public static final int[] FIRE_SHADOWS = new int[]{655872, 1967617, 4000257};
    public static final int[] FIRE_TONES = new int[]{1967617, 4000257, 8261378, 10955266, 14042880, 16746269, 16758332};
    public static final int[] AQUA_SHADOWS = new int[]{67599, 267295, 470082};
    public static final int[] AQUA_TONES = new int[]{335923, 335923, 672608, 1338778, 2724809, 5745885, 7787510};
    public static final int[] ENDER_SHADOWS = new int[]{327689, 1114655, 1900866};
    public static final int[] ENDER_TONES = new int[]{2818910, 3211376, 5571522, 8526335, 10313705, 11498235, 13674751};
    public static final int[] MONOCHROME_SHADOWS = new int[]{197379, 657930, 0x141414};
    public static final int[] MONOCHROME_TONES = new int[]{0x1C1C1C, 0x1C1C1C, 0x353535, 0x4F4F4F, 0x757575, 0xA1A1A1, 0xC4C4C4};

    private TravelopticsImpactFramePresets() {
    }

    public static List<ImpactFramePacket.Frame> sequence(int[] shadows, int[] tones) {
        return List.of(ImpactFramePacket.Frame.of(tones[1], shadows[0]).threshold(0.76f).colorBleed(0.3f).aberration(0.3f).streak(0.05f).effectMix(0.55f), ImpactFramePacket.Frame.of(tones[3], shadows[1]).threshold(0.66f).softness(0.0f).colorBleed(0.25f).streak(0.15f), ImpactFramePacket.Frame.of(tones[4], shadows[1]).threshold(0.62f).softness(0.0f).colorBleed(0.25f).streak(0.2f), ImpactFramePacket.Frame.of(0xA6A6A6, 263172).threshold(0.58f).softness(0.0f).streak(0.44f), ImpactFramePacket.Frame.of(shadows[2], tones[5]).threshold(0.42f).softness(0.06f).colorBleed(0.45f).streak(0.2f), ImpactFramePacket.Frame.of(shadows[1], tones[6]).threshold(0.34f).softness(0.08f).colorBleed(0.5f).aberration(0.35f).streak(0.3f), ImpactFramePacket.Frame.of(tones[2], tones[6]).threshold(0.2f).softness(0.35f).colorBleed(0.4f).effectMix(0.5f));
    }

    public static List<ImpactFramePacket.Frame> sequenceShorter(int[] shadows, int[] tones) {
        return List.of(ImpactFramePacket.Frame.of(tones[4], shadows[1]).threshold(0.66f).softness(0.0f).colorBleed(0.3f).streak(0.15f), ImpactFramePacket.Frame.of(0xA6A6A6, 263172).threshold(0.58f).softness(0.0f).streak(0.44f), ImpactFramePacket.Frame.of(shadows[1], tones[6]).threshold(0.34f).softness(0.08f).colorBleed(0.5f).aberration(0.35f).streak(0.3f), ImpactFramePacket.Frame.of(tones[2], tones[6]).threshold(0.2f).softness(0.35f).colorBleed(0.4f).effectMix(0.5f));
    }
}

