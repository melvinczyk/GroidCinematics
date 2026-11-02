package com.groid.cinematics.added.archaion.entities.projectile;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.entities.Grimoray;
import com.groid.cinematics.added.archaion.entities.GrimorayType;
import com.groid.cinematics.added.archaion.registry.ACEntityDataSerializers;
import com.groid.cinematics.added.archaion.registry.ACEntityTypes;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class GrimoraySpellProjectile
extends ThrowableProjectile {
    public static final EntityDataAccessor<GrimorayType> GRIMORAY_TYPE = SynchedEntityData.defineId(GrimoraySpellProjectile.class, (EntityDataSerializer)((EntityDataSerializer)ACEntityDataSerializers.GRIMORAY_TYPE.get()));

    public GrimoraySpellProjectile(EntityType<? extends GrimoraySpellProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public GrimoraySpellProjectile(Level level, LivingEntity owner) {
        super((EntityType)ACEntityTypes.GRIMORAY_SPELL.get(), level);
        this.setOwner((Entity)owner);
    }

    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            this.applyEffect(serverLevel, hitResult.getLocation());
        }
        this.discard();
    }

    private void applyEffect(ServerLevel serverLevel, Vec3 pos) {
        switch (this.getGrimorayType()) {
            case POISON_CLOUD: {
                AreaEffectCloud cloud = new AreaEffectCloud((Level)serverLevel, pos.x, pos.y, pos.z);
                Entity entity = this.getOwner();
                if (entity instanceof LivingEntity) {
                    LivingEntity owner = (LivingEntity)entity;
                    cloud.setOwner(owner);
                }
                cloud.setRadius(3.0f);
                cloud.setDuration(100);
                cloud.setWaitTime(10);
                cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                serverLevel.addFreshEntity((Entity)cloud);
                this.playSound(SoundEvents.SQUID_DEATH, 1.5f, 1.0f);
                break;
            }
            case HARMING: {
                int r = 2;
                AABB area = new AABB(pos.x - (double)r, pos.y - (double)r, pos.z - (double)r, pos.x + (double)r, pos.y + (double)r, pos.z + (double)r);
                for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != this.getOwner() && !(e instanceof Grimoray) && e.isAffectedByPotions())) {
                    MobEffects.HARM.applyInstantenousEffect((Entity)this, this.getOwner(), target, 0, 1.0);
                }
                this.playSound(SoundEvents.SQUID_DEATH, 1.5f, 0.8f);
                break;
            }
        }
    }

    protected double getDefaultGravity() {
        return 0.05;
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            if (this.getGrimorayType() == GrimorayType.POISON_CLOUD) {
                ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("grimoray_spell_poison"));
                AAALevel.addParticle((Level)this.level(), (ParticleEmitterInfo)info.position(this.position()).scale(0.15f));
            } else if (this.getGrimorayType() == GrimorayType.HARMING) {
                ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("grimoray_spell_harming"));
                AAALevel.addParticle((Level)this.level(), (ParticleEmitterInfo)info.position(this.position()).scale(0.15f));
            }
        }
        if (this.tickCount > 50) {
            this.discard();
        }
    }

    protected void defineSynchedData() {
        this.entityData.define(GRIMORAY_TYPE, GrimorayType.POISON_CLOUD);
    }

    public GrimorayType getGrimorayType() {
        return (GrimorayType)((Object)this.entityData.get(GRIMORAY_TYPE));
    }

    public void setGrimorayType(GrimorayType type) {
        this.entityData.set(GRIMORAY_TYPE, type);
    }
}

