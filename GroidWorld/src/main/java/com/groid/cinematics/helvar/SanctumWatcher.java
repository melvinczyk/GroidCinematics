package com.groid.cinematics.helvar;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Helvar's Sanctums (Jaden's Nether Expansion): a Treacherous Candle relit, held through its waves, or lost. The candle is read
 * through its block state only ({@code lit}, {@code completed}, {@code broken}), so nothing here needs that mod to compile or load.
 * A candle is watched from the moment a player touches it.
 */
public final class SanctumWatcher {
    private static final ResourceLocation CANDLE = new ResourceLocation("netherexp", "treacherous_candle");

    private static final class Watch {
        final ResourceKey<Level> dim;
        final BlockPos pos;
        UUID by;
        boolean lit, completed, broken;
        long nextMid, idleSince;

        Watch(ResourceKey<Level> dim, BlockPos pos, UUID by) {
            this.dim = dim;
            this.pos = pos;
            this.by = by;
        }
    }

    /** He does not comment on every candle: one lit, won or lost in this many is answered (the win/fail tallies still count every one). */
    private static final int SPEAK_ONE_IN = 5;
    private static final Map<String, Watch> WATCHED = new HashMap<>();

    private SanctumWatcher() {}

    private static String key(ResourceKey<Level> dim, BlockPos pos) {
        return dim.location() + "@" + pos.asLong();
    }

    @SubscribeEvent
    public static void touched(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel level)) return;
        if (!CANDLE.equals(ForgeRegistries.BLOCKS.getKey(level.getBlockState(e.getPos()).getBlock()))) return;
        Watch w = WATCHED.computeIfAbsent(key(level.dimension(), e.getPos()), k -> {
            Watch n = new Watch(level.dimension(), e.getPos().immutable(), p.getUUID());
            n.lit = flag(level.getBlockState(e.getPos()), "lit");
            n.completed = flag(level.getBlockState(e.getPos()), "completed");
            n.broken = flag(level.getBlockState(e.getPos()), "broken");
            n.idleSince = level.getGameTime();
            return n;
        });
        w.by = p.getUUID();
    }

    /** Watches the candle at {@code pos} as if {@code p} had touched it (test command). */
    public static void track(ServerLevel level, BlockPos pos, ServerPlayer p) {
        WATCHED.computeIfAbsent(key(level.dimension(), pos), k -> {
            Watch n = new Watch(level.dimension(), pos.immutable(), p.getUUID());
            n.idleSince = level.getGameTime();
            return n;
        }).by = p.getUUID();
    }

    private static boolean flag(BlockState s, String name) {
        return s.getBlock().getStateDefinition().getProperty(name) instanceof BooleanProperty b && s.getValue(b);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || WATCHED.isEmpty() || e.getServer().getTickCount() % 10 != 0) return;
        if (com.groid.cinematics.openhand.OpenHand.helvarGone(e.getServer())) {                                                                       // his Sanctum lines end with him
            WATCHED.clear();
            return;
        }
        for (var it : new ArrayList<>(WATCHED.entrySet())) {
            Watch w = it.getValue();
            ServerLevel level = e.getServer().getLevel(w.dim);
            if (level == null || !level.isLoaded(w.pos)) { WATCHED.remove(it.getKey()); continue; }
            BlockState s = level.getBlockState(w.pos);
            if (!CANDLE.equals(ForgeRegistries.BLOCKS.getKey(s.getBlock()))) { WATCHED.remove(it.getKey()); continue; }
            boolean lit = flag(s, "lit"), done = flag(s, "completed"), broken = flag(s, "broken");
            long now = level.getGameTime();
            ServerPlayer who = e.getServer().getPlayerList().getPlayer(w.by);
            if (who != null && (who.level() != level || who.distanceToSqr(w.pos.getX(), w.pos.getY(), w.pos.getZ()) > 48 * 48)) who = null;

            if (!w.lit && lit) {
                if (level.random.nextInt(SPEAK_ONE_IN) == 0) HelvarVoice.speak(level, w.pos, who, HelvarVoice.Kind.START);
                w.nextMid = now + 20 * (25 + level.random.nextInt(20));
            } else if (!w.completed && done) {
                if (who != null) who.getPersistentData().putInt(HelvarVoice.WINS, who.getPersistentData().getInt(HelvarVoice.WINS) + 1);
                if (level.random.nextInt(SPEAK_ONE_IN) == 0) HelvarVoice.speak(level, w.pos, who, HelvarVoice.Kind.WIN);
            } else if (w.lit && !lit && !w.completed && !done || !w.broken && broken) {
                if (who != null) who.getPersistentData().putInt(HelvarVoice.FAILS, who.getPersistentData().getInt(HelvarVoice.FAILS) + 1);
                if (level.random.nextInt(SPEAK_ONE_IN) == 0) HelvarVoice.speak(level, w.pos, who, HelvarVoice.Kind.FAIL);
            } else if (lit && !done && now >= w.nextMid) {
                HelvarVoice.speak(level, w.pos, who, HelvarVoice.Kind.MID);
                w.nextMid = now + 20 * (30 + level.random.nextInt(30));
            }
            w.lit = lit;
            w.completed = done;
            w.broken = broken;
            if (lit || done) w.idleSince = now;
            else if (now - w.idleSince > 20 * 120) WATCHED.remove(it.getKey());
        }
    }
}
