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
 * GROID (new, ours; the True Paimon's ultimate, once a fight): Black Sun Eclipse. His black sun rises over the arena and swells, dragging everyone toward the
 * ground beneath it; four obsidian blades stand in the ground around it. When it collapses, only those with a blade between them and the sun are spared.
 */
public final class BlackSunEclipseHandler extends PaimonMove {
    private static final int RISE = 20, COLLAPSE = 150;
    private static final double HEIGHT = 16.0D, REACH = 28.0D, COVER = 1.4D;
    private Vec3 center = Vec3.ZERO, sun = Vec3.ZERO;
    private final List<Vec3> blades = new ArrayList<>();

    public BlackSunEclipseHandler(PaimonEntity boss) {
        super(boss, MoveId.BLACK_SUN_ECLIPSE);
    }

    @Override
    protected void begin() {
        this.boss.getNavigation().stop();
        this.boss.animate(24);
        this.center = this.ground(this.boss.position());
        this.sun = this.center.add(0, HEIGHT, 0);
        this.fxSeed(MoveId.BLACK_SUN_COLLAPSE, 4, this.sun, this.center, 9.0F, COLLAPSE + 4, 9100);
        for (int i = 0; i < 4; i++) {                                       // the cover: four blades in the ground about it
            double a = i * Math.PI / 2 + (this.seed & 15) * 0.1D;
            Vec3 at = this.ground(this.center.add(Math.cos(a) * 11, 0, Math.sin(a) * 11));
            this.blades.add(at);
            this.fxAs(MoveId.HEAVENBREAKER_RUSH, 0, at.add(0, 3.0D, 0), at, 2.2F, COLLAPSE + 10, 400 + i);
        }
        this.castSound(0.45F);
    }

    @Override
    protected void update() {
        this.boss.getNavigation().stop();
        this.boss.setDeltaMovement(Vec3.ZERO);
        if (this.tick > RISE && this.tick < COLLAPSE) this.pull(this.center, REACH, 0.06D + 0.08D * this.tick / COLLAPSE, 0.0D);
        if (this.tick == COLLAPSE) {
            this.fxSeed(MoveId.BLACK_SUN_COLLAPSE, 2, this.center, this.center, (float) REACH * 0.5F, 60, 9300);
            this.impact(this.center, 12.0F, true);
            for (Player p : this.boss.level().getEntitiesOfClass(Player.class, new AABB(this.center, this.center).inflate(REACH, 12, REACH), PaimonHitboxes::enemy))
                if (!this.covered(p.position())) {
                    p.hurt(this.boss.damageSources().mobAttack(this.boss), Math.max(18.0F, p.getMaxHealth() * 0.7F));
                    Vec3 away = PaimonHitboxes.flat(p.position().subtract(this.center));
                    p.setDeltaMovement(away.lengthSqr() < 1.0E-6 ? 0 : away.normalize().x * 2, 1.0D, away.lengthSqr() < 1.0E-6 ? 0 : away.normalize().z * 2);
                    p.hurtMarked = true;
                }
        }
    }

    /** A blade stands between the sun's foot and this point (within reach of the line from the centre, on the far side of the blade). */
    private boolean covered(Vec3 p) {
        Vec3 to = PaimonHitboxes.flat(p.subtract(this.center));
        double d = to.length();
        if (d < 1.0E-3D) return false;
        Vec3 dir = to.scale(1 / d);
        for (Vec3 b : this.blades) {
            Vec3 bb = PaimonHitboxes.flat(b.subtract(this.center));
            double along = bb.dot(dir);
            if (along <= 0 || along > d) continue;
            if (bb.subtract(dir.scale(along)).length() <= COVER) return true;
        }
        return false;
    }

    @Override
    public boolean recovering() {
        return this.tick >= COLLAPSE + 12;
    }
}
