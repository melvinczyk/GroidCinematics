package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * GROID (new, ours): the Thousand-Facet Cut, Severing Steps in his second shape. Five times, quicker, he is at your side and cuts (Royal Cleave's look), and
 * every cut leaves its line on the floor behind it, which bursts a moment later (Crimson Horizon's look). Dodge the cut, then get off its line.
 */
public final class FacetCutHandler extends PaimonMove {
    private static final int STEP = 11, WARN = 6, STEPS = 5, LINE = 12;
    private static final double RANGE = 6.4D, HALF = Math.toRadians(72.0D), LENGTH = 15.0D;
    private static final float DAMAGE = 9.0F, LINE_DAMAGE = 8.0F;
    private Vec3 facing = new Vec3(0, 0, 1);
    private final List<Line> lines = new ArrayList<>();

    private record Line(Vec3 from, Vec3 to, int at) {}

    public FacetCutHandler(PaimonEntity boss) {
        super(boss, MoveId.FACET_CUT);
        this.duration = STEPS * STEP + LINE + 4;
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
        if (step < STEPS && at == 0) {                                      // gone, and at your side
            LivingEntity t = this.target();
            if (t != null) {
                Vec3 target = this.ground(t.position().add(t.getDeltaMovement().scale(5)));
                double angle = (this.seed & 7) * 0.9D + step * 2.4D;
                Vec3 side = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                this.boss.mobility().teleportReposition(target.add(side.scale(3.0D)), this.seed ^ step * 7919);
                this.facing = PaimonHitboxes.flat(target.subtract(this.boss.position()));
                this.boss.face(this.facing);
                this.boss.animate(step % 2 == 0 ? 10 : 9);
                this.castSound(0.8F + step * 0.07F);
                this.fxAs(MoveId.ROYAL_CLEAVE_CHAIN, 0, this.boss.position().add(0, 1.1D, 0), this.boss.position().add(this.facing.scale(RANGE)).add(0, 1.1D, 0), (float) RANGE, WARN + 4, 70 + step);
            }
        }
        if (step < STEPS && at == WARN) {                                   // the cut, and its line laid down
            this.clearHit();
            this.swipeSound();
            if (step == STEPS - 1) this.boss.animate(11);
            PaimonHitboxes.arc(this.boss, this.boss.position(), this.facing, RANGE, HALF, step == STEPS - 1 ? DAMAGE * 1.4F : DAMAGE, this.hit);
            Vec3 c = this.boss.position();
            this.fxAs(MoveId.ROYAL_CLEAVE_CHAIN, 1, c.add(0, 1.16D, 0), c.add(this.facing.scale(RANGE)).add(0, 1.16D, 0), (float) RANGE, 14, 80 + step);
            Vec3 from = this.ground(c.subtract(this.facing.scale(2))), to = this.ground(c.add(this.facing.scale(LENGTH)));
            this.fxAs(MoveId.CRIMSON_HORIZON, 1, from, to, 1.1F, LINE + 2, 90 + step);
            this.lines.add(new Line(from, to, this.tick + LINE));
        }
        for (Line l : this.lines) {
            if (l.at() != this.tick) continue;
            this.clearHit();
            this.capsule(l.from().add(0, 0.9D, 0), l.to().add(0, 0.9D, 0), 1.3D, LINE_DAMAGE);
            this.fxAs(MoveId.CRIMSON_HORIZON, 3, l.from().add(0, 0.6D, 0), l.to().add(0, 0.6D, 0), 0.45F, 10, l.at());
            this.fxAs(MoveId.CRIMSON_HORIZON, 2, l.to(), l.to(), 2.6F, 12, l.at() + 1);
        }
        this.lines.removeIf(l -> l.at() < this.tick);
    }

    @Override
    public boolean recovering() {
        return this.tick >= STEPS * STEP - 3;
    }
}
