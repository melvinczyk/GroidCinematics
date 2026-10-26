package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.world.phys.Vec3;

/**
 * GROID (new, ours): Starfall Chain. Second phase: he rises out of reach, and three times a falling blade marks where you stand and he comes down on it
 * (the Heavenbreaker's falling blade and marker, his comet clips). Keep moving: each mark is laid where you are, then struck a moment later.
 */
public final class StarfallChainHandler extends PaimonMove {
    private static final int RISE = 12, DIVE = 22, DIVES = 3, MARK = 12;
    private static final double HEIGHT = 9.0D, RADIUS = 3.6D;
    private static final float DAMAGE = 13.0F;
    private Vec3 mark = Vec3.ZERO;

    public StarfallChainHandler(PaimonEntity boss) {
        super(boss, MoveId.STARFALL_CHAIN);
    }

    @Override
    protected void begin() {
        this.boss.getNavigation().stop();
        this.boss.setNoGravity(true);
        this.boss.animate(15);
        this.fxAs(MoveId.SERAPHIC_COMET, 4, this.boss.position().add(0, 1.1D, 0), this.boss.position().add(0, HEIGHT, 0), 2.0F, RISE + 6, 10);
        this.castSound(0.6F);
    }

    @Override
    protected void update() {
        this.boss.getNavigation().stop();
        this.boss.setNoGravity(true);
        if (this.tick < RISE) {
            this.commitToward(this.origin.add(0, HEIGHT, 0), 0.7D, 0.8D);
            return;
        }
        int n = (this.tick - RISE) / DIVE, at = (this.tick - RISE) % DIVE;
        if (n >= DIVES) {
            if (this.tick == RISE + DIVES * DIVE) this.boss.setNoGravity(false);
            return;
        }
        if (at == 0) {                                                      // the mark: a blade falls toward where you are
            this.mark = this.ground(this.predictedTarget(0.45D));
            this.boss.animate(15);
            this.boss.teleportTo(this.mark.x, this.mark.y + HEIGHT, this.mark.z);
            this.fxAs(MoveId.HEAVENBREAKER_RUSH, 3, this.mark.add(0, HEIGHT + 2, 0), this.mark.add(0, 0.1D, 0), (float) RADIUS, MARK + 4, 20 + n);
        }
        if (at > 0 && at < MARK) this.boss.setDeltaMovement(0, 0.02D, 0);  // hangs over it
        if (at == MARK) {                                                   // down
            this.boss.animate(16);
            this.boss.setDeltaMovement(0, -3.2D, 0);
        }
        if (at == MARK + 3) {
            this.boss.teleportTo(this.mark.x, this.mark.y + 0.2D, this.mark.z);
            this.clearHit();
            this.burst(this.mark.add(0, 0.6D, 0), RADIUS, n == DIVES - 1 ? DAMAGE * 1.3F : DAMAGE);
            this.launch(this.mark, RADIUS, 0.7D);
            this.impact(this.mark, (float) RADIUS, n == DIVES - 1);
        }
        if (at == MARK + 6 && n < DIVES - 1) this.commitToward(this.mark.add(0, HEIGHT, 0), 1.2D, 1.2D);
    }

    @Override
    public void finish() {
        this.boss.setNoGravity(false);
        super.finish();
    }

    @Override
    public boolean recovering() {
        return this.tick >= RISE + DIVES * DIVE - 4;
    }
}
