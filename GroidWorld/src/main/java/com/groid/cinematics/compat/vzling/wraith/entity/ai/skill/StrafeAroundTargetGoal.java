package com.groid.cinematics.compat.vzling.wraith.entity.ai.skill;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.item.BowItem;
import vzling.lib.entity.mob.ISkillEntity;

public class StrafeAroundTargetGoal extends Goal {
    private final Mob mob;
    private final double speedModifier;
    private final float strafeRadiusSqr;
    private boolean strafingClockwise;
    private boolean strafingBackwards;
    private int strafingTime;

    public StrafeAroundTargetGoal(Mob mob, double speedModifier, float strafeRadius) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.strafeRadiusSqr = strafeRadius * strafeRadius;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public boolean canUse() {
        return this.mob.getTarget() != null && this.mob.getTarget().isAlive() && this.isHoldingBow() && this.isUsingShootSkill();
    }

    public boolean canContinueToUse() {
        return this.mob.getTarget() != null && this.mob.getTarget().isAlive() && this.isHoldingBow() && this.isUsingShootSkill();
    }

    private boolean isHoldingBow() {
        return this.mob.isHolding((item) -> item.getItem() instanceof BowItem);
    }

    private boolean isUsingShootSkill() {
        Mob var2 = this.mob;
        if (!(var2 instanceof ISkillEntity skillEntity)) {
            return false;
        } else {
            return skillEntity.isUsingSkill() && skillEntity.getSkillType() == 1;
        }
    }

    public void start() {
        super.start();
        this.strafingTime = -1;
        this.strafingClockwise = this.mob.getRandom().nextBoolean();
        this.strafingBackwards = false;
    }

    public void stop() {
        super.stop();
        this.strafingTime = -1;
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target != null) {
            double distanceSqr = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
            if (distanceSqr > (double)(this.strafeRadiusSqr * 1.5F)) {
                this.mob.getNavigation().moveTo(target, this.speedModifier);
                this.strafingTime = -1;
            } else {
                this.mob.getNavigation().stop();
                ++this.strafingTime;
                if (this.strafingTime >= 20) {
                    if (this.mob.getRandom().nextFloat() < 0.3F) {
                        this.strafingClockwise = !this.strafingClockwise;
                    }

                    if (this.mob.getRandom().nextFloat() < 0.3F) {
                        this.strafingBackwards = !this.strafingBackwards;
                    }

                    this.strafingTime = 0;
                }

                if (distanceSqr > (double)(this.strafeRadiusSqr * 0.75F)) {
                    this.strafingBackwards = false;
                } else if (distanceSqr < (double)(this.strafeRadiusSqr * 0.25F)) {
                    this.strafingBackwards = true;
                }

                this.mob.getMoveControl().strafe(this.strafingBackwards ? -0.5F : 0.5F, this.strafingClockwise ? 0.5F : -0.5F);
                this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
            }
        }

    }
}
