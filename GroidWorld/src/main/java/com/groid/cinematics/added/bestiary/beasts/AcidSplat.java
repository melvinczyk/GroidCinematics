/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction$Axis
 *  net.minecraft.core.Position
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.TrapCrown;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import com.groid.cinematics.added.bestiary.v21.V;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class AcidSplat
extends Entity {
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(AcidSplat.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(AcidSplat.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private int owner = -1;

    public AcidSplat(EntityType<? extends AcidSplat> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    static AcidSplat lay(ServerLevel level, Vec3 at, int life, float size) {
        AcidSplat s = new AcidSplat(Beasts.ACID_SPLAT.get(), (Level)level);
        s.moveTo(at.x, at.y, at.z, level.random.nextFloat() * 360.0f, 0.0f);
        s.entityData.set(LIFE, life);
        s.entityData.set(SIZE, Float.valueOf(size));
        level.addFreshEntity((Entity)s);
        return s;
    }

    public AcidSplat owner(Entity e) {
        this.owner = e.getId();
        return this;
    }

    public static Vec3 floor(ServerLevel level, Vec3 at) {
        int k;
        BlockPos g = BlockPos.containing((Position)at);
        for (k = 0; k < 3 && !level.getBlockState(g).getCollisionShape((BlockGetter)level, g).isEmpty(); ++k) {
            g = g.above();
        }
        for (k = 0; k < 16 && level.getBlockState(g.below()).getCollisionShape((BlockGetter)level, g.below()).isEmpty(); ++k) {
            g = g.below();
        }
        VoxelShape below = level.getBlockState(g.below()).getCollisionShape((BlockGetter)level, g.below());
        double top = below.isEmpty() ? 0.0 : below.max(Direction.Axis.Y) - 1.0;
        return new Vec3(at.x, (double)g.getY() + top + 0.02, at.z);
    }

    public int life() {
        return (Integer)this.entityData.get(LIFE);
    }

    public float size() {
        return ((Float)this.entityData.get(SIZE)).floatValue();
    }

    protected void defineSynchedData() {
        SyncBuilder b = new SyncBuilder(this.entityData);
        b.define(LIFE, 90);
        b.define(SIZE, Float.valueOf(2.6f));
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.tickCount >= this.life()) {
            this.discard();
            return;
        }
        ServerLevel l = (ServerLevel)this.level();
        if (this.tickCount % 4 == 0) {
            l.sendParticles((ParticleOptions)ParticleTypes.ITEM_SLIME, this.getX() + this.random.nextGaussian() * 0.5, this.getY() + 0.1, this.getZ() + this.random.nextGaussian() * 0.5, 1, 0.0, 0.05, 0.0, 0.02);
        }
        if (this.tickCount % 15 == 0) {
            DamageSource damageSource;
            double r = (double)this.size() * 0.5;
            Entity entity = l.getEntity(this.owner);
            if (entity instanceof LivingEntity) {
                LivingEntity o = (LivingEntity)entity;
                damageSource = this.damageSources().mobAttack(o);
            } else {
                damageSource = this.damageSources().magic();
            }
            DamageSource src = damageSource;
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(r, 1.0, r), x -> {
                Player p;
                return x.isAlive() && !(x instanceof TrapCrown) && (!(x instanceof Player) || !(p = (Player)x).isCreative() && !p.isSpectator());
            })) {
                if (!(e.distanceToSqr(this.getX(), e.getY(), this.getZ()) < r * r) || !(Math.abs(e.getY() - this.getY()) < 1.2)) continue;
                e.hurt(src, 2.0f);
                e.addEffect(new MobEffectInstance(V.effect(MobEffects.MOVEMENT_SLOWDOWN), 30, 1));
            }
        }
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}

