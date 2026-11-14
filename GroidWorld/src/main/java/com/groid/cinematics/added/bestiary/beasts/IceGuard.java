/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.tags.DamageTypeTags
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Entity$RemovalReason
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.monster.Monster
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Blocks
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.GuardSounds;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

public abstract class IceGuard
extends Monster {
    @Nullable
    BlockPos post;

    protected IceGuard(EntityType<? extends IceGuard> type, Level level) {
        super(type, level);
    }

    protected int keepTo() {
        return 14;
    }

    void keep(BlockPos at) {
        this.post = at.immutable();
        this.restrictTo(this.post, this.keepTo());
        this.setPersistenceRequired();
    }

    public boolean hurt(DamageSource src, float amount) {
        if (src.is(DamageTypeTags.IS_FREEZING)) {
            return false;
        }
        if (src.is(DamageTypeTags.IS_FIRE)) {
            amount *= 1.5f;
        }
        return super.hurt(src, amount);
    }

    public boolean canFreeze() {
        return false;
    }

    public void die(DamageSource src) {
        super.die(src);
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel l = (ServerLevel)level;
            if (!this.isRemoved()) {
                l.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), this.getX(), this.getY() + (double)this.getBbHeight() * 0.5, this.getZ(), 30, (double)this.getBbWidth() * 0.4, (double)this.getBbHeight() * 0.3, (double)this.getBbWidth() * 0.4, 0.15);
                BeastFx.burst(l, BeastFx.SHARD, 0xDFF6FF, 1.1f, this.position().add(0.0, (double)this.getBbHeight() * 0.5, 0.0), 14, (double)this.getBbWidth() * 0.4, 0.3, 0.25);
            }
        }
    }

    protected void tickDeath() {
        if (++this.deathTime >= 2 && !this.level().isClientSide && !this.isRemoved()) {
            this.level().broadcastEntityEvent((Entity)this, (byte)60);
            this.remove(Entity.RemovalReason.KILLED);
        }
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.GLASS_BREAK;
    }

    public void playAmbientSound() {
        SoundEvent s = this.getAmbientSound();
        if (s != null) {
            this.playSound(s, this.getSoundVolume(), this.getVoicePitch());
        }
    }

    public void playSound(SoundEvent s, float volume, float pitch) {
        super.playSound(s, volume, pitch);
        SoundEvent ice = GuardSounds.iceOf(s);
        if (ice != null) {
            super.playSound(ice, volume, pitch);
        }
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.post != null) {
            tag.putLong("Post", this.post.asLong());
        }
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Post")) {
            this.keep(BlockPos.of((long)tag.getLong("Post")));
        }
    }

    public boolean removeWhenFarAway(double d) {
        return this.post == null && super.removeWhenFarAway(d);
    }
}

