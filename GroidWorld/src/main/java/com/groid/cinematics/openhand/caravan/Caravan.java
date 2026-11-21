package com.groid.cinematics.openhand.caravan;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.helvar.RogueSummon;
import com.groid.cinematics.openhand.HandCast;
import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.HandMobs;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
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
import net.minecraftforge.eventbus.api.EventPriority;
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
 * The bodies are the Cult of Azazel's own (only with that mod installed). The march is one body: the cart rolls at a steady pace, and everyone not fighting
 * walks its place about it in step, on its own legs and clips (its velocity set each tick to the cart's pace plus a gentle pull to its place: no paths, no
 * stopping and starting, no waiting). The portals are geometry (a column of light on a sigil), never particles. Saved as {@code groid_caravans}.
 */
public final class Caravan {
    public static final String TAG = "GroidCaravan";
    private static final String SLOT = "GroidCaravanSlot";
    private static final String NAME = "groid_caravans";
    private static final int MAX_TICKS = 12 * 60 * 20;
    /** Blocks the cart rolls each tick (2.2 a second: a procession's pace). */
    private static final double SPEED = 0.11;

    enum Role { PREACHER, PULLER, WALKER, PRISONER, ESCORT }

    /** One place in the procession: ahead of the cart's centre (negative: behind it) and to its right. */
    private record Slot(String type, Role role, double ahead, double side) {}

    /** Who comes out of the portal, in order. The cart goes first, the Preacher on it; the golems are yoked before it, the prisoners chained behind. */
    private static final List<Slot> ROSTER = List.of(
            new Slot("netherman:believer_villager", Role.PREACHER, 0, 0),
            new Slot("netherman:gilded_golem", Role.PULLER, 5.6, -1.3), new Slot("netherman:gilded_golem", Role.PULLER, 5.6, 1.3),
            new Slot("netherman:guardian", Role.ESCORT, 1.5, -3.8), new Slot("netherman:guardian", Role.ESCORT, 1.5, 3.8),
            new Slot("netherman:believer", Role.WALKER, -2.5, -2.9), new Slot("netherman:believer", Role.WALKER, -2.5, 2.9),
            new Slot("netherman:believer", Role.WALKER, -6.5, -2.9), new Slot("netherman:believer", Role.WALKER, -6.5, 2.9),
            new Slot("netherman:villager_prisoner", Role.PRISONER, -4.2, -0.9), new Slot("netherman:villager_prisoner", Role.PRISONER, -4.2, 0.9),
            new Slot("netherman:piglin_prisoner", Role.PRISONER, -5.6, -0.9), new Slot("netherman:villager_prisoner", Role.PRISONER, -5.6, 0.9),
            new Slot("groidcinematics:seeping", Role.ESCORT, -10.5, 4.2),
            new Slot("groidcinematics:occultore", Role.ESCORT, -12, -1.5), new Slot("groidcinematics:occultore", Role.ESCORT, -12, 1.5),
            new Slot("groidcinematics:weaver", Role.ESCORT, -15, 0),
            new Slot("groidcinematics:gilded_occultore", Role.ESCORT, -18, 0));

    private Caravan() {}

    enum Phase { ARRIVING, MARCHING, BROKEN, GONE }

    static final class Train {
        UUID id = UUID.randomUUID();
        Vec3 from = Vec3.ZERO, to = Vec3.ZERO;
        Phase phase = Phase.ARRIVING;
        int age, spawned, brokeAt;
        UUID preacher, chariot;
        double along;
        final List<UUID> members = new ArrayList<>(), prisoners = new ArrayList<>();

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putUUID("id", id);
            t.putDouble("fx", from.x); t.putDouble("fy", from.y); t.putDouble("fz", from.z);
            t.putDouble("tx", to.x); t.putDouble("ty", to.y); t.putDouble("tz", to.z);
            t.putInt("phase", phase.ordinal());
            t.putInt("age", age);
            t.putInt("spawned", spawned);
            t.putInt("brokeAt", brokeAt);
            if (preacher != null) t.putUUID("preacher", preacher);
            if (chariot != null) t.putUUID("chariot", chariot);
            t.putDouble("along", along);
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
            c.brokeAt = t.getInt("brokeAt");
            if (t.hasUUID("preacher")) c.preacher = t.getUUID("preacher");
            if (t.hasUUID("chariot")) c.chariot = t.getUUID("chariot");
            c.along = t.getDouble("along");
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
            if (!roadOk(ow, from, to)) continue;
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

    private static Vec3 dir(Train c) {
        return c.to.subtract(c.from).multiply(1, 0, 1).normalize();
    }

    private static double length(Train c) {
        return c.to.subtract(c.from).multiply(1, 0, 1).length();
    }

    private static void step(ServerLevel ow, Train c) {
        c.age++;
        if (c.age > MAX_TICKS) {
            leave(ow, c);
            return;
        }
        if ((c.phase == Phase.ARRIVING || c.phase == Phase.MARCHING) && c.age % 20 == 0) {
            portal(ow, c.from);
            portal(ow, c.to);
        }
        switch (c.phase) {
            case ARRIVING -> {
                CaravanChariot cart = chariot(ow, c);
                if (c.chariot == null) cart = launch(ow, c);
                if (cart == null) {
                    if (c.age > 40) leave(ow, c);
                    return;
                }
                roll(ow, c, cart);
                // out of the portal one by one behind the cart, the Preacher first on it
                if (c.age % 8 == 0) {
                    int i = c.spawned++;
                    if (i < ROSTER.size()) spawnMember(ow, c, cart, i);
                    else c.phase = Phase.MARCHING;
                }
                if (c.spawned > 0) follow(ow, c, cart);
            }
            case MARCHING -> march(ow, c);
            case BROKEN -> {
                CaravanChariot cart = chariot(ow, c);
                if (cart != null) {
                    cart.setMoving(false);
                    if (c.age % 40 == 0) HandFx.bell(ow, cart.blockPosition(), 2F, 0.4F);
                }
                if (c.age % 200 == 0 && (alive(ow, c).isEmpty() || c.age > c.brokeAt + 3 * 60 * 20)) {
                    if (cart != null) {
                        HandCast.sendNear(ow, HandCast.IMPACT, cart.position(), cart.position(), 3.0, 24);
                        cart.discard();
                    }
                    c.phase = Phase.GONE;
                }
            }
            default -> {}
        }
    }

    private static CaravanChariot chariot(ServerLevel ow, Train c) {
        return c.chariot != null && ow.getEntity(c.chariot) instanceof CaravanChariot k && k.isAlive() ? k : null;
    }

    /** The cart comes through the portal first and starts to roll along the road. */
    private static CaravanChariot launch(ServerLevel ow, Train c) {
        if (HandMobs.CHARIOT == null) return null;
        CaravanChariot cart = HandMobs.CHARIOT.get().create(ow);
        if (cart == null) return null;
        c.along = 3;
        place(ow, c, cart);
        cart.getPersistentData().putUUID(TAG, c.id);
        cart.getPersistentData().putBoolean(OccultMob.TAG, true);
        ow.addFreshEntity(cart);
        c.chariot = cart.getUUID();
        return cart;
    }

    /** Sets the cart where {@code c.along} puts it on the road: heading along it, its feet on the ground (eased, so a step in the ground is a ramp). */
    private static void place(ServerLevel ow, Train c, CaravanChariot cart) {
        Vec3 d = dir(c), at = c.from.add(d.scale(c.along));
        double gy = groundY(ow, at.x, at.z);
        double y = cart.tickCount == 0 ? gy : cart.getY() + Mth.clamp(gy - cart.getY(), -0.25, 0.25);
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        cart.moveTo(at.x, y, at.z, yaw, 0);
        cart.setYBodyRot(yaw);
        cart.setYHeadRot(yaw);
    }

    /** One tick of the cart's roll: a steady pace, never waiting (its people keep step with it); it halts only at the edge of the loaded world. */
    private static void roll(ServerLevel ow, Train c, CaravanChariot cart) {
        Vec3 d = dir(c);
        Vec3 next = c.from.add(d.scale(c.along + 2));
        boolean go = ow.hasChunk(((int) Math.floor(next.x)) >> 4, ((int) Math.floor(next.z)) >> 4);
        if (go) c.along += SPEED;
        cart.setMoving(go);
        place(ow, c, cart);
        // the cart's own trail: a sigil that follows it, a gold ring under its wheels
        if (go && c.age % 30 == 0) HandCast.sendNear(ow, HandCast.SIGIL, cart.position().add(0, 0.05, 0), cart.position(), 3.2, 36);
        if (c.age % 60 == 0) HandFx.bell(ow, cart.blockPosition(), 2.2F, 0.55F);
    }

    private static Slot slotOf(Mob m) {
        int i = m.getPersistentData().getInt(SLOT);
        return i >= 0 && i < ROSTER.size() ? ROSTER.get(i) : null;
    }

    /** Where a slot is now: relative to the cart's centre, along its heading. */
    private static Vec3 slotPos(Train c, CaravanChariot cart, Slot s) {
        Vec3 d = dir(c), right = new Vec3(-d.z, 0, d.x);
        Vec3 p = cart.position().add(d.scale(s.ahead())).add(right.scale(s.side()));
        return p;
    }

    private static void spawnMember(ServerLevel ow, Train c, CaravanChariot cart, int i) {
        Slot s = ROSTER.get(i);
        UUID u = member(ow, c, cart, s, i);
        if (u == null) return;
        if (s.role() == Role.PREACHER) c.preacher = u;
        if (s.role() == Role.PRISONER) c.prisoners.add(u);
    }

    private static UUID member(ServerLevel ow, Train c, CaravanChariot cart, Slot slot, int index) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(slot.type()));
        if (type == null) return null;
        Entity e = type.create(ow);
        if (!(e instanceof Mob m)) return null;
        Vec3 at = slot.role() == Role.PREACHER ? cart.position() : c.from.add((ow.random.nextDouble() - 0.5) * 2, 0, (ow.random.nextDouble() - 0.5) * 2);
        m.moveTo(at.x, at.y, at.z, cart.getYRot(), 0);
        m.finalizeSpawn(ow, ow.getCurrentDifficultyAt(BlockPos.containing(at)), MobSpawnType.EVENT, null, null);
        m.setPersistenceRequired();
        m.getPersistentData().putUUID(TAG, c.id);
        m.getPersistentData().putInt(SLOT, index);
        m.getPersistentData().putBoolean(OccultMob.TAG, true);
        calm(m, slot.role());
        ow.addFreshEntity(m);
        if (slot.role() == Role.PREACHER) m.startRiding(cart, true);
        if (slot.role() == Role.PRISONER) m.setLeashedTo(cart, true);           // chained to the cart's tail
        c.members.add(m.getUUID());
        HandCast.sendNear(ow, HandCast.SIGIL, c.from, c.from, 1.4, 14);
        return m.getUUID();
    }

    /**
     * What made them glitch and break the line was their own AI: strolling, fleeing, going home and looking about fought the march for their legs.
     * The congregation, the prisoners and the pullers lose every goal that moves them (the caravan walks them); a fighter loses only the idle ones.
     */
    private static void calm(Mob m, Role role) {
        List<Goal> drop = new ArrayList<>();
        for (WrappedGoal w : m.goalSelector.getAvailableGoals()) {
            Goal g = w.getGoal();
            if (!w.getFlags().contains(Goal.Flag.MOVE) || g instanceof FloatGoal) continue;
            boolean fighter = role == Role.ESCORT || role == Role.PULLER;
            String n = g.getClass().getSimpleName();
            boolean idle = n.contains("Stroll") || n.contains("Wander") || n.contains("Panic") || n.contains("Village") || n.contains("Restriction") || n.contains("Avoid")
                    || n.contains("Follow") || n.contains("Flower") || n.contains("Look");
            if (!fighter || idle) drop.add(g);
        }
        for (Goal g : drop) m.goalSelector.removeGoal(g);
        if (role == Role.PREACHER) m.setNoAi(false);
    }

    /**
     * Everyone not fighting walks its place about the cart, in step with it: each tick its velocity is the cart's pace along the road plus a tenth of the way
     * to its place (at most a brisk walk; a jog for those still coming out of the portal or back from a fight), it faces where it walks, and it steps up
     * what is in its way. Its own legs and clips do the walking. Only one truly lost (32 blocks off: a wall, a fall) is put back beside its place.
     */
    private static void follow(ServerLevel ow, Train c, CaravanChariot cart) {
        Vec3 d = dir(c);
        double pace = cart.moving() ? SPEED : 0;
        for (UUID u : new ArrayList<>(c.members)) {
            if (!(ow.getEntity(u) instanceof Mob m) || !m.isAlive()) continue;
            Slot s = slotOf(m);
            if (s == null || s.role() == Role.PREACHER || m.isPassenger()) continue;
            if (m.getTarget() != null && m.getTarget().isAlive() && s.role() != Role.PRISONER) continue;   // a fighter that has found someone fights
            Vec3 off = slotPos(c, cart, s).subtract(m.position()).multiply(1, 0, 1);
            double dist = off.length();
            if (dist > 32) {
                HandCast.sendNear(ow, HandCast.SIGIL, m.position(), m.position(), 1.2, 14);
                if (teleportNear(m, BlockPos.containing(slotPos(c, cart, s)))) HandCast.sendNear(ow, HandCast.SIGIL, m.position(), m.position(), 1.2, 14);
                continue;
            }
            Vec3 v = d.scale(pace).add(off.scale(0.1));
            double max = dist > 6 ? 0.32 : 0.2;
            if (v.length() > max) v = v.normalize().scale(max);
            if (pace == 0 && dist < 0.3) v = Vec3.ZERO;
            m.getNavigation().stop();
            m.setDeltaMovement(v.x, m.getDeltaMovement().y, v.z);
            if (m.horizontalCollision && m.onGround()) m.getJumpControl().jump();
            // facing where it walks (the road, once in its place)
            Vec3 face = v.lengthSqr() > 1e-4 ? v : d;
            float yaw = Mth.approachDegrees(m.getYRot(), (float) Math.toDegrees(Math.atan2(-face.x, face.z)), 10F);
            m.setYRot(yaw);
            m.setYBodyRot(yaw);
            m.setYHeadRot(yaw);
        }
    }

    /**
     * The movement rule of the Caravans mod (dev.obscuria.caravans, Hooks.teleportTo): a follower out of reach is put within three blocks of where it should be,
     * on walkable ground with room to stand, trying ten random cells; its path is cleared.
     */
    private static boolean teleportNear(Mob m, BlockPos around) {
        for (int i = 0; i < 10; i++) {
            int x = around.getX() + m.getRandom().nextIntBetweenInclusive(-3, 3), z = around.getZ() + m.getRandom().nextIntBetweenInclusive(-3, 3);
            if (Math.abs(x - m.getX()) < 2 && Math.abs(z - m.getZ()) < 2) continue;
            if (!(m.level() instanceof ServerLevel sl) || !sl.hasChunk(x >> 4, z >> 4)) continue;
            BlockPos top = sl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            if (!sl.getFluidState(top.below()).isEmpty() || !sl.getBlockState(top.below()).isSolid()) continue;
            if (!sl.noCollision(m, m.getBoundingBox().move(top.getX() + 0.5 - m.getX(), top.getY() - m.getY(), top.getZ() + 0.5 - m.getZ()))) continue;
            m.moveTo(top.getX() + 0.5, top.getY(), top.getZ() + 0.5, m.getYRot(), m.getXRot());
            m.getNavigation().stop();
            return true;
        }
        return false;
    }

    /** The march: the cart rolls, everyone keeps its place about it; whoever is at the far portal is gone through it. */
    private static void march(ServerLevel ow, Train c) {
        CaravanChariot cart = chariot(ow, c);
        Mob preacher = c.preacher == null ? null : ow.getEntity(c.preacher) instanceof Mob m ? m : null;
        if (cart == null || preacher == null || !preacher.isAlive()) {
            if (c.age % 40 == 0 && (cart == null || preacher == null)) leave(ow, c);              // unloaded or lost: the road is over
            return;
        }
        if (c.along >= length(c) - 1) {                                                        // the cart is through
            HandCast.sendNear(ow, HandCast.PILLAR, c.to, c.to, 2.0, 30);
            ow.playSound(null, BlockPos.containing(c.to), SoundEvents.PORTAL_TRAVEL, SoundSource.HOSTILE, 0.8F, 1.4F);
            leave(ow, c);
            return;
        }
        roll(ow, c, cart);
        follow(ow, c, cart);
        for (UUID u : new ArrayList<>(c.members)) {                                            // those who run ahead of the end go through
            if (ow.getEntity(u) instanceof Mob m && m.isAlive() && m.position().distanceToSqr(c.to) < 4.5 * 4.5 && m.getTarget() == null) {
                HandCast.sendNear(ow, HandCast.SIGIL, m.position(), m.position(), 1.2, 14);
                if (m.isLeashed()) m.dropLeash(true, false);
                m.discard();
            }
        }
        if (alive(ow, c).isEmpty()) c.phase = Phase.GONE;
    }

    private static double groundY(ServerLevel ow, double x, double z) {
        int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
        if (!ow.hasChunk(bx >> 4, bz >> 4)) return 0;
        return ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(bx, 0, bz)).getY();
    }

    private static List<Mob> alive(ServerLevel ow, Train c) {
        List<Mob> out = new ArrayList<>();
        for (UUID u : c.members) if (ow.getEntity(u) instanceof Mob m && m.isAlive()) out.add(m);
        return out;
    }

    private static void leave(ServerLevel ow, Train c) {
        for (Mob m : alive(ow, c)) {
            if (m.isLeashed()) m.dropLeash(true, false);
            m.discard();
        }
        CaravanChariot cart = chariot(ow, c);
        if (cart != null) cart.discard();
        c.phase = Phase.GONE;
    }

    /** A road is fit if it is open ground all the way: no water, no trees, no cliffs. */
    private static boolean roadOk(ServerLevel ow, Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from).multiply(1, 0, 1);
        double len = d.length();
        Vec3 u = d.normalize();
        double last = from.y;
        for (double s = 0; s <= len; s += 3) {
            Vec3 p = from.add(u.scale(s));
            int bx = (int) Math.floor(p.x), bz = (int) Math.floor(p.z);
            if (!ow.hasChunk(bx >> 4, bz >> 4)) return false;
            BlockPos top = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(bx, 0, bz));
            var below = ow.getBlockState(top.below());
            if (!ow.getFluidState(top.below()).isEmpty() || below.is(BlockTags.LOGS) || below.is(BlockTags.LEAVES) || Math.abs(top.getY() - last) > 2.5) return false;
            if (!ow.getBlockState(top).getCollisionShape(ow, top).isEmpty()) return false;
            last = top.getY();
        }
        return true;
    }

    // ------------------------------------------------------------------ the Preacher falls: the caravan is broken

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void died(LivingDeathEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel sl) || !e.getEntity().getPersistentData().hasUUID(TAG)) return;
        Data d = data(sl.getServer().overworld());
        UUID id = e.getEntity().getPersistentData().getUUID(TAG);
        for (Train c : d.trains) {
            if (!c.id.equals(id) || !e.getEntity().getUUID().equals(c.preacher) || c.phase == Phase.BROKEN) continue;
            c.phase = Phase.BROKEN;
            c.brokeAt = c.age;
            d.setDirty();
            HandFx.bell(sl, e.getEntity().blockPosition(), 4F, 0.35F);
            for (UUID u : c.prisoners) free(sl, u);
            ServerPlayer near = null;
            for (ServerPlayer p : sl.players()) if (!p.isCreative() && !p.isSpectator() && p.distanceToSqr(e.getEntity()) < 48 * 48 && (near == null || p.distanceToSqr(e.getEntity()) < near.distanceToSqr(e.getEntity()))) near = p;
            for (Mob m : alive(sl, c)) {                                                           // the escorts turn on whoever broke it
                Slot s = slotOf(m);
                if (near != null && s != null && (s.role() == Role.ESCORT || s.role() == Role.PULLER)) m.setTarget(near);
            }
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
        if (m.isLeashed()) m.dropLeash(true, false);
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
        for (Train c : data(server.overworld()).trains) {
            // how well it keeps its order: each walker's distance from its place about the cart
            CaravanChariot cart = chariot(server.overworld(), c);
            double worst = 0, sum = 0;
            int n = 0;
            if (cart != null) for (Mob m : alive(server.overworld(), c)) {
                Slot s = slotOf(m);
                if (s == null || s.role() == Role.PREACHER || m.getTarget() != null) continue;
                double e = m.position().subtract(slotPos(c, cart, s)).multiply(1, 0, 1).length();
                worst = Math.max(worst, e);
                sum += e;
                n++;
            }
            out.add(c.phase + " from " + BlockPos.containing(c.from).toShortString() + " to " + BlockPos.containing(c.to).toShortString() + ", " + alive(server.overworld(), c).size()
                    + " walking" + (n > 0 ? String.format(java.util.Locale.ROOT, ", off their places %.2f on average, %.2f at most", sum / n, worst) : ""));
        }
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
