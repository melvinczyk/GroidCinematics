/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction$Axis
 *  net.minecraft.tags.BlockTags
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.ai.control.MoveControl
 *  net.minecraft.world.entity.ai.control.MoveControl$Operation
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package com.groid.cinematics.added.bestiary.entity.ai;

import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SkarrnMoveControl
extends MoveControl {
    private final SkarrnEntity skarrn;

    public SkarrnMoveControl(SkarrnEntity mob) {
        super((Mob)mob);
        this.skarrn = mob;
    }

    public void tick() {
        float f;
        float floor;
        if (this.operation != MoveControl.Operation.MOVE_TO) {
            super.tick();
            return;
        }
        this.operation = MoveControl.Operation.WAIT;
        double dx = this.wantedX - this.mob.getX();
        double dz = this.wantedZ - this.mob.getZ();
        double dy = this.wantedY - this.mob.getY();
        if (dx * dx + dy * dy + dz * dz < 2.500000277905201E-7) {
            this.mob.setZza(0.0f);
            return;
        }
        int gait = this.skarrn.gait();
        float maxTurn = gait == 1 ? 7.0f : (gait == 2 ? 6.0f : 4.5f);
        float target = (float)(Mth.atan2((double)dz, (double)dx) * 57.2957763671875) - 90.0f;
        float yaw = this.rotlerp(this.mob.getYRot(), target, maxTurn);
        this.mob.setYRot(yaw);
        float off = Math.abs(Mth.wrapDegrees((float)(target - yaw)));
        float f2 = floor = gait == 0 ? 0.0f : 0.4f;
        f = off < 25.0f ? 1.0f : off > 70.0f ? floor : Mth.lerp((float)((off - 25.0f) / 45.0f), (float)1.0f, (float)floor);
        if (f < 0.05f) {
            this.mob.yHeadRot = Mth.approachDegrees((float)this.mob.yHeadRot, (float)yaw, (float)maxTurn);
            this.mob.setSpeed(0.0f);
            this.mob.setZza(0.0f);
            return;
        }
        this.mob.setSpeed((float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)) * f);
        BlockPos pos = this.mob.blockPosition();
        BlockState state = this.mob.level().getBlockState(pos);
        VoxelShape shape = state.getCollisionShape((BlockGetter)this.mob.level(), pos);
        if (dy > (double)this.mob.maxUpStep() && dx * dx + dz * dz < (double)Math.max(1.0f, this.mob.getBbWidth()) || !shape.isEmpty() && this.mob.getY() < shape.max(Direction.Axis.Y) + (double)pos.getY() && !state.is(BlockTags.DOORS) && !state.is(BlockTags.FENCES)) {
            this.mob.getJumpControl().jump();
            this.operation = MoveControl.Operation.JUMPING;
        }
    }
}

