package com.groid.cinematics.added.devourer.entity;

import com.groid.cinematics.added.devourer.registry.ModItems;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

public class DraconicSoulFragmentEntity
extends Entity {
    public static final double SPAWN_ABOVE = 14.0;
    public static final double HOVER_ABOVE = 2.0;
    private static final double DESCEND_SPEED = 0.1;
    private static final double ARRIVE_EPS = 0.05;
    private static final double PICKUP_RADIUS = 1.6;
    private static final int PICKUP_DELAY = 15;
    private static final EntityDataAccessor<ItemStack> DATA_REWARD = SynchedEntityData.defineId(DraconicSoulFragmentEntity.class, (EntityDataSerializer)EntityDataSerializers.ITEM_STACK);
    private double hoverY;
    private boolean descending = true;

    public DraconicSoulFragmentEntity(EntityType<? extends DraconicSoulFragmentEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public void setHoverY(double y) {
        this.hoverY = y;
    }

    protected void defineSynchedData() {
        this.entityData.define(DATA_REWARD, new ItemStack((ItemLike)ModItems.DRACONIC_SOUL_FRAGMENT.get()));
    }

    public void setReward(ItemStack stack) {
        this.entityData.set(DATA_REWARD, stack.copy());
    }

    public ItemStack getReward() {
        return (ItemStack)this.entityData.get(DATA_REWARD);
    }

    public void tick() {
        super.tick();
        Level level = this.level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel)level;
        if (this.descending) {
            double dy = this.getY() - this.hoverY;
            if (dy <= 0.05) {
                this.setPos(this.getX(), this.hoverY, this.getZ());
                this.descending = false;
            } else {
                this.setPos(this.getX(), this.getY() - Math.min(0.1, dy), this.getZ());
            }
        }
        this.emitAura(level2);
        if (!this.descending && this.tickCount > 15) {
            for (ServerPlayer player : level2.players()) {
                if (player.isSpectator() || !player.isAlive() || !(player.distanceToSqr((Entity)this) <= 2.5600000000000005)) continue;
                this.collect(level2, player);
                break;
            }
        }
    }

    private void emitAura(ServerLevel level) {
        double r = 0.6;
        level.sendParticles((ParticleOptions)ParticleTypes.END_ROD, this.getX(), this.getY() + 0.2, this.getZ(), 1, (this.random.nextDouble() - 0.5) * r, this.random.nextDouble() * 0.2, (this.random.nextDouble() - 0.5) * r, 0.005);
        if ((this.tickCount & 1) == 0) {
            level.sendParticles((ParticleOptions)ParticleTypes.PORTAL, this.getX(), this.getY() + 0.1, this.getZ(), 1, (this.random.nextDouble() - 0.5) * r, (this.random.nextDouble() - 0.5) * r, (this.random.nextDouble() - 0.5) * r, 0.02);
        }
    }

    private void collect(ServerLevel level, ServerPlayer player) {
        ItemStack give = this.getReward().copy();
        player.addItem(give);
        if (!give.isEmpty()) {
            ItemEntity leftover = new ItemEntity((Level)level, this.getX(), this.getY(), this.getZ(), give);
            leftover.setDefaultPickUpDelay();
            level.addFreshEntity((Entity)leftover);
        }
        level.playSound(null, this.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7f, 0.6f);
        level.sendParticles((ParticleOptions)ParticleTypes.END_ROD, this.getX(), this.getY() + 0.2, this.getZ(), 18, 0.25, 0.25, 0.25, 0.06);
        this.discard();
    }

    public boolean isPickable() {
        return false;
    }

    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        this.hoverY = tag.getDouble("HoverY");
        this.descending = tag.getBoolean("Descending");
        if (tag.contains("Reward")) {
            this.setReward(ItemStack.of((CompoundTag)tag.getCompound("Reward")));
        }
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putDouble("HoverY", this.hoverY);
        tag.putBoolean("Descending", this.descending);
        tag.put("Reward", (Tag)this.getReward().save(new CompoundTag()));
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }

    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }
}

