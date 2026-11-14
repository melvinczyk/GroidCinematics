/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.MoverType
 *  net.minecraft.world.entity.item.ItemEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.entity;

import com.groid.cinematics.added.bestiary.SkarrnMod;
import com.groid.cinematics.added.bestiary.SkarrnSounds;
import com.groid.cinematics.added.bestiary.fx.SkarrnFx;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SkarrnCorpseEntity
extends Entity {
    private static final EntityDataAccessor<Byte> BROKEN = SynchedEntityData.defineId(SkarrnCorpseEntity.class, (EntityDataSerializer)EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> HURT = SynchedEntityData.defineId(SkarrnCorpseEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final float BREAK_AT = 60.0f;
    private float damage;
    private int sinceHit;

    public SkarrnCorpseEntity(EntityType<? extends SkarrnCorpseEntity> type, Level level) {
        super(type, level);
    }

    protected void defineSynchedData() {
        SyncBuilder b = new SyncBuilder(this.entityData);
        b.define(BROKEN, (byte)0);
        b.define(HURT, 0);
    }

    public void setBroken(int mask) {
        this.entityData.set(BROKEN, ((byte)mask));
    }

    public int broken() {
        return ((Byte)this.entityData.get(BROKEN)).byteValue();
    }

    public int hurtTime() {
        return (Integer)this.entityData.get(HURT);
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (this.hurtTime() > 0) {
                this.entityData.set(HURT, (this.hurtTime() - 1));
            }
            if (++this.sinceHit > 60) {
                this.damage = Math.max(0.0f, this.damage - 0.5f);
            }
        }
        Vec3 v = this.getDeltaMovement();
        if (!this.onGround()) {
            v = v.add(0.0, -0.04, 0.0);
        }
        v = v.multiply(0.5, 0.98, 0.5);
        this.setDeltaMovement(v);
        this.move(MoverType.SELF, v);
        if (this.onGround()) {
            this.setDeltaMovement(this.getDeltaMovement().multiply(1.0, 0.0, 1.0));
        }
    }

    public InteractionResult interact(Player player, InteractionHand hand) {
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (this.isRemoved()) {
            return InteractionResult.PASS;
        }
        ServerLevel sl = (ServerLevel)this.level();
        Vec3 c = this.position().add(0.0, 0.9, 0.0);
        SkarrnFx.flash(sl, c, 2.6f, this.random);
        SkarrnFx.burst(sl, c, 2.2f, this.random);
        for (int i = 0; i < 5; ++i) {
            Vec3 a = c.add((this.random.nextDouble() - 0.5) * 2.4, this.random.nextDouble() * 0.9, (this.random.nextDouble() - 0.5) * 2.4);
            SkarrnFx.bolt(sl, a, a.add((this.random.nextDouble() - 0.5) * 3.0, 1.2 + this.random.nextDouble() * 1.6, (this.random.nextDouble() - 0.5) * 3.0), this.random, this, 0.7f);
        }
        sl.playSound(null, this.getX(), this.getY() + 0.8, this.getZ(), SkarrnSounds.THUNDER.get(), SoundSource.NEUTRAL, 2.2f, 1.25f);
        sl.playSound(null, this.getX(), this.getY() + 0.8, this.getZ(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.NEUTRAL, 1.6f, 0.7f);
        ItemEntity drop = null;   // GROID: no items
        drop.setDeltaMovement(0.0, 0.24, 0.0);
        drop.setPickUpDelay(12);
        sl.addFreshEntity((Entity)drop);
        this.discard();
        return InteractionResult.CONSUME;
    }

    public boolean hurt(DamageSource source, float amount) {
        Player p;
        block7: {
            block6: {
                if (this.level().isClientSide || this.isRemoved()) {
                    return true;
                }
                Entity entity = source.getDirectEntity();
                if (!(entity instanceof Player)) break block6;
                p = (Player)entity;
                if (!this.isInvulnerableTo(source)) break block7;
            }
            return false;
        }
        if (p.getAbilities().instabuild) {
            this.discard();
            return true;
        }
        this.damage += 4.0f + amount * 2.0f;
        this.sinceHit = 0;
        this.entityData.set(HURT, 10);
        this.level().playSound(null, this.getX(), this.getY() + 0.8, this.getZ(), SoundEvents.BASALT_HIT, SoundSource.BLOCKS, 1.2f, 0.6f + 0.2f * this.random.nextFloat());
        if (this.damage >= 60.0f) {
            this.level().playSound(null, this.getX(), this.getY() + 0.8, this.getZ(), SoundEvents.BASALT_BREAK, SoundSource.BLOCKS, 1.4f, 0.55f);
            this.discard();
        }
        return true;
    }

    public boolean isPickable() {
        return !this.isRemoved();
    }

    public boolean isAttackable() {
        return true;
    }

    public boolean canBeCollidedWith() {
        return true;
    }

    public boolean isPushable() {
        return false;
    }

    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(2.0, 1.5, 2.0);
    }

    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 25600.0;
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setBroken(tag.getByte("Broken"));
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putByte("Broken", (byte)this.broken());
    }
}

