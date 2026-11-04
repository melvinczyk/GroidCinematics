package com.groid.cinematics.memory.delve;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * The building blocks of the Trials Chambers rooms in the Copper Works (tuff bricks, polished and chiseled tuff, the tuff bulb, copper grates, doors
 * and trapdoors), so the rooms ported from Jusey1's Trials mod (MIT licence) are built of exactly what they were built of, without that mod. Textures,
 * models and block states are the mod's (assets/groidcinematics/.../trials_*); the blocks are plain ones of our own. Ids: {@code groidcinematics:trials_<name>}.
 */
public final class TrialsBlocks {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, GroidCinematics.MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GroidCinematics.MOD_ID);

    private static BlockBehaviour.Properties tuff() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GRAY).sound(SoundType.TUFF).strength(1.5F, 6.0F).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties copper() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).sound(SoundType.COPPER).strength(3.0F, 6.0F).requiresCorrectToolForDrops();
    }

    public static final RegistryObject<Block> TUFF_BRICKS = block("tuff_bricks", () -> new Block(tuff()));
    public static final RegistryObject<Block> POLISHED_TUFF = block("polished_tuff", () -> new Block(tuff()));
    public static final RegistryObject<Block> CHISELED_TUFF_BRICKS = block("chiseled_tuff_bricks", () -> new Block(tuff()));
    public static final RegistryObject<Block> CHISELED_TUFF = block("chiseled_tuff", () -> new Block(tuff()));
    public static final RegistryObject<Block> TUFF_BULB = block("chiseled_tuff_bulb", () -> new Bulb(tuff().lightLevel(s -> s.getValue(Bulb.LIT) ? 15 : 0)));
    public static final RegistryObject<Block> TUFF_BRICK_STAIRS = block("tuff_brick_stairs", () -> new StairBlock(() -> TUFF_BRICKS.get().defaultBlockState(), tuff()));
    public static final RegistryObject<Block> TUFF_BRICK_SLAB = block("tuff_brick_slab", () -> new SlabBlock(tuff()));
    public static final RegistryObject<Block> TUFF_BRICK_WALL = block("tuff_brick_wall", () -> new WallBlock(tuff().forceSolidOn()));
    public static final RegistryObject<Block> POLISHED_TUFF_STAIRS = block("polished_tuff_stairs", () -> new StairBlock(() -> POLISHED_TUFF.get().defaultBlockState(), tuff()));
    public static final RegistryObject<Block> POLISHED_TUFF_SLAB = block("polished_tuff_slab", () -> new SlabBlock(tuff()));
    public static final RegistryObject<Block> POLISHED_TUFF_WALL = block("polished_tuff_wall", () -> new WallBlock(tuff().forceSolidOn()));
    public static final RegistryObject<Block> COPPER_GRATE = block("waxed_copper_grate", () -> new Grate(copper().noOcclusion()));
    public static final RegistryObject<Block> COPPER_GRATE_OXIDIZED = block("waxed_copper_grate_oxidized", () -> new Grate(copper().mapColor(MapColor.WARPED_NYLIUM).noOcclusion()));
    public static final RegistryObject<Block> CHISELED_COPPER = block("waxed_chiseled_copper", () -> new Block(copper()));
    public static final RegistryObject<Block> CHISELED_COPPER_OXIDIZED = block("waxed_chiseled_copper_oxidized", () -> new Block(copper().mapColor(MapColor.WARPED_NYLIUM)));
    public static final RegistryObject<Block> COPPER_DOOR = block("waxed_copper_door", () -> new DoorBlock(copper().noOcclusion(), BlockSetType.OAK));
    public static final RegistryObject<Block> COPPER_TRAPDOOR = block("waxed_copper_trapdoor", () -> new TrapDoorBlock(copper().noOcclusion(), BlockSetType.OAK));

    private TrialsBlocks() {}

    private static RegistryObject<Block> block(String name, Supplier<Block> b) {
        RegistryObject<Block> r = BLOCKS.register("trials_" + name, b);
        ITEMS.register("trials_" + name, () -> new BlockItem(r.get(), new Item.Properties()));
        return r;
    }

    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }

    /** The tuff bulb: a light set in chiseled tuff; its states as the mod has them ({@code lit}, {@code powered}), lit by the template. */
    public static final class Bulb extends Block {
        public static final BooleanProperty LIT = BlockStateProperties.LIT, POWERED = BlockStateProperties.POWERED;

        Bulb(Properties p) {
            super(p);
            registerDefaultState(stateDefinition.any().setValue(LIT, false).setValue(POWERED, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(LIT, POWERED);
        }
    }

    /** A copper grate: a see-through full block that can hold water. */
    public static final class Grate extends Block implements SimpleWaterloggedBlock {
        public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

        Grate(Properties p) {
            super(p);
            registerDefaultState(stateDefinition.any().setValue(WATERLOGGED, false));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(WATERLOGGED);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext c) {
            return defaultBlockState().setValue(WATERLOGGED, c.getLevel().getFluidState(c.getClickedPos()).getType() == Fluids.WATER);
        }

        @Override
        @SuppressWarnings("deprecation")
        public FluidState getFluidState(BlockState s) {
            return s.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(s);
        }

        @Override
        @SuppressWarnings("deprecation")
        public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
            if (s.getValue(WATERLOGGED)) l.scheduleTick(p, Fluids.WATER, Fluids.WATER.getTickDelay(l));
            return super.updateShape(s, d, n, l, p, np);
        }

        @Override
        public boolean propagatesSkylightDown(BlockState s, net.minecraft.world.level.BlockGetter l, BlockPos p) {
            return true;
        }
    }
}
