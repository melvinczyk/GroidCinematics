package com.groid.cinematics.added.archaion.entities.ai.actions;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.LastOfDeepslate;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.List;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LODSwingSpinAction
extends ManagedAction<LastOfDeepslate> {
    public LODSwingSpinAction(LastOfDeepslate entity) {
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
        return ((LastOfDeepslate)this.entity).distanceTo((Entity)target) <= ((LastOfDeepslate)this.entity).getBbWidth() * 1.25f;
    }

    @Override
    public void onStart() {
        this.timer = 0;
        ((LastOfDeepslate)this.entity).swingSpinAnim.start();
        ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_ACTION_START.get(), 3.0f, 1.0f);
    }

    @Override
    public void onStop() {
        ((LastOfDeepslate)this.entity).swingSpinAnim.stop();
    }

    @Override
    public boolean onTick() {
        ++this.timer;
        if (this.timer == 10) {
            ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_SPIN.get(), 3.0f, 1.0f);
            ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("echo_spin"));
            AAALevel.addParticle((Level)((LastOfDeepslate)this.entity).level(), (ParticleEmitterInfo)info.position(((LastOfDeepslate)this.entity).position().add(0.0, 1.0, 0.0)).scale(2.0f));
        }
        if (this.timer == 15) {
            this.applySwingDamage();
        }
        return this.timer < 50;
    }

    private void applySwingDamage() {
        Level level = ((LastOfDeepslate)this.entity).level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        Vec3 center = ((LastOfDeepslate)this.entity).position();
        AABB area = ((LastOfDeepslate)this.entity).getBoundingBox().inflate(2.0);
        List<LivingEntity> targets = ((LastOfDeepslate)this.entity).level().getEntitiesOfClass(LivingEntity.class, area, e -> e != this.entity && e.isAlive() && ((LastOfDeepslate)this.entity).canAttack((LivingEntity)e));
        for (LivingEntity target : targets) {
            ((LastOfDeepslate)this.entity).attackTarget((Entity)target, 0.9f, ACEntity.Operation.MULTIPLY);
            Vec3 knockback = target.position().subtract(center).normalize().scale(1.5).add(0.0, 0.5, 0.0);
            target.setDeltaMovement(target.getDeltaMovement().add(knockback));
            target.hurtMarked = true;
        }
    }
}

