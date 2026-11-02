package com.groid.cinematics.added.archaion.entities.ai.actions;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.Grimoray;
import com.groid.cinematics.added.archaion.entities.GrimorayType;
import com.groid.cinematics.added.archaion.entities.projectile.GrimoraySpellProjectile;
import com.groid.cinematics.added.archaion.registry.ACEntityTypes;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class GrimorayShootAction
extends ManagedAction<Grimoray> {
    public GrimorayShootAction(Grimoray entity) {
        super(entity);
    }

    @Override
    public boolean canStart() {
        LivingEntity target = ((Grimoray)this.entity).getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        if (!((Grimoray)this.entity).hasLineOfSight((Entity)target)) {
            return false;
        }
        double distance = ((Grimoray)this.entity).distanceTo((Entity)target);
        return ((Grimoray)this.entity).getSpellCooldown() <= 0 && distance <= 16.0 && distance >= 3.0;
    }

    @Override
    public void onStart() {
        this.timer = 0;
        ((Grimoray)this.entity).shootAnim.start();
    }

    @Override
    public boolean onTick() {
        Level level;
        LivingEntity target;
        ++this.timer;
        if (this.timer == 20 && (target = ((Grimoray)this.entity).getTarget()) != null && (level = ((Grimoray)this.entity).level()) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            if (((Grimoray)this.entity).getGrimorayType() == GrimorayType.HEALING) {
                ((Grimoray)this.entity).playSound(SoundEvents.PLAYER_LEVELUP, 1.5f, 1.5f);
                AABB area = ((Grimoray)this.entity).getBoundingBox().inflate(16.0);
                for (LivingEntity living : serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e instanceof Enemy && e.isAlive())) {
                    ParticleEmitterInfo info;
                    if (living.is(this.entity)) {
                        living.heal(4.0f);
                        info = new ParticleEmitterInfo(Archaion.prefix("grimoray_spell_healing_core"));
                        AAALevel.addParticle((Level)serverLevel, (ParticleEmitterInfo)info.bindOnEntity((Entity)living).scale(1.5f));
                        continue;
                    }
                    living.heal(3.0f);
                    info = new ParticleEmitterInfo(Archaion.prefix("grimoray_spell_healing"));
                    AAALevel.addParticle((Level)serverLevel, (ParticleEmitterInfo)info.bindOnEntity((Entity)living).scale(1.0f));
                }
            } else {
                Vec3 pos = ((Grimoray)this.entity).position().add(0.0, (double)((Grimoray)this.entity).getBbHeight() * 0.6, 0.0);
                ((Grimoray)this.entity).playSound(SoundEvents.SQUID_SQUIRT, 1.5f, 0.8f);
                GrimoraySpellProjectile spell = (GrimoraySpellProjectile)((EntityType)ACEntityTypes.GRIMORAY_SPELL.get()).create((Level)serverLevel);
                spell.moveTo(pos);
                spell.setOwner(this.entity);
                spell.setGrimorayType(((Grimoray)this.entity).getGrimorayType());
                float dx = (float)(target.getX() - pos.x);
                float dz = (float)(target.getZ() - pos.z);
                float dy = (float)(pos.y - target.getY());
                float dist = (float)Math.sqrt(dx * dx + dz * dz);
                float timeGuess = (float)Math.sqrt((double)(2.0f * dy) / 0.03);
                float speed = Float.isFinite(timeGuess) ? Math.min(dist / timeGuess, 0.9f) : 0.5f;
                Vec3 dir = (double)dist < 1.0E-4 ? Vec3.ZERO : new Vec3((double)(dx / dist), 0.0, (double)(dz / dist));
                spell.setDeltaMovement(dir.scale((double)speed).add(0.0, 0.1, 0.0));
                serverLevel.addFreshEntity((Entity)spell);
            }
        }
        return this.timer <= 30;
    }

    @Override
    public void onStop() {
        ((Grimoray)this.entity).shootAnim.stop();
        ((Grimoray)this.entity).setSpellCooldown(((Grimoray)this.entity).getSpellCDDuration());
    }
}

