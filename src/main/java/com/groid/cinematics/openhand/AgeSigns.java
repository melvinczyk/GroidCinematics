package com.groid.cinematics.openhand;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.openhand.calling.Calling;
import com.groid.cinematics.openhand.caravan.Caravan;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Small signs of the Age of the Open Hand, once Helvar is gone (docs/AGE_OF_THE_OPEN_HAND.md §4):
 * <ul>
 * <li><b>Dawn bells</b>: at each dawn three slow tolls reach every Overworld player, faint far off and loud near an altar or a caravan's Preacher.</li>
 * <li><b>Lone Pilgrims</b>: now and then a single Believer (the Cult of Azazel's) sets out 30-40 blocks from a player and walks to the nearest altar within 400
 *     blocks; on arriving it kneels into the congregation's ground and is gone. Following one is a way to find an altar.</li>
 * </ul>
 */
public final class AgeSigns {
    public static final String PILGRIM = "GroidPilgrim";
    private static final String BELIEVER = "netherman:believer";
    private static long lastBellDay = -1;
    private static final List<UUID> pilgrims = new ArrayList<>();

    private AgeSigns() {}

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        MinecraftServer server = e.getServer();
        ServerLevel ow = server.overworld();
        if (!OpenHand.helvarGone(server)) return;
        long dayTime = ow.getDayTime(), day = dayTime / 24000L, t = dayTime % 24000L;
        // the bells: three tolls, 3 s apart, in the first moments of the morning
        if (CineConfig.DAWN_BELLS.get() && day != lastBellDay && t >= 20 && t < 20 + 3 * 60 && (t - 20) % 60 == 0) {
            if (t - 20 == 120) lastBellDay = day;
            toll(server, ow);
        }
        if (server.getTickCount() % 20 == 0) pilgrims(server, ow);
    }

    private static void toll(MinecraftServer server, ServerLevel ow) {
        com.groid.cinematics.GroidCinematics.LOG.info("[cine] the cult's bells toll at dawn");
        List<Vec3> sources = new ArrayList<>();
        for (BlockPos p : Calling.altars(server)) sources.add(Vec3.atCenterOf(p));
        sources.addAll(Caravan.preachers(server));
        for (ServerPlayer p : ow.players()) {
            double near = Double.MAX_VALUE;
            for (Vec3 s : sources) near = Math.min(near, s.distanceTo(p.position()));
            float vol = near < 160 ? 1.2F : 0.35F;
            p.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.AMBIENT, vol, 0.5F);
            p.playNotifySound(SoundEvents.BELL_RESONATE, SoundSource.AMBIENT, vol * 0.6F, 0.45F);
        }
    }

    // ------------------------------------------------------------------ pilgrims

    private static void pilgrims(MinecraftServer server, ServerLevel ow) {
        List<BlockPos> altars = Calling.altars(server);
        pilgrims.removeIf(u -> !(ow.getEntity(u) instanceof Mob m) || !m.isAlive());
        for (UUID u : new ArrayList<>(pilgrims)) {                           // walking on: to the altar, and into it
            Mob m = (Mob) ow.getEntity(u);
            BlockPos goal = nearest(altars, m.blockPosition());
            if (goal == null || m.blockPosition().distSqr(goal) < 7 * 7) {
                if (goal != null) HandCast.sendNear(ow, HandCast.SIGIL, m.position(), m.position(), 1.0, 14);
                m.discard();
                continue;
            }
            if (m.getNavigation().isDone() || ow.random.nextInt(5) == 0) m.getNavigation().moveTo(goal.getX() + 0.5, goal.getY(), goal.getZ() + 0.5, 0.8);
        }
        if (!CineConfig.PILGRIMS.get() || !ModList.get().isLoaded("netherman") || altars.isEmpty() || pilgrims.size() >= 2) return;
        if (ow.random.nextDouble() * 60 > CineConfig.PILGRIM_CHANCE.get()) return;            // the chance is per minute; this runs each second
        List<ServerPlayer> ps = new ArrayList<>(ow.players());
        ps.removeIf(p -> p.isCreative() || p.isSpectator());
        if (ps.isEmpty()) return;
        ServerPlayer p = ps.get(ow.random.nextInt(ps.size()));
        BlockPos goal = nearest(altars, p.blockPosition());
        if (goal == null || goal.distSqr(p.blockPosition()) > 400 * 400) return;
        spawnPilgrim(ow, p.position(), goal);
    }

    /** Sets a Pilgrim walking from near {@code near} to the altar at {@code goal}. */
    public static boolean spawnPilgrim(ServerLevel ow, Vec3 near, BlockPos goal) {
        var type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(BELIEVER));
        if (type == null) return false;
        double a = ow.random.nextDouble() * Math.PI * 2, r = 30 + ow.random.nextDouble() * 10;
        int x = (int) (near.x + Math.cos(a) * r), z = (int) (near.z + Math.sin(a) * r);
        if (!ow.hasChunk(x >> 4, z >> 4)) return false;
        BlockPos at = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
        if (!(type.create(ow) instanceof Mob m)) return false;
        m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, ow.random.nextFloat() * 360, 0);
        m.finalizeSpawn(ow, ow.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null, null);
        m.getPersistentData().putBoolean(PILGRIM, true);
        m.getPersistentData().putBoolean(OccultMob.TAG, true);
        ow.addFreshEntity(m);
        m.getNavigation().moveTo(goal.getX() + 0.5, goal.getY(), goal.getZ() + 0.5, 0.8);
        pilgrims.add(m.getUUID());
        return true;
    }

    private static BlockPos nearest(List<BlockPos> l, BlockPos from) {
        BlockPos best = null;
        for (BlockPos p : l) if (best == null || p.distSqr(from) < best.distSqr(from)) best = p;
        return best;
    }
}
