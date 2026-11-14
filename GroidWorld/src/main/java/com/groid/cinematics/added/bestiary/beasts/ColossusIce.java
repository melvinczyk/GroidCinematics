/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Position
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.EntityType$Builder
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.MobCategory
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.LevelReader
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.StateDefinition$Builder
 *  net.minecraft.world.level.block.state.properties.IntegerProperty
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.level.material.MapColor
 *  net.minecraft.world.level.material.PushReaction
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.CollisionContext
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package com.groid.cinematics.added.bestiary.beasts;

import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.Glaze;
import com.groid.cinematics.added.bestiary.beasts.IceColossus;
import com.groid.cinematics.added.bestiary.beasts.IceGuard;
import com.groid.cinematics.added.bestiary.beasts.Shots;
import com.groid.cinematics.added.bestiary.neo.bus.api.IEventBus;
import com.groid.cinematics.added.bestiary.neo.neoforge.common.NeoForge;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.tick.ServerTickEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredBlock;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredHolder;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredItem;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredRegister;
import com.groid.cinematics.added.bestiary.v21.SyncBuilder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ColossusIce {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("bestiary");
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("bestiary");
    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, "bestiary");
    public static final DeferredBlock<FrostSpike> SPIKE = BLOCKS.register("frost_spike", () -> new FrostSpike(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).strength(1.2f).sound(SoundType.GLASS).noOcclusion().noLootTable().pushReaction(PushReaction.DESTROY)));
    public static final DeferredItem<BlockItem> SPIKE_ITEM = ITEMS.registerSimpleBlockItem(SPIKE, new Item.Properties());
    public static final DeferredBlock<Glaze> GLAZE = BLOCKS.register("glaze", () -> new Glaze(BlockBehaviour.Properties.of().mapColor(MapColor.ICE).friction(0.989f).instabreak().sound(SoundType.GLASS).noOcclusion().noLootTable().pushReaction(PushReaction.DESTROY).isValidSpawn((s, l, p, e) -> false)));
    public static final DeferredBlock<FrostSpike> SAND_SPIKE = BLOCKS.register("sand_spike", () -> new FrostSpike(BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(1.0f).sound(SoundType.STONE).noOcclusion().noLootTable().pushReaction(PushReaction.DESTROY)));
    public static final DeferredHolder<EntityType<?>, EntityType<IceShard>> SHARD = TYPES.register("ice_shard", () -> EntityType.Builder.of(IceShard::new, (MobCategory)MobCategory.MISC).sized(0.6f, 0.6f).clientTrackingRange(8).updateInterval(1).build("ice_shard"));
    private static final List<Passing> PASSING = new ArrayList<Passing>();

    private ColossusIce() {
    }

    static void register(IEventBus bus) {
        NeoForge.EVENT_BUS.addListener(ColossusIce::tickPassing);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
    }

    public static boolean brittle(BlockState s) {
        return s.is((Block)SPIKE.get()) || s.is(Blocks.ICE) || s.is(Blocks.PACKED_ICE) || s.is(Blocks.BLUE_ICE) || s.is(Blocks.FROSTED_ICE) || s.getBlock().builtInRegistryHolder().key().location().getPath().equals("icicle");
    }

    public static boolean stab(ServerLevel level, BlockPos p, int h) {
        return ColossusIce.stab(level, p, h, null);
    }

    public static boolean stab(ServerLevel level, BlockPos p, int h, Collection<BlockPos> raised) {
        return ColossusIce.stab(level, p, h, raised, (Block)SPIKE.get());
    }

    public static boolean stabFor(ServerLevel level, BlockPos p, int h, Block kind, int life) {
        ArrayList<BlockPos> raised = new ArrayList<BlockPos>();
        if (!ColossusIce.stab(level, p, h, raised, kind)) {
            return false;
        }
        PASSING.add(new Passing(level, raised, level.getGameTime() + (long)life));
        return true;
    }

    public static void passIn(ServerLevel level, List<BlockPos> blocks, int life) {
        if (!blocks.isEmpty()) {
            PASSING.add(new Passing(level, blocks, level.getGameTime() + (long)life));
        }
    }

    static void tickPassing(ServerTickEvent.Post e) {
        if (PASSING.isEmpty()) {
            return;
        }
        PASSING.removeIf(p -> {
            if (p.level().getGameTime() < p.until()) {
                return false;
            }
            for (int k = p.blocks().size() - 1; k >= 0; --k) {
                BlockPos q = p.blocks().get(k);
                BlockState s = p.level().getBlockState(q);
                if (!(s.getBlock() instanceof FrostSpike)) continue;
                p.level().sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, s), (double)q.getX() + 0.5, (double)q.getY() + 0.5, (double)q.getZ() + 0.5, 8, 0.25, 0.3, 0.25, 0.05);
                p.level().setBlock(q, Blocks.AIR.defaultBlockState(), 3);
            }
            return true;
        });
    }

    public static boolean stab(ServerLevel level, BlockPos p, int h, Collection<BlockPos> raised, Block kind) {
        BlockPos q;
        BlockState was;
        int k;
        if (!level.getBlockState(p.below()).isFaceSturdy((BlockGetter)level, p.below(), Direction.UP)) {
            return false;
        }
        int n = 0;
        for (k = 0; k < h && ((was = level.getBlockState(q = p.above(k))).isAir() || was.canBeReplaced()) && level.getEntitiesOfClass(LivingEntity.class, new AABB(q).inflate(0.1), e -> !(e instanceof IceColossus)).isEmpty(); ++k) {
            ++n;
        }
        if (n == 0) {
            return false;
        }
        for (k = 0; k < n; ++k) {
            int part = n == 1 ? 2 : (k == n - 1 ? 2 : (k == 0 ? 0 : 1));
            level.setBlock(p.above(k), (BlockState)kind.defaultBlockState().setValue((Property)FrostSpike.PART, (Comparable)Integer.valueOf(part)), 3);
            if (raised == null) continue;
            raised.add(p.above(k).immutable());
        }
        level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, kind == SPIKE.get() ? Blocks.BLUE_ICE.defaultBlockState() : Blocks.SANDSTONE.defaultBlockState()), (double)p.getX() + 0.5, (double)p.getY() + 0.3, (double)p.getZ() + 0.5, 10, 0.35, 0.2, 0.35, 0.25);
        return true;
    }

    public static void stabCluster(ServerLevel level, Vec3 at, int tallest, RandomSource r, Collection<BlockPos> raised) {
        BlockPos c = BlockPos.containing((Position)at);
        ColossusIce.stab(level, c, tallest, raised);
        int more = r.nextInt(3);
        for (int k = 0; k < more; ++k) {
            BlockPos q = c.offset(r.nextInt(3) - 1, 0, r.nextInt(3) - 1);
            if (q.equals(c)) continue;
            ColossusIce.stab(level, q, 1 + r.nextInt(Math.max(1, tallest - 1)), raised);
        }
    }

    private record Passing(ServerLevel level, List<BlockPos> blocks, long until) {
    }

    public static final class FrostSpike
    extends Block {
        public static final IntegerProperty PART = IntegerProperty.create((String)"part", (int)0, (int)2);
        private static final VoxelShape BASE = Block.box((double)2.0, (double)0.0, (double)2.0, (double)14.0, (double)16.0, (double)14.0);
        private static final VoxelShape MIDDLE = Block.box((double)4.0, (double)0.0, (double)4.0, (double)12.0, (double)16.0, (double)12.0);
        private static final VoxelShape TIP = Block.box((double)5.0, (double)0.0, (double)5.0, (double)11.0, (double)14.0, (double)11.0);

        FrostSpike(BlockBehaviour.Properties p) {
            super(p);
            this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)PART, (Comparable)Integer.valueOf(2)));
        }

        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(new Property[]{PART});
        }

        public VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return switch ((Integer)s.getValue((Property)PART)) {
                case 0 -> BASE;
                case 1 -> MIDDLE;
                default -> TIP;
            };
        }

        public boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
            BlockState down = level.getBlockState(pos.below());
            return down.is((Block)this) || down.isFaceSturdy((BlockGetter)level, pos.below(), Direction.UP);
        }

        public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor level, BlockPos pos, BlockPos np) {
            if (d == Direction.DOWN && !this.canSurvive(s, (LevelReader)level, pos)) {
                return Blocks.AIR.defaultBlockState();
            }
            return s;
        }

        public void fallOn(Level level, BlockState s, BlockPos pos, Entity e, float dist) {
            if ((Integer)s.getValue((Property)PART) == 2) {
                e.causeFallDamage(dist + 2.0f, 2.0f, level.damageSources().stalagmite());
            } else {
                super.fallOn(level, s, pos, e, dist);
            }
        }
    }

    public static final class IceShard
    extends Entity {
        private static final EntityDataAccessor<Boolean> SMALL = SynchedEntityData.defineId(IceShard.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
        private static final EntityDataAccessor<Boolean> ICICLE = SynchedEntityData.defineId(IceShard.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
        private int life = 40;
        private boolean arc;
        private float hurts;
        @Nullable
        private LivingEntity by;

        public IceShard(EntityType<? extends IceShard> type, Level level) {
            super(type, level);
            this.noPhysics = true;
        }

        public static IceShard throwFrom(ServerLevel level, Vec3 at, Vec3 v, boolean small, boolean arc, int life) {
            IceShard s = new IceShard(SHARD.get(), (Level)level);
            s.setPos(at.x, at.y, at.z);
            s.setDeltaMovement(v);
            s.entityData.set(SMALL, small);
            s.arc = arc;
            s.life = life;
            s.aim();
            level.addFreshEntity((Entity)s);
            return s;
        }

        public boolean small() {
            return (Boolean)this.entityData.get(SMALL);
        }

        public boolean icicle() {
            return (Boolean)this.entityData.get(ICICLE);
        }

        public IceShard asIcicle() {
            this.entityData.set(ICICLE, true);
            return this;
        }

        public IceShard hurting(float damage, LivingEntity thrower) {
            this.hurts = damage;
            this.by = thrower;
            return this;
        }

        protected void defineSynchedData() {
            SyncBuilder b = new SyncBuilder(this.entityData);
            b.define(SMALL, false);
            b.define(ICICLE, false);
        }

        private void aim() {
            Vec3 v = this.getDeltaMovement();
            if (v.lengthSqr() < 1.0E-6) {
                return;
            }
            this.setYRot((float)(Mth.atan2((double)v.x, (double)v.z) * 57.29577951308232));
            this.setXRot((float)(Mth.atan2((double)v.y, (double)v.horizontalDistance()) * 57.29577951308232));
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
        }

        public void tick() {
            super.tick();
            Vec3 v = this.getDeltaMovement();
            if (this.arc) {
                v = v.add(0.0, -0.05, 0.0);
            }
            this.setDeltaMovement(v);
            Vec3 next = this.position().add(v);
            boolean blocked = !this.level().getBlockState(BlockPos.containing((Position)next)).getCollisionShape((BlockGetter)this.level(), BlockPos.containing((Position)next)).isEmpty();
            float yr = this.getYRot();
            float xr = this.getXRot();
            this.setPos(next.x, next.y, next.z);
            this.aim();
            this.yRotO = yr;
            this.xRotO = xr;
            if (this.level().isClientSide) {
                if (this.tickCount % 2 == 0) {
                    this.level().addParticle((ParticleOptions)BeastFx.FROST.get().of(0xDFF6FF, this.small() ? 0.5f : 0.8f), this.getX(), this.getY(), this.getZ(), -v.x * 0.05, -v.y * 0.05, -v.z * 0.05);
                }
                return;
            }
            if (this.hurts > 0.0f) {
                for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.35))) {
                    if (e == this.by || e instanceof IceGuard || !e.isAlive()) continue;
                    e.hurt(this.damageSources().mobProjectile((Entity)this, this.by), this.hurts);
                    e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() + 30, e.getTicksFrozen() + 40));
                    this.shatter((ServerLevel)this.level());
                    return;
                }
            }
            if (blocked || --this.life <= 0 || Shots.shotDown((ServerLevel)this.level(), next, 0.8)) {
                this.shatter((ServerLevel)this.level());
            }
        }

        private void shatter(ServerLevel level) {
            level.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), this.getX(), this.getY() + 0.2, this.getZ(), this.small() ? 4 : 10, 0.3, 0.2, 0.3, 0.2);
            BeastFx.burst(level, BeastFx.CHUNK, this.random.nextBoolean() ? 0 : 12, this.small() ? 1.2f : 2.0f, this.position().add(0.0, 0.3, 0.0), this.small() ? 4 : 9, 0.2, 0.18, 0.3);
            if (!this.small()) {
                level.playSound(null, this.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.2f, 0.8f + this.random.nextFloat() * 0.3f);
            }
            this.discard();
        }

        protected void readAdditionalSaveData(CompoundTag tag) {
            this.discard();
        }

        protected void addAdditionalSaveData(CompoundTag tag) {
        }
    }
}

