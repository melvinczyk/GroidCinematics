package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.lore.helvar.HelvarVoice;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Helvar's host: his army, coming for one player. It is sighted first, a war-horn and a column on the horizon; it knows where that player is
 * and marches straight to them. Its Standard-Bearer decides everything: kill him and the host breaks (its souls puff away and he pays out);
 * leave him alive, or run, and he plants the Standard where it stands, and that land is Helvar's until the Standard falls (see {@link Camps}).
 */
public final class HostDirector {
    private static final int WARNING = 20 * 40, HOST_DIST = 108, CAPTURE_AFTER = 20 * 60 * 4, FLEE_CAPTURE = 20 * 150, COOLDOWN = 20 * 60 * 60;
    private static final ResourceLocation WITHERING_HEIGHTS = new ResourceLocation("minecraft", "nether/summon_wither");

    public static final class Host {
        final UUID id = UUID.randomUUID();
        final UUID player;
        final List<UUID> units = new ArrayList<>();
        UUID standard;
        long spawnAt = -1, engagedAt = -1, farSince = -1, brokenAt = -1;
        boolean spawned, engaged, ended;
        int total;
        ServerBossEvent bar;

        Host(UUID player) {
            this.player = player;
        }
    }

    private static final List<Host> HOSTS = new ArrayList<>();

    private HostDirector() {}

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 20 != 0 || !CineConfig.ENABLED.get()) return;
        var server = e.getServer();
        ServerLevel overworld = server.overworld();
        for (ServerLevel l : server.getAllLevels()) if (l.dimension() == Level.OVERWORLD) Camps.tick(l);
        if (CineConfig.HOST_CHANCE.get() > 0) {
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (!(p.level() instanceof ServerLevel level) || level != overworld || !eligible(level, p)) continue;
                if (level.getGameTime() < p.getPersistentData().getLong("GroidHostNext") || level.random.nextDouble() >= CineConfig.HOST_CHANCE.get() || active(p) != null) continue;
                begin(level, p);
            }
        }
        for (Host h : new ArrayList<>(HOSTS)) update(server, h);
        HOSTS.removeIf(h -> h.ended);
    }

    private static boolean eligible(ServerLevel level, ServerPlayer p) {
        if (p.isSpectator() || p.gameMode.getGameModeForPlayer() == GameType.CREATIVE || level.getDifficulty() == Difficulty.PEACEFUL) return false;
        if (!level.canSeeSky(p.blockPosition()) || Camps.near(level, p.blockPosition(), 140)) return false;
        var adv = level.getServer().getAdvancements().getAdvancement(WITHERING_HEIGHTS);          // the Wither has been summoned: he is paying attention
        return adv == null || p.getAdvancements().getOrStartProgress(adv).isDone();
    }

    public static Host active(ServerPlayer p) {
        for (Host h : HOSTS) if (!h.ended && h.player.equals(p.getUUID())) return h;
        return null;
    }

    /** The horn: heard from the far side, and the warning on screen. Forty seconds later the host is on the horizon. */
    public static Host begin(ServerLevel level, ServerPlayer p) {
        Host h = new Host(p.getUUID());
        h.spawnAt = level.getGameTime() + WARNING;
        HOSTS.add(h);
        p.getPersistentData().putLong("GroidHostNext", level.getGameTime() + COOLDOWN);
        double a = level.random.nextDouble() * Math.PI * 2;
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(SoundEvents.RAID_HORN, SoundSource.HOSTILE,
                p.getX() + Math.cos(a) * 90, p.getY(), p.getZ() + Math.sin(a) * 90, 9F, 0.6F, level.random.nextLong()));
        p.displayClientMessage(Component.literal("Drums on the horizon. They know where you stand.").withStyle(net.minecraft.ChatFormatting.DARK_AQUA, net.minecraft.ChatFormatting.ITALIC), true);
        return h;
    }

    /** Spawns the host at once, in front of {@code p} (the test command): {@code dist} blocks off. */
    public static Host spawnNow(ServerLevel level, ServerPlayer p, double dist, double yawDeg) {
        Host h = new Host(p.getUUID());
        HOSTS.add(h);
        spawn(level, p, h, yawDeg, dist);
        return h;
    }

    private static BlockPos ground(ServerLevel level, double x, double z) {
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(x, 0, z));
    }

    private static void spawn(ServerLevel level, ServerPlayer p, Host h, double yawDeg, double dist) {
        BlockPos centre = null;
        for (int tries = 0; tries < 24 && centre == null; tries++) {
            double a = Double.isNaN(yawDeg) ? level.random.nextDouble() * Math.PI * 2 : Math.toRadians(yawDeg) + (tries == 0 ? 0 : (level.random.nextDouble() - 0.5) * 1.2);
            double d = dist + (tries > 0 ? level.random.nextInt(10) : 0);
            double x = p.getX() + Math.cos(a) * d, z = p.getZ() + Math.sin(a) * d;
            if (!level.hasChunkAt(BlockPos.containing(x, 64, z))) continue;
            BlockPos g = ground(level, x, z);
            if (level.getBlockState(g.below()).getFluidState().isEmpty() && level.canSeeSky(g)) centre = g;
        }
        if (centre == null) { h.ended = true; return; }
        int extra = (int) level.players().stream().filter(o -> o != p && o.distanceTo(p) < 80).count();
        // a column, abreast, bearers on its flanks and the Standard-Bearer in the middle of the front rank
        List<String> order = new ArrayList<>(List.of("standard", "bearer", "bearer", "beast", "clerk", "cav", "cav", "cav"));
        for (int i = 0; i < 6 + extra * 2; i++) order.add("knight");
        for (int i = 0; i < 4; i++) order.add("archer");
        Vec3 face = new Vec3(p.getX() - centre.getX(), 0, p.getZ() - centre.getZ()).normalize();
        Vec3 side = new Vec3(-face.z, 0, face.x);
        int row = 0, per = 6;
        for (int i = 0; i < order.size(); i++) {
            int col = i % per - per / 2;
            double back = (i / per) * 3.5, off = col * 3.2 + (level.random.nextDouble() - 0.5) * 1.2;
            BlockPos at = ground(level, centre.getX() + side.x * off - face.x * back, centre.getZ() + side.z * off - face.z * back);
            if (!level.hasChunkAt(at)) continue;
            Mob m = null;
            switch (order.get(i)) {
                case "standard" -> m = Units.standardBearer(level, at, h.id);
                case "bearer" -> m = Units.bearer(level, at, h.id);
                case "beast" -> m = Units.beast(level, at, h.id);
                case "clerk" -> m = Units.clerk(level, at, h.id);
                case "knight" -> m = Units.knight(level, at, h.id);
                case "archer" -> m = Units.soulSkeleton(level, at, h.id);
                case "cav" -> {
                    var horse = Units.cavalier(level, at, h.id);
                    if (horse != null) {
                        h.units.add(horse.getUUID());
                        if (horse.getFirstPassenger() != null) h.units.add(horse.getFirstPassenger().getUUID());
                        h.total += 2;
                    }
                }
                default -> {}
            }
            if (m != null) {
                level.addFreshEntity(m);
                h.units.add(m.getUUID());
                h.total++;
                if (order.get(i).equals("standard")) h.standard = m.getUUID();
            }
        }
        h.spawned = true;
        h.bar = new ServerBossEvent(Component.literal("Helvar's Host").withStyle(net.minecraft.ChatFormatting.AQUA), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);
        h.bar.setDarkenScreen(false);
        level.playSound(null, centre, SoundEvents.RAID_HORN.get(), SoundSource.HOSTILE, 10F, 0.55F);
    }

    private static void update(net.minecraft.server.MinecraftServer server, Host h) {
        ServerLevel level = server.overworld();
        ServerPlayer p = server.getPlayerList().getPlayer(h.player);
        long now = level.getGameTime();
        if (!h.spawned) {
            if (p == null || h.spawnAt < 0) { h.ended = true; return; }
            if (now >= h.spawnAt) spawn(level, p, h, Double.NaN, HOST_DIST);
            return;
        }
        List<Mob> alive = new ArrayList<>();
        for (UUID id : new ArrayList<>(h.units)) {
            Entity en = level.getEntity(id);
            if (en instanceof Mob m && m.isAlive()) alive.add(m);
        }
        Mob standard = h.standard == null ? null : level.getEntity(h.standard) instanceof Mob s && s.isAlive() ? s : null;
        if (h.bar != null) {
            h.bar.setProgress(Math.max(0F, Math.min(1F, alive.size() / (float) Math.max(1, h.total))));
            for (ServerPlayer o : level.players()) {
                boolean near = alive.stream().anyMatch(m -> m.distanceToSqr(o) < 130 * 130);
                if (near) h.bar.addPlayer(o); else h.bar.removePlayer(o);
            }
        }
        if (h.brokenAt >= 0) {                       // the Standard-Bearer fell: the rest go, soul by soul
            for (Mob m : alive) if (level.random.nextFloat() < 0.35F) puff(level, m);
            if (alive.isEmpty() || now - h.brokenAt > 20 * 20) { alive.forEach(m -> puff(level, m)); finish(h); }
            return;
        }
        if (alive.isEmpty() || p == null) {
            if (p == null) alive.forEach(m -> puff(level, m));          // the one they came for has gone: so do they
            finish(h);
            return;
        }
        if (standard == null && h.standard != null) {   // fell: see broke()
            h.brokenAt = now;
            return;
        }
        double nearest = alive.stream().mapToDouble(m -> m.distanceTo(p)).min().orElse(999);
        if (!h.engaged && nearest < 46) { h.engaged = true; h.engagedAt = now; }
        // the march: straight at them, in waypoints (a path will not run a hundred blocks at a time)
        for (Mob m : alive) {
            if (m.isPassenger() || m.getPersistentData().getBoolean("GroidStandard")) continue;
            double d = m.distanceTo(p);
            boolean cav = "cav".equals(m.getPersistentData().getString(Units.KIND));
            if (d < 52 || h.engaged) {
                if (m.getTarget() == null || !m.getTarget().isAlive()) m.setTarget(p);
                continue;
            }
            Vec3 dir = new Vec3(p.getX() - m.getX(), 0, p.getZ() - m.getZ()).normalize().scale(14);
            BlockPos w = ground(level, m.getX() + dir.x, m.getZ() + dir.z);
            m.getNavigation().moveTo(w.getX() + 0.5, w.getY(), w.getZ() + 0.5, cav ? 0.75 : 0.5);
        }
        // the Standard-Bearer plants the banner where he stands: if they have been fighting four minutes and he lives, or they have run
        double standardDist = standard == null ? 0 : standard.distanceTo(p);
        if (standardDist > 170) { if (h.farSince < 0) h.farSince = now; } else h.farSince = -1;
        boolean held = h.engaged && now - h.engagedAt >= CAPTURE_AFTER;
        boolean fled = h.farSince >= 0 && now - h.farSince >= FLEE_CAPTURE;
        if (standard != null && (held || fled) && !standard.isPassenger()) {
            Camps.plant(level, standard);
            for (Mob m : alive) if (m != standard) m.getPersistentData().putString("GroidCamp", standard.getUUID().toString());
            finish(h);
        }
    }

    private static void finish(Host h) {
        h.ended = true;
        if (h.bar != null) h.bar.removeAllPlayers();
    }

    private static void puff(ServerLevel level, Mob m) {
        level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + m.getBbHeight() * 0.6, m.getZ(), 16, 0.3, 0.5, 0.3, 0.08);
        level.playSound(null, m.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.0F, 0.8F);
        if (m.getFirstPassenger() != null) m.getFirstPassenger().discard();
        m.discard();
    }

    /** The Standard-Bearer of a host still on the march has fallen: the host breaks. */
    public static void broke(ServerLevel level, UUID hostId) {
        for (Host h : HOSTS) if (h.id.equals(hostId) && h.brokenAt < 0) h.brokenAt = level.getGameTime();
    }

    public static boolean isHost(String id) {
        return HOSTS.stream().anyMatch(h -> h.id.toString().equals(id));
    }
}
