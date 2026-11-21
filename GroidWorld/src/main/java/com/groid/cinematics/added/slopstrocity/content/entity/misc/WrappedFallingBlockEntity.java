package com.groid.cinematics.added.slopstrocity.content.entity.misc;

import com.groid.cinematics.added.slopstrocity.SlopstrocityMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class WrappedFallingBlockEntity
extends FallingBlockEntity {
    protected boolean hadMobGriefing;

    public WrappedFallingBlockEntity(EntityType<? extends FallingBlockEntity> entityType, Level level) {
        super(entityType, level);
        this.hadMobGriefing = level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
    }

    /** GROID: the held block ({@code blockState} is private on 1.20.1). */
    protected BlockState held() {
        return (BlockState)com.groid.cinematics.added.slopstrocity.util.Access.get(com.groid.cinematics.added.slopstrocity.util.Access.FALLING_BLOCK_STATE, this);
    }

    public void setHeld(BlockState state) {
        com.groid.cinematics.added.slopstrocity.util.Access.set(com.groid.cinematics.added.slopstrocity.util.Access.FALLING_BLOCK_STATE, this, state);
    }

    public void tick() {
        if (this.held().isAir()) {
            this.discard();
        } else {
            Block heldBlock = this.held().getBlock();
            ++this.time;
            if (!this.isNoGravity()) this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04, 0.0));   // GROID: 1.21's applyGravity
            this.move(MoverType.SELF, this.getDeltaMovement());
            Level level = this.level();
            if (level instanceof ServerLevel) {
                ServerLevel curServerLevel = (ServerLevel)level;
                if (this.isAlive()) {
                    BlockHitResult hitResult;
                    BlockPos curPos = this.blockPosition();
                    boolean holdingConcretePowderBlock = heldBlock instanceof ConcretePowderBlock;
                    boolean shouldHydrateCPB = holdingConcretePowderBlock && this.held().canBeHydrated((BlockGetter)curServerLevel, curPos, curServerLevel.getFluidState(curPos), curPos);
                    double movementSqrd = this.getDeltaMovement().lengthSqr();
                    if (holdingConcretePowderBlock && movementSqrd > 1.0 && (hitResult = curServerLevel.clip(new ClipContext(new Vec3(this.xo, this.yo, this.zo), this.position(), ClipContext.Block.COLLIDER, ClipContext.Fluid.SOURCE_ONLY, (Entity)this))).getType() != HitResult.Type.MISS && this.held().canBeHydrated((BlockGetter)curServerLevel, curPos, curServerLevel.getFluidState(hitResult.getBlockPos()), hitResult.getBlockPos())) {
                        curPos = hitResult.getBlockPos();
                        shouldHydrateCPB = true;
                    }
                    if (this.onGround() || shouldHydrateCPB) {
                        BlockState targetState = curServerLevel.getBlockState(curPos);
                        this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, -0.5, 0.7));
                        if (!targetState.is(Blocks.MOVING_PISTON)) {
                            if (!(Boolean)com.groid.cinematics.added.slopstrocity.util.Access.get(com.groid.cinematics.added.slopstrocity.util.Access.FALLING_CANCEL_DROP, this)) {
                                boolean shouldPlaceHeldBlock;
                                boolean canReplaceTargetState = targetState.canBeReplaced((BlockPlaceContext)new DirectionalPlaceContext((Level)curServerLevel, curPos, Direction.DOWN, ItemStack.EMPTY, Direction.UP));
                                boolean canDescend = FallingBlock.isFree((BlockState)curServerLevel.getBlockState(curPos.below())) && (!holdingConcretePowderBlock || !shouldHydrateCPB);
                                boolean bl = shouldPlaceHeldBlock = this.held().canSurvive((LevelReader)curServerLevel, curPos) && !canDescend;
                                if (canReplaceTargetState && shouldPlaceHeldBlock) {
                                    if (this.held().hasProperty((Property)BlockStateProperties.WATERLOGGED) && curServerLevel.getFluidState(curPos).getType() == Fluids.WATER) {
                                        this.setHeld((BlockState)this.held().setValue((Property)BlockStateProperties.WATERLOGGED, (Comparable)Boolean.TRUE));
                                    }
                                    if (!this.hadMobGriefing || curServerLevel.setBlock(curPos, this.held(), 3)) {
                                        BlockEntity targetBlockEntity;
                                        curServerLevel.getChunkSource().chunkMap.broadcast((Entity)this, (Packet)new ClientboundBlockUpdatePacket(curPos, targetState));
                                        this.discard();
                                        if (heldBlock instanceof Fallable) {
                                            Fallable heldFallableBlock = (Fallable)heldBlock;
                                            heldFallableBlock.onLand((Level)curServerLevel, curPos, this.held(), targetState, (FallingBlockEntity)this);
                                        }
                                        if (this.blockData != null && this.held().hasBlockEntity() && (targetBlockEntity = curServerLevel.getBlockEntity(curPos)) != null) {
                                            CompoundTag targetBlockEntityData = targetBlockEntity.saveWithoutMetadata();
                                            for (String dataKey : this.blockData.getAllKeys()) {
                                                targetBlockEntityData.put(dataKey, this.blockData.get(dataKey).copy());
                                            }
                                            try {
                                                targetBlockEntity.load(targetBlockEntityData);
                                            }
                                            catch (Exception e) {
                                                SlopstrocityMod.LOGGER.error("Failed to load BlockEntity from WrappedFallingBlockEntity with an exception: ", (Throwable)e);
                                            }
                                            targetBlockEntity.setChanged();
                                        }
                                    } else if (this.dropItem && curServerLevel.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                                        this.discard();
                                        this.callOnBrokenAfterFall(heldBlock, curPos);
                                        this.spawnAtLocation((ItemLike)heldBlock);
                                    }
                                } else {
                                    this.discard();
                                    if (this.dropItem && curServerLevel.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                                        this.callOnBrokenAfterFall(heldBlock, curPos);
                                        this.spawnAtLocation((ItemLike)heldBlock);
                                    }
                                }
                            } else {
                                this.discard();
                                this.callOnBrokenAfterFall(heldBlock, curPos);
                            }
                        }
                    } else if (this.time > 100 && (curPos.getY() <= curServerLevel.getMinBuildHeight() || curPos.getY() > curServerLevel.getMaxBuildHeight()) || this.time > 600) {
                        if (this.dropItem && curServerLevel.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
                            this.spawnAtLocation((ItemLike)heldBlock);
                        }
                        this.discard();
                    }
                }
            }
            this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
        }
    }

    protected void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("HadMobGriefing", this.hadMobGriefing);
    }

    protected void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.hadMobGriefing = compound.getBoolean("HadMobGriefing");
    }
}

