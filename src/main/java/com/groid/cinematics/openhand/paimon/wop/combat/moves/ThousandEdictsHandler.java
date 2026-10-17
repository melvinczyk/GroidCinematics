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
 * GROID (new, ours; the True Paimon only): Thousand Edicts. Five waves of spears slam down across the arena in a row square to him, each with a lane left open;
 * each spear's place is marked first. The lane moves from wave to wave.
 */
public final class ThousandEdictsHandler extends PaimonMove {
    private static final int WAVES = 5, EVERY = 18, WARN = 14, SPEARS = 11;
    private static final double SPACING = 2.6D, RADIUS = 1.6D;
    private static final float DAMAGE = 11.0F;
    private Vec3 side = new Vec3(1, 0, 0), ahead = new Vec3(0, 0, 1);
    private final List<List<Vec3>> waves = new ArrayList<>();

    public ThousandEdictsHandler(PaimonEntity boss) {
        super(boss, MoveId.THOUSAND_EDICTS);
    }

    @Override
    protected void begin() {
        this.boss.getNavigation().stop();
        this.boss.animate(21);
        this.ahead = this.direction.lengthSqr() < 1.0E-6 ? new Vec3(0, 0, 1) : PaimonHitboxes.flat(this.direction).normalize();
        this.side = new Vec3(-this.ahead.z, 0, this.ahead.x);
        this.castSound(0.65F);
    }

    @Override
    protected void update() {
        this.boss.getNavigation().stop();
        this.boss.setDeltaMovement(Vec3.ZERO);
        int wave = this.tick / EVERY, at = this.tick % EVERY;
        if (wave >= WAVES) return;
        if (at == 0) {
            int lane = (this.seed >>> (wave * 3) & 7) + 1;                  // the open lane, never the edge
            List<Vec3> spears = new ArrayList<>();
            Vec3 row = this.origin.add(this.ahead.scale(6 + wave * 4.5D));
            for (int i = 0; i < SPEARS; i++) {
                if (Math.abs(i - lane) <= 0) continue;
                Vec3 g = this.ground(row.add(this.side.scale((i - SPEARS / 2) * SPACING)));
                spears.add(g);
                this.fxAs(MoveId.HEAVENFALL_ARSENAL, 0, g.add(0, 9, 0), g, 1.4F, WARN + 4, wave * 20 + i);
            }
            this.waves.add(spears);
            this.castSound(0.8F + wave * 0.06F);
        }
        if (at == WARN && wave < this.waves.size()) {
            this.clearHit();
            for (Vec3 g : this.waves.get(wave)) this.burst(g.add(0, 0.6D, 0), RADIUS, DAMAGE);
            this.impact(this.waves.get(wave).get(this.waves.get(wave).size() / 2), 2.0F, false);
        }
    }

    @Override
    public boolean recovering() {
        return this.tick >= WAVES * EVERY - 4;
    }
}
