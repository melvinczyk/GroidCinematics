package com.groid.cinematics.added.archaion.entities.ai.controls.look;

import com.groid.cinematics.added.archaion.entities.LastOfDeepslate;
import com.groid.cinematics.added.archaion.entities.ai.actions.LODSmashGroundAction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.phys.Vec3;

public class LastOfDeepslateLookControl
extends LookControl {
    private static final float MAX_YAW_PER_TICK = 60.0f;
    private static final float MAX_PITCH_PER_TICK = 40.0f;
    private static final float YAW_EASING = 0.4f;
    private static final float PITCH_EASING = 0.25f;
    private static final float IDLE_RETURN_PER_TICK = 40.0f;

    public LastOfDeepslateLookControl(Mob mob) {
        super(mob);
    }

    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target != null && target.isAlive()) {
            Object object = this.mob;
            if (object instanceof LastOfDeepslate) {
                LODSmashGroundAction action;
                LastOfDeepslate lod = (LastOfDeepslate)object;
                object = lod.attackManager.getCurrentAction();
                if (object instanceof LODSmashGroundAction && (action = (LODSmashGroundAction)object).getTimer() <= 27) {
                    return;
                }
            }
            Vec3 lookDir = target.getEyePosition().subtract(this.mob.getEyePosition()).normalize();
            float targetYaw = (float)(Mth.atan2((double)(-lookDir.x), (double)lookDir.z) * 57.2957763671875);
            float targetPitch = (float)(-(Mth.atan2((double)lookDir.y, (double)Math.hypot(lookDir.x, lookDir.z)) * 57.2957763671875));
            float easedYaw = Mth.rotLerp((float)0.4f, (float)this.mob.yHeadRot, (float)targetYaw);
            this.mob.yHeadRot += Mth.clamp((float)Mth.degreesDifference((float)this.mob.yHeadRot, (float)easedYaw), (float)-60.0f, (float)60.0f);
            this.mob.setYRot(this.mob.getYHeadRot());
            float easedPitch = Mth.rotLerp((float)0.25f, (float)this.mob.getXRot(), (float)targetPitch);
            this.mob.setXRot(this.mob.getXRot() + Mth.clamp((float)Mth.degreesDifference((float)this.mob.getXRot(), (float)easedPitch), (float)-40.0f, (float)40.0f));
        } else {
            this.mob.yHeadRot += Mth.clamp((float)Mth.degreesDifference((float)this.mob.yHeadRot, (float)this.mob.yBodyRot), (float)-40.0f, (float)40.0f);
        }
    }
}

