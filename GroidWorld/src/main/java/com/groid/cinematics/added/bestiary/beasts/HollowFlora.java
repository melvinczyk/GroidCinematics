/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.MapCodec
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.tags.BlockTags
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.LevelReader
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.BushBlock
 *  net.minecraft.world.level.block.CarpetBlock
 *  net.minecraft.world.level.block.DoublePlantBlock
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraft.world.level.block.state.BlockBehaviour$OffsetType
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.properties.DoubleBlockHalf
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.level.material.MapColor
 *  net.minecraft.world.level.material.PushReaction
 *  net.minecraft.world.phys.shapes.CollisionContext
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.bestiary.beasts.BeastSounds;
import com.groid.cinematics.added.bestiary.beasts.TrapCrown;
import com.groid.cinematics.added.bestiary.neo.bus.api.IEventBus;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredBlock;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredRegister;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class HollowFlora {
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("bestiary");
    public static final DeferredBlock<CarpetBlock> MOSS = BLOCKS.register("crown_moss", () -> new CarpetBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.1f).sound(SoundType.MOSS_CARPET).noLootTable().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<SnapBud> SNAP_BUD = BLOCKS.register("snap_bud", () -> new SnapBud(HollowFlora.plant()));
    public static final DeferredBlock<Pitcher> PITCHER = BLOCKS.register("acid_pitcher", () -> new Pitcher(HollowFlora.plant().offsetType(BlockBehaviour.OffsetType.NONE)));
    public static final DeferredBlock<Tendril> TENDRIL = BLOCKS.register("thorn_tendril", () -> new Tendril(HollowFlora.plant().offsetType(BlockBehaviour.OffsetType.NONE)));
    public static final DeferredBlock<SporePuff> SPORE_PUFF = BLOCKS.register("spore_puff", () -> new SporePuff(HollowFlora.plant().lightLevel(s -> 10)));

    private HollowFlora() {
    }

    private static BlockBehaviour.Properties plant() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).noLootTable().pushReaction(PushReaction.DESTROY).offsetType(BlockBehaviour.OffsetType.XZ);
    }

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }

    public static class SporePuff
    extends BushBlock {
        static final MapCodec<SporePuff> CODEC = null;
        private static final VoxelShape SHAPE = SporePuff.box((double)4.0, (double)0.0, (double)4.0, (double)12.0, (double)10.0, (double)12.0);

        public SporePuff(BlockBehaviour.Properties p) {
            super(p);
        }

        public MapCodec<?> codec_() {
            return CODEC;
        }

        public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
            return SHAPE;
        }

        public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
            if (r.nextInt(8) == 0) {
                l.addParticle((ParticleOptions)ParticleTypes.SPORE_BLOSSOM_AIR, (double)p.getX() + 0.3 + r.nextDouble() * 0.4, (double)p.getY() + 0.7, (double)p.getZ() + 0.3 + r.nextDouble() * 0.4, 0.0, 0.01, 0.0);
            }
        }

        public void entityInside(BlockState s, Level l, BlockPos p, Entity e) {
            if (l instanceof ServerLevel) {
                ServerLevel sl = (ServerLevel)l;
                if (e instanceof LivingEntity && sl.random.nextInt(30) == 0) {
                    sl.sendParticles((ParticleOptions)ParticleTypes.SPORE_BLOSSOM_AIR, (double)p.getX() + 0.5, (double)p.getY() + 0.7, (double)p.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.01);
                    sl.playSound(null, p, SoundEvents.MOSS_STEP, SoundSource.BLOCKS, 0.5f, 1.6f);
                }
            }
        }
    }

    public static class Tendril
    extends Block {
        private static final VoxelShape SHAPE = Tendril.box((double)5.0, (double)0.0, (double)5.0, (double)11.0, (double)16.0, (double)11.0);

        public Tendril(BlockBehaviour.Properties p) {
            super(p);
        }

        public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
            return SHAPE;
        }

        public boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
            BlockState above = l.getBlockState(p.above());
            return above.is((Block)this) || above.isFaceSturdy((BlockGetter)l, p.above(), Direction.DOWN) || above.is(BlockTags.LOGS);
        }

        public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
            return d == Direction.UP && !this.canSurvive(s, (LevelReader)l, p) ? Blocks.AIR.defaultBlockState() : s;
        }

        public void entityInside(BlockState s, Level l, BlockPos p, Entity e) {
            if (!l.isClientSide && e instanceof LivingEntity) {
                Player pl;
                LivingEntity le = (LivingEntity)e;
                if (!(e instanceof TrapCrown || l.random.nextInt(20) != 0 || le instanceof Player && ((pl = (Player)le).isCreative() || pl.isSpectator()))) {
                    le.hurt(l.damageSources().sweetBerryBush(), 1.0f);
                }
            }
        }
    }

    public static class Pitcher
    extends DoublePlantBlock {
        public Pitcher(BlockBehaviour.Properties p) {
            super(p);
        }

        public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
            if (s.getValue((Property)HALF) == DoubleBlockHalf.UPPER && r.nextInt(6) == 0) {
                l.addParticle((ParticleOptions)ParticleTypes.ITEM_SLIME, (double)p.getX() + 0.5, (double)p.getY() + 0.6, (double)p.getZ() + 0.5, 0.0, 0.02, 0.0);
            }
        }
    }

    public static class SnapBud
    extends BushBlock {
        static final MapCodec<SnapBud> CODEC = null;
        private static final VoxelShape SHAPE = SnapBud.box((double)3.0, (double)0.0, (double)3.0, (double)13.0, (double)12.0, (double)13.0);

        public SnapBud(BlockBehaviour.Properties p) {
            super(p);
        }

        public MapCodec<?> codec_() {
            return CODEC;
        }

        public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
            return SHAPE;
        }

        public void entityInside(BlockState s, Level l, BlockPos p, Entity e) {
            Player pl;
            LivingEntity le;
            block5: {
                block4: {
                    if (l.isClientSide || !(e instanceof LivingEntity)) break block4;
                    le = (LivingEntity)e;
                    if (!(e instanceof TrapCrown) && l.random.nextInt(12) == 0) break block5;
                }
                return;
            }
            if (le instanceof Player && ((pl = (Player)le).isCreative() || pl.isSpectator())) {
                return;
            }
            le.hurt(l.damageSources().sweetBerryBush(), 2.0f);
            l.playSound(null, p, BeastSounds.CROWN_SNAP.get(), SoundSource.BLOCKS, 0.6f, 1.8f);
        }
    }
}

