package com.groid.cinematics.added.infinitygolem.entity;

import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModEntities;
import com.groid.cinematics.added.infinitygolem.procedures.MagmaBlastOnEntityTickUpdateProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.ShockwaveEntityIsHurtProcedure;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.registries.ForgeRegistries;

public class MagmaBlastEntity
extends PathfinderMob {
    public static final EntityDataAccessor<Integer> DATA_lifeTime = SynchedEntityData.defineId(MagmaBlastEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> DATA_maxLifeTime = SynchedEntityData.defineId(MagmaBlastEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);

    public MagmaBlastEntity(PlayMessages.SpawnEntity packet, Level world) {
        this((EntityType<MagmaBlastEntity>)((EntityType)InfinitygolemModEntities.MAGMA_BLAST.get()), world);
    }

    public MagmaBlastEntity(EntityType<MagmaBlastEntity> type, Level world) {
        super(type, world);
        this.setMaxUpStep(8.0f);
        this.xpReward = 0;
        this.setNoAi(false);
        this.setPersistenceRequired();
    }

    public void setHealth(float input) {
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }

    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_lifeTime, 0);
        this.entityData.define(DATA_maxLifeTime, 0);
    }

    protected void registerGoals() {
        super.registerGoals();
    }

    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    public SoundEvent getHurtSound(DamageSource ds) {
        return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.hurt"));
    }

    public SoundEvent getDeathSound() {
        return (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.death"));
    }

    public boolean hurt(DamageSource damagesource, float amount) {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        Level world = this.level();
        MagmaBlastEntity entity = this;
        Entity sourceentity = damagesource.getEntity();
        Entity immediatesourceentity = damagesource.getDirectEntity();
        if (!ShockwaveEntityIsHurtProcedure.execute()) {
            return false;
        }
        return super.hurt(damagesource, amount);
    }

    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("DatalifeTime", ((Integer)this.entityData.get(DATA_lifeTime)).intValue());
        compound.putInt("DatamaxLifeTime", ((Integer)this.entityData.get(DATA_maxLifeTime)).intValue());
    }

    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("DatalifeTime")) {
            this.entityData.set(DATA_lifeTime, compound.getInt("DatalifeTime"));
        }
        if (compound.contains("DatamaxLifeTime")) {
            this.entityData.set(DATA_maxLifeTime, compound.getInt("DatamaxLifeTime"));
        }
    }

    public void baseTick() {
        super.baseTick();
        MagmaBlastOnEntityTickUpdateProcedure.execute((LevelAccessor)this.level(), this.getX(), this.getY(), this.getZ(), (Entity)this);
    }

    public boolean isPushable() {
        return false;
    }

    protected void doPush(Entity entityIn) {
    }

    protected void pushEntities() {
    }

    public static void init() {
    }

    public static AttributeSupplier.Builder createAttributes() {
        AttributeSupplier.Builder builder = Mob.createMobAttributes();
        builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
        builder = builder.add(Attributes.MAX_HEALTH, 10.0);
        builder = builder.add(Attributes.ARMOR, 0.0);
        builder = builder.add(Attributes.ATTACK_DAMAGE, 3.0);
        builder = builder.add(Attributes.FOLLOW_RANGE, 16.0);
        return builder;
    }
}

