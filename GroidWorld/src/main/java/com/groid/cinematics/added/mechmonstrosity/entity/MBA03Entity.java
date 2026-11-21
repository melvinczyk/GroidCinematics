/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.projectile.AbstractArrow
 *  net.minecraft.world.entity.projectile.ItemSupplier
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.phys.BlockHitResult
 *  net.minecraft.world.phys.EntityHitResult
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.network.NetworkHooks
 *  net.minecraftforge.network.PlayMessages$SpawnEntity
 *  net.minecraftforge.registries.ForgeRegistries
 */
package com.groid.cinematics.added.mechmonstrosity.entity;

import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntities;
import com.groid.cinematics.added.mechmonstrosity.procedures.MBA03HITProcedure;
import com.groid.cinematics.added.mechmonstrosity.procedures.MBA03TICKProcedure;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.PlayMessages;
import net.minecraftforge.registries.ForgeRegistries;

@OnlyIn(value=Dist.CLIENT, _interface=ItemSupplier.class)
public class MBA03Entity
extends AbstractArrow
implements ItemSupplier {
    public MBA03Entity(PlayMessages.SpawnEntity packet, Level world) {
        super((EntityType)MechmonstrosityModEntities.MBA_03.get(), world);
    }

    public MBA03Entity(EntityType<? extends MBA03Entity> type, Level world) {
        super(type, world);
    }

    public MBA03Entity(EntityType<? extends MBA03Entity> type, double x, double y, double z, Level world) {
        super(type, x, y, z, world);
    }

    public MBA03Entity(EntityType<? extends MBA03Entity> type, LivingEntity entity, Level world) {
        super(type, entity, world);
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }

    @OnlyIn(value=Dist.CLIENT)
    public ItemStack getItem() {
        return ItemStack.EMPTY;
    }

    protected ItemStack getPickupItem() {
        return ItemStack.EMPTY;
    }

    protected void doPostHurtEffects(LivingEntity entity) {
        super.doPostHurtEffects(entity);
        entity.setArrowCount(entity.getArrowCount() - 1);
    }

    public void onHitEntity(EntityHitResult entityHitResult) {
        super.onHitEntity(entityHitResult);
        MBA03HITProcedure.execute((LevelAccessor)this.level(), entityHitResult.getEntity(), (Entity)this);
    }

    public void onHitBlock(BlockHitResult blockHitResult) {
        super.onHitBlock(blockHitResult);
        MBA03HITProcedure.execute((LevelAccessor)this.level(), this.getOwner(), (Entity)this);
    }

    public void tick() {
        if (!this.level().isClientSide && this.tickCount > 10 && this.getPersistentData().contains("MECHHOME")) {   // GROID: the boss's salvo missiles home on their target
            Entity t = this.level().getEntity(this.getPersistentData().getInt("MECHHOME"));
            if (t != null && t.isAlive()) {
                net.minecraft.world.phys.Vec3 want = t.getBoundingBox().getCenter().subtract(this.position()).normalize().scale(1.1);
                this.setDeltaMovement(this.getDeltaMovement().scale(0.86).add(want.scale(0.14)));
                this.hasImpulse = true;
            }
        }
        super.tick();
        MBA03TICKProcedure.execute((LevelAccessor)this.level(), this.getOwner(), (Entity)this);
        if (this.inGround) {
            this.discard();
        }
    }

    public static MBA03Entity shoot(Level world, LivingEntity entity, RandomSource random, float power, double damage, int knockback) {
        MBA03Entity entityarrow = new MBA03Entity((EntityType<? extends MBA03Entity>)((EntityType)MechmonstrosityModEntities.MBA_03.get()), entity, world);
        entityarrow.shoot(entity.getViewVector((float)1.0f).x, entity.getViewVector((float)1.0f).y, entity.getViewVector((float)1.0f).z, power * 2.0f, 0.0f);
        entityarrow.setSilent(true);
        entityarrow.setCritArrow(false);
        entityarrow.setBaseDamage(damage);
        entityarrow.setKnockback(knockback);
        world.addFreshEntity((Entity)entityarrow);
        world.playSound(null, entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("")), SoundSource.PLAYERS, 1.0f, 1.0f / (random.nextFloat() * 0.5f + 1.0f) + power / 2.0f);
        return entityarrow;
    }

    public static MBA03Entity shoot(LivingEntity entity, LivingEntity target) {
        MBA03Entity entityarrow = new MBA03Entity((EntityType<? extends MBA03Entity>)((EntityType)MechmonstrosityModEntities.MBA_03.get()), entity, entity.level());
        double dx = target.getX() - entity.getX();
        double dy = target.getY() + (double)target.getEyeHeight() - 1.1;
        double dz = target.getZ() - entity.getZ();
        entityarrow.shoot(dx, dy - entityarrow.getY() + Math.hypot(dx, dz) * (double)0.2f, dz, 2.0f, 12.0f);
        entityarrow.setSilent(true);
        entityarrow.setBaseDamage(5.0);
        entityarrow.setKnockback(5);
        entityarrow.setCritArrow(false);
        entity.level().addFreshEntity((Entity)entityarrow);
        entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("")), SoundSource.PLAYERS, 1.0f, 1.0f / (RandomSource.create().nextFloat() * 0.5f + 1.0f));
        return entityarrow;
    }
}

