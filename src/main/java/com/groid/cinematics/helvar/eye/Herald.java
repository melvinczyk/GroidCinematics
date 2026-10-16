package com.groid.cinematics.helvar.eye;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.helvar.army.HostDirector;
import com.groid.cinematics.helvar.army.Land;
import com.groid.cinematics.helvar.army.Units;
import com.groid.cinematics.wisp.Wisps;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * <b>Heralds and Edicts</b> (docs/post_enforcer.md, 11). Some nights a Herald, one of the host's own with Helvar's Edict, walks into a village near a player,
 * stops at its bell and reads the Edict aloud (the Wisp tells the players what it says; no text is put on the screen; the words are the bible's "Edict on the Undead Army"). If it finishes, the
 * village is entered on the host's march list: the next night at dusk a host musters and marches on it ({@link HostDirector#musterAt}). Cut it down first and
 * the reading is cancelled; it drops the Edict as a written book. A Herald fights no one: it only walks, reads and is killed.
 */
public final class Herald {
    private static final String NAME = "groid_helvar_edicts", TAG = "GroidHerald", AT = "GroidHeraldAt", STATE = "GroidHeraldState", FROM = "GroidHeraldWhen";
    private static final UUID RANGE_ID = UUID.fromString("5b2c9a64-6a0e-4a3b-9d6e-1c1e7f0a3301");
    private static final int ROLL_FROM = 12000, DUSK = 13000, ROLL_AT = 13500, ROLL_END = 17000, READ_TICKS = 20 * 14;
    /** The Edict on the Undead Army (bible III.6.3), a page turned at each line (the Wisp reads it out). */
    static final String[] LINES = {"The drums will be beaten at dusk", "and the column will walk until it finds a village.", "What it takes, it keeps.", "What it loses, I will write again.", "- the closed eye"};

    private Herald() {}

    public static final class Data extends SavedData {
        /** Villages entered: {@code at} (the bell) and the night (day number) whose dusk the host is sent at. */
        public final List<long[]> edicts = new ArrayList<>();
        public long rolledDay = -1;

        static Data load(CompoundTag t) {
            Data d = new Data();
            for (Tag e : t.getList("edicts", Tag.TAG_COMPOUND)) d.edicts.add(new long[]{((CompoundTag) e).getLong("at"), ((CompoundTag) e).getLong("night")});
            d.rolledDay = t.getLong("rolledDay");
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            ListTag l = new ListTag();
            for (long[] e : edicts) {
                CompoundTag c = new CompoundTag();
                c.putLong("at", e[0]);
                c.putLong("night", e[1]);
                l.add(c);
            }
            t.put("edicts", l);
            t.putLong("rolledDay", rolledDay);
            return t;
        }
    }

    public static Data data(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
    }

    private static boolean herald(Mob m) {
        return m.getPersistentData().getBoolean(TAG);
    }

    // ------------------------------------------------------------------ the night's roll and the march

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 20 != 11 || !CineConfig.ENABLED.get() || !CineConfig.HERALDS.get()) return;
        MinecraftServer server = e.getServer();
        if (com.groid.cinematics.openhand.OpenHand.helvarGone(server)) return;
        ServerLevel level = server.overworld();
        long t = level.getDayTime() % 24000L, now = level.getGameTime();
        Data d = data(server);
        if (t >= ROLL_AT && t <= 22000 && Regard.gate(server) && level.getDifficulty() != Difficulty.PEACEFUL) march(level, d);
        boolean any = false;
        for (var en : level.getAllEntities()) if (en instanceof Mob m && m.isAlive() && herald(m)) {
            walk(level, m, now);
            any = true;
        }
        walking = any;
        if (t < ROLL_FROM || t > ROLL_END || d.rolledDay == level.getDayTime() / 24000L || CineConfig.HERALD_CHANCE.get() <= 0 || !Regard.gate(server)
                || level.getDifficulty() == Difficulty.PEACEFUL || server.getTickCount() % 200 != 11) return;            // looked for every 10 s through the window
        // the night's roll is spent only once someone is out near a village: before, a night with nobody outdoors by one at the first check was lost
        List<ServerPlayer> ps = new ArrayList<>();
        List<BlockPos> villages = new ArrayList<>();
        for (ServerPlayer p : level.players()) {
            if (!p.isAlive() || p.isSpectator() || p.gameMode.getGameModeForPlayer() == GameType.CREATIVE || !level.canSeeSky(p.blockPosition())) continue;
            BlockPos village = HostDirector.village(level, p.blockPosition(), 140);
            if (village == null) continue;
            ps.add(p);
            villages.add(village);
        }
        if (ps.isEmpty()) return;
        d.rolledDay = level.getDayTime() / 24000L;
        d.setDirty();
        if (level.random.nextDouble() >= CineConfig.HERALD_CHANCE.get()) return;
        int i = level.random.nextInt(ps.size());
        send(level, villages.get(i), ps.get(i));
    }

    /** Every village entered whose night has come is marched on: a host musters at dusk. */
    private static void march(ServerLevel level, Data d) {
        long night = Eye.night(level);
        boolean any = false;
        for (var it = d.edicts.iterator(); it.hasNext(); ) {
            long[] e = it.next();
            if (night < e[1]) continue;
            it.remove();
            any = true;
            HostDirector.musterAt(level, BlockPos.of(e[0]));
        }
        if (any) d.setDirty();
    }

    /** A Herald walks for {@code village} from {@code near} {@code p}'s side of the land (a command or the night's roll). Null if there is no ground or no body. */
    public static Mob send(ServerLevel level, BlockPos village, ServerPlayer p) {
        for (var en : level.getAllEntities()) if (en instanceof Mob m && m.isAlive() && herald(m) && BlockPos.of(m.getPersistentData().getLong(AT)).distSqr(village) < 64 * 64) return null;
        for (long[] e : data(level.getServer()).edicts) if (BlockPos.of(e[0]).distSqr(village) < 64 * 64) return null;
        for (int tries = 0; tries < 16; tries++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = 46 + level.random.nextDouble() * 10;
            BlockPos at = Land.find(level, village.getX() + Math.cos(a) * r, village.getZ() + Math.sin(a) * r, 6);
            if (at == null) continue;
            Mob m = Units.unit(level, "legionary", at, UUID.randomUUID());
            if (m == null) return null;
            m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, (float) Math.toDegrees(Math.atan2(village.getZ() - at.getZ(), village.getX() - at.getX())) - 90F, 0);
            if (!level.noCollision(m)) continue;
            var cd = m.getPersistentData();
            cd.putString("GroidCamp", m.getUUID().toString());                // a loose unit of his: kept, not cleaned away
            cd.putBoolean(TAG, true);
            cd.putLong(AT, village.asLong());
            cd.putInt(STATE, 0);
            cd.putLong(FROM, level.getGameTime());
            cd.putLong("GroidHeraldBorn", level.getGameTime());
            m.setCustomName(Component.literal("Herald of Helvar").withStyle(ChatFormatting.AQUA));
            m.setCustomNameVisible(true);
            var follow = m.getAttribute(Attributes.FOLLOW_RANGE);
            if (follow != null && follow.getModifier(RANGE_ID) == null) follow.addPermanentModifier(new AttributeModifier(RANGE_ID, "herald", 90, AttributeModifier.Operation.ADDITION));
            level.addFreshEntity(m);
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 20, 0.4, 0.8, 0.4, 0.08);
            level.playSound(null, at, SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 1.4F, 0.5F);
            if (p != null) Wisps.warn(p, Wisps.Kind.HERALD);
            return m;
        }
        return null;
    }

    // ------------------------------------------------------------------ the walk and the reading

    private static void walk(ServerLevel level, Mob m, long now) {
        var cd = m.getPersistentData();
        BlockPos bell = BlockPos.of(cd.getLong(AT));
        int state = cd.getInt(STATE);
        if (now - cd.getLong("GroidHeraldBorn") > 20L * 60 * 10) {              // it never got there: it is let go
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 20, 0.4, 0.8, 0.4, 0.08);
            m.discard();
            return;
        }
        if (state == 0) {
            double d = Math.hypot(m.getX() - bell.getX(), m.getZ() - bell.getZ());
            if (d < 7) {
                cd.putInt(STATE, 1);
                cd.putLong(FROM, now);
                m.getNavigation().stop();
                level.playSound(null, bell, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 2.0F, 0.6F);
                return;
            }
            {
                boolean path = m.getNavigation().moveTo(bell.getX() + 0.5, bell.getY(), bell.getZ() + 0.5, 1.0);
                if (!path && now - cd.getLong(FROM) > 20 * 20) {
                    // no road: a stride toward it, so it is never stuck outside the village for good
                    double dx = (bell.getX() - m.getX()) / d, dz = (bell.getZ() - m.getZ()) / d;
                    BlockPos step = Land.find(level, m.getX() + dx * 14, m.getZ() + dz * 14, 6);
                    if (step != null) m.teleportTo(step.getX() + 0.5, step.getY(), step.getZ() + 0.5);
                    cd.putLong(FROM, now);
                }
            }
            return;
        }
        if (state != 1) return;
        long read = now - cd.getLong(FROM);
        m.getNavigation().stop();
        level.sendParticles(ParticleTypes.ENCHANT, m.getX(), m.getY() + 1.6, m.getZ(), 8, 0.6, 0.6, 0.6, 0.5);
        level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 0.3, m.getZ(), 2, 0.5, 0.1, 0.5, 0.03);
        int line = (int) (read / (READ_TICKS / LINES.length));
        if (line < LINES.length && read % (READ_TICKS / LINES.length) < 20 && cd.getInt("GroidHeraldLine") != line + 1) {     // a page turns at each line; the words are the Wisp's to tell
            cd.putInt("GroidHeraldLine", line + 1);
            level.playSound(null, bell, SoundEvents.BOOK_PAGE_TURN, SoundSource.HOSTILE, 2.0F, 0.5F);
            if (line == 0) for (ServerPlayer p : level.players()) if (p.distanceToSqr(bell.getX(), bell.getY(), bell.getZ()) < 90 * 90) Wisps.warn(p, Wisps.Kind.HERALDREAD);
        }
        if (read >= READ_TICKS) finish(level, m, bell);
    }

    private static void finish(ServerLevel level, Mob m, BlockPos bell) {
        Data d = data(level.getServer());
        long night = Eye.night(level);
        d.edicts.add(new long[]{bell.asLong(), night + 1});
        d.setDirty();
        m.getPersistentData().putBoolean(TAG, false);
        level.playSound(null, bell, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 2.5F, 0.4F);
        level.playSound(null, bell, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.6F, 0.5F);
        level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 40, 0.5, 0.9, 0.5, 0.1);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(bell.getX(), bell.getY(), bell.getZ()) < 120 * 120) Wisps.warn(p, Wisps.Kind.HERALDDONE);
        m.discard();
    }

    // ------------------------------------------------------------------ cutting it down

    /** A Herald is on its way to a village (no sleeping it away: the roll is made from sunset, before beds work). */
    private static boolean walking;

    @SubscribeEvent
    public static void sleep(net.minecraftforge.event.entity.player.PlayerSleepInBedEvent e) {
        if (walking && e.getEntity() instanceof ServerPlayer p && p.getServer() != null && p.level() == p.getServer().overworld())
            e.setResult(net.minecraft.world.entity.player.Player.BedSleepingProblem.NOT_SAFE);
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof Mob m) || !herald(m) || !(m.level() instanceof ServerLevel level)) return;
        m.getPersistentData().putBoolean(TAG, false);
        level.addFreshEntity(new ItemEntity(level, m.getX(), m.getY() + 0.5, m.getZ(), edict()));
        level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 1, m.getZ(), 30, 0.4, 0.8, 0.4, 0.1);
        level.playSound(null, m.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.4F, 1.4F);
        for (ServerPlayer p : level.players()) if (p.distanceToSqr(m) < 100 * 100) Wisps.warn(p, Wisps.Kind.HERALDBROKE);
    }

    @SubscribeEvent
    public static void calm(LivingChangeTargetEvent e) {
        if (e.getEntity() instanceof Mob m && herald(m) && e.getNewTarget() instanceof Player) e.setCanceled(true);
    }

    /** The Edict on the Undead Army, as a written book. */
    public static ItemStack edict() {
        ItemStack b = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag t = b.getOrCreateTag();
        t.putString("title", "Edict on the Undead Army");
        t.putString("author", "the closed eye");
        ListTag pages = new ListTag();
        pages.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal("The drums will be beaten at dusk and the column will walk until it finds a village.\n\nWhat it takes, it keeps. What it loses, I will write again.\n\n- the closed eye"))));
        t.put("pages", pages);
        return b;
    }
}
