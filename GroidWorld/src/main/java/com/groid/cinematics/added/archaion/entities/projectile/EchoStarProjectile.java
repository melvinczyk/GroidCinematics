package com.groid.cinematics.added.archaion.entities.projectile;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.entities.LastOfDeepslate;
import com.groid.cinematics.added.archaion.entities.ai.SleepingState;
import com.groid.cinematics.added.archaion.registry.ACEntityTypes;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;

public class EchoStarProjectile
extends ThrowableProjectile {
    private float baseDamage = 20.0f;
    private float powerBonus;

    public EchoStarProjectile(EntityType<? extends EchoStarProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public EchoStarProjectile(Level level, LivingEntity owner, ItemStack stack) {
        super((EntityType)ACEntityTypes.ECHO_STAR.get(), level);
        this.moveTo(owner.getX(), owner.getEyeY() - (double)0.1f, owner.getZ(), owner.getYRot(), owner.getXRot());
        this.setOwner((Entity)owner);
    }

    public void tick() {
        if (this.level().isClientSide()) {
            ParticleEmitterInfo info;
            if (this.firstTick) {
                info = new ParticleEmitterInfo(Archaion.prefix("echo_star"));
                AAALevel.addParticle((Level)this.level(), (ParticleEmitterInfo)info.bindOnEntity((Entity)this).position(0.0, 0.5, 0.0).scale(0.6f));
            }
            if (this.tickCount % 2 == 0) {
                info = new ParticleEmitterInfo(Archaion.prefix("lod_boom"));
                AAALevel.addParticle((Level)this.level(), (ParticleEmitterInfo)info.position(this.position().add(0.0, 0.5, 0.0)).scale(2.0f));
            }
            if (this.getOwner() == null) {
                this.discard();
                return;
            }
        }
        super.tick();
        if (this.tickCount >= 100) {
            this.discard();
        }
    }

    protected void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        if (!this.level().isClientSide()) {
            this.damageArea();
        }
    }

    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
        if (!this.level().isClientSide()) {
            LastOfDeepslate lod;
            Entity entity = hitResult.getEntity();
            if (entity instanceof LastOfDeepslate && (lod = (LastOfDeepslate)entity).getSleepingState() == SleepingState.SLEEPING) {
                lod.feedEchoCharge();
                this.discard();
                return;
            }
            this.damageArea();
        }
    }

    public void setPowerBonus(float powerBonus) {
        this.powerBonus = powerBonus;
    }

    public void setBaseDamage(float baseDamage) {
        this.baseDamage = baseDamage;
    }

    public void damageArea() {
        ServerLevel server = (ServerLevel)this.level();
        float damage = this.baseDamage + this.powerBonus;
        for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0))) {
            if (target == this.getOwner() || !this.canHurt(target)) continue;
            target.hurt(server.damageSources().explosion((Entity)this, this.getOwner()), damage);
        }
        this.playSound((SoundEvent)ACSounds.ECHO_STAR_BLAST.get(), 4.0f, 1.0f);
        ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("lod_boom_group"));
        AAALevel.addParticle((Level)this.level(), (boolean)true, (ParticleEmitterInfo)info.position(this.position().add(0.0, 0.5, 0.0)).scale(1.5f));
        this.discard();
    }

    private boolean canHurt(LivingEntity target) {
        Entity entity = this.getOwner();
        if (!(entity instanceof LastOfDeepslate)) {
            return true;
        }
        LastOfDeepslate lod = (LastOfDeepslate)entity;
        return lod.canAttack(target);
    }

    protected void defineSynchedData() {
    }

    protected double getDefaultGravity() {
        return 0.02;
    }
}

