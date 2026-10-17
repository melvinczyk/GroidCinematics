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
 * GROID (new, ours; the True Paimon only): Royal Execution. He marks one player and binds them with a crimson chain that drags them toward him; if the others
 * deal him enough (a twentieth of his life) before it closes, the chain breaks and he staggers. Otherwise the bound one is struck with his finisher.
 */
public final class RoyalExecutionHandler extends PaimonMove {
    private static final int BIND = 10, DRAG_END = 60, STRIKE = 66;
    private LivingEntity bound;
    private float broken;
    private boolean freed;

    public RoyalExecutionHandler(PaimonEntity boss) {
        super(boss, MoveId.ROYAL_EXECUTION);
    }

    @Override
    protected void begin() {
        this.boss.getNavigation().stop();
        this.boss.animate(20);
        this.bound = this.target();
        this.castSound(0.5F);
    }

    @Override
    protected void update() {
        this.boss.getNavigation().stop();
        this.boss.setDeltaMovement(Vec3.ZERO);
        if (this.bound == null || !this.bound.isAlive() || this.freed) return;
        Vec3 from = this.boss.position().add(0, 1.6D, 0), to = this.bound.position().add(0, 1.0D, 0);
        if (this.tick >= BIND && this.tick < DRAG_END && (this.tick - BIND) % 8 == 0)
            this.fxAs(MoveId.CRIMSON_HORIZON, 3, from, to, 0.35F, 10, 70);       // the chain
        if (this.tick >= BIND && this.tick < DRAG_END) {
            Vec3 pull = PaimonHitboxes.flat(this.boss.position().subtract(this.bound.position()));
            if (pull.length() > 2.2D) {
                pull = pull.normalize().scale(0.32D);
                this.bound.setDeltaMovement(pull.x, Math.min(0.1D, this.bound.getDeltaMovement().y), pull.z);
                this.bound.hurtMarked = true;
            }
        }
        if (this.tick == DRAG_END) this.boss.animate(11);
        if (this.tick == STRIKE) {
            this.clearHit();
            this.swipeSound();
            if (this.bound.distanceTo(this.boss) < 5.5D) {
                this.bound.hurt(this.boss.damageSources().mobAttack(this.boss), Math.max(16.0F, this.bound.getMaxHealth() * 0.55F));
                this.bound.setDeltaMovement(0, 1.3D, 0);
                this.bound.hurtMarked = true;
            }
            this.impact(this.bound.position(), 3.0F, true);
        }
    }

    /** Blows from anyone but the bound one count toward breaking the chain (the blow still lands). */
    @Override
    public boolean intercept(LivingEntity attacker, float amount) {
        if (this.freed || this.bound == null || attacker == this.bound || this.tick < BIND || this.tick >= STRIKE) return false;
        this.broken += amount;
        if (this.broken >= this.boss.getMaxHealth() * 0.05F) {
            this.freed = true;
            this.boss.stagger(30);
        }
        return false;
    }

    @Override
    public boolean recovering() {
        return this.freed || this.tick >= STRIKE + 8;
    }
}
