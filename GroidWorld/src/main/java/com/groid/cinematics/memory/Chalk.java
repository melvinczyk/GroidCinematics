package com.groid.cinematics.memory;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Chalk for the Labyrinth: a stick of chalk with three X marks and three arrows to leave on the walls and floor. Its look (the mark textures, the item) and the idea of a
 * flat mark block with an orientation come from the Chalk mod by mortuusars (MIT licence, https://github.com/mortuusars/Chalk); the code here is our own small version.
 */
public final class Chalk {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, GroidCinematics.MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GroidCinematics.MOD_ID);
    public static final RegistryObject<Block> MARK = BLOCKS.register("chalk_mark", Mark::new);
    public static final RegistryObject<Item> CHALK = ITEMS.register("chalk", ChalkItem::new);
    public static final int USES = 3;

    private Chalk() {}

    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }

    /** A new stick: three X marks and three arrows. */
    public static ItemStack stack() {
        ItemStack s = new ItemStack(CHALK.get());
        CompoundTag t = s.getOrCreateTag();
        t.putInt("crosses", USES);
        t.putInt("arrows", USES);
        t.putBoolean("arrow", false);
        return s;
    }

    public enum Kind implements StringRepresentable {
        CROSS, ARROW;

        @Override
        public String getSerializedName() {
            return name().toLowerCase();
        }
    }

    /** A flat mark on one face of a block; {@code rot} turns an arrow. */
    public static final class Mark extends Block {
        public static final DirectionProperty FACING = BlockStateProperties.FACING;
        public static final EnumProperty<Kind> KIND = EnumProperty.create("mark", Kind.class);
        public static final IntegerProperty ROT = IntegerProperty.create("rot", 0, 3);

        Mark() {
            super(Properties.of().noCollission().noOcclusion().strength(0.0F).pushReaction(PushReaction.DESTROY).noLootTable());
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(KIND, Kind.CROSS).setValue(ROT, 0));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(FACING, KIND, ROT);
        }

        @Override
        public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
            return Shapes.empty();
        }

        @Override
        public boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
            Direction on = s.getValue(FACING).getOpposite();
            return l.getBlockState(p.relative(on)).isFaceSturdy(l, p.relative(on), s.getValue(FACING));
        }

        @Override
        public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
            return d == s.getValue(FACING).getOpposite() && !canSurvive(s, l, p) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : s;
        }
    }

    /** The unit vector an arrow of {@code rot} points along on a mark facing {@code f}: the model points north at rot 0 on the floor, turns clockwise, and the blockstate's rotation (x, then y) carries it. */
    private static int[] arrowDir(Direction f, int rot) {
        int[][] up = {{0, 0, -1}, {1, 0, 0}, {0, 0, 1}, {-1, 0, 0}};
        int[] v = up[rot];
        int xr = switch (f) { case DOWN -> 180; case NORTH -> 270; case SOUTH, EAST, WEST -> 90; default -> 0; };
        int yr = switch (f) { case EAST -> 90; case WEST -> 270; default -> 0; };
        v = new int[]{v[0], (int) Math.round(v[1] * Math.cos(Math.toRadians(xr)) - v[2] * Math.sin(Math.toRadians(xr))), (int) Math.round(v[1] * Math.sin(Math.toRadians(xr)) + v[2] * Math.cos(Math.toRadians(xr)))};
        return new int[]{(int) Math.round(v[0] * Math.cos(Math.toRadians(yr)) + v[2] * Math.sin(Math.toRadians(yr))), v[1], (int) Math.round(-v[0] * Math.sin(Math.toRadians(yr)) + v[2] * Math.cos(Math.toRadians(yr)))};
    }

    /** The turn that makes an arrow on face {@code f} point the way the player is looking (up or down a wall if they look steeply; otherwise along it). */
    static int rotFor(Direction f, Player p) {
        Direction want = f.getAxis().isVertical() || Math.abs(p.getXRot()) < 35 ? p.getDirection() : p.getXRot() < 0 ? Direction.UP : Direction.DOWN;
        for (int r = 0; r < 4; r++) {
            int[] d = arrowDir(f, r);
            if (d[0] == want.getStepX() && d[1] == want.getStepY() && d[2] == want.getStepZ()) return r;
        }
        return 0;
    }

    static final class ChalkItem extends Item {
        ChalkItem() {
            super(new Item.Properties().stacksTo(1));
        }

        @Override
        public InteractionResult useOn(UseOnContext c) {
            Player p = c.getPlayer();
            if (p == null) return InteractionResult.PASS;
            ItemStack s = c.getItemInHand();
            CompoundTag t = s.getOrCreateTag();
            if (!t.contains("crosses")) {
                t.putInt("crosses", USES);
                t.putInt("arrows", USES);
            }
            boolean arrow = t.getBoolean("arrow");
            String key = arrow ? "arrows" : "crosses";
            if (t.getInt(key) <= 0) {
                if (!c.getLevel().isClientSide) p.displayClientMessage(Component.literal("No " + (arrow ? "arrows" : "crosses") + " left"), true);
                return InteractionResult.FAIL;
            }
            Direction f = c.getClickedFace();
            BlockPos at = c.getClickedPos().relative(f);
            Level l = c.getLevel();
            BlockState mark = Mark.class.cast(MARK.get()).defaultBlockState().setValue(Mark.FACING, f).setValue(Mark.KIND, arrow ? Kind.ARROW : Kind.CROSS).setValue(Mark.ROT, arrow ? rotFor(f, p) : 0);
            if (!l.getBlockState(at).canBeReplaced() || !mark.canSurvive(l, at)) return InteractionResult.FAIL;
            if (!l.isClientSide) {
                l.setBlock(at, mark, 3);
                l.playSound(null, at, SoundEvents.SAND_PLACE, SoundSource.PLAYERS, 0.8F, 1.4F);
                t.putInt(key, t.getInt(key) - 1);
                p.displayClientMessage(status(t), true);
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }

        /** In the air: switch between X and arrow. */
        @Override
        public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
            ItemStack s = p.getItemInHand(h);
            CompoundTag t = s.getOrCreateTag();
            t.putBoolean("arrow", !t.getBoolean("arrow"));
            if (!l.isClientSide) p.displayClientMessage(status(t), true);
            return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
        }

        private static Component status(CompoundTag t) {
            return Component.literal((t.getBoolean("arrow") ? "Arrow" : "X") + "   X " + t.getInt("crosses") + "   Arrows " + t.getInt("arrows") + "   (use in the air to switch)");
        }
    }
}
