/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.groid.cinematics.added.lab.iron.Utils
 *  com.groid.cinematics.added.lab.iron.AbstractMagicProjectile
 *  com.groid.cinematics.added.lab.iron.FieryExplosionParticlesPacket
 *  com.groid.cinematics.added.lab.iron.PacketDistributor
 *  com.groid.cinematics.added.lab.iron.ParticleHelper
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Position
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.projectile.Projectile
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.HitResult
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.eruption_fireball;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.eruption_ground_decal.EruptionGroundDecalEntity;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.iron.Utils;
import com.groid.cinematics.added.lab.iron.AbstractMagicProjectile;
import com.groid.cinematics.added.lab.iron.FieryExplosionParticlesPacket;
import com.groid.cinematics.added.lab.iron.PacketDistributor;
import com.groid.cinematics.added.lab.iron.ParticleHelper;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EruptionFireballEntity
extends AbstractMagicProjectile
implements IZaevorathDiscardable {
    private static final EntityDataAccessor<Float> HP_DAMAGE = SynchedEntityData.defineId(EruptionFireballEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> WINDUP_TIME = SynchedEntityData.defineId(EruptionFireballEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);

    public EruptionFireballEntity(EntityType<? extends Projectile> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public EruptionFireballEntity(Level level, LivingEntity shooter, float damage, float hpDamage, float explosionRadius, int windupTime) {
        this((EntityType<? extends Projectile>)((EntityType)LabEntities.ERUPTION_FIREBALL.get()), level);
        this.setOwner(shooter);
        this.setDamage(damage);
        this.setHpDamage(hpDamage);
        this.setExplosionRadius(explosionRadius);
        this.setWindupTime(windupTime);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HP_DAMAGE, Float.valueOf(0.0f));
        this.entityData.define(WINDUP_TIME, 40);
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("HpDamage", this.getHpDamage());
        tag.putInt("WindupTime", this.getWindupTime());
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setHpDamage(tag.getFloat("HpDamage"));
        this.setWindupTime(tag.getInt("WindupTime"));
    }

    public float getHpDamage() {
        return ((Float)this.entityData.get(HP_DAMAGE)).floatValue();
    }

    public void setHpDamage(float v) {
        this.entityData.set(HP_DAMAGE, Float.valueOf(v));
    }

    public int getWindupTime() {
        return (Integer)this.entityData.get(WINDUP_TIME);
    }

    public void setWindupTime(int v) {
        this.entityData.set(WINDUP_TIME, v);
    }

    public void trailParticles() {
        Vec3 vec3 = this.getDeltaMovement();
        double d0 = this.getX() - vec3.x;
        double d1 = this.getY() - vec3.y;
        double d2 = this.getZ() - vec3.z;
        int count = Mth.clamp((int)((int)vec3.lengthSqr()), (int)1, (int)2);
        for (int i = 0; i < count; ++i) {
            Vec3 rand = Utils.getRandomVec3((double)(this.getBbHeight() * 0.2f));
            float f = (float)i / (float)count;
            double x = Mth.lerp((double)f, (double)d0, (double)(this.getX() + vec3.x));
            double y = Mth.lerp((double)f, (double)d1, (double)(this.getY() + vec3.y));
            double z = Mth.lerp((double)f, (double)d2, (double)(this.getZ() + vec3.z));
            this.level().addParticle(ParticleHelper.FIERY_SMOKE, true, x - rand.x, y + (double)(this.getBbHeight() * 0.5f) - rand.y, z - rand.z, 0.0, 0.0, 0.0);
        }
    }

    public void impactParticles(double x, double y, double z) {
    }

    public float getSpeed() {
        return 1.15f;
    }

    public Optional<Supplier<SoundEvent>> getImpactSound() {
        return Optional.of(() -> SoundEvents.GENERIC_EXPLODE);
    }

    protected void onHit(HitResult hitResult) {
        LivingEntity living;
        if (this.level().isClientSide) {
            return;
        }
        PacketDistributor.sendToPlayersTrackingEntity(this, new FieryExplosionParticlesPacket(hitResult.getLocation().subtract(this.getDeltaMovement().scale(0.5)), this.getExplosionRadius()));
        this.playSound(SoundEvents.GENERIC_EXPLODE, 1.0f, (1.0f + (this.level().random.nextFloat() - this.level().random.nextFloat()) * 0.2f) * 0.7f);
        Vec3 spawnPos = this.findDecalSpawnPos(hitResult);
        Entity entity = this.getOwner();
        EruptionGroundDecalEntity decal = new EruptionGroundDecalEntity(this.level(), spawnPos.x, spawnPos.y, spawnPos.z, entity instanceof LivingEntity ? (living = (LivingEntity)entity) : null, this.damage, this.getWindupTime());
        decal.setHpDamage(this.getHpDamage());
        this.level().addFreshEntity(decal);
        this.discardHelper(hitResult);
    }

    private Vec3 findDecalSpawnPos(HitResult hitResult) {
        BlockHitResult blockHit;
        Vec3 impact = hitResult.getLocation();
        if (hitResult instanceof BlockHitResult && (blockHit = (BlockHitResult)hitResult).getDirection() == Direction.UP) {
            BlockPos pos = blockHit.getBlockPos();
            return new Vec3((double)pos.getX() + 0.5, (double)pos.getY() + 1.0, (double)pos.getZ() + 0.5);
        }
        BlockPos startPos = BlockPos.containing((Position)impact);
        for (int dy = 0; dy <= 4; ++dy) {
            BlockState above;
            BlockPos check = startPos.below(dy);
            BlockState state = this.level().getBlockState(check);
            if (state.isAir() || state.getCollisionShape((BlockGetter)this.level(), check).isEmpty() || !(above = this.level().getBlockState(check.above())).isAir() && !above.getCollisionShape((BlockGetter)this.level(), check.above()).isEmpty()) continue;
            return new Vec3((double)check.getX() + 0.5, (double)check.getY() + 1.0, (double)check.getZ() + 0.5);
        }
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                BlockState above;
                BlockPos check = startPos.offset(dx, 0, dz);
                BlockState state = this.level().getBlockState(check);
                if (state.isAir() || state.getCollisionShape((BlockGetter)this.level(), check).isEmpty() || !(above = this.level().getBlockState(check.above())).isAir() && !above.getCollisionShape((BlockGetter)this.level(), check.above()).isEmpty()) continue;
                return new Vec3((double)check.getX() + 0.5, (double)check.getY() + 1.0, (double)check.getZ() + 0.5);
            }
        }
        return impact;
    }
}

