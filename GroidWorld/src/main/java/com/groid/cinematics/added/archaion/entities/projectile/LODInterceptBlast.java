package com.groid.cinematics.added.archaion.entities.projectile;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.List;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class LODInterceptBlast
extends ThrowableProjectile {
    public float size = 1.0f;

    public LODInterceptBlast(EntityType<? extends ThrowableProjectile> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    protected void defineSynchedData() {
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide() || this.isRemoved()) {
            return;
        }
        if (this.tickCount % 2 == 0) {
            this.blast();
        }
        if (this.tickCount >= 100) {
            this.discard();
        }
    }

    protected void onHitBlock(BlockHitResult hitResult) {
        super.onHitBlock(hitResult);
        if (!this.level().isClientSide()) {
            this.discard();
        }
    }

    protected void onHitEntity(EntityHitResult hitResult) {
        super.onHitEntity(hitResult);
    }

    public void blast() {
        if (this.level().isClientSide()) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)this.level();
        this.playSound((SoundEvent)ACSounds.ECHO_STAR_BLAST.get(), 5.0f, (0.5f + this.random.nextFloat() * 0.2f) * (1.8f - this.size));
        ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("echo_blast_intercept"));
        AAALevel.addParticle((Level)serverLevel, (boolean)true, (ParticleEmitterInfo)info.position(this.position()).rotation(0.0f, this.random.nextFloat() * 90.0f, 0.0f).scale(3.0f * this.size));
        Entity cause = this.getOwner() != null ? this.getOwner() : this;
        AABB area = AABB.ofSize((Vec3)this.position(), (double)(14.0f * this.size), (double)(14.0f * this.size), (double)(14.0f * this.size));
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != cause && e.isAlive() && this.canTarget(e));
        for (LivingEntity target : targets) {
            target.hurt(serverLevel.damageSources().explosion((Entity)cause, (Entity)cause), 55.0f * this.size);
            Vec3 knockback = target.position().subtract(this.position()).normalize().scale(3.0).add(0.0, 0.35, 0.0);
            target.setDeltaMovement(target.getDeltaMovement().add(knockback));
            target.hurtMarked = true;
        }
    }

    private boolean canTarget(LivingEntity target) {
        Entity entity = this.getOwner();
        if (entity instanceof Mob) {
            Mob mob = (Mob)entity;
            return mob.canAttack(target);
        }
        return true;
    }
}

