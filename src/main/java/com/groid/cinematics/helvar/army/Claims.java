package com.groid.cinematics.helvar.army;

import com.groid.cinematics.CineConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Helvar's claims on the land. The Overworld is cut into {@link #CELL}-block cells, and each cell, decided once by the world seed, either holds
 * a camp of his or does not (roughly one in {@code helvarClaimOneIn}, none near the world spawn). A cell is decided the first time a player is in range
 * of its site with the ground loaded but out of sight of it ({@link #MIN}..{@link #MAX} blocks), so a camp is something you <i>find</i> by going
 * out, with the beacon, the drums and the warped ground to lead you, not something a host plants when you provoke him. The further from
 * spawn, the stronger the camp; one with a village near it is stronger still, for he is besieging it. When a claimed camp falls he comes
 * back to that ground after {@link #RETURN} ticks.
 */
public final class Claims {
    private static final String NAME = "groid_helvar_claims";
    private static final int CELL = 400, MIN = 105, MAX = 150;
    private static final long RETURN = 24000L * 7, RETRY = 24000L * 2;

    public static final class Data extends SavedData {
        /** Cell -> the game time at which it may be decided again (Long.MAX_VALUE: decided, there is nothing there or a camp is standing). */
        final Map<Long, Long> ready = new HashMap<>();

        static Data load(CompoundTag tag) {
            Data d = new Data();
            long[] k = tag.getLongArray("k"), v = tag.getLongArray("v");
            for (int i = 0; i < k.length && i < v.length; i++) d.ready.put(k[i], v[i]);
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            long[] k = new long[ready.size()], v = new long[ready.size()];
            int i = 0;
            for (var e : ready.entrySet()) { k[i] = e.getKey(); v[i++] = e.getValue(); }
            tag.putLongArray("k", k);
            tag.putLongArray("v", v);
            return tag;
        }
    }

    private Claims() {}

    private static Data data(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
    }

    private static long key(int cx, int cz) {
        return ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
    }

    private static long cellOf(BlockPos p) {
        return key(Math.floorDiv(p.getX(), CELL), Math.floorDiv(p.getZ(), CELL));
    }

    /** A claimed camp fell: Helvar returns to this ground in a week. */
    public static void cleared(ServerLevel level, BlockPos at) {
        Data d = data(level);
        d.ready.put(cellOf(at), level.getGameTime() + RETURN);
        d.setDirty();
    }

    /** Where cell (cx, cz)'s site is, and whether it holds a camp at all: the same answer every time for a given world seed. */
    private static BlockPos site(ServerLevel level, int cx, int cz, boolean[] has) {
        Random r = new Random(level.getSeed() * 341873128712L + cx * 132897987541L + cz * 42317861L + 0x4845_4C56L);
        int x = cx * CELL + 60 + r.nextInt(CELL - 120), z = cz * CELL + 60 + r.nextInt(CELL - 120);
        has[0] = r.nextInt(CineConfig.CLAIM_ONE_IN.get()) == 0;
        return new BlockPos(x, 0, z);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 100 != 17 || !CineConfig.ENABLED.get() || !CineConfig.CAMP_CLAIMS.get() || com.groid.cinematics.openhand.OpenHand.helvarGone(e.getServer())) return;
        ServerLevel level = e.getServer().overworld();
        if (level.getDifficulty() == Difficulty.PEACEFUL || level.getGameTime() / 24000 < CineConfig.CLAIM_FIRST_DAY.get()) return;
        Data d = data(level);
        long now = level.getGameTime();
        boolean[] has = new boolean[1];
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.level() != level) continue;
            int cx = Math.floorDiv(p.getBlockX(), CELL), cz = Math.floorDiv(p.getBlockZ(), CELL);
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++) {
                    long key = key(cx + dx, cz + dz);
                    if (now < d.ready.getOrDefault(key, 0L)) continue;
                    BlockPos site = site(level, cx + dx, cz + dz, has);
                    double dist = Math.hypot(p.getX() - site.getX(), p.getZ() - site.getZ());
                    if (dist < MIN || dist > MAX || !level.isPositionEntityTicking(new BlockPos(site.getX(), level.getMinBuildHeight() + 70, site.getZ()))) continue;
                    d.setDirty();
                    double fromSpawn = Math.hypot(site.getX() - level.getSharedSpawnPos().getX(), site.getZ() - level.getSharedSpawnPos().getZ());
                    if (!has[0] || fromSpawn < 450) { d.ready.put(key, Long.MAX_VALUE); continue; }          // nothing of his here
                    BlockPos ground = Land.find(level, site.getX(), site.getZ(), 24);
                    if (ground == null || !Camps.canPlant(level, ground)) { d.ready.put(key, now + RETRY); continue; }    // water, or someone's bed: later
                    int strength = 1 + (int) (fromSpawn / 1100) + (HostDirector.village(level, ground, 240) != null ? 1 : 0);
                    if (Camps.claim(level, ground, strength)) d.ready.put(key, Long.MAX_VALUE);
                    else d.ready.put(key, now + RETRY);
                }
        }
    }
}
