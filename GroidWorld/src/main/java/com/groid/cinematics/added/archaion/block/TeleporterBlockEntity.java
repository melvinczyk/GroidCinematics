package com.groid.cinematics.added.archaion.block;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.block.TeleporterBlock;
import com.groid.cinematics.added.archaion.block.TeleporterColor;
import com.groid.cinematics.added.archaion.registry.ACBlockEntities;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TeleporterBlockEntity
extends BlockEntity {
    private static final String TAG_COOLDOWN = "cooldown";
    private static final Set<TeleporterBlockEntity> LOADED_TELEPORTERS = new HashSet<TeleporterBlockEntity>();
    public int maxHeight = 0;
    public int tickCount = 0;
    private int cooldownTicks = 0;

    public TeleporterBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super((BlockEntityType)ACBlockEntities.TELEPORTER.get(), worldPosition, blockState);
    }

    public boolean isDisabled() {
        return this.cooldownTicks > 0;
    }

    public void setDisabled(boolean disabled) {
        int newCooldown;
        int n = newCooldown = disabled ? 1200 : 0;
        if (this.cooldownTicks != newCooldown) {
            this.cooldownTicks = newCooldown;
            this.setChanged();
            if (this.level != null) {
                this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
            }
        }
    }

    public int getCooldownTicks() {
        return this.cooldownTicks;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TeleporterBlockEntity blockEntity) {
        ++blockEntity.tickCount;
        if (blockEntity.cooldownTicks > 0 && --blockEntity.cooldownTicks == 0) {
            blockEntity.setChanged();
            level.sendBlockUpdated(pos, state, state, 2);
        }
        TeleporterBlockEntity.calculateBeamHeight(level, blockEntity);
        AABB area = new AABB((double)pos.getX() - 0.5, (double)pos.getY(), (double)pos.getZ() - 0.5, (double)pos.getX() + 0.5, (double)(pos.getY() + blockEntity.maxHeight), (double)pos.getZ() + 0.5);
        List<Player> entities = level.getEntitiesOfClass(Player.class, area);
        for (Player entity : entities) {
            blockEntity.attemptTeleport((ServerLevel)level, (Entity)entity);
        }
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TeleporterBlockEntity blockEntity) {
        ++blockEntity.tickCount;
        if (blockEntity.cooldownTicks > 0) {
            --blockEntity.cooldownTicks;
        }
        TeleporterBlockEntity.calculateBeamHeight(level, blockEntity);
    }

    private static void calculateBeamHeight(Level level, TeleporterBlockEntity blockEntity) {
        int h;
        BlockPos.MutableBlockPos scanPos = blockEntity.getBlockPos().above().mutable();
        for (h = 0; !level.getBlockState((BlockPos)scanPos).isFaceSturdy((BlockGetter)level, (BlockPos)scanPos, Direction.DOWN) && h < level.getMaxBuildHeight(); ++h) {
            scanPos.move(Direction.UP);
        }
        blockEntity.maxHeight = h + 1;
    }

    public boolean attemptTeleport(ServerLevel level, Entity entity) {
        if (this.isDisabled()) {
            return false;
        }
        TeleporterColor color = (TeleporterColor)((Object)this.getBlockState().getValue(TeleporterBlock.COLOR));
        TeleporterBlockEntity target = null;
        double bestDistanceSq = Double.MAX_VALUE;
        for (TeleporterBlockEntity teleporter : TeleporterBlockEntity.collectTeleporters()) {
            double distanceSq;
            if (teleporter == this || teleporter.isDisabled() || teleporter.getBlockState().getValue(TeleporterBlock.COLOR) != color || !((distanceSq = this.worldPosition.distSqr((Vec3i)teleporter.worldPosition)) < bestDistanceSq)) continue;
            bestDistanceSq = distanceSq;
            target = teleporter;
        }
        if (target == null || bestDistanceSq == 0.0) {
            return false;
        }
        ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("teleporter_teleport"));
        AAALevel.addParticle((Level)level, (boolean)true, (ParticleEmitterInfo)info.position(Vec3.atCenterOf((Vec3i)this.getBlockPos()).add(0.0, 0.2, 0.0)).scale(0.2f));
        level.playSound(null, this.getBlockPos(), (SoundEvent)ACSounds.TELEPORTER_WARPS.get(), SoundSource.BLOCKS, 2.0f, 1.0f);
        Vec3 destination = Vec3.atCenterOf((Vec3i)target.worldPosition.above());
        entity.teleportTo(destination.x, destination.y, destination.z);
        ParticleEmitterInfo info2 = new ParticleEmitterInfo(Archaion.prefix("teleporter_teleport"));
        AAALevel.addParticle((Level)level, (boolean)true, (ParticleEmitterInfo)info2.position(destination.add(0.0, -1.0, 0.0)).scale(0.1f));
        level.playSound(null, BlockPos.containing((Position)destination), (SoundEvent)ACSounds.TELEPORTER_WARPS.get(), SoundSource.BLOCKS, 2.0f, 1.0f);
        this.setDisabled(true);
        target.setDisabled(true);
        return true;
    }

    private static List<TeleporterBlockEntity> collectTeleporters() {
        return new ArrayList<TeleporterBlockEntity>(LOADED_TELEPORTERS);
    }

    public void onLoad() {
        super.onLoad();
        if (this.level != null && !this.level.isClientSide()) {
            LOADED_TELEPORTERS.add(this);
        }
    }

    public void setRemoved() {
        super.setRemoved();
        LOADED_TELEPORTERS.remove((Object)this);
    }

    public void load(CompoundTag tag) {
        super.load(tag);
        this.cooldownTicks = tag.getInt(TAG_COOLDOWN);
    }

    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (this.cooldownTicks > 0) {
            tag.putInt(TAG_COOLDOWN, this.cooldownTicks);
        }
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create((BlockEntity)this);
    }

    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }
}

