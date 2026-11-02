package com.groid.cinematics.added.saintsdragons.server.ai.goals;

import java.util.EnumSet;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public final class SuspendedFloatWanderGoal extends Goal {
    private static final int HORIZONTAL_RANGE = 16;
    private static final int VERTICAL_RANGE = 8;
    private final PathfinderMob mob;
    private final SuspendedFloatWanderGoal.Movement movement;
    private final BooleanSupplier canWander;
    private final double speed;
    private final int wanderChance;
    private @Nullable Vec3 target;

    public SuspendedFloatWanderGoal(PathfinderMob mob, SuspendedFloatWanderGoal.Movement movement, BooleanSupplier canWander, double speed, int wanderChance) {
        this.mob = mob;
        this.movement = movement;
        this.canWander = canWander;
        this.speed = speed;
        this.wanderChance = Math.max(1, wanderChance);
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    public boolean canUse() {
        this.target = null;
        if (this.canWander.getAsBoolean() && this.movement.isIdle() && this.mob.getRandom().nextInt(this.wanderChance) == 0) {
            this.target = this.findTarget();
            return this.target != null;
        } else {
            return false;
        }
    }

    public void start() {
        if (this.target != null) {
            this.movement.moveTo(this.target, this.speed);
        }

    }

    public boolean canContinueToUse() {
        return this.target != null && this.canWander.getAsBoolean() && !this.movement.isIdle();
    }

    public void stop() {
        if (!this.movement.isIdle()) {
            this.movement.stop();
        }

        this.target = null;
    }

    private @Nullable Vec3 findTarget() {
        Vec3 view = this.mob.getViewVector(0.0F);
        Vec3 candidate = HoverRandomPos.getPos(this.mob, 16, 8, view.x, view.z, ((float)Math.PI / 2F), 6, 4);
        if (candidate == null) {
            Vec3 forward = this.mob.position().add(view);
            candidate = AirAndWaterRandomPos.getPos(this.mob, 16, 6, -4, forward.x, forward.z, (double)((float)Math.PI / 2F));
        }

        if (candidate == null) {
            return null;
        } else {
            BlockPos pos = BlockPos.containing(candidate);
            if (this.mob.level().hasChunkAt(pos) && this.mob.level().getFluidState(pos).isEmpty()) {
                Vec3 offset = candidate.subtract(this.mob.position());
                return this.mob.level().noCollision(this.mob, this.mob.getBoundingBox().move(offset)) ? candidate : null;
            } else {
                return null;
            }
        }
    }

    public interface Movement {
        boolean isIdle();

        void moveTo(Vec3 var1, double var2);

        void stop();
    }
}
