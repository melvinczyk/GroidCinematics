package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * GROID (new, ours): Crown Breaker. For whoever climbs out of his reach (a pillar, a tower, a ledge): he rises level with them, a blade is drawn over them, and
 * he strikes them down to the ground (the Blazing Edict's blade, his royal finisher). Any phase.
 */
public final class CrownBreakerHandler extends PaimonMove {
    private static final int RISE = 10, WARN = 10;
    private static final double RANGE = 4.2D;
    private static final float DAMAGE = 12.0F;
    private Vec3 over = Vec3.ZERO;

    public CrownBreakerHandler(PaimonEntity boss) {
        super(boss, MoveId.CROWN_BREAKER);
    }

    @Override
    protected void begin() {
        this.boss.getNavigation().stop();
        this.boss.setNoGravity(true);
        this.boss.animate(15);
        this.castSound(0.75F);
    }

    @Override
    protected void update() {
        this.boss.getNavigation().stop();
        this.boss.setNoGravity(true);
        LivingEntity t = this.target();
        if (t == null) return;
        if (this.tick < RISE) {                                             // up level with them, at their side
            Vec3 side = PaimonHitboxes.flat(this.boss.position().subtract(t.position()));
            side = side.lengthSqr() < 1.0E-6D ? new Vec3(1, 0, 0) : side.normalize();
            this.commitToward(t.position().add(side.scale(2.4D)).add(0, 1.0D, 0), 1.1D, 0.9D);
            this.boss.face(PaimonHitboxes.flat(t.position().subtract(this.boss.position())));
        }
        if (this.tick == RISE) {
            this.boss.setDeltaMovement(Vec3.ZERO);
            this.over = t.position();
            this.boss.animate(11);
            this.fxAs(MoveId.HEAVENFALL_ARSENAL, 0, this.over.add(0, 5.5D, 0), this.over, 2.6F, WARN + 6, 30);
        }
        if (this.tick > RISE && this.tick < RISE + WARN) this.boss.setDeltaMovement(Vec3.ZERO);
        if (this.tick == RISE + WARN) {                                     // struck down
            this.clearHit();
            this.swipeSound();
            PaimonHitboxes.burst(this.boss, this.over.add(0, 0.8D, 0), RANGE, DAMAGE, this.hit, false);   // a swing: physical
            for (Player p : this.boss.level().getEntitiesOfClass(Player.class, this.boss.getBoundingBox().inflate(RANGE + 2, 4, RANGE + 2), PaimonHitboxes::enemy))
                if (this.hit.contains(p.getUUID())) {
                    p.setDeltaMovement(p.getDeltaMovement().x * 0.2D, -3.0D, p.getDeltaMovement().z * 0.2D);
                    p.hasImpulse = true;
                    p.hurtMarked = true;
                }
            this.fxAs(MoveId.HEAVENFALL_ARSENAL, 2, this.over, this.over, (float) RANGE, 14, 31);
        }
        if (this.tick == RISE + WARN + 4) this.boss.setNoGravity(false);
    }

    @Override
    public void finish() {
        this.boss.setNoGravity(false);
        super.finish();
    }

    @Override
    public boolean recovering() {
        return this.tick >= RISE + WARN + 8;
    }
}
