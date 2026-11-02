package com.groid.cinematics.added.archaion.block;

import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.archaion.block.TeleporterBlockEntity;
import com.groid.cinematics.added.archaion.block.TeleporterColor;
import com.groid.cinematics.added.archaion.registry.ACBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TeleporterBlock
extends BaseEntityBlock {
    public static final EnumProperty<TeleporterColor> COLOR = EnumProperty.create((String)"color", TeleporterColor.class);

    public TeleporterBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(COLOR, TeleporterColor.WHITE));
    }


    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{COLOR});
    }

    @Nullable
    public BlockEntity newBlockEntity(BlockPos worldPosition, BlockState blockState) {
        return new TeleporterBlockEntity(worldPosition, blockState);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Block.box((double)0.0, (double)0.0, (double)0.0, (double)16.0, (double)5.0, (double)16.0);
    }

    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState, BlockEntityType<T> type) {
        return level.isClientSide() ? TeleporterBlock.createTickerHelper(type, (BlockEntityType)((BlockEntityType)ACBlockEntities.TELEPORTER.get()), TeleporterBlockEntity::clientTick) : TeleporterBlock.createTickerHelper(type, (BlockEntityType)((BlockEntityType)ACBlockEntities.TELEPORTER.get()), TeleporterBlockEntity::serverTick);
    }

    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && player.isCreative()) {
            TeleporterColor next = ((TeleporterColor)((Object)state.getValue(COLOR))).next();
            level.setBlock(pos, (BlockState)state.setValue(COLOR, next), 2);
        }
        return InteractionResult.SUCCESS;
    }

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}

