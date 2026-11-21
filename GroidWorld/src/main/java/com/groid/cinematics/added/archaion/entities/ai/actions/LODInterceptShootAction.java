package com.groid.cinematics.added.archaion.entities.ai.actions;

import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.LastOfDeepslate;
import com.groid.cinematics.added.archaion.entities.projectile.EchoStarProjectile;
import com.groid.cinematics.added.archaion.entities.projectile.LODInterceptBlast;
import com.groid.cinematics.added.archaion.registry.ACEntityTypes;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class LODInterceptShootAction
extends ManagedAction<LastOfDeepslate> {
    public LODInterceptShootAction(LastOfDeepslate entity) {
        super(entity);
    }

    @Override
    public boolean canStart() {
        LivingEntity target = ((LastOfDeepslate)this.entity).getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (!((LastOfDeepslate)this.entity).hasLineOfSight((Entity)target)) {
            return false;
        }
        return ((LastOfDeepslate)this.entity).getY() + (double)((LastOfDeepslate)this.entity).getBbHeight() < target.getY();
    }

    @Override
    public void onStart() {
        this.timer = 0;
        ((LastOfDeepslate)this.entity).interceptShootAnim.start();
        ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_ACTION_START.get(), 3.0f, 1.0f);
    }

    @Override
    public boolean onTick() {
        ++this.timer;
        if (this.timer == 14) {
            float yaw = ((LastOfDeepslate)this.entity).getYHeadRot() * ((float)Math.PI / 180);
            Vec3 flatLook = new Vec3((double)(-Mth.sin((float)yaw)), 0.0, (double)Mth.cos((float)yaw));
            Vec3 center = ((LastOfDeepslate)this.entity).position().add(flatLook.yRot(-1.5707964f).scale(3.0).with(Direction.Axis.Y, (double)(((LastOfDeepslate)this.entity).getBbHeight() + 6.0f)));
            Level level = ((LastOfDeepslate)this.entity).level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel)level;
                LODInterceptBlast blast = (LODInterceptBlast)((EntityType)ACEntityTypes.LOD_INTERCEPT_BLAST.get()).create((Level)serverLevel);
                blast.moveTo(center);
                blast.setOwner(this.entity);
                blast.setDeltaMovement(0.0, 3.0, 0.0);
                serverLevel.addFreshEntity((Entity)blast);
            }
            for (int i = 0; i < 5; ++i) {
                EchoStarProjectile projectile = (EchoStarProjectile)((EntityType)ACEntityTypes.ECHO_STAR.get()).create(((LastOfDeepslate)this.entity).level());
                projectile.moveTo(center);
                projectile.setOwner(this.entity);
                double motionX = (((LastOfDeepslate)this.entity).getRandom().nextDouble() - 0.5) * 2.0;
                double motionY = 1.0;
                double motionZ = (((LastOfDeepslate)this.entity).getRandom().nextDouble() - 0.5) * 2.0;
                projectile.setDeltaMovement(motionX, motionY, motionZ);
                ((LastOfDeepslate)this.entity).level().addFreshEntity((Entity)projectile);
            }
        }
        return this.timer < 40;
    }

    @Override
    public void onStop() {
        ((LastOfDeepslate)this.entity).interceptShootAnim.stop();
    }
}

