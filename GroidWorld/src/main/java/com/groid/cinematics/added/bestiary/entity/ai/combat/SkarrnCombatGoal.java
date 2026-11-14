/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.goal.Goal
 *  net.minecraft.world.entity.ai.goal.Goal$Flag
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.pathfinder.BlockPathTypes
 *  net.minecraft.world.level.pathfinder.Path
 */
package com.groid.cinematics.added.bestiary.entity.ai.combat;

import com.groid.cinematics.added.bestiary.entity.SkarrnAction;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.entity.ai.combat.AntlerBoltAttack;
import com.groid.cinematics.added.bestiary.entity.ai.combat.AntlerSweepAttack;
import com.groid.cinematics.added.bestiary.entity.ai.combat.ChargeAttack;
import com.groid.cinematics.added.bestiary.entity.ai.combat.DischargeAttack;
import com.groid.cinematics.added.bestiary.entity.ai.combat.EscapingLightning;
import com.groid.cinematics.added.bestiary.entity.ai.combat.HindKickAttack;
import com.groid.cinematics.added.bestiary.entity.ai.combat.HoofStrikeAttack;
import com.groid.cinematics.added.bestiary.entity.ai.combat.LightningSpearAttack;
import com.groid.cinematics.added.bestiary.entity.ai.combat.PhaseBreakAttack;
import com.groid.cinematics.added.bestiary.entity.ai.combat.SideGoreAttack;
import com.groid.cinematics.added.bestiary.entity.ai.combat.SkarrnAttack;
import com.groid.cinematics.added.bestiary.entity.ai.combat.StompWaveAttack;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Path;

public class SkarrnCombatGoal
extends Goal {
    private final SkarrnEntity mob;
    private final List<SkarrnAttack> attacks;
    private SkarrnAttack current;
    private int breather;
    private int lostTicks;
    private int repathTicks;
    private int direct;
    private final PhaseBreakAttack breakAttack;
    private final EscapingLightning leak;

    public SkarrnCombatGoal(SkarrnEntity mob) {
        this.mob = mob;
        this.attacks = List.of(new AntlerSweepAttack(mob), new HoofStrikeAttack(mob), new StompWaveAttack(mob), new HindKickAttack(mob), new SideGoreAttack(mob), new DischargeAttack(mob), new ChargeAttack(mob), new AntlerBoltAttack(mob), new LightningSpearAttack(mob));
        this.breakAttack = new PhaseBreakAttack(mob);
        this.leak = new EscapingLightning(mob);
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    public boolean canUse() {
        return SkarrnCombatGoal.valid(this.mob.getTarget());
    }

    public boolean canContinueToUse() {
        return SkarrnCombatGoal.valid(this.mob.getTarget());
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    private static boolean valid(LivingEntity t) {
        Player p;
        return t != null && t.isAlive() && (!(t instanceof Player) || !(p = (Player)t).isCreative() && !p.isSpectator());
    }

    public void start() {
        this.breather = 20;
        this.lostTicks = 0;
        this.direct = 0;
        this.mob.setPathfindingMalus(BlockPathTypes.LEAVES, 2.0f);
        if (this.mob.busy() && !this.mob.action().combat()) {
            this.mob.interruptAction();
        }
    }

    public void stop() {
        if (this.current != null) {
            this.current.abort();
        }
        this.current = null;
        this.mob.getNavigation().stop();
        this.mob.setGait(0);
        this.mob.setTarget(null);
        this.mob.setPathfindingMalus(BlockPathTypes.LEAVES, -1.0f);
    }

    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        this.attacks.forEach(SkarrnAttack::coolDown);
        double dist = this.mob.distanceTo((Entity)target);
        if (dist < 4.5) {
            this.mob.pressure += 0.05f;
        }
        int n = this.lostTicks = dist > 40.0 ? this.lostTicks + 1 : 0;
        if (this.lostTicks > 100) {
            this.mob.setTarget(null);
            return;
        }
        this.leak.tick(target);
        if (this.mob.breakDue() && this.current != this.breakAttack && this.mob.onGround()) {
            if (this.current != null) {
                this.current.abort();
            }
            this.current = this.breakAttack;
            this.mob.getNavigation().stop();
            this.breakAttack.start(target);
        }
        if (this.current != null) {
            if (!this.current.tick(target)) {
                this.current = null;
                this.breather = dist < 6.0 ? 4 + this.mob.getRandom().nextInt(8) : 10 + this.mob.getRandom().nextInt(18);
            }
            return;
        }
        SkarrnAction a = this.mob.action();
        if (a.resting()) {
            return;
        }
        this.mob.getLookControl().setLookAt((Entity)target, 6.0f, 30.0f);
        if (this.breather > 0) {
            --this.breather;
        } else {
            SkarrnAttack pick = this.pick(target, dist);
            if (pick != null) {
                this.current = pick;
                this.mob.getNavigation().stop();
                pick.start(target);
                return;
            }
        }
        this.position(target, dist);
    }

    private SkarrnAttack pick(LivingEntity target, double dist) {
        float sum = 0.0f;
        float[] w = new float[this.attacks.size()];
        for (int i = 0; i < w.length; ++i) {
            SkarrnAttack at = this.attacks.get(i);
            if (!at.ready() || !at.canStart(target, dist)) continue;
            w[i] = at.weight(target, dist);
            sum += w[i];
        }
        if (sum <= 0.0f) {
            return null;
        }
        float r = this.mob.getRandom().nextFloat() * sum;
        for (int i = 0; i < w.length; ++i) {
            r -= w[i];
            if (!(w[i] > 0.0f) || !(r <= 0.0f)) continue;
            return this.attacks.get(i);
        }
        return null;
    }

    private void position(LivingEntity target, double dist) {
        if (dist > 4.8) {
            double speed;
            boolean far = dist > 14.0;
            double d = speed = far ? 1.35 : 0.85;
            if (this.direct > 0) {
                --this.direct;
                this.mob.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), speed);
                return;
            }
            if (--this.repathTicks > 0 && !this.mob.getNavigation().isDone()) {
                return;
            }
            this.repathTicks = 10;
            this.mob.setGait(far ? 1 : 0);
            boolean ok = this.mob.getNavigation().moveTo((Entity)target, speed);
            Path path = this.mob.getNavigation().getPath();
            if (!ok || path == null || !path.canReach()) {
                this.mob.getNavigation().stop();
                this.direct = 30;
                this.mob.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), speed);
            }
        } else {
            this.direct = 0;
            this.mob.getNavigation().stop();
            this.mob.setGait(0);
            float want = (float)(Mth.atan2((double)(target.getZ() - this.mob.getZ()), (double)(target.getX() - this.mob.getX())) * 57.2957763671875) - 90.0f;
            float y = Mth.approachDegrees((float)this.mob.getYRot(), (float)want, (float)4.0f);
            this.mob.setYRot(y);
            this.mob.yHeadRot = Mth.approachDegrees((float)this.mob.yHeadRot, (float)want, (float)6.0f);
        }
    }

    public String currentAttack() {
        return this.current == null ? "none" : this.current.name();
    }

    public boolean force(String name) {
        LivingEntity t = this.mob.getTarget();
        if (t == null || this.current != null) {
            return false;
        }
        for (SkarrnAttack at : this.attacks) {
            if (!at.name().equals(name)) continue;
            this.current = at;
            this.mob.getNavigation().stop();
            at.start(t);
            return true;
        }
        return false;
    }
}

