package com.groid.cinematics.added.archaion.entities.ai.actions;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.LastOfDeepslate;
import com.groid.cinematics.added.archaion.entities.projectile.EchoStarProjectile;
import com.groid.cinematics.added.archaion.entities.projectile.LODInterceptBlast;
import com.groid.cinematics.added.archaion.registry.ACEntityTypes;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class LODShootAction
extends ManagedAction<LastOfDeepslate> {
    public boolean isBlast = false;

    public LODShootAction(LastOfDeepslate entity) {
        super(entity);
    }

    @Override
    public boolean canStart() {
        LivingEntity target = ((LastOfDeepslate)this.entity).getTarget();
        if (((LastOfDeepslate)this.entity).shootingCooldown > 0) {
            return false;
        }
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (!((LastOfDeepslate)this.entity).hasLineOfSight((Entity)target)) {
            return false;
        }
        if (((LastOfDeepslate)this.entity).getY() + (double)((LastOfDeepslate)this.entity).getBbHeight() < target.getY()) {
            return false;
        }
        return ((LastOfDeepslate)this.entity).distanceTo((Entity)target) >= ((LastOfDeepslate)this.entity).getBbWidth() * 1.75f;
    }

    @Override
    public void onStart() {
        this.timer = 0;
        ((LastOfDeepslate)this.entity).shootAnim.start();
        ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_ACTION_START.get(), 3.0f, 1.0f);
        this.isBlast = ((LastOfDeepslate)this.entity).getRandom().nextBoolean();
    }

    @Override
    public boolean onTick() {
        ++this.timer;
        if (this.isBlast) {
            if (this.timer == 21) {
                ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_SHOOT.get(), 5.0f, 0.6f);
                float yaw = ((LastOfDeepslate)this.entity).getYHeadRot() * ((float)Math.PI / 180);
                Vec3 flatLook = new Vec3((double)(-Mth.sin((float)yaw)), 0.0, (double)Mth.cos((float)yaw));
                Vec3 center = ((LastOfDeepslate)this.entity).position().add(flatLook.yRot(-0.43633232f).scale(6.0).add(0.0, 5.5, 0.0));
                LODInterceptBlast blast = (LODInterceptBlast)((EntityType)ACEntityTypes.LOD_INTERCEPT_BLAST.get()).create(((LastOfDeepslate)this.entity).level());
                blast.moveTo(center);
                blast.size = 0.55f;
                blast.setOwner(this.entity);
                blast.shootFromRotation(this.entity, 0.0f, ((LastOfDeepslate)this.entity).getYRot(), 0.0f, 1.0f, 0.0f);
                ((LastOfDeepslate)this.entity).level().addFreshEntity((Entity)blast);
            }
        } else if (this.timer == 21 || this.timer == 23 || this.timer == 25) {
            ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_SHOOT.get(), 5.0f, 1.0f);
            float yaw = ((LastOfDeepslate)this.entity).getYHeadRot() * ((float)Math.PI / 180);
            Vec3 flatLook = new Vec3((double)(-Mth.sin((float)yaw)), 0.0, (double)Mth.cos((float)yaw));
            Vec3 center = ((LastOfDeepslate)this.entity).position().add(flatLook.yRot(-0.43633232f).scale(6.0).add(0.0, 5.5, 0.0));
            ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("echo_blast"));
            AAALevel.addParticle((Level)((LastOfDeepslate)this.entity).level(), (ParticleEmitterInfo)info.position(center).scale(6.0f));
            for (int i = 0; i < 3; ++i) {
                EchoStarProjectile projectile = (EchoStarProjectile)((EntityType)ACEntityTypes.ECHO_STAR.get()).create(((LastOfDeepslate)this.entity).level());
                projectile.moveTo(center);
                projectile.setOwner(this.entity);
                float xR = -30.0f + (-1.0f + ((LastOfDeepslate)this.entity).getRandom().nextFloat() * 2.0f) * 30.0f;
                float yR = (-1.0f + ((LastOfDeepslate)this.entity).getRandom().nextFloat() * 2.0f) * 65.0f;
                projectile.shootFromRotation(this.entity, ((LastOfDeepslate)this.entity).getXRot() + xR, ((LastOfDeepslate)this.entity).getYRot() + yR, 0.0f, 0.9f, 0.0f);
                ((LastOfDeepslate)this.entity).level().addFreshEntity((Entity)projectile);
            }
        }
        return this.timer < 70;
    }

    @Override
    public void onStop() {
        LastOfDeepslate lastOfDeepslate = (LastOfDeepslate)this.entity;
        lastOfDeepslate.shootingCooldown = switch (((LastOfDeepslate)this.entity).getArchaicSystem().getPhasesTriggered()) {
            case 2 -> 0;
            case 1 -> 30 + ((LastOfDeepslate)this.entity).getRandom().nextInt(10);
            default -> 60 + ((LastOfDeepslate)this.entity).getRandom().nextInt(20);
        };
        ((LastOfDeepslate)this.entity).shootAnim.stop();
    }
}

