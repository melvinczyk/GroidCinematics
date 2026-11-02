package com.groid.cinematics.added.slopstrocity.content.entity.misc;

import com.groid.cinematics.added.slopstrocity.SlopstrocityMod;
import com.groid.cinematics.added.slopstrocity.content.entity.base.AnimatableEntity;
import com.groid.cinematics.added.slopstrocity.content.entity.boss.Slopstrocity;
import com.groid.cinematics.added.slopstrocity.util.EntityUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

public class SlopstrocityGoop
extends AnimatableEntity {
    public static final AttributeModifier GOOP_MOVEMENT_SLOWDOWN = new AttributeModifier(java.util.UUID.fromString("c3a7e9de-3a63-4c7b-9b57-5d9a1f2e6b01"), "slopstrocity:goop_slowdown", (double)-0.55f, AttributeModifier.Operation.MULTIPLY_TOTAL);   // GROID: 1.20.1 modifiers have a UUID, not a ResourceLocation id
    private static final EntityDataAccessor<Integer> LIFETIME = SynchedEntityData.defineId(SlopstrocityGoop.class, (EntityDataSerializer)EntityDataSerializers.INT);

    public SlopstrocityGoop(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(LIFETIME, 150);
    }

    public int getLifetime() {
        return (Integer)this.entityData.get(LIFETIME);
    }

    public void setLifetime(int totalLifetime) {
        this.entityData.set(LIFETIME, totalLifetime);
    }

    @Override
    protected void tickClientAnimations() {
    }

    @Override
    protected void tickServerAnimations() {
        for (LivingEntity potentialGoopTarget : EntityUtil.getAllEntitiesAround(this, 0.0, 0.0, 0.0, this.getBoundingBox().getSize())) {
            AttributeInstance movementSpeedAttrInst;
            if (potentialGoopTarget == null || potentialGoopTarget instanceof Slopstrocity || !potentialGoopTarget.isAlive() || !potentialGoopTarget.isAttackable() || potentialGoopTarget.noPhysics || !potentialGoopTarget.getAttributes().hasAttribute(Attributes.MOVEMENT_SPEED) || (movementSpeedAttrInst = potentialGoopTarget.getAttributes().getInstance(Attributes.MOVEMENT_SPEED)).hasModifier(GOOP_MOVEMENT_SLOWDOWN)) continue;
            movementSpeedAttrInst.addTransientModifier(GOOP_MOVEMENT_SLOWDOWN);
        }
        if (this.tickCount > this.getLifetime()) {
            this.discard();
        }
    }

    @Override
    protected void tickGeneralClient() {
    }

    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        this.setLifetime(compoundTag.getInt("Lifetime"));
        this.tickCount = compoundTag.getInt("TicksExisted");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        compoundTag.putInt("Lifetime", this.getLifetime());
        compoundTag.putInt("TicksExisted", this.tickCount);
    }
}

