package com.groid.cinematics.wisp;

import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * What the Wisp does without being asked. Where {@link WispMind} turns words into answers, this decides, many times a second, what a helper that
 * is on its player's side would do next. It is a small utility brain rather than a list of if-statements:
 * <ul>
 * <li><b>Reflexes</b> ({@link #reflex}, four times a second): a player who is badly hurt, or has something nasty on them (wither, poison, nausea, weakness,
 * blindness...), is helped at once, whether or not they said a word and whether or not the Wisp was out. If it was resting it is called up in a blink,
 * lends Regeneration II for a few seconds and clears every ill effect, then slips away again; if it was already out it simply does the same and stays.
 * Each has its own rest, and a player who says "stop healing me" switches the reflexes off for a while ({@link #pause}).</li>
 * <li><b>Chores</b> ({@link #chores}, once a second): while it is out, it works for them: it sweeps up the drops after a kill (unless asked to stop), helps in
 * a fall, a fire, deep water or the dark, marks what has picked them out, and nudges them when their things are about to be lost.</li>
 * <li><b>Returns</b> ({@link #returns}): it comes back by itself after a rest if it was killed, and follows through a portal.</li>
 * </ul>
 * Every wish a player voices ("stop picking up drops", "don't heal me") is kept on the player, so it survives a restart and a relog.
 */
final class WispBrain {
    /** What a player can switch off. */
    static final String PICKUP = "pickup", AID = "aid", HIGHLIGHT = "highlight", QUIPS = "quips", LORE = "lore", CHATTER = "chatter", WARN = "warn";
    private static final String PAUSE = "GroidWispPause_", R_HEAL = "GroidWispRHeal", R_CURE = "GroidWispRCure", PAUSE_AT = "GroidWispPauseAt_", GRAVE_NUDGE = "GroidWispGraveNudge", MARKED = "GroidWispMarked", MARKED_SAID = "GroidWispMarkedSaid";
    private static final Map<UUID, Long> COLLECT = new HashMap<>();                    // player -> when to sweep up after a kill
    private record Return(long at, String why) {}
    private static final Map<UUID, Return> RETURN = new HashMap<>();                   // player -> when their wisp comes back, and why

    private WispBrain() {}

    // ---------------------------------------------------------------- what they have asked it not to do

    static boolean paused(Player p, String what, long now) {
        return now < p.getPersistentData().getLong(PAUSE + what);
    }

    static void pause(Player p, String what, long until) {
        long now = p.level().getGameTime();
        if (!paused(p, what, now)) p.getPersistentData().putLong(PAUSE_AT + what, now);       // when it was first switched off, so it can ask later
        p.getPersistentData().putLong(PAUSE + what, until);
    }

    static void resume(Player p, String what) {
        p.getPersistentData().remove(PAUSE + what);
        p.getPersistentData().remove(PAUSE_AT + what);
    }

    /** When this habit was switched off (game tick), or 0 if it was before that was kept. */
    static long pausedSince(Player p, String what) {
        return p.getPersistentData().getLong(PAUSE_AT + what);
    }

    static void markPaused(Player p, String what, long at) {
        p.getPersistentData().putLong(PAUSE_AT + what, at);
    }

    // ---------------------------------------------------------------- reflexes

    private static final String[] HEAL_LINES = {"Hold on! Regeneration, coming right up.", "You're hurt! Here, have some of my glow.", "Easy. I've got you.", "Not on my watch. Take this.",
            "That looked bad. Fixing.", "Whoa, hold still. Patching."};
    private static final String[] CURE_LINES = {"Ew. Out, all of it.", "Cleaned you up. You're welcome.", "That's gone. Don't lick things.", "Nope. Not today. Cleared.", "Out, nasty. Out.", "Detoxed. Mostly."};
    private static final String[] WITHER_LINES = {"Wither! Out, out, OUT.", "That's the wither. Gone. Careful.", "Not the wither. Not on my shift."};
    private static final String[] BOTH_LINES = {"You were a mess. Cleaned and patched.", "Cleared the nasty stuff and patched you up. Please be careful.", "Both at once. You owe me a torch."};

    /** Seconds it rests after curing, after healing, unasked (times {@link WispFeelings#cooldownFactor}). */
    static final int CURE_REST = 90, HEAL_REST = 60;

    /** Four times a second per player. The cheap tests come first: nearly every call ends at the first line. */
    static void reflex(ServerLevel level, ServerPlayer p, long now) {
        if (p.isCreative() || p.isSpectator() || !p.isAlive() || paused(p, AID, now)) return;
        CompoundTag d = p.getPersistentData();
        MobEffectInstance regen = p.getEffect(MobEffects.REGENERATION);
        boolean heal = now >= d.getLong(R_HEAL) && p.getHealth() <= Math.max(6F, p.getMaxHealth() * 0.4F) && !(regen != null && regen.getAmplifier() >= 1);
        List<MobEffect> bad = null;
        boolean wither = false;
        if (now >= d.getLong(R_CURE) && !p.getActiveEffects().isEmpty()) {
            for (MobEffectInstance e : p.getActiveEffects()) {
                if (!ill(level, p, e.getEffect())) continue;
                if (bad == null) bad = new ArrayList<>();
                bad.add(e.getEffect());
                wither |= e.getEffect() == MobEffects.WITHER;
            }
        }
        if (!heal && bad == null) return;
        if (SceneManager.watching(p) || Wisps.mood(p) == Wisps.Mood.OFF) return;
        if (!WispMoods.willHelp(p, now)) {                                                 // too hurt to help them: and it does not ask itself again four times a second
            d.putLong(R_HEAL, now + 20 * 25);
            d.putLong(R_CURE, now + 20 * 10);
            return;
        }
        // act first, then let it be seen: it is the help that has to be quick
        acted(p, now);
        RandomSource r = level.random;
        double slow = WispFeelings.cooldownFactor(p, now);                         // it rests between helps: less when it adores them, more when it is cold
        if (bad != null) {
            for (MobEffect e : bad) p.removeEffect(e);
            d.putLong(R_CURE, now + Math.round(20 * CURE_REST * slow));
        }
        if (heal) {
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 10, 1, true, true));
            d.putLong(R_HEAL, now + Math.round(20 * HEAL_REST * slow));
        }
        WispMind.autoHelped(p, now);                                               // done unasked: a thanks for it means more
        String[] pool = heal && bad != null ? BOTH_LINES : heal ? HEAL_LINES : wither ? WITHER_LINES : CURE_LINES;
        String line = pool[r.nextInt(pool.length)];
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1.0, p.getZ(), 8, 0.4, 0.7, 0.4, 0.03);
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.9F, 1.6F);
        Wisp w = Wisps.existing(level, p);
        boolean came = false;
        if (w == null) {
            Wisps.Mood mood = Wisps.mood(p);
            if (mood == Wisps.Mood.QUIET || Wisps.away(p, now)) return;        // sent away: the help is done silently, it does not come out for it
            w = Wisps.summonQuick(level, p);
            came = true;
        }
        if (w == null) return;
        final Wisp wisp = w;
        if (wisp.busy()) {                                                     // on an errand: the help is done; it says so on the way
            wisp.tell(line, true);
            return;
        }
        if (came || !wisp.engaged()) wisp.dive(4, 1.1, () -> wisp.dismiss(line));      // in, and out again: clear and gone
        else wisp.dive(4, 1.1, () -> wisp.tell(line, true));
    }

    /** Is this effect something the Wisp should clear? Almost every harmful one; not the ones that are part of a story or a plan. */
    private static boolean ill(ServerLevel level, ServerPlayer p, MobEffect e) {
        if (e.getCategory() != MobEffectCategory.HARMFUL) return false;
        if (e == MobEffects.BAD_OMEN || e == MobEffects.DARKNESS) return false;                  // a raid is coming; the Warden's dark, and a rider's dread, are meant to be felt
        if (e == MobEffects.WEAKNESS && !level.getEntitiesOfClass(ZombieVillager.class, p.getBoundingBox().inflate(10), z -> true).isEmpty()) return false;      // they are curing a villager
        return true;
    }

    // ---------------------------------------------------------------- chores

    static void killed(ServerPlayer p, long now) {
        COLLECT.put(p.getUUID(), now + 20);
    }

    /** They asked it to stop picking up: what it was about to sweep up is theirs. */
    static void cancelCollect(Player p) {
        COLLECT.remove(p.getUUID());
    }

    private static final Map<UUID, Long> ACTED = new HashMap<>();                  // player -> when it last did something for them

    static void acted(Player p, long now) {
        ACTED.put(p.getUUID(), now);
    }

    static boolean actedRecently(Player p, long now) {
        return now - ACTED.getOrDefault(p.getUUID(), -99999L) < 20 * 45;
    }

    static void forget(UUID id) {
        ACTED.remove(id);
        COLLECT.remove(id);
        RETURN.remove(id);
    }

    /** Once a second per player, while its wisp is out and about. */
    static void chores(ServerLevel level, ServerPlayer p, long now) {
        Wisps.Mood mood = Wisps.mood(p);
        if (mood == Wisps.Mood.QUIET || p.isCreative() || Wisps.away(p, now) || SceneManager.watching(p)) return;
        Wisp w = Wisps.existing(level, p);
        if (w == null || w.busy() || w.brief() || w.leaving() || w.tickCount < w.rise() + 6) return;
        CompoundTag d = p.getPersistentData();
        // after a kill: it sweeps up what fell, unless it was asked not to
        Long at = COLLECT.get(p.getUUID());
        if (at != null && now >= at) {
            COLLECT.remove(p.getUUID());
            if (!paused(p, PICKUP, now) && !level.getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(Wisp.REACH), it -> it.isAlive() && it.tickCount > 5 && it.getOwner() == null && !it.getItem().isEmpty() && !WispJunk.is(p, it.getItem())).isEmpty()) {
                w.gather(s -> !s.isEmpty() && !WispJunk.is(p, s), 20 * 60 * 5, 100000, true);     // junk is left where it lies
                return;
            }
        }
        boolean burning = (p.isOnFire() || p.isInLava()) && !p.hasEffect(MobEffects.FIRE_RESISTANCE);
        boolean falling = !p.onGround() && p.fallDistance > 12 && !p.isFallFlying() && !p.isInWater() && !p.getAbilities().flying && !p.hasEffect(MobEffects.SLOW_FALLING);
        if ((burning || falling) && !paused(p, AID, now)) {
            WispGifts.autoAid(level, p, w);
            return;
        }
        if (p.isEyeInFluid(FluidTags.WATER) && p.getAirSupply() < 120 && !p.canBreatheUnderwater() && !paused(p, AID, now) && WispGifts.ready(p, WispGifts.Gift.BREATHE, now)) {
            WispGifts.give(level, p, w, WispGifts.Gift.BREATHE);
            return;
        }
        // deep in the dark with no light of their own: it lends them its eyes
        if (!level.canSeeSky(p.blockPosition()) && level.getMaxLocalRawBrightness(p.blockPosition()) < 3 && !p.hasEffect(MobEffects.NIGHT_VISION) && !p.isUnderWater() && !paused(p, AID, now) && WispGifts.ready(p, WispGifts.Gift.LANTERN, now)) {
            WispGifts.give(level, p, w, WispGifts.Gift.LANTERN);
            return;
        }
        // something hostile has picked them out: it marks the nearest, so they see it through the dark and walls
        Mob near = null;
        if (now >= d.getLong(MARKED))
            for (Mob m : level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(16), m -> m instanceof Enemy && m.isAlive() && m.getTarget() == p))
                if (near == null || m.distanceToSqr(p) < near.distanceToSqr(p)) near = m;
        if (near != null && WispBosses.highlight(p, near, 20 * 8)) {
            if (now >= d.getLong(MARKED_SAID)) {
                d.putLong(MARKED_SAID, now + 20 * 90);
                w.tell(Wisps.pick(level.random, "Heads up. I've marked it.", "Something's onto you. Glowing now, so you can see it.", "Incoming. Marked.", "Company. I've lit it up so you can find it.", "Eyes on. I've put a glow on the nearest one."), false);
            }
            d.putLong(MARKED, now + 20 * 12);
        }
    }

    /** Their things on the ground are about to be lost, and they are not there: it says so, once, and points the way. */
    static void graveClock(ServerLevel level, ServerPlayer p) {
        Wisps.Grave g = Wisps.grave(p);
        if (g == null || p.isCreative()) return;
        CompoundTag d = p.getPersistentData();
        long since = level.getServer().overworld().getGameTime() - g.time();
        if (since < 20 * 60 * 3.6 || since > 20 * 60 * 4.6 || d.getLong(GRAVE_NUDGE) == g.time()) return;
        String where = Wisps.where(p, g.dim(), g.at());
        if (where == null) return;                                                  // they are already there
        d.putLong(GRAVE_NUDGE, g.time());
        Wisps.warn(p, Wisps.Kind.GRAVETIME, where);
    }

    // ---------------------------------------------------------------- returns

    /** It was killed (the void, a command): it comes back after a rest. */
    static void fell(ServerLevel level, UUID owner) {
        RETURN.putIfAbsent(owner, new Return(level.getGameTime() + 20 * 45, "fell"));
    }

    /** Its player died and is back: the wisp that left with them returns a moment later. */
    static void respawned(ServerLevel level, UUID owner) {
        RETURN.putIfAbsent(owner, new Return(level.getGameTime() + 60, "respawn"));
    }

    /** Its player went through a portal: it follows a moment later. */
    static void crossed(ServerLevel level, UUID owner) {
        RETURN.putIfAbsent(owner, new Return(level.getGameTime() + 25, "portal"));
    }

    private static final String[] BACK = {"Ow. Back. Don't ask what happened.", "I'm fine! I'm fine. That was a lot of nothing.", "Back. That was the void's idea, not mine.", "Re-glowing. Give me a second.",
            "Did I miss anything? I was a bit... elsewhere.", "Okay. That happened. I'm back."};
    private static final String[] AGAIN = {"You're back! Good. I was worried. A little.", "Right. Up again. Let's not do that twice.", "There you are. I kept your spot warm.", "Welcome back. I'll pretend that was on purpose."};
    private static final String[] THROUGH = {"Through! Portals make me fizz.", "Made it. I'm all tingly.", "New place. Same glow.", "I'm here! That was a lot of purple.", "Right behind you. Always."};

    /** Every few ticks: wisps that are due come back, if their players still want them. */
    static void returns(MinecraftServer server) {
        if (RETURN.isEmpty()) return;
        for (Iterator<Map.Entry<UUID, Return>> it = RETURN.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            if (p == null) {
                it.remove();
                continue;
            }
            if (!p.isAlive() || p.isSpectator() || !(p.level() instanceof ServerLevel level) || level.getGameTime() < e.getValue().at()) continue;
            it.remove();
            Wisps.Mood mood = Wisps.mood(p);
            if (mood == Wisps.Mood.OFF || mood == Wisps.Mood.QUIET || Wisps.away(p, level.getGameTime()) || Wisps.existing(level, p) != null) continue;
            Wisp w = Wisps.summonQuick(level, p);
            if (w == null) continue;
            String why = e.getValue().why();
            String[] pool = why.equals("fell") ? BACK : why.equals("respawn") ? AGAIN : THROUGH;
            w.tell(pool[level.random.nextInt(pool.length)], false);
            Wisps.Grave gr = why.equals("respawn") ? Wisps.grave(p) : null;
            if (gr != null && gr.dim() == level.dimension() && Wisps.where(p, gr.dim(), gr.at()) != null && level.getServer().overworld().getGameTime() - gr.time() < 6000)
                w.tell("Want your things back? Say 'take me to my grave' and I'll lead the way.", false);
        }
    }
}
