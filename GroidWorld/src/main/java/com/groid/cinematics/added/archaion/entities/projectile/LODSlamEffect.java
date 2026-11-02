package com.groid.cinematics.added.archaion.entities.projectile;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.registry.ACEntityTypes;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.List;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class LODSlamEffect
extends Entity {
    @Nullable
    public Entity source;
    public Vec3 slamDirection;
    public int generation;
    private boolean damaged;

    public LODSlamEffect(EntityType<? extends LODSlamEffect> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    protected void defineSynchedData() {
    }

    public void addAdditionalSaveData(CompoundTag output) {
    }

    public void readAdditionalSaveData(CompoundTag input) {
    }

    public boolean hurt(DamageSource damageSource, float amount) {
        return false;
    }

    public void tick() {
        if (this.level().isClientSide() && this.firstTick) {
            ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("lod_smash_initial"));
            AAALevel.addParticle((Level)this.level(), (ParticleEmitterInfo)info.position(this.position().add(0.0, 0.5, 0.0)).scale(2.0f));
        }
        super.tick();
        if (this.level().isClientSide() || this.isRemoved()) {
            return;
        }
        if (this.tickCount == 2 && this.generation < 10) {
            this.spawnChild();
        }
        if (this.tickCount == 20) {
            this.damageArea();
            this.discard();
        }
    }

    public static void summonRing(ServerLevel serverLevel, Vec3 originPos, @Nullable Entity source) {
        int count = 12;
        double rotationOffset = serverLevel.getRandom().nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < count; ++i) {
            double angle = Math.PI * 2 * (double)i / (double)count + rotationOffset;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);
            Vec3 dir = new Vec3(dx, 0.0, dz);
            LODSlamEffect slam = (LODSlamEffect)((EntityType)ACEntityTypes.LOD_SLAM.get()).create((Level)serverLevel);
            slam.moveTo(originPos.add(dir.scale(4.0)));
            slam.slamDirection = dir;
            slam.generation = 1;
            slam.source = source;
            serverLevel.addFreshEntity((Entity)slam);
        }
    }

    private void spawnChild() {
        ServerLevel serverLevel = (ServerLevel)this.level();
        this.place(serverLevel, this.position().add(this.slamDirection.scale(4.0)), this.slamDirection, this.generation + 1);
    }

    private void place(ServerLevel serverLevel, Vec3 pos, Vec3 dir, int gen) {
        LODSlamEffect slam = (LODSlamEffect)((EntityType)ACEntityTypes.LOD_SLAM.get()).create((Level)serverLevel);
        slam.moveTo(pos);
        slam.slamDirection = dir;
        slam.generation = gen;
        slam.source = this.source;
        serverLevel.addFreshEntity((Entity)slam);
    }

    private void damageArea() {
        if (this.damaged) {
            return;
        }
        this.damaged = true;
        ServerLevel serverLevel = (ServerLevel)this.level();
        Entity cause = this.source != null ? this.source : this;
        this.playSound((SoundEvent)ACSounds.LOD_SMASH.get(), 1.2f, 1.8f);
        AABB area = AABB.ofSize((Vec3)this.position(), (double)3.0, (double)12.0, (double)3.0);
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != cause && e.isAlive() && this.canTarget((LivingEntity)e));
        for (LivingEntity target : targets) {
            target.hurt(serverLevel.damageSources().explosion((Entity)cause, (Entity)cause), 30.0f);
        }
    }

    private boolean canTarget(LivingEntity target) {
        Entity entity = this.source;
        if (entity instanceof Mob) {
            Mob mob = (Mob)entity;
            return mob.canAttack(target);
        }
        return true;
    }
}

