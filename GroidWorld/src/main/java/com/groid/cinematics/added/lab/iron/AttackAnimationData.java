package com.groid.cinematics.added.lab.iron;
/** GROID: Groid World's own stand-in for an Iron's Spellbooks class of the same name (tools/port_lab.py): Travel Optics' lab fights without Iron's. */
public class AttackAnimationData {
    public final int lengthInTicks;
    public final String animationId;
    public final int[] attackTimestamps;

    public AttackAnimationData(int lengthInTicks, String animationId, int... attackTimestamps) {
        this.lengthInTicks = lengthInTicks;
        this.animationId = animationId;
        this.attackTimestamps = attackTimestamps;
    }

    public boolean isSingleHit() { return attackTimestamps.length == 1; }

    public boolean isHitFrame(int tickCount) {
        for (int t : attackTimestamps) if (t == tickCount) return true;
        return false;
    }
}
