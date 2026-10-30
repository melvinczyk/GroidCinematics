package com.groid.cinematics.compat.azazel;

import com.benji.netherman.NetherExp;
import com.benji.netherman.entity.AzazelEntity;
import com.benji.netherman.entity.AzazelSpikeEntity;
import com.benji.netherman.entity.AzazelSpikesProjectileEntity;
import com.benji.netherman.entity.StatueBossunitEntity;
import com.benji.netherman.entity.StatueEntity;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.PacketDistributor;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The Divine Chariot's fight, harder (the mod's own is a Chariot that prays while his statues are killed). Azazel taught the world to
 * condense power and he fights with it, so he strikes himself, always shown on the floor or in the air first, and never in words (the
 * Wisp already talks; nothing here prints to the screen). Health and damage numbers are the server's (kubejs), not ours.
 * <ul>
 * <li><b>Phase 0</b>: <i>Gilded Judgment</i> (rings close under each player, a pillar follows), <i>Wing Wake</i> (a ring across the
 *     floor, jump it), <i>Kneel</i> (the glow under you holds you down if you stay). His statues, left alive, feed him.</li>
 * <li><b>Mask Cracks</b>: <i>Condense</i> (a pull, then a blast), <i>Chains</i> (a player tethered and dragged in, anchored to a statue
 *     beside them: kill it to break free), <i>Gilded Ground</i> (gold fire left burning; the floor shrinks), the optional <i>Tithe</i>
 *     (a blow that wears the armour it hits).</li>
 * <li><b>Mask Falls</b>: shorter rests, more of everything, and <i>Apotheosis</i>: a long gathering fed by three statues; break line of
 *     sight, be far, or kill every statue to stop it, or take most of your life.</li>
 * <li>A wave of statues at each phase. He is ward-shielded while any stand. If no one hurts him for a while he enrages.</li>
 * </ul>
 * Particles are vanilla dust (no textures of ours); the mod's own effects could replace them later.
 */
public final class AzazelFight {
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1F, 0.78F, 0.2F), 1.5F);
    private static final DustParticleOptions BRIGHT = new DustParticleOptions(new Vector3f(1F, 0.95F, 0.6F), 1.1F);
    private static final DustParticleOptions DEEP = new DustParticleOptions(new Vector3f(0.75F, 0.45F, 0.05F), 1.8F);
    /** What one blow of his takes before the phase. */
    private static final float BASE = 11F;
    private static final int[] REST = {130, 95, 45};
    static final double RANGE = 48;
    private static final int STATUE_CAP = 12;
    private static final int[] SUMMON = {900, 700, 520};

    private record Task(long at, Runnable run) {}

    record Zone(Vec3 at, double r, long from, long until) {}

    /** Where a statue fell: it rises again (once, at half health) unless one of you stands in the sigil for two seconds. */
    private static final class Sigil {
        final Vec3 at;
        final long until;
        int held;
        AzazelFx rune;

        Sigil(Vec3 at, long until) {
            this.at = at;
            this.until = until;
        }
    }

    private static final String KEEPER = "GroidGemKeeper", RISEN = "GroidRisen";

    static final class State {
        final List<Task> tasks = new ArrayList<>();
        final List<Zone> zones = new ArrayList<>();
        final List<Sigil> sigils = new ArrayList<>();
        long next, busyUntil, wardCheck, nextGem, nextApo, nextSummon, lastHurt, openUntil;
        int move = -1, lastPhase;
        int apoGen;
        boolean wardUp, keeperUp, enraged;
        /** {@link AzazelWrath}: the weight of the gems he holds now, his floating shield, the last breath, when the congregation and the mirrors come. */
        float stolen;
        long shieldUntil, nextCongregation, nextMirrors, nextDark, nextPillar;
        Vec3 shieldDir = Vec3.ZERO;
        boolean lastBreath;
        final List<MirrorChariot> mirrors = new ArrayList<>();
    }

    private static final Map<AzazelEntity, State> STATES = new WeakHashMap<>();

    /** Dev: no moves of his own choosing (they are forced with {@link #force}). */
    public static boolean manual;

    public static final String[] NAMES = {"judgment", "wake", "kneel", "condense", "chains", "ground", "tithe", "rush", "smite", "cleave", "rain", "gale", "blades", "summon", "apotheosis",
            "quake", "gaze", "volley", "reclaim", "arsenal", "congregation", "mirrors", "halo", "sun", "edict", "pillar"};

    private AzazelFight() {}

    /** Dev: run move {@code name} now on this Chariot (at its phase, or {@code phase} if 0..2). Returns its length in ticks, or -1. */
    public static int force(AzazelEntity a, String name, int phase) {
        if (!(a.level() instanceof ServerLevel level)) return -1;
        int m = java.util.Arrays.asList(NAMES).indexOf(name);
        List<Player> ps = foes(level, a);
        if (m < 0 || ps.isEmpty()) return -1;
        State s = state(a);
        int ph = phase >= 0 ? Math.min(2, phase) : Math.min(2, a.getEntityData().get(AzazelEntity.PHASE_STATE));
        int len = run(level, a, s, ps, ph, m);
        s.busyUntil = level.getGameTime() + len;
        return len;
    }

    static boolean on() {
        return CineConfig.on(CineConfig.AZAZEL_HARD);
    }

    static State state(AzazelEntity a) {
        return STATES.computeIfAbsent(a, k -> new State());
    }

    /** The Chariot acts a move: our clip {@code clip} over {@code ticks} ticks, on every client that can see him. */
    static void anim(AzazelEntity a, String clip, int ticks) {
        CineNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> a), new CineNetwork.FightMove(a.getId(), clip, ticks));
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof AzazelEntity a && !MirrorChariot.isMirror(a) && event.getLevel() instanceof ServerLevel level && on()) {
            AzazelTrial.restore(a);
            State s = state(a);
            s.lastPhase = a.getEntityData().get(AzazelEntity.PHASE_STATE);
            s.lastHurt = level.getGameTime();
        }
    }

    /** Half damage while any of his statues stand; open (a third more) after Apotheosis fails. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof AzazelEntity a) || MirrorChariot.isMirror(a) || !(a.level() instanceof ServerLevel level) || !on()) return;
        if (a.getPersistentData().contains(AzazelDirector.HELD)) return;
        State s = state(a);
        s.lastHurt = level.getGameTime();
        float dmg = event.getAmount();
        if (level.getGameTime() < s.openUntil) dmg *= 1.35F;
        else if (s.wardUp) {
            dmg *= CineConfig.AZAZEL_WARD.get().floatValue() * (s.keeperUp ? 0.6F : 1F);
            if (level.getGameTime() % 4 == 0) level.sendParticles(BRIGHT, a.getX(), a.getY() + 2, a.getZ(), 6, 1.2, 1.4, 1.2, 0);
        }
        event.setAmount(AzazelWrath.hurt(level, a, s, event.getSource(), dmg));
    }

    // ------------------------------------------------------------------ the loop

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || STATES.isEmpty() || !on()) return;
        for (var e : new ArrayList<>(STATES.entrySet())) {
            AzazelEntity a = e.getKey();
            State s = e.getValue();
            if (a.isRemoved() || !a.isAlive() || !(a.level() instanceof ServerLevel level)) {
                STATES.remove(a);
                if (a.level() instanceof ServerLevel gone) AzazelWrath.clear(gone, a, s);
                AzazelPaimonFx.clear(a);
                continue;
            }
            long now = level.getGameTime();
            for (int i = 0; i < s.tasks.size(); ) {
                Task t = s.tasks.get(i);
                if (now >= t.at) {
                    s.tasks.remove(i);
                    t.run.run();
                } else i++;
            }
            tickZones(level, a, s, now);
            tickSigils(level, a, s, now);
            List<LivingEntity> statues = statues(level, a);
            AzazelWrath.tick(level, a, s, now, fighting(a));
            if (now >= s.wardCheck) {
                s.wardCheck = now + 10;
                s.wardUp = !statues.isEmpty();
                s.keeperUp = statues.stream().anyMatch(st -> st.getPersistentData().getBoolean(KEEPER));
            }
            if (!fighting(a)) {
                s.next = Math.max(s.next, now + 60);
                s.zones.clear();
                s.sigils.clear();
                s.tasks.clear();
                s.apoGen++;
                AzazelPaimonFx.clear(a);
                continue;
            }
            int phase = Math.min(2, a.getEntityData().get(AzazelEntity.PHASE_STATE));
            boolean trialDue = AzazelTrial.due(a, phase) && !manual;
            if (phase > s.lastPhase) {
                s.lastPhase = phase;
                if (!trialDue) opened(level, a, s, phase, statues.size());
            }
            // his second phase, however it is reached (a blow past both marks too): his trial first, each of you against yourself, and
            // nothing else until it is over; owed until it has run (no one here yet, or a Chariot saved mid-trial: it waits, then runs)
            if (trialDue) {
                List<Player> fs = foes(level, a);
                if (!fs.isEmpty() && AzazelTrial.start(level, a, fs, () -> {
                    AzazelTrial.done(a);
                    opened(level, a, s, phase, statues(level, a).size());
                })) continue;
            }
            if (now >= s.nextGem) {
                s.nextGem = now + 20;
                feed(level, a, statues);
            }
            List<Player> ps = foes(level, a);
            if (ps.isEmpty()) continue;
            if (manual) continue;
            s.enraged = now - s.lastHurt > 400;
            if (phase >= 2 && !s.lastBreath && a.getHealth() <= a.getMaxHealth() * 0.1F) AzazelWrath.lastBreath(level, a, s);
            // the congregation, from the Mask Cracks; his mirrors, from the Mask Falls
            if (s.nextCongregation == 0) s.nextCongregation = now + 300;
            if (phase >= 1 && now >= s.nextCongregation && now >= s.busyUntil) {
                s.nextCongregation = now + 900 + level.random.nextInt(300);
                s.busyUntil = now + AzazelWrath.congregation(level, a, s, ps, phase);
                s.next = s.busyUntil + 30;
                continue;
            }
            if (phase >= 2 && now >= s.nextMirrors && s.mirrors.isEmpty() && now >= s.busyUntil) {
                s.nextMirrors = now + 1200;
                s.busyUntil = now + AzazelWrath.mirrors(level, a, s, ps);
                s.next = s.busyUntil + 30;
                continue;
            }
            if (s.nextSummon == 0) s.nextSummon = now + 400;
            if (now >= s.nextSummon && now >= s.busyUntil && statues.size() <= 4) {
                s.nextSummon = now + SUMMON[phase] + level.random.nextInt(200);
                s.busyUntil = now + summon(level, a, s, phase, statues.size());
                s.next = s.busyUntil + 30;
                continue;
            }
            // his last breath: the Pillar of Heaven, at once and then every 25 s
            if (s.lastBreath && now >= s.nextPillar && now >= s.busyUntil) {
                s.nextPillar = now + 500;
                s.busyUntil = now + AzazelEdicts.pillar(level, a, s, ps);
                s.next = s.busyUntil + 20;
                continue;
            }
            if (phase >= 2 && now >= s.nextApo && now >= s.busyUntil) {
                s.nextApo = now + (s.lastBreath ? 300 : 520 + level.random.nextInt(200));
                s.busyUntil = now + apotheosis(level, a, s) + 20;
                s.next = s.busyUntil + 40;
                continue;
            }
            if (now < s.next || now < s.busyUntil) continue;
            int len = s.enraged ? judgment(level, a, s, ps, phase) : pick(level, a, s, ps, phase);
            s.busyUntil = now + len;
            s.next = now + len + (s.enraged ? 25 : s.lastBreath ? 10 + level.random.nextInt(12) : REST[phase] + level.random.nextInt(40));
        }
    }

    /** A phase begins: its wave, and his long moves held back a while. */
    private static void opened(ServerLevel level, AzazelEntity a, State s, int phase, int alive) {
        long now = level.getGameTime();
        wave(level, a, s, 3 + 2 * phase, alive);
        s.next = Math.max(s.next, now + 80);
        s.nextApo = now + 400;
        s.nextSummon = now + 500;
    }

    private static boolean fighting(AzazelEntity a) {
        var tag = a.getPersistentData();
        if (tag.contains(AzazelTrial.TAG) || tag.contains(AzazelDirector.HELD) || tag.contains(AzazelDirector.WAITING) || tag.contains(AzazelDirector.DONE) || AzazelDirector.inScene(a)) return false;
        // not his death (9) or his spawn (10); his own attacks are 11 to 14 (they wiped our blows in flight while they were taken for "not fighting")
        int st = a.getEntityData().get(AzazelEntity.ATTACK_STATE);
        return a.getEntityData().get(AzazelEntity.IS_AGGRO) && st != AzazelDirector.DEATH && st != AzazelDirector.SPAWN;
    }

    static List<Player> foes(ServerLevel level, AzazelEntity a) {
        List<Player> out = new ArrayList<>();
        for (Player p : level.players()) {
            if (p.isAlive() && !p.isCreative() && !p.isSpectator() && p.distanceToSqr(a) < RANGE * RANGE) out.add(p);
        }
        return out;
    }

    static List<LivingEntity> statues(ServerLevel level, AzazelEntity a) {
        AABB box = a.getBoundingBox().inflate(RANGE, 24, RANGE);
        List<LivingEntity> out = new ArrayList<>(level.getEntitiesOfClass(StatueEntity.class, box, LivingEntity::isAlive));
        out.addAll(level.getEntitiesOfClass(StatueBossunitEntity.class, box, LivingEntity::isAlive));
        return out;
    }

    /** A Chariot whose fight is on within {@link #RANGE} of {@code at} (for the mod's blows that carry no source), or null. */
    static AzazelEntity fightingNear(ServerLevel level, Vec3 at) {
        for (AzazelEntity c : STATES.keySet()) {
            if (c.isAlive() && c.level() == level && c.distanceToSqr(at) < RANGE * RANGE && fighting(c)) return c;
        }
        return null;
    }

    /** Azazel's own attack damage (the datapack's: 36 plus, with armour shred and pierce on it), more as he weakens. */
    static float damage(AzazelEntity a, int phase) {
        double ad = a.getAttributeValue(Attributes.ATTACK_DAMAGE);
        State s = STATES.get(a);
        float gems = s == null ? 1F : 1F + 0.06F * s.stolen;          // the gems he has taken back (AzazelWrath.reclaim)
        return (float) ((ad > 1 ? ad : BASE) * (0.45 + 0.15 * phase)) * gems;
    }

    private static final int[][] MOVES = {{0, 1, 2, 7, 9, 11, 15, 17, 24}, {0, 1, 2, 3, 4, 5, 7, 8, 9, 10, 11, 12, 15, 16, 17, 18, 19, 22, 24},
            {0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 15, 16, 17, 18, 19, 22, 23, 24}};

    /** Chooses the next move (never the same twice running); returns its length in ticks. */
    private static int pick(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        int[] pool = MOVES[phase];
        int m;
        do {
            m = pool[level.random.nextInt(pool.length)];
        } while (m == s.move);
        s.move = m;
        return run(level, a, s, ps, phase, m);
    }

    private static int run(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase, int m) {
        com.groid.cinematics.GroidCinematics.LOG.info("[azazel] move {} (phase {}), {} foe(s), {} statue(s)", NAMES[m], phase, ps.size(), statues(level, a).size());
        return switch (m) {
            case 0 -> judgment(level, a, s, ps, phase);
            case 1 -> wake(level, a, s, phase);
            case 2 -> kneel(level, a, s, ps, phase);
            case 3 -> condense(level, a, s, phase);
            case 4 -> chains(level, a, s, ps, phase);
            case 5 -> ground(level, a, s, ps, phase);
            case 7 -> rush(level, a, s, ps, phase);
            case 8 -> smite(level, a, s, ps, phase);
            case 9 -> cleave(level, a, s, ps, phase);
            case 10 -> rain(level, a, s, ps, phase);
            case 11 -> gale(level, a, s, phase);
            case 12 -> blades(level, a, s, ps, phase);
            case 13 -> summon(level, a, s, phase, statues(level, a).size());
            case 14 -> apotheosis(level, a, s);
            case 15 -> AzazelWrath.quake(level, a, s, ps, phase);
            case 16 -> AzazelWrath.gaze(level, a, s, ps, phase);
            case 17 -> AzazelWrath.volley(level, a, s, ps, phase);
            case 18 -> {
                int len = AzazelWrath.reclaim(level, a, s, ps, phase);       // no one wears his gems: something else
                yield len > 0 ? len : AzazelWrath.quake(level, a, s, ps, phase);
            }
            case 19 -> AzazelWrath.arsenal(level, a, s, ps, phase);
            case 20 -> AzazelWrath.congregation(level, a, s, ps, phase);
            case 21 -> AzazelWrath.mirrors(level, a, s, ps);
            case 22 -> AzazelEdicts.halo(level, a, s, ps, phase);
            case 23 -> AzazelEdicts.sun(level, a, s, ps, phase);
            case 24 -> AzazelEdicts.edict(level, a, s, ps, phase);
            case 25 -> AzazelEdicts.pillar(level, a, s, ps);
            default -> CineConfig.AZAZEL_TITHE.get() ? tithe(level, a, s, ps, phase) : judgment(level, a, s, ps, phase);
        };
    }

    static AzazelFx fx(ServerLevel level, int kind, Vec3 at, int ticks, float radius, float param, float aim) {
        return AzazelFx.spawn(level, kind, at, ticks, radius, param, aim);
    }

    static float angle(Vec3 dir) {
        return (float) Math.atan2(dir.z, dir.x);
    }

    static void at(State s, long when, Runnable r) {
        s.tasks.add(new Task(when, r));
    }

    // ------------------------------------------------------------------ the statues: waves, and what they feed him

    /** A wave: a rite at each spot, and a Gem-Keeper among them if none stands. */
    private static void wave(ServerLevel level, AzazelEntity a, State s, int n, int alive) {
        level.playSound(null, a.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 5F, 0.5F);
        boolean keeper = statues(level, a).stream().noneMatch(st -> st.getPersistentData().getBoolean(KEEPER));
        for (int i = 0; i < n && alive + i < STATUE_CAP; i++) {
            double ang = Math.PI * 2 * i / n;
            rise(level, s, floor(level, a.position().add(Math.cos(ang) * 11, 0, Math.sin(ang) * 11)), keeper && i == 0, false);
        }
    }

    /**
     * A statue rises: a gold ring closes on the spot for two seconds, then it stands up (untouchable for another second and a half). A
     * Gem-Keeper is the Bossunit, a gold pillar marking it: while it stands his ward is thicker, and its fall opens him.
     */
    private static void rise(ServerLevel level, State s, Vec3 pos, boolean keeper, boolean risen) {
        long now = level.getGameTime();
        level.playSound(null, BlockPos.containing(pos), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 2F, keeper ? 0.5F : 0.9F);
        fx(level, AzazelFx.SIGIL, pos, 40, 2.6F, 0, 0);
        at(s, now + 40, () -> {
            var type = keeper && NetherExp.STATUE_BOSSUNIT.isPresent() ? NetherExp.STATUE_BOSSUNIT.get() : NetherExp.STATUE.isPresent() ? NetherExp.STATUE.get() : null;
            if (type == null) return;
            Entity st = type.create(level);
            if (!(st instanceof LivingEntity le)) return;
            le.setPos(pos.x, pos.y, pos.z);
            if (keeper) le.getPersistentData().putBoolean(KEEPER, true);
            if (risen) le.getPersistentData().putBoolean(RISEN, true);
            le.setInvulnerable(true);
            level.addFreshEntity(le);
            if (risen) le.setHealth(le.getMaxHealth() * 0.5F);
            level.playSound(null, BlockPos.containing(pos), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.5F, 0.6F);
            fx(level, AzazelFx.PILLAR, pos, 18, 1.2F, 8F, 0);
            if (keeper) AzazelFx.follow(level, AzazelFx.MARK, le, AzazelFx.FOREVER, 0, 0);
            at(s, level.getGameTime() + 30, () -> le.setInvulnerable(false));
        });
    }

    /** He calls his statues up between his blows. */
    private static int summon(ServerLevel level, AzazelEntity a, State s, int phase, int alive) {
        anim(a, "f_summon", 80);
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 4F, 0.5F);
        boolean keeper = statues(level, a).stream().noneMatch(st -> st.getPersistentData().getBoolean(KEEPER));
        int n = Math.min(1 + phase + level.random.nextInt(2), STATUE_CAP - alive);
        for (int i = 0; i < n; i++) {
            double ang = level.random.nextDouble() * Math.PI * 2, d = 8 + level.random.nextDouble() * 6;
            rise(level, s, floor(level, a.position().add(Math.cos(ang) * d, 0, Math.sin(ang) * d)), keeper && i == 0, false);
        }
        return 70;
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity v = event.getEntity();
        if (!on() || !(v.level() instanceof ServerLevel level) || !(v instanceof StatueEntity || v instanceof StatueBossunitEntity)) return;
        AzazelEntity a = null;
        for (AzazelEntity c : STATES.keySet()) {
            if (c.isAlive() && c.level() == level && c.distanceToSqr(v) < RANGE * RANGE) a = c;
        }
        if (a == null) return;
        State s = state(a);
        long now = level.getGameTime();
        if (v.getPersistentData().getBoolean(KEEPER)) {
            // the gem is out of the ward: he is open a few seconds, and what he was feeding on is gone
            s.openUntil = now + 100;
            s.apoGen++;
            level.playSound(null, v.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 5F, 0.5F);
            fx(level, AzazelFx.WAVE, floor(level, v.position()), 22, 0, 10F, 0);
            fx(level, AzazelFx.PILLAR, floor(level, v.position()), 24, 1.6F, 14F, 0);
            return;
        }
        if (v.getPersistentData().getBoolean(RISEN)) return;
        Sigil g = new Sigil(floor(level, v.position()), now + 160);
        g.rune = fx(level, AzazelFx.RUNE, g.at, 160, 2.2F, 0, 0);
        s.sigils.add(g);
    }

    private static void tickSigils(ServerLevel level, AzazelEntity a, State s, long now) {
        for (var it = s.sigils.iterator(); it.hasNext(); ) {
            Sigil g = it.next();
            if (now >= g.until) {
                it.remove();
                if (g.rune != null) g.rune.discard();
                if (fighting(a)) rise(level, s, g.at, false, true);
                continue;
            }
            if (now % 5 != 0) continue;
            boolean on = false;
            for (Player p : level.players()) if (p.isAlive() && !p.isSpectator() && p.position().subtract(g.at).horizontalDistance() < 2.2) on = true;
            g.held = on ? g.held + 5 : Math.max(0, g.held - 5);
            if (g.held >= 40) {
                it.remove();
                level.playSound(null, BlockPos.containing(g.at), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 2F, 0.6F);
                if (g.rune != null) g.rune.discard();
                fx(level, AzazelFx.PILLAR, g.at, 16, 1F, 5F, 0);
            }
        }
    }

    static void spawnStatue(ServerLevel level, Vec3 at) {
        if (!NetherExp.STATUE.isPresent()) return;
        Entity st = NetherExp.STATUE.get().create(level);
        if (st == null) return;
        st.setPos(at.x, at.y, at.z);
        level.addFreshEntity(st);
        fx(level, AzazelFx.PILLAR, at, 18, 1.2F, 8F, 0);
    }

    /** Statues left alive for twenty seconds feed him: a sliver of health each second, a gold thread running to him. */
    private static void feed(ServerLevel level, AzazelEntity a, List<LivingEntity> statues) {
        int fed = 0;
        for (LivingEntity st : statues) {
            if (st.tickCount < 400 || fed >= 4) continue;
            fed++;
            AzazelFx.chain(level, st, a, 24);
        }
        if (fed > 0) a.heal(a.getMaxHealth() * 0.003F * fed);
    }

    // ------------------------------------------------------------------ phase 0

    /** A ring closes under each of you; the pillar takes whoever has not moved. */
    private static int judgment(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        anim(a, "f_cast", 36 - phase * 4 + (1 + phase) * 22 + 10);
        int rings = 1 + phase;
        int warn = 36 - phase * 4;
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3F, 0.6F);
        for (Player p : ps) {
            Vec3 lead = p.getDeltaMovement().multiply(1, 0, 1).scale(10);
            for (int r = 0; r < rings; r++) {
                long land = now + warn + r * 22;
                Vec3 at = floor(level, p.position().add(lead.scale(r)));
                at(s, land - warn, () -> fx(level, AzazelFx.SIGIL, at, warn, (float) SPIKE_R, 0, 0));
                at(s, land - SPIKE_LEAD, () -> spike(level, a, at));
                at(s, land, () -> settle(level, a, at));
            }
        }
        return warn + rings * 22 + 10;
    }

    /**
     * Ticks from a spike's spawn to its strike: the mod's own AzazelSpikeEntity (its model and animation) has its chain up at 0.75 s; its own
     * strikes (from tick 5, before it is seen, only where the chain stands, on anything) are cancelled ({@link AzazelDamage}).
     */
    static final int SPIKE_LEAD = 12;
    /** The ring drawn for a spike, and what it strikes. */
    static final double SPIKE_R = 2.2;

    /** The mod's own spike rises from the floor at {@code at}; its chain stands {@link #SPIKE_LEAD} ticks later, when {@link #settle} strikes. */
    static void spike(ServerLevel level, AzazelEntity a, Vec3 at) {
        if (!NetherExp.SPIKE_ENTITY.isPresent()) return;
        AzazelSpikeEntity sp = NetherExp.SPIKE_ENTITY.get().create(level);
        if (sp == null) return;
        sp.setPos(at.x, at.y, at.z);
        sp.setOwner(a);
        sp.addTag(AzazelDamage.SPIKE);
        level.addFreshEntity(sp);
    }

    /** The spike strikes the ring drawn for it, and holds you in the dust a moment. */
    static void settle(ServerLevel level, AzazelEntity a, Vec3 at) {
        level.playSound(null, BlockPos.containing(at), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.2F, 1.4F);
        level.playSound(null, BlockPos.containing(at), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 2F, 0.5F);
        fx(level, AzazelFx.WAVE, at, 12, 0, 4.5F, 0);
        AzazelDamage.spikeStrike(level, a, at, SPIKE_R, 0.85F);
    }

    /** His wings come down; a ring of gold runs out across the floor and takes everyone standing on it. */
    private static int wake(ServerLevel level, AzazelEntity a, State s, int phase) {
        long now = level.getGameTime();
        anim(a, "f_strike", Math.round((34 - phase * 4) / 0.66F));
        double reach = 17 + phase * 2;
        int run = (int) Math.ceil(reach / WAKE_SPEED);
        float dmg = damage(a, phase);
        Vec3 c = floor(level, a.position());
        int warn = 34 - phase * 4;
        level.playSound(null, a.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 4F, 0.5F);
        fx(level, AzazelFx.SIGIL, c, warn, (float) reach, 0, 0);
        // Paimon's running ring (his procession's): held small until tick 24 of its life, then out at WAKE_SPEED a tick, with ours
        at(s, now + warn - 24, () -> AzazelPaimonFx.at(a, AzazelPaimonFx.PROCESSION, AzazelPaimonFx.WAVE, c, 0.4F, 24 + run + 2, 0));
        Set<UUID> hit = new HashSet<>();
        at(s, now + warn, () -> {
            level.playSound(null, a.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.6F);
            fx(level, AzazelFx.WAVE, c, run + 2, 0, (float) reach, 0);
        });
        for (int k = 0; k <= run; k++) {
            double r = Math.min(reach, WAKE_SPEED * k);
            at(s, now + warn + k, () -> {
                for (LivingEntity v : near(level, a, c, r + 0.8, 1.6)) {
                    if (v.position().subtract(c).horizontalDistance() + v.getBbWidth() / 2 < r - 0.8 || !v.onGround() || !hit.add(v.getUUID())) continue;
                    hit(a, v, dmg, c, 0.8, 0.55);
                }
            });
        }
        return warn + run + 10;
    }

    /** How fast Wing Wake's ring runs (blocks a tick): Paimon's procession ring's, which draws it. */
    private static final double WAKE_SPEED = 1.45;

    /** "Kneel.": the glow under each of you holds you to the floor, if you are still on it when it closes. */
    private static int kneel(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        anim(a, "f_summon", 34 - phase * 4 + 20);
        int warn = 34 - phase * 4;
        float dmg = damage(a, phase) * 0.6F;
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 3F, 0.5F);
        for (Player p : ps) {
            Vec3 at = floor(level, p.position());
            fx(level, AzazelFx.SIGIL, at, warn, 2.2F, 0, 0);
            at(s, now + warn, () -> {
                level.playSound(null, BlockPos.containing(at), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.5F, 0.5F);
                fx(level, AzazelFx.PILLAR, at, 14, 1.1F, 6F, 0);
                impact(a, at, 2.2F);
                for (LivingEntity v : near(level, a, at, 2.2, 2.5)) {
                    hit(a, v, dmg, at, 0, -0.2);
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 6));
                    v.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 128));
                }
            });
        }
        return warn + 20;
    }

    // ------------------------------------------------------------------ the Mask Cracks

    /** The power in the hall is drawn into him, pulling at you, and let go. */
    private static int condense(ServerLevel level, AzazelEntity a, State s, int phase) {
        long now = level.getGameTime();
        anim(a, "f_gather", Math.round((70 - phase * 10) / 0.88F));
        int wind = 70 - phase * 10;
        double reach = 8 + phase;
        float dmg = damage(a, phase) * 1.6F;
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 4F, 0.5F);
        AzazelFx.follow(level, AzazelFx.ORB, a, wind + 2, (float) reach, 0);
        for (int t = 0; t < wind; t += 2) {
            final int tt = t;
            at(s, now + t, () -> {
                Vec3 c = a.position();
                double pull = 0.02 + 0.07 * tt / wind;
                for (LivingEntity v : near(level, a, c, reach + 7, 4)) {
                    Vec3 in = c.subtract(v.position()).multiply(1, 0, 1);
                    if (in.lengthSqr() < 4) continue;
                    in = in.normalize();
                    v.push(in.x * pull, 0, in.z * pull);
                    v.hurtMarked = true;
                }
            });
        }
        at(s, now + wind, () -> {
            Vec3 c = a.position();
            level.playSound(null, a.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 4F, 0.5F);
            fx(level, AzazelFx.WAVE, floor(level, c), 18, 0, (float) reach + 1F, 0);
            fx(level, AzazelFx.PILLAR, floor(level, c), 16, 2.2F, 10F, 0);
            impact(a, floor(level, c), (float) reach);
            for (LivingEntity v : near(level, a, c, reach, 4)) hit(a, v, dmg, c, 1.4, 0.7);
        });
        return wind + 12;
    }

    /**
     * A chain from him to a player (two from the Mask Falls), anchored to a statue that rises beside them. It drags them in; kill the
     * statue and it snaps. If they are not free in twelve seconds it pulls them to him and strikes.
     */
    private static int chains(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        anim(a, "f_summon", 80);
        List<Player> pool = new ArrayList<>(ps);
        int n = Math.min(pool.size(), 1 + phase / 2);
        level.playSound(null, a.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.HOSTILE, 4F, 0.5F);
        for (int k = 0; k < n; k++) {
            Player p = pool.remove(level.random.nextInt(pool.size()));
            Vec3 where = floor(level, p.position().add(Math.cos(k * 2.1) * 4, 0, Math.sin(k * 2.1) * 4));
            spawnStatue(level, where);
            LivingEntity anchor = null;
            double best = 1e9;
            for (LivingEntity st : level.getEntitiesOfClass(LivingEntity.class, new AABB(where, where).inflate(3, 3, 3),
                    e -> e instanceof StatueEntity || e instanceof StatueBossunitEntity)) {
                double d = st.position().distanceToSqr(where);
                if (d < best) {
                    best = d;
                    anchor = st;
                }
            }
            final LivingEntity anc = anchor;
            chainDead.remove(p.getUUID());
            long until = now + 240;
            AzazelFx.chain(level, a, p, 220);
            for (long t = 20; t < 240; t += 2) {
                at(s, now + t, () -> {
                    if (level.getGameTime() > until || chainDead.contains(p.getUUID())) return;
                    if (!p.isAlive() || (anc != null && !anc.isAlive())) {
                        chainDead.add(p.getUUID());
                        level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2F, 0.8F);
                        return;
                    }
                    Vec3 in = a.position().subtract(p.position()).multiply(1, 0, 1);
                    if (in.horizontalDistance() > 4) {
                        in = in.normalize();
                        p.push(in.x * 0.1, 0, in.z * 0.1);
                        p.hurtMarked = true;
                    }
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 1, false, false));
                });
            }
            at(s, until, () -> {
                if (chainDead.contains(p.getUUID()) || !p.isAlive()) return;
                chainDead.add(p.getUUID());
                Vec3 to = a.position();
                p.teleportTo(to.x + 2, to.y, to.z);
                hit(a, p, damage(a, phase) * 1.3F, to, 0.9, 0.5);
                level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2F, 0.5F);
            });
        }
        return 70;
    }

    /** Players whose chain has already snapped (or struck), so its remaining ticks do nothing. */
    private static final Set<UUID> chainDead = new HashSet<>();

    /** Gold fire left burning on the floor, shown first: the arena shrinks as it goes on. */
    private static int ground(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        anim(a, "f_cast", 50);
        int n = 3 + phase * 2;
        level.playSound(null, a.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 3F, 0.5F);
        for (int i = 0; i < n; i++) {
            Vec3 base = i < ps.size() ? ps.get(i).position() : a.position();
            Vec3 at = floor(level, base.add((level.random.nextDouble() - 0.5) * 12, 0, (level.random.nextDouble() - 0.5) * 12));
            s.zones.add(new Zone(at, 3.2, now + 34, now + 34 + 280));
            fx(level, AzazelFx.FIRE, at, 34 + 280, 3.2F, 34F, 0);
        }
        return 50;
    }

    private static void tickZones(ServerLevel level, AzazelEntity a, State s, long now) {
        for (var it = s.zones.iterator(); it.hasNext(); ) {
            Zone z = it.next();
            if (now >= z.until) {
                it.remove();
                continue;
            }
            if (now < z.from) continue;
            if (now % 10 == 0) {
                for (LivingEntity v : near(level, a, z.at, z.r, 1.5)) {
                    if (AzazelDamage.strike(a, v, damage(a, AzazelDamage.phase(a)) * 0.3F)) v.setSecondsOnFire(2);
                }
            }
        }
    }

    /** "Every blade you break gives my power back as dust": a ring under one of you that wears the armour it strikes. */
    private static int tithe(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        anim(a, "f_cast", 60);
        Player p = ps.get(level.random.nextInt(ps.size()));
        Vec3 at = floor(level, p.position());
        int warn = 40;
        level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 3F, 0.5F);
        fx(level, AzazelFx.SIGIL, at, warn, (float) SPIKE_R, 0, 0);
        at(s, now + warn - SPIKE_LEAD, () -> spike(level, a, at));
        at(s, now + warn, () -> {
            settle(level, a, at);
            for (LivingEntity v : near(level, a, at, SPIKE_R, 3)) {
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    if (slot.getType() != EquipmentSlot.Type.ARMOR) continue;
                    ItemStack st = v.getItemBySlot(slot);
                    if (!st.isDamageableItem()) continue;
                    st.setDamageValue(Math.min(st.getMaxDamage() - 1, st.getDamageValue() + Math.max(1, st.getMaxDamage() / 8)));
                }
            }
        });
        return warn + 20;
    }

    // ------------------------------------------------------------------ the Mask Falls

    /**
     * The hall's power gathers in him for five seconds, fed by three statues. A wall (or a hundred blocks of distance) stops it. Kill
     * every statue and it fails: he stands open for a while. Otherwise it takes most of your life.
     */
    static int apotheosis(ServerLevel level, AzazelEntity a, State s) {
        long now = level.getGameTime();
        anim(a, "f_gather", 125);
        int gen = ++s.apoGen;
        int wind = 110;
        int have = statues(level, a).size();
        for (int i = have; i < 3; i++) {
            double ang = level.random.nextDouble() * Math.PI * 2;
            spawnStatue(level, floor(level, a.position().add(Math.cos(ang) * 9, 0, Math.sin(ang) * 9)));
        }
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 6F, 0.4F);
        AzazelFx.follow(level, AzazelFx.ORB, a, wind + 2, 14F, 0);
        int sun = AzazelPaimonFx.cast(a, AzazelPaimonFx.SUN, AzazelPaimonFx.SPECIAL, a.position().add(0, a.getBbHeight() + 5, 0), floor(level, a.position()).add(0, 0.2, 0), 6F, wind + 2, AzazelPaimonFx.SUN_GATHER);
        for (LivingEntity st : statues(level, a)) AzazelFx.chain(level, st, a, wind);
        fx(level, AzazelFx.SIGIL, floor(level, a.position()), wind, 38F, 0, 0);
        for (int t = 0; t < wind; t += 2) {
            final int tt = t;
            at(s, now + t, () -> {
                if (s.apoGen != gen) return;
                List<LivingEntity> sts = statues(level, a);
                if (sts.isEmpty() && tt > 8) {
                    s.apoGen++;
                    AzazelPaimonFx.remove(a, sun);
                    fizzle(level, a, s);
                    return;
                }
                if (tt % 20 == 0) level.playSound(null, a.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 5F, 0.4F + tt / 200F);
            });
        }
        at(s, now + wind, () -> {
            if (s.apoGen != gen) return;
            Vec3 eye = a.position().add(0, 2.5, 0);
            level.playSound(null, a.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 8F, 0.4F);
            fx(level, AzazelFx.WAVE, floor(level, a.position()), 26, 0, 40F, 0);
            fx(level, AzazelFx.PILLAR, floor(level, a.position()), 30, 3.5F, 34F, 0);
            AzazelPaimonFx.remove(a, sun);
            AzazelPaimonFx.cast(a, AzazelPaimonFx.SUN, AzazelPaimonFx.IMPACT, floor(level, a.position()).add(0, 0.15, 0), a.position().add(0, 18, 0), 16F, 60, AzazelPaimonFx.SUN_BURST);
            for (Player p : foes(level, a)) {
                if (p.distanceTo(a) > 38) continue;
                Vec3 to = p.position().add(0, p.getBbHeight() * 0.6, 0);
                if (level.clip(new ClipContext(eye, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, a)).getType() != HitResult.Type.MISS) continue;
                // most of your life: as magic, so armour does not take it back to a scratch (resistance still counts)
                if (!AzazelDamage.strike(p, a.damageSources().indirectMagic(a, a), p.getMaxHealth() * 0.6F)) continue;
                p.push(0, 0.6, 0);
                p.hurtMarked = true;
            }
        });
        return wind + 10;
    }

    private static void fizzle(ServerLevel level, AzazelEntity a, State s) {
        long now = level.getGameTime();
        s.tasks.clear();
        s.openUntil = now + 140;
        s.busyUntil = now + 40;
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 6F, 0.6F);
        level.playSound(null, a.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 4F, 0.5F);
        fx(level, AzazelFx.WAVE, floor(level, a.position()), 14, 0, 10F, 0);
    }

    // ------------------------------------------------------------------ he comes for you himself

    static Player nearest(AzazelEntity a, List<Player> ps) {
        Player best = ps.get(0);
        for (Player p : ps) if (p.distanceToSqr(a) < best.distanceToSqr(a)) best = p;
        return best;
    }

    static Vec3 flat(Vec3 v) {
        Vec3 f = v.multiply(1, 0, 1);
        return f.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : f.normalize();
    }

    static void face(AzazelEntity a, Vec3 dir) {
        float yaw = (float) (Math.atan2(dir.z, dir.x) * 180 / Math.PI) - 90F;
        a.setYRot(yaw);
        a.yBodyRot = yaw;
        a.yHeadRot = yaw;
    }

    /** Wheel Rush: a lane is drawn from him through a player, and he charges down it (jump the slam at its end, or leave the lane). */
    private static int rush(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        anim(a, "f_charge", 36 - phase * 6 + 14 + 14);
        Player p = ps.get(level.random.nextInt(ps.size()));
        Vec3 from = a.position();
        Vec3 dir = flat(p.position().subtract(from));
        double len = Math.min(34, Math.max(14, p.position().subtract(from).horizontalDistance() + 8));
        int warn = 36 - phase * 6, run = 14;
        float dmg = damage(a, phase) * 1.1F;
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 4F, 0.4F);
        Vec3 lane0 = floor(level, from);
        fx(level, AzazelFx.LANE, lane0, warn, 1.6F, (float) len, angle(dir));
        for (int t = 0; t < warn; t += 3) at(s, now + t, () -> face(a, dir));
        at(s, now + warn, () -> fx(level, AzazelFx.LANE_FLASH, lane0, run + 4, 1.6F, (float) len, angle(dir)));
        Set<UUID> hit = new HashSet<>();
        Vec3 step = dir.scale(len / run);
        int[] trail = {-1};
        at(s, now + warn, () -> trail[0] = AzazelPaimonFx.cast(a, AzazelPaimonFx.HORIZON, AzazelPaimonFx.FOLLOW, lane0.add(0, 1.2, 0), a.position().add(0, 1.2, 0), 0.7F, run + 8, 0));
        for (int i = 0; i < run; i++) {
            at(s, now + warn + i, () -> {
                Vec3 before = a.position();
                AABB moved = a.getBoundingBox().move(step);
                if (level.noCollision(a, moved)) a.setPos(a.getX() + step.x, a.getY(), a.getZ() + step.z);
                a.setDeltaMovement(Vec3.ZERO);
                face(a, dir);
                AzazelPaimonFx.move(a, trail[0], lane0.add(0, 1.2, 0), a.position().add(0, 1.2, 0));
                // what his body (and the wheel about it) swept through this tick
                AABB swept = a.getBoundingBox().inflate(0.6).minmax(a.getBoundingBox().move(before.subtract(a.position())).inflate(0.6));
                for (LivingEntity v : near(level, a, a.position(), 2.4 + step.length(), 2.5)) {
                    if (v.getBoundingBox().intersects(swept) && hit.add(v.getUUID())) hit(a, v, dmg, a.position().subtract(dir), 1.3, 0.45);
                }
            });
        }
        at(s, now + warn + run, () -> {
            Vec3 c = floor(level, a.position());
            level.playSound(null, a.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.6F);
            fx(level, AzazelFx.WAVE, c, 12, 0, 7F, 0);
            fx(level, AzazelFx.PILLAR, c, 14, 1.6F, 7F, 0);
            impact(a, c, 7F);
            for (LivingEntity v : near(level, a, c, 7, 1.6)) if (v.onGround()) hit(a, v, dmg * 0.8F, c, 1.0, 0.55);
        });
        return warn + run + 14;
    }

    /** Ticks a Smite spike's ring is shown before it strikes. */
    static final int SMITE_WARN = 20;

    /** Smite: the mod's spikes follow one of you, five in a row (two of you, from the Mask Falls), each where you now stand. */
    private static int smite(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        anim(a, "f_cast", 115);
        List<Player> pool = new ArrayList<>(ps);
        int n = Math.min(pool.size(), 1 + phase / 2);
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3F, 0.8F);
        for (int k = 0; k < n; k++) {
            Player p = pool.remove(level.random.nextInt(pool.size()));
            for (int i = 0; i < 5; i++) {
                long t = now + 10 + i * 13L;
                at(s, t, () -> {
                    if (!p.isAlive()) return;
                    Vec3 lead = p.getDeltaMovement().multiply(1, 0, 1).scale(6);
                    Vec3 where = floor(level, p.position().add(lead));
                    long t0 = level.getGameTime();
                    fx(level, AzazelFx.SIGIL, where, SMITE_WARN, (float) SPIKE_R, 0, 0);
                    at(s, t0 + SMITE_WARN - SPIKE_LEAD, () -> spike(level, a, where));
                    at(s, t0 + SMITE_WARN, () -> settle(level, a, where));
                });
            }
        }
        return 10 + 5 * 13 + SMITE_WARN + 10;
    }

    /** Wing Cleave: a gold fan is drawn in front of him, then his wings cut through it (he turns to the nearest of you; twice, from the Mask Falls). */
    private static int cleave(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        int cuts = phase == 2 ? 2 : 1;
        double reach = 9 + phase * 1.5;
        float dmg = damage(a, phase) * 1.25F;
        int warn = 26 - phase * 4;
        for (int c = 0; c < cuts; c++) {
            long start = now + c * (warn + 14L);
            at(s, start, () -> {
                Vec3 dir = flat(nearest(a, ps).position().subtract(a.position()));
                face(a, dir);
                anim(a, "f_strike", Math.round(warn / 0.66F));
                level.playSound(null, a.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 4F, 0.6F);
                Vec3 o = floor(level, a.position());
                fx(level, AzazelFx.FAN, o, warn, 0.8727F, (float) reach, angle(dir));
                at(s, level.getGameTime() + warn, () -> {
                    level.playSound(null, a.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 4F, 0.5F);
                    fx(level, AzazelFx.FAN_FLASH, o, 10, 0.8727F, (float) reach, angle(dir));
                    AzazelPaimonFx.cast(a, AzazelPaimonFx.CLEAVE, AzazelPaimonFx.ACTIVE, o.add(0, 1.1, 0), o.add(dir.scale(reach)).add(0, 1.1, 0), (float) reach, 15, 201);
                    for (LivingEntity v : near(level, a, o, reach, 3)) {
                        // the fan's edge takes whoever's body is over it, not only their feet
                        Vec3 rel = v.position().subtract(o).multiply(1, 0, 1);
                        double d = rel.length(), slack = d < 1e-3 ? Math.PI : Math.asin(Math.min(1, v.getBbWidth() / 2 / d));
                        if (d < 1e-3 || Math.acos(Math.max(-1, Math.min(1, rel.normalize().dot(dir)))) <= Math.toRadians(50) + slack) hit(a, v, dmg, o, 1.2, 0.4);
                    }
                });
            });
        }
        return cuts * (warn + 14) + 16;
    }

    /** Ticks from a Gilded Rain mark to its strike: Paimon's comet (his Seraphic Comet's fall) lands at tick 30 of its life. */
    private static final int RAIN_LEAD = 30;

    /** Gilded Rain: marks all over the arena (most of them on you), each struck by a falling column of gold a moment after. */
    private static int rain(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        int n = 8 + phase * 5;
        float dmg = damage(a, phase) * 0.7F;
        anim(a, "f_cast", RAIN_LEAD + n * 3 + 10);
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 4F, 0.7F);
        for (int i = 0; i < n; i++) {
            Player p = ps.get(level.random.nextInt(ps.size()));
            double spread = i < n / 2 ? 2 : 9;
            Vec3 spot = floor(level, p.position().add((level.random.nextDouble() - 0.5) * spread * 2, 0, (level.random.nextDouble() - 0.5) * spread * 2));
            final int idx = i;
            long land = now + RAIN_LEAD + i * 3L;
            double tilt = level.random.nextDouble() * Math.PI * 2;
            Vec3 sky = spot.add(Math.cos(tilt) * 5, 24, Math.sin(tilt) * 5);
            at(s, land - RAIN_LEAD, () -> {
                fx(level, AzazelFx.SIGIL, spot, RAIN_LEAD, 1.8F, 0, 0);
                AzazelPaimonFx.cast(a, AzazelPaimonFx.COMET, AzazelPaimonFx.ACTIVE, sky, spot.add(0, 0.12, 0), 0.92F, RAIN_LEAD + 4, 2000 + idx);
            });
            at(s, land, () -> {
                level.playSound(null, BlockPos.containing(spot), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.8F, 1.6F);
                fx(level, AzazelFx.PILLAR, spot, 12, 0.9F, 26F, 0);
                AzazelPaimonFx.cast(a, AzazelPaimonFx.COMET, AzazelPaimonFx.IMPACT, spot.add(0, 0.08, 0), spot.add(0, 4.4, 0), 1.85F, 18, 6000 + idx);
                for (LivingEntity v : near(level, a, spot, 1.8, 3)) hit(a, v, dmg, spot, 0.4, 0.5);
            });
        }
        return RAIN_LEAD + n * 3 + 10;
    }

    /** Wing Gale: a wind-up all round him, then everything within fourteen blocks is thrown outward. Take the throw to the edge, not the fire. */
    private static int gale(ServerLevel level, AzazelEntity a, State s, int phase) {
        long now = level.getGameTime();
        int warn = 30 - phase * 4;
        float dmg = damage(a, phase) * 0.5F;
        anim(a, "f_strike", Math.round(warn / 0.66F));
        level.playSound(null, a.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 5F, 0.5F);
        fx(level, AzazelFx.SIGIL, floor(level, a.position()), warn, 14F, 0, 0);
        at(s, now + warn, () -> {
            Vec3 c = floor(level, a.position());
            level.playSound(null, a.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 4F, 0.5F);
            fx(level, AzazelFx.WAVE, c, 16, 0, 14F, 0);
            impact(a, c, 8F);
            for (LivingEntity v : near(level, a, c, 14, 4)) {
                hit(a, v, dmg, c, 2.6, 0.35);
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
            }
        });
        return warn + 20;
    }

    /** Orbit Blades: the mod's own spikes circle him (two rings), then every one that is left flies at the nearest of you. */
    private static int blades(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        int n = 6 + phase * 2;
        anim(a, "f_cast", 150);
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 4F, 0.9F);
        List<AzazelSpikesProjectileEntity> blades = new ArrayList<>();
        if (NetherExp.SPIKE_PROJECTILE_ENTITY.isPresent()) {
            for (int i = 0; i < n; i++) {
                final int idx = i;
                at(s, now + 10 + i * 3L, () -> {
                    AzazelSpikesProjectileEntity b = NetherExp.SPIKE_PROJECTILE_ENTITY.get().create(level);
                    if (b == null) return;
                    float ang = 360F * idx / n;
                    b.setOwner(a);
                    b.setPivotId(a.getId());
                    b.setOrbitRadius(idx % 2 == 0 ? 5F : 8F);
                    b.setOrbitAngle(ang);
                    b.setMode(1);
                    b.setPos(a.getX(), a.getY() + 0.5, a.getZ());
                    level.addFreshEntity(b);
                    blades.add(b);
                });
            }
        }
        at(s, now + 100, () -> {
            level.playSound(null, a.blockPosition(), SoundEvents.ENDER_DRAGON_SHOOT, SoundSource.HOSTILE, 4F, 0.8F);
            for (AzazelSpikesProjectileEntity b : blades) {
                if (!b.isAlive()) continue;
                Player t = null;
                for (Player p : ps) if (p.isAlive() && (t == null || p.distanceToSqr(b) < t.distanceToSqr(b))) t = p;
                if (t == null) continue;
                b.setMode(0);
                b.setDeltaMovement(t.position().add(0, 1.0, 0).subtract(b.position()).normalize().scale(0.9));
            }
        });
        return 100 + 40;
    }

    // ------------------------------------------------------------------ what they share

    static Vec3 floor(ServerLevel level, Vec3 p) {
        BlockPos b = BlockPos.containing(p);
        for (int i = 0; i < 6 && level.isEmptyBlock(b.below()); i++) b = b.below();
        return new Vec3(p.x, b.getY(), p.z);
    }

    private static void ring(ServerLevel level, Vec3 c, double r, int pts) {
        for (int i = 0; i < pts; i++) {
            double ang = Math.PI * 2 * i / pts;
            level.sendParticles(GOLD, c.x + Math.cos(ang) * r, c.y + 0.15, c.z + Math.sin(ang) * r, 1, 0, 0, 0, 0);
        }
    }

    static List<LivingEntity> near(ServerLevel level, AzazelEntity a, Vec3 at, double r, double up) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r, up, r),
                v -> v != a && v.isAlive() && !(v instanceof StatueEntity) && !(v instanceof StatueBossunitEntity)
                        && !(v instanceof Player p && (p.isCreative() || p.isSpectator())) && !a.isAlliedTo(v)
                        && !v.getType().getDescriptionId().contains("netherman") && v.position().subtract(at).horizontalDistance() <= r + v.getBbWidth() / 2);
    }

    /** One of Paimon's impacts (a shockwave, thrown shards, a shake of the camera) at {@code at}, in his gold. */
    static void impact(AzazelEntity a, Vec3 at, float r) {
        AzazelPaimonFx.cast(a, AzazelPaimonFx.HORIZON, AzazelPaimonFx.IMPACT, at.add(0, 0.1, 0), at.add(0, 3, 0), r, r >= 7 ? 30 : 20, 52);
    }

    /** One of his blows on {@code v}: {@code dmg} (already on his scale), thrown from {@code from}. Whether it landed. */
    static boolean hit(AzazelEntity a, LivingEntity v, float dmg, Vec3 from, double push, double lift) {
        float before = v.getHealth();
        boolean hurt = AzazelDamage.strike(a, v, dmg);
        if (v instanceof Player) {
            com.groid.cinematics.GroidCinematics.LOG.info("[azazel] hit {}: asked {} dealt {} (hurt={}, armor {})", v.getName().getString(), dmg, before - v.getHealth(), hurt,
                    v.getAttributeValue(Attributes.ARMOR));
        }
        if (!hurt) return false;
        Vec3 away = v.position().subtract(from).multiply(1, 0, 1);
        away = away.lengthSqr() < 1e-4 ? Vec3.ZERO : away.normalize().scale(push);
        v.push(away.x, lift, away.z);
        v.hurtMarked = true;
        return true;
    }
}
