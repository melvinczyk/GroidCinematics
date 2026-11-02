package com.groid.cinematics.added.archaion.entities;

import com.groid.cinematics.added.archaion.entities.Archaic;
import com.groid.cinematics.added.archaion.entities.DeepslateSentinel;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class Wight
extends Skeleton
implements Archaic,
PowerableMob {
    public static final EntityDataAccessor<Boolean> IS_CHARGED = SynchedEntityData.defineId(Wight.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    @Nullable
    private UUID ownerUUID;

    public Wight(EntityType<? extends Wight> entityType, Level level) {
        super(entityType, level);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(IS_CHARGED, false);
    }

    @Override
    public boolean isCharged() {
        return (Boolean)this.entityData.get(IS_CHARGED);
    }

    public boolean isPowered() {
        return this.isCharged();
    }

    @Override
    public void setCharged(boolean charged) {
        this.entityData.set(IS_CHARGED, charged);
    }

    @Override
    @Nullable
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    @Override
    public void setOwnerUUID(@Nullable UUID ownerUUID) {
        this.ownerUUID = ownerUUID;
    }

    public void readAdditionalSaveData(CompoundTag input) {
        super.readAdditionalSaveData(input);
        this.setCharged(input.getBoolean("isCharged"));
        if (input.contains("ownerUUID")) {
            this.ownerUUID = UUID.fromString(input.getString("ownerUUID"));
        }
    }

    public void addAdditionalSaveData(CompoundTag output) {
        super.addAdditionalSaveData(output);
        output.putBoolean("isCharged", this.isCharged());
        if (this.ownerUUID != null) {
            output.putString("ownerUUID", this.ownerUUID.toString());
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.MAX_HEALTH, 22.0);
    }

    protected AbstractArrow getArrow(ItemStack projectile, float power) {
        AbstractArrow arrow = super.getArrow(projectile, power);
        if (arrow instanceof Arrow) {
            ((Arrow)arrow).addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 300));
            arrow.setBaseDamage(6.0);
        }
        return arrow;
    }

    public boolean hurt(DamageSource source, float damage) {
        float dmgResult = this.getVehicle() instanceof DeepslateSentinel ? damage * 0.5f : damage;
        return super.hurt(source, dmgResult);
    }

    protected SoundEvent getAmbientSound() {
        return SoundEvents.STRAY_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.STRAY_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.STRAY_DEATH;
    }

    protected SoundEvent getStepSound() {
        return SoundEvents.STRAY_STEP;
    }
}

