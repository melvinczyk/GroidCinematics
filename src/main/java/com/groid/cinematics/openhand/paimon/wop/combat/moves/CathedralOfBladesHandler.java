package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * GROID (new, ours; the True Paimon's ultimate, once a fight): Cathedral of Blades. Four rings of blades fall about him, each smaller than the last, each with one
 * gap where no blade falls; the gap moves from ring to ring. The ring is marked on the ground before it falls: find the gap and stand in it.
 */
public final class CathedralOfBladesHandler extends PaimonMove {
    private static final int RINGS = 4, EVERY = 34, WARN = 24, BLADES = 14;
    private static final double[] RADIUS = {22, 17, 12, 7};
    private static final float DAMAGE = 16.0F;
    private Vec3 center = Vec3.ZERO;
    private final double[] gap = new double[RINGS];

    public CathedralOfBladesHandler(PaimonEntity boss) {
        super(boss, MoveId.CATHEDRAL_OF_BLADES);
    }

    @Override
    protected void begin() {
        this.boss.getNavigation().stop();
        this.boss.animate(24);
        this.center = this.ground(this.boss.position());
        for (int i = 0; i < RINGS; i++) gap[i] = (this.seed >>> (i * 5) & 31) / 32.0D * Math.PI * 2;
        this.castSound(0.5F);
    }

    @Override
    protected void update() {
        this.boss.getNavigation().stop();
        this.boss.setDeltaMovement(Vec3.ZERO);
        int ring = this.tick / EVERY, at = this.tick % EVERY;
        if (ring >= RINGS) return;
        double r = RADIUS[ring];
        if (at == 0) {                                                      // the ring marked, its blades over it
            for (int i = 0; i < BLADES; i++) {
                double a = this.angle(ring, i);
                if (this.inGap(ring, a)) continue;
                Vec3 g = this.ground(this.center.add(Math.cos(a) * r, 0, Math.sin(a) * r));
                this.fxAs(MoveId.HEAVENBREAKER_RUSH, 3, g.add(0, 12, 0), g.add(0, 0.1D, 0), 1.8F, WARN + 4, ring * 40 + i);
            }
            this.castSound(0.6F + ring * 0.1F);
        }
        if (at == WARN) {                                                   // down
            this.clearHit();
            for (Player p : this.boss.level().getEntitiesOfClass(Player.class, new AABB(this.center, this.center).inflate(r + 2, 6, r + 2), PaimonHitboxes::enemy)) {
                Vec3 d = PaimonHitboxes.flat(p.position().subtract(this.center));
                if (Math.abs(d.length() - r) > 1.9D) continue;
                if (this.inGap(ring, Math.atan2(d.z, d.x))) continue;
                p.hurt(this.boss.damageSources().mobAttack(this.boss), DAMAGE);
                p.setDeltaMovement(0, 0.6D, 0);
                p.hurtMarked = true;
            }
            this.impact(this.center.add(Math.cos(gap[ring] + Math.PI) * r, 0, Math.sin(gap[ring] + Math.PI) * r), 3.0F, ring == RINGS - 1);
        }
    }

    private double angle(int ring, int i) {
        return gap[ring] + (i + 0.5D) * Math.PI * 2 / BLADES;
    }

    /** The gap: two blades' width either side of this ring's gap angle. */
    private boolean inGap(int ring, double a) {
        double d = Math.abs(Math.atan2(Math.sin(a - gap[ring]), Math.cos(a - gap[ring])));
        return d < Math.PI * 2 / BLADES * 1.1D;
    }

    @Override
    public boolean recovering() {
        return this.tick >= RINGS * EVERY - 6;
    }
}
