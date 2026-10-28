package com.groid.cinematics.helvar.clone;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.helvar.Bearers;
import com.groid.cinematics.helvar.RogueSummon;
import com.groid.cinematics.helvar.army.Abilities;
import com.groid.cinematics.helvar.army.Land;
import com.groid.cinematics.helvar.army.SoulBlows;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * <b>The Entered.</b> A player killed by Helvar's soul-drinking (his host, his bearers and envoys, a Soul Rider, the Clerk's sentence, another
 * clone) does not only die: they are <i>entered</i> in his ledger, and the ledger keeps who they were (the gear, the weapon, every stat:
 * {@link SoulClone#snapshot}). Until that is struck out:
 * <ul>
 * <li><b>a clone hunts them</b> (like his envoy: at night in the Overworld, any time in the Nether, never at a bed or a base, a few minutes
 * after they respawn and every {@code soulCloneHuntMinutes} while it lives), and</li>
 * <li><b>his Standard-Bearer reads the name aloud in a fight</b> ({@link #call}): the clone stands up out of the ground beside the host, for the
 * soul's own player first, and in a large host for any other name in the book.</li>
 * </ul>
 * Cutting the clone down strikes the name out (a heal, a spell of resistance and experience for the one who did). The ledger is saved with the
 * world; one entry per player, refreshed (newest gear) if they are entered again.
 */
public final class Ledger {
    private static final String NAME = "groid_helvar_souls";

    private Ledger() {}

    public static final class Entry {
        public UUID owner;
        public String name = "";
        public CompoundTag snap = new CompoundTag();
        public long enteredAt, nextHunt;
        public boolean told;
        /** The second reading (the Eye): the Overworld day time the clone rises at where they fell, 0 for none. */
        public long riseAt;
        public double rx, ry, rz;

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putUUID("owner", owner);
            t.putString("name", name);
            t.put("snap", snap);
            t.putLong("at", enteredAt);
            t.putLong("next", nextHunt);
            t.putBoolean("told", told);
            t.putLong("riseAt", riseAt);
            t.putDouble("rx", rx);
            t.putDouble("ry", ry);
            t.putDouble("rz", rz);
            return t;
        }

        static Entry load(CompoundTag t) {
            Entry e = new Entry();
            e.owner = t.getUUID("owner");
            e.name = t.getString("name");
            e.snap = t.getCompound("snap");
            e.enteredAt = t.getLong("at");
            e.nextHunt = t.getLong("next");
            e.told = t.getBoolean("told");
            e.riseAt = t.getLong("riseAt");
            e.rx = t.getDouble("rx");
            e.ry = t.getDouble("ry");
            e.rz = t.getDouble("rz");
            return e;
        }
    }

    public static final class Data extends SavedData {
        final Map<UUID, Entry> entries = new LinkedHashMap<>();

        static Data load(CompoundTag tag) {
            Data d = new Data();
            for (Tag t : tag.getList("entries", Tag.TAG_COMPOUND)) {
                try {
                    Entry e = Entry.load((CompoundTag) t);
                    d.entries.put(e.owner, e);
                } catch (RuntimeException ignored) {
                    // a damaged entry is dropped
                }
            }
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            ListTag l = new ListTag();
            for (Entry e : entries.values()) l.add(e.save());
            tag.put("entries", l);
            return tag;
        }
    }

    public static Data data(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
    }

    public static boolean entered(MinecraftServer server, UUID player) {
        return data(server).entries.containsKey(player);
    }

    // ------------------------------------------------------------------ being entered

    /** Did this death come of Helvar's soul-drinking? */
    private static boolean drunk(DamageSource src) {
        if (!(src.getEntity() instanceof LivingEntity by)) return false;
        if (by instanceof SoulClone c) return c.ledgered();
        if (!Abilities.helvars(by)) return false;
        return src.is(DamageTypes.INDIRECT_MAGIC) || src.is(DamageTypes.MAGIC) || by.getPersistentData().getBoolean(SoulBlows.TAG) || by.getPersistentData().getBoolean(Bearers.TAG);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void playerDied(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !CineConfig.CLONE_ENABLED.get() || !CineConfig.ENABLED.get() || !drunk(e.getSource())) return;
        if (p.isCreative() || p.isSpectator()) return;
        enter(p);
    }

    /** Writes {@code p} in, with what they carry and wear now. */
    public static void enter(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (server == null) return;
        Data d = data(server);
        long now = p.level().getGameTime();
        Entry e = d.entries.get(p.getUUID());
        boolean fresh = e == null;
        if (fresh) {
            e = new Entry();
            e.owner = p.getUUID();
            e.enteredAt = now;
            e.nextHunt = now + 20L * 60 * CineConfig.CLONE_FIRST_MINUTES.get();
            d.entries.put(e.owner, e);
        }
        e.name = p.getGameProfile().getName();
        e.snap = SoulClone.snapshot(p);
        e.told = false;
        d.setDirty();
        sync(p, true);
        if (p.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SOUL, p.getX(), p.getY() + 1, p.getZ(), 50, 0.4, 0.9, 0.4, 0.12);
            level.playSound(null, p.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.6F, 0.5F);
        }
    }

    /**
     * The second reading: a player who died under the open Eye is entered, and their clone rises at {@code riseAt} (an Overworld day time: the next dusk) where they fell,
     * instead of at some unrelated moment after they respawn.
     */
    public static void secondReading(ServerPlayer p, long riseAt) {
        MinecraftServer server = p.getServer();
        if (server == null) return;
        enter(p);
        Entry e = data(server).entries.get(p.getUUID());
        if (e == null) return;
        e.riseAt = riseAt;
        e.rx = p.getX();
        e.ry = p.getY();
        e.rz = p.getZ();
        e.nextHunt = Math.max(e.nextHunt, p.level().getGameTime() + 20L * 60 * CineConfig.CLONE_HUNT_MINUTES.get());
        data(server).setDirty();
    }

    /** Tells the player's client whether they are in the ledger (the Soul Clerk's page shows ENTERED). */
    private static void sync(ServerPlayer p, boolean on) {
        CineNetwork.send(p, new CineNetwork.EnteredState(on));
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && p.getServer() != null) sync(p, entered(p.getServer(), p.getUUID()));
    }

    private static void tell(ServerPlayer p, Entry e) {
        e.told = true;
        p.displayClientMessage(Component.literal("Your name is in his ledger.").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC), true);
    }

    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.getServer() == null) return;
        Entry en = data(p.getServer()).entries.get(p.getUUID());
        if (en != null && !en.told) {
            tell(p, en);
            data(p.getServer()).setDirty();
        }
    }

    // ------------------------------------------------------------------ being struck out

    @SubscribeEvent
    public static void cloneDied(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof SoulClone c) || !c.ledgered() || !(c.level() instanceof ServerLevel level) || c.owner() == null) return;
        MinecraftServer server = level.getServer();
        Data d = data(server);
        if (d.entries.remove(c.owner()) == null) return;
        d.setDirty();
        level.sendParticles(ParticleTypes.SOUL, c.getX(), c.getY() + 1, c.getZ(), 60, 0.4, 0.9, 0.4, 0.14);
        level.playSound(null, c.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.6F, 1.4F);
        if (e.getSource().getEntity() instanceof ServerPlayer killer) ExperienceOrb.award(level, c.position(), 60);
        ServerPlayer owner = server.getPlayerList().getPlayer(c.owner());
        if (owner != null) {
            sync(owner, false);
            owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
            owner.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 600, 0));
            owner.displayClientMessage(Component.literal("Your name is struck from the ledger.").withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC), true);
            level.playSound(null, owner.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.2F, 1.5F);
        }
    }

    // ------------------------------------------------------------------ the hunt

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 40 != 17 || !CineConfig.CLONE_ENABLED.get() || !CineConfig.ENABLED.get()) return;
        if (com.groid.cinematics.openhand.OpenHand.helvarGone(e.getServer())) return;
        Data d = data(e.getServer());
        if (d.entries.isEmpty()) return;
        for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
            Entry en = d.entries.get(p.getUUID());
            if (en == null || p.isSpectator() || p.gameMode.getGameModeForPlayer() == GameType.CREATIVE || !p.isAlive()) continue;
            if (!en.told) {
                tell(p, en);
                d.setDirty();
            }
            if (!(p.level() instanceof ServerLevel level) || level.getDifficulty() == Difficulty.PEACEFUL) continue;
            if (en.riseAt > 0) {                                                  // its second reading: at dusk, where they fell
                if (e.getServer().overworld().getDayTime() >= en.riseAt && riseAtSite(e.getServer().overworld(), p, en)) {
                    en.riseAt = 0;
                    en.nextHunt = level.getGameTime() + 20L * 60 * CineConfig.CLONE_HUNT_MINUTES.get();
                    d.setDirty();
                }
                continue;
            }
            boolean nether = level.dimension() == Level.NETHER;
            if (!nether && (level.dimension() != Level.OVERWORLD || level.isDay())) continue;
            if (level.getGameTime() < en.nextHunt || out(level, en.owner, p)) continue;
            if (hunt(level, p, en)) {
                en.nextHunt = level.getGameTime() + 20L * 60 * CineConfig.CLONE_HUNT_MINUTES.get();
                d.setDirty();
            }
        }
    }

    /** Is this player's clone already out near {@code near}? */
    private static boolean out(ServerLevel level, UUID owner, Mob near) {
        return !level.getEntitiesOfClass(SoulClone.class, near.getBoundingBox().inflate(200), c -> c.isAlive() && owner.equals(c.owner())).isEmpty();
    }

    private static boolean out(ServerLevel level, UUID owner, ServerPlayer near) {
        return !level.getEntitiesOfClass(SoulClone.class, near.getBoundingBox().inflate(200), c -> c.isAlive() && owner.equals(c.owner())).isEmpty();
    }

    /** Sends the clone after {@code p}: out of the ground 14 to 22 blocks off, on wild ground. */
    public static boolean hunt(ServerLevel level, ServerPlayer p, Entry en) {
        for (int tries = 0; tries < 30; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = 14 + level.random.nextDouble() * 8;
            BlockPos ground = ground(level, p.getX() + Math.cos(a) * r, p.getY() + 3, p.getZ() + Math.sin(a) * r);
            if (ground == null || !RogueSummon.wild(level, p, ground.above())) continue;
            SoulClone c = SoulClone.make(level, en.owner, en.name, en.snap, ground.getX() + 0.5, ground.getY() + 1, ground.getZ() + 0.5, true);
            if (c == null) return false;
            level.addFreshEntity(c);
            RogueSummon.rise(level, c, ground.getY() + 1, p.getUUID(), false, 1F);
            com.groid.cinematics.wisp.Wisps.warn(p, com.groid.cinematics.wisp.Wisps.Kind.CLONE);
            return true;
        }
        return false;
    }

    /** The clone of {@code en} stands up out of the ground where its owner fell (the Overworld), and hunts them. */
    private static boolean riseAtSite(ServerLevel level, ServerPlayer owner, Entry en) {
        if (out(level, en.owner, owner) && owner.level() == level) return true;
        level.getChunk(((int) Math.floor(en.rx)) >> 4, ((int) Math.floor(en.rz)) >> 4);
        BlockPos ground = Land.find(level, en.rx, en.rz, 9);
        if (ground == null) ground = ground(level, en.rx, en.ry + 3, en.rz);
        if (ground == null) return false;
        SoulClone c = SoulClone.make(level, en.owner, en.name, en.snap, ground.getX() + 0.5, ground.getY() + 1, ground.getZ() + 0.5, true);
        if (c == null) return false;
        level.addFreshEntity(c);
        RogueSummon.rise(level, c, ground.getY() + 1, owner.getUUID(), false, 1F);
        com.groid.cinematics.wisp.Wisps.warn(owner, com.groid.cinematics.wisp.Wisps.Kind.CLONE);
        return true;
    }

    private static BlockPos ground(ServerLevel level, double x, double y, double z) {
        BlockPos col = BlockPos.containing(x, y, z);
        for (int dy = 0; dy < 10; dy++) {
            BlockPos b = col.below(dy);
            if (!level.getBlockState(b).getCollisionShape(level, b).isEmpty() && level.getBlockState(b.above()).getCollisionShape(level, b.above()).isEmpty()
                    && level.getBlockState(b.above(2)).getCollisionShape(level, b.above(2)).isEmpty()) return b;
        }
        return null;
    }

    // ------------------------------------------------------------------ the reading, in a fight

    /**
     * The Standard-Bearer {@code caller} reads a name from the ledger: the clone of {@code prey} if they are entered, else (in a large host,
     * {@code anyName}) of whoever is. It stands up out of the ground by the caller and fights whoever is near. False if there was nothing to read.
     */
    public static boolean call(ServerLevel level, Mob caller, ServerPlayer prey, boolean anyName) {
        if (!CineConfig.CLONE_ENABLED.get()) return false;
        Data d = data(level.getServer());
        Entry pick = null;
        if (prey != null) {
            Entry mine = d.entries.get(prey.getUUID());
            if (mine != null && !out(level, mine.owner, caller)) pick = mine;
        }
        if (pick == null && anyName) {
            List<Entry> others = new ArrayList<>();
            for (Entry en : d.entries.values()) if ((prey == null || !en.owner.equals(prey.getUUID())) && !out(level, en.owner, caller)) others.add(en);
            if (!others.isEmpty()) pick = others.get(level.random.nextInt(others.size()));
        }
        if (pick == null) return false;
        for (int tries = 0; tries < 16; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = 4 + level.random.nextDouble() * 4;
            BlockPos at = Land.find(level, caller.getX() + Math.cos(a) * r, caller.getZ() + Math.sin(a) * r, 12);
            if (at == null) continue;
            SoulClone c = SoulClone.make(level, pick.owner, pick.name, pick.snap, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, false);
            if (c == null) return false;
            level.addFreshEntity(c);
            RogueSummon.rise(level, c, at.getY(), prey != null ? prey.getUUID() : caller.getUUID(), false, 0.9F);
            return true;
        }
        return false;
    }

    /** Is any clone alive beside {@code near}? (a host does not read the whole book at once) */
    public static int cloneCount(ServerLevel level, Mob near) {
        return level.getEntitiesOfClass(SoulClone.class, near.getBoundingBox().inflate(80), Mob::isAlive).size();
    }

    // ------------------------------------------------------------------ test commands

    public static boolean free(MinecraftServer server, UUID player) {
        Data d = data(server);
        boolean had = d.entries.remove(player) != null;
        if (had) {
            d.setDirty();
            ServerPlayer p = server.getPlayerList().getPlayer(player);
            if (p != null) sync(p, false);
        }
        return had;
    }

    /** Hunt now, whatever the hour or the cooldown. */
    public static boolean huntNow(ServerPlayer p) {
        Entry en = data(p.getServer()).entries.get(p.getUUID());
        return en != null && hunt(p.serverLevel(), p, en);
    }
}
