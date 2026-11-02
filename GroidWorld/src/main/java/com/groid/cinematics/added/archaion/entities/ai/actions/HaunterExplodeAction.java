package com.groid.cinematics.added.archaion.entities.ai.actions;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.Haunter;
import com.groid.cinematics.added.archaion.registry.ACEffects;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.List;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class HaunterExplodeAction
extends ManagedAction<Haunter> {
    public HaunterExplodeAction(Haunter entity) {
        super(entity);
    }

    @Override
    public boolean canStart() {
        LivingEntity target = ((Haunter)this.entity).getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (((Haunter)this.entity).explodingCooldown > 0) {
            return false;
        }
        float range = 3.5f;
        return ((Haunter)this.entity).distanceToSqr((Entity)target) <= (double)(range * range);
    }

    @Override
    public void onStart() {
        this.timer = 0;
        ((Haunter)this.entity).setSwelling(true);
        ((Haunter)this.entity).explodingAnim.start();
        ((Haunter)this.entity).playSound(SoundEvents.CREEPER_PRIMED, 1.0f, 0.2f);
    }

    @Override
    public boolean onTick() {
        ++this.timer;
        ((Haunter)this.entity).getNavigation().stop();
        if (this.timer == 40) {
            ((Haunter)this.entity).setSwelling(false);
            Level level = ((Haunter)this.entity).level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel)level;
                ((Haunter)this.entity).playSound((SoundEvent)ACSounds.HAUNTER_EXPLODE.get(), 3.0f, 1.0f);
                ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("haunter_boom"));
                AAALevel.addParticle((Level)serverLevel, (ParticleEmitterInfo)info.position(((Haunter)this.entity).position().add(0.0, 1.0, 0.0)).scale(1.5f));
                AABB area = ((Haunter)this.entity).getBoundingBox().inflate(3.0, 0.0, 3.0);
                List<LivingEntity> targets = ((Haunter)this.entity).level().getEntitiesOfClass(LivingEntity.class, area, e -> e != this.entity && e.isAlive() && ((Haunter)this.entity).canAttack((LivingEntity)e));
                for (LivingEntity target : targets) {
                    if (!target.hurt(serverLevel.damageSources().explosion(this.entity, this.entity), 15.0f)) continue;
                    target.addEffect(new MobEffectInstance(ACEffects.ARMOR_BREAK.get(), 200, 1));
                    Vec3 knockback = target.position().subtract(((Haunter)this.entity).position()).normalize().multiply(2.0, 0.0, 2.0).add(0.0, 0.35, 0.0);
                    target.setDeltaMovement(target.getDeltaMovement().add(knockback));
                    target.hurtMarked = true;
                }
            }
        }
        return this.timer <= 60;
    }

    @Override
    public void onStop() {
        ((Haunter)this.entity).setSwelling(false);
        ((Haunter)this.entity).explodingCooldown = ((Haunter)this.entity).getRandom().nextIntBetweenInclusive(100, 160);
        ((Haunter)this.entity).explodingAnim.stop();
    }
}

