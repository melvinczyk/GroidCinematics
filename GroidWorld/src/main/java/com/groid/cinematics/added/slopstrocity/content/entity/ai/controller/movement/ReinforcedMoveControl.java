package com.groid.cinematics.added.slopstrocity.content.entity.ai.controller.movement;

import com.groid.cinematics.added.slopstrocity.content.entity.base.AnimatableMonster;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.pathfinder.NodeEvaluator;

public class ReinforcedMoveControl
extends MoveControl {
    public ReinforcedMoveControl(Mob pMob) {
        super(pMob);
    }

    public void tick() {
        AnimatableMonster animatableOwner;
        Mob mob = this.mob;
        if (mob instanceof AnimatableMonster && (animatableOwner = (AnimatableMonster)mob).isAttackingStatically()) {
            animatableOwner.setZza(0.0f);
            return;
        }
        if (this.operation == MoveControl.Operation.STRAFE) {
            float zMovementPredictionOffset;
            float baseSpeed = (float)this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED);
            float adjustedSpeed = (float)this.speedModifier * baseSpeed;
            float forwardMovement = this.strafeForwards;
            float sideMovement = this.strafeRight;
            float moveDistSqrd = Math.min(Mth.sqrt((float)(forwardMovement * forwardMovement + sideMovement * sideMovement)), 1.0f);
            moveDistSqrd = adjustedSpeed / moveDistSqrd;
            float xDirMovementMod = Mth.sin((float)((float)Math.toRadians(this.mob.getYRot())));
            float zDirMovementMod = Mth.cos((float)((float)Math.toRadians(this.mob.getYRot())));
            float xMovementPredictionOffset = (forwardMovement *= moveDistSqrd) * zDirMovementMod - (sideMovement *= moveDistSqrd) * xDirMovementMod;
            if (!this.isWalkable(xMovementPredictionOffset, zMovementPredictionOffset = sideMovement * zDirMovementMod + forwardMovement * xDirMovementMod)) {
                this.strafeForwards = 1.0f;
                this.strafeRight = 0.0f;
            }
            this.mob.setSpeed(adjustedSpeed);
            this.mob.setZza(this.strafeForwards);
            this.mob.setXxa(this.strafeRight);
            this.operation = MoveControl.Operation.WAIT;
        } else if (this.operation == MoveControl.Operation.MOVE_TO) {
            this.operation = MoveControl.Operation.WAIT;
            double xDelta = this.wantedX - this.mob.getX();
            double zDelta = this.wantedZ - this.mob.getZ();
            double yDelta = this.wantedY - this.mob.getY();
            double deltaSqrd = xDelta * xDelta + yDelta * yDelta + zDelta * zDelta;
            if (deltaSqrd < 2.5000003E-7) {
                this.mob.setZza(0.0f);
                return;
            }
            float adjustedDirectionalMovementAngle = (float)Math.toDegrees(Mth.atan2((double)zDelta, (double)xDelta)) - 90.0f;
            this.mob.setYRot(this.rotlerp(this.mob.getYRot(), adjustedDirectionalMovementAngle, 180.0f));
            this.mob.setSpeed((float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED)));
        } else {
            this.mob.setZza(0.0f);
        }
    }

    public boolean isWalkable(float relativeXOffset, float relativeZOffset) {
        PathNavigation ownerPathNav = this.mob.getNavigation();
        NodeEvaluator curNodeEvaluator = ownerPathNav != null ? ownerPathNav.getNodeEvaluator() : null;
        return ownerPathNav == null || curNodeEvaluator == null || curNodeEvaluator.getBlockPathType(this.mob.level(), Mth.floor((double)(this.mob.getX() + (double)relativeXOffset)), this.mob.getBlockY(), Mth.floor((double)(this.mob.getZ() + (double)relativeZOffset))) == net.minecraft.world.level.pathfinder.BlockPathTypes.WALKABLE;
    }
}

