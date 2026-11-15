package com.groid.cinematics.added.beast;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * GROID: vanilla's MoveControl turns a mob up to 90 degrees a tick toward where it walks, so these beasts snapped round on the spot. A giant swings round:
 * the turn is capped by how long the body is ({@code 70 / length} degrees a tick, 2.5 to 8): a 27-block Anjanath comes round at 2.6, a 17-block Girros
 * at 4.
 */
public class BeastMoveControl extends MoveControl {
    public BeastMoveControl(Mob mob) {
        super(mob);
    }

    @Override
    public void tick() {
        if (this.operation != MoveControl.Operation.MOVE_TO) {
            super.tick();
            return;
        }
        this.operation = MoveControl.Operation.WAIT;
        double dx = this.wantedX - this.mob.getX(), dz = this.wantedZ - this.mob.getZ(), dy = this.wantedY - this.mob.getY();
        if (dx * dx + dy * dy + dz * dz < 2.5000003E-7) {
            this.mob.setZza(0.0F);
            return;
        }
        BeastBody.Profile p = BeastBody.of(this.mob);
        double len = p == null ? this.mob.getBbWidth() * 2 : p.front() + p.back();
        float turn = (float) Mth.clamp(70.0 / len, 2.5, 8.0);
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float off = Math.abs(Mth.wrapDegrees(yaw - this.mob.getYRot()));
        this.mob.setYRot(this.rotlerp(this.mob.getYRot(), yaw, turn));
        // GROID (the Hunt): a big body slows to come round: past 40 degrees off its nose it eases toward a walk-in-place turn (its turning clips),
        // instead of orbiting its goal at full speed with its turn capped (it circled a player 14 blocks off and never closed)
        double k = !Hunt.enabled(this.mob) || off < 40 ? 1.0 : Math.max(0.2, Math.cos(Math.toRadians(Math.min(85, off))) * 1.3);
        this.mob.setSpeed((float) (this.speedModifier * k * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
        BlockPos pos = this.mob.blockPosition();
        BlockState state = this.mob.level().getBlockState(pos);
        VoxelShape shape = state.getCollisionShape(this.mob.level(), pos);
        if (dy > this.mob.getStepHeight() && dx * dx + dz * dz < Math.max(1.0F, this.mob.getBbWidth())
                || !shape.isEmpty() && this.mob.getY() < shape.max(Axis.Y) + pos.getY() && !state.is(net.minecraft.tags.BlockTags.DOORS)) {
            this.mob.getJumpControl().jump();
            this.operation = MoveControl.Operation.JUMPING;
        }
    }
}
