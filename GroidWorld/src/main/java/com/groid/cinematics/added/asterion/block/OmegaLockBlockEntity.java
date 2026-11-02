package com.groid.cinematics.added.asterion.block;

import com.groid.cinematics.added.asterion.util.LoadedBlockSearch;

import com.groid.cinematics.added.asterion.network.MazeShiftPayload;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.AsterionWorldState;
import com.groid.cinematics.added.asterion.block.DirectionalGateBlock;
import com.groid.cinematics.added.asterion.block.OmegaLockBlock;
import com.groid.cinematics.added.asterion.port.compat.NbtCompat;
import com.groid.cinematics.added.asterion.port.legacy.BlockEntity;
import com.groid.cinematics.added.asterion.port.legacy.network.ServerPlayNetworking;
import com.groid.cinematics.added.asterion.worldgen.MinotaurArenaEntrances;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class OmegaLockBlockEntity
extends BlockEntity
implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    private int openingTicks;
    private List<BlockPos> gates = List.of();

    public OmegaLockBlockEntity(BlockPos pos, BlockState state) {
        super(Asterion.OMEGA_LOCK_BLOCK_ENTITY, pos, state);
    }

    public boolean isOpening() {
        return this.openingTicks > 0;
    }

    public boolean unlock(Player player) {
        ServerLevel server;
        block7: {
            block6: {
                Level level = this.level;
                if (!(level instanceof ServerLevel)) break block6;
                server = (ServerLevel)level;
                if (this.openingTicks <= 0 && !((Boolean)this.getBlockState().getValue((Property)OmegaLockBlock.UNLOCKED)).booleanValue()) break block7;
            }
            return false;
        }
        this.gates = OmegaLockBlockEntity.findNearbyGates(server, this.worldPosition);
        if (this.gates.isEmpty()) {
            return false;
        }
        this.openingTicks = 1;
        if (this.worldPosition.equals(MinotaurArenaEntrances.OMEGA_LOCK_POSITION)) {
        }
        server.setBlock(this.worldPosition, (BlockState)this.getBlockState().setValue((Property)OmegaLockBlock.UNLOCKED, Boolean.valueOf(true)), 3);
        server.playSound(null, this.worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5f, 0.55f);
        for (ServerPlayer viewer : server.players()) {
            if (!(viewer.distanceToSqr(Vec3.atCenterOf((Vec3i)this.worldPosition)) < 4096.0) || !ServerPlayNetworking.canSend(viewer, MazeShiftPayload.TYPE)) continue;
            ServerPlayNetworking.send(viewer, new MazeShiftPayload(this.worldPosition, 64.0f, 0.42f, 18));
        }
        OmegaLockBlockEntity.openNextRow(server, this.worldPosition, this);
        this.setChanged();
        return true;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, OmegaLockBlockEntity lock) {
        if (level.isClientSide() || lock.openingTicks <= 0 || !(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel server = (ServerLevel)level;
        if (++lock.openingTicks % 10 == 1) {
            OmegaLockBlockEntity.openNextRow(server, pos, lock);
        }
    }

    private static void openNextRow(ServerLevel server, BlockPos pos, OmegaLockBlockEntity lock) {
        if (lock.gates.isEmpty()) {
            lock.gates = OmegaLockBlockEntity.findNearbyGates(server, pos);
        }
        int lowest = Integer.MAX_VALUE;
        for (BlockPos gatePos : lock.gates) {
            if (server.getChunkSource().getChunkNow(gatePos.getX() >> 4, gatePos.getZ() >> 4) == null) {
                return;
            }
            BlockState gate = server.getBlockState(gatePos);
            if (!gate.is((Block)Asterion.MAZESTEEL_GATE) || ((Boolean)gate.getValue((Property)DirectionalGateBlock.OPEN)).booleanValue()) continue;
            lowest = Math.min(lowest, gatePos.getY());
        }
        if (lowest == Integer.MAX_VALUE) {
            lock.openingTicks = 0;
            server.removeBlock(pos, false);
            return;
        }
        int changed = 0;
        for (BlockPos gatePos : lock.gates) {
            BlockState gate;
            if (gatePos.getY() != lowest || !(gate = server.getBlockState(gatePos)).is((Block)Asterion.MAZESTEEL_GATE) || ((Boolean)gate.getValue((Property)DirectionalGateBlock.OPEN)).booleanValue()) continue;
            server.setBlock(gatePos, (BlockState)gate.setValue((Property)DirectionalGateBlock.OPEN, Boolean.valueOf(true)), 3);
            server.sendParticles((ParticleOptions)Asterion.DOOR_DUST, (double)gatePos.getX() + 0.5, (double)gatePos.getY() + 0.15, (double)gatePos.getZ() + 0.5, 5, 0.38, 0.08, 0.38, 0.025);
            ++changed;
        }
        if (changed > 0) {
            server.playSound(null, pos, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 1.2f, 0.55f + (float)(lowest % 4) * 0.04f);
            if (lock.openingTicks > 1) {
                for (ServerPlayer viewer : server.players()) {
                    if (!(viewer.distanceToSqr(Vec3.atCenterOf((Vec3i)pos)) < 3136.0) || !ServerPlayNetworking.canSend(viewer, MazeShiftPayload.TYPE)) continue;
                    ServerPlayNetworking.send(viewer, new MazeShiftPayload(pos, 56.0f, 0.16f, 9));
                }
            }
        }
        lock.setChanged();
    }

    private static List<BlockPos> findNearbyGates(ServerLevel level, BlockPos center) {
        ArrayDeque<BlockPos> pending = new ArrayDeque<BlockPos>();
        HashSet<BlockPos> seen = new HashSet<BlockPos>();
        ArrayList<BlockPos> found = new ArrayList<BlockPos>();
        for (Direction direction : Direction.values()) {
            pending.add(center.relative(direction));
        }
        OmegaLockBlockEntity.collectConnectedGates(level, center, pending, seen, found);
        if (found.isEmpty()) {
            List<BlockPos> nearby = LoadedBlockSearch.find((Level)level, center.offset(-12, -8, -12), center.offset(12, 12, 12), state -> state.is((Block)Asterion.MAZESTEEL_GATE));
            nearby.stream().min(Comparator.comparingDouble(p -> p.distSqr((Vec3i)center))).ifPresent(pending::add);
            seen.clear();
            OmegaLockBlockEntity.collectConnectedGates(level, center, pending, seen, found);
        }
        found.sort(Comparator.comparingInt(Vec3i::getY));
        return List.copyOf(found);
    }

    private static void collectConnectedGates(ServerLevel level, BlockPos center, ArrayDeque<BlockPos> pending, Set<BlockPos> seen, List<BlockPos> found) {
        while (!pending.isEmpty()) {
            BlockPos pos = pending.removeFirst();
            if (!seen.add(pos) || Math.abs(pos.getX() - center.getX()) > 12 || Math.abs(pos.getZ() - center.getZ()) > 12 || pos.getY() < center.getY() - 8 || pos.getY() > center.getY() + 12 || level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null || !level.getBlockState(pos).is((Block)Asterion.MAZESTEEL_GATE)) continue;
            found.add(pos);
            for (Direction direction : Direction.values()) {
                pending.add(pos.relative(direction));
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag out, HolderLookup.Provider registries) {
        super.saveAdditional(out, registries);
        out.putInt("openingTicks", this.openingTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag in, HolderLookup.Provider registries) {
        super.loadAdditional(in, registries);
        this.openingTicks = NbtCompat.getInt(in, "openingTicks", 0);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

