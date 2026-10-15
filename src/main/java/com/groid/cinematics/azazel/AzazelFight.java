package com.groid.cinematics.azazel;

import com.benji.netherman.NetherExp;
import com.benji.netherman.entity.AzazelEntity;
import com.benji.netherman.entity.AzazelSpikeEntity;
import com.benji.netherman.entity.StatueBossunitEntity;
import com.benji.netherman.entity.StatueEntity;
import com.groid.cinematics.CineConfig;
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
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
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
    private static final double RANGE = 48;
    private static final int STATUE_CAP = 12;

    private record Task(long at, Runnable run) {}

    private record Zone(Vec3 at, double r, long from, long until) {}

    private static final class State {
        final List<Task> tasks = new ArrayList<>();
        final List<Zone> zones = new ArrayList<>();
        long next, busyUntil, wardCheck, nextGem, nextApo, lastHurt, openUntil;
        int move = -1, lastPhase;
        int apoGen;
        boolean wardUp, enraged;
    }

    private static final Map<AzazelEntity, State> STATES = new WeakHashMap<>();

    private AzazelFight() {}

    private static boolean on() {
        return CineConfig.on(CineConfig.AZAZEL_HARD);
    }

    private static State state(AzazelEntity a) {
        return STATES.computeIfAbsent(a, k -> new State());
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof AzazelEntity a && event.getLevel() instanceof ServerLevel level && on()) {
            State s = state(a);
            s.lastPhase = a.getEntityData().get(AzazelEntity.PHASE_STATE);
            s.lastHurt = level.getGameTime();
        }
    }

    /** Half damage while any of his statues stand; open (a third more) after Apotheosis fails. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof AzazelEntity a) || !(a.level() instanceof ServerLevel level) || !on()) return;
        if (a.getPersistentData().contains(AzazelDirector.HELD)) return;
        State s = state(a);
        s.lastHurt = level.getGameTime();
        float dmg = event.getAmount();
        if (level.getGameTime() < s.openUntil) dmg *= 1.35F;
        else if (s.wardUp) {
            dmg *= CineConfig.AZAZEL_WARD.get().floatValue();
            if (level.getGameTime() % 4 == 0) level.sendParticles(BRIGHT, a.getX(), a.getY() + 2, a.getZ(), 6, 1.2, 1.4, 1.2, 0);
        }
        event.setAmount(dmg);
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
            List<LivingEntity> statues = statues(level, a);
            if (now >= s.wardCheck) {
                s.wardCheck = now + 10;
                s.wardUp = !statues.isEmpty();
            }
            if (!fighting(a)) {
                s.next = Math.max(s.next, now + 60);
                s.zones.clear();
                s.tasks.clear();
                s.apoGen++;
                continue;
            }
            int phase = Math.min(2, a.getEntityData().get(AzazelEntity.PHASE_STATE));
            if (phase > s.lastPhase) {
                s.lastPhase = phase;
                wave(level, a, 4 + 2 * phase, statues.size());
                s.next = Math.max(s.next, now + 80);
                s.nextApo = now + 400;
            }
            if (now >= s.nextGem) {
                s.nextGem = now + 20;
                feed(level, a, statues);
            }
            List<Player> ps = foes(level, a);
            if (ps.isEmpty()) continue;
            s.enraged = now - s.lastHurt > 400;
            if (phase >= 2 && now >= s.nextApo && now >= s.busyUntil) {
                s.nextApo = now + 520 + level.random.nextInt(200);
                s.busyUntil = now + apotheosis(level, a, s) + 20;
                s.next = s.busyUntil + 40;
                continue;
            }
            if (now < s.next || now < s.busyUntil) continue;
            int len = s.enraged ? judgment(level, a, s, ps, phase) : pick(level, a, s, ps, phase);
            s.busyUntil = now + len;
            s.next = now + len + (s.enraged ? 25 : REST[phase] + level.random.nextInt(40));
        }
    }

    private static boolean fighting(AzazelEntity a) {
        var tag = a.getPersistentData();
        if (tag.contains(AzazelDirector.HELD) || tag.contains(AzazelDirector.WAITING) || tag.contains(AzazelDirector.DONE) || AzazelDirector.inScene(a)) return false;
        return a.getEntityData().get(AzazelEntity.IS_AGGRO) && a.getEntityData().get(AzazelEntity.ATTACK_STATE) < 9;
    }

    private static List<Player> foes(ServerLevel level, AzazelEntity a) {
        List<Player> out = new ArrayList<>();
        for (Player p : level.players()) {
            if (p.isAlive() && !p.isCreative() && !p.isSpectator() && p.distanceToSqr(a) < RANGE * RANGE) out.add(p);
        }
        return out;
    }

    private static List<LivingEntity> statues(ServerLevel level, AzazelEntity a) {
        AABB box = a.getBoundingBox().inflate(RANGE, 24, RANGE);
        List<LivingEntity> out = new ArrayList<>(level.getEntitiesOfClass(StatueEntity.class, box, LivingEntity::isAlive));
        out.addAll(level.getEntitiesOfClass(StatueBossunitEntity.class, box, LivingEntity::isAlive));
        return out;
    }

    /** Azazel's own attack damage (the datapack's: 36 plus, with armour shred and pierce on it), more as he weakens. */
    private static float damage(AzazelEntity a, int phase) {
        double ad = a.getAttributeValue(Attributes.ATTACK_DAMAGE);
        return (float) ((ad > 1 ? ad : BASE) * (0.45 + 0.15 * phase));
    }

    private static final int[][] MOVES = {{0, 1, 2, 7, 9}, {0, 1, 2, 3, 4, 5, 7, 8, 9}, {0, 1, 2, 3, 4, 5, 6, 7, 8, 9}};

    /** Chooses the next move (never the same twice running); returns its length in ticks. */
    private static int pick(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        int[] pool = MOVES[phase];
        int m;
        do {
            m = pool[level.random.nextInt(pool.length)];
        } while (m == s.move);
        s.move = m;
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
            default -> CineConfig.AZAZEL_TITHE.get() ? tithe(level, a, s, ps, phase) : judgment(level, a, s, ps, phase);
        };
    }

    private static void at(State s, long when, Runnable r) {
        s.tasks.add(new Task(when, r));
    }

    // ------------------------------------------------------------------ the statues: waves, and what they feed him

    private static void wave(ServerLevel level, AzazelEntity a, int n, int alive) {
        level.playSound(null, a.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 5F, 0.5F);
        for (int i = 0; i < n && alive + i < STATUE_CAP; i++) {
            double ang = Math.PI * 2 * i / n;
            spawnStatue(level, floor(level, a.position().add(Math.cos(ang) * 11, 0, Math.sin(ang) * 11)));
        }
    }

    private static void spawnStatue(ServerLevel level, Vec3 at) {
        if (!NetherExp.STATUE.isPresent()) return;
        Entity st = NetherExp.STATUE.get().create(level);
        if (st == null) return;
        st.setPos(at.x, at.y, at.z);
        level.addFreshEntity(st);
        for (int y = 0; y < 8; y++) level.sendParticles(GOLD, at.x, at.y + y * 0.4, at.z, 4, 0.4, 0.1, 0.4, 0);
    }

    /** Statues left alive for twenty seconds feed him: a sliver of health each second, a gold thread running to him. */
    private static void feed(ServerLevel level, AzazelEntity a, List<LivingEntity> statues) {
        int fed = 0;
        for (LivingEntity st : statues) {
            if (st.tickCount < 400 || fed >= 4) continue;
            fed++;
            thread(level, st.position().add(0, 1.5, 0), a.position().add(0, 2.5, 0), 14);
        }
        if (fed > 0) a.heal(a.getMaxHealth() * 0.003F * fed);
    }

    private static void thread(ServerLevel level, Vec3 from, Vec3 to, int pts) {
        for (int i = 0; i <= pts; i++) {
            Vec3 p = from.lerp(to, (double) i / pts);
            level.sendParticles(BRIGHT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
    }

    // ------------------------------------------------------------------ phase 0

    /** A ring closes under each of you; the pillar takes whoever has not moved. */
    private static int judgment(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        int rings = 1 + phase;
        int warn = 36 - phase * 4;
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3F, 0.6F);
        for (Player p : ps) {
            Vec3 lead = p.getDeltaMovement().multiply(1, 0, 1).scale(10);
            for (int r = 0; r < rings; r++) {
                long land = now + warn + r * 22;
                Vec3 at = floor(level, p.position().add(lead.scale(r)));
                for (int t = 0; t < warn; t += 3) {
                    final int tt = t;
                    at(s, land - warn + t, () -> ring(level, at, 2.6 - 1.6 * tt / warn, 14));
                }
                at(s, land - SPIKE_LEAD, () -> spike(level, a, at));
                at(s, land, () -> settle(level, a, at));
            }
        }
        return warn + rings * 22 + 10;
    }

    /** Ticks from a Spike's spawn to its strike (the mod's own AzazelSpikeEntity: its model, its animation, its damage from the server's config). */
    private static final int SPIKE_LEAD = 25;

    /** The mod's own spike rises from the floor at {@code at}; it strikes {@link #SPIKE_LEAD} ticks later, as in the True Azazel's fight. */
    private static void spike(ServerLevel level, AzazelEntity a, Vec3 at) {
        if (!NetherExp.SPIKE_ENTITY.isPresent()) return;
        AzazelSpikeEntity sp = NetherExp.SPIKE_ENTITY.get().create(level);
        if (sp == null) return;
        sp.setPos(at.x, at.y, at.z);
        sp.setOwner(a);
        level.addFreshEntity(sp);
    }

    /** What the spike leaves: it holds you in the dust a moment (the spike itself hurts). */
    private static void settle(ServerLevel level, AzazelEntity a, Vec3 at) {
        level.playSound(null, BlockPos.containing(at), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 1.2F, 1.4F);
        for (LivingEntity v : near(level, a, at, 1.6, 3)) v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
    }

    /** His wings come down; a ring of gold runs out across the floor and takes everyone standing on it. */
    private static int wake(ServerLevel level, AzazelEntity a, State s, int phase) {
        long now = level.getGameTime();
        int reach = 17 + phase * 2;
        float dmg = damage(a, phase);
        Vec3 c = floor(level, a.position());
        int warn = 34 - phase * 4;
        level.playSound(null, a.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 4F, 0.5F);
        for (int t = 0; t < warn; t += 4) at(s, now + t, () -> ring(level, c, reach, 48));
        Set<UUID> hit = new HashSet<>();
        at(s, now + warn, () -> level.playSound(null, a.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.6F));
        for (int k = 0; k <= reach; k++) {
            double r = 1.5 + k * 0.9;
            at(s, now + warn + k, () -> {
                ring(level, c, r, 40);
                for (LivingEntity v : near(level, a, c, r + 0.8, 1.6)) {
                    if (v.position().subtract(c).horizontalDistance() < r - 0.8 || !v.onGround() || !hit.add(v.getUUID())) continue;
                    hit(a, v, dmg, c, 0.8, 0.55);
                }
            });
        }
        return warn + reach + 10;
    }

    /** "Kneel.": the glow under each of you holds you to the floor, if you are still on it when it closes. */
    private static int kneel(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        int warn = 34 - phase * 4;
        float dmg = damage(a, phase) * 0.6F;
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 3F, 0.5F);
        for (Player p : ps) {
            Vec3 at = floor(level, p.position());
            for (int t = 0; t < warn; t += 3) {
                final int tt = t;
                at(s, now + t, () -> {
                    ring(level, at, 2.2, 16);
                    ring(level, at.add(0, 0.2 + 1.8 * tt / warn, 0), 1.6, 10);
                });
            }
            at(s, now + warn, () -> {
                level.playSound(null, BlockPos.containing(at), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.5F, 0.5F);
                ring(level, at, 2.2, 30);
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
        int wind = 70 - phase * 10;
        double reach = 8 + phase;
        float dmg = damage(a, phase) * 1.6F;
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 4F, 0.5F);
        for (int t = 0; t < wind; t += 2) {
            final int tt = t;
            at(s, now + t, () -> {
                Vec3 c = a.position();
                ring(level, c, reach, 40);
                ring(level, c.add(0, 1.4, 0), reach * (1 - (double) tt / wind) + 1, 24);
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
            for (int i = 0; i < 6; i++) ring(level, c.add(0, 0.2 + i * 0.5, 0), reach, 60);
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
            for (long t = 20; t < 240; t += 2) {
                at(s, now + t, () -> {
                    if (level.getGameTime() > until || chainDead.contains(p.getUUID())) return;
                    if (!p.isAlive() || (anc != null && !anc.isAlive())) {
                        chainDead.add(p.getUUID());
                        level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2F, 0.8F);
                        return;
                    }
                    thread(level, a.position().add(0, 2.5, 0), p.position().add(0, 1.0, 0), 24);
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
        int n = 3 + phase * 2;
        level.playSound(null, a.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 3F, 0.5F);
        for (int i = 0; i < n; i++) {
            Vec3 base = i < ps.size() ? ps.get(i).position() : a.position();
            Vec3 at = floor(level, base.add((level.random.nextDouble() - 0.5) * 12, 0, (level.random.nextDouble() - 0.5) * 12));
            s.zones.add(new Zone(at, 3.2, now + 34, now + 34 + 280));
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
            if (now < z.from) {
                if (now % 4 == 0) ring(level, z.at, z.r, 20);
                continue;
            }
            if (now % 3 == 0) {
                for (int i = 0; i < 5; i++) {
                    double ang = level.random.nextDouble() * Math.PI * 2, rr = Math.sqrt(level.random.nextDouble()) * z.r;
                    level.sendParticles(DEEP, z.at.x + Math.cos(ang) * rr, z.at.y + 0.2 + level.random.nextDouble() * 0.8, z.at.z + Math.sin(ang) * rr, 1, 0, 0.05, 0, 0);
                }
            }
            if (now % 10 == 0) {
                for (LivingEntity v : near(level, a, z.at, z.r, 1.5)) {
                    v.invulnerableTime = 0;
                    v.hurt(a.damageSources().mobAttack(a), damage(a, Math.min(2, a.getEntityData().get(AzazelEntity.PHASE_STATE))) * 0.3F);
                    v.setSecondsOnFire(2);
                }
            }
        }
    }

    /** "Every blade you break gives my power back as dust": a ring under one of you that wears the armour it strikes. */
    private static int tithe(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        Player p = ps.get(level.random.nextInt(ps.size()));
        Vec3 at = floor(level, p.position());
        int warn = 40;
        level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 3F, 0.5F);
        for (int t = 0; t < warn; t += 3) {
            final int tt = t;
            at(s, now + t, () -> ring(level, at, 3.2 - 2.0 * tt / warn, 18));
        }
        at(s, now + warn - SPIKE_LEAD, () -> spike(level, a, at));
        at(s, now + warn, () -> {
            settle(level, a, at);
            for (LivingEntity v : near(level, a, at, 2.2, 3)) {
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
    private static int apotheosis(ServerLevel level, AzazelEntity a, State s) {
        long now = level.getGameTime();
        int gen = ++s.apoGen;
        int wind = 110;
        int have = statues(level, a).size();
        for (int i = have; i < 3; i++) {
            double ang = level.random.nextDouble() * Math.PI * 2;
            spawnStatue(level, floor(level, a.position().add(Math.cos(ang) * 9, 0, Math.sin(ang) * 9)));
        }
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 6F, 0.4F);
        for (int t = 0; t < wind; t += 2) {
            final int tt = t;
            at(s, now + t, () -> {
                if (s.apoGen != gen) return;
                List<LivingEntity> sts = statues(level, a);
                if (sts.isEmpty() && tt > 8) {
                    s.apoGen++;
                    fizzle(level, a, s);
                    return;
                }
                Vec3 c = a.position().add(0, 2.5, 0);
                for (LivingEntity st : sts) thread(level, st.position().add(0, 1.5, 0), c, 16);
                double r = 7 * (1 - (double) tt / wind) + 0.8;
                for (int i = 0; i < 14; i++) {
                    double ang = Math.PI * 2 * i / 14 + tt * 0.25;
                    level.sendParticles(GOLD, c.x + Math.cos(ang) * r, c.y + Math.sin(tt * 0.1 + i) * 1.2, c.z + Math.sin(ang) * r, 1, 0, 0, 0, 0);
                }
                if (tt % 20 == 0) level.playSound(null, a.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.HOSTILE, 5F, 0.4F + tt / 200F);
            });
        }
        at(s, now + wind, () -> {
            if (s.apoGen != gen) return;
            Vec3 eye = a.position().add(0, 2.5, 0);
            level.playSound(null, a.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 8F, 0.4F);
            for (int i = 0; i < 10; i++) ring(level, a.position().add(0, 0.3 + i * 0.6, 0), 3 + i * 4, 90);
            for (Player p : foes(level, a)) {
                if (p.distanceTo(a) > 38) continue;
                Vec3 to = p.position().add(0, p.getBbHeight() * 0.6, 0);
                if (level.clip(new ClipContext(eye, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, a)).getType() != HitResult.Type.MISS) continue;
                p.invulnerableTime = 0;
                p.hurt(a.damageSources().mobAttack(a), p.getMaxHealth() * 0.6F);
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
        for (int i = 0; i < 4; i++) ring(level, a.position().add(0, 1 + i * 0.7, 0), 1.5 + i, 40);
    }

    // ------------------------------------------------------------------ he comes for you himself

    private static Player nearest(AzazelEntity a, List<Player> ps) {
        Player best = ps.get(0);
        for (Player p : ps) if (p.distanceToSqr(a) < best.distanceToSqr(a)) best = p;
        return best;
    }

    private static Vec3 flat(Vec3 v) {
        Vec3 f = v.multiply(1, 0, 1);
        return f.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : f.normalize();
    }

    private static void face(AzazelEntity a, Vec3 dir) {
        float yaw = (float) (Math.atan2(dir.z, dir.x) * 180 / Math.PI) - 90F;
        a.setYRot(yaw);
        a.yBodyRot = yaw;
        a.yHeadRot = yaw;
    }

    /** Wheel Rush: a lane is drawn from him through a player, and he charges down it (jump the slam at its end, or leave the lane). */
    private static int rush(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
        Player p = ps.get(level.random.nextInt(ps.size()));
        Vec3 from = a.position();
        Vec3 dir = flat(p.position().subtract(from));
        double len = Math.min(34, Math.max(14, p.position().subtract(from).horizontalDistance() + 8));
        int warn = 36 - phase * 6, run = 14;
        float dmg = damage(a, phase) * 1.1F;
        level.playSound(null, a.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 4F, 0.4F);
        for (int t = 0; t < warn; t += 3) {
            at(s, now + t, () -> {
                face(a, dir);
                for (double d = 0; d <= len; d += 1.5) {
                    Vec3 mid = floor(level, from.add(dir.scale(d)));
                    Vec3 side = new Vec3(-dir.z, 0, dir.x).scale(1.6);
                    level.sendParticles(GOLD, mid.x + side.x, mid.y + 0.15, mid.z + side.z, 1, 0, 0, 0, 0);
                    level.sendParticles(GOLD, mid.x - side.x, mid.y + 0.15, mid.z - side.z, 1, 0, 0, 0, 0);
                }
            });
        }
        Set<UUID> hit = new HashSet<>();
        Vec3 step = dir.scale(len / run);
        for (int i = 0; i < run; i++) {
            at(s, now + warn + i, () -> {
                AABB moved = a.getBoundingBox().move(step);
                if (level.noCollision(a, moved)) a.setPos(a.getX() + step.x, a.getY(), a.getZ() + step.z);
                a.setDeltaMovement(Vec3.ZERO);
                face(a, dir);
                for (int k = 0; k < 6; k++) level.sendParticles(GOLD, a.getX(), a.getY() + 0.5 + k * 0.5, a.getZ(), 3, 0.8, 0.1, 0.8, 0);
                for (LivingEntity v : near(level, a, a.position(), 2.4, 2.5)) if (hit.add(v.getUUID())) hit(a, v, dmg, a.position().subtract(dir), 1.3, 0.45);
            });
        }
        at(s, now + warn + run, () -> {
            Vec3 c = floor(level, a.position());
            level.playSound(null, a.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.6F);
            for (int r = 2; r <= 7; r += 1) ring(level, c, r, 6 * r);
            for (LivingEntity v : near(level, a, c, 7, 1.6)) if (v.onGround()) hit(a, v, dmg * 0.8F, c, 1.0, 0.55);
        });
        return warn + run + 14;
    }

    /** Smite: the mod's spikes follow one of you, five in a row (two of you, from the Mask Falls), each where you now stand. */
    private static int smite(ServerLevel level, AzazelEntity a, State s, List<Player> ps, int phase) {
        long now = level.getGameTime();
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
                    for (int w = 0; w < 24; w += 6) {
                        final int ww = w;
                        at(s, level.getGameTime() + w, () -> ring(level, where, 2.2 - ww * 0.07, 14));
                    }
                    spike(level, a, where);
                });
            }
        }
        return 10 + 5 * 13 + 40;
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
                level.playSound(null, a.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 4F, 0.6F);
                Vec3 o = floor(level, a.position());
                for (int t = 0; t < warn; t += 3) {
                    final int tt = t;
                    at(s, level.getGameTime() + t, () -> fan(level, o, dir, reach * (0.35 + 0.65 * tt / warn), 50));
                }
                at(s, level.getGameTime() + warn, () -> {
                    level.playSound(null, a.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 4F, 0.5F);
                    fan(level, o, dir, reach, 50);
                    fan(level, o.add(0, 0.8, 0), dir, reach, 50);
                    double cos = Math.cos(Math.toRadians(50));
                    for (LivingEntity v : near(level, a, o, reach, 3)) {
                        Vec3 to = flat(v.position().subtract(o));
                        if (to.dot(dir) >= cos) hit(a, v, dmg, o, 1.2, 0.4);
                    }
                });
            });
        }
        return cuts * (warn + 14) + 16;
    }

    private static void fan(ServerLevel level, Vec3 o, Vec3 dir, double r, int deg) {
        double base = Math.atan2(dir.z, dir.x);
        for (int d = -deg; d <= deg; d += 5) {
            double ang = base + Math.toRadians(d);
            boolean edge = Math.abs(d) >= deg - 4;
            for (double q = edge ? 1 : r; q <= r; q += edge ? 1.2 : 1) {
                level.sendParticles(GOLD, o.x + Math.cos(ang) * q, o.y + 0.15, o.z + Math.sin(ang) * q, 1, 0, 0, 0, 0);
            }
        }
    }

    // ------------------------------------------------------------------ what they share

    private static Vec3 floor(ServerLevel level, Vec3 p) {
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

    private static List<LivingEntity> near(ServerLevel level, AzazelEntity a, Vec3 at, double r, double up) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r, up, r),
                v -> v != a && v.isAlive() && !(v instanceof StatueEntity) && !(v instanceof StatueBossunitEntity)
                        && !(v instanceof Player p && (p.isCreative() || p.isSpectator())) && !a.isAlliedTo(v)
                        && !v.getType().getDescriptionId().contains("netherman") && v.position().subtract(at).horizontalDistance() <= r);
    }

    private static void hit(AzazelEntity a, LivingEntity v, float dmg, Vec3 from, double push, double lift) {
        v.invulnerableTime = 0;
        if (!v.hurt(a.damageSources().mobAttack(a), dmg)) return;
        Vec3 away = v.position().subtract(from).multiply(1, 0, 1);
        away = away.lengthSqr() < 1e-4 ? Vec3.ZERO : away.normalize().scale(push);
        v.push(away.x, lift, away.z);
        v.hurtMarked = true;
    }
}
