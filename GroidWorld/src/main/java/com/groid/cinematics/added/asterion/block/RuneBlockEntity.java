package com.groid.cinematics.added.asterion.block;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.RuneBlock;
import com.groid.cinematics.added.asterion.port.compat.NbtCompat;
import com.groid.cinematics.added.asterion.port.legacy.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import javax.annotation.Nullable;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class RuneBlockEntity
extends BlockEntity
implements GeoBlockEntity {
    private AnimatableInstanceCache animationCache;
    private float glowPercent;
    private boolean worldGenerated;
    private int beetleSpawnDelay = 200;

    public boolean isWorldGenerated() {
        return this.worldGenerated;
    }

    public void setWorldGenerated(boolean value) {
        this.worldGenerated = value;
        this.setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag out, HolderLookup.Provider registries) {
        super.saveAdditional(out, registries);
        out.putBoolean("worldGenerated", this.worldGenerated);
    }

    @Override
    protected void loadAdditional(CompoundTag in, HolderLookup.Provider registries) {
        super.loadAdditional(in, registries);
        this.worldGenerated = NbtCompat.getBoolean(in, "worldGenerated", false);
    }

    public RuneBlockEntity(BlockPos pos, BlockState state) {
        super(Asterion.RUNE_BLOCK_ENTITY, pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, RuneBlockEntity rune) {
        if (level.isClientSide()) {
            float target;
            float f = target = (Boolean)state.getValue((Property)RuneBlock.POWERED) != false ? 100.0f : 0.0f;
            if (rune.glowPercent != target) {
                rune.glowPercent += (target - rune.glowPercent) * 0.18f;
                if (Math.abs(target - rune.glowPercent) < 0.08f) {
                    rune.glowPercent = target;
                }
            }
            return;
        }
        if (Math.floorMod(level.getGameTime() + pos.asLong(), 20) == 0) {
            level.scheduleTick(pos, state.getBlock(), 1);
        }
        if (level instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)level;
            if (rune.worldGenerated && --rune.beetleSpawnDelay <= 0) {
                rune.beetleSpawnDelay = 600 + server.getRandom().nextInt(600);
                rune.spawnBeetle(server, pos);
            }
        }
    }

    private void spawnBeetle(ServerLevel level, BlockPos root) {
        if (!level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            return;
        }
        if (level.players().stream().noneMatch(player -> !player.isSpectator() && player.distanceToSqr((double)root.getX() + 0.5, (double)root.getY(), (double)root.getZ() + 0.5) < 2304.0)) {
            return;
        }
        // GROID: Asterion's rune beetles (which carry rune tablets) are not ported.
    }

    public void interact(Player player, ItemStack key) {
        boolean powered;
        boolean matches;
        if (!(this.level instanceof ServerLevel) || !player.mayBuild()) {
            return;
        }
        boolean reset = key.isEmpty() && player.isShiftKeyDown();
        boolean bl = matches = true;
        if (!reset && !matches) {
            return;
        }
        boolean bl2 = powered = !reset;
        if ((Boolean)this.getBlockState().getValue((Property)RuneBlock.POWERED) == powered) {
            return;
        }
        RuneBlock.setPowered(this.level, this.worldPosition, (Direction)this.getBlockState().getValue(RuneBlock.FACING), powered);
        this.setChanged();
        this.level.playSound(null, this.worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.7f, powered ? 1.2f : 0.7f);
    }

    public float glowPercent() {
        return this.glowPercent;
    }

    public int glowColor() {
        return -26051;
    }

    public int runeIndex() {
        int n;
        Block block = this.getBlockState().getBlock();
        if (block instanceof RuneBlock) {
            RuneBlock block2 = (RuneBlock)block;
            n = block2.runeIndex();
        } else {
            n = 0;
        }
        return n;
    }

    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create((net.minecraft.world.level.block.entity.BlockEntity)this);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        if (this.animationCache == null) {
            this.animationCache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
        }
        return this.animationCache;
    }
}

