package com.groid.cinematics.compat.alexscaves.lux;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.PrimalMagmaBlock;
import com.github.alexmodguy.alexscaves.server.misc.ACTagRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * The ground the Luxtructosaurus' moves change for a while: floor turned to primordial magma or split by fissures, platforms raised, walls of magma
 * rolled out, chunks of floor torn up. Every block put down is put back on its own time, and only while it is still ours (mined or replaced
 * meanwhile, it is left alone); all of it goes back when the boss dies or the server stops.
 */
public final class LuxGround {
    /** A block we put down: what was there, when it goes back, and the block we put (it goes back only while that is still there). */
    private record Temp(BlockState was, long until, Block put) {}

    /** Per level (the same spot in two dimensions is two spots). */
    private static final Map<ServerLevel, Map<BlockPos, Temp>> TEMP = new HashMap<>();

    private LuxGround() {}

    static BlockState magma() {
        return ACBlockRegistry.PRIMAL_MAGMA.get().defaultBlockState().setValue(PrimalMagmaBlock.ACTIVE, true);
    }

    static BlockState fissure() {
        return ACBlockRegistry.FISSURE_PRIMAL_MAGMA.get().defaultBlockState();
    }

    static BlockState basalt() {
        return ACBlockRegistry.FLOOD_BASALT.get().defaultBlockState();
    }

    /**
     * Puts {@code state} at {@code pos} until game time {@code until}. A spot that is already ours keeps what was there first and only gets the
     * later time (and the new block); one that is ours no longer (mined, replaced) is let go and not touched. Callers check the spot is fit.
     */
    static boolean put(ServerLevel level, BlockPos pos, BlockState state, long until) {
        BlockPos key = pos.immutable();
        Map<BlockPos, Temp> here = TEMP.computeIfAbsent(level, k -> new HashMap<>());
        Temp t = here.get(key);
        if (t != null) {
            if (!level.getBlockState(key).is(t.put) && !regrown(level, key, t)) {
                here.remove(key);
                return false;
            }
            if (!level.getBlockState(key).equals(state)) level.setBlock(key, state, 3);
            here.put(key, new Temp(t.was, Math.max(t.until, until), state.getBlock()));
            return true;
        }
        here.put(key, new Temp(level.getBlockState(key), until, state.getBlock()));
        level.setBlock(key, state, 3);
        return true;
    }

    static boolean ours(ServerLevel level, BlockPos pos) {
        Map<BlockPos, Temp> here = TEMP.get(level);
        return here != null && here.containsKey(pos);
    }

    /** A floor block we may change: solid, breakable, not too hard, no block entity, air over it; natural magma and fissures are left be. */
    static boolean floorFit(ServerLevel level, BlockPos q) {
        if (ours(level, q)) return level.getBlockState(q.above()).isAir();
        BlockState st = level.getBlockState(q);
        float hard = st.getDestroySpeed(level, q);
        return st.isSolidRender(level, q) && hard >= 0 && hard < 40 && level.getBlockEntity(q) == null && !st.is(ACTagRegistry.UNMOVEABLE)
                && !st.is(ACBlockRegistry.PRIMAL_MAGMA.get()) && !st.is(ACBlockRegistry.FISSURE_PRIMAL_MAGMA.get()) && level.getBlockState(q.above()).isAir();
    }

    /** The floor block {@code q} turned to {@code state} (magma, a fissure) until {@code until}, if it is fit. */
    static boolean lay(ServerLevel level, BlockPos q, BlockState state, long until) {
        return floorFit(level, q) && put(level, q, state, until);
    }

    /** Glowing primordial magma within {@code rad} of the floor block {@code at}. */
    static void scorch(ServerLevel level, BlockPos at, int rad, long until) {
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-rad, -1, -rad), at.offset(rad, 1, rad))) {
            if (Math.sqrt(q.distSqr(at)) > rad + 0.5) continue;
            lay(level, q, magma(), until);
        }
    }

    /** {@code state} stood on the floor at {@code cell} (air, solid under it, nobody in it) until {@code until}. */
    static boolean raise(ServerLevel level, BlockPos cell, BlockState state, long until) {
        if (!ours(level, cell) && (!level.getBlockState(cell).isAir() || !level.getBlockState(cell.below()).isSolidRender(level, cell.below()))) return false;
        if (occupied(level, cell)) return false;
        return put(level, cell, state, until);
    }

    /** Something living, or the boss itself, stands in the block {@code cell}. */
    static boolean occupied(ServerLevel level, BlockPos cell) {
        return !level.getEntitiesOfClass(Entity.class, new AABB(cell), e -> e.isAlive() && !e.isSpectator() && (e instanceof net.minecraft.world.entity.LivingEntity)).isEmpty();
    }

    /**
     * A floor block that can be torn out and thrown: fit floor, not already ours, and solid all round and under (nothing can flow into the hole,
     * and nothing hung on its sides falls off).
     */
    static boolean liftable(ServerLevel level, BlockPos q) {
        if (ours(level, q) || !floorFit(level, q)) return false;
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            if (d == net.minecraft.core.Direction.UP) continue;
            BlockPos n = q.relative(d);
            if (!level.getBlockState(n).isSolidRender(level, n) || !level.getFluidState(n).isEmpty()) return false;
        }
        return true;
    }

    /** Tears the floor block {@code q} out (air until {@code until}, then put back). Returns what it was. */
    static BlockState tear(ServerLevel level, BlockPos q, long until) {
        BlockState was = level.getBlockState(q);
        put(level, q, Blocks.AIR.defaultBlockState(), until);
        return was;
    }

    /** The topmost solid floor block in the column at ({@code x}, {@code z}), from 3 over {@code y} to 6 under it, with air over it; or null. */
    static BlockPos floor(ServerLevel level, double x, double z, int y) {
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
        for (int dy = 3; dy >= -6; dy--) {
            q.set(bx, y + dy, bz);
            if (level.getBlockState(q).isSolidRender(level, q) && level.getBlockState(q.above()).isAir()) return q.immutable();
        }
        return null;
    }

    /** Puts back whatever is due ({@code all}: everything in {@code level}). */
    static void restore(ServerLevel level, long now, boolean all) {
        Map<BlockPos, Temp> here = TEMP.get(level);
        if (here == null || here.isEmpty()) return;
        for (var it = here.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            Temp t = e.getValue();
            if (!all && now < t.until) continue;
            if (level.getBlockState(e.getKey()).is(t.put) || regrown(level, e.getKey(), t)) level.setBlock(e.getKey(), t.was, 3);
            it.remove();
        }
    }

    /**
     * A fissure of ours grows itself back into floor once no one is watching the boss (FissurePrimalMagmaBlock.tick: flood basalt, or a block
     * the mod regrows); that spot is still ours. Anything else there (a player's block, anything with a block entity) is not.
     */
    private static boolean regrown(ServerLevel level, BlockPos pos, Temp t) {
        if (t.put != ACBlockRegistry.FISSURE_PRIMAL_MAGMA.get() || level.getBlockEntity(pos) != null) return false;
        BlockState cur = level.getBlockState(pos);
        return cur.is(ACBlockRegistry.FLOOD_BASALT.get()) || cur.is(ACTagRegistry.REGENERATES_AFTER_PRIMORDIAL_BOSS_FIGHT);
    }

    @SubscribeEvent
    public static void onStopping(ServerStoppingEvent event) {
        for (ServerLevel l : event.getServer().getAllLevels()) restore(l, Long.MAX_VALUE, true);
        TEMP.clear();                                                // the levels themselves are let go
    }
}
