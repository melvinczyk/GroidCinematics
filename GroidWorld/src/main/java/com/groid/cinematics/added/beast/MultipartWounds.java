package com.groid.cinematics.added.beast;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: part breaks for a beast whose hit boxes are not {@link BeastParts} zones (the Kraken's Anthology multipart boxes, King Gumborah's own boxes):
 * every blow that lands on a box counts to it as wound points; a box that takes its share of the beast's health breaks once, drops its part to
 * whoever hurt the beast last (the part carries the model's bones as its icon) and mends after {@link #MEND} ticks. Wounds fade when a box is left
 * alone. No behaviour changes: the box only pays out (docs/proposals/ENDGAME_REWARDS.md section 16).
 */
public final class MultipartWounds {
    public static final int MEND = 1200, CALM = 200;

    private final Mob mob;
    private final String[] names;
    private final String[][] bones;
    private final float[] pool;   // the share of the beast's health a box takes before it breaks (0: never)
    private final float[] wound;
    private final int[] brokenUntil, lastHit;

    public MultipartWounds(Mob mob, String[] names, String[][] bones, float[] pool) {
        this.mob = mob;
        this.names = names;
        this.bones = bones;
        this.pool = pool;
        this.wound = new float[names.length];
        this.brokenUntil = new int[names.length];
        this.lastHit = new int[names.length];
    }

    public int size() {
        return this.names.length;
    }

    public String name(int i) {
        return this.names[i];
    }

    public boolean broken(int i) {
        return this.mob.tickCount < this.brokenUntil[i];
    }

    /** Server: a blow of {@code dealt} health landed on box {@code i}. Returns true if it broke the box. */
    public boolean hit(int i, float dealt) {
        if (i < 0 || i >= this.names.length || dealt <= 0 || this.mob.level().isClientSide() || this.pool[i] <= 0 || this.broken(i)) return false;
        int now = this.mob.tickCount;
        if (now - this.lastHit[i] > CALM) this.wound[i] = Math.max(0, this.wound[i] - (now - this.lastHit[i] - CALM) * 0.002F * this.pool[i] * this.mob.getMaxHealth());
        this.lastHit[i] = now;
        this.wound[i] += dealt;
        if (this.wound[i] < this.pool[i] * this.mob.getMaxHealth()) return false;
        this.wound[i] = 0;
        this.brokenUntil[i] = now + MEND;
        if (this.mob.level() instanceof ServerLevel level) {
            Vec3 at = this.mob.position().add(0, this.mob.getBbHeight() * 0.5, 0);
            BeastBreaks.gush(level, at);
        }
        BeastLoot.partBroken(this.mob, new BeastParts.Spec(this.names[i], BeastParts.Zone.NORMAL, 0, List.of(this.bones[i])), this.mob.getLastHurtByMob());
        return true;
    }
}
