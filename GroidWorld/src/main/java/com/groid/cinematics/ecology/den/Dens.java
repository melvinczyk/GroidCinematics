package com.groid.cinematics.ecology.den;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.Optional;

/**
 * GROID: beast dens in the world (docs/proposals/BEAST_ECOLOGY.md, section 5). A den is one authored template ({@code structures/den/*.nbt}, made by
 * tools/dens/dens.py) placed whole, only in the far-out lands (past the orb distance of its dimension), with its resident beast placed in it as the
 * den generates (like an ocean monument's elder guardians): persistent, tagged {@value #RESIDENT_TAG}, never taken by the roaming sweep.
 * Placement: {@code ground} (Overworld surface, not in water, on fairly level land), {@code nether_floor} (an open floor between the lava sea and the
 * roof), {@code floating} (the End: hung in the air above whatever is below). Which biomes, how often: the structure and structure set json.
 */
public final class Dens {
    public static final String RESIDENT_TAG = "groid_den_resident";

    static final DeferredRegister<StructureType<?>> TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, GroidCinematics.MOD_ID);
    static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, GroidCinematics.MOD_ID);
    public static final RegistryObject<StructureType<Den>> DEN = TYPES.register("den", () -> () -> Den.CODEC);
    public static final RegistryObject<StructurePieceType> DEN_PIECE = PIECES.register("den", () -> (StructurePieceType.StructureTemplateType) Piece::new);

    private Dens() {}

    public static void init(IEventBus modBus) {
        TYPES.register(modBus);
        PIECES.register(modBus);
    }

    static int far(String placement) {
        try {
            return switch (placement) {
                case "nether_floor" -> CineConfig.ORB_FAR_NETHER.get();
                case "floating" -> CineConfig.ORB_FAR_END.get();
                default -> CineConfig.ORB_FAR_OVERWORLD.get();
            };
        } catch (IllegalStateException notLoaded) {
            return switch (placement) { case "nether_floor" -> 4000; case "floating" -> 8000; default -> 25000; };
        }
    }

    public static final class Den extends Structure {
        public static final Codec<Den> CODEC = RecordCodecBuilder.create(i -> i.group(
                settingsCodec(i),
                ResourceLocation.CODEC.fieldOf("template").forGetter(d -> d.template),
                Codec.STRING.fieldOf("placement").forGetter(d -> d.placement),
                Codec.INT.optionalFieldOf("sink", 0).forGetter(d -> d.sink),
                ResourceLocation.CODEC.optionalFieldOf("resident").forGetter(d -> d.resident),
                BlockPos.CODEC.optionalFieldOf("resident_pos", BlockPos.ZERO).forGetter(d -> d.residentPos),
                Codec.BOOL.optionalFieldOf("ignore_distance", false).forGetter(d -> d.ignoreDistance)
        ).apply(i, Den::new));

        final ResourceLocation template;
        final String placement;
        final int sink;
        final Optional<ResourceLocation> resident;
        final BlockPos residentPos;
        final boolean ignoreDistance;

        Den(StructureSettings s, ResourceLocation template, String placement, int sink, Optional<ResourceLocation> resident, BlockPos residentPos, boolean ignoreDistance) {
            super(s);
            this.template = template; this.placement = placement; this.sink = sink; this.resident = resident; this.residentPos = residentPos;
            this.ignoreDistance = ignoreDistance;
        }

        @Override
        protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
            ChunkPos cp = ctx.chunkPos();
            int cx = cp.getMiddleBlockX(), cz = cp.getMiddleBlockZ();
            if (!ignoreDistance && Math.max(Math.abs(cx), Math.abs(cz)) < far(placement)) return Optional.empty();
            Vec3i size = ctx.structureTemplateManager().getOrCreate(template).getSize();
            int hx = size.getX() / 2, hz = size.getZ() / 2;
            ChunkGenerator gen = ctx.chunkGenerator();
            Integer y = switch (placement) {
                case "nether_floor" -> netherFloor(gen.getBaseColumn(cx, cz, ctx.heightAccessor(), ctx.randomState()), ctx.heightAccessor().getMinBuildHeight());
                case "floating" -> {
                    int s = gen.getFirstOccupiedHeight(cx, cz, Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());
                    yield s > ctx.heightAccessor().getMinBuildHeight() + 4 ? s + 14 : 46;
                }
                default -> {
                    int[] hs = new int[5];
                    int k = 0;
                    for (int[] o : new int[][]{{0, 0}, {-hx, -hz}, {hx, -hz}, {-hx, hz}, {hx, hz}}) {
                        int s = gen.getFirstOccupiedHeight(cx + o[0], cz + o[1], Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());
                        int f = gen.getFirstOccupiedHeight(cx + o[0], cz + o[1], Heightmap.Types.OCEAN_FLOOR_WG, ctx.heightAccessor(), ctx.randomState());
                        if (s - f > 1) yield null;                                  // water over this corner: not a den site
                        hs[k++] = s;
                    }
                    java.util.Arrays.sort(hs);
                    yield hs[4] - hs[0] > 22 ? null : hs[2];                        // on the median; too steep and the hillside would swallow it
                }
            };
            if (y == null) return Optional.empty();
            BlockPos origin = new BlockPos(cx - hx, y - sink, cz - hz);
            // the stub sits at the den's centre: the biome check is made there, not at a corner that may lie in the next biome
            return Optional.of(new GenerationStub(new BlockPos(cx, y, cz), b -> b.addPiece(new Piece(ctx.structureTemplateManager(), template, origin, resident, residentPos))));
        }

        /** The lowest open floor above the lava sea: solid below, 22 blocks of air above. */
        private static Integer netherFloor(NoiseColumn col, int minY) {
            for (int y = 34; y < 96; y++) {
                BlockState below = col.getBlock(y - 1);
                if (below.isAir() || !below.getFluidState().isEmpty()) continue;
                boolean open = true;
                for (int k = 0; k < 22 && open; k++) open = col.getBlock(y + k).isAir();
                if (open) return y;
            }
            return null;
        }

        @Override
        public StructureType<?> type() {
            return DEN.get();
        }
    }

    public static final class Piece extends TemplateStructurePiece {
        private final Optional<ResourceLocation> resident;
        private final BlockPos residentPos;

        Piece(StructureTemplateManager m, ResourceLocation template, BlockPos origin, Optional<ResourceLocation> resident, BlockPos residentPos) {
            super(DEN_PIECE.get(), 0, m, template, template.toString(), new StructurePlaceSettings(), origin);
            this.resident = resident; this.residentPos = residentPos;
        }

        Piece(StructureTemplateManager m, CompoundTag tag) {
            super(DEN_PIECE.get(), tag, m, rl -> new StructurePlaceSettings());
            this.resident = tag.contains("Resident") ? Optional.of(new ResourceLocation(tag.getString("Resident"))) : Optional.empty();
            this.residentPos = NbtUtils.readBlockPos(tag.getCompound("ResidentPos"));
        }

        @Override
        protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) {
            super.addAdditionalSaveData(ctx, tag);
            resident.ifPresent(r -> tag.putString("Resident", r.toString()));
            tag.put("ResidentPos", NbtUtils.writeBlockPos(residentPos));
        }

        @Override
        protected void handleDataMarker(String name, BlockPos pos, ServerLevelAccessor level, RandomSource random, BoundingBox box) {}

        @Override
        public void postProcess(WorldGenLevel level, StructureManager sm, ChunkGenerator gen, RandomSource random, BoundingBox box, ChunkPos chunk, BlockPos pivot) {
            super.postProcess(level, sm, gen, random, box, chunk, pivot);
            if (resident.isEmpty()) return;
            BlockPos at = templatePosition.offset(residentPos);
            if (!box.isInside(at)) return;                       // the resident's own chunk places it, once
            EntityType<?> t = EntityType.byString(resident.get().toString()).orElse(null);
            if (t == null) return;
            ServerLevel server = level.getLevel();
            Entity e = t.create(server);
            if (e == null) return;
            e.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, random.nextFloat() * 360F, 0F);
            if (e instanceof Mob m) {
                m.finalizeSpawn(level, level.getCurrentDifficultyAt(at), MobSpawnType.STRUCTURE, null, null);
                m.setPersistenceRequired();
                com.groid.cinematics.ecology.Temper.home(m, at);     // it keeps to its den (Temper)
            }
            e.addTag(RESIDENT_TAG);
            level.addFreshEntityWithPassengers(e);
        }
    }
}
