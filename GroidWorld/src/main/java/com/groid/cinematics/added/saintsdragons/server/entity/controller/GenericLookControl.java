package com.groid.cinematics.added.saintsdragons.server.entity.controller;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.LookControl;

public class GenericLookControl extends LookControl {
    private final Mob entity;
    private final float maxYRotSpeed;
    private final float maxXRotSpeed;

    public GenericLookControl(Mob entity) {
        this(entity, 10.0F, 9.0F);
    }

    public GenericLookControl(Mob entity, float maxYRotSpeed, float maxXRotSpeed) {
        super(entity);
        this.entity = entity;
        this.maxYRotSpeed = maxYRotSpeed;
        this.maxXRotSpeed = maxXRotSpeed;
    }

    public void tick() {
        if (this.entity.isVehicle()) {
            super.tick();
        } else {
            float oldYaw = this.entity.yHeadRot;
            float oldPitch = this.entity.getXRot();
            super.tick();
            float newYaw = this.entity.yHeadRot;
            float newPitch = this.entity.getXRot();
            float yawChange = Mth.wrapDegrees(newYaw - oldYaw);
            float pitchChange = newPitch - oldPitch;
            yawChange = Mth.clamp(yawChange, -this.maxYRotSpeed, this.maxYRotSpeed);
            pitchChange = Mth.clamp(pitchChange, -this.maxXRotSpeed, this.maxXRotSpeed);
            this.entity.setYHeadRot(oldYaw + yawChange);
            this.entity.setXRot(oldPitch + pitchChange);
        }
    }
}
