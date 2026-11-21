/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.alexmodguy.alexscaves.server.entity.item.WaveEntity
 *  com.github.alexmodguy.alexscaves.server.entity.living.DeepOneBaseEntity
 *  com.groid.cinematics.added.lab.iron.AbstractSpell
 *  com.groid.cinematics.added.lab.iron.DamageSources
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraftforge.network.PlayMessages$SpawnEntity
 */
package com.groid.cinematics.added.lab.entity.extended_projectiles.extended_wave;

import com.groid.cinematics.added.lab.LabEffects;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabSpells;
import com.github.alexmodguy.alexscaves.server.entity.item.WaveEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.DeepOneBaseEntity;
import com.groid.cinematics.added.lab.iron.AbstractSpell;
import com.groid.cinematics.added.lab.iron.DamageSources;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.PlayMessages;

public class ExtendedWaveEntity
extends WaveEntity {
    private float damageAmount;
    private int wetAmplifier = 1;

    public ExtendedWaveEntity(EntityType<? extends WaveEntity> entityType, Level level) {
        super(entityType, level);
    }

    public ExtendedWaveEntity(Level level, LivingEntity shooter) {
        super(level, shooter);
    }

    public ExtendedWaveEntity(PlayMessages.SpawnEntity spawnEntity, Level level) {
        super((EntityType)LabEntities.EXTENDED_WAVE.get(), level);
    }

    public void setDamageAmount(float damageAmount) {
        this.damageAmount = damageAmount;
    }

    public float getDamageAmount() {
        return this.damageAmount;
    }

    public int getWetAmplifier() {
        return this.wetAmplifier;
    }

    public void setWetAmplifier(int wetAmplifier) {
        this.wetAmplifier = wetAmplifier;
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.modifiedAttackEntities();
        }
    }

    private void modifiedAttackEntities() {
        AABB bashBox = this.getBoundingBox().inflate(0.5, 0.5, 0.5);
        LivingEntity owner = this.getOwner();
        DamageSource damageSource = owner instanceof Player ? ((AbstractSpell)LabSpells.TSUNAMI_SPELL.get()).getDamageSource(this, owner) : this.damageSources().indirectMagic(this, owner);
        for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, bashBox)) {
            if (this.isAlliedTo(entity) || entity instanceof DeepOneBaseEntity || owner != null && (owner.equals(entity) || owner.isAlliedTo(entity))) continue;
            DamageSources.applyDamage(entity, (float)this.getDamageAmount(), (DamageSource)damageSource);
            entity.addEffect(new MobEffectInstance((MobEffect)LabEffects.WET.get(), 200, this.getWetAmplifier()));
        }
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("DamageAmount")) {
            this.damageAmount = tag.getFloat("DamageAmount");
        }
        if (tag.contains("WetAmplifier", 3)) {
            this.wetAmplifier = tag.getInt("WetAmplifier");
        }
    }

    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putFloat("DamageAmount", this.damageAmount);
        compoundTag.putInt("WetAmplifier", this.wetAmplifier);
    }
}

