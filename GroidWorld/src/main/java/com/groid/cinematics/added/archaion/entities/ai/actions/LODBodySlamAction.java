package com.groid.cinematics.added.archaion.entities.ai.actions;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.LastOfDeepslate;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import com.groid.cinematics.added.archaion.entities.projectile.LODSlamEffect;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.List;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class LODBodySlamAction
extends ManagedAction<LastOfDeepslate> {
    public LODBodySlamAction(LastOfDeepslate entity) {
        super(entity);
    }

    @Override
    public boolean canStart() {
        LivingEntity target = ((LastOfDeepslate)this.entity).getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (((LastOfDeepslate)this.entity).getY() + (double)((LastOfDeepslate)this.entity).getBbHeight() < target.getY()) {
            return false;
        }
        float r = 1.5f;
        if (((LastOfDeepslate)this.entity).getArchaicSystem().getPhasesTriggered() >= 2) {
            r = 3.5f;
        }
        return ((LastOfDeepslate)this.entity).distanceTo((Entity)target) <= ((LastOfDeepslate)this.entity).getBbWidth() * r;
    }

    @Override
    public void onStart() {
        this.timer = 0;
        ((LastOfDeepslate)this.entity).bodySlamAnim.start();
        ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_ACTION_START.get(), 3.0f, 1.0f);
        ((LastOfDeepslate)this.entity).setNoGravity(false);
    }

    @Override
    public boolean onTick() {
        ++this.timer;
        if (this.timer == 3) {
            ((LastOfDeepslate)this.entity).moveTo(((LastOfDeepslate)this.entity).position().add(0.0, 12.0, 0.0));
            ((LastOfDeepslate)this.entity).setNoGravity(true);
        }
        if (this.timer == 25) {
            ((LastOfDeepslate)this.entity).moveTo(this.getGroundPosition());
            ((LastOfDeepslate)this.entity).setNoGravity(false);
        }
        if (this.timer == 30) {
            this.applyBodySlam();
        }
        return this.timer < 50;
    }

    private Vec3 getGroundPosition() {
        Vec3 start = ((LastOfDeepslate)this.entity).position();
        Vec3 end = start.subtract(0.0, 100.0, 0.0);
        BlockHitResult hit = ((LastOfDeepslate)this.entity).level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.entity));
        if (hit.getType() == HitResult.Type.BLOCK) {
            return hit.getLocation();
        }
        return start;
    }

    private void applyBodySlam() {
        Level level = ((LastOfDeepslate)this.entity).level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_SMASH.get(), 4.0f, 0.8f);
        ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("lod_boom_ground"));
        AAALevel.addParticle((Level)serverLevel, (ParticleEmitterInfo)info.position(((LastOfDeepslate)this.entity).position().add(0.0, 0.1, 0.0)).scale(4.0f));
        if (((LastOfDeepslate)this.entity).getArchaicSystem().getPhasesTriggered() >= 2) {
            LODSlamEffect.summonRing(serverLevel, ((LastOfDeepslate)this.entity).position(), this.entity);
        }
        AABB area = AABB.ofSize((Vec3)((LastOfDeepslate)this.entity).position(), (double)16.0, (double)10.0, (double)16.0);
        List<LivingEntity> targets = ((LastOfDeepslate)this.entity).level().getEntitiesOfClass(LivingEntity.class, area, e -> e != this.entity && e.isAlive() && ((LastOfDeepslate)this.entity).canAttack((LivingEntity)e));
        for (LivingEntity target : targets) {
            if (!((LastOfDeepslate)this.entity).attackTarget((Entity)target, 1.15f, ACEntity.Operation.MULTIPLY)) continue;
            Vec3 knockback = target.position().subtract(((LastOfDeepslate)this.entity).position()).normalize().scale(2.0).add(0.0, 0.8, 0.0);
            target.setDeltaMovement(target.getDeltaMovement().add(knockback));
            target.hurtMarked = true;
        }
    }

    @Override
    public void onStop() {
        ((LastOfDeepslate)this.entity).bodySlamAnim.stop();
        ((LastOfDeepslate)this.entity).setNoGravity(false);
    }
}

