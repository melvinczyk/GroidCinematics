package com.groid.cinematics.added.archaion.entities.ai.controls.move;

import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.MoveControl;

public class ACMoveControl<T extends Mob>
extends MoveControl {
    protected final T entity;

    public ACMoveControl(T entity) {
        super(entity);
        this.entity = entity;
    }

    protected float rotlerp(float sourceAngle, float targetAngle, float maxChange) {
        return super.rotlerp(sourceAngle, targetAngle, maxChange * ((ACEntity)this.entity).getRotationFreedom());
    }

    public void tick() {
        if (this.operation == MoveControl.Operation.MOVE_TO) {
            double dx = this.wantedX - this.mob.getX();
            double dz = this.wantedZ - this.mob.getZ();
            float targetYaw = (float)(Mth.atan2((double)dz, (double)dx) * 57.29577951308232) - 90.0f;
            float yawDiff = Math.abs(Mth.wrapDegrees((float)(targetYaw - this.mob.getYRot())));
            float alignment = Math.max(0.25f, 1.0f - yawDiff / 90.0f);
            double savedModifier = this.speedModifier;
            this.speedModifier *= (double)alignment;
            super.tick();
            this.speedModifier = savedModifier;
        } else {
            super.tick();
        }
    }
}

