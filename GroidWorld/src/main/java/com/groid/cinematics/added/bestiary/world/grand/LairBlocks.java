/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.context.BlockPlaceContext
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.LevelReader
 *  net.minecraft.world.level.block.AmethystClusterBlock
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.HalfTransparentBlock
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.StateDefinition$Builder
 *  net.minecraft.world.level.block.state.properties.BooleanProperty
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.level.material.MapColor
 *  net.minecraft.world.level.material.PushReaction
 *  net.minecraft.world.phys.shapes.CollisionContext
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package com.groid.cinematics.added.bestiary.world.grand;

import com.groid.cinematics.added.bestiary.neo.bus.api.IEventBus;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredBlock;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredItem;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredRegister;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class LairBlocks {
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("bestiary");
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("bestiary");
    public static final DeferredBlock<Icicle> ICICLE = BLOCKS.register("icicle", () -> new Icicle(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.3f).sound(SoundType.GLASS).noOcclusion().noCollission().noLootTable().pushReaction(PushReaction.DESTROY)));
    public static final DeferredItem<BlockItem> ICICLE_ITEM = ITEMS.registerSimpleBlockItem(ICICLE, new Item.Properties());
    public static final DeferredBlock<AmethystClusterBlock> RIME_CRYSTAL = BLOCKS.register("rime_crystal", () -> new AmethystClusterBlock(7, 3, BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(0.8f).sound(SoundType.AMETHYST_CLUSTER).noOcclusion().lightLevel(s -> 11).pushReaction(PushReaction.DESTROY)));
    public static final DeferredItem<BlockItem> RIME_CRYSTAL_ITEM = ITEMS.registerSimpleBlockItem(RIME_CRYSTAL, new Item.Properties());
    public static final DeferredBlock<HalfTransparentBlock> CLEAR_ICE = BLOCKS.register("clear_ice", () -> new HalfTransparentBlock(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).friction(0.98f).strength(0.5f).sound(SoundType.GLASS).noOcclusion().isValidSpawn((st, l, ps, e) -> false).isRedstoneConductor((st, l, ps) -> false)));
    public static final DeferredItem<BlockItem> CLEAR_ICE_ITEM = ITEMS.registerSimpleBlockItem(CLEAR_ICE, new Item.Properties());
    public static final DeferredBlock<Block> FROST_WARD = BLOCKS.register("frost_ward", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(1.2f).sound(SoundType.AMETHYST).noOcclusion().lightLevel(s -> 13).pushReaction(PushReaction.BLOCK)));
    public static final DeferredItem<BlockItem> FROST_WARD_ITEM = ITEMS.registerSimpleBlockItem(FROST_WARD, new Item.Properties());
    public static final DeferredBlock<Block> EMBER_WARD = BLOCKS.register("ember_ward", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).strength(1.2f).sound(SoundType.AMETHYST).noOcclusion().lightLevel(s -> 14).pushReaction(PushReaction.BLOCK)));
    public static final DeferredItem<BlockItem> EMBER_WARD_ITEM = ITEMS.registerSimpleBlockItem(EMBER_WARD, new Item.Properties());

    private LairBlocks() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }

    public static final class Icicle
    extends Block {
        public static final BooleanProperty TIP = BooleanProperty.create((String)"tip");
        private static final VoxelShape THICK = Block.box((double)4.0, (double)0.0, (double)4.0, (double)12.0, (double)16.0, (double)12.0);
        private static final VoxelShape THIN = Block.box((double)6.0, (double)2.0, (double)6.0, (double)10.0, (double)16.0, (double)10.0);

        Icicle(BlockBehaviour.Properties p) {
            super(p);
            this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)TIP, (Comparable)Boolean.valueOf(true)));
        }

        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(new Property[]{TIP});
        }

        public VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return (Boolean)s.getValue((Property)TIP) != false ? THIN : THICK;
        }

        public boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
            BlockState up = level.getBlockState(pos.above());
            return up.is((Block)this) || up.isFaceSturdy((BlockGetter)level, pos.above(), Direction.DOWN);
        }

        public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor level, BlockPos pos, BlockPos np) {
            if (d == Direction.UP && !this.canSurvive(s, (LevelReader)level, pos)) {
                return Blocks.AIR.defaultBlockState();
            }
            if (d == Direction.DOWN) {
                return (BlockState)s.setValue((Property)TIP, (Comparable)Boolean.valueOf(!n.is((Block)this)));
            }
            return s;
        }

        public BlockState getStateForPlacement(BlockPlaceContext ctx) {
            return (BlockState)this.defaultBlockState().setValue((Property)TIP, (Comparable)Boolean.valueOf(!ctx.getLevel().getBlockState(ctx.getClickedPos().below()).is((Block)this)));
        }
    }
}

