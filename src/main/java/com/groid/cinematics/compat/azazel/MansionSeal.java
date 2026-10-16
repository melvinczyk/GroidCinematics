package com.groid.cinematics.compat.azazel;

import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.openhand.paimon.PaimonGate;
import com.groid.cinematics.wisp.ApexGate;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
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
    private static final String[] DOORS = {"netherman:grand_door", "netherman:entrance"};

    private static Structure structure;
    /** Where each player last stood outside the seal, to put them back. */
    private static final Map<UUID, Vec3> SAFE = new HashMap<>();
    /** Door positions per sealed piece (keyed by its minimum corner), found once from the loaded blocks. */
    private static final Map<Long, List<BlockPos>> DOOR_CACHE = new HashMap<>();

    /** The ledger flag that switches the whole seal off, world-wide ({@code /groid boss azazel seal off}). */
    public static final String OFF_FLAG = "mansion_seal_off";
    private static volatile boolean off;

    private MansionSeal() {}

    public static boolean isOff() {
        return off;
    }

    /**
     * Switches the entry gate off or on, saved in the world's ledger: off lifts only the border, the doors' refusal and the ejection, so anyone may walk in by the doors.
     * The walls themselves never come down: nobody but creative / spectator digs, builds or blasts into the mansion, and no pearl or chorus fruit lands in it.
     */
    public static void setOff(net.minecraft.server.MinecraftServer server, boolean value) {
        if (value) AzazelLedger.set(server, OFF_FLAG);
        else AzazelLedger.clear(server, OFF_FLAG);
        off = value;
    }

    @SubscribeEvent
    public static void onServerStarted(net.minecraftforge.event.server.ServerStartedEvent e) {
        off = AzazelLedger.has(e.getServer(), OFF_FLAG);
    }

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

    /** Every piece of the mansion is inside the border. */
    private static boolean sealed(StructurePiece piece) {
        return piece instanceof PoolElementStructurePiece;
    }

    private static boolean mayPass(ServerPlayer p) {
        return exempt(p) || off || ApexGate.apexLeft(p) == 0 && PaimonGate.open(p.getServer());
    }

    private static void deny(ServerPlayer p, BlockPos at) {
        int left = ApexGate.apexLeft(p);
        if (left == 0) {                                        // every Apex is down: what still holds the door is Paimon
            p.displayClientMessage(Component.translatable("msg.groidcinematics.paimon.door").withStyle(net.minecraft.ChatFormatting.DARK_RED), true);
            PaimonGate.holdDoor(p, at);
        } else
            p.displayClientMessage(Component.literal("§4The way is sealed. " + left + " apex " + (left == 1 ? "boss stands" : "bosses stand") + " between you and this place."), true);
        ServerLevel l = p.serverLevel();
        l.playSound(null, at, SoundEvents.WARDEN_HEARTBEAT, SoundSource.BLOCKS, 1.0F, 0.6F);
        l.sendParticles(p, ParticleTypes.CRIMSON_SPORE, true, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 30, 0.6, 0.8, 0.6, 0.02);
    }

    // ------------------------------------------------------------------ the doors: only for those who may pass
    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickBlock e) {
        if (off) return;
        if (!(e.getEntity() instanceof ServerPlayer p) || mayPass(p)) return;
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

    // ------------------------------------------------------------------ no teleporting past a wall either: pearls and chorus fruit cannot land inside the mansion
    @SubscribeEvent
    public static void onTeleport(net.minecraftforge.event.entity.EntityTeleportEvent e) {
        if (!(e instanceof net.minecraftforge.event.entity.EntityTeleportEvent.EnderPearl) && !(e instanceof net.minecraftforge.event.entity.EntityTeleportEvent.ChorusFruit)) return;
        if (!(e.getEntity() instanceof ServerPlayer p) || exempt(p) || p.level().dimension() != Level.NETHER) return;
        if (sealedAt(p.serverLevel(), BlockPos.containing(e.getTargetX(), e.getTargetY(), e.getTargetZ())) == null) return;
        e.setCanceled(true);
        p.displayClientMessage(Component.literal("\u00a74The veil turns you aside. Go in by the door."), true);
    }

    // ------------------------------------------------------------------ nobody inside who may not be: put them back at once, and show the veil
    /** The sealed pieces' boxes around each player, refreshed once a second so the every-tick check is only box maths. */
    private static final Map<UUID, List<BoundingBox>> NEAR = new HashMap<>();

    private static List<BoundingBox> sealedBoxes(ServerLevel l, BlockPos pos) {
        List<BoundingBox> out = new ArrayList<>();
        Structure s = structure(l);
        if (s == null) return out;
        List<Long> seen = new ArrayList<>();
        ChunkPos c = new ChunkPos(pos);
        for (int dx = -3; dx <= 3; dx++)
            for (int dz = -3; dz <= 3; dz++)
                for (StructureStart start : l.structureManager().startsForStructure(new ChunkPos(c.x + dx, c.z + dz), st -> st == s)) {
                    if (!start.isValid() || seen.contains(start.getChunkPos().toLong())) continue;
                    seen.add(start.getChunkPos().toLong());
                    for (StructurePiece piece : start.getPieces()) if (sealed(piece)) out.add(piece.getBoundingBox());
                }
        return out;
    }

    private static boolean inAny(List<BoundingBox> boxes, int x, int y, int z) {
        for (BoundingBox b : boxes) if (b.isInside(x, y, z)) return true;
        return false;
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        ServerLevel l = p.serverLevel();
        if (off) {                                                                                 // switched off: the border comes down for everyone
            if (SENT.containsKey(p.getUUID()) && !SENT.get(p.getUUID()).isEmpty()) {
                NEAR.remove(p.getUUID());
                sync(p, List.of());
            }
            return;
        }
        if (l.dimension() != Level.NETHER) {
            if (SENT.containsKey(p.getUUID())) {                                                   // left the Nether: the border goes with it
                NEAR.remove(p.getUUID());
                sync(p, List.of());
            }
            return;
        }
        if (p.tickCount % 20 == 0 || !NEAR.containsKey(p.getUUID())) {
            NEAR.put(p.getUUID(), mayPass(p) ? List.of() : sealedBoxes(l, p.blockPosition()));
            sync(p, NEAR.get(p.getUUID()));
        }
        List<BoundingBox> boxes = NEAR.get(p.getUUID());
        if (boxes.isEmpty() || mayPass(p)) return;
        BlockPos pos = p.blockPosition();
        if (!inAny(boxes, pos.getX(), pos.getY(), pos.getZ())) {
            if (p.onGround() && p.tickCount % 2 == 0) SAFE.put(p.getUUID(), p.position());
            if (p.tickCount % 4 == 0) veil(l, p, pos, boxes);
            return;
        }
        Vec3 back = SAFE.get(p.getUUID());
        if (back != null && !inAny(boxes, Mth.floor(back.x), Mth.floor(back.y), Mth.floor(back.z))) {
            p.teleportTo(l, back.x, back.y, back.z, p.getYRot(), p.getXRot());
            p.setDeltaMovement(Vec3.ZERO);
            p.hurtMarked = true;
        } else {                                                                                   // logged in inside, or arrived without a trail: out the nearest side that is clear of every sealed piece, else home
            BlockPos out = null;
            int best = Integer.MAX_VALUE;
            for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                for (int d = 2; d <= 240 && d < best; d += 2) {
                    BlockPos q = pos.relative(dir, d);
                    if (!inAny(boxes, q.getX(), q.getY(), q.getZ())) {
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
                p.setDeltaMovement(Vec3.ZERO);
                p.hurtMarked = true;
            } else {
                BlockPos home = p.getRespawnPosition() != null ? p.getRespawnPosition() : p.server.overworld().getSharedSpawnPos();
                ServerLevel hl = p.server.getLevel(p.getRespawnPosition() != null ? p.getRespawnDimension() : Level.OVERWORLD);
                p.teleportTo(hl != null ? hl : p.server.overworld(), home.getX() + 0.5, home.getY(), home.getZ() + 0.5, p.getYRot(), p.getXRot());
            }
        }
        l.sendParticles(ParticleTypes.CRIMSON_SPORE, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 25, 0.4, 0.8, 0.4, 0.05);
        if (p.tickCount % 10 == 0) deny(p, pos);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        SAFE.remove(e.getEntity().getUUID());
        NEAR.remove(e.getEntity().getUUID());
        SENT.remove(e.getEntity().getUUID());
    }

    /** Crimson spores on the mansion's doors, for those who may not pass. (The border itself is drawn by the client from {@link CineNetwork.SealBoxes}.) */
    private static void veil(ServerLevel l, ServerPlayer p, BlockPos pos, List<BoundingBox> boxes) {
        for (BoundingBox b : boxes) {
            if (!b.inflatedBy(32).isInside(pos)) continue;
            for (BlockPos d : doors(l, b))
                if (d.closerThan(pos, 28))
                    l.sendParticles(p, ParticleTypes.CRIMSON_SPORE, false, d.getX() + 0.5, d.getY() + 1.5, d.getZ() + 0.5, 12, 1.2, 1.5, 1.2, 0.01);
        }
    }

    /** What each player's client was last told to draw the border around. */
    private static final Map<UUID, List<BoundingBox>> SENT = new HashMap<>();

    private static void sync(ServerPlayer p, List<BoundingBox> boxes) {
        if (boxes.equals(SENT.get(p.getUUID())) || boxes.isEmpty() && !SENT.containsKey(p.getUUID())) return;
        SENT.put(p.getUUID(), boxes);
        int[] d = new int[boxes.size() * 6];
        for (int i = 0; i < boxes.size(); i++) {
            BoundingBox b = boxes.get(i);
            d[i * 6] = b.minX(); d[i * 6 + 1] = b.minY(); d[i * 6 + 2] = b.minZ();
            d[i * 6 + 3] = b.maxX(); d[i * 6 + 4] = b.maxY(); d[i * 6 + 5] = b.maxZ();
        }
        CineNetwork.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> p), new CineNetwork.SealBoxes(d));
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
