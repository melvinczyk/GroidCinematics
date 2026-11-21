package com.groid.cinematics.added.saintsdragons;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.added.antarchy.entity.portal.DimensionalTearEntity;
import com.groid.cinematics.openhand.OpenHand;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * GROID: the null cracks (docs/proposals/BEAST_ECOLOGY.md, section 1). Small and uncommon on purpose: after the True Azazel has fallen, now and then a
 * crack opens in the sky some way off from a player who is outdoors, 3 to 6 null mobs drop or fly out of it one by one, and it closes. That is the whole
 * event: no waves, no boss, no progress, no text. The crack is Antarchy's dimensional tear as a visual only (it opens, idles and collapses with its own
 * sounds and nothing passes through it). Overworld and End only: the Nether has no sky.
 */
public final class NullCracks {
    private static final int CHECK_TICKS = 1200;        // once a minute per player
    private static final int FIRST_RELEASE = 30;        // the tear's opening clip is 20 ticks
    private static final int RELEASE_GAP = 14;
    private static final int LIFE = 200;                // 10 s: the last of six is out at tick 100, then it hangs open a moment and closes

    private static final Map<UUID, Long> LAST = new HashMap<>();
    private static final List<Crack> LIVE = new ArrayList<>();

    private record Crack(ServerLevel level, Vec3 at, int count, long start, int[] released) {}

    private NullCracks() {}

    static void init() {
        MinecraftForge.EVENT_BUS.addListener(NullCracks::tick);
    }

    private static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        MinecraftServer server = e.getServer();
        long now = server.getTickCount();
        release(now);
        if (now % CHECK_TICKS != 0 || !CineConfig.NULL_CRACKS.get() || !OpenHand.azazelDead(server)) return;
        long cooldown = CineConfig.NULL_CRACK_COOLDOWN.get() * 1200L;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (p.isSpectator() || p.isCreative()) continue;
            Long last = LAST.get(p.getUUID());
            if (last != null && now - last < cooldown) continue;
            if (p.getRandom().nextDouble() >= CineConfig.NULL_CRACK_CHANCE.get()) continue;
            if (open(p, now)) LAST.put(p.getUUID(), now);
        }
    }

    /** Opens a crack in the sky 20-36 blocks from the player, facing them. False when there is no open sky nearby (indoors, underground, the Nether). */
    public static boolean open(ServerPlayer p, long now) {
        ServerLevel level = p.serverLevel();
        boolean end = level.dimension() == Level.END;
        if (level.dimension() != Level.OVERWORLD && !end) return false;
        if (!end && !level.canSeeSky(p.blockPosition().above())) return false;
        RandomSource r = p.getRandom();
        for (int attempt = 0; attempt < 8; attempt++) {
            double a = r.nextDouble() * Math.PI * 2, d = 20 + r.nextDouble() * 16;
            int x = Mth.floor(p.getX() + Math.cos(a) * d), z = Mth.floor(p.getZ() + Math.sin(a) * d);
            int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (ground <= level.getMinBuildHeight() + 1) ground = Mth.floor(p.getY());     // over the End's void: hang it at the player's height
            int y = Math.max(ground, Mth.floor(p.getY())) + 12 + r.nextInt(5);
            if (y + 4 >= level.getMaxBuildHeight()) continue;
            if (!clear(level, x, y, z)) continue;
            Vec3 at = new Vec3(x + 0.5, y, z + 0.5);
            float yaw = (float) (Mth.atan2(p.getZ() - at.z, p.getX() - at.x) * Mth.RAD_TO_DEG) - 90F;
            level.addFreshEntity(DimensionalTearEntity.createGauntletVisual(level, at, yaw, LIFE));
            LIVE.add(new Crack(level, at, 3 + r.nextInt(4), now, new int[1]));
            return true;
        }
        return false;
    }

    private static boolean clear(ServerLevel level, int x, int y, int z) {
        for (int dx = -1; dx <= 1; dx++)
            for (int dy = -1; dy <= 4; dy++)
                for (int dz = -1; dz <= 1; dz++)
                    if (!level.getBlockState(new BlockPos(x + dx, y + dy, z + dz)).isAir()) return false;
        return true;
    }

    private static void release(long now) {
        for (Iterator<Crack> it = LIVE.iterator(); it.hasNext(); ) {
            Crack c = it.next();
            long age = now - c.start();
            if (age < 0 || age > LIFE) { it.remove(); continue; }
            int n = c.released()[0];
            if (n < c.count() && age >= FIRST_RELEASE + (long) n * RELEASE_GAP) {
                c.released()[0]++;
                emerge(c.level(), c.at());
                if (c.released()[0] >= c.count()) it.remove();
            }
        }
    }

    private static void emerge(ServerLevel level, Vec3 at) {
        RandomSource r = level.random;
        int roll = r.nextInt(100);
        EntityType<? extends Mob> type = roll < 40 ? SaintsDragonsBoot.WINGED.get() : roll < 75 ? SaintsDragonsBoot.LATCHER.get() : SaintsDragonsBoot.WHETTLED.get();
        Mob m = type.create(level);
        if (m == null) return;
        m.moveTo(at.x + r.nextGaussian() * .4, at.y + 1, at.z + r.nextGaussian() * .4, r.nextFloat() * 360F, 0F);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.EVENT, null, null);
        if (type != SaintsDragonsBoot.WINGED.get()) m.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 120, 0, false, false));
        m.setDeltaMovement(r.nextGaussian() * .15, -.1, r.nextGaussian() * .15);
        level.addFreshEntity(m);
    }
}
