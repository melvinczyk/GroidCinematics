package com.groid.cinematics.added.soulslike.nightlord;

import com.groid.cinematics.added.soulslike.nightlord.attack.AttackTuning;
import com.groid.cinematics.added.soulslike.nightlord.util.ServerScheduler;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

public class ForgeEventHandlers {
    private static final ResourceKey<Structure> TREE_OF_LIGHT = ResourceKey.create((ResourceKey)Registries.STRUCTURE, (ResourceLocation)new ResourceLocation("groidcinematics", "soulslike/" + "tree_of_light"));
    private static final int PROTECTED_MARGIN = 24;
    private static final Set<UUID> inProtectedArea = new HashSet<UUID>();
    private static int zoneTimer;
    private static final ResourceKey<Structure> MELKORS_KEEP;
    private static final BlockPos ARENA_CENTER_LOCAL;
    private static final int ARENA_RADIUS = 38;
    private static final int ARENA_BELOW = 8;
    private static final int ARENA_ABOVE = 56;
    private static final Map<Long, BlockPos> arenaCenters;

    @SubscribeEvent
    public static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener((PreparableReloadListener)new AttackTuning.Loader());
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            ServerScheduler.tick();
        }
    }

    @SubscribeEvent
    public static void onZoneTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (++zoneTimer < 20) {
            return;
        }
        zoneTimer = 0;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        inProtectedArea.clear();
        for (ServerLevel level : server.getAllLevels()) {
            for (ServerPlayer player : level.players()) {
                if (!ForgeEventHandlers.isProtected(level, player.blockPosition())) continue;
                inProtectedArea.add(player.getUUID());
            }
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player == null || player.isCreative()) {
            return;
        }
        LevelAccessor levelAccessor = event.getLevel();
        if (!(levelAccessor instanceof ServerLevel)) {
            return;
        }
        ServerLevel level = (ServerLevel)levelAccessor;
        if (ForgeEventHandlers.isProtected(level, event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        Player player;
        Entity entity = event.getEntity();
        if (!(entity instanceof Player) || (player = (Player)entity).isCreative()) {
            return;
        }
        LevelAccessor levelAccessor = event.getLevel();
        if (!(levelAccessor instanceof ServerLevel)) {
            return;
        }
        ServerLevel level = (ServerLevel)levelAccessor;
        if (ForgeEventHandlers.inMelkorArena(level, event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onBucket(FillBucketEvent event) {
        BlockPos pos;
        Player player = event.getEntity();
        if (player.isCreative()) {
            return;
        }
        Level level = event.getLevel();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel level2 = (ServerLevel)level;
        HitResult hitResult = event.getTarget();
        if (hitResult instanceof BlockHitResult) {
            BlockHitResult hit = (BlockHitResult)hitResult;
            pos = hit.getBlockPos();
        } else {
            pos = player.blockPosition();
        }
        if (ForgeEventHandlers.inMelkorArena(level2, pos)) {
            event.setCanceled(true);
        }
    }

    private static boolean isProtected(ServerLevel level, BlockPos pos) {
        return ForgeEventHandlers.nearStructure(level, pos) || ForgeEventHandlers.inMelkorArena(level, pos);
    }

    private static boolean inMelkorArena(ServerLevel level, BlockPos pos) {
        long dz;
        Structure structure = (Structure)level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(MELKORS_KEEP);
        if (structure == null) {
            return false;
        }
        StructureStart start = level.structureManager().getStructureAt(pos, structure);
        if (!start.isValid() || start.getPieces().isEmpty()) {
            return false;
        }
        BlockPos center = arenaCenters.computeIfAbsent(start.getChunkPos().toLong(), k -> ForgeEventHandlers.arenaCenter(start));
        if (center == null) {
            return false;
        }
        int dy = pos.getY() - center.getY();
        if (dy < -8 || dy > 56) {
            return false;
        }
        long dx = pos.getX() - center.getX();
        return dx * dx + (dz = (long)(pos.getZ() - center.getZ())) * dz <= 1444L;
    }

    @Nullable
    private static BlockPos arenaCenter(StructureStart start) {
        Object e = start.getPieces().get(0);
        if (!(e instanceof PoolElementStructurePiece)) {
            return null;
        }
        PoolElementStructurePiece piece = (PoolElementStructurePiece)e;
        return StructureTemplate.transform((BlockPos)ARENA_CENTER_LOCAL, (Mirror)Mirror.NONE, (Rotation)piece.getRotation(), (BlockPos)BlockPos.ZERO).offset((Vec3i)piece.getPosition());
    }

    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.isCreative()) {
            return;
        }
        if (inProtectedArea.contains(player.getUUID())) {
            event.setUseBlock(Event.Result.DENY);
            event.setCanceled(true);
        }
    }

    private static boolean nearStructure(ServerLevel level, BlockPos pos) {
        Structure structure = (Structure)level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(TREE_OF_LIGHT);
        if (structure == null) {
            return false;
        }
        int m = 24;
        for (int dx = -m; dx <= m; dx += m) {
            for (int dz = -m; dz <= m; dz += m) {
                if (!level.structureManager().getStructureAt(pos.offset(dx, 0, dz), structure).isValid()) continue;
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        ServerScheduler.clear();
        arenaCenters.clear();
    }

    static {
        MELKORS_KEEP = ResourceKey.create((ResourceKey)Registries.STRUCTURE, (ResourceLocation)new ResourceLocation("groidcinematics", "soulslike/" + "melkors_keep"));
        ARENA_CENTER_LOCAL = new BlockPos(46, 0, 44);
        arenaCenters = new ConcurrentHashMap<Long, BlockPos>();
    }
}

