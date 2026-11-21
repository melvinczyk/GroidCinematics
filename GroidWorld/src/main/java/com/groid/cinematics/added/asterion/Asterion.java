package com.groid.cinematics.added.asterion;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import com.groid.cinematics.added.asterion.AsterionConfig;
import com.groid.cinematics.added.asterion.AsterionWorldState;
import com.groid.cinematics.added.asterion.GreekRune;
import com.groid.cinematics.added.asterion.block.BarrelDoorBlock;
import com.groid.cinematics.added.asterion.block.BarrelDoorBlockEntity;
import com.groid.cinematics.added.asterion.block.DirectionalGateBlock;
import com.groid.cinematics.added.asterion.block.GreekBrazierBlock;
import com.groid.cinematics.added.asterion.block.GreekFireTorchBlock;
import com.groid.cinematics.added.asterion.block.GreekFireTorchBlockEntity;
import com.groid.cinematics.added.asterion.block.LabyrinthVineBlock;
import com.groid.cinematics.added.asterion.block.LabyrinthVineBlockEntity;
import com.groid.cinematics.added.asterion.block.LamenterBlock;
import com.groid.cinematics.added.asterion.block.LamenterBlockEntity;
import com.groid.cinematics.added.asterion.block.MinotaurDoorBlock;
import com.groid.cinematics.added.asterion.block.MinotaurDoorBlockEntity;
import com.groid.cinematics.added.asterion.block.OmegaLockBlock;
import com.groid.cinematics.added.asterion.block.OmegaLockBlockEntity;
import com.groid.cinematics.added.asterion.block.PillarBlock;
import com.groid.cinematics.added.asterion.block.PillarBlockEntity;
import com.groid.cinematics.added.asterion.block.PressureButtonBlock;
import com.groid.cinematics.added.asterion.block.RuneBlock;
import com.groid.cinematics.added.asterion.block.RuneBlockEntity;
import com.groid.cinematics.added.asterion.block.RuneBlockItem;
import com.groid.cinematics.added.asterion.block.RuneDoorBlock;
import com.groid.cinematics.added.asterion.block.ShortGrassBlock;
import com.groid.cinematics.added.asterion.block.SkeletonBlock;
import com.groid.cinematics.added.asterion.block.SkeletonBlockEntity;
import com.groid.cinematics.added.asterion.block.TimedTrapBlock;
import com.groid.cinematics.added.asterion.block.TimedTrapBlockEntity;
import com.groid.cinematics.added.asterion.block.WaterloggedMossBlock;
import com.groid.cinematics.added.asterion.block.WaterloggedMossCarpetBlock;
import com.groid.cinematics.added.asterion.effect.GreekFireBurn;
import com.groid.cinematics.added.asterion.entity.MinotaurAxeEntity;
import com.groid.cinematics.added.asterion.entity.MinotaurEntity;
import com.groid.cinematics.added.asterion.event.DeadSunEventSystem;
import com.groid.cinematics.added.asterion.game.AncientContent;
import com.groid.cinematics.added.asterion.game.WeaponCombatSystem;
import com.groid.cinematics.added.asterion.network.BossTelegraphPayload;
import com.groid.cinematics.added.asterion.network.DazePayload;
import com.groid.cinematics.added.asterion.network.MinotaurImpactPayload;
import com.groid.cinematics.added.asterion.network.RoofCollapsePayload;
import com.groid.cinematics.added.asterion.network.ragdoll.RagdollServerNetworking;
import com.groid.cinematics.added.asterion.port.compat.AsterionRegistry;
import com.groid.cinematics.added.asterion.port.compat.BlockCompat;
import com.groid.cinematics.added.asterion.port.legacy.EntityTypeBuilder;
import com.groid.cinematics.added.asterion.port.legacy.network.ServerPlayNetworking;
import com.groid.cinematics.added.asterion.worldgen.ArenaDebris;
import com.groid.cinematics.added.asterion.worldgen.AuthoredCatacombs;
import com.groid.cinematics.added.asterion.worldgen.BossArenaEncounter;
import com.groid.cinematics.added.asterion.worldgen.CatacombArena;
import com.groid.cinematics.added.asterion.worldgen.WorldGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * GROID: Asterion's registry, cut to what the Minotaur and its arena need and registered through Forge's RegisterEvent ({@link AsterionRegistry} keeps the
 * original's own {@code register(registry, id, value)} call shape). Every registry name is ours with an {@code asterion_} prefix.
 */
public final class Asterion {
    private Asterion() {}

    /**
     * Forces this class's static initialiser, which builds every block, item, entity type and the rest. It must run inside the BLOCK RegisterEvent (the vanilla registries
     * refuse new blocks and items before it: "Registry is already frozen"), so {@link AsterionBoot} calls it from there and never earlier.
     */
    public static void bootstrap() {}

    public static final String MOD_ID = "asterion";

    /** A resource of the port (a structure template, a texture): ours live under a asterion/ folder. */
    public static ResourceLocation res(String path) {
        return new ResourceLocation("groidcinematics", "asterion/" + path);
    }

    public static final ResourceKey<Level> ASTERION_LEVEL = ResourceKey.create((ResourceKey)Registries.DIMENSION, (ResourceLocation)Asterion.id("labyrinth"));

    public static final SoundEvent MINOTAUR_ENTRY_ROAR = Asterion.registerSound("minotaur_entry_roar");

    public static final SoundEvent MINOTAUR_ROAR = Asterion.registerSound("minotaur_roar");

    public static final SoundEvent ARENA_PILLAR_BREAK = Asterion.registerSound("arena_pillar_break");

    public static final SoundEvent MINOTAUR_AXE_DRAW = Asterion.registerSound("minotaur_axe_draw");

    public static final SoundEvent MINOTAUR_AXE_THROW = Asterion.registerSound("minotaur_axe_throw");

    public static final SoundEvent MINOTAUR_AXE_FLIGHT_LOOP = Asterion.registerSound("minotaur_axe_flight_loop");

    public static final SoundEvent MINOTAUR_AXE_SWING = Asterion.registerSound("minotaur_axe_swing");

    public static final SoundEvent MINOTAUR_SWORD_SWING = Asterion.registerSound("minotaur_sword_swing");

    public static final SoundEvent MINOTAUR_FIST_SWING = Asterion.registerSound("minotaur_fist_swing");

    public static final SoundEvent MINOTAUR_FIST_SWING_COMBO = Asterion.registerSound("minotaur_fist_swing_combo");

    public static final SoundEvent MINOTAUR_SWORD_SHEATHE = Asterion.registerSound("minotaur_sword_sheathe");

    public static final SoundEvent MINOTAUR_LAND_LIGHT = Asterion.registerSound("minotaur_land_light");

    public static final SoundEvent MINOTAUR_LAND_SLAM = Asterion.registerSound("minotaur_land_slam");

    public static final SoundEvent MINOTAUR_CHARGE_HIT_WALL = Asterion.registerSound("minotaur_charge_hit_wall");

    public static final SoundEvent MINOTAUR_CHARGE_HIT_PLAYER = Asterion.registerSound("minotaur_charge_hit_player");

    public static final SoundEvent MINOTAUR_CHARGE_ROAR = Asterion.registerSound("minotaur_charge_roar");

    public static final SoundEvent MINOTAUR_CHARGE_WARNING = Asterion.registerSound("minotaur_charge_warning");

    public static final SoundEvent MINOTAUR_AGGRO = Asterion.registerSound("minotaur_aggro");

    public static final SoundEvent MINOTAUR_STAGGER = Asterion.registerSound("minotaur_stagger");

    public static final SoundEvent MINOTAUR_HURT_LIGHT = Asterion.registerSound("minotaur_hurt_light");

    public static final SoundEvent MINOTAUR_HURT_EXPOSED = Asterion.registerSound("minotaur_hurt_exposed");

    public static final SoundEvent MINOTAUR_STEP = Asterion.registerSound("minotaur_step");

    public static final SoundEvent MINOTAUR_DOOR_OPENCLOSE = Asterion.registerSound("minotaur_door_openclose");

    public static final SoundEvent MINOTAUR_DOOR_BREAK = Asterion.registerSound("minotaur_door_break");

    public static final Block ANCIENT_BRICKS = Asterion.registerBlock("ancient_bricks", MapColor.COLOR_BROWN, Block::new);

    public static final Block ANCIENT_MOSSY_BRICKS = Asterion.registerBlock("ancient_mossy_bricks", MapColor.TERRACOTTA_GREEN, Block::new);

    public static final Block ANCIENT_BRICK_SLAB = Asterion.registerBlock("ancient_brick_slab", MapColor.COLOR_BROWN, SlabBlock::new);

    public static final Block ANCIENT_BRICK_STAIRS = Asterion.registerBlock("ancient_brick_stairs", MapColor.COLOR_BROWN, properties -> new StairBlock(ANCIENT_BRICKS.defaultBlockState(), (BlockBehaviour.Properties)properties){});

    public static final Block ANCIENT_BRICK_WALL = Asterion.registerBlock("ancient_brick_wall", MapColor.COLOR_BROWN, WallBlock::new);

    public static final Block ANCIENT_PLANKS = Asterion.registerBlock("ancient_planks", MapColor.COLOR_BROWN, properties -> new Block(properties.strength(2.0f, 3.0f).sound(SoundType.WOOD)));

    public static final Block ANCIENT_PLANK_SLAB = Asterion.registerBlock("ancient_plank_slab", MapColor.COLOR_BROWN, properties -> new SlabBlock(properties.strength(2.0f, 3.0f).sound(SoundType.WOOD)));

    public static final Block DEAD_WOOD = Asterion.registerBlock("dead_wood", MapColor.COLOR_BROWN, properties -> new RotatedPillarBlock(properties.strength(3.2f, 5.0f).sound(SoundType.WOOD).ignitedByLava()));

    public static final Block ANCIENT_STONE = Asterion.registerBlock("ancient_stone", MapColor.TERRACOTTA_BROWN, properties -> new Block(properties.strength(2.0f, 6.0f).sound(SoundType.STONE)));

    public static final Block SHADED_SHALE_CELESTIAL_GOLD_ORE = Asterion.registerBlock("shaded_shale_celestial_gold_ore", MapColor.DEEPSLATE, p -> new Block(p.strength(4.5f, 9.0f).requiresCorrectToolForDrops()));

    public static final Block SHADED_SHALE_TARNISHED_GOLD_ORE = Asterion.registerBlock("shaded_shale_tarnished_gold_ore", MapColor.DEEPSLATE, p -> new Block(p.strength(4.5f, 9.0f).requiresCorrectToolForDrops()));

    public static final Block MOSSY_ANCIENT_STONE = Asterion.registerBlock("mossy_ancient_stone", MapColor.TERRACOTTA_GREEN, Block::new);

    public static final Block ANCIENT_MOSS = Asterion.registerBlock("ancient_moss", MapColor.TERRACOTTA_GREEN, properties -> new WaterloggedMossBlock(properties.strength(0.1f).sound(SoundType.MOSS)));

    public static final Block ANCIENT_MOSS_CARPET = Asterion.registerBlock("ancient_moss_carpet", MapColor.TERRACOTTA_GREEN, properties -> new WaterloggedMossCarpetBlock(properties.noCollission().strength(0.1f).sound(SoundType.MOSS_CARPET)));

    public static final LeavesBlock ANCIENT_LEAVES = (LeavesBlock)Asterion.registerBlock("ancient_leaves", MapColor.TERRACOTTA_BROWN, properties -> new LeavesBlock(properties.strength(0.2f).randomTicks().sound(SoundType.GRASS).noOcclusion()));

    public static final Block SHORT_GRASS = Asterion.registerBlock("short_grass", MapColor.PLANT, properties -> new ShortGrassBlock(properties.noCollission().replaceable().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ)));

    public static final Block ANCIENT_STONE_STAIRS = Asterion.registerBlock("ancient_stone_stairs", MapColor.TERRACOTTA_BROWN, properties -> new StairBlock(ANCIENT_STONE.defaultBlockState(), (BlockBehaviour.Properties)properties){});

    public static final Block MAZESTEEL_BLOCK = Asterion.registerBlock("mazesteel_block", MapColor.METAL, Block::new);

    public static final Block MAZESTEEL_SLAB = Asterion.registerBlock("mazesteel_slab", MapColor.METAL, properties -> new SlabBlock(properties.sound(SoundType.METAL)));

    public static final Block MAZESTEEL_STAIRS = Asterion.registerBlock("mazesteel_stairs", MapColor.METAL, properties -> new StairBlock(MAZESTEEL_BLOCK.defaultBlockState(), properties.sound(SoundType.METAL)){});

    public static final Block MAZESTEEL_BARS = Asterion.registerBlock("mazesteel_bars", MapColor.METAL, properties -> new IronBarsBlock(properties.noOcclusion().sound(SoundType.METAL)));

    public static final Block SLICK_CATACOMB_STONE = Asterion.registerBlock("slick_catacomb_stone", MapColor.TERRACOTTA_CYAN, properties -> new Block(properties.friction(0.985f)));

    public static final Block GREEK_BRAZIER = Asterion.registerBlock("greek_brazier", MapColor.COLOR_GREEN, properties -> new GreekBrazierBlock(properties.noOcclusion().lightLevel(state -> (Boolean)state.getValue((Property)BlockStateProperties.LIT) != false ? 12 : 0)));

    public static final Block GREEK_FIRE_LANTERN = Asterion.registerBlock("greek_fire_lantern", MapColor.COLOR_GREEN, properties -> new Block(properties.sound(SoundType.METAL).lightLevel(state -> 15)));

    public static final Block RED_FIRE_LANTERN = Asterion.registerBlock("red_fire_lantern", MapColor.COLOR_RED, properties -> new Block(properties.sound(SoundType.METAL).lightLevel(state -> 15)));

    public static final GreekFireTorchBlock GREEK_FIRE_WALL_TORCH = (GreekFireTorchBlock)Asterion.registerBlock("greek_fire_wall_torch", MapColor.COLOR_GREEN, properties -> new GreekFireTorchBlock(properties.noOcclusion().strength(0.4f).sound(SoundType.METAL).lightLevel(state -> (Boolean)state.getValue((Property)GreekFireTorchBlock.LIT) != false ? 14 : 0), true, GreekFireTorchBlock.FireColor.GREEK));

    public static final GreekFireTorchBlock GREEK_FIRE_FLOOR_TORCH = (GreekFireTorchBlock)Asterion.registerBlock("greek_fire_floor_torch", MapColor.COLOR_GREEN, properties -> new GreekFireTorchBlock(properties.noOcclusion().strength(0.4f).sound(SoundType.METAL).lightLevel(state -> (Boolean)state.getValue((Property)GreekFireTorchBlock.LIT) != false && (Boolean)state.getValue((Property)GreekFireTorchBlock.TOP) != false ? 14 : 0), false, GreekFireTorchBlock.FireColor.GREEK));

    public static final GreekFireTorchBlock RED_FIRE_WALL_TORCH = Asterion.torch("red_fire_wall_torch", true, GreekFireTorchBlock.FireColor.RED);

    public static final GreekFireTorchBlock RED_FIRE_FLOOR_TORCH = Asterion.torch("red_fire_floor_torch", false, GreekFireTorchBlock.FireColor.RED);

    public static final GreekFireTorchBlock ORANGE_FIRE_WALL_TORCH = Asterion.torch("orange_fire_wall_torch", true, GreekFireTorchBlock.FireColor.ORANGE);

    public static final GreekFireTorchBlock ORANGE_FIRE_FLOOR_TORCH = Asterion.torch("orange_fire_floor_torch", false, GreekFireTorchBlock.FireColor.ORANGE);

    public static final BlockEntityType<GreekFireTorchBlockEntity> GREEK_FIRE_TORCH_BLOCK_ENTITY = AsterionRegistry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Asterion.id("greek_fire_torch"), BlockEntityType.Builder.of(GreekFireTorchBlockEntity::new, (Block[])new Block[]{GREEK_FIRE_WALL_TORCH, GREEK_FIRE_FLOOR_TORCH, RED_FIRE_WALL_TORCH, RED_FIRE_FLOOR_TORCH, ORANGE_FIRE_WALL_TORCH, ORANGE_FIRE_FLOOR_TORCH}).build(null));

    public static final Block LAMENTER = Asterion.registerBlock("lamenter", MapColor.TERRACOTTA_BROWN, LamenterBlock::new);

    public static final Block PRESSURE_BUTTON = Asterion.registerBlock("pressure_button", MapColor.METAL, properties -> new PressureButtonBlock(properties.noOcclusion().strength(1.4f, 6.0f).sound(SoundType.METAL)));

    public static final BlockEntityType<LamenterBlockEntity> LAMENTER_BLOCK_ENTITY = AsterionRegistry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Asterion.id("lamenter"), BlockEntityType.Builder.of(LamenterBlockEntity::new, (Block[])new Block[]{LAMENTER}).build(null));

    public static final Block PILLAR = Asterion.registerBlock("pillar", MapColor.COLOR_BROWN, props -> new PillarBlock(props.noOcclusion().strength(8.0f, 1200.0f).sound(SoundType.WOOD).noLootTable()));

    public static final BlockEntityType<PillarBlockEntity> PILLAR_BLOCK_ENTITY = AsterionRegistry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Asterion.id("pillar"), BlockEntityType.Builder.of(PillarBlockEntity::new, (Block[])new Block[]{PILLAR}).build(null));

    public static final Block MINOTAUR_DOOR = Asterion.registerBlock("minotaur_door", MapColor.COLOR_BROWN, properties -> new MinotaurDoorBlock(properties.noOcclusion().strength(8.0f, 1200.0f).noLootTable()));

    public static final BlockEntityType<MinotaurDoorBlockEntity> MINOTAUR_DOOR_BLOCK_ENTITY = AsterionRegistry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Asterion.id("minotaur_door"), BlockEntityType.Builder.of(MinotaurDoorBlockEntity::new, (Block[])new Block[]{MINOTAUR_DOOR}).build(null));

    public static final Block BARREL_DOOR = Asterion.registerBlock("barrel_door", MapColor.COLOR_BROWN, properties -> new BarrelDoorBlock(properties.noOcclusion().strength(3.0f, 6.0f).sound(SoundType.WOOD).noLootTable()));

    public static final BlockEntityType<BarrelDoorBlockEntity> BARREL_DOOR_BLOCK_ENTITY = AsterionRegistry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Asterion.id("barrel_door"), BlockEntityType.Builder.of(BarrelDoorBlockEntity::new, (Block[])new Block[]{BARREL_DOOR}).build(null));

    public static final ChainBlock MAZESTEEL_CHAIN = (ChainBlock)Asterion.registerBlock("mazesteel_chain", MapColor.METAL, properties -> new ChainBlock(properties.noOcclusion().sound(SoundType.CHAIN)));

    public static final DirectionalGateBlock MAZESTEEL_GATE = (DirectionalGateBlock)Asterion.registerBlock("mazesteel_gate", MapColor.METAL, properties -> new DirectionalGateBlock(properties.noOcclusion()));

    public static final OmegaLockBlock OMEGA_LOCK = (OmegaLockBlock)Asterion.registerBlock("omega_lock", MapColor.METAL, properties -> new OmegaLockBlock(properties.noOcclusion().strength(8.0f, 1200.0f).sound(SoundType.METAL)));

    public static final BlockEntityType<OmegaLockBlockEntity> OMEGA_LOCK_BLOCK_ENTITY = AsterionRegistry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Asterion.id("omega_lock"), BlockEntityType.Builder.of(OmegaLockBlockEntity::new, (Block[])new Block[]{OMEGA_LOCK}).build(null));

    public static final LabyrinthVineBlock LABYRINTH_VINE = (LabyrinthVineBlock)Asterion.registerBlock("labyrinth_vine", MapColor.COLOR_BROWN, properties -> new LabyrinthVineBlock(properties.noOcclusion().strength(0.4f).sound(SoundType.VINE).lightLevel(state -> 5)), properties -> properties.food(new FoodProperties.Builder().nutrition(1).saturationMod(0.15f).effect(new MobEffectInstance(MobEffects.GLOWING, 200), 1.0f).build()));

    public static final SkeletonBlock SKELETON = (SkeletonBlock)Asterion.registerBlock("skeleton", MapColor.COLOR_LIGHT_GRAY, properties -> new SkeletonBlock(properties.noOcclusion().strength(0.45f).sound(SoundType.BONE_BLOCK)));

    public static final RuneBlock[] RUNE_BLOCKS = Asterion.registerRuneBlocks();

    public static final BlockEntityType<RuneBlockEntity> RUNE_BLOCK_ENTITY = AsterionRegistry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Asterion.id("rune"), BlockEntityType.Builder.of(RuneBlockEntity::new, (Block[])RUNE_BLOCKS).build(null));

    public static final BlockEntityType<LabyrinthVineBlockEntity> LABYRINTH_VINE_BLOCK_ENTITY = AsterionRegistry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Asterion.id("labyrinth_vine"), BlockEntityType.Builder.of(LabyrinthVineBlockEntity::new, (Block[])new Block[]{LABYRINTH_VINE}).build(null));

    public static final BlockEntityType<SkeletonBlockEntity> SKELETON_BLOCK_ENTITY = AsterionRegistry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Asterion.id("skeleton"), BlockEntityType.Builder.of(SkeletonBlockEntity::new, (Block[])new Block[]{SKELETON}).build(null));

    private static final ResourceKey<EntityType<?>> MINOTAUR_ENTITY_KEY = ResourceKey.create((ResourceKey)Registries.ENTITY_TYPE, (ResourceLocation)Asterion.id("minotaur"));

    public static final EntityType<MinotaurEntity> MINOTAUR = AsterionRegistry.register(BuiltInRegistries.ENTITY_TYPE, MINOTAUR_ENTITY_KEY, EntityTypeBuilder.of(MinotaurEntity::new, MobCategory.MONSTER).sized(1.25f * AsterionConfig.INSTANCE.minotaurScale, 2.75f * AsterionConfig.INSTANCE.minotaurScale).clientTrackingRange(16).build("asterion:minotaur"));

    private static final ResourceKey<EntityType<?>> MINOTAUR_AXE_KEY = ResourceKey.create((ResourceKey)Registries.ENTITY_TYPE, (ResourceLocation)Asterion.id("minotaur_axe"));

    public static final EntityType<MinotaurAxeEntity> MINOTAUR_AXE = AsterionRegistry.register(BuiltInRegistries.ENTITY_TYPE, MINOTAUR_AXE_KEY, EntityTypeBuilder.of(MinotaurAxeEntity::new, MobCategory.MISC).sized(1.0f, 1.0f).clientTrackingRange(16).updateInterval(1).build("asterion:minotaur_axe"));

    public static final SimpleParticleType MINOTAUR_BELCH_SMOKE = AsterionRegistry.register(BuiltInRegistries.PARTICLE_TYPE, Asterion.id("minotaur_belch_smoke"), new SimpleParticleType(false));

    public static final SimpleParticleType GREEK_FIRE = AsterionRegistry.register(BuiltInRegistries.PARTICLE_TYPE, Asterion.id("greek_fire"), new SimpleParticleType(false));

    public static final SimpleParticleType MINOTAUR_BELCH_FIRE = AsterionRegistry.register(BuiltInRegistries.PARTICLE_TYPE, Asterion.id("minotaur_belch_fire"), new SimpleParticleType(false));

    public static final SimpleParticleType GREEK_FIRE_SOOT = AsterionRegistry.register(BuiltInRegistries.PARTICLE_TYPE, Asterion.id("greek_fire_soot"), new SimpleParticleType(false));

    public static final SimpleParticleType DOOR_SMOKE = AsterionRegistry.register(BuiltInRegistries.PARTICLE_TYPE, Asterion.id("door_smoke"), new SimpleParticleType(false));

    public static final SimpleParticleType DOOR_DUST = AsterionRegistry.register(BuiltInRegistries.PARTICLE_TYPE, Asterion.id("door_dust"), new SimpleParticleType(false));

    public static final SimpleParticleType RUMBLE_SMOKE = AsterionRegistry.register(BuiltInRegistries.PARTICLE_TYPE, Asterion.id("rumble_smoke"), new SimpleParticleType(false));

    public static ResourceLocation id(String path) {
        return new ResourceLocation("groidcinematics", "asterion_" + path);
    }

    private static SoundEvent registerSound(String name) {
        ResourceLocation identifier = Asterion.id(name);
        return AsterionRegistry.register(BuiltInRegistries.SOUND_EVENT, identifier, SoundEvent.createVariableRangeEvent((ResourceLocation)identifier));
    }

    private static GreekFireTorchBlock torch(String name, boolean wall, GreekFireTorchBlock.FireColor color) {
        return (GreekFireTorchBlock)Asterion.registerBlock(name, color == GreekFireTorchBlock.FireColor.RED ? MapColor.COLOR_RED : MapColor.COLOR_ORANGE, properties -> new GreekFireTorchBlock(properties.noOcclusion().strength(0.4f).sound(SoundType.METAL).lightLevel(state -> (Boolean)state.getValue((Property)GreekFireTorchBlock.LIT) != false && (wall || (Boolean)state.getValue((Property)GreekFireTorchBlock.TOP) != false) ? 14 : 0), wall, color));
    }

    private static Block registerBlock(String name, MapColor color, Function<BlockBehaviour.Properties, Block> factory) {
        return Asterion.registerBlock(name, color, factory, UnaryOperator.identity());
    }

    private static Block registerBlock(String name, MapColor color, Function<BlockBehaviour.Properties, Block> factory, UnaryOperator<Item.Properties> itemProperties) {
        Block block = Asterion.registerBlockWithoutItem(name, color, factory);
        ResourceLocation identifier = Asterion.id(name);
        ResourceKey itemKey = ResourceKey.create((ResourceKey)Registries.ITEM, (ResourceLocation)identifier);
        Item.Properties properties = (Item.Properties)itemProperties.apply(new Item.Properties());
        AsterionRegistry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, properties));
        return block;
    }

    private static RuneBlock[] registerRuneBlocks() {
        RuneBlock[] runes = new RuneBlock[GreekRune.values().length];
        for (int index = 0; index < runes.length; ++index) {
            int runeIndex = index;
            String name = "rune_" + (index + 1);
            runes[index] = (RuneBlock)Asterion.registerBlockWithoutItem(name, MapColor.COLOR_BROWN, properties -> new RuneBlock(runeIndex, properties.noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)));
            ResourceKey itemKey = ResourceKey.create((ResourceKey)Registries.ITEM, (ResourceLocation)Asterion.id(name));
            AsterionRegistry.register(BuiltInRegistries.ITEM, itemKey, new RuneBlockItem(runes[index], runeIndex, new Item.Properties()));
        }
        return runes;
    }

    public static final SoundEvent BARREL_DOOR_OPEN = Asterion.registerSound("barrel_door_open");
    public static final SoundEvent BARREL_DOOR_CLOSE = Asterion.registerSound("barrel_door_close");
    public static final SoundEvent METAL_HIT = Asterion.registerSound("metal_hit_sound");
    public static final SimpleParticleType LAMENTER_TEAR = AsterionRegistry.register(BuiltInRegistries.PARTICLE_TYPE, Asterion.id("lamenter_tear"), new SimpleParticleType(false));
    /** GROID: the keys are plain items here (the Memory hands them out, or a door needs none). */
    public static final Item MINOTAUR_KEY = AsterionRegistry.register(BuiltInRegistries.ITEM, Asterion.id("minotaur_key"), new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final Item OMEGA_KEY = AsterionRegistry.register(BuiltInRegistries.ITEM, Asterion.id("omega_key"), new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static final SimpleParticleType BRAZIER_FIRE = AsterionRegistry.register(BuiltInRegistries.PARTICLE_TYPE, Asterion.id("brazier_fire"), new SimpleParticleType(false));
    public static final SimpleParticleType FLY = AsterionRegistry.register(BuiltInRegistries.PARTICLE_TYPE, Asterion.id("fly"), new SimpleParticleType(false));
    public static final SimpleParticleType FIREFLY = AsterionRegistry.register(BuiltInRegistries.PARTICLE_TYPE, Asterion.id("firefly"), new SimpleParticleType(false));


    // the labyrinth ruins' extra blocks
    public static final Block ANCIENT_PLANK_STAIRS = Asterion.registerBlock("ancient_plank_stairs", MapColor.COLOR_BROWN, properties -> new StairBlock(ANCIENT_PLANKS.defaultBlockState(), properties.strength(2.0f, 3.0f).sound(SoundType.WOOD)){});
    public static final Block SHALE = Asterion.registerBlock("shale", MapColor.DEEPSLATE, p -> new Block(p.requiresCorrectToolForDrops()));
    public static final Block SHALE_BRICKS = Asterion.registerBlock("shale_bricks", MapColor.DEEPSLATE, p -> new Block(p.requiresCorrectToolForDrops()));
    public static final Block SHALE_BRICK_SLAB = Asterion.registerBlock("shale_brick_slab", MapColor.DEEPSLATE, p -> new SlabBlock(p.requiresCorrectToolForDrops()));
    public static final Block SHALE_BRICK_STAIRS = Asterion.registerBlock("shale_brick_stairs", MapColor.DEEPSLATE, p -> new StairBlock(SHALE_BRICKS.defaultBlockState(), p.requiresCorrectToolForDrops()));
    public static final Block SHADED_SHALE = Asterion.registerBlock("shaded_shale", MapColor.DEEPSLATE, p -> new Block(p.requiresCorrectToolForDrops()));
    public static final Block SHADED_SHALE_WALL = Asterion.registerBlock("shaded_shale_wall", MapColor.DEEPSLATE, p -> new WallBlock(p.requiresCorrectToolForDrops()));
    public static final Block SHADED_SHALE_BRICKS = Asterion.registerBlock("shaded_shale_bricks", MapColor.DEEPSLATE, p -> new Block(p.requiresCorrectToolForDrops()));
    public static final Block ANCIENT_STONE_SLAB = Asterion.registerBlock("ancient_stone_slab", MapColor.TERRACOTTA_BROWN, SlabBlock::new);

    // the memory delve's catacomb rooms (memory/delve, tools/make_asterion_rooms.py): the rest of the mazesteel and dead wood, and the two wall traps
    public static final Block POLISHED_MAZESTEEL = Asterion.registerBlock("polished_mazesteel", MapColor.METAL, p -> new Block(p.sound(SoundType.METAL)));
    public static final Block POLISHED_MAZESTEEL_SLAB = Asterion.registerBlock("polished_mazesteel_slab", MapColor.METAL, p -> new SlabBlock(p.sound(SoundType.METAL)));
    public static final Block POLISHED_MAZESTEEL_STAIRS = Asterion.registerBlock("polished_mazesteel_stairs", MapColor.METAL, p -> new StairBlock(POLISHED_MAZESTEEL.defaultBlockState(), p.sound(SoundType.METAL)){});
    public static final Block POLISHED_MAZESTEEL_WALL = Asterion.registerBlock("polished_mazesteel_wall", MapColor.METAL, p -> new WallBlock(p.sound(SoundType.METAL)));
    public static final Block MAZESTEEL_BRICKS = Asterion.registerBlock("mazesteel_bricks", MapColor.METAL, p -> new Block(p.sound(SoundType.METAL)));
    public static final Block MAZESTEEL_BRICK_SLAB = Asterion.registerBlock("mazesteel_brick_slab", MapColor.METAL, p -> new SlabBlock(p.sound(SoundType.METAL)));
    public static final Block MAZESTEEL_BRICK_STAIRS = Asterion.registerBlock("mazesteel_brick_stairs", MapColor.METAL, p -> new StairBlock(MAZESTEEL_BRICKS.defaultBlockState(), p.sound(SoundType.METAL)){});
    public static final Block MAZESTEEL_BRICK_WALL = Asterion.registerBlock("mazesteel_brick_wall", MapColor.METAL, p -> new WallBlock(p.sound(SoundType.METAL)));
    public static final Block DEAD_WOOD_PLANKS = Asterion.registerBlock("dead_wood_planks", MapColor.COLOR_BROWN, p -> new Block(p.strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final Block DEAD_WOOD_SLAB = Asterion.registerBlock("dead_wood_slab", MapColor.COLOR_BROWN, p -> new SlabBlock(p.strength(2.0f, 3.0f).sound(SoundType.WOOD)));
    public static final Block DEAD_WOOD_STAIRS = Asterion.registerBlock("dead_wood_stairs", MapColor.COLOR_BROWN, p -> new StairBlock(DEAD_WOOD_PLANKS.defaultBlockState(), p.strength(2.0f, 3.0f).sound(SoundType.WOOD)){});
    public static final Block SHALE_SLAB = Asterion.registerBlock("shale_slab", MapColor.DEEPSLATE, p -> new SlabBlock(p.requiresCorrectToolForDrops()));
    public static final Block TARNISHED_GOLD_BLOCK = Asterion.registerBlock("tarnished_gold_block", MapColor.GOLD, p -> new Block(p.sound(SoundType.METAL)));
    public static final Block FIRE_BURST_TRAP = Asterion.registerBlock("fire_burst_trap", MapColor.TERRACOTTA_BROWN, p -> new TimedTrapBlock(false, p.strength(8.0f, 1200.0f)));
    public static final Block SPEWER = Asterion.registerBlock("spewer", MapColor.TERRACOTTA_BROWN, p -> new TimedTrapBlock(true, p.strength(8.0f, 1200.0f)));
    public static final BlockEntityType<TimedTrapBlockEntity> TRAP_BLOCK_ENTITY = AsterionRegistry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Asterion.id("timed_trap"), BlockEntityType.Builder.of(TimedTrapBlockEntity::new, FIRE_BURST_TRAP, SPEWER).build(null));

    private static Block registerBlockWithoutItem(String name, MapColor color, Function<BlockBehaviour.Properties, Block> factory) {
        ResourceLocation identifier = Asterion.id(name);
        return AsterionRegistry.register(BuiltInRegistries.BLOCK, identifier, factory.apply(BlockBehaviour.Properties.of().mapColor(color).strength(3.5f, 8.0f).sound(SoundType.DEEPSLATE)));
    }
}
