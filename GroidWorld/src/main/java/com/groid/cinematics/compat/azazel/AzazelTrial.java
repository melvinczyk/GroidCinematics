package com.groid.cinematics.compat.azazel;

import com.benji.netherman.entity.AzazelEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * <b>The trial</b>, always, as his second phase begins (the Mask Cracks; {@link #due}): Azazel rises over the arena, untouchable, and chains
 * every player in the air round it, and every other creature in the arena where it stands (his statues, the Gem-Keeper, whatever else is
 * hostile there: held, harmless and unharmed, {@link #bind}). One at a time he lets a player down and makes them again out of gem dust
 * ({@link GemCopy}: their own gear, stats, relics and effects, ten times the health, five times the armour, Resistance IV). Only they can
 * fight it and it fights only them; the others hang in red chains and watch. It ends only when the copy falls or they do (their copy goes
 * with them; or they leave), and then the next is taken, until each has had theirs, those who came in during it too. Then all are let down
 * and he fights again. He says one thing, as each copy stands ({@code tr_reborn}): the fight speaks in what it shows.
 */
public final class AzazelTrial {
    /** On a Chariot while his trial runs (what he was before it, to be restored). */
    static final String TAG = "GroidTrial";
    /** On a Chariot whose trial has run (it is owed from his second phase until then); on a creature held in chains, what it was before. */
    private static final String DONE = "GroidTrialDone", BOUND = "GroidTrialBound";
    private static final int RISE = 30, FORM = 40, BETWEEN = 50;
    private static final double RING = 9, LIFT = 5, CAGE = 16, HOVER = 7;
    private static final Set<RelativeMovement> KEEP_LOOK = EnumSet.of(RelativeMovement.Y_ROT, RelativeMovement.X_ROT);

    private enum Stage {RISING, FORMING, DUEL, BETWEEN}

    private static final class Held {
        final Vec3 at;
        Vec3 from;
        long since;
        final List<AzazelFx> chains = new ArrayList<>();

        Held(Vec3 at) {
            this.at = at;
        }
    }

    private static final class Trial {
        final AzazelEntity a;
        final ServerLevel level;
        final Vec3 centre, hover;
        final Runnable after;
        final List<UUID> queue = new ArrayList<>();
        /** Those who have had their turn. */
        final Set<UUID> done = new java.util.HashSet<>();
        final Map<UUID, Held> held = new HashMap<>();
        /** The other creatures held where they stand, with their chains. */
        final Map<net.minecraft.world.entity.Mob, List<AzazelFx>> bound = new HashMap<>();
        final ServerBossEvent bar = new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
        Stage stage = Stage.RISING;
        long stageAt, duelFrom;
        UUID duelist;
        Vec3 copyAt;
        GemCopy copy;

        Trial(AzazelEntity a, ServerLevel level, Vec3 centre, Runnable after) {
            this.a = a;
            this.level = level;
            this.centre = centre;
            this.hover = centre.add(0, HOVER, 0);
            this.after = after;
        }
    }

    private static final Map<AzazelEntity, Trial> TRIALS = new HashMap<>();

    private AzazelTrial() {}

    public static boolean running(AzazelEntity a) {
        return TRIALS.containsKey(a);
    }

    /** His owed trial has run (not one started by hand). */
    static void done(AzazelEntity a) {
        a.getPersistentData().putBoolean(DONE, true);
    }

    /** Is his trial owed: in his second phase or past it, not run yet, not running? */
    static boolean due(AzazelEntity a, int phase) {
        return phase >= 1 && !a.getPersistentData().getBoolean(DONE) && !TRIALS.containsKey(a);
    }

    /** Begins the trial on {@code a} for every player in {@code foes}; {@code after} runs when it is over. False if no one is there to try. */
    public static boolean start(ServerLevel level, AzazelEntity a, List<Player> foes, Runnable after) {
        if (TRIALS.containsKey(a) || foes.isEmpty()) return false;
        Trial t = new Trial(a, level, ground(level, a.position()), after);
        CompoundTag was = new CompoundTag();
        was.putBoolean("Invulnerable", a.isInvulnerable());
        was.putBoolean("NoGravity", a.isNoGravity());
        a.getPersistentData().put(TAG, was);
        long now = level.getGameTime();
        List<Player> order = new ArrayList<>(foes);
        Collections.shuffle(order, new java.util.Random(level.random.nextLong()));
        for (int i = 0; i < order.size(); i++) {
            Player p = order.get(i);
            t.queue.add(p.getUUID());
            double ang = Math.PI * 2 * i / order.size();
            hold(t, (ServerPlayer) p, spot(level, t.centre, t.hover, ang), now);
        }
        t.stageAt = now + RISE + 20;
        TRIALS.put(a, t);
        bindAll(t, now);
        AzazelFight.anim(a, "f_summon", RISE + 20);
        level.playSound(null, a.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 5F, 0.4F);
        level.playSound(null, a.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 4F, 0.5F);
        com.groid.cinematics.GroidCinematics.LOG.info("[azazel] trial begins: {} player(s)", order.size());
        return true;
    }

    /** A Chariot saved mid-trial: as he was. */
    static void restore(AzazelEntity a) {
        CompoundTag tag = a.getPersistentData();
        if (!tag.contains(TAG)) return;
        CompoundTag was = tag.getCompound(TAG);
        tag.remove(TAG);
        a.setInvulnerable(was.getBoolean("Invulnerable"));
        a.setNoGravity(was.getBoolean("NoGravity"));
        a.getEntityData().set(AzazelEntity.ATTACK_STATE, 0);
        a.getEntityData().set(AzazelEntity.MERCY_TICK, 0);
        a.getEntityData().set(AzazelEntity.IS_AGGRO, true);
    }

    // ------------------------------------------------------------------ the loop

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || TRIALS.isEmpty()) return;
        for (Trial t : new ArrayList<>(TRIALS.values())) {
            try {
                tick(t);
            } catch (RuntimeException e) {
                com.groid.cinematics.GroidCinematics.LOG.error("[azazel] trial failed, ending it", e);
                finish(t);
            }
        }
    }

    private static void tick(Trial t) {
        AzazelEntity a = t.a;
        if (a.isRemoved() || !a.isAlive() || a.level() != t.level) {
            finish(t);
            return;
        }
        long now = t.level.getGameTime();
        // he hangs over it, untouchable, doing nothing of his own
        a.setPos(t.hover);
        a.setDeltaMovement(Vec3.ZERO);
        a.setNoGravity(true);
        a.setInvulnerable(true);
        a.setTarget(null);
        a.getEntityData().set(AzazelEntity.ATTACK_STATE, AzazelDirector.SPAWN);
        a.getEntityData().set(AzazelEntity.MERCY_TICK, 2);
        // whoever comes in while it runs is chained with the rest and has their turn; so is any creature that comes
        if (now % 10 == 0) {
            for (Player q : AzazelFight.foes(t.level, a)) {
                if (!(q instanceof ServerPlayer sp) || t.held.containsKey(q.getUUID()) || q.getUUID().equals(t.duelist) || t.queue.contains(q.getUUID()) || t.done.contains(q.getUUID())) continue;
                t.queue.add(q.getUUID());
                hold(t, sp, spot(t.level, t.centre, t.hover, Math.atan2(q.getZ() - t.centre.z, q.getX() - t.centre.x)), now);
                if (t.stage == Stage.DUEL) t.bar.addPlayer(sp);
                com.groid.cinematics.GroidCinematics.LOG.info("[azazel] {} came into the trial: chained, to be tried", q.getGameProfile().getName());
            }
            bindAll(t, now);
        }
        for (var it = t.bound.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            var m = e.getKey();
            if (m.isRemoved() || !m.isAlive()) {
                for (AzazelFx f : e.getValue()) f.discard();
                it.remove();
            } else m.setDeltaMovement(m.getDeltaMovement().multiply(0, 1, 0));
        }
        // the watchers stay where they hang
        for (var it = t.held.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            ServerPlayer p = player(t, e.getKey());
            if (p == null) {
                unchain(e.getValue());
                it.remove();
                continue;
            }
            pin(p, e.getValue(), now);
        }
        switch (t.stage) {
            case RISING, BETWEEN -> {
                if (now >= t.stageAt) next(t, now);
            }
            case FORMING -> forming(t, now);
            case DUEL -> duel(t, now);
        }
    }

    /** The next player still here is let down, and their copy begins to gather; none left, it is over. */
    private static void next(Trial t, long now) {
        ServerPlayer p = null;
        while (!t.queue.isEmpty() && p == null) {
            UUID id = t.queue.remove(0);
            p = player(t, id);
            if (p != null && !t.held.containsKey(id)) p = null;              // fell or left while held: not tried
        }
        if (p == null) {
            finish(t);
            return;
        }
        t.duelist = p.getUUID();
        t.done.add(p.getUUID());
        unchain(t.held.remove(p.getUUID()));
        Vec3 dir = p.position().subtract(t.centre).multiply(1, 0, 1);
        dir = dir.lengthSqr() < 1e-3 ? new Vec3(1, 0, 0) : dir.normalize();
        Vec3 stand = clear(t.level, t.centre.add(dir.scale(5)), t.centre, t.hover);
        t.copyAt = clear(t.level, t.centre.subtract(dir.scale(5)), t.centre, t.hover);
        Vec3 face = t.copyAt.subtract(stand);
        p.teleportTo(t.level, stand.x, stand.y, stand.z, (float) Math.toDegrees(Math.atan2(-face.x, face.z)), 0);
        p.fallDistance = 0;
        clearHold(p);
        t.level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2F, 0.6F);
        t.level.playSound(null, t.a.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 4F, 0.6F);
        AzazelFight.anim(t.a, "f_cast", FORM + 10);
        t.stage = Stage.FORMING;
        t.stageAt = now + FORM;
    }

    /** Gem dust drawn down out of him into the copy's shape. */
    private static void forming(Trial t, long now) {
        ServerPlayer p = player(t, t.duelist);
        if (p == null) {
            between(t, now);
            return;
        }
        Vec3 c = t.copyAt;
        float k = 1F - (t.stageAt - now) / (float) FORM;
        if (now % 2 == 0) {
            t.level.sendParticles(GemCopy.PERIWINKLE, c.x, c.y + 1, c.z, 6, 0.9 * (1 - k) + 0.2, 1.1, 0.9 * (1 - k) + 0.2, 0);
            t.level.sendParticles(GemCopy.INDIGO, c.x, c.y + 1, c.z, 6, 0.9 * (1 - k) + 0.2, 1.1, 0.9 * (1 - k) + 0.2, 0);
            Vec3 down = t.hover.subtract(c);
            for (int i = 0; i < 4; i++) {
                double f = t.level.random.nextDouble();
                Vec3 q = c.add(0, 1, 0).add(down.scale(f));
                t.level.sendParticles(GemCopy.BLUSH, q.x, q.y, q.z, 1, 0.1, 0.1, 0.1, 0);
            }
        }
        if (now % 10 == 0) t.level.playSound(null, c.x, c.y, c.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 2F, 0.5F + k);
        if (now < t.stageAt) return;
        GemCopy copy = GemCopy.make(t.level, p, c);
        if (copy == null) {
            between(t, now);
            return;
        }
        t.level.addFreshEntity(copy);
        copy.setTarget(p);
        t.copy = copy;
        t.level.playSound(null, c.x, c.y, c.z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 3F, 0.6F);
        t.bar.setName(copy.getDisplayName());
        t.bar.setProgress(1F);
        for (UUID id : participants(t)) {
            ServerPlayer q = player(t, id);
            if (q != null) t.bar.addPlayer(q);
        }
        say(t, "tr_reborn");
        t.stage = Stage.DUEL;
        t.duelFrom = now;
    }

    /** Only they fight it; it ends only when one of them falls (or they leave: then it crumbles). */
    private static void duel(Trial t, long now) {
        ServerPlayer p = player(t, t.duelist);
        GemCopy c = t.copy;
        boolean copyGone = c == null || c.isRemoved() || !c.isAlive();
        if (p == null || copyGone) {
            if (!copyGone) {
                GemCopy.burst(t.level, c.position());
                c.discard();
            }
            t.copy = null;
            t.bar.removeAllPlayers();
            if (p != null) {
                // they stood: chained again with the others to watch the rest
                Held h = new Held(spot(t.level, t.centre, t.hover, Math.atan2(p.getZ() - t.centre.z, p.getX() - t.centre.x)));
                t.held.put(p.getUUID(), h);
                chain(t, p, h, now);
            }
            com.groid.cinematics.GroidCinematics.LOG.info("[azazel] trial of {} ends: {}", t.duelist, p == null ? "fell or left" : "won");
            between(t, now);
            return;
        }
        t.bar.setProgress(Math.max(0F, c.getHealth() / c.getMaxHealth()));
        // dust does not drown in his lava: a copy that falls in (or off the floor) gathers again on firm ground, across from its player
        if (c.isInLava() || c.getY() < t.centre.y - 4) {
            Vec3 dir = p.position().subtract(t.centre).multiply(1, 0, 1);
            dir = dir.lengthSqr() < 1e-3 ? new Vec3(1, 0, 0) : dir.normalize();
            Vec3 back = clear(t.level, t.centre.subtract(dir.scale(5)), t.centre, t.hover);
            GemCopy.burst(t.level, c.position());
            c.clearFire();
            c.fallDistance = 0;
            c.setDeltaMovement(Vec3.ZERO);
            c.teleportTo(back.x, back.y, back.z);
            t.level.playSound(null, back.x, back.y, back.z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.HOSTILE, 2F, 0.8F);
        }
        // neither leaves the floor under him
        keepIn(t, p);
        keepIn(t, c);
    }

    private static void between(Trial t, long now) {
        t.duelist = null;
        t.stage = Stage.BETWEEN;
        t.stageAt = now + BETWEEN;
    }

    private static void finish(Trial t) {
        TRIALS.remove(t.a);
        if (t.copy != null && !t.copy.isRemoved()) {
            GemCopy.burst(t.level, t.copy.position());
            t.copy.discard();
        }
        t.bar.removeAllPlayers();
        for (var e : t.held.entrySet()) {
            unchain(e.getValue());
            ServerPlayer p = player(t, e.getKey());
            if (p == null) continue;
            clearHold(p);
            p.fallDistance = 0;
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100, 0, false, false));
            t.level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2F, 0.6F);
        }
        t.held.clear();
        for (var e : t.bound.entrySet()) {
            for (AzazelFx f : e.getValue()) f.discard();
            unbind(e.getKey());
        }
        t.bound.clear();
        restore(t.a);
        com.groid.cinematics.GroidCinematics.LOG.info("[azazel] trial over");
        if (t.a.isAlive() && !t.a.isRemoved()) t.after.run();
    }

    /** One of his trial lines, to everyone in it and everyone near (subtitled; a scene running on a client keeps it quiet there). */
    private static void say(Trial t, String line) {
        for (ServerPlayer p : t.level.players()) {
            if (p.distanceToSqr(t.centre) < 80 * 80 || t.held.containsKey(p.getUUID()) || p.getUUID().equals(t.duelist))
                com.groid.cinematics.core.net.CineNetwork.send(p, new com.groid.cinematics.core.net.CineNetwork.Bark(AzazelBeats.BANK, line));
        }
    }

    // ------------------------------------------------------------------ holding them

    private static void hold(Trial t, ServerPlayer p, Vec3 at, long now) {
        Held h = new Held(at);
        t.held.put(p.getUUID(), h);
        chain(t, p, h, now);
    }

    /**
     * Drawn up from where they stand to their place in the ring, spread in four red chains held in the air close round them: one from each
     * wrist up and out, one from each ankle down and out, a little behind them, so they hang facing him.
     */
    private static void chain(Trial t, ServerPlayer p, Held h, long now) {
        h.from = p.position();
        h.since = now;
        Vec3 in = t.centre.subtract(h.at).multiply(1, 0, 1).normalize(), side = new Vec3(-in.z, 0, in.x);
        for (int s = -1; s <= 1; s += 2) {
            h.chains.add(AzazelFx.bind(t.level, p, h.at.add(side.scale(s * 1.7)).add(in.scale(-0.6)).add(0, 3.1, 0), 0.72F, AzazelFx.FOREVER));
            h.chains.add(AzazelFx.bind(t.level, p, h.at.add(side.scale(s * 1.3)).add(in.scale(-0.6)).add(0, -1.4, 0), 0.08F, AzazelFx.FOREVER));
        }
        t.level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2F, 0.6F);
    }

    private static void unchain(Held h) {
        if (h == null) return;
        for (AzazelFx f : h.chains) f.discard();
        h.chains.clear();
    }

    /** Pulled up to their place over RISE ticks, then kept there (Levitation 255 holds them level; any drift is pulled back). */
    private static void pin(ServerPlayer p, Held h, long now) {
        p.fallDistance = 0;
        p.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 20, 255, false, false));
        float k = Math.min(1F, (now - h.since) / (float) RISE);
        if (k < 1F) {
            double s = k * k * (3 - 2 * k);
            Vec3 to = h.from.add(h.at.subtract(h.from).scale(s));
            p.connection.teleport(to.x, to.y, to.z, 0, 0, KEEP_LOOK);
        } else if (p.position().distanceToSqr(h.at) > 0.16) p.connection.teleport(h.at.x, h.at.y, h.at.z, 0, 0, KEEP_LOOK);
        p.setDeltaMovement(Vec3.ZERO);
    }

    private static void clearHold(ServerPlayer p) {
        p.removeEffect(MobEffects.LEVITATION);
    }

    /** Back toward the middle if past the floor's edge. */
    private static void keepIn(Trial t, net.minecraft.world.entity.LivingEntity e) {
        Vec3 off = e.position().subtract(t.centre).multiply(1, 0, 1);
        if (off.length() <= CAGE) return;
        Vec3 back = off.normalize().scale(-0.6);
        e.push(back.x, 0.2, back.z);
        e.hurtMarked = true;
    }

    // ------------------------------------------------------------------ while it runs, no one else takes part

    // ------------------------------------------------------------------ the others, held where they stand

    /**
     * Every creature in his arena that would fight (his statues and Gem-Keeper, anything hostile), but him, the copies and players, held where
     * it stands in two red chains: its mind stopped, untouchable, harmless ({@link #onAttack}). What it was is kept on it ({@code BOUND}), so a
     * creature saved mid-trial wakes as it was ({@link #onJoin}).
     */
    private static void bindAll(Trial t, long now) {
        var box = new net.minecraft.world.phys.AABB(t.centre, t.centre).inflate(AzazelFight.RANGE, 24, AzazelFight.RANGE);
        for (var m : t.level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, box, m -> m.isAlive() && !(m instanceof AzazelEntity) && !(m instanceof GemCopy)
                && (m instanceof net.minecraft.world.entity.monster.Enemy || m instanceof com.benji.netherman.entity.StatueEntity
                || m instanceof com.benji.netherman.entity.StatueBossunitEntity))) {
            if (t.bound.containsKey(m)) continue;
            t.bound.put(m, bind(t, m));
            com.groid.cinematics.GroidCinematics.LOG.info("[azazel] the trial holds {} in chains", m.getType().getDescriptionId());
        }
    }

    private static List<AzazelFx> bind(Trial t, net.minecraft.world.entity.Mob m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(BOUND)) {
            CompoundTag was = new CompoundTag();
            was.putBoolean("NoAI", m.isNoAi());
            was.putBoolean("Invulnerable", m.isInvulnerable());
            tag.put(BOUND, was);
        }
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setTarget(null);
        Vec3 in = t.centre.subtract(m.position()).multiply(1, 0, 1);
        in = in.lengthSqr() < 1e-3 ? new Vec3(1, 0, 0) : in.normalize();
        Vec3 side = new Vec3(-in.z, 0, in.x);
        double w = Math.max(1.2, m.getBbWidth() + 0.7), h = m.getBbHeight();
        List<AzazelFx> chains = new ArrayList<>();
        for (int s = -1; s <= 1; s += 2) {
            chains.add(AzazelFx.bind(t.level, m, m.position().add(side.scale(s * w)).add(in.scale(-0.5)).add(0, h + 1.4, 0), 0.72F, AzazelFx.FOREVER));
            chains.add(AzazelFx.bind(t.level, m, m.position().add(side.scale(s * w * 0.8)).add(in.scale(-0.5)).add(0, -0.3, 0), 0.08F, AzazelFx.FOREVER));
        }
        t.level.playSound(null, m.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 1.5F, 0.6F);
        return chains;
    }

    /** As it was before it was held. */
    private static void unbind(net.minecraft.world.entity.Mob m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(BOUND)) return;
        CompoundTag was = tag.getCompound(BOUND);
        tag.remove(BOUND);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
    }

    /** A creature saved while held (its trial is gone with the server): as it was. */
    @SubscribeEvent
    public static void onJoin(net.minecraftforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof net.minecraft.world.entity.Mob m) || !m.getPersistentData().contains(BOUND)) return;
        for (Trial t : TRIALS.values()) if (t.bound.containsKey(m)) return;
        unbind(m);
    }

    private static boolean bound(net.minecraft.world.entity.Entity e) {
        if (!(e instanceof net.minecraft.world.entity.Mob m)) return false;
        for (Trial t : TRIALS.values()) if (t.bound.containsKey(m)) return true;
        return false;
    }

    /** The copy hurts only its own player; those in chains, players or not, neither hurt nor are hurt. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onAttack(LivingAttackEvent event) {
        if (TRIALS.isEmpty()) return;
        var src = event.getSource();
        if (src.getEntity() instanceof GemCopy c && !event.getEntity().getUUID().equals(c.owner())) {
            event.setCanceled(true);
            return;
        }
        if (src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (bound(event.getEntity()) || bound(src.getEntity())) {
            event.setCanceled(true);
            return;
        }
        for (Trial t : TRIALS.values()) {
            if (t.held.containsKey(event.getEntity().getUUID()) || (src.getEntity() != null && t.held.containsKey(src.getEntity().getUUID()))) {
                event.setCanceled(true);
                return;
            }
        }
    }

    // ------------------------------------------------------------------ where

    private static List<UUID> participants(Trial t) {
        List<UUID> out = new ArrayList<>(t.held.keySet());
        if (t.duelist != null) out.add(t.duelist);
        return out;
    }

    private static ServerPlayer player(Trial t, UUID id) {
        if (id == null) return null;
        Player p = t.level.getPlayerByUUID(id);
        return p instanceof ServerPlayer sp && sp.isAlive() && !sp.isSpectator() && sp.distanceToSqr(t.centre) < 80 * 80 ? sp : null;
    }

    /**
     * A place in the ring, LIFT over the floor, drawn in until it is in the arena: the air free, nothing between it and him (else a wall is,
     * and it was outside), and the arena's own floor under it (not a drop past its edge).
     */
    private static Vec3 spot(ServerLevel level, Vec3 centre, Vec3 hover, double ang) {
        for (double r = RING; r >= 3; r -= 1) {
            Vec3 at = centre.add(Math.cos(ang) * r, LIFT, Math.sin(ang) * r);
            if (free(level, at) && inArena(level, centre, hover, at)) return at;
        }
        return centre.add(0, LIFT, 0);
    }

    /**
     * The floor at {@code at}, or the nearest within 5 of it, where a body can stand ({@link #safe}: firm, and not one of the Lair's trap
     * hives over its lava) in the arena; else the same around {@code fallback}; else {@code fallback}.
     */
    private static Vec3 clear(ServerLevel level, Vec3 at, Vec3 fallback, Vec3 hover) {
        Vec3 g = near(level, at, 5, p -> inArena(level, fallback, hover, p.add(0, 1, 0)));
        if (g == null) g = near(level, fallback, 6, p -> inArena(level, fallback, hover, p.add(0, 1, 0)));
        return g == null ? fallback : g;
    }

    /** The floor nearest {@code at} (within {@code r} across, ring by ring) where a body stands {@link #safe}ly and {@code ok} holds, or null. */
    public static Vec3 near(ServerLevel level, Vec3 at, int r, java.util.function.Predicate<Vec3> ok) {
        for (int ring = 0; ring <= r; ring++) {
            Vec3 best = null;
            double bd = Double.MAX_VALUE;
            for (int dx = -ring; dx <= ring; dx++)
                for (int dz = -ring; dz <= ring; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
                    Vec3 g = ground(level, at.add(dx, 2, dz));
                    BlockPos feet = BlockPos.containing(g);
                    Vec3 stand = new Vec3(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5);
                    if (Math.abs(stand.y - at.y) > 4 || !safe(level, feet) || !ok.test(stand)) continue;
                    double d = stand.distanceToSqr(at);
                    if (d < bd) {
                        bd = d;
                        best = stand;
                    }
                }
            if (best != null) return best;
        }
        return null;
    }

    /**
     * Can a body stand at {@code feet}: room for it, on the full top of a block that does nothing (blackstone, glass...): not one with a
     * block entity (the Lair's trap hives open under a player into the lava below them), not a fluid, fire, magma or a block that falls.
     */
    public static boolean safe(ServerLevel level, BlockPos feet) {
        BlockPos below = feet.below();
        var under = level.getBlockState(below);
        if (under.hasBlockEntity() || !under.getFluidState().isEmpty() || under.is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)
                || under.is(net.minecraft.tags.BlockTags.FIRE) || under.is(net.minecraft.tags.BlockTags.CAMPFIRES)
                || under.getBlock() instanceof net.minecraft.world.level.block.FallingBlock || !under.isFaceSturdy(level, below, net.minecraft.core.Direction.UP)) return false;
        if (!level.getFluidState(feet).isEmpty() || !level.getFluidState(feet.above()).isEmpty()) return false;
        return free(level, new Vec3(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5));
    }

    /** Is {@code at} in his arena: seen from where he hangs with no block between, over a floor within 3 of the arena's own? */
    private static boolean inArena(ServerLevel level, Vec3 centre, Vec3 hover, Vec3 at) {
        var hit = level.clip(new net.minecraft.world.level.ClipContext(hover, at.add(0, 0.9, 0), net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, null));
        if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) return false;
        return Math.abs(ground(level, at).y - centre.y) <= 3;
    }

    private static boolean free(ServerLevel level, Vec3 at) {
        return level.noCollision(net.minecraft.world.entity.EntityType.PLAYER.getDimensions().makeBoundingBox(at).inflate(0.2, 0, 0.2));
    }

    /** The floor under {@code p} (he fights in the air; the trial is on the ground below him). */
    private static Vec3 ground(ServerLevel level, Vec3 p) {
        BlockPos b = BlockPos.containing(p);
        for (int i = 0; i < 32 && level.isEmptyBlock(b.below()) && b.getY() > level.getMinBuildHeight(); i++) b = b.below();
        return new Vec3(p.x, b.getY(), p.z);
    }
}
