package com.groid.cinematics.added.asterion;

import com.groid.cinematics.added.asterion.AsterionConfig;
import net.minecraft.util.Mth;

public enum GreekRune {
    ALPHA("Alpha", "\u0391"),
    BETA("Beta", "\u0392"),
    GAMMA("Gamma", "\u0393"),
    DELTA("Delta", "\u0394"),
    EPSILON("Epsilon", "\u0395"),
    ZETA("Zeta", "\u0396"),
    ETA("Eta", "\u0397"),
    THETA("Theta", "\u0398"),
    IOTA("Iota", "\u0399"),
    KAPPA("Kappa", "\u039a"),
    LAMBDA("Lambda", "\u039b"),
    MU("Mu", "\u039c"),
    NU("Nu", "\u039d"),
    XI("Xi", "\u039e"),
    OMICRON("Omicron", "\u039f"),
    PI("Pi", "\u03a0"),
    RHO("Rho", "\u03a1"),
    SIGMA("Sigma", "\u03a3"),
    TAU("Tau", "\u03a4"),
    UPSILON("Upsilon", "\u03a5"),
    PHI("Phi", "\u03a6"),
    CHI("Chi", "\u03a7"),
    PSI("Psi", "\u03a8"),
    OMEGA("Omega", "\u03a9");

    private static final GreekRune[] ORDERED;
    private final String displayName;
    private final String glyph;

    private GreekRune(String displayName, String glyph) {
        this.displayName = displayName;
        this.glyph = glyph;
    }

    public String displayName() {
        return this.displayName;
    }

    public String glyph() {
        return this.glyph;
    }

    public int layer() {
        return this.ordinal();
    }

    public static GreekRune forRadius(double x, double z) {
        AsterionConfig config = AsterionConfig.INSTANCE;
        double outerRadius = (double)config.mazeRadiusCells * (double)config.cellSize;
        double radius = Math.max(Math.abs(x), Math.abs(z));
        double inward = 1.0 - Mth.clamp((double)(radius / Math.max(1.0, outerRadius)), (double)0.0, (double)1.0);
        int layer = Math.min(ORDERED.length - 1, Mth.floor((double)(inward * (double)ORDERED.length)));
        return ORDERED[layer];
    }

    public GreekRune previous() {
        return ORDERED[Math.max(0, this.ordinal() - 1)];
    }

    public GreekRune next() {
        return ORDERED[Math.min(ORDERED.length - 1, this.ordinal() + 1)];
    }

    static {
        ORDERED = GreekRune.values();
    }
}

