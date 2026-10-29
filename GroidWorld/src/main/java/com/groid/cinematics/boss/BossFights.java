package com.groid.cinematics.boss;

import com.groid.cine.scene.ActiveScene;
import com.groid.cine.scene.SceneManager;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.caps.DamageCaps;
import com.groid.cinematics.core.command.BossReset;
import com.groid.cinematics.solo.SoloBoard;
import com.groid.cinematics.trophy.TrophyRewards;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Boss fights as they happen, for every mob in the groid boss tags ({@link BossRoster}). A fight starts with the first health a player takes off
 * the boss and runs on the wall clock until it dies, however long the fighters spend healing or away. Health is counted where every loss ends
 * ({@code LivingEntity.setHealth}, the damage caps' mixin calls {@link #health}), after armor and the caps, so a boss whose mod skips Forge's damage
 * events is counted the same; a loss goes to the player who hit it that tick (or the tick before: melee, arrows, pets, their own fire), else to the
 * world if something hurt it, else to nobody. The fight rides on the boss's own saved data, so a boss that unloads keeps it.
 * <p>
 * A fight is <b>abandoned</b> when nobody has been near it for {@code goneSeconds}: no living player within {@code awayBlocks} of the boss or of
 * where the fight started, and no fighter who died in the last {@code deathGraceSeconds} (on the way back). Or when nobody has fought it for
 * {@code abandonMinutes} (hurt it, struck or shot at it or its end crystals, been hit by it) and no fighter is beside it. While a scene plays
 * for anyone there the clocks stand still. It is logged as abandoned, the boss is put back at full health with its stats as the pack
 * gives them ({@link BossFix}; a boss with its own reset, {@link BossReset}), and its fighters see "Fight Abandoned".
 * <p>
 * A kill is given only once the boss is really dead: its death event held (it runs last, so a death another handler cancels is none), the body gone
 * at 0 health with no next form come into being nearby, and the scene showing its death over. Then it is logged in {@link BossLedger}, announced,
 * and handed to the solo board and the trophies.
 */
public final class BossFights {
    private static final String TAG = "GroidFight", DONE = "GroidFightDone";
    private static final Map<LivingEntity, Fight> LIVE = new HashMap<>();
    /** Who hurt each boss last, and at what game tick. */
    private static final Map<LivingEntity, Blow> BLOW = new HashMap<>();
    private static final List<Handoff> HANDOFF = new ArrayList<>();
    private static BossLedger ledger = new BossLedger();
    private static Path dir;
    /** Set while this mod heals or re-stats a boss itself: those changes are no one's damage and no healing. */
    private static boolean quiet;

    private record Blow(@Nullable ServerPlayer by, long tick) {}

    /** A boss form that died into its next one: the fight waits a few seconds for the next form to appear nearby. */
    private record Handoff(Fight fight, String dim, Vec3 at, long until) {}

    /**
     * A boss whose death event fired (game time {@code at}; {@code fell}, the last time it still stood above 0 health): the kill is given only once it is
     * really gone (its death over), or dropped if it got back up.
     */
    private record Dying(Fight fight, @Nullable UUID finisher, long at, long fell) {}

    private static final Map<LivingEntity, Dying> DYING = new HashMap<>();
    /** How long a boss lying at 0 health may take to be gone before the kill is given anyway, unless a scene is still showing its death (ticks). */
    private static final long DEATH_TICKS = 600;
    /** How long a boss marked dead but standing (the dragon flown to its portal at 1 health) is waited for before it counts as back up (ticks). */
    private static final long STANDING_TICKS = 2400;
    /** The longest a kill waits for the scene showing the death to end (ticks). */
    private static final long SCENE_TICKS = 6000;
    /** {@code LivingEntity.dead}: set by {@code die}, and kept while a death of the mob's own plays out at more than 0 health. */
    @Nullable private static java.lang.reflect.Field dead;

    public static final BossLedger.Catalogue CATALOGUE = new BossLedger.Catalogue() {
        @Override
        public int tier(String boss) {
            return BossRoster.tier(boss);
        }

        @Override
        public String name(String boss) {
            return BossRoster.name(boss);
        }
    };

    private BossFights() {}

    public static BossLedger ledger() {
        return ledger;
    }

    // ------------------------------------------------------------------ the ledger on disk

    @SubscribeEvent
    public static void started(ServerStartedEvent e) {
        dir = FMLPaths.GAMEDIR.get().resolve(CineConfig.BOSS_DIR.get());
        BossLedger.legacyTimes = CineConfig.LEGACY_TIMES.get();
        boolean fresh = !java.nio.file.Files.exists(dir.resolve("fights.json"));
        ledger = BossLedger.open(dir, FMLPaths.GAMEDIR.get().resolve("kubejs").resolve("exported"));
        LIVE.clear();
        BLOW.clear();
        HANDOFF.clear();
        DYING.clear();
        GONE.clear();
        if (fresh) ledger.save(dir, CATALOGUE, true);                                                   // migrated: never read the old files again
        Path js = FMLPaths.GAMEDIR.get().resolve("kubejs").resolve("server_scripts").resolve("boss_rewards.js");
        if (java.nio.file.Files.exists(js))
            GroidCinematics.LOG.error("[bosses] {} is still installed: it and this mod both count boss kills, so every kill is counted twice. Retire it (kubejs/_retired_scripts).", js);
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent e) {
        MinecraftServer server = e.getServer();                                                       // kills still waiting on a death scene are given now, not lost
        DYING.forEach((b, d) -> {
            if (b.getHealth() <= 0) GONE.add(new Gone(b, d.fight, d.finisher, true, d.at, b.level().dimension(), b.position(), 0));
        });
        for (Gone g : GONE) if (g.dead) kill(g.boss, g.fight, g.finisher == null ? null : server.getPlayerList().getPlayer(g.finisher));
        DYING.clear();
        GONE.clear();
        LIVE.forEach((b, f) -> b.getPersistentData().put(TAG, f.save()));
        if (dir != null) ledger.save(dir, CATALOGUE, true);
    }

    public static void save() {
        if (dir != null) ledger.save(dir, CATALOGUE, false);
    }

    // ------------------------------------------------------------------ who is hurting it

    /** The player behind a blow: the attacker, or whoever owns the arrow, the pet or the fangs. */
    @Nullable
    static ServerPlayer player(@Nullable Entity e) {
        for (int i = 0; i < 4 && e != null; i++) {
            if (e instanceof ServerPlayer p) return p;
            if (e instanceof Projectile pr) e = pr.getOwner();
            else if (e instanceof OwnableEntity o) e = o.getOwner();
            else if (e instanceof TraceableEntity t) e = t.getOwner();
            else return null;
        }
        return null;
    }

    @Nullable
    static ServerPlayer player(DamageSource s) {
        ServerPlayer p = player(s.getEntity());
        return p != null ? p : player(s.getDirectEntity());
    }

    private static void blow(LivingEntity boss, @Nullable ServerPlayer by) {
        if (!boss.level().isClientSide && BossRoster.tracked(boss.getType())) BLOW.put(boss, new Blow(by, boss.level().getGameTime()));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void attacked(LivingAttackEvent e) {
        ServerPlayer p = player(e.getSource());
        blow(e.getEntity(), p);
        if (p != null) struck(e.getEntity());
        if (e.getEntity() instanceof ServerPlayer hurt && e.getSource().getEntity() instanceof LivingEntity boss) {
            Fight f = LIVE.get(boss);                                                                 // the boss striking one of its fighters
            if (f != null && f.of(hurt.getUUID()) != null) f.lastHit = System.currentTimeMillis();
        }
    }

    /**
     * A player struck at a fought boss, or at what keeps one alive (an end crystal near the dragon), whether or not it took health off: the fight
     * is still going on, so it is not abandoned for want of hits (the dragon shrugs off arrows while perched, and its crystals take minutes).
     */
    private static void struck(@Nullable Entity target) {
        if (target instanceof PartEntity<?> part) target = part.getParent();
        if (target == null || target.level().isClientSide) return;
        long now = System.currentTimeMillis();
        if (target instanceof LivingEntity l) {
            Fight f = LIVE.get(l);
            if (f != null) f.lastHit = now;
        } else if (target instanceof EndCrystal crystal) {
            double away = CineConfig.AWAY_BLOCKS.get();
            LIVE.forEach((boss, f) -> {
                if (boss.level() == crystal.level() && boss.distanceTo(crystal) <= away) f.lastHit = now;
            });
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hurt(LivingHurtEvent e) {
        ServerPlayer p = player(e.getSource());
        Blow b = BLOW.get(e.getEntity());
        if (p != null || b == null || b.by == null || b.tick != e.getEntity().level().getGameTime()) blow(e.getEntity(), p);
    }

    /** Melee, for the bosses that never fire Forge's damage events. */
    @SubscribeEvent
    public static void swung(AttackEntityEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (e.getTarget() instanceof LivingEntity l) blow(l, p);
        struck(e.getTarget());
    }

    @SubscribeEvent
    public static void shot(ProjectileImpactEvent e) {
        if (e.getRayTraceResult() instanceof EntityHitResult r) {
            ServerPlayer p = player(e.getProjectile());
            if (p == null) return;
            if (r.getEntity() instanceof LivingEntity l) blow(l, p);
            struck(r.getEntity());
        }
    }

    // ------------------------------------------------------------------ health: called by the setHealth mixin, after the damage caps

    public static void health(LivingEntity boss, float next) {
        if (quiet || boss.level().isClientSide || !BossRoster.tracked(boss.getType()) || boss.tickCount <= 0 || !boss.isAddedToWorld()) return;
        float now = boss.getHealth();
        float to = Math.max(0, Math.min(next, boss.getMaxHealth()));
        if (to == now) return;
        Fight f = LIVE.get(boss);
        if (to > now) {
            if (f != null) f.healed += to - now;
            return;
        }
        double lost = now - to;
        long tick = boss.level().getGameTime();
        Blow b = BLOW.get(boss);
        ServerPlayer by = b != null && tick - b.tick <= 1 ? b.by : null;
        if (by == null && boss.getLastHurtByMob() instanceof ServerPlayer p && boss.getLastHurtByMobTimestamp() >= boss.tickCount - 1) by = p;
        if (by != null) {
            if (f == null) f = start(boss);
            Fight.Hit h = f.hit(by.getUUID(), by.getGameProfile().getName());
            h.damage += lost;
            if (b == null || b.tick != h.lastTick) h.blows++;
            h.lastTick = b == null ? tick : b.tick;
            f.lastHit = System.currentTimeMillis();
            f.goneSince = 0;
        } else if (f != null && b != null && tick - b.tick <= 1) f.env += lost;                         // hurt by something no player owns
        if (f != null) f.dirty = true;
    }

    private static Fight start(LivingEntity boss) {
        Fight f = null;
        for (Iterator<Handoff> it = HANDOFF.iterator(); it.hasNext(); ) {
            Handoff h = it.next();
            if (h.dim.equals(boss.level().dimension().location().toString()) && h.at.distanceTo(boss.position()) < 48) {
                f = h.fight;                                                                          // the next form of the boss fought a moment ago
                it.remove();
                break;
            }
        }
        if (f == null) f = new Fight(BossRoster.id(boss.getType()), System.currentTimeMillis());
        f.boss = BossRoster.id(boss.getType());
        f.maxHealth = Math.max(f.maxHealth, boss.getMaxHealth());
        LIVE.put(boss, f);
        return f;
    }

    @Nullable
    public static Fight live(LivingEntity boss) {
        return LIVE.get(boss);
    }

    public static Map<LivingEntity, Fight> live() {
        return java.util.Collections.unmodifiableMap(LIVE);
    }

    // ------------------------------------------------------------------ a boss coming and going with its chunk

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof LivingEntity l) || !BossRoster.tracked(l.getType())) return;
        CompoundTag t = l.getPersistentData();
        if (t.contains(TAG)) {
            Fight f = Fight.load(t.getCompound(TAG));
            if (f.boss.equals(BossRoster.id(l.getType())) || l.getType().is(BossRoster.PHASES) || f.boss.isEmpty()) LIVE.put(l, f);
        }
    }

    @SubscribeEvent
    public static void leave(EntityLeaveLevelEvent e) {
        if (e.getLevel().isClientSide || !(e.getEntity() instanceof LivingEntity l)) return;
        BLOW.remove(l);
        Fight f = LIVE.remove(l);
        if (f == null) return;
        Entity.RemovalReason why = l.getRemovalReason();
        if (why == null || !why.shouldDestroy()) {                                                    // unloaded, or off to another dimension
            l.getPersistentData().put(TAG, f.save());
            return;
        }
        if (l.getPersistentData().getBoolean(DONE)) return;
        if (l.getType().is(BossRoster.SCRIPTED) && l.getHealth() <= 0.11F) kill(l, f, null);
        else if (l.getType().is(BossRoster.PHASES)) handoff(l, f);
        else if (why == Entity.RemovalReason.KILLED && l.getHealth() <= 0) {                           // died with no death event (its own die: the Chaos Spawner)
            f.end = System.currentTimeMillis();
            long now = l.level().getGameTime();
            GONE.add(new Gone(l, f, null, true, now, l.level().dimension(), l.position(), now + SUCCESSOR_TICKS));
        } else GroidCinematics.LOG.info("[bosses] {} was removed mid-fight ({}): the fight is dropped", f.boss, why);
    }

    private static void handoff(LivingEntity l, Fight f) {
        HANDOFF.add(new Handoff(f, l.level().dimension().location().toString(), l.position(), l.level().getGameTime() + 100));
    }

    // ------------------------------------------------------------------ deaths

    /**
     * A tracked boss dies only when its health is gone. A death called on one still above 0 is refused: a weapon's execute or a script that set its
     * health to 0 which the damage caps held, then called {@code die}. Let through, its death scene played and it stood up alive after (Tremorzilla,
     * 2026-10-29). A boss's own scripted death sets its health {@link DamageCaps#uncapped} first.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void refuse(LivingDeathEvent e) {
        LivingEntity l = e.getEntity();
        if (l.level().isClientSide || l instanceof Player || DamageCaps.scripted() || !BossRoster.tracked(l.getType()) || !(l.getHealth() > 0)) return;
        e.setCanceled(true);
        GroidCinematics.LOG.info("[bosses] {} was told to die with {} hp left ({}): refused", BossRoster.id(l.getType()), l.getHealth(), e.getSource().getMsgId());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void died(LivingDeathEvent e) {
        if (e.isCanceled() || e.getEntity().level().isClientSide) return;
        LivingEntity l = e.getEntity();
        if (l instanceof ServerPlayer p) {
            for (Fight f : LIVE.values()) {
                Fight.Hit h = f.of(p.getUUID());
                if (h != null) {
                    h.deaths++;
                    h.diedAt = System.currentTimeMillis();
                    f.dirty = true;
                }
            }
            return;
        }
        if (!BossRoster.tracked(l.getType())) return;
        Fight f = LIVE.remove(l);
        if (f == null) return;                                                                        // no player ever hurt it: not a fight
        if (l.getType().is(BossRoster.PHASES)) {
            l.getPersistentData().remove(TAG);
            handoff(l, f);
            return;
        }
        f.end = System.currentTimeMillis();                                                           // the fight ends at the blow, not when the body is gone
        ServerPlayer by = player(e.getSource());
        long now = l.level().getGameTime();
        DYING.put(l, new Dying(f, by == null ? null : by.getUUID(), now, now));
    }

    /** A boss that is gone ({@code dead}: with 0 health): a kill only if nothing of its fight is left standing nearby (a boss can die into its next form). */
    private record Gone(LivingEntity boss, Fight fight, @Nullable UUID finisher, boolean dead, long died,
                        net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, Vec3 at, long until) {}

    private static final List<Gone> GONE = new ArrayList<>();
    /** How long a vanished boss is watched for a successor (ticks). */
    private static final long SUCCESSOR_TICKS = 100;

    /**
     * Every tick. A boss is killed only when it is really dead: gone from the world with 0 health, no tracked boss come into being within 48 blocks since
     * it fell to carry on (its next form, a transformation; a boss that was there already is a fight of its own), and no scene still showing its death.
     * A boss that got back up keeps its fight (one marked dead but standing, as the dragon on its way to the portal, is waited for); one removed while
     * still alive (unloaded, swapped for another entity) is handed to its successor, never rewarded.
     */
    @SubscribeEvent
    public static void dying(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || DYING.isEmpty() && GONE.isEmpty()) return;
        MinecraftServer server = e.getServer();
        for (var en : new ArrayList<>(DYING.entrySet())) {
            LivingEntity l = en.getKey();
            Dying d = en.getValue();
            long now = l.level().getGameTime();
            if (!l.isRemoved()) {
                if (l.getHealth() > 0) {
                    if (!down(l) || now - d.at >= STANDING_TICKS && !onScreen(l, d.fight, server)) {      // got back up: still the same fight
                        DYING.remove(l);
                        d.fight.end = 0;
                        LIVE.put(l, d.fight);
                        GroidCinematics.LOG.info("[bosses] {} got back up with {} hp: the fight goes on", d.fight.boss, l.getHealth());
                    } else DYING.put(l, new Dying(d.fight, d.finisher, d.at, now));                      // marked dead, still standing: its own death goes on
                    continue;
                }
                if (now - d.fell < DEATH_TICKS || now - d.fell < SCENE_TICKS && onScreen(l, d.fight, server)) continue;   // its death animation, its death scene
            }
            DYING.remove(l);
            boolean dead = l.getHealth() <= 0;
            if (!dead) {                                                                              // removed alive: not a death
                d.fight.end = 0;
                GroidCinematics.LOG.info("[bosses] {} was removed with {} hp: not a kill, looking for its next form", d.fight.boss, l.getHealth());
            }
            GONE.add(new Gone(l, d.fight, dead ? d.finisher : null, dead, d.at, l.level().dimension(), l.position(), now + SUCCESSOR_TICKS));
        }
        for (Iterator<Gone> it = GONE.iterator(); it.hasNext(); ) {
            Gone g = it.next();
            net.minecraft.server.level.ServerLevel level = server.getLevel(g.dim);
            if (level == null) { it.remove(); continue; }
            long now = level.getGameTime(), since = now - g.died;
            if (now < g.until) {
                var next = level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(g.at, g.at).inflate(48),
                        o -> o != g.boss && o.isAlive() && o.getHealth() > 0 && o.tickCount <= since + 40 && BossRoster.tracked(o.getType())
                                && !LIVE.containsKey(o) && !DYING.containsKey(o) && !o.getPersistentData().getBoolean(DONE));
                if (!next.isEmpty()) {
                    LivingEntity n = next.get(0);
                    g.fight.boss = BossRoster.id(n.getType());
                    g.fight.end = 0;
                    LIVE.put(n, g.fight);
                    GroidCinematics.LOG.info("[bosses] {} carried on as {}: not a kill", g.boss.getType(), g.fight.boss);
                    it.remove();
                }
                continue;
            }
            if (!g.dead) {                                                                            // vanished alive and nothing took over: dropped, never rewarded
                it.remove();
                GroidCinematics.LOG.info("[bosses] {} vanished with {} hp and no next form: the fight is dropped", g.fight.boss, g.boss.getHealth());
                continue;
            }
            if (since < SCENE_TICKS && onScreen(g.boss, g.fight, server)) continue;                    // the kill waits for its death scene to end
            it.remove();
            ServerPlayer by = g.finisher == null ? null : server.getPlayerList().getPlayer(g.finisher);
            kill(g.boss, g.fight, by);
        }
    }

    /** Its death is decided: no health left, or marked dead by {@code die} while a death of its own plays out above 0 health (the dragon's flight home). */
    private static boolean down(LivingEntity l) {
        return l.isDeadOrDying() || fell(l);
    }

    /**
     * Its death went through ({@code die} ran and was not cancelled). For the death scenes: 0 health alone is no death (Legendary Monsters reads a
     * boss's health as its max less the damage taken, so the Possessed Paladin read 0 whenever his max health dipped, and his death scene played
     * while he fought on).
     */
    public static boolean fell(LivingEntity l) {
        try {
            if (dead == null) dead = ObfuscationReflectionHelper.findField(LivingEntity.class, "f_20890_");
            return dead.getBoolean(l);
        } catch (RuntimeException | IllegalAccessException x) {
            return l.isDeadOrDying();
        }
    }

    /** A scene plays on this boss (it is the subject) or for anyone at hand (a fighter, or a player by it): its death is still being shown. */
    private static boolean onScreen(LivingEntity boss, Fight f, MinecraftServer server) {
        for (ActiveScene s : SceneManager.active()) if (s.level == boss.level() && s.subjectId() == boss.getId()) return true;
        double away = CineConfig.AWAY_BLOCKS.get();
        for (ServerPlayer p : server.getPlayerList().getPlayers())
            if (p.level() == boss.level() && (f.of(p.getUUID()) != null || p.distanceTo(boss) <= away) && SceneManager.watching(p)) return true;
        return false;
    }

    /** Between its death and its kill being given (its death animation, its death scene). */
    public static boolean ending(LivingEntity boss) {
        return DYING.containsKey(boss);
    }

    private static void kill(LivingEntity l, Fight f, @Nullable ServerPlayer finisher) {
        CompoundTag t = l.getPersistentData();
        if (t.getBoolean(DONE)) return;
        t.putBoolean(DONE, true);
        t.remove(TAG);
        LIVE.remove(l);
        BLOW.remove(l);
        MinecraftServer server = l.getServer();
        if (finisher == null && l.getKillCredit() instanceof ServerPlayer p) finisher = p;
        if (finisher != null) {
            f.hit(finisher.getUUID(), finisher.getGameProfile().getName());
            f.finisher = finisher.getGameProfile().getName();
            f.weapon = BuiltInRegistries.ITEM.getKey(finisher.getMainHandItem().getItem()).toString();
        } else {
            List<Fight.Hit> r = f.ranked();
            if (!r.isEmpty()) f.finisher = r.get(0).name;
        }
        if (f.end == 0) f.end = System.currentTimeMillis();
        f.killed = true;
        f.maxHealth = Math.max(f.maxHealth, l.getMaxHealth());
        if (BossRules.fighters(f).isEmpty()) return;                                                  // only tickled: nothing to record
        BossLedger.Summary before = ledger.summary(CATALOGUE);
        if (server != null) {
            if (BossRoster.tier(f.boss) > 0) SoloBoard.newFight(server, f);
            announce(server, f, before);
            TrophyRewards.award(server, f);
        }
        ledger.add(f);
        save();
        if (server != null && BossRoster.tier(f.boss) > 0) com.groid.cinematics.board.Rivalry.after(server, f, before);
        GroidCinematics.LOG.info("[bosses] {} killed in {} by {}", f.boss, SoloBoard.time(f.ms()),
                String.join(", ", BossRules.credited(f).stream().map(h -> h.name).toList()));
    }

    /** "[a, b] killed Boss", in the boss's tier colour (bold from Greater up, rainbow for Mythic); a solo says so. */
    private static void announce(MinecraftServer server, Fight f, BossLedger.Summary before) {
        int tier = BossRoster.tier(f.boss);
        List<Fight.Hit> fighters = BossRules.fighters(f);
        List<String> names = fighters.stream().map(h -> h.name).toList();
        BossLedger.BossSum had = before.bosses().get(f.boss);
        boolean allFirst = tier > 0;
        for (Fight.Hit h : fighters) if (had != null && had.players.containsKey(h.id) && had.players.get(h.id).kills + had.players.get(h.id).assists > 0) allFirst = false;
        MutableComponent line = Component.literal("[").withStyle(ChatFormatting.DARK_GRAY).append(tiered(String.join(", ", names), tier))
                .append(Component.literal("] ").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(" killed ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(BossRoster.name(f.boss)).withStyle(ChatFormatting.WHITE))
                .append(Component.literal(allFirst ? " for the first time" : "").withStyle(ChatFormatting.GRAY));
        if (tier >= 2) line = line.withStyle(ChatFormatting.BOLD);
        server.getPlayerList().broadcastSystemMessage(line, false);
        if (tier > 0 && BossRules.solo(f))
            server.getPlayerList().broadcastSystemMessage(Component.literal("★ " + f.finisher + " soloed " + BossRoster.name(f.boss) + " in " + SoloBoard.time(f.ms()))
                    .withStyle(ChatFormatting.GOLD), false);
    }

    private static MutableComponent tiered(String s, int tier) {
        if (tier < 5) return Component.literal(s).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(tier == 1 ? 0xAAAAAA : BossRoster.COLOR[Math.max(0, tier)])));
        ChatFormatting[] rainbow = {ChatFormatting.RED, ChatFormatting.GOLD, ChatFormatting.YELLOW, ChatFormatting.GREEN, ChatFormatting.AQUA, ChatFormatting.LIGHT_PURPLE};
        MutableComponent out = Component.empty();
        for (int i = 0; i < s.length(); i++) out.append(Component.literal(String.valueOf(s.charAt(i))).withStyle(rainbow[i % rainbow.length]));
        return out;
    }

    // ------------------------------------------------------------------ once a second: saving, Skor's statue, abandonment

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 20 != 0) return;
        MinecraftServer server = e.getServer();
        long now = System.currentTimeMillis();
        HANDOFF.removeIf(h -> server.overworld().getGameTime() > h.until && log(h));
        BLOW.keySet().removeIf(Entity::isRemoved);
        long timeout = CineConfig.ABANDON_MINUTES.get() * 60_000L, grace = CineConfig.GONE_SECONDS.get() * 1000L;
        long deathGrace = CineConfig.DEATH_GRACE_SECONDS.get() * 1000L;
        double away = CineConfig.AWAY_BLOCKS.get();
        for (var en : new ArrayList<>(LIVE.entrySet())) {
            LivingEntity boss = en.getKey();
            Fight f = en.getValue();
            if (boss.isRemoved()) continue;
            if (boss.getType().is(BossRoster.SCRIPTED) && boss.getHealth() > 0 && boss.getHealth() <= 0.11F
                    && boss instanceof net.minecraft.world.entity.Mob m && m.isNoAi()) {                    // Skor's statue: his death that never fires
                kill(boss, f, null);
                continue;
            }
            if (!boss.isAlive()) continue;
            if (f.anchor == null) f.anchor = boss.position();
            // here: anyone alive by the boss or where the fight started, or a fighter who died lately (on the way back)
            boolean here = false, beside = false, scene = false;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (p.isSpectator() || p.level() != boss.level()) continue;
                boolean near = p.distanceTo(boss) <= away;
                if (com.groid.cine.scene.SceneManager.watching(p) && (near || f.of(p.getUUID()) != null)) scene = true;
                if (!p.isAlive()) continue;
                if (near || p.position().distanceTo(f.anchor) <= away) here = true;
                if (near && f.of(p.getUUID()) != null) beside = true;
            }
            for (Fight.Hit h : f.hits) if (h.diedAt > 0 && now - h.diedAt < deathGrace) here = true;
            if (scene) {                                                                              // a cutscene: the clocks stand still
                f.lastHit = now;
                f.goneSince = 0;
            }
            if (now - f.lastHit > timeout && !beside) {
                abandon(boss, f, "Nobody has fought it for " + CineConfig.ABANDON_MINUTES.get() + " minutes");
                continue;
            }
            if (here) f.goneSince = 0;
            else if (f.goneSince == 0) f.goneSince = now;
            else if (now - f.goneSince >= grace) {
                abandon(boss, f, "Everyone fell or left");
                continue;
            }
            com.groid.cinematics.board.Rivalry.pace(server, boss, f);
            if (f.dirty) {
                boss.getPersistentData().put(TAG, f.save());
                f.dirty = false;
            }
        }
    }

    private static boolean log(Handoff h) {
        GroidCinematics.LOG.info("[bosses] {} never came back after its phase ended: the fight is dropped", h.fight.boss);
        return true;
    }

    /** The fight ends with nobody's kill: it is logged as abandoned, the boss is put back whole, and every fighter is told. */
    public static void abandon(LivingEntity boss, Fight f, String why) {
        LIVE.remove(boss);
        BLOW.remove(boss);
        boss.getPersistentData().remove(TAG);
        f.end = System.currentTimeMillis();
        f.killed = false;
        ledger.add(f);
        save();
        quiet = true;
        try {
            if (!BossReset.resetKnown(boss)) BossFix.restore(boss);
        } finally {
            quiet = false;
        }
        MinecraftServer server = boss.getServer();
        if (server != null) for (Fight.Hit h : f.hits) {
            ServerPlayer p = server.getPlayerList().getPlayer(h.id);
            if (p == null) continue;
            p.connection.send(new ClientboundSetTitlesAnimationPacket(8, 60, 20));
            p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(BossRoster.name(f.boss) + " • " + why).withStyle(ChatFormatting.GRAY)));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("Fight Abandoned").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)));
        }
        GroidCinematics.LOG.info("[bosses] {} fight abandoned after {} ({}); healed to full", f.boss, SoloBoard.time(f.ms()), why);
    }

    /** For this mod's own heals and stat fixes, which are nobody's fight. */
    public static void quietly(Runnable r) {
        boolean was = quiet;
        quiet = true;
        try {
            r.run();
        } finally {
            quiet = was;
        }
    }

    /** Every boss with a fight going on, for the gates' and commands' use: player uuid in the fight. */
    public static boolean fighting(UUID player) {
        for (Fight f : LIVE.values()) if (f.of(player) != null) return true;
        return false;
    }
}
