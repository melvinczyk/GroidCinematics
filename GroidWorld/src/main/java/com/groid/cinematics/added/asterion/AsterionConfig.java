package com.groid.cinematics.added.asterion;

/** GROID: the few Minotaur settings of Asterion's config, at the mod's own defaults (the Minotaur is killable here: it is a boss, not the maze's unkillable hunter). */
public final class AsterionConfig {
    public static final AsterionConfig INSTANCE = new AsterionConfig();

    public int cellSize = 13;
    public int mazeRadiusCells = 80;
    public int wallHeight = 30;
    public int minotaurStalkDistance = 43;
    public int minotaurApproachDistance = 20;
    public int minotaurEscapeTicks = 2400;
    public int minotaurEscapeDistance = 32;
    public int minotaurDamageMin = 50;
    public int minotaurDamageMax = 70;
    public float minotaurScale = 2.0f;
    public float minotaurPathfindingMultiplier = 64.0f;
    public int minotaurRepathTicks = 20;
    public int minotaurStuckRecoveryTicks = 100;
    public boolean minotaurUnkillable = false;
    public float minotaurHorizontalFov = 105.0f;
    public float minotaurVerticalFov = 70.0f;
    public int minotaurBossPillarCount = 6;
    public float deadSunHeight = 260.0f;
    public float deadSunX = 0.0f;
    public float deadSunZ = 0.0f;

    private AsterionConfig() {}
}
