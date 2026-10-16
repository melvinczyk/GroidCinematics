package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.world.phys.Vec3;

/**
 * GROID (new, ours): the Throne's Grasp. Second phase, against anyone pulling away: his hands rise, everyone within reach is dragged in to him, then a ring bursts
 * out from where he stands (Kneel's look; the halo and slam clips). Run out of the ring before it breaks, or be in it.
 */
public final class ThroneGraspHandler extends PaimonMove {
    private static final double REACH = 20.0D, RING = 6.5D;
    private static final int PULL_FROM = 8, PULL_TO = 30, BURST = 36;

    public ThroneGraspHandler(PaimonEntity boss) {
        super(boss, MoveId.THRONE_GRASP);
    }

    @Override
    protected void begin() {
        this.boss.getNavigation().stop();
        this.boss.animate(20);
        Vec3 c = this.boss.position();
        this.fxAs(MoveId.KNEEL, 0, c.add(0, 0.1D, 0), c.add(this.direction), (float) REACH, BURST, 7);
        this.castSound(0.55F);
    }

    @Override
    protected void update() {
        this.boss.getNavigation().stop();
        this.boss.setDeltaMovement(Vec3.ZERO);
        Vec3 c = this.boss.position();
        if (this.tick >= PULL_FROM && this.tick <= PULL_TO) this.pull(c, REACH, 0.11D, 0.0D);
        if (this.tick == PULL_TO) {
            this.boss.animate(22);
            this.fxAs(MoveId.KNEEL, 0, c.add(0, 0.1D, 0), c.add(this.direction), (float) RING, BURST - PULL_TO + 2, 8);
        }
        if (this.tick == BURST) {
            this.clearHit();
            this.burst(c, RING, 16.0F);
            this.pushOut(c, RING + 1, 1.8D, 0.6D);
            this.impact(c, (float) RING, true);
        }
    }

    @Override
    public boolean recovering() {
        return this.tick >= BURST + 4;
    }
}
