package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * GROID (new, ours): Severing Steps. Against someone keeping their distance: three times he is gone and stands at their side, a different side each time, the
 * cleave drawn before it lands (his Royal Cleave's look and clips). Built on his own move framework.
 */
public final class SeveringStepsHandler extends PaimonMove {
    private static final int STEP = 16, WARN = 8, STEPS = 3;
    private static final double RANGE = 6.2D, HALF = Math.toRadians(70.0D);
    private static final float DAMAGE = 10.0F;
    private Vec3 facing = new Vec3(0, 0, 1);

    public SeveringStepsHandler(PaimonEntity boss) {
        super(boss, MoveId.SEVERING_STEPS);
    }

    @Override
    protected void begin() {
        this.boss.getNavigation().stop();
        this.boss.animate(9);
    }

    @Override
    protected void update() {
        this.boss.getNavigation().stop();
        this.boss.setDeltaMovement(Vec3.ZERO);
        int step = this.tick / STEP, at = this.tick % STEP;
        if (step >= STEPS) return;
        if (at == 0) {                                                      // gone, and at your side
            LivingEntity t = this.target();
            if (t == null) return;
            Vec3 target = this.ground(t.position().add(t.getDeltaMovement().scale(6)));
            double angle = (this.seed & 7) * 0.9D + step * 2.1D;
            Vec3 side = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            this.boss.mobility().teleportReposition(target.add(side.scale(3.0D)), this.seed ^ step * 7919);
            this.facing = PaimonHitboxes.flat(target.subtract(this.boss.position()));
            if (this.facing.lengthSqr() < 1.0E-8D) this.facing = new Vec3(0, 0, 1);
            this.facing = this.facing.normalize();
            this.boss.face(this.facing);
            this.boss.animate(step % 2 == 0 ? 10 : 9);
            this.castSound(0.7F + step * 0.08F);
            this.fxAs(MoveId.ROYAL_CLEAVE_CHAIN, 0, this.boss.position().add(0, 1.1D, 0), this.boss.position().add(this.facing.scale(RANGE)).add(0, 1.1D, 0), (float) RANGE, WARN + 4, 50 + step);
        }
        if (at == WARN) {                                                   // the cut
            this.clearHit();
            this.swipeSound();
            if (step == STEPS - 1) this.boss.animate(11);
            PaimonHitboxes.arc(this.boss, this.boss.position(), this.facing, RANGE, HALF, step == STEPS - 1 ? DAMAGE * 1.4F : DAMAGE, this.hit);
            this.fxAs(MoveId.ROYAL_CLEAVE_CHAIN, 1, this.boss.position().add(0, 1.16D, 0), this.boss.position().add(this.facing.scale(RANGE)).add(0, 1.16D, 0), (float) RANGE, 14, 60 + step);
            for (Player p : this.boss.level().getEntitiesOfClass(Player.class, this.boss.getBoundingBox().inflate(RANGE + 1, 3, RANGE + 1), PaimonHitboxes::enemy))
                if (this.hit.contains(p.getUUID())) {
                    p.setDeltaMovement(this.facing.x * 1.4D, 0.45D, this.facing.z * 1.4D);
                    p.hasImpulse = true;
                    p.hurtMarked = true;
                }
        }
    }


    @Override
    public boolean recovering() {
        return this.tick >= STEP * STEPS - 4;
    }
}
