package com.groid.cinematics.added.m3h.brutal;

import static com.groid.cinematics.added.m3h.brutal.BrutalKit.*;

import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.M3hMobEffects;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * GROID: the M3H monsters' brutal moves (docs/proposals/M3H_BRUTAL_ATTACKS.md): three for each big monster, one or two for Bulldrome and Popo, each its own
 * (no two monsters share a mechanic), mostly body attacks, a few elemental. Chosen by situation (M3hDirector calls {@link #tick}): a player who keeps away
 * gets the gap-closers and the ranged ones, one under the body the area and grab moves, one who blocks the guard-breakers; the third move of each only once
 * it is enraged (below half health); after a move it may chain straight into another. Moves branch as they start (how many pounces, which side it
 * reappears on), so the same wind-up does not always end the same way. Animations: tools/gen_m3h_brutal.py (brutal_*).
 */
public final class Brutal {
    private Brutal() {}

    /** A move: its animation and length (its own clock), the gap to the target it is for, whether only enraged, and what it does. */
    record Move(String name, String anim, double seconds, double min, double max, boolean enraged, Consumer<LivingEntity> run) {}

    private static final Map<String, List<Move>> MOVES = new HashMap<>();
    private static final Map<LivingEntity, Integer> NEXT = new WeakHashMap<>();
    private static final Map<LivingEntity, String> LAST = new WeakHashMap<>();

    private static void add(String entity, String name, double seconds, double min, double max, boolean enraged, Consumer<LivingEntity> run) {
        MOVES.computeIfAbsent(entity, k -> new ArrayList<>()).add(new Move(name, "brutal_" + name, seconds, min, max, enraged, run));
    }

    /** Every move by name, for /groid m3h brutal and the autoshot. */
    public static List<String> names(LivingEntity e) {
        List<String> out = new ArrayList<>();
        for (Move m : MOVES.getOrDefault(e.getClass().getSimpleName(), List.of())) out.add(m.name());
        return out;
    }

    /** Runs one by name now (commands, autoshot). */
    public static boolean force(LivingEntity e, String name) {
        for (Move m : MOVES.getOrDefault(e.getClass().getSimpleName(), List.of()))
            if (m.name().equals(name)) {
                start(e, m);
                return true;
            }
        return false;
    }

    private static void start(LivingEntity e, Move m) {
        LivingEntity t = target(e);
        if (t != null) face(e, t.position());
        play(e, m.anim(), m.seconds());
        m.run().accept(e);
        LAST.put(e, m.name());
    }

    /**
     * From M3hDirector each tick it is free with a target. Returns true if it started a move. The gap between moves: 3 to 6 s of move time, a third less once
     * enraged; a combo (40%, enraged 60%) starts the next one as soon as this one ends.
     */
    public static boolean tick(LivingEntity e, LivingEntity t) {
        List<Move> list = MOVES.get(e.getClass().getSimpleName());
        if (list == null) return false;
        int now = e.tickCount;
        Integer next = NEXT.get(e);
        if (next == null) {
            NEXT.put(e, now + ticks(2 + e.getRandom().nextDouble() * 2));
            return false;
        }
        if (now < next) return false;
        boolean enraged = e.getHealth() < e.getMaxHealth() * 0.5F;
        double gap = Math.max(0, e.distanceTo(t) - size(e) - t.getBbWidth() * 0.5);
        boolean blocking = t instanceof Player p && p.isBlocking();
        List<Move> ok = new ArrayList<>();
        List<Integer> w = new ArrayList<>();
        int total = 0;
        for (Move m : list) {
            if (m.enraged() && !enraged) continue;
            if (gap < m.min() * M3hBoot.SCALE || gap > m.max() * M3hBoot.SCALE) continue;
            int weight = 10;
            if (m.name().equals(LAST.get(e))) weight = 2;                                 // rarely the same twice
            if (blocking && GUARD_BREAK.contains(m.name())) weight += 15;
            if (m.enraged()) weight += 6;
            ok.add(m);
            w.add(weight);
            total += weight;
        }
        if (ok.isEmpty()) return false;
        int roll = e.getRandom().nextInt(total);
        Move pick = ok.get(0);
        for (int i = 0; i < ok.size(); i++) {
            roll -= w.get(i);
            if (roll < 0) {
                pick = ok.get(i);
                break;
            }
        }
        start(e, pick);
        boolean combo = e.getRandom().nextFloat() < (enraged ? 0.6F : 0.4F);
        double rest = combo ? 0.2 : (3 + e.getRandom().nextDouble() * 3) * (enraged ? 0.66 : 1);
        NEXT.put(e, now + ticks(pick.seconds() + rest));
        return true;
    }

    /** Moves whose code moves the body (pounces, rolls, dives, dashes): the root track only comes off the model, the entity is not walked along it as well. */
    public static final java.util.Set<String> CODE_DRIVEN = java.util.Set.of("brutal_pounce_chain", "brutal_fang_drag", "brutal_rock_ambush", "brutal_shadow_vanish",
            "brutal_blade_rush", "brutal_flood_dive", "brutal_avalanche", "brutal_forklift", "brutal_juggernaut", "brutal_sleep_slam", "brutal_puffer", "brutal_ice_shark",
            "brutal_gore_chain", "brutal_stampede", "brutal_grapple");

    /** The moves that break a block (they come more often against a shield). */
    private static final java.util.Set<String> GUARD_BREAK = java.util.Set.of("hurl", "fang_drag", "rock_ambush", "hip_barrage", "avalanche", "forklift", "juggernaut", "puffer", "gore_chain", "tusk_toss");

    private static int r(LivingEntity e, int a, int b) {
        return a + e.getRandom().nextInt(b - a + 1);
    }

    private static final DustParticleOptions RED_EYE = new DustParticleOptions(new Vector3f(1F, 0.05F, 0.05F), 1.6F);
    private static final DustParticleOptions HONEY = new DustParticleOptions(new Vector3f(1F, 0.7F, 0.1F), 1.4F);
    private static final DustParticleOptions ACID = new DustParticleOptions(new Vector3f(0.5F, 0.95F, 0.2F), 1.5F);
    private static final DustParticleOptions SLEEP = new DustParticleOptions(new Vector3f(0.75F, 0.6F, 1F), 1.8F);
    private static final DustParticleOptions POISON = new DustParticleOptions(new Vector3f(0.55F, 0.15F, 0.75F), 1.8F);

    static {
        arzuros();
        barioth();
        basarios();
        nargacuga();
        plesioth();
        rhenokaika();
        tetsucabra();
        uragaan();
        zamtrios();
        bulldrome();
        popo();
    }

    // ---- Arzuros: a bear that grapples, a honey frenzy, a slab torn from the ground ------------------------------------------------------------------

    private static void arzuros() {
        add("ArzurosEntity", "grapple", 4.2, 0, 7, false, e -> {
            at(e, 0.9, () -> {
                LivingEntity t = target(e);
                if (t == null || e.distanceTo(t) > size(e) + 3.5 * M3hBoot.SCALE) {          // missed the pin: a swipe where it landed
                    hit(e, ahead(e, size(e) + 1, 1), 2.5, 12, 1.0, 0.4, null);
                    return;
                }
                sound(e, SoundEvents.POLAR_BEAR_WARNING, 3F, 0.6F);
                hold(e, t, 2.3, () -> ahead(e, size(e) * 0.6, 0.2));
                for (double s : new double[] {1.4, 2.0, 2.6}) at(e, s, () -> {
                    sound(e, SoundEvents.PLAYER_ATTACK_CRIT, 3F, 0.6F);
                    hit(e, t.position(), 1.2, 9, 0, 0, effect(M3hMobEffects.BLEEDING.get(), 100, 1));
                    blockFx(e, Blocks.REDSTONE_BLOCK.defaultBlockState(), t.position().add(0, 1, 0), 20, 0.4);
                });
                at(e, 3.3, () -> hit(e, t.position(), 1.5, 14, 2.2, 0.8, null));
            });
        });
        add("ArzurosEntity", "honey", 4.0, 0, 6, false, e -> {
            at(e, 1.35, () -> {
                sound(e, SoundEvents.HONEY_BLOCK_BREAK, 4F, 0.5F);
                hit(e, ahead(e, size(e), 0), 3.0, 14, 1.0, 0.6, null);
                Vec3 c = e.position();
                for (int i = 0; i < 14; i++) {        // honey splatters round it: sticky, no jumping
                    double a = e.getRandom().nextDouble() * Math.PI * 2, d = 2 + e.getRandom().nextDouble() * 5 * M3hBoot.SCALE;
                    temp(e, top(e, c.x + Math.cos(a) * d, c.z + Math.sin(a) * d), Blocks.HONEY_BLOCK.defaultBlockState(), 9);
                }
                fx(e, HONEY, c.add(0, 0.5, 0), 120, 4, 0.1);
            });
            for (double s : new double[] {1.8, 2.25, 2.7, 3.15, 3.6}) at(e, s, () -> {
                sound(e, SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.7F);
                hit(e, ahead(e, size(e) + 1.2, 1), 2.4, 8, 0.4, 0.2, effect(M3hMobEffects.BLEEDING.get(), 60, 0));
            });
        });
        add("ArzurosEntity", "hurl", 3.35, 3, 26, true, e -> {
            BlockState[] slab = {Blocks.COARSE_DIRT.defaultBlockState()};
            at(e, 0.8, () -> {
                BlockPos p = top(e, ahead(e, size(e) + 1, 0).x, ahead(e, size(e) + 1, 0).z).below();
                BlockState s = sl(e).getBlockState(p);
                if (!s.isAir() && s.getDestroySpeed(sl(e), p) >= 0) slab[0] = s;
                blockFx(e, slab[0], Vec3.atCenterOf(p).add(0, 1, 0), 60, 1.2);
                sound(e, SoundEvents.ROOTED_DIRT_BREAK, 4F, 0.5F);
            });
            at(e, 1.8, () -> {
                LivingEntity t = target(e);
                if (t == null) return;
                Vec3 lead = t.position().add(t.getDeltaMovement().scale(12));
                hurl(e, e.position().add(0, e.getBbHeight() + 1, 0), lead, slab[0], 26, land -> {
                    soundAt(e, land, SoundEvents.GENERIC_EXPLODE, 3F, 0.8F);
                    blockFx(e, slab[0], land, 80, 1.6);
                    hit(e, land, 3.2, 18, 1.4, 0.7, effect(M3hMobEffects.GUARD_CRUSH.get(), 120, 0));
                });
            });
        });
    }

    // ---- Barioth: pounces on its own ice, a wall of frost, the fang drag ---------------------------------------------------------------------------------

    private static void barioth() {
        add("BariothEntity", "pounce_chain", 3.15, 2, 22, false, e -> {
            int n = r(e, 2, 3);                    // two or three pounces before the slide: a branch
            for (int i = 0; i < n; i++) {
                double s = i * 0.67;
                at(e, s, () -> {
                    LivingEntity t = target(e);
                    if (t == null) return;
                    face(e, t.position());
                    Vec3 d = dirTo(e, t.position()).scale(Math.min(1.6, (e.distanceTo(t) - size(e)) / 6));
                    e.setDeltaMovement(d.x, 0.55, d.z);
                    e.hurtMarked = true;
                });
                at(e, s + 0.55, () -> {
                    sound(e, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 3F, 0.6F);
                    hit(e, ahead(e, size(e), 0.5), 2.8, 16, 1.0, 0.5, effect(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                });
            }
            at(e, 2.1, () -> {                    // the slide: a ring of ice under it, the tail spins
                Vec3 c = e.position();
                for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) if (x * x + z * z <= 16)
                    tempGround(e, top(e, c.x + x * M3hBoot.SCALE, c.z + z * M3hBoot.SCALE), Blocks.BLUE_ICE.defaultBlockState(), 10);
                fx(e, ParticleTypes.SNOWFLAKE, c.add(0, 1, 0), 120, 4, 0.2);
            });
            at(e, 2.5, () -> {
                sound(e, SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.5F);
                hit(e, e.position(), 4.5, 22, 2.2, 0.6, null);
            });
        });
        add("BariothEntity", "frost_wall", 4.7, 4, 24, false, e -> {
            each(e, 1.6, 3.0, 0.3, k -> {           // the breath: a cone of frost that freezes
                LivingEntity t = target(e);
                Vec3 m = ahead(e, size(e) + 1, e.getBbHeight() * 0.6);
                Vec3 to = t == null ? ahead(e, 14, 1) : t.position().add(0, 1, 0);
                for (int i = 1; i <= 8; i++) fx(e, ParticleTypes.SNOWFLAKE, m.lerp(to, i / 8.0), 6, 0.6, 0.05);
                hitLine(e, m, to, 1.3, 5, 0.3, 0, v -> v.setTicksFrozen(Math.min(v.getTicksRequiredToFreeze() + 120, v.getTicksFrozen() + 60)));
            });
            at(e, 2.2, () -> {                     // pillars round the player, behind them: the way out shut
                LivingEntity t = target(e);
                if (t == null) return;
                Vec3 back = dirTo(e, t.position());
                for (int i = -4; i <= 4; i++) {
                    double a = Math.atan2(back.z, back.x) + i * 0.32;
                    Vec3 p = t.position().add(Math.cos(a) * 4, 0, Math.sin(a) * 4);
                    BlockPos b = top(e, p.x, p.z);
                    for (int h = 0; h < 4; h++) temp(e, b.above(h), Blocks.PACKED_ICE.defaultBlockState(), 3.2);
                }
                sound(e, SoundEvents.GLASS_PLACE, 4F, 0.5F);
            });
            at(e, 4.0, () -> {                     // they burst
                LivingEntity t = target(e);
                if (t == null) return;
                sound(e, SoundEvents.GLASS_BREAK, 4F, 0.6F);
                blockFx(e, Blocks.PACKED_ICE.defaultBlockState(), t.position().add(0, 1.5, 0), 120, 3);
                hit(e, t.position(), 4.6, 16, 0.8, 0.4, v -> v.setTicksFrozen(v.getTicksRequiredToFreeze() + 100));
            });
        });
        add("BariothEntity", "fang_drag", 5.65, 0, 10, true, e -> {
            at(e, 0.6, () -> {
                LivingEntity t = target(e);
                if (t == null || e.distanceTo(t) > size(e) + 4 * M3hBoot.SCALE) return;
                sound(e, SoundEvents.EVOKER_FANGS_ATTACK, 4F, 0.6F);
                hit(e, t.position(), 1.2, 12, 0, 0, effect(M3hMobEffects.BLEEDING.get(), 120, 1));
                hold(e, t, 3.2, () -> ahead(e, size(e) + 0.6, 0.6));
                every(e, 1.4, 2.0, k -> {          // the drag: it runs with the player in its jaws
                    Vec3 f = ahead(e, 1, 0).subtract(e.position()).normalize().scale(0.55);
                    e.setDeltaMovement(f.x, e.getDeltaMovement().y, f.z);
                    if (k % 4 == 0) blockFx(e, sl(e).getBlockState(e.blockPosition().below()), t.position(), 12, 0.6);
                    if (k % 6 == 0) {
                        t.invulnerableTime = 0;
                        hit(e, t.position(), 1, 3, 0, 0, null);
                    }
                });
                at(e, 4.0, () -> {
                    sound(e, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 4F, 0.5F);
                    t.invulnerableTime = 0;
                    hit(e, t.position(), 1.5, 24, 2.8, 1.0, null);
                });
            });
        });
    }

    // ---- Basarios: three gases then fire, the rock that is not a rock, the sweeping flame -------------------------------------------------------------------

    private static AreaEffectCloud cloud(LivingEntity e, Vec3 at, float r, int ticks, DustParticleOptions p, MobEffectInstance... fx) {
        AreaEffectCloud c = new AreaEffectCloud(e.level(), at.x, at.y, at.z);
        c.setOwner(e);
        c.setRadius(r * M3hBoot.SCALE);
        c.setDuration(ticks);
        c.setRadiusPerTick(0);
        c.setWaitTime(4);
        c.setParticle(p);
        for (MobEffectInstance m : fx) c.addEffect(m);
        e.level().addFreshEntity(c);
        return c;
    }

    private static void basarios() {
        add("BasariosEntity", "gas_vents", 5.45, 0, 9, false, e -> {
            List<AreaEffectCloud> gas = new ArrayList<>();
            at(e, 0.9, () -> {
                sound(e, SoundEvents.FIRE_EXTINGUISH, 4F, 0.4F);
                gas.add(cloud(e, ahead(e, -1, 0), 5, ticks(4.6), SLEEP, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3), new MobEffectInstance(MobEffects.BLINDNESS, 60, 0)));
            });
            at(e, 2.1, () -> {
                sound(e, SoundEvents.FIRE_EXTINGUISH, 4F, 0.6F);
                gas.add(cloud(e, ahead(e, size(e) + 2, 0), 5, ticks(3.4), POISON, new MobEffectInstance(MobEffects.POISON, 100, 1)));
            });
            at(e, 4.1, () -> {                     // the spark: every cloud still hanging goes up
                for (AreaEffectCloud c : gas) {
                    if (c.isRemoved()) continue;
                    Vec3 p = c.position();
                    soundAt(e, p, SoundEvents.GENERIC_EXPLODE, 4F, 0.7F);
                    fx(e, ParticleTypes.FLAME, p.add(0, 1, 0), 200, c.getRadius() * 0.6, 0.15);
                    fx(e, ParticleTypes.EXPLOSION, p.add(0, 1, 0), 6, c.getRadius() * 0.5, 0);
                    hit(e, p, c.getRadius() / M3hBoot.SCALE + 1, 24, 1.2, 0.6, v -> v.setSecondsOnFire(6));
                    c.discard();
                }
            });
        });
        add("BasariosEntity", "rock_ambush", 5.7, 2, 24, false, e -> {
            at(e, 1.0, () -> {
                e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, ticks(2.8), 4, false, false));
                blockFx(e, Blocks.STONE.defaultBlockState(), e.position().add(0, 1, 0), 80, 2);
            });
            every(e, 1.2, 2.3, k -> {             // under the ground, it comes for the player: only the rubble shows
                LivingEntity t = target(e);
                if (t == null) return;
                Vec3 d = dirTo(e, t.position()).scale(0.6);
                e.setDeltaMovement(d.x, e.getDeltaMovement().y, d.z);
                if (k % 3 == 0) blockFx(e, sl(e).getBlockState(e.blockPosition().below()), e.position().add(0, 0.5, 0), 14, 1.2);
                if (k % 10 == 0) sound(e, SoundEvents.GRAVEL_BREAK, 2F, 0.4F);
            });
            at(e, 3.65, () -> {
                sound(e, SoundEvents.GENERIC_EXPLODE, 5F, 0.5F);
                fx(e, ParticleTypes.LAVA, e.position().add(0, 1, 0), 60, 2.5, 0.4);
                blockFx(e, Blocks.MAGMA_BLOCK.defaultBlockState(), e.position().add(0, 2, 0), 120, 3);
                hit(e, e.position(), 4.0, 28, 0.6, 1.4, v -> v.setSecondsOnFire(4));
                for (int i = 0; i < 6; i++) {    // the geyser throws magma rocks out
                    double a = i * Math.PI / 3;
                    hurl(e, e.position().add(0, e.getBbHeight(), 0), e.position().add(Math.cos(a) * 7, 0, Math.sin(a) * 7), Blocks.MAGMA_BLOCK.defaultBlockState(), 22,
                            land -> {
                                fx(e, ParticleTypes.LAVA, land, 12, 0.6, 0.2);
                                hit(e, land, 1.6, 10, 0.4, 0.4, v -> v.setSecondsOnFire(3));
                            });
                }
            });
        });
        add("BasariosEntity", "flame_sweep", 4.65, 0, 14, true, e -> {
            every(e, 1.3, 1.9, k -> {
                if (k % 2 != 0) return;
                double f = k / (double) ticks(1.9);
                float yaw = e.yBodyRot + (float) (-55 + 110 * f);
                Vec3 dir = Vec3.directionFromRotation(10, yaw);
                Vec3 m = ahead(e, size(e) + 0.5, e.getBbHeight() * 0.5);
                for (int i = 1; i <= 12; i++) {
                    Vec3 p = m.add(dir.scale(i * M3hBoot.SCALE));
                    fx(e, ParticleTypes.FLAME, p, 4, 0.4, 0.04);
                    if (i % 4 == 0 && k % 6 == 0) {
                        BlockPos b = top(e, p.x, p.z);
                        if (sl(e).getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) temp(e, b, Blocks.FIRE.defaultBlockState(), 6);
                    }
                }
                hitLine(e, m, m.add(dir.scale(12 * M3hBoot.SCALE)), 1.2, 4, 0.2, 0, v -> v.setSecondsOnFire(5));
                if (k % 8 == 0) sound(e, SoundEvents.BLAZE_SHOOT, 3F, 0.5F);
            });
        });
    }

    // ---- Nargacuga: gone and behind you, the needle volleys, the blade rush ----------------------------------------------------------------------------------

    private static void nargacuga() {
        add("NargacugaEntity", "shadow_vanish", 2.95, 0, 20, false, e -> {
            at(e, 0.35, () -> {
                e.setInvisible(true);
                fx(e, ParticleTypes.LARGE_SMOKE, e.position().add(0, 1.5, 0), 80, 2, 0.05);
                sound(e, SoundEvents.ENDERMAN_TELEPORT, 3F, 0.4F);
            });
            every(e, 0.4, 0.6, k -> fx(e, RED_EYE, e.getEyePosition(), 2, 0.1, 0));
            at(e, 1.0, () -> {                     // behind, or at its side: which, it decides now
                LivingEntity t = target(e);
                if (t == null) return;
                Vec3 look = Vec3.directionFromRotation(0, t.getYRot());
                Vec3 side = new Vec3(-look.z, 0, look.x).scale(e.getRandom().nextBoolean() ? 1 : -1);
                Vec3 at = t.position().add((e.getRandom().nextFloat() < 0.6F ? look.scale(-1) : side).scale(size(e) + 2.5));
                e.teleportTo(at.x, ground(sl(e), at.x, at.z), at.z);
                face(e, t.position());
            });
            at(e, 1.25, () -> {
                e.setInvisible(false);
                fx(e, ParticleTypes.LARGE_SMOKE, e.position().add(0, 1.5, 0), 40, 1.5, 0.05);
            });
            at(e, 1.55, () -> {
                sound(e, SoundEvents.PLAYER_ATTACK_SWEEP, 4F, 0.5F);
                hit(e, ahead(e, size(e) + 1, 1), 3.0, 22, 1.6, 0.5, effect(M3hMobEffects.BLEEDING.get(), 120, 1));
            });
        });
        add("NargacugaEntity", "needle_barrage", 3.95, 4, 30, false, e -> {
            for (double s : new double[] {0.7, 1.25, 1.8}) {
                boolean last = s > 1.7;
                at(e, s, () -> {
                    LivingEntity t = target(e);
                    if (t == null) return;
                    Vec3 aim = last ? t.position().add(t.getDeltaMovement().scale(14)) : t.position();   // the last volley where you are going
                    sound(e, SoundEvents.FIREWORK_ROCKET_SHOOT, 3F, 0.6F);
                    Vec3 from = e.position().add(0, e.getBbHeight() * 1.1, 0);
                    for (int i = -2; i <= 2; i++) {
                        var b = new com.groid.cinematics.added.m3h.entity.NargacugaBulletEntity(com.groid.cinematics.added.m3h.M3hEntities.NARGACUGA_BULLET.get(), e.level());
                        b.setOwner(e);
                        b.setPos(from.x, from.y, from.z);
                        b.setBaseDamage(9 * M3hBoot.power(e));
                        Vec3 d = aim.add(0, 1, 0).subtract(from);
                        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)) + i * 9F;
                        float pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z)));
                        b.shootFromRotation(e, pitch, yaw, 0, 2.6F, 0.5F);
                        e.level().addFreshEntity(b);
                    }
                });
            }
        });
        add("NargacugaEntity", "blade_rush", 3.35, 0, 18, true, e -> {
            int n = r(e, 3, 4);
            for (int i = 0; i < n; i++) {
                int k = i;
                at(e, i * 0.6, () -> {
                    LivingEntity t = target(e);
                    if (t == null) return;
                    Vec3 start = e.position();
                    Vec3 d = dirTo(e, t.position()).yRot((float) Math.toRadians(k % 2 == 0 ? 35 : -35));
                    Vec3 end = t.position().add(d.scale(4));
                    e.setDeltaMovement(end.subtract(start).scale(0.18).multiply(1, 0, 1));
                    e.hurtMarked = true;
                    sound(e, SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.8F);
                    at(e, 0.5, () -> {             // the slash line opens a moment later
                        for (int j = 0; j <= 10; j++) fx(e, ParticleTypes.SWEEP_ATTACK, start.lerp(end, j / 10.0).add(0, 1, 0), 1, 0, 0);
                        hitLine(e, start, end, 1.4, 14, 0.4, 0.3, effect(M3hMobEffects.BLEEDING.get(), 100, 1));
                    });
                });
            }
        });
    }

    // ---- Plesioth: the cutting jet, three hip checks, the dive through the ground ------------------------------------------------------------------------------

    private static void plesioth() {
        add("PlesiothEntity", "jet_sweep", 5.1, 3, 26, false, e -> {
            every(e, 1.4, 2.0, k -> {
                double f = k / (double) ticks(2.0);
                float yaw = e.yBodyRot + (float) (-50 + 100 * f);
                Vec3 dir = Vec3.directionFromRotation(4, yaw);
                Vec3 m = ahead(e, size(e) + 0.5, e.getBbHeight() * 0.55);
                Vec3 end = m.add(dir.scale(18 * M3hBoot.SCALE));
                for (int i = 1; i <= 14; i++) {
                    Vec3 p = m.lerp(end, i / 14.0);
                    fx(e, ParticleTypes.SPLASH, p, 6, 0.2, 0.2);
                    if (i % 3 == 0) fx(e, ParticleTypes.BUBBLE, p, 3, 0.2, 0.05);
                    if (k % 3 == 0) smash(e, p, 0, 1, 0.6F);
                }
                hitLine(e, m, end, 1.0, 6, 1.6, 0.2, null);
                if (k % 6 == 0) sound(e, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3F, 0.5F);
            });
        });
        add("PlesiothEntity", "hip_barrage", 5.55, 0, 6, false, e -> {
            boolean skip = e.getRandom().nextFloat() < 0.35F;                       // a feint: the second check may not come
            double[] at = skip ? new double[] {1.2, 3.9} : new double[] {1.2, 2.6, 3.9};
            for (int i = 0; i < at.length; i++) {
                boolean last = i == at.length - 1;
                at(e, at[i], () -> {
                    sound(e, SoundEvents.WARDEN_SONIC_BOOM, 3F, 0.7F);
                    sound(e, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 3F, 0.6F);
                    hit(e, e.position(), 4.2, 24, 2.6, 0.5, effect(M3hMobEffects.GUARD_CRUSH.get(), 100, 0));
                    if (last) {                    // the spray that sends you to sleep
                        fx(e, SLEEP, e.position().add(0, 2, 0), 200, 5, 0.1);
                        hit(e, e.position(), 6.5, 0, 0, 0, v -> {
                            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 5));
                            v.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0));
                            v.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 80, 3));
                        });
                    }
                });
            }
        });
        add("PlesiothEntity", "flood_dive", 6.5, 2, 28, true, e -> diveAndBurst(e, 0.6, 3.8, ParticleTypes.SPLASH, Blocks.WATER.defaultBlockState(), 30, b -> {
            for (int i = 0; i < 40; i++) fx(e, ParticleTypes.FALLING_WATER, e.position().add(0, 4, 0), 20, 3, 0.1);
        }));
    }

    /** Under the ground: invisible but for the fin's spray, it tracks the target, then bursts up under it (Plesioth's flood dive, Zamtrios's ice shark). */
    private static void diveAndBurst(LivingEntity e, double down, double up, net.minecraft.core.particles.ParticleOptions trail, BlockState wake, float dmg, Consumer<Vec3> burst) {
        at(e, down, () -> {
            e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, ticks(up - down), 4, false, false));
            e.setInvisible(true);
            blockFx(e, sl(e).getBlockState(e.blockPosition().below()), e.position().add(0, 0.5, 0), 80, 2);
        });
        every(e, down + 0.2, up - down - 0.3, k -> {
            LivingEntity t = target(e);
            if (t == null) return;
            Vec3 d = dirTo(e, t.position()).scale(Math.min(0.9, e.distanceTo(t) * 0.1));
            e.setDeltaMovement(d.x, e.getDeltaMovement().y, d.z);
            Vec3 fin = e.position().add(0, 0.6, 0);
            fx(e, trail, fin, 6, 0.4, 0.15);
            if (k % 2 == 0) blockFx(e, sl(e).getBlockState(e.blockPosition().below()), fin, 6, 0.6);
            if (k % 12 == 0) sound(e, SoundEvents.GRAVEL_BREAK, 2F, 0.6F);
        });
        at(e, up - 0.4, () -> fx(e, trail, e.position().add(0, 0.5, 0), 120, size(e), 0.3));   // the warning: the ground churns
        at(e, up, () -> {
            e.setInvisible(false);
            sound(e, SoundEvents.GENERIC_EXPLODE, 5F, 0.6F);
            blockFx(e, wake, e.position().add(0, 1, 0), 150, size(e) + 1);
            hit(e, e.position(), size(e) / M3hBoot.SCALE + 2.5, dmg, 0.4, 1.7, null);
            burst.accept(e.position());
        });
    }

    // ---- Rhenokaika: the charge that does not stop, its own boulders, the quake --------------------------------------------------------------------------------

    private static void rhenokaika() {
        add("RhenokaikaEntity", "avalanche", 7.5, 4, 40, false, e -> {
            int n = r(e, 2, 3);
            for (int i = 0; i < n; i++) {
                double s = 0.5 + i * 1.8;
                at(e, s, () -> {
                    LivingEntity t = target(e);
                    if (t != null) face(e, t.position());
                    sound(e, SoundEvents.RAVAGER_ROAR, 3F, 0.7F);
                });
                every(e, s + 0.1, 1.5, k -> {
                    Vec3 f = ahead(e, 1, 0).subtract(e.position()).normalize().scale(0.95);
                    e.setDeltaMovement(f.x, e.getDeltaMovement().y, f.z);
                    Vec3 front = ahead(e, size(e) + 0.6, 0);
                    if (k % 2 == 0) smash(e, front, (int) Math.ceil(size(e)), (int) Math.ceil(e.getBbHeight()), 2.0F);
                    if (k % 3 == 0) {
                        blockFx(e, sl(e).getBlockState(e.blockPosition().below()), e.position(), 10, size(e));
                        hit(e, front, 2.6, 20, 2.2, 1.0, null);
                    }
                });
            }
        });
        add("RhenokaikaEntity", "boulder_juggle", 4.35, 4, 30, false, e -> {
            for (double s : new double[] {1.3, 2.7}) at(e, s, () -> {
                LivingEntity t = target(e);
                if (t == null) return;
                Vec3 at = t.position().add(t.getDeltaMovement().scale(18)).add(e.getRandom().nextGaussian(), 0, e.getRandom().nextGaussian());
                hurl(e, e.position().add(0, e.getBbHeight() + 1, 0), at, Blocks.COBBLESTONE.defaultBlockState(), 22, land -> {
                    soundAt(e, land, SoundEvents.GENERIC_EXPLODE, 3F, 0.9F);
                    blockFx(e, Blocks.COBBLESTONE.defaultBlockState(), land, 60, 1.4);
                    hit(e, land, 3.0, 18, 1.2, 0.6, null);
                });
            });
            at(e, 3.6, () -> {                     // the third rolls along the ground
                LivingEntity t = target(e);
                if (t == null) return;
                Vec3 d = dirTo(e, t.position());
                Vec3[] p = {ahead(e, size(e) + 1, 0.5)};
                every(e, 0, 2.0, k -> {
                    p[0] = p[0].add(d.scale(0.9));
                    p[0] = new Vec3(p[0].x, ground(sl(e), p[0].x, p[0].z) + 0.5, p[0].z);
                    blockFx(e, Blocks.COBBLESTONE.defaultBlockState(), p[0], 10, 0.6);
                    if (k % 2 == 0) hit(e, p[0], 1.8, 14, 1.4, 0.8, null);
                });
            });
        });
        add("RhenokaikaEntity", "quake_stomp", 4.2, 0, 16, true, e -> at(e, 2.0, () -> {
            sound(e, SoundEvents.GENERIC_EXPLODE, 5F, 0.4F);
            int lines = r(e, 5, 7);
            double off = e.getRandom().nextDouble() * Math.PI;
            for (int l = 0; l < lines; l++) {
                double a = off + l * Math.PI * 2 / lines;
                for (int i = 1; i <= 8; i++) {
                    Vec3 p = e.position().add(Math.cos(a) * i * 1.6 * M3hBoot.SCALE, 0, Math.sin(a) * i * 1.6 * M3hBoot.SCALE);
                    at(e, i * 0.12, () -> {      // each fissure runs outward and erupts
                        Vec3 g = new Vec3(p.x, ground(sl(e), p.x, p.z), p.z);
                        BlockState s = sl(e).getBlockState(BlockPos.containing(g).below());
                        blockFx(e, s.isAir() ? Blocks.DIRT.defaultBlockState() : s, g.add(0, 0.6, 0), 25, 0.6);
                        hit(e, g, 1.6, 14, 0.2, 1.1, null);
                    });
                }
            }
        }));
    }

    // ---- Tetsucabra: the forklift toss, its own boulders bombarded, the acid ---------------------------------------------------------------------------------

    private static void tetsucabra() {
        add("TetsucabraEntity", "forklift", 4.55, 0, 7, false, e -> {
            at(e, 0.9, () -> {
                LivingEntity t = target(e);
                if (t == null || e.distanceTo(t) > size(e) + 3 * M3hBoot.SCALE) return;
                hold(e, t, 0.4, () -> ahead(e, size(e) + 0.4, 1.2));
                at(e, 1.25, () -> {                // up it goes, and it follows to where it will land
                    sound(e, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 4F, 0.5F);
                    t.invulnerableTime = 0;
                    hit(e, t.position(), 1.2, 14, 0, 0, null);
                    t.setDeltaMovement(dirTo(e, t.position()).scale(0.6).add(0, 1.6, 0));
                    t.hurtMarked = true;
                });
                at(e, 1.5, () -> {
                    Vec3 land = t.position().add(t.getDeltaMovement().multiply(1, 0, 1).scale(18));
                    Vec3 d = land.subtract(e.position());
                    e.setDeltaMovement(d.x / 16, 1.0, d.z / 16);
                    e.hurtMarked = true;
                });
                at(e, 3.0, () -> {
                    sound(e, SoundEvents.GENERIC_EXPLODE, 4F, 0.6F);
                    hit(e, e.position(), 4.0, 26, 1.2, 0.5, effect(M3hMobEffects.GUARD_CRUSH.get(), 120, 0));
                });
            });
        });
        add("TetsucabraEntity", "bombard", 6.05, 5, 32, false, e -> {
            for (double s : new double[] {1.8, 2.65, 3.5}) at(e, s, () -> {
                LivingEntity t = target(e);
                if (t == null) return;
                Vec3 at = t.position().add(t.getDeltaMovement().scale(20)).add(e.getRandom().nextGaussian() * 1.5, 0, e.getRandom().nextGaussian() * 1.5);
                hurl(e, ahead(e, size(e) + 1, e.getBbHeight() + 0.5), at, Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 24, land -> {
                    e.level().explode(e, land.x, land.y, land.z, 2.5F, Level.ExplosionInteraction.NONE);
                    hit(e, land, 3.2, 12, 0.8, 0.5, null);
                });
            });
        });
        add("TetsucabraEntity", "acid_mortar", 5.25, 3, 26, true, e -> {
            for (double s : new double[] {1.7, 2.8, 3.9}) at(e, s, () -> {
                LivingEntity t = target(e);
                if (t == null) return;
                Vec3 from = ahead(e, size(e) + 0.5, e.getBbHeight() * 0.8);
                Vec3 to = t.position().add(t.getDeltaMovement().scale(16)).add(e.getRandom().nextGaussian() * 2, 0, e.getRandom().nextGaussian() * 2);
                sound(e, SoundEvents.LLAMA_SPIT, 4F, 0.4F);
                for (int i = 0; i <= 10; i++) {   // the glob's arc
                    double f = i / 10.0;
                    Vec3 p = from.lerp(to, f).add(0, Math.sin(f * Math.PI) * 6, 0);
                    at(e, f * 0.9, () -> fx(e, ACID, p, 6, 0.2, 0));
                }
                at(e, 0.95, () -> {               // the pool: it eats armour
                    fx(e, ACID, to.add(0, 0.3, 0), 60, 2, 0.05);
                    cloud(e, to, 3, ticks(6), ACID, new MobEffectInstance(MobEffects.POISON, 60, 1));
                    each(e, 0, 6, 0.5, k -> hit(e, to, 3, 2, 0, 0, v -> {
                        for (var slot : net.minecraft.world.entity.EquipmentSlot.values())
                            if (slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.ARMOR && !v.getItemBySlot(slot).isEmpty())
                                v.getItemBySlot(slot).hurtAndBreak(6, v, x -> x.broadcastBreakEvent(slot));
                    }));
                });
            });
        });
    }

    // ---- Uragaan: the roll that hunts, the slag minefield, the sleep slam ------------------------------------------------------------------------------------------

    private static final Map<LivingEntity, List<BlockPos>> MINES = new WeakHashMap<>();

    private static void roll(LivingEntity e, double from, double seconds) {
        at(e, from, () -> {
            LivingEntity t = target(e);
            if (t != null) face(e, t.position());
            sound(e, SoundEvents.GRINDSTONE_USE, 4F, 0.4F);
        });
        Vec3[] dir = {null};
        every(e, from + 0.05, seconds, k -> {
            if (dir[0] == null) dir[0] = ahead(e, 1, 0).subtract(e.position()).normalize();
            if (e.horizontalCollision) {                       // off a wall: it turns back for the target
                LivingEntity t = target(e);
                dir[0] = t == null ? dir[0].scale(-1) : dirTo(e, t.position());
                sound(e, SoundEvents.ANVIL_LAND, 3F, 0.5F);
            }
            e.setDeltaMovement(dir[0].x * 1.05, e.getDeltaMovement().y, dir[0].z * 1.05);
            if (k % 2 == 0) smash(e, ahead(e, size(e) + 0.5, 0), (int) Math.ceil(size(e)), (int) Math.ceil(e.getBbHeight()), 1.5F);
            if (k % 3 == 0) {
                blockFx(e, sl(e).getBlockState(e.blockPosition().below()), e.position(), 14, size(e));
                hit(e, e.position(), size(e) / M3hBoot.SCALE + 1.5, 24, 2.0, 0.9, null);
            }
        });
    }

    /** From M3hRootMotion when a one-shot starts: Uragaan's jaw slams set off its mines (the original's slam sets off its explosive rocks). */
    public static void onAnim(LivingEntity e, String anim) {
        if (!e.getClass().getSimpleName().equals("UragaanEntity") || !anim.matches("uragaanattack[1245]|brutal_sleep_slam")) return;
        at(e, 1.6, () -> detonate(e));
    }

    private static void detonate(LivingEntity e) {
        List<BlockPos> mines = MINES.remove(e);
        if (mines == null) return;
        int i = 0;
        for (BlockPos p : mines) {
            at(e, 0.1 * i++, () -> boom(e, p));
        }
    }

    private static void boom(LivingEntity e, BlockPos p) {
        if (!sl(e).getBlockState(p).is(Blocks.MAGMA_BLOCK)) return;
        sl(e).setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        Vec3 c = Vec3.atCenterOf(p);
        e.level().explode(e, c.x, c.y, c.z, 2.0F, Level.ExplosionInteraction.NONE);
        hit(e, c, 2.6, 14, 0.8, 0.6, v -> v.setSecondsOnFire(3));
    }

    private static void uragaan() {
        add("UragaanEntity", "juggernaut", 7.0, 3, 40, false, e -> {
            int n = r(e, 2, 3);
            for (int i = 0; i < n; i++) roll(e, 0.3 + i * 2.2, 1.9);
        });
        add("UragaanEntity", "slag_mines", 6.0, 3, 30, false, e -> {
            for (double s : new double[] {1.5, 2.5, 3.5}) at(e, s, () -> {
                LivingEntity t = target(e);
                if (t == null) return;
                sound(e, SoundEvents.LAVA_POP, 4F, 0.5F);
                for (int i = 0; i < 3; i++) {
                    Vec3 at = t.position().add(e.getRandom().nextGaussian() * 4, 0, e.getRandom().nextGaussian() * 4);
                    hurl(e, ahead(e, size(e) + 0.5, e.getBbHeight() * 0.7), at, Blocks.MAGMA_BLOCK.defaultBlockState(), 20, land -> {
                        BlockPos p = top(e, land.x, land.z);
                        temp(e, p, Blocks.MAGMA_BLOCK.defaultBlockState(), 12);
                        MINES.computeIfAbsent(e, k -> new ArrayList<>()).add(p);
                        fx(e, ParticleTypes.LAVA, Vec3.atCenterOf(p), 6, 0.3, 0.1);
                        at(e, 5 + e.getRandom().nextDouble() * 2, () -> boom(e, p));     // or sooner, when its jaw comes down
                    });
                }
            });
        });
        add("UragaanEntity", "sleep_slam", 6.15, 0, 8, true, e -> {
            at(e, 2.6, () -> {
                sound(e, SoundEvents.GENERIC_EXPLODE, 5F, 0.5F);
                hit(e, ahead(e, size(e) + 1, 0), 4.0, 30, 1.0, 0.6, null);
                cloud(e, ahead(e, size(e) + 1, 0), 6, ticks(6), SLEEP, new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 5),
                        new MobEffectInstance(MobEffects.BLINDNESS, 80, 0), new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 80, 3));
            });
            at(e, 4.8, () -> {                     // a sleeper gets rolled over
                LivingEntity t = target(e);
                if (t != null && t.hasEffect(MobEffects.BLINDNESS)) roll(e, 0, 1.4);
            });
        });
    }

    // ---- Zamtrios: the pufferfish, the shark under the ground, the armour that flies off --------------------------------------------------------------------------

    private static void zamtrios() {
        add("ZamtriosEntity", "puffer", 5.25, 0, 14, false, e -> {
            for (double s : new double[] {1.4, 1.8, 2.2, 2.6, 3.0}) at(e, s, () -> {
                LivingEntity t = target(e);
                if (t == null) return;
                Vec3 d = dirTo(e, t.position()).scale(Math.min(0.8, e.distanceTo(t) * 0.08));
                e.setDeltaMovement(d.x, 0.55, d.z);
                e.hurtMarked = true;
                at(e, 0.35, () -> {
                    sound(e, SoundEvents.SLIME_SQUISH, 4F, 0.4F);
                    hit(e, e.position(), size(e) / M3hBoot.SCALE + 1.5, 12, 1.2, 0.5, null);
                });
            });
            at(e, 3.55, () -> {                    // the air goes out of it at once
                sound(e, SoundEvents.WARDEN_SONIC_BOOM, 4F, 1.2F);
                fx(e, ParticleTypes.CLOUD, e.position().add(0, 1.5, 0), 160, 4, 0.5);
                fx(e, ParticleTypes.SNOWFLAKE, e.position().add(0, 1.5, 0), 100, 4, 0.4);
                hit(e, e.position(), 8, 18, 3.2, 1.0, null);
            });
        });
        add("ZamtriosEntity", "ice_shark", 6.3, 3, 30, false, e -> diveAndBurst(e, 0.6, 3.8, ParticleTypes.SNOWFLAKE, Blocks.PACKED_ICE.defaultBlockState(), 30, at -> {
            for (int i = 0; i < 8; i++) {          // a ring of ice spikes round the burst
                double a = i * Math.PI / 4;
                BlockPos b = top(e, at.x + Math.cos(a) * 3.5 * M3hBoot.SCALE, at.z + Math.sin(a) * 3.5 * M3hBoot.SCALE);
                for (int h = 0; h < 3; h++) temp(e, b.above(h), Blocks.PACKED_ICE.defaultBlockState(), 7);
            }
        }));
        add("ZamtriosEntity", "armour_shed", 3.5, 0, 22, true, e -> {
            at(e, 1.45, () -> {
                sound(e, SoundEvents.GLASS_BREAK, 5F, 0.5F);
                blockFx(e, Blocks.ICE.defaultBlockState(), e.position().add(0, 1.5, 0), 200, 3);
                List<LivingEntity> foes = hit(e, e.position(), 16, 0, 0, 0, null);
                for (int s = 0; s < 12; s++) {     // each shard flies at someone in reach, a little late
                    if (foes.isEmpty()) break;
                    LivingEntity v = foes.get(s % foes.size());
                    Vec3 from = e.position().add(e.getRandom().nextGaussian() * 2, 1.5 + e.getRandom().nextDouble() * 2, e.getRandom().nextGaussian() * 2);
                    double delay = 0.1 * s;
                    for (int i = 0; i <= 6; i++) {
                        int k = i;
                        at(e, delay + i * 0.06, () -> fx(e, ParticleTypes.SNOWFLAKE, from.lerp(v.position().add(0, 1, 0), k / 6.0), 3, 0.05, 0));
                    }
                    at(e, delay + 0.4, () -> {
                        v.invulnerableTime = 0;
                        hit(e, v.position(), 1, 6, 0.3, 0.1, x -> x.setTicksFrozen(x.getTicksRequiredToFreeze() + 80));
                    });
                }
            });
            at(e, 3.0, () -> e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1)));   // it grows back harder
        });
    }

    // ---- the small ones ------------------------------------------------------------------------------------------------------------------------------------------

    private static void dash(LivingEntity e, double from, double seconds, double speed, float dmg) {
        at(e, from, () -> {
            LivingEntity t = target(e);
            if (t != null) face(e, t.position());
        });
        every(e, from + 0.05, seconds, k -> {
            Vec3 f = ahead(e, 1, 0).subtract(e.position()).normalize().scale(speed);
            e.setDeltaMovement(f.x, e.getDeltaMovement().y, f.z);
            if (k % 2 == 0) smash(e, ahead(e, size(e) + 0.5, 0), 1, 1, 0.4F);
            if (k % 3 == 0) hit(e, ahead(e, size(e) + 0.5, 0.5), 2.0, dmg, 1.6, 0.8, null);
        });
    }

    private static void bulldrome() {
        add("BulldromeEntity", "gore_chain", 7.95, 2, 30, false, e -> {
            for (int i = 0; i < 3; i++) dash(e, i * 2.65, 1.6, 0.85, 14);
            at(e, 7.6, () -> {                     // and the herd comes
                sound(e, SoundEvents.HOGLIN_ANGRY, 4F, 0.6F);
                for (int i = 0; i < 2; i++)
                    com.groid.cinematics.added.m3h.M3hEntities.BULLFANGO.get().spawn(sl(e), e.blockPosition().offset(r(e, -3, 3), 0, r(e, -3, 3)), net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED);
            });
        });
    }

    private static void popo() {
        add("PopoEntity", "tusk_toss", 2.8, 0, 5, false, e -> at(e, 1.2, () -> {
            sound(e, SoundEvents.RAVAGER_ATTACK, 4F, 0.6F);
            hit(e, ahead(e, size(e) + 1, 0.5), 2.5, 12, 1.0, 1.7, null);
        }));
        add("PopoEntity", "stampede", 5.05, 4, 30, false, e -> dash(e, 0.3, 4.0, 0.7, 16));
    }

    /** Whether {@code e} is an M3H monster with brutal moves (Mob with a target). */
    public static boolean has(LivingEntity e) {
        return e instanceof Mob && MOVES.containsKey(e.getClass().getSimpleName());
    }

    @SuppressWarnings("unused")
    private static RandomSource rnd(LivingEntity e) {
        return e.getRandom();
    }
}
