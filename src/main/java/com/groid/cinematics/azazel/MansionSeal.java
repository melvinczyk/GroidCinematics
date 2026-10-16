package com.groid.cinematics.azazel;

import com.groid.cinematics.lore.helvar.wisp.ApexGate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Azazel's Nether mansion is sealed. Its inner pieces (entry hall, corridors, cave, the boss room) cannot be dug, built in or blown open by
 * anyone but creative / spectator players, and nobody walks in unless they have felled every apex boss.
 * <p>
 * Nothing is placed in the world: the rule reads the structure's saved start ({@code StructureManager#getStructureWithPieceAt}), which every
 * generated mansion already has, so mansions made before this existed are covered too. The "veil" is shown as crimson spores on the
 * mansion's doors for those who may not pass.
 */
public final class MansionSeal {
    private static final ResourceLocation MANSION = new ResourceLocation("netherman", "mansion_nether");
    /** The templates that are the mansion proper; the open city and the church tops are not sealed. */
    private static final String[] SEALED = {"mansion_cor", "mansion_cave", "mansion_boss", "mansion_entercity"};
    private static final String[] DOORS = {"netherman:grand_door", "netherman:entrance"};

    private static Structure structure;
    /** Where each player last stood outside the seal, to put them back. */
    private static final Map<UUID, Vec3> SAFE = new HashMap<>();
    /** Door positions per sealed piece (keyed by its minimum corner), found once from the loaded blocks. */
    private static final Map<Long, List<BlockPos>> DOOR_CACHE = new HashMap<>();

    private MansionSeal() {}

    static boolean exempt(Player p) {
        return p.isCreative() || p.isSpectator();
    }

    private static Structure structure(ServerLevel level) {
        if (structure == null) structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(MANSION);
        return structure;
    }

    /** The sealed piece's box around this position, or null. */
    private static BoundingBox sealedAt(ServerLevel level, BlockPos pos) {
        if (level.dimension() != Level.NETHER) return null;
        Structure s = structure(level);
        if (s == null) return null;
        StructureStart start = level.structureManager().getStructureWithPieceAt(pos, s);
        if (!start.isValid()) return null;
        for (StructurePiece piece : start.getPieces()) {
            if (!piece.getBoundingBox().isInside(pos) || !sealed(piece)) continue;
            return piece.getBoundingBox();
        }
        return null;
    }

    /** For dev tests: is this position inside a sealed piece of a mansion? */
    public static boolean isSealed(ServerLevel level, BlockPos pos) {
        return sealedAt(level, pos) != null;
    }

    private static boolean sealed(StructurePiece piece) {
        if (!(piece instanceof PoolElementStructurePiece pe)) return false;
        String t = pe.getElement().toString();
        for (String s : SEALED) if (t.contains(s)) return true;
        return false;
    }

    private static boolean mayPass(ServerPlayer p) {
        return exempt(p) || ApexGate.apexLeft(p) == 0;
    }

    private static void deny(ServerPlayer p, BlockPos at) {
        int left = ApexGate.apexLeft(p);
        p.displayClientMessage(Component.literal("§4The way is sealed. " + left + " apex " + (left == 1 ? "boss stands" : "bosses stand") + " between you and this place."), true);
        ServerLevel l = p.serverLevel();
        l.playSound(null, at, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 1.0F, 0.6F);
        l.sendParticles(p, ParticleTypes.CRIMSON_SPORE, true, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 30, 0.6, 0.8, 0.6, 0.02);
    }

    // ------------------------------------------------------------------ the doors: only for those who may pass
    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || exempt(p) || ApexGate.apexLeft(p) == 0) return;
        Block b = p.level().getBlockState(e.getPos()).getBlock();
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(b);
        if (id == null || !id.getNamespace().equals("netherman")) return;
        if (!id.getPath().equals("grand_door") && !id.getPath().equals("grand_door_part") && !id.getPath().equals("entrance")) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.FAIL);
        if (e.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND) deny(p, e.getPos());
    }

    // ------------------------------------------------------------------ no digging, building or blasting in: the door is the way
    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent e) {
        if (exempt(e.getPlayer()) || !(e.getLevel() instanceof ServerLevel l) || sealedAt(l, e.getPos()) == null) return;
        e.setCanceled(true);
        if (e.getPlayer() instanceof ServerPlayer p)
            p.displayClientMessage(Component.literal("§4The walls hold. Go in by the door."), true);
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (e.getEntity() instanceof Player p && (exempt(p) || p instanceof ServerPlayer sp && mayPass(sp))) return;
        if (e.getLevel() instanceof ServerLevel l && sealedAt(l, e.getPos()) != null) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onExplode(ExplosionEvent.Detonate e) {
        if (!(e.getLevel() instanceof ServerLevel l) || l.dimension() != Level.NETHER) return;
        e.getAffectedBlocks().removeIf(pos -> sealedAt(l, pos) != null);
    }

    // ------------------------------------------------------------------ nobody inside who may not be: put them back, and show the veil
    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 10 != 0) return;
        ServerLevel l = p.serverLevel();
        if (l.dimension() != Level.NETHER) return;
        BlockPos pos = p.blockPosition();
        BoundingBox box = sealedAt(l, pos);
        if (mayPass(p)) return;
        if (box == null) {
            if (p.onGround()) SAFE.put(p.getUUID(), p.position());
            if (p.tickCount % 20 == 0) veil(l, p, pos);
            return;
        }
        Vec3 back = SAFE.get(p.getUUID());
        if (back != null) p.teleportTo(l, back.x, back.y, back.z, p.getYRot(), p.getXRot());
        else {                                                                                     // logged in inside, or arrived without a trail: out the nearest side that is clear of every sealed piece, else home
            BlockPos out = null;
            int best = Integer.MAX_VALUE;
            for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                for (int d = 4; d <= 240 && d < best; d += 4) {
                    BlockPos q = pos.relative(dir, d);
                    if (!l.hasChunkAt(q)) break;
                    if (sealedAt(l, q) == null) {
                        out = q;
                        best = d;
                        break;
                    }
                }
            }
            if (out != null) {
                int y = out.getY();
                for (int dy = 0; dy < 48; dy++) {                                                  // down to the nearest floor with room above
                    BlockPos f = out.below(dy);
                    if (!l.getBlockState(f).isAir() && l.getBlockState(f.above()).isAir() && l.getBlockState(f.above(2)).isAir()) {
                        y = f.getY() + 1;
                        break;
                    }
                }
                p.teleportTo(l, out.getX() + 0.5, y, out.getZ() + 0.5, p.getYRot(), p.getXRot());
            } else {
                BlockPos home = p.getRespawnPosition() != null ? p.getRespawnPosition() : p.server.overworld().getSharedSpawnPos();
                ServerLevel hl = p.server.getLevel(p.getRespawnPosition() != null ? p.getRespawnDimension() : Level.OVERWORLD);
                p.teleportTo(hl != null ? hl : p.server.overworld(), home.getX() + 0.5, home.getY(), home.getZ() + 0.5, p.getYRot(), p.getXRot());
            }
        }
        deny(p, pos);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        SAFE.remove(e.getEntity().getUUID());
    }

    /** Crimson spores on the mansion's doors near a player who may not pass. */
    private static void veil(ServerLevel l, ServerPlayer p, BlockPos pos) {
        Structure s = structure(l);
        if (s == null) return;
        StructureStart start = l.structureManager().getStructureWithPieceAt(pos.offset(0, 0, 0), s);
        // nearby: look for a start within reach by sampling the player's surroundings
        if (!start.isValid()) {
            for (BlockPos q : new BlockPos[]{pos.east(40), pos.west(40), pos.north(40), pos.south(40), pos.above(20), pos.below(20)}) {
                start = l.structureManager().getStructureWithPieceAt(q, s);
                if (start.isValid()) break;
            }
            if (!start.isValid()) return;
        }
        for (StructurePiece piece : start.getPieces()) {
            if (!sealed(piece)) continue;
            BoundingBox b = piece.getBoundingBox();
            if (!b.inflatedBy(32).isInside(pos)) continue;
            for (BlockPos d : doors(l, b))
                if (d.closerThan(pos, 28))
                    l.sendParticles(p, ParticleTypes.CRIMSON_SPORE, false, d.getX() + 0.5, d.getY() + 1.5, d.getZ() + 0.5, 12, 1.2, 1.5, 1.2, 0.01);
        }
    }

    private static List<BlockPos> doors(ServerLevel l, BoundingBox b) {
        long key = BlockPos.asLong(b.minX(), b.minY(), b.minZ());
        List<BlockPos> found = DOOR_CACHE.get(key);
        if (found != null) return found;
        if (!l.hasChunksAt(b.minX(), b.minZ(), b.maxX(), b.maxZ())) return List.of();               // never force chunks to load; try again next time
        found = new ArrayList<>();
        Block[] doors = new Block[DOORS.length];
        for (int i = 0; i < DOORS.length; i++) doors[i] = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(DOORS[i]));
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int x = b.minX(); x <= b.maxX(); x++)
            for (int z = b.minZ(); z <= b.maxZ(); z++)
                for (int y = b.minY(); y <= b.maxY(); y++) {
                    Block bl = l.getBlockState(m.set(x, y, z)).getBlock();
                    for (Block d : doors) if (bl == d) { found.add(m.immutable()); break; }
                }
        DOOR_CACHE.put(key, found);
        return found;
    }
}
