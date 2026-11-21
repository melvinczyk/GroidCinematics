/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions
 *  com.groid.cinematics.added.lab.iron.AbstractSpell
 *  com.groid.cinematics.added.lab.iron.DamageSources
 *  com.groid.cinematics.added.lab.iron.ISSDamageTypes
 *  com.groid.cinematics.added.lab.iron.ParticleHelper
 *  javax.annotation.Nullable
 *  net.minecraft.core.Holder
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraftforge.network.NetworkHooks
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.lab.entity.misc.elemental_burn_effect;

import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.LabSpells;
import com.groid.cinematics.added.lab.particle.glowing_enchantment.GlowingEnchantmentParticleOptions;
import com.groid.cinematics.added.lab.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import com.groid.cinematics.added.lab.iron.AbstractSpell;
import com.groid.cinematics.added.lab.iron.DamageSources;
import com.groid.cinematics.added.lab.iron.ISSDamageTypes;
import com.groid.cinematics.added.lab.iron.ParticleHelper;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Vector3f;

public class ElementalBurnEffectEntity
extends Entity {
    private static final int DAMAGE_INTERVAL_TICKS = 20;
    private static final EntityDataAccessor<Float> DAMAGE = SynchedEntityData.defineId(ElementalBurnEffectEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> MAX_AGE = SynchedEntityData.defineId(ElementalBurnEffectEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Optional<UUID>> TARGET_UUID = SynchedEntityData.defineId(ElementalBurnEffectEntity.class, (EntityDataSerializer)EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Optional<UUID>> CASTER_UUID = SynchedEntityData.defineId(ElementalBurnEffectEntity.class, (EntityDataSerializer)EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> ELEMENT_TYPE = SynchedEntityData.defineId(ElementalBurnEffectEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private Entity cachedTarget;
    private Entity cachedCaster;
    private float damagePerSecond;
    private DamageSource damageSource;
    public static final int ELEMENT_NATURE = 0;
    public static final int ELEMENT_FIRE = 1;
    public static final int ELEMENT_AQUA = 2;
    public static final int ELEMENT_LUNA = 4;

    public ElementalBurnEffectEntity(EntityType<? extends ElementalBurnEffectEntity> entityType, Level level) {
        super(entityType, level);
        this.noCulling = true;
        this.noPhysics = true;
    }

    public ElementalBurnEffectEntity(Level level, Entity target, Entity caster, float totalDamage, int durationTicks, int elementType) {
        this((EntityType<? extends ElementalBurnEffectEntity>)((EntityType)LabEntities.ELEMENTAL_BURN_EFFECT.get()), level);
        this.setTarget(target);
        this.setCaster(caster);
        this.setMaxAge(durationTicks);
        this.setElementType(elementType);
        int damageTicks = durationTicks / 20;
        this.damagePerSecond = damageTicks > 0 ? totalDamage / (float)damageTicks : totalDamage;
        this.setDamage(this.damagePerSecond);
        this.updatePosition();
    }

    protected void defineSynchedData() {
        this.entityData.define(DAMAGE, Float.valueOf(0.0f));
        this.entityData.define(MAX_AGE, 200);
        this.entityData.define(TARGET_UUID, Optional.empty());
        this.entityData.define(CASTER_UUID, Optional.empty());
        this.entityData.define(ELEMENT_TYPE, 0);
    }

    public void tick() {
        super.tick();
        Entity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            this.discard();
            return;
        }
        this.updatePosition();
        if (this.level().isClientSide) {
            this.spawnElementalParticles(target);
        }
        if (!this.level().isClientSide) {
            if (this.tickCount >= this.getMaxAge()) {
                this.discard();
                return;
            }
            if (this.tickCount % 20 == 0 && target instanceof LivingEntity) {
                LivingEntity livingTarget = (LivingEntity)target;
                Entity caster = this.getCaster();
                if (this.damageSource == null) {
                    this.damageSource = this.buildDamageSource(livingTarget, caster);
                }
                DamageSources.ignoreNextKnockback((LivingEntity)livingTarget);
                livingTarget.hurt(this.damageSource, this.damagePerSecond);
                livingTarget.invulnerableTime = 0;
            }
        }
    }

    private DamageSource buildDamageSource(LivingEntity target, @Nullable Entity caster) {
        int element = this.getElementType();
        if (element == 4) {
            return ((AbstractSpell)LabSpells.RIFT_OF_WANING_MOON_SPELL.get()).getDamageSource(this, caster);
        }
        Holder holder = element == 1 ? DamageSources.getHolderFromResource(target, (ResourceKey)ISSDamageTypes.FIRE_MAGIC) : (element == 0 ? DamageSources.getHolderFromResource(target, (ResourceKey)ISSDamageTypes.NATURE_MAGIC) : DamageSources.getHolderFromResource(target, TravelopticsDamageTypes.AQUA_MAGIC));
        return caster != null ? new DamageSource(holder, this, caster) : new DamageSource(holder);
    }

    private void updatePosition() {
        Entity target = this.getTarget();
        if (target != null) {
            this.setPos(target.getX(), target.getY() + (double)target.getBbHeight() / 2.0, target.getZ());
        }
    }

    private void spawnElementalParticles(Entity target) {
        AABB bb = target.getBoundingBox();
        double bbW = bb.getXsize();
        double bbH = bb.getYsize();
        double cx = target.getX();
        double cy = target.getY();
        double cz = target.getZ();
        switch (this.getElementType()) {
            case 1: {
                for (int i = 0; i < 1; ++i) {
                    double x = cx + (this.random.nextDouble() - 0.5) * bbW;
                    double y = cy + this.random.nextDouble() * bbH;
                    double z = cz + (this.random.nextDouble() - 0.5) * bbW;
                    double motionX = (this.random.nextDouble() - 0.5) * 0.05;
                    double motionY = 0.08 + this.random.nextDouble() * 0.1;
                    double motionZ = (this.random.nextDouble() - 0.5) * 0.05;
                    this.level().addParticle(ParticleHelper.FIERY_SMOKE, x, y, z, motionX, motionY, motionZ);
                }
                break;
            }
            case 0: {
                for (int i = 0; i < 1; ++i) {
                    double x = cx + (this.random.nextDouble() - 0.5) * bbW;
                    double y = cy + this.random.nextDouble() * bbH;
                    double z = cz + (this.random.nextDouble() - 0.5) * bbW;
                    double motionX = (this.random.nextDouble() - 0.5) * 0.04;
                    double motionY = 0.05 + this.random.nextDouble() * 0.07;
                    double motionZ = (this.random.nextDouble() - 0.5) * 0.04;
                    this.level().addParticle((ParticleOptions)LabParticles.ACIDIC_SMOKE_PARTICLE.get(), x, y, z, motionX, motionY, motionZ);
                }
                break;
            }
            case 2: {
                double z;
                double y;
                double x;
                int i;
                for (i = 0; i < 2; ++i) {
                    x = cx + (this.random.nextDouble() - 0.5) * bbW;
                    y = cy + this.random.nextDouble() * bbH;
                    z = cz + (this.random.nextDouble() - 0.5) * bbW;
                    int rand = this.random.nextInt(20) - 10;
                    int r = Math.max(0, Math.min(255, 117 + rand));
                    int g = Math.max(0, Math.min(255, 212 + rand));
                    int b = Math.max(0, Math.min(255, 255 + rand));
                    this.level().addParticle((ParticleOptions)new CustomPoofParticleOptions(r, g, b, 0.08f), x, y, z, 0.0, -0.01, 0.0);
                }
                for (i = 0; i < 4; ++i) {
                    x = cx + (this.random.nextDouble() - 0.5) * bbW;
                    y = cy + this.random.nextDouble() * bbH * 0.5;
                    z = cz + (this.random.nextDouble() - 0.5) * bbW;
                    double motionY = 0.08 + this.random.nextDouble() * 0.1;
                    this.level().addParticle((ParticleOptions)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), x, y, z, 0.0, motionY, 0.0);
                }
                break;
            }
            case 4: {
                for (int i = 0; i < 3; ++i) {
                    double x = cx + (this.random.nextDouble() - 0.5) * bbW;
                    double y = cy + this.random.nextDouble() * bbH;
                    double z = cz + (this.random.nextDouble() - 0.5) * bbW;
                    this.level().addParticle((ParticleOptions)new GlowingEnchantmentParticleOptions(new Vector3f(0.72549f, 0.741176f, 0.894118f), 0.06f, false, 10), x, y, z, 0.0, 0.02, 0.0);
                }
                break;
            }
        }
    }

    @Nullable
    public Entity getTarget() {
        if (this.cachedTarget != null && !this.cachedTarget.isRemoved()) {
            return this.cachedTarget;
        }
        Optional targetUUID = (Optional)this.entityData.get(TARGET_UUID);
        if (targetUUID.isPresent()) {
            Level level = this.level();
            if (level instanceof ServerLevel) {
                ServerLevel serverLevel = (ServerLevel)level;
                Entity entity = serverLevel.getEntity((UUID)targetUUID.get());
                if (entity != null) {
                    this.cachedTarget = entity;
                    return entity;
                }
            } else {
                for (Entity entity : this.level().getEntitiesOfClass(Entity.class, this.getBoundingBox().inflate(32.0))) {
                    if (!entity.getUUID().equals(targetUUID.get())) continue;
                    this.cachedTarget = entity;
                    return entity;
                }
            }
        }
        this.cachedTarget = null;
        return null;
    }

    public void setTarget(Entity target) {
        if (target != null) {
            this.entityData.set(TARGET_UUID, Optional.of(target.getUUID()));
            this.cachedTarget = target;
        } else {
            this.entityData.set(TARGET_UUID, Optional.empty());
            this.cachedTarget = null;
        }
    }

    @Nullable
    public Entity getCaster() {
        ServerLevel serverLevel;
        Entity entity;
        Level level;
        if (this.cachedCaster != null && this.cachedCaster.isAlive()) {
            return this.cachedCaster;
        }
        Optional casterUUID = (Optional)this.entityData.get(CASTER_UUID);
        if (casterUUID.isPresent() && (level = this.level()) instanceof ServerLevel && (entity = (serverLevel = (ServerLevel)level).getEntity((UUID)casterUUID.get())) != null && entity.isAlive()) {
            this.cachedCaster = entity;
            return this.cachedCaster;
        }
        return null;
    }

    public void setCaster(Entity caster) {
        if (caster != null) {
            this.entityData.set(CASTER_UUID, Optional.of(caster.getUUID()));
            this.cachedCaster = caster;
        } else {
            this.entityData.set(CASTER_UUID, Optional.empty());
            this.cachedCaster = null;
        }
    }

    public float getDamage() {
        return ((Float)this.entityData.get(DAMAGE)).floatValue();
    }

    public void setDamage(float damage) {
        this.entityData.set(DAMAGE, Float.valueOf(damage));
    }

    public int getMaxAge() {
        return (Integer)this.entityData.get(MAX_AGE);
    }

    public void setMaxAge(int maxAge) {
        this.entityData.set(MAX_AGE, maxAge);
    }

    public int getElementType() {
        return (Integer)this.entityData.get(ELEMENT_TYPE);
    }

    public void setElementType(int elementType) {
        this.entityData.set(ELEMENT_TYPE, elementType);
    }

    public boolean isPushable() {
        return false;
    }

    public boolean canBeCollidedWith() {
        return false;
    }

    public boolean isPickable() {
        return false;
    }

    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 4096.0;
    }

    protected void addAdditionalSaveData(CompoundTag compound) {
        Optional casterUUID;
        compound.putFloat("Damage", this.getDamage());
        compound.putInt("MaxAge", this.getMaxAge());
        compound.putInt("ElementType", this.getElementType());
        Optional targetUUID = (Optional)this.entityData.get(TARGET_UUID);
        if (targetUUID.isPresent()) {
            compound.putUUID("TargetUUID", (UUID)targetUUID.get());
        }
        if ((casterUUID = (Optional)this.entityData.get(CASTER_UUID)).isPresent()) {
            compound.putUUID("CasterUUID", (UUID)casterUUID.get());
        }
    }

    protected void readAdditionalSaveData(CompoundTag compound) {
        this.setDamage(compound.getFloat("Damage"));
        this.setMaxAge(compound.getInt("MaxAge"));
        this.setElementType(compound.getInt("ElementType"));
        if (compound.hasUUID("TargetUUID")) {
            this.entityData.set(TARGET_UUID, Optional.of(compound.getUUID("TargetUUID")));
        }
        if (compound.hasUUID("CasterUUID")) {
            this.entityData.set(CASTER_UUID, Optional.of(compound.getUUID("CasterUUID")));
        }
        this.damagePerSecond = this.getDamage();
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public static void applyBurnEffect(Entity target, Entity caster, float damagePerSecond, int durationTicks, int elementType) {
        if (target == null || target.level().isClientSide) {
            return;
        }
        ElementalBurnEffectEntity.removeBurnEffect(target);
        ElementalBurnEffectEntity effect = new ElementalBurnEffectEntity(target.level(), target, caster, damagePerSecond, durationTicks, elementType);
        target.level().addFreshEntity(effect);
    }

    public static void removeBurnEffect(Entity target) {
        if (target == null) {
            return;
        }
        AABB searchArea = new AABB(target.getX() - 0.5, target.getY() - 0.5, target.getZ() - 0.5, target.getX() + 0.5, target.getY() + (double)target.getBbHeight() + 0.5, target.getZ() + 0.5);
        var effects = target.level().getEntitiesOfClass(ElementalBurnEffectEntity.class, searchArea);
        for (ElementalBurnEffectEntity effect : effects) {
            Entity effectTarget = effect.getTarget();
            if (effectTarget == null || !effectTarget.equals(target)) continue;
            effect.discard();
        }
    }

    public static boolean hasBurnEffect(Entity target) {
        if (target == null) {
            return false;
        }
        AABB searchArea = new AABB(target.getX() - 0.5, target.getY() - 0.5, target.getZ() - 0.5, target.getX() + 0.5, target.getY() + (double)target.getBbHeight() + 0.5, target.getZ() + 0.5);
        var effects = target.level().getEntitiesOfClass(ElementalBurnEffectEntity.class, searchArea);
        for (ElementalBurnEffectEntity effect : effects) {
            Entity effectTarget = effect.getTarget();
            if (effectTarget == null || !effectTarget.equals(target)) continue;
            return true;
        }
        return false;
    }
}

