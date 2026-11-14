/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.tags.BlockTags
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.ai.goal.Goal
 *  net.minecraft.world.entity.ai.goal.Goal$Flag
 *  net.minecraft.world.entity.ai.util.DefaultRandomPos
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.entity.ai;

import com.groid.cinematics.added.bestiary.entity.SkarrnAction;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class DeerBehaviorGoal
extends Goal {
    private final SkarrnEntity mob;
    private Mood mood = Mood.FORAGE;
    private int moodTicks = 2400;
    private int pause = 40;
    private boolean moving;
    private Player threat;
    private int alertCooldown;
    private int alertRounds;
    private int restStage;
    private boolean warned;
    private float faceYaw = Float.NaN;
    private int faceTicks;
    private Vec3 gaze;
    private int gazeTicks;

    public DeerBehaviorGoal(SkarrnEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    public Mood mood() {
        return this.mood;
    }

    public boolean canUse() {
        return this.mob.getTarget() == null;
    }

    public boolean canContinueToUse() {
        return this.mob.getTarget() == null;
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public void stop() {
        if (this.mob.busy()) {
            this.mob.interruptAction();
        }
        this.mob.getNavigation().stop();
        this.mob.setGait(0);
        this.moving = false;
    }

    public void tick() {
        Player p;
        if (this.alertCooldown > 0) {
            --this.alertCooldown;
        }
        --this.moodTicks;
        SkarrnAction a = this.mob.action();
        if (this.faceTicks > 0 && !Float.isNaN(this.faceYaw)) {
            --this.faceTicks;
            float y = Mth.approachDegrees((float)this.mob.getYRot(), (float)this.faceYaw, (float)3.5f);
            this.mob.setYRot(y);
            this.mob.yHeadRot = y;
        }
        if (this.threat != null && a.watching()) {
            this.mob.getLookControl().setLookAt((Entity)this.threat, 6.0f, 30.0f);
        }
        if ((p = this.sense(a)) != null && this.mood != Mood.ALERT && this.mood != Mood.FLEE && this.alertCooldown <= 0 && a != SkarrnAction.STAND_UP) {
            this.threat = p;
            this.mood = Mood.ALERT;
            this.alertRounds = 0;
            this.moving = false;
            this.mob.getNavigation().stop();
            this.mob.setGait(0);
            if (a != SkarrnAction.NONE) {
                this.mob.interruptAction();
            }
            this.pause = 0;
            return;
        }
        if (a != SkarrnAction.NONE) {
            return;
        }
        this.lookAbout();
        if (this.moving) {
            if (!this.mob.getNavigation().isDone()) {
                return;
            }
            this.moving = false;
            this.mob.setGait(0);
            this.arrived();
            return;
        }
        if (this.pause > 0) {
            --this.pause;
            return;
        }
        switch (this.mood) {
            case FORAGE: {
                this.forage();
                break;
            }
            case REST: {
                this.rest();
                break;
            }
            case ALERT: 
            case FLEE: {
                this.alert();
            }
        }
    }

    private Player sense(SkarrnAction a) {
        double range = a == SkarrnAction.LYING || a == SkarrnAction.LIE_DOWN ? 9.0 : 14.0;
        Player p = this.mob.level().getNearestPlayer((Entity)this.mob, range);
        if (p == null || p.isSpectator() || !this.mob.hasLineOfSight((Entity)p)) {
            return null;
        }
        return p;
    }

    private void forage() {
        if (this.moodTicks <= 0) {
            this.mood = Mood.REST;
            this.restStage = 0;
            this.rest();
            return;
        }
        RandomSource rnd = this.mob.getRandom();
        BlockPos near = this.findLeaves(1.5, 3.8);
        BlockPos far = near == null ? this.findLeaves(4.0, 12.0) : null;
        boolean grass = this.grassAhead();
        float[] fArray = new float[10];
        fArray[0] = near != null ? 8.0f : 0.0f;
        float f = fArray[1] = far != null ? 5.0f : 0.0f;
        fArray[2] = grass ? (near == null ? 2.5f : 0.6f) : 0.0f;
        fArray[3] = 3.0f;
        fArray[4] = 3.0f;
        fArray[5] = 2.0f;
        fArray[6] = 1.2f;
        fArray[7] = 1.0f;
        fArray[8] = 1.2f;
        fArray[9] = 0.8f;
        float[] w = fArray;
        int pick = this.weighted(w);
        switch (pick) {
            case 0: {
                this.face(Vec3.atCenterOf((Vec3i)near));
                float off = Math.abs(Mth.wrapDegrees((float)(this.faceYaw - this.mob.yBodyRot)));
                if (off > 20.0f) {
                    this.pause = (int)(off / 3.5f) + 12;
                    return;
                }
                DeerBehaviorGoal.play(this.mob, SkarrnAction.BROWSE, Mth.clamp((int)(near.getY() - this.mob.getBlockY()), (int)1, (int)5));
                break;
            }
            case 1: {
                Vec3 leaf = Vec3.atCenterOf((Vec3i)far);
                Vec3 dir = this.mob.position().subtract(leaf).multiply(1.0, 0.0, 1.0).normalize();
                Vec3 spot = leaf.add(dir.scale(2.6));
                this.walkTo(spot, 0.72, 0);
                break;
            }
            case 2: {
                DeerBehaviorGoal.play(this.mob, SkarrnAction.GRAZE, 0);
                break;
            }
            case 3: {
                DeerBehaviorGoal.play(this.mob, SkarrnAction.VIGIL, 0);
                break;
            }
            case 4: {
                Vec3 to = DefaultRandomPos.getPos((PathfinderMob)this.mob, (int)7, (int)2);
                if (to == null) break;
                this.walkTo(to, 0.72, 0);
                break;
            }
            case 5: {
                this.pause = 40 + rnd.nextInt(80);
                break;
            }
            case 6: {
                DeerBehaviorGoal.play(this.mob, SkarrnAction.SHAKE_HEAD, 0);
                break;
            }
            case 7: {
                DeerBehaviorGoal.play(this.mob, SkarrnAction.GROOM, 0);
                break;
            }
            case 8: {
                DeerBehaviorGoal.play(this.mob, SkarrnAction.SNIFF_GROUND, 0);
                break;
            }
            default: {
                DeerBehaviorGoal.play(this.mob, SkarrnAction.SNIFF_AIR, 0);
            }
        }
        if (this.pause == 0) {
            this.pause = 8 + rnd.nextInt(30);
        }
    }

    private void rest() {
        RandomSource rnd = this.mob.getRandom();
        switch (this.restStage++) {
            case 0: {
                DeerBehaviorGoal.play(this.mob, SkarrnAction.LIE_DOWN, 0);
                break;
            }
            case 1: {
                if (!(rnd.nextFloat() < 0.6f)) break;
                DeerBehaviorGoal.play(this.mob, SkarrnAction.STRETCH, 0);
                break;
            }
            case 2: {
                if (!(rnd.nextFloat() < 0.35f)) break;
                DeerBehaviorGoal.play(this.mob, SkarrnAction.SHAKE_BODY, 0);
                break;
            }
            default: {
                this.mood = Mood.FORAGE;
                this.moodTicks = 2400 + rnd.nextInt(3600);
            }
        }
        this.pause = 6 + rnd.nextInt(14);
    }

    private void alert() {
        RandomSource rnd = this.mob.getRandom();
        if (this.threat == null || !this.threat.isAlive() || this.threat.isSpectator() || this.mob.distanceTo((Entity)this.threat) > 22.0f) {
            this.calm(300);
            return;
        }
        float d = this.mob.distanceTo((Entity)this.threat);
        this.face(this.threat.position());
        if (this.warned && d < 6.5f && !this.threat.isCreative()) {
            this.mob.setTarget((LivingEntity)this.threat);
            return;
        }
        if (d < 4.5f && rnd.nextFloat() < 0.6f) {
            DeerBehaviorGoal.play(this.mob, SkarrnAction.REAR, 0);
            this.warned = true;
            ++this.alertRounds;
            this.pause = 4;
            return;
        }
        if (d < 7.5f) {
            this.flee();
            return;
        }
        if (this.alertRounds >= 4) {
            this.calm(1200);
            return;
        }
        switch (this.alertRounds++) {
            case 0: {
                DeerBehaviorGoal.play(this.mob, SkarrnAction.VIGIL, 1);
                break;
            }
            case 1: {
                DeerBehaviorGoal.play(this.mob, rnd.nextBoolean() ? SkarrnAction.BOB : SkarrnAction.VIGIL, 0);
                break;
            }
            case 2: {
                DeerBehaviorGoal.play(this.mob, d < 12.0f ? SkarrnAction.STAMP : SkarrnAction.SNIFF_AIR, 0);
                break;
            }
            default: {
                DeerBehaviorGoal.play(this.mob, SkarrnAction.VIGIL, 0);
            }
        }
        this.pause = 2 + rnd.nextInt(8);
    }

    private void flee() {
        Vec3 to = DefaultRandomPos.getPosAway((PathfinderMob)this.mob, (int)24, (int)8, (Vec3)this.threat.position());
        if (to == null) {
            DeerBehaviorGoal.play(this.mob, SkarrnAction.REAR, 0);
            return;
        }
        this.mood = Mood.FLEE;
        this.walkTo(to, 1.35, 1);
    }

    private void calm(int cooldown) {
        this.mood = Mood.FORAGE;
        this.warned = false;
        this.alertCooldown = cooldown;
        this.threat = null;
        if (this.moodTicks < 600) {
            this.moodTicks = 600 + this.mob.getRandom().nextInt(1200);
        }
        this.pause = 20;
    }

    private void arrived() {
        if (this.mood == Mood.FLEE) {
            this.mood = Mood.ALERT;
            this.alertRounds = 2;
            if (this.threat != null) {
                this.face(this.threat.position());
            }
            DeerBehaviorGoal.play(this.mob, SkarrnAction.VIGIL, 0);
            this.pause = 4;
        } else {
            this.pause = 10 + this.mob.getRandom().nextInt(30);
        }
    }

    private void lookAbout() {
        if (--this.gazeTicks <= 0) {
            RandomSource rnd = this.mob.getRandom();
            Player p = this.mob.level().getNearestPlayer((Entity)this.mob, 24.0);
            if (p != null && !p.isSpectator() && rnd.nextFloat() < 0.5f) {
                this.gaze = p.getEyePosition();
            } else if (rnd.nextFloat() < 0.6f) {
                float yaw = this.mob.yBodyRot + (rnd.nextFloat() - 0.5f) * 110.0f;
                this.gaze = this.mob.getEyePosition().add((double)(-Mth.sin((float)(yaw * ((float)Math.PI / 180))) * 8.0f), (double)(rnd.nextFloat() * 2.0f) - 1.5, (double)(Mth.cos((float)(yaw * ((float)Math.PI / 180))) * 8.0f));
            } else {
                this.gaze = null;
            }
            this.gazeTicks = 40 + rnd.nextInt(80);
        }
        if (this.gaze != null && !this.moving) {
            this.mob.getLookControl().setLookAt(this.gaze.x, this.gaze.y, this.gaze.z, 4.0f, 20.0f);
        }
    }

    private void walkTo(Vec3 to, double speed, int gait) {
        if (this.mob.getNavigation().moveTo(to.x, to.y, to.z, speed)) {
            this.moving = true;
            this.mob.setGait(gait);
        }
    }

    private void face(Vec3 p) {
        this.faceYaw = (float)(Mth.atan2((double)(p.z - this.mob.getZ()), (double)(p.x - this.mob.getX())) * 57.2957763671875) - 90.0f;
        this.faceTicks = 60;
    }

    private int weighted(float[] w) {
        float sum = 0.0f;
        for (float f : w) {
            sum += f;
        }
        float r = this.mob.getRandom().nextFloat() * sum;
        for (int i = 0; i < w.length; ++i) {
            r -= w[i];
            if (!(w[i] > 0.0f) || !(r < 0.0f)) continue;
            return i;
        }
        return 3;
    }

    public void forceRun(int gait) {
        Vec3 to = DefaultRandomPos.getPos((PathfinderMob)this.mob, (int)28, (int)6);
        if (to == null) {
            return;
        }
        this.mob.startAction(SkarrnAction.NONE, 0);
        this.mood = Mood.FORAGE;
        this.walkTo(to, gait == 2 ? 1.9 : 1.35, gait);
    }

    public void setMood(Mood m) {
        this.mood = m;
        this.restStage = 0;
        this.alertRounds = 0;
        int n = this.moodTicks = m == Mood.FORAGE ? 3600 : 0;
        if (m == Mood.ALERT) {
            this.threat = this.mob.level().getNearestPlayer((Entity)this.mob, 32.0);
        }
        this.pause = 0;
    }

    public static void play(SkarrnEntity mob, SkarrnAction a, int param) {
        int len;
        RandomSource rnd = mob.getRandom();
        switch (a) {
            case GRAZE: {
                len = 30 + (3 + rnd.nextInt(4)) * 30 + 26;
                break;
            }
            case BROWSE: {
                len = 28 + (3 + rnd.nextInt(4)) * 26 + 24;
                break;
            }
            case LYING: {
                len = 20 * (60 + rnd.nextInt(90));
                break;
            }
            case VIGIL: {
                len = 50 + rnd.nextInt(60);
                break;
            }
            case GROOM: {
                len = 70 + rnd.nextInt(60);
                break;
            }
            default: {
                len = 0;
            }
        }
        if (a == SkarrnAction.BROWSE && param == 0) {
            param = 4;
        }
        mob.startAction(a, len, param);
    }

    private boolean grassAhead() {
        BlockPos at = BlockPos.containing((Position)this.mob.mouth(2.3, 0.2));
        BlockState plant = this.mob.level().getBlockState(at);
        return plant.is(Blocks.GRASS) || plant.is(Blocks.FERN) || plant.is(Blocks.TALL_GRASS) || plant.isAir() && this.mob.level().getBlockState(at.below()).is(Blocks.GRASS_BLOCK);
    }

    private BlockPos findLeaves(double min, double max) {
        BlockPos base = this.mob.blockPosition();
        int r = (int)Math.ceil(max);
        BlockPos best = null;
        double bestScore = 1.0E9;
        for (BlockPos p : BlockPos.betweenClosed((BlockPos)base.offset(-r, 1, -r), (BlockPos)base.offset(r, 5, r))) {
            double score;
            double dz;
            double dx = (double)p.getX() + 0.5 - this.mob.getX();
            double d = Math.sqrt(dx * dx + (dz = (double)p.getZ() + 0.5 - this.mob.getZ()) * dz);
            if (d < min || d > max || !this.mob.level().getBlockState(p).is(BlockTags.LEAVES) || !((score = d + (double)Math.abs(p.getY() - base.getY() - 3) * 0.6 + this.mob.getRandom().nextDouble()) < bestScore)) continue;
            bestScore = score;
            best = p.immutable();
        }
        return best;
    }

    public static enum Mood {
        FORAGE,
        REST,
        ALERT,
        FLEE;

    }
}

