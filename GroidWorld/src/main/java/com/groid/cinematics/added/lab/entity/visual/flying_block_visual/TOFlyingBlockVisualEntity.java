/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.HolderGetter
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.nbt.NbtUtils
 *  net.minecraft.nbt.Tag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.MoverType
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.AABB
 */
package com.groid.cinematics.added.lab.entity.visual.flying_block_visual;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class TOFlyingBlockVisualEntity
extends Entity {
    public static float GRAVITY = 0.1f;
    public double prevMotionX;
    public double prevMotionY;
    public double prevMotionZ;
    private boolean hasLanded = false;
    private static final EntityDataAccessor<BlockState> BLOCK_STATE = SynchedEntityData.defineId(TOFlyingBlockVisualEntity.class, (EntityDataSerializer)EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(TOFlyingBlockVisualEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TICKS_EXISTED = SynchedEntityData.defineId(TOFlyingBlockVisualEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> IS_FLYING = SynchedEntityData.defineId(TOFlyingBlockVisualEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> PLAY_IMPACT_SOUND = SynchedEntityData.defineId(TOFlyingBlockVisualEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> PARTICLE_COUNT = SynchedEntityData.defineId(TOFlyingBlockVisualEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BOUNCE_COUNT = SynchedEntityData.defineId(TOFlyingBlockVisualEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);

    public TOFlyingBlockVisualEntity(EntityType<?> entityTypeIn, Level worldIn) {
        super(entityTypeIn, worldIn);
        this.setBlock(Blocks.DIRT.defaultBlockState());
        this.setDuration(100);
        BlockState bs = this.getBlock();
        if (bs.is(Blocks.SLIME_BLOCK) || bs.is(Blocks.HONEY_BLOCK)) {
            this.setBounceCount(2);
        }
    }

    public TOFlyingBlockVisualEntity(EntityType<?> entityTypeIn, Level worldIn, int duration, BlockState blockState) {
        super(entityTypeIn, worldIn);
        this.setBlock(blockState);
        this.setDuration(duration);
        BlockState bs = this.getBlock();
        if (bs.is(Blocks.SLIME_BLOCK) || bs.is(Blocks.HONEY_BLOCK)) {
            this.setBounceCount(2);
        }
    }

    public TOFlyingBlockVisualEntity(EntityType<?> entityTypeIn, Level worldIn, int duration, BlockState blockState, boolean playImpactSound, int particleCount, int bounceCount) {
        super(entityTypeIn, worldIn);
        this.setBlock(blockState);
        this.setDuration(duration);
        this.setPlayImpactSound(playImpactSound);
        this.setParticleCount(particleCount);
        this.setBounceCount(bounceCount);
        BlockState bs = this.getBlock();
        if (bs.is(Blocks.SLIME_BLOCK) || bs.is(Blocks.HONEY_BLOCK)) {
            this.setBounceCount(2);
        }
    }

    protected void defineSynchedData() {
        this.getEntityData().define(BLOCK_STATE, Blocks.DIRT.defaultBlockState());
        this.getEntityData().define(DURATION, 70);
        this.getEntityData().define(TICKS_EXISTED, 0);
        this.getEntityData().define(IS_FLYING, true);
        this.getEntityData().define(PLAY_IMPACT_SOUND, true);
        this.getEntityData().define(PARTICLE_COUNT, 3);
        this.getEntityData().define(BOUNCE_COUNT, 0);
    }

    protected void readAdditionalSaveData(CompoundTag compound) {
        Tag blockStateCompound = compound.get("block");
        if (blockStateCompound != null) {
            BlockState blockState = NbtUtils.readBlockState((HolderGetter)this.level().holderLookup(Registries.BLOCK), (CompoundTag)((CompoundTag)blockStateCompound));
            this.setBlock(blockState);
        }
        this.setDuration(compound.getInt("duration"));
        this.tickCount = compound.getInt("ticksExisted");
        this.setFlying(compound.getBoolean("isFlying"));
        this.setPlayImpactSound(compound.getBoolean("playImpactSound"));
        this.hasLanded = compound.getBoolean("hasLanded");
        this.setParticleCount(compound.getInt("particleCount"));
        this.setBounceCount(compound.getInt("bounceCount"));
    }

    protected void addAdditionalSaveData(CompoundTag compound) {
        BlockState blockState = this.getBlock();
        if (blockState != null) {
            compound.put("block", (Tag)NbtUtils.writeBlockState((BlockState)blockState));
        }
        compound.putInt("duration", this.getDuration());
        compound.putInt("ticksExisted", this.tickCount);
        compound.putBoolean("isFlying", this.isFlying());
        compound.putBoolean("playImpactSound", this.shouldPlayImpactSound());
        compound.putBoolean("hasLanded", this.hasLanded);
        compound.putInt("particleCount", this.getParticleCount());
        compound.putInt("bounceCount", this.getBounceCount());
    }

    public BlockState getBlock() {
        return (BlockState)this.getEntityData().get(BLOCK_STATE);
    }

    public void setBlock(BlockState block) {
        this.getEntityData().set(BLOCK_STATE, block);
    }

    public int getDuration() {
        return (Integer)this.getEntityData().get(DURATION);
    }

    public void setDuration(int duration) {
        this.getEntityData().set(DURATION, duration);
    }

    public int getTicksExisted() {
        return (Integer)this.getEntityData().get(TICKS_EXISTED);
    }

    public void setTicksExisted(int ticksExisted) {
        this.getEntityData().set(TICKS_EXISTED, ticksExisted);
    }

    public boolean isFlying() {
        return (Boolean)this.getEntityData().get(IS_FLYING);
    }

    private void setFlying(boolean flying) {
        this.getEntityData().set(IS_FLYING, flying);
    }

    public boolean shouldPlayImpactSound() {
        return (Boolean)this.getEntityData().get(PLAY_IMPACT_SOUND);
    }

    public void setPlayImpactSound(boolean play) {
        this.getEntityData().set(PLAY_IMPACT_SOUND, play);
    }

    public int getParticleCount() {
        return (Integer)this.getEntityData().get(PARTICLE_COUNT);
    }

    public void setParticleCount(int count) {
        this.getEntityData().set(PARTICLE_COUNT, Math.max(0, count));
    }

    public int getBounceCount() {
        return (Integer)this.getEntityData().get(BOUNCE_COUNT);
    }

    public void setBounceCount(int count) {
        this.getEntityData().set(BOUNCE_COUNT, Math.max(0, count));
    }

    public void onAddedToWorld() {
        if (this.getDeltaMovement().x() > 0.0 || this.getDeltaMovement().z() > 0.0) {
            this.setYRot((float)(57.29577951308232 * Math.atan2(this.getDeltaMovement().x(), this.getDeltaMovement().z())));
        }
        this.setXRot(this.getXRot() + this.random.nextFloat() * 360.0f);
        super.onAddedToWorld();
    }

    public void tick() {
        boolean isCurrentlyFlying;
        this.prevMotionX = this.getDeltaMovement().x;
        this.prevMotionY = this.getDeltaMovement().y;
        this.prevMotionZ = this.getDeltaMovement().z;
        super.tick();
        boolean wasFlying = this.isFlying();
        boolean bl = isCurrentlyFlying = !this.onGround() && (Math.abs(this.getDeltaMovement().x) > 0.01 || Math.abs(this.getDeltaMovement().y) > 0.01 || Math.abs(this.getDeltaMovement().z) > 0.01);
        if (wasFlying && this.onGround() && !this.hasLanded) {
            this.playImpactSound();
        }
        if (wasFlying && this.onGround() && this.getBounceCount() > 0) {
            this.applyBounce();
        }
        if (wasFlying != isCurrentlyFlying) {
            this.setFlying(isCurrentlyFlying);
        }
        this.setDeltaMovement(this.getDeltaMovement().subtract(0.0, (double)GRAVITY, 0.0));
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
        } else {
            this.setXRot(this.getXRot() + 15.0f);
        }
        this.move(MoverType.SELF, this.getDeltaMovement());
        if (this.level().isClientSide && this.isFlying()) {
            this.spawnTrailParticles();
        }
        if (this.tickCount > this.getDuration()) {
            this.discard();
        }
    }

    private void playImpactSound() {
        BlockState blockState;
        if (!this.level().isClientSide && this.shouldPlayImpactSound() && !(blockState = this.getBlock()).isAir()) {
            SoundType soundType = blockState.getSoundType();
            double velocity = Math.sqrt(this.prevMotionX * this.prevMotionX + this.prevMotionY * this.prevMotionY + this.prevMotionZ * this.prevMotionZ);
            float volume = Math.min(1.0f, (float)velocity * 2.0f);
            float pitch = 0.8f + this.random.nextFloat() * 0.4f;
            this.level().playSound(null, this.blockPosition(), soundType.getPlaceSound(), SoundSource.BLOCKS, volume, pitch);
        }
    }

    private void applyBounce() {
        double vy = this.prevMotionY;
        if (vy < -0.01) {
            int remaining = this.getBounceCount();
            double damping = 0.6 + (double)(remaining - 1) * 0.12;
            damping = Math.min(damping, 0.9);
            double newVy = -vy * damping;
            this.setDeltaMovement(this.getDeltaMovement().x * 0.65, newVy, this.getDeltaMovement().z * 0.65);
            this.setBounceCount(remaining - 1);
            this.hasLanded = false;
        } else {
            this.hasLanded = true;
        }
    }

    private void spawnTrailParticles() {
        BlockState blockState = this.getBlock();
        if (blockState.isAir()) {
            return;
        }
        AABB bb = this.getBoundingBox();
        int particleCount = Math.max(0, this.getParticleCount() - 1) + this.random.nextInt(Math.max(1, this.getParticleCount()));
        for (int i = 0; i < particleCount; ++i) {
            double d0 = bb.minX + (bb.maxX - bb.minX) * this.random.nextDouble();
            double d1 = bb.minY + (bb.maxY - bb.minY) * this.random.nextDouble();
            double d2 = bb.minZ + (bb.maxZ - bb.minZ) * this.random.nextDouble();
            double d3 = (this.random.nextDouble() - 0.5) * 0.08;
            double d4 = (this.random.nextDouble() - 0.5) * 0.08;
            double d5 = (this.random.nextDouble() - 0.5) * 0.08;
            this.level().addParticle((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, blockState), d0, d1, d2, d3, d4, d5);
        }
    }
}

