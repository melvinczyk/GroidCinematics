package com.groid.cinematics.added.asterion.block;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.BarrelDoorBlock;
import com.groid.cinematics.added.asterion.port.compat.GeometryCompat;
import com.groid.cinematics.added.asterion.port.compat.MathCompat;
import com.groid.cinematics.added.asterion.port.compat.NbtCompat;
import com.groid.cinematics.added.asterion.port.legacy.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class BarrelDoorBlockEntity
extends BlockEntity
implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    private static final float OPEN_ANGLE = 1.5707964f;
    private static final int MOTION_TICKS = 16;
    private long motionStart;
    private float startAngle;
    private float targetAngle;

    public BarrelDoorBlockEntity(BlockPos pos, BlockState state) {
        super(Asterion.BARREL_DOOR_BLOCK_ENTITY, pos, state);
    }

    private Direction facing() {
        return (Direction)this.getBlockState().getValue(BarrelDoorBlock.FACING);
    }

    public float angle(float partialTick) {
        if (this.level == null) {
            return this.targetAngle;
        }
        float t = MathCompat.clamp(((float)(this.level.getGameTime() - this.motionStart) + partialTick) / 16.0f, 0.0f, 1.0f);
        float u = t - 1.0f;
        float eased = 1.0f + 2.2f * u * u * u + 1.2f * u * u;
        return this.startAngle + (this.targetAngle - this.startAngle) * eased;
    }

    public void interact(Player player, ItemStack held) {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        if (((Boolean)this.getBlockState().getValue((Property)BarrelDoorBlock.CURSED_LOCKED)).booleanValue()) {
            if (!held.is(Asterion.MINOTAUR_KEY)) {
                player.displayClientMessage((Component)Component.translatable((String)"message.asterion.cursed_brazier_door_locked"), true);
                this.level.playSound(null, this.worldPosition, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 0.8f, 0.62f);
                return;
            }
            if (!player.isCreative()) {
                held.shrink(1);
            }
            BarrelDoorBlock.setCursedLocked(this.level, this.worldPosition, this.facing(), false);
            this.level.playSound(null, this.worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.0f, 0.8f);
        }
        if (this.targetAngle > 0.0f && this.occupied()) {
            return;
        }
        if (this.targetAngle == 0.0f && !BarrelDoorBlock.prepareSwing(this.level, this.worldPosition, this.facing())) {
            return;
        }
        this.startAngle = this.angle(0.0f);
        this.targetAngle = this.targetAngle > 0.0f ? 0.0f : 1.5707964f;
        this.motionStart = this.level.getGameTime();
        BarrelDoorBlock.setOpen(this.level, this.worldPosition, this.facing(), true);
        this.level.playSound(null, this.worldPosition, this.targetAngle > 0.0f ? Asterion.BARREL_DOOR_OPEN : Asterion.BARREL_DOOR_CLOSE, SoundSource.BLOCKS, 1.0f, 1.0f);
        this.sync();
    }

    private boolean occupied() {
        AABB opening = GeometryCompat.fullBlocks(BarrelDoorBlock.part(this.worldPosition, this.facing(), 0, 0), BarrelDoorBlock.part(this.worldPosition, this.facing(), 2, 3));
        return !this.level.getEntities((Entity)null, opening, entity -> entity.isAlive() && !entity.isSpectator()).isEmpty();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, BarrelDoorBlockEntity door) {
        if (level.isClientSide()) {
            return;
        }
        if (((Boolean)state.getValue((Property)BarrelDoorBlock.OPEN)).booleanValue() && door.targetAngle == 0.0f && level.getGameTime() - door.motionStart >= 16L) {
            if (door.occupied()) {
                door.startAngle = 0.0f;
                door.targetAngle = 1.5707964f;
                door.motionStart = level.getGameTime();
            } else {
                BarrelDoorBlock.setOpen(level, pos, door.facing(), false);
            }
            door.sync();
        }
        if (level.getGameTime() % 20L == 0L) {
            level.scheduleTick(pos, state.getBlock(), 1);
        }
    }

    private void sync() {
        this.setChanged();
        this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
    }

    @Override
    protected void saveAdditional(CompoundTag out, HolderLookup.Provider registries) {
        super.saveAdditional(out, registries);
        out.putLong("motionStart", this.motionStart);
        out.putFloat("startAngle", this.startAngle);
        out.putFloat("targetAngle", this.targetAngle);
    }

    @Override
    protected void loadAdditional(CompoundTag in, HolderLookup.Provider registries) {
        super.loadAdditional(in, registries);
        this.motionStart = NbtCompat.getLong(in, "motionStart", 0L);
        this.startAngle = NbtCompat.getFloat(in, "startAngle", 0.0f);
        this.targetAngle = NbtCompat.getFloat(in, "targetAngle", 0.0f);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create((net.minecraft.world.level.block.entity.BlockEntity)this);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

