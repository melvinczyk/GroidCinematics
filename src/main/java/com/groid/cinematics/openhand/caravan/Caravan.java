package com.groid.cinematics.openhand.caravan;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.helvar.RogueSummon;
import com.groid.cinematics.openhand.HandCast;
import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.OpenHand;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * <b>Caravans</b> (docs/AGE_OF_THE_OPEN_HAND.md §4): once Helvar is gone, the cult moves its people and its prisoners across the world. At dawn a portal opens
 * 60-80 blocks from a player; a Preacher steps out tolling the cult's bell, with Believers, Gilded Golem and Gehinnom Guard escorts, and chained prisoners
 * (villagers, piglins). They walk a road that passes the player to a second portal and are gone through it.
 * <ul>
 * <li><b>Break it</b>: kill the Preacher. The escorts turn on whoever is near, the prisoners are freed (plain villagers and piglins again), 400 XP to those near.</li>
 * <li>Left alone, it leaves through the far portal, prisoners and all.</li>
 * </ul>
 * The bodies are the Cult of Azazel's own (only with that mod installed). Members walk with their own movement and clips (navigation, never moved by hand); the
 * portals are geometry (a column of light on a sigil), never particles. Saved as {@code groid_caravans}.
 */
public final class Caravan {
    public static final String TAG = "GroidCaravan";
    private static final String NAME = "groid_caravans";
    private static final String PREACHER = "netherman:believer_villager";
    private static final String[] WALKERS = {"netherman:believer", "netherman:believer", "netherman:believer"};
    private static final String[] ESCORTS = {"netherman:gilded_golem", "netherman:guardian", "netherman:guardian"};
    private static final String[] PRISONERS = {"netherman:villager_prisoner", "netherman:villager_prisoner", "netherman:piglin_prisoner"};
    private static final int ARRIVE = 4 * 20, MAX_TICKS = 12 * 60 * 20;

    private Caravan() {}

    enum Phase { ARRIVING, MARCHING, BROKEN, GONE }

    static final class Train {
        UUID id = UUID.randomUUID();
        Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
        Phase phase = Phase.ARRIVING;
        int age, spawned;
        UUID preacher;
        final List<UUID> members = new ArrayList<>(), prisoners = new ArrayList<>();

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putUUID("id", id);
            t.putDouble("fx", from.x); t.putDouble("fy", from.y); t.putDouble("fz", from.z);
            t.putDouble("tx", to.x); t.putDouble("ty", to.y); t.putDouble("tz", to.z);
            t.putInt("phase", phase.ordinal());
            t.putInt("age", age);
            t.putInt("spawned", spawned);
            if (preacher != null) t.putUUID("preacher", preacher);
            t.put("members", uuids(members));
            t.put("prisoners", uuids(prisoners));
            return t;
        }

        static Train load(CompoundTag t) {
            Train c = new Train();
            c.id = t.getUUID("id");
            c.from = new Vec3(t.getDouble("fx"), t.getDouble("fy"), t.getDouble("fz"));
            c.to = new Vec3(t.getDouble("tx"), t.getDouble("ty"), t.getDouble("tz"));
            c.phase = Phase.values()[Math.min(Phase.values().length - 1, t.getInt("phase"))];
            c.age = t.getInt("age");
            c.spawned = t.getInt("spawned");
            if (t.hasUUID("preacher")) c.preacher = t.getUUID("preacher");
            for (Tag u : t.getList("members", Tag.TAG_INT_ARRAY)) c.members.add(NbtUtils.loadUUID(u));
            for (Tag u : t.getList("prisoners", Tag.TAG_INT_ARRAY)) c.prisoners.add(NbtUtils.loadUUID(u));
            return c;
        }
    }

    private static ListTag uuids(List<UUID> l) {
        ListTag out = new ListTag();
        for (UUID u : l) out.add(NbtUtils.createUUID(u));
        return out;
    }

    public static final class Data extends SavedData {
        final List<Train> trains = new ArrayList<>();
        long lastRollDay = -1;

        static Data load(CompoundTag t) {
            Data d = new Data();
            for (Tag c : t.getList("trains", Tag.TAG_COMPOUND)) d.trains.add(Train.load((CompoundTag) c));
            d.lastRollDay = t.getLong("lastRollDay");
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            ListTag l = new ListTag();
            for (Train c : trains) l.add(c.save());
            t.put("trains", l);
            t.putLong("lastRollDay", lastRollDay);
            return t;
        }
    }

    static Data data(ServerLevel ow) {
        return ow.getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
    }

    public static boolean enabled() {
        return CineConfig.CARAVANS.get() && ModList.get().isLoaded("netherman");
    }

    // ------------------------------------------------------------------ the day's roll and the clock

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        MinecraftServer server = e.getServer();
        ServerLevel ow = server.overworld();
        Data d = data(ow);
        if (server.getTickCount() % 20 == 0 && enabled() && OpenHand.helvarGone(server) && ow.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL) {
            long dayTime = ow.getDayTime(), day = dayTime / 24000L;
            if (dayTime % 24000L < 600 && d.lastRollDay != day) {
                d.lastRollDay = day;
                d.setDirty();
                if (d.trains.isEmpty() && ow.random.nextDouble() < CineConfig.CARAVAN_CHANCE.get()) startNearPlayer(ow);
            }
        }
        if (d.trains.isEmpty()) return;
        for (Train c : new ArrayList<>(d.trains)) {
            step(ow, c);
            if (c.phase == Phase.GONE) {
                d.trains.remove(c);
                GroidCinematics.LOG.info("[cine] a caravan is gone");
            }
        }
        if (server.getTickCount() % 100 == 0) d.setDirty();
    }

    /** A road past a random player: from one portal 60-80 blocks off to another across from it. False if no open ground was found. */
    public static boolean startNearPlayer(ServerLevel ow) {
        List<ServerPlayer> ps = new ArrayList<>(ow.players());
        ps.removeIf(p -> p.isCreative() || p.isSpectator());
        if (ps.isEmpty()) return false;
        ServerPlayer p = ps.get(ow.random.nextInt(ps.size()));
        for (int tries = 0; tries < 16; tries++) {
            double a = ow.random.nextDouble() * Math.PI * 2, r = 60 + ow.random.nextDouble() * 20, off = (ow.random.nextDouble() - 0.5) * 30;
            Vec3 side = new Vec3(-Math.sin(a), 0, Math.cos(a)).scale(off);
            Vec3 from = ground(ow, p.position().add(Math.cos(a) * r, 0, Math.sin(a) * r).add(side));
            Vec3 to = ground(ow, p.position().subtract(Math.cos(a) * r, 0, Math.sin(a) * r).add(side));
            if (from == null || to == null || !RogueSummon.wild(ow, p, BlockPos.containing(from)) || !RogueSummon.wild(ow, p, BlockPos.containing(to))) continue;
            start(ow, from, to);
            return true;
        }
        return false;
    }

    public static void start(ServerLevel ow, Vec3 from, Vec3 to) {
        Train c = new Train();
        c.from = from;
        c.to = to;
        data(ow).trains.add(c);
        data(ow).setDirty();
        ow.playSound(null, BlockPos.containing(from), SoundEvents.PORTAL_TRIGGER, SoundSource.HOSTILE, 3F, 0.6F);
        GroidCinematics.LOG.info("[cine] a caravan opens its portal at {} for {}", BlockPos.containing(from), BlockPos.containing(to));
    }

    private static Vec3 ground(ServerLevel ow, Vec3 at) {
        int x = (int) Math.floor(at.x), z = (int) Math.floor(at.z);
        if (!ow.hasChunk(x >> 4, z >> 4)) return null;
        BlockPos top = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
        if (!ow.getFluidState(top.below()).isEmpty()) return null;
        return Vec3.atBottomCenterOf(top);
    }

    private static void portal(ServerLevel ow, Vec3 at) {
        HandCast.sendNear(ow, HandCast.SIGIL, at.add(0, 0.05, 0), at, 2.4, 24);
        HandCast.sendNear(ow, HandCast.PILLAR, at, at, 1.6, 24);
    }

    // ------------------------------------------------------------------ a caravan's tick

    private static void step(ServerLevel ow, Train c) {
        c.age++;
        if (c.age > MAX_TICKS) {
            leave(ow, c);
            return;
        }
        if (c.phase == Phase.ARRIVING || c.phase == Phase.MARCHING) {
            if (c.age % 20 == 0) {
                portal(ow, c.from);
                portal(ow, c.to);
            }
        }
        switch (c.phase) {
            case ARRIVING -> {
                // out of the portal one by one: the Preacher first, prisoners in the middle, escorts last
                int every = ARRIVE / 10;
                if (c.age % every == 0) {
                    int i = c.spawned++;
                    if (i == 0) c.preacher = member(ow, c, PREACHER, true);
                    else if (i <= WALKERS.length) member(ow, c, WALKERS[i - 1], false);
                    else if (i <= WALKERS.length + PRISONERS.length) {
                        UUID u = member(ow, c, PRISONERS[i - 1 - WALKERS.length], false);
                        if (u != null) c.prisoners.add(u);
                    } else if (i <= WALKERS.length + PRISONERS.length + ESCORTS.length) member(ow, c, ESCORTS[i - 1 - WALKERS.length - PRISONERS.length], false);
                    else c.phase = Phase.MARCHING;
                }
            }
            case MARCHING -> march(ow, c);
            case BROKEN -> {
                if (c.age % 200 == 0 && alive(ow, c).isEmpty()) c.phase = Phase.GONE;
            }
            default -> {}
        }
    }

    private static UUID member(ServerLevel ow, Train c, String id, boolean leader) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(id));
        if (type == null) return null;
        Entity e = type.create(ow);
        if (!(e instanceof Mob m)) return null;
        Vec3 at = c.from.add((ow.random.nextDouble() - 0.5) * 2, 0, (ow.random.nextDouble() - 0.5) * 2);
        m.moveTo(at.x, at.y, at.z, ow.random.nextFloat() * 360, 0);
        m.finalizeSpawn(ow, ow.getCurrentDifficultyAt(BlockPos.containing(at)), MobSpawnType.EVENT, null, null);
        m.setPersistenceRequired();
        m.getPersistentData().putUUID(TAG, c.id);
        m.getPersistentData().putBoolean(OccultMob.TAG, true);
        ow.addFreshEntity(m);
        c.members.add(m.getUUID());
        HandCast.sendNear(ow, HandCast.SIGIL, at, at, 1.2, 14);
        return m.getUUID();
    }

    /** The march: everyone walks toward the far portal in a loose file behind the Preacher; the bell tolls; whoever reaches the portal is gone through it. */
    private static void march(ServerLevel ow, Train c) {
        Vec3 dir = c.to.subtract(c.from).multiply(1, 0, 1).normalize();
        Mob preacher = c.preacher == null ? null : ow.getEntity(c.preacher) instanceof Mob m ? m : null;
        if (preacher == null || !preacher.isAlive()) {
            if (preacher == null && c.age % 40 == 0) leave(ow, c);              // unloaded or lost: the road is over
            return;
        }
        if (c.age % 60 == 0) HandFx.bell(ow, preacher.blockPosition(), 2.2F, 0.55F);
        if (c.age % 20 != 0) return;
        Vec3 lead = preacher.position();
        int i = 0;
        for (UUID u : new ArrayList<>(c.members)) {
            if (!(ow.getEntity(u) instanceof Mob m) || !m.isAlive()) continue;
            if (m.position().distanceToSqr(c.to) < 4.5 * 4.5) {               // through the far portal
                HandCast.sendNear(ow, HandCast.SIGIL, m.position(), m.position(), 1.2, 14);
                m.discard();
                continue;
            }
            if (m.getTarget() != null && !c.prisoners.contains(u)) continue;    // an escort that has found someone to fight fights
            Vec3 want = m == preacher ? c.to : lead.subtract(dir.scale(2.5 + 2.0 * (i % 4))).add(dir.yRot((float) Math.PI / 2).scale(((i % 3) - 1) * 1.6));
            m.getNavigation().moveTo(want.x, want.y, want.z, 1.0);
            i++;
        }
        if (alive(ow, c).isEmpty()) c.phase = Phase.GONE;
    }

    private static List<Mob> alive(ServerLevel ow, Train c) {
        List<Mob> out = new ArrayList<>();
        for (UUID u : c.members) if (ow.getEntity(u) instanceof Mob m && m.isAlive()) out.add(m);
        return out;
    }

    private static void leave(ServerLevel ow, Train c) {
        for (Mob m : alive(ow, c)) m.discard();
        c.phase = Phase.GONE;
    }

    // ------------------------------------------------------------------ the Preacher falls: the caravan is broken

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel sl) || !e.getEntity().getPersistentData().hasUUID(TAG)) return;
        Data d = data(sl.getServer().overworld());
        UUID id = e.getEntity().getPersistentData().getUUID(TAG);
        for (Train c : d.trains) {
            if (!c.id.equals(id) || !e.getEntity().getUUID().equals(c.preacher) || c.phase == Phase.BROKEN) continue;
            c.phase = Phase.BROKEN;
            d.setDirty();
            HandFx.bell(sl, e.getEntity().blockPosition(), 4F, 0.35F);
            for (UUID u : c.prisoners) free(sl, u);
            for (ServerPlayer p : sl.players()) if (p.distanceToSqr(e.getEntity()) < 64 * 64) p.giveExperiencePoints(400);
            GroidCinematics.LOG.info("[cine] a caravan is broken at {}", e.getEntity().blockPosition());
        }
    }

    /** A prisoner set free: the chained body is gone and a plain villager or piglin stands there. */
    private static void free(ServerLevel ow, UUID u) {
        if (!(ow.getEntity(u) instanceof Mob m) || !m.isAlive()) return;
        boolean piglin = m.getType().getDescriptionId().contains("piglin");
        Entity freed = (piglin ? EntityType.PIGLIN : EntityType.VILLAGER).create(ow);
        if (freed == null) return;
        freed.moveTo(m.getX(), m.getY(), m.getZ(), m.getYRot(), 0);
        if (freed instanceof net.minecraft.world.entity.monster.piglin.Piglin pg) pg.setImmuneToZombification(true);
        ow.addFreshEntity(freed);
        HandCast.sendNear(ow, HandCast.SIGIL, m.position(), m.position(), 1.0, 12);
        ow.playSound(null, m.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.NEUTRAL, 1.5F, 0.8F);
        m.discard();
    }

    /** Where the caravans' Preachers are now (for the dawn bells). */
    public static List<Vec3> preachers(MinecraftServer server) {
        List<Vec3> out = new ArrayList<>();
        for (Train c : data(server.overworld()).trains)
            if (c.preacher != null && server.overworld().getEntity(c.preacher) instanceof Mob m && m.isAlive()) out.add(m.position());
        return out;
    }

    // ------------------------------------------------------------------ for the commands

    public static List<String> status(MinecraftServer server) {
        List<String> out = new ArrayList<>();
        for (Train c : data(server.overworld()).trains)
            out.add(c.phase + " from " + BlockPos.containing(c.from).toShortString() + " to " + BlockPos.containing(c.to).toShortString() + ", " + alive(server.overworld(), c).size() + " walking");
        if (out.isEmpty()) out.add("no caravan");
        return out;
    }

    public static int clear(MinecraftServer server) {
        Data d = data(server.overworld());
        int n = d.trains.size();
        for (Train c : d.trains) leave(server.overworld(), c);
        d.trains.clear();
        d.setDirty();
        return n;
    }
}
