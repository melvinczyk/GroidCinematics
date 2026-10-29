package com.groid.cinematics.compat.alexscaves.lux;

import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.entity.living.LuxtructosaurusEntity;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import com.github.alexthe666.citadel.animation.Animation;
import com.github.alexthe666.citadel.animation.IAnimatedEntity;
import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.RegistryObject;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The Luxtructosaurus' fight, made harder. Between the mod's own blows it makes <b>one move of ours at a time</b>, a breath between; the moves
 * are {@link LuxMoves}. Its blows are magic (they ignore armor; fire resistance does not null them).
 * <p>
 * <b>Who moves the body.</b> While one of our moves plays, the boss is <i>held</i> ({@link #hold}): the mod's own goals that walk and look
 * (its melee goal among them) are switched off for it each tick, the same switch vanilla uses for a ridden mob, so they cannot start a blow over
 * ours or walk it off the move; the move may turn it ({@link #faceAt}, {@link #face}). A hold always ends on its own time, and anything that
 * stops the fight (a scene, its death) drops every pending step at once, so nothing can leave it stuck or loop.
 * <ul>
 * <li><b>Primordial magma</b> is the deadliest thing in the fight: whoever stands on any of it loses health every quarter second as
 * <b>true damage</b> ({@link #trueHurt}), harder the longer they stay (the mod's own hot-floor hit is cancelled for it). Every hit of magma (the
 * wave, the geysers, magma blocks thrown) is true damage too ({@link #magmaHurt}).</li>
 * <li><b>Every damage is a multiplier of its live attack damage</b> ({@link #attack}: the pack's datapack, Auto Leveling, rage), never an absolute number. Blows are mob attacks (armor and protection shred apply to them).</li>
 * <li><b>Up close</b> it answers ({@link #react}): its tail for whoever is behind it, a stomp for whoever is under it, a kick ahead.</li>
 * <li>Its <b>stomps stun</b> whoever they land on for four seconds ({@link #stun}).</li>
 * <li>Its fire is <b>red</b>: nobody it hurts and nothing its magma touches is set alight (that fire is orange), and the fire its breath lays on
 * the ground goes out as it lands.</li>
 * <li><b>Enrage</b>: at half health it is faster, hits harder, and rests a third as long; its moves strike more places.</li>
 * </ul>
 */
public final class LuxFight {
    /** Ticks between bites of the primordial magma, the first bite, the extra each further bite adds, and the most bites that add. */
    private static final int EVERY = 5;
    private static final float BITE = 0.125F;
    private static final float BITE_MORE = 0.025F;
    private static final int BITES_MAX = 6;
    private static final String BURN = "GroidLuxBurn";
    /** Its fire is red (dust), not the orange of ordinary flame. */
    static final DustParticleOptions RED = new DustParticleOptions(new Vector3f(0.85F, 0.03F, 0.02F), 1.7F);
    private static final String STUN = "GroidLuxStun";
    private static final int STUN_TICKS = 80;
    private static final UUID RAGE_SPEED = UUID.fromString("5b0e7a3c-6f1d-4c52-9a0e-1f7d3c2b8a01");
    private static final UUID RAGE_HIT = UUID.fromString("5b0e7a3c-6f1d-4c52-9a0e-1f7d3c2b8a02");
    static final double RANGE = 48;
    /** Marks a roar as one of ours, so {@link LuxDirector} does not take it for the Mountain Speaks (dropped when the roar is over). */
    static final String MOVE = "GroidLuxMove";

    /** Our moves, by the name {@code /groid lux move} takes; the index is the move. */
    static final String[] MOVES = {"ash_rain", "fissure_ring", "magma_surge", "ember_brand", "meteors", "tail_sweep", "kick", "geysers", "flood",
            "leap", "rock_throw", "magma_wave", "spit", "roar_slam"};
    static final int FLOOD = 8, LEAP = 9, ROCKS = 10;

    record Task(long at, Runnable run) {}

    /** One boss's fight. */
    static final class State {
        final List<Task> tasks = new ArrayList<>();
        /** When it may start its next move, and react to someone at its feet. */
        long next, reactAt;
        int last = -1;
        /** Held until this tick; whether the hold is on now; a yaw to turn to, or an entity to keep turned to, and how fast (degrees a tick). */
        long holdUntil;
        boolean held;
        Float face;
        Entity faceAt;
        float faceRate;
        /** A leap in progress: given up after this tick (0: none), and whether it has left the ground yet. */
        long leapUntil;
        boolean leapAir;
    }

    private static final Map<LuxtructosaurusEntity, State> STATES = new WeakHashMap<>();

    private LuxFight() {}

    // ------------------------------------------------------------------ primordial magma

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p) || p.tickCount % EVERY != 0) return;
        var d = p.getPersistentData();
        if (p.isCreative() || p.isSpectator() || !p.isAlive() || !onAnyMagma(p)) {
            if (d.contains(BURN)) d.remove(BURN);
            return;
        }
        int n = Math.min(BITES_MAX, d.getInt(BURN) + 1);
        d.putInt(BURN, n);
        ServerLevel level = p.serverLevel();
        LuxtructosaurusEntity boss = nearestBoss(level, p.position());
        trueHurt(p, boss == null ? level.damageSources().magic() : level.damageSources().mobAttack(boss), (BITE + BITE_MORE * (n - 1)) * attack(boss));
        if (boss != null) p.setLastHurtByMob(boss);
        level.sendParticles(RED, p.getX(), p.getY() + 0.4, p.getZ(), 8, 0.3, 0.4, 0.3, 0.04);
        if (n % 2 == 1) level.playSound(null, p.blockPosition(), SoundEvents.LAVA_EXTINGUISH, SoundSource.HOSTILE, 0.6F, 0.7F + 0.1F * n);
    }

    /**
     * {@code take} health off {@code v} that nothing turns aside: not armor, fire protection, Fire Resistance, Resistance, absorption or enchantments.
     * A lethal one goes through hurt() first (so a totem may still answer it), then by force.
     */
    static void trueHurt(LivingEntity v, DamageSource src, float take) {
        if (v.getHealth() - take <= 0.5F) {
            v.invulnerableTime = 0;
            float health = v.getHealth();
            totemFor = v;
            totemUsed = false;
            v.hurt(src, 100000F);
            totemFor = null;
            // turned aside (Resistance, an armor mod): by force. A totem that answered stands.
            if (!totemUsed && v.isAlive() && !v.isDeadOrDying() && v.getHealth() >= health) {
                v.setHealth(0.0F);
                v.die(src);
            }
        } else {
            v.setHealth(v.getHealth() - take);
            v.hurtTime = v.hurtDuration = 10;
            v.animateHurt(0F);
        }
    }

    /**
     * Its attack damage as it stands: the live ATTACK_DAMAGE with every modifier on it (the pack's attribute datapack, Auto Leveling's bonus, our
     * rage). Every damage here is a multiplier of this, nothing is written in absolute numbers. With no boss about (magma it left behind), the
     * entity type's own default.
     */
    static float attack(LuxtructosaurusEntity m) {
        if (m != null) return (float) m.getAttributeValue(Attributes.ATTACK_DAMAGE);
        return (float) net.minecraft.world.entity.ai.attributes.DefaultAttributes.getSupplier(ACEntityRegistry.LUXTRUCTOSAURUS.get()).getBaseValue(Attributes.ATTACK_DAMAGE);
    }

    /** The nearest living boss within reach of {@code at}, or null. */
    static LuxtructosaurusEntity nearestBoss(ServerLevel level, Vec3 at) {
        LuxtructosaurusEntity best = null;
        for (LuxtructosaurusEntity b : level.getEntitiesOfClass(LuxtructosaurusEntity.class, new AABB(at, at).inflate(RANGE * 2), Entity::isAlive))
            if (best == null || b.distanceToSqr(at) < best.distanceToSqr(at)) best = b;
        return best;
    }

    /**
     * A hit of its magma: {@code mult} times the boss's {@link #attack}, as true damage (as standing on the magma is). {@code m} is the boss it comes
     * from, or null for a block thrown loose (the nearest boss's attack damage is used).
     */
    static void magmaHurt(ServerLevel level, LuxtructosaurusEntity m, LivingEntity v, float mult) {
        LuxtructosaurusEntity by = m != null ? m : nearestBoss(level, v.position());
        trueHurt(v, by == null ? level.damageSources().magic() : level.damageSources().mobAttack(by), mult * attack(by));
        if (by != null) v.setLastHurtByMob(by);
        level.sendParticles(RED, v.getX(), v.getY() + 0.4, v.getZ(), 8, 0.3, 0.4, 0.3, 0.04);
    }

    /** AC's magma hurts as a hot floor (fire protection takes it down): ours replaces it ({@link #onPlayerTick}, true damage). */
    @SubscribeEvent
    public static void onHotFloor(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
        if (event.getEntity() instanceof Player p && event.getSource().is(net.minecraft.world.damagesource.DamageTypes.HOT_FLOOR) && onAnyMagma(p)) event.setCanceled(true);
    }

    /** The one {@link #trueHurt} is killing, while it does, and whether a totem answered for them. */
    private static LivingEntity totemFor;
    private static boolean totemUsed;

    @SubscribeEvent
    public static void onTotem(net.minecraftforge.event.entity.living.LivingUseTotemEvent event) {
        if (event.getEntity() == totemFor) totemUsed = true;
    }

    private static boolean onAnyMagma(Player p) {
        BlockPos feet = p.blockPosition();
        for (BlockPos q : new BlockPos[]{feet, feet.below()}) {
            BlockState s = p.level().getBlockState(q);
            if (s.is(ACBlockRegistry.FISSURE_PRIMAL_MAGMA.get()) || s.is(ACBlockRegistry.PRIMAL_MAGMA.get())) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ the fight

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        LuxGround.restore(level, now, false);
        LuxRocks.tick(level, now);
        if (now % 100 == 0) STATES.keySet().removeIf(Entity::isRemoved);     // their steps hold them: a WeakHashMap alone never lets go
        for (LuxtructosaurusEntity m : LuxDirector.tracked()) {
            if (m.level() != level) continue;
            if (!m.isAlive() || m.isRemoved()) {
                State old = STATES.remove(m);
                m.getPersistentData().remove(MOVE);                   // or LuxDirector would never play its fall
                if (old != null && m.isDeadOrDying()) LuxGround.restore(level, now, true);      // once, when it dies
                continue;
            }
            State s = STATES.computeIfAbsent(m, k -> new State());
            if (LuxDirector.busy(m)) {                                 // a scene has it: nothing of ours goes on under it
                s.tasks.clear();
                s.leapUntil = 0;
                m.getPersistentData().remove(MOVE);
                if (s.held) release(m, s);
                continue;
            }
            runTasks(m, s, now);
            if (!m.isAlive()) continue;
            Animation a = m.getAnimation();
            if (a != LuxtructosaurusEntity.ANIMATION_ROAR && m.getPersistentData().contains(MOVE)) m.getPersistentData().remove(MOVE);
            holdTick(m, s, now);
            rage(m);
            putOutFire(level, m, a);
            leapTick(level, m, s, now);
            if (a == LuxtructosaurusEntity.ANIMATION_SUMMON || a == LuxtructosaurusEntity.ANIMATION_EPIC_DEATH) continue;
            stompStun(level, m, a);
            if (now < s.holdUntil) continue;                           // one of ours is still playing
            if (react(level, m, s, a, now)) {
                holdTick(m, s, now);
                continue;
            }
            if (now < s.next || a != IAnimatedEntity.NO_ANIMATION || !m.onGround()) continue;
            List<ServerPlayer> ps = players(level, m);
            if (ps.isEmpty()) continue;
            boolean mad = enraged(m);
            int move = pick(level, m, s, ps, mad);
            if (move < 0) {
                s.next = now + 20;                                    // nothing fits now: look again in a second
                continue;
            }
            s.last = move;
            int rest = (mad ? 30 : 75) + level.random.nextInt(mad ? 25 : 35);
            s.next = now + perform(level, m, s, ps, now, mad, move) + rest;
            holdTick(m, s, now);                                       // its own goals off before its next step, not one tick late
        }
    }

    private static void runTasks(LuxtructosaurusEntity m, State s, long now) {
        // by index: a step may add steps (due now ones run in this same pass)
        for (int i = 0; i < s.tasks.size(); ) {
            Task t = s.tasks.get(i);
            if (now >= t.at) {
                s.tasks.remove(i);
                if (m.isAlive()) t.run.run();
            } else i++;
        }
    }

    /** A move that fits now, never the last one again; -1 if none does. */
    private static int pick(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, boolean mad) {
        List<Integer> can = new ArrayList<>();
        for (int i = 0; i < MOVES.length; i++) if (i != s.last && fits(m, ps, mad, i)) can.add(i);
        return can.isEmpty() ? -1 : can.get(level.random.nextInt(can.size()));
    }

    private static boolean fits(LuxtructosaurusEntity m, List<ServerPlayer> ps, boolean mad, int move) {
        return switch (move) {
            case FLOOD -> mad;
            case LEAP -> LuxMoves.leapTarget(m, ps) != null;
            case ROCKS -> LuxMoves.rockTarget(m, ps) != null;
            default -> true;
        };
    }

    /** Runs one move now: {@code /groid lux move <name>}, for testing (as if enraged). False if there is nobody near, or a scene has it. */
    static boolean force(LuxtructosaurusEntity m, int move) {
        if (!(m.level() instanceof ServerLevel level) || LuxDirector.busy(m) || !m.isAlive()) return false;
        // a tester in creative counts here (the moves themselves still pass creative players by)
        List<ServerPlayer> ps = level.getEntitiesOfClass(ServerPlayer.class, m.getBoundingBox().inflate(RANGE), p -> p.isAlive() && !p.isSpectator());
        if (ps.isEmpty()) return false;
        State s = STATES.computeIfAbsent(m, k -> new State());
        if (!fits(m, ps, true, move)) return false;
        long now = level.getGameTime();
        s.tasks.clear();
        s.last = move;
        s.next = now + perform(level, m, s, ps, now, true, move) + 60;
        holdTick(m, s, now);
        return true;
    }

    /** Starts move {@code move}; returns how many ticks it runs. */
    private static int perform(ServerLevel level, LuxtructosaurusEntity m, State s, List<ServerPlayer> ps, long now, boolean mad, int move) {
        return switch (move) {
            case 0 -> LuxMoves.ashRain(level, m, s, now, mad);
            case 1 -> LuxMoves.fissureRing(level, m, s, now, mad);
            case 2 -> LuxMoves.magmaSurge(level, m, s, ps, now, mad);
            case 3 -> LuxMoves.emberBrand(level, m, s, ps, now, mad);
            case 4 -> LuxMoves.meteorFall(level, m, s, ps, now, mad);
            case 5 -> LuxMoves.tailSweep(level, m, s, ps, now, mad);
            case 6 -> LuxMoves.hoofKick(level, m, s, ps, now, mad);
            case 7 -> LuxMoves.magmaGeysers(level, m, s, ps, now, mad);
            case FLOOD -> LuxMoves.primalFlood(level, m, s, ps, now);
            case LEAP -> LuxMoves.leap(level, m, s, ps, now, mad);
            case ROCKS -> LuxMoves.rockThrow(level, m, s, ps, now, mad);
            case 11 -> LuxMoves.magmaWave(level, m, s, ps, now, mad);
            case 12 -> LuxMoves.spit(level, m, s, ps, now, mad);
            default -> LuxMoves.roarSlam(level, m, s, ps, now, mad);
        };
    }

    // ------------------------------------------------------------------ the hold

    /** Holds it (its own walking and looking off) for {@code ticks} from now; a later hold only ever lengthens it. */
    static void hold(State s, long now, int ticks) {
        s.holdUntil = Math.max(s.holdUntil, now + ticks);
    }

    /** While held, it keeps turning toward {@code e} at {@code rate} degrees a tick. */
    static void faceAt(State s, Entity e, float rate) {
        s.faceAt = e;
        s.face = null;
        s.faceRate = rate;
    }

    /** While held, it turns to yaw {@code yaw} at {@code rate} degrees a tick. */
    static void face(State s, float yaw, float rate) {
        s.face = yaw;
        s.faceAt = null;
        s.faceRate = rate;
    }

    private static void holdTick(LuxtructosaurusEntity m, State s, long now) {
        if (now >= s.holdUntil) {
            if (s.held) release(m, s);
            return;
        }
        if (!s.held) {
            s.held = true;
            m.goalSelector.getRunningGoals().filter(g -> g.getFlags().contains(Goal.Flag.MOVE) || g.getFlags().contains(Goal.Flag.LOOK)).forEach(WrappedGoal::stop);
        }
        // again every tick: the mob turns these back on every fifth tick of its own
        m.goalSelector.disableControlFlag(Goal.Flag.MOVE);
        m.goalSelector.disableControlFlag(Goal.Flag.LOOK);
        m.getNavigation().stop();
        m.turningFast = false;
        Float want = s.faceAt != null && s.faceAt.isAlive() && s.faceAt.level() == m.level() ? Float.valueOf(yawTo(m, s.faceAt.position())) : s.face;
        if (want != null) turnTo(m, want, s.faceRate);
    }

    private static void release(LuxtructosaurusEntity m, State s) {
        s.held = false;
        s.holdUntil = 0;
        s.face = null;
        s.faceAt = null;
        m.goalSelector.enableControlFlag(Goal.Flag.MOVE);
        m.goalSelector.enableControlFlag(Goal.Flag.LOOK);
    }

    static void turnTo(LuxtructosaurusEntity m, float yaw, float rate) {
        float y = Mth.approachDegrees(m.yBodyRot, yaw, rate);
        m.setYRot(y);
        m.setYBodyRot(y);
        m.setYHeadRot(y);
    }

    /** The yaw that faces {@code at} from {@code m}. */
    static float yawTo(Entity m, Vec3 at) {
        Vec3 d = at.subtract(m.position());
        return d.horizontalDistanceSqr() < 1e-4 ? m.getYRot() : (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    // ------------------------------------------------------------------ the leap's landing

    private static void leapTick(ServerLevel level, LuxtructosaurusEntity m, State s, long now) {
        if (s.leapUntil == 0) return;
        if (now > s.leapUntil) {
            s.leapUntil = 0;                                          // never came down in time: no landing
            return;
        }
        if (!m.onGround()) s.leapAir = true;
        else if (s.leapAir) {
            s.leapUntil = 0;
            LuxMoves.leapLand(level, m, s, now, enraged(m));
        }
    }

    // ------------------------------------------------------------------ red fire

    /**
     * Its fire is red: whoever stands on its magma or was just hurt by it is put out (the mod sets them alight, and that fire is orange). At the
     * start of the player's own tick: the magma lights them while their movement is handled, outside the world's tick, and the burning flag
     * clients see is set from it later in this same tick, so this is the one place it is caught before anyone sees it.
     */
    @SubscribeEvent
    public static void onPlayerTickStart(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !(event.player instanceof ServerPlayer p) || p.getRemainingFireTicks() <= 0) return;
        boolean byIt = p.getLastHurtByMob() instanceof LuxtructosaurusEntity && p.tickCount - p.getLastHurtByMobTimestamp() <= 3;
        if (byIt || onAnyMagma(p)) p.clearFire();
    }

    /** The fire its breath lays on the ground goes out as it lands, in red. (Players it sets alight in its own tick: put out here too.) */
    private static void putOutFire(ServerLevel level, LuxtructosaurusEntity m, Animation a) {
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, m.getBoundingBox().inflate(RANGE), p -> p.getRemainingFireTicks() > 0)) {
            boolean byIt = p.getLastHurtByMob() == m && p.tickCount - p.getLastHurtByMobTimestamp() <= 3;
            if (byIt || onAnyMagma(p)) p.clearFire();
        }
        if (a != LuxtructosaurusEntity.ANIMATION_SPEW_FLAMES || m.getAnimationTick() < 9 || m.getAnimationTick() > 76) return;
        // the breath burns along its neck, out to 13 blocks from the head and as wide again, down to the floor (burnWithBreath):
        // swept every tick, a fire laid this tick is gone before any client sees it
        Vec3 head = m.headPart.centeredPosition();
        Vec3 axis = head.subtract(m.position()).multiply(1, 0, 1);
        axis = axis.lengthSqr() < 1e-4 ? facing(m) : axis.normalize();
        Vec3 c = head.add(axis.scale(7));
        int bottom = m.getBlockY() - 6, top = Mth.floor(head.y) + 1;
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (int x = -17; x <= 17; x++)
            for (int z = -17; z <= 17; z++)
                for (int y = bottom; y <= top; y++) {
                    q.set(Mth.floor(c.x) + x, y, Mth.floor(c.z) + z);
                    if (!level.getBlockState(q).is(Blocks.FIRE)) continue;
                    level.setBlock(q, Blocks.AIR.defaultBlockState(), 3);
                    level.sendParticles(RED, q.getX() + 0.5, q.getY() + 0.4, q.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.0);
                }
    }

    // ------------------------------------------------------------------ up close, and the stun

    /** A stomp that lands stuns whoever is under it (the mod's own stomp and ours alike). */
    private static void stompStun(ServerLevel level, LuxtructosaurusEntity m, Animation a) {
        if (a != LuxtructosaurusEntity.ANIMATION_STOMP) return;
        int t = m.getAnimationTick();
        if (t < 28 || t > 32) return;
        stunAround(level, m.position(), 11);
    }

    static void stunAround(ServerLevel level, Vec3 c, double r) {
        for (ServerPlayer p : level.getEntitiesOfClass(ServerPlayer.class, new AABB(c, c).inflate(r, 4, r),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && p.position().subtract(c).horizontalDistance() <= r)) stun(level, p);
    }

    /** Four seconds in which they cannot move, jump, mine or strike. */
    static void stun(ServerLevel level, ServerPlayer p) {
        long until = level.getGameTime() + STUN_TICKS;
        if (p.getPersistentData().getLong(STUN) >= until - 5) return;
        p.getPersistentData().putLong(STUN, until);
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, STUN_TICKS, 6, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.JUMP, STUN_TICKS, 128, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, STUN_TICKS, 4, false, false));
        p.stopUsingItem();
        level.playSound(null, p.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1F, 0.6F);
    }

    private static boolean stunned(Player p) {
        return p.getPersistentData().getLong(STUN) > p.level().getGameTime();
    }

    @SubscribeEvent
    public static void onStunnedTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p) || !stunned(p)) return;
        Vec3 v = p.getDeltaMovement();
        p.setDeltaMovement(0, Math.min(0, v.y), 0);
        p.hurtMarked = true;
        if (p.tickCount % 4 == 0)
            p.serverLevel().sendParticles(ParticleTypes.CRIT, p.getX(), p.getY() + p.getBbHeight() + 0.3, p.getZ(), 4, 0.3, 0.1, 0.3, 0.05);
    }

    /** The stun's Jump Boost 128 (no jumping) would also take 129 blocks off any fall: given back, so a stunned fall hurts as it should. */
    @SubscribeEvent
    public static void onStunnedFall(net.minecraftforge.event.entity.living.LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !stunned(p)) return;
        MobEffectInstance jump = p.getEffect(MobEffects.JUMP);
        if (jump != null && jump.getAmplifier() == 128) event.setDistance(event.getDistance() + 129);
    }

    @SubscribeEvent
    public static void onStunnedStrike(AttackEntityEvent event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    /**
     * Stand next to it and it answers, between its moves: from behind, its tail; under it, a stomp (which stuns); ahead or beside, a kick. The blow
     * is the mod's own animation and hit; ours throws them, timed to it.
     */
    private static boolean react(ServerLevel level, LuxtructosaurusEntity m, State s, Animation a, long now) {
        if (a != IAnimatedEntity.NO_ANIMATION || !m.onGround() || now < s.reactAt) return false;
        ServerPlayer near = null;
        for (ServerPlayer p : players(level, m)) {
            if (!m.getBoundingBox().inflate(6, 4, 6).intersects(p.getBoundingBox())) continue;
            if (near == null || p.distanceToSqr(m) < near.distanceToSqr(m)) near = p;
        }
        if (near == null) return false;
        boolean mad = enraged(m);
        Vec3 c = m.position();
        Vec3 f = facing(m);
        Vec3 rel = near.position().subtract(c).multiply(1, 0, 1);
        double dot = rel.lengthSqr() < 1e-4 ? 1 : rel.normalize().dot(f);
        s.reactAt = now + (mad ? 25 : 40);
        s.next = Math.max(s.next, now + 45);
        hold(s, now, 32);                                             // its blow where it aimed it: the mod's goal would turn it to its target
        face(s, m.yBodyRot, 0F);
        if (dot < -0.3) {
            play(m, level.random.nextBoolean() ? LuxtructosaurusEntity.ANIMATION_LEFT_WHIP : LuxtructosaurusEntity.ANIMATION_RIGHT_WHIP);
            sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_TAIL, 3F, 1F);
            at(s, now + 22, () -> swat(level, m, m.position(), facing(m).scale(-1), 18, 0.2, mad ? 1.1F : 0.85F, 1.8));
        } else if (rel.length() < 11 && level.random.nextFloat() < 0.55F) {
            play(m, LuxtructosaurusEntity.ANIMATION_STOMP);           // the mod's stomp hurts all round at its tick 30; stompStun stuns
            sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_ATTACK_STOMP, 3F, 1F);
            at(s, now + 30, () -> Powers.shake(level, m.position(), 18, 0.9F, 14));
        } else {
            play(m, level.random.nextBoolean() ? LuxtructosaurusEntity.ANIMATION_LEFT_KICK : LuxtructosaurusEntity.ANIMATION_RIGHT_KICK);
            sound(level, m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_KICK, 3F, 1F);
            at(s, now + 8, () -> swat(level, m, m.position(), facing(m), 14, 0.5, mad ? 1.1F : 0.85F, 1.5));
        }
        return true;
    }

    /** What stands ahead of {@code dir} (within {@code reach}, and {@code cos} of it) is struck and thrown. */
    static void swat(ServerLevel level, LuxtructosaurusEntity m, Vec3 c, Vec3 dir, double reach, double cos, float dmg, double push) {
        for (LivingEntity v : foes(level, c, reach, 5)) {
            Vec3 rel = v.position().subtract(c).multiply(1, 0, 1);
            if (rel.length() > reach || rel.lengthSqr() < 1e-4 || rel.normalize().dot(dir) < cos) continue;
            hurt(level, m, v, dmg);
            fling(v, rel.normalize().scale(push), 0.6);
        }
    }

    // ------------------------------------------------------------------ shared

    static List<ServerPlayer> players(ServerLevel level, LuxtructosaurusEntity m) {
        return level.getEntitiesOfClass(ServerPlayer.class, m.getBoundingBox().inflate(RANGE), p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
    }

    /** Living things within {@code r} of {@code c} (and {@code dy} up or down) it may hurt: not itself, nor a creative or spectating player. */
    static List<LivingEntity> foes(ServerLevel level, Vec3 c, double r, double dy) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r, dy, r),
                v -> v.isAlive() && !(v instanceof LuxtructosaurusEntity) && !(v instanceof Player p && (p.isCreative() || p.isSpectator())));
    }

    static ServerPlayer nearest(LuxtructosaurusEntity m, List<ServerPlayer> ps) {
        ServerPlayer best = null;
        for (ServerPlayer p : ps) if (best == null || p.distanceToSqr(m) < best.distanceToSqr(m)) best = p;
        return best;
    }

    static void at(State s, long when, Runnable r) {
        s.tasks.add(new Task(when, r));
    }

    /** A blow of its own: {@code amount} times its {@link #attack}, as a mob attack, so the pack's shred and pierce apply. */
    static void hurt(ServerLevel level, LuxtructosaurusEntity m, LivingEntity v, float amount) {
        v.invulnerableTime = 0;                                       // as the other bosses' moves: iframes do not shield you from a second move of ours
        v.hurt(level.damageSources().mobAttack(m), amount * attack(m));
    }

    static void fling(LivingEntity v, Vec3 out, double up) {
        v.setDeltaMovement(v.getDeltaMovement().add(out.x, up, out.z));
        v.hurtMarked = true;
    }

    static void play(LuxtructosaurusEntity m, Animation a) {
        m.setAnimation(a);
        m.setAnimationTick(0);
    }

    static void sound(ServerLevel level, BlockPos at, RegistryObject<SoundEvent> e, float vol, float pitch) {
        level.playSound(null, at, e.get(), SoundSource.HOSTILE, vol, pitch);
    }

    static Vec3 facing(LuxtructosaurusEntity m) {
        return Vec3.directionFromRotation(0F, m.yBodyRot);
    }

    /** {@code v} turned by {@code a} radians about the vertical. */
    static Vec3 turn(Vec3 v, double a) {
        double cos = Math.cos(a), sin = Math.sin(a);
        return new Vec3(v.x * cos - v.z * sin, v.y, v.x * sin + v.z * cos);
    }

    static void ring(ServerLevel level, Vec3 c, double r, ParticleOptions type) {
        int pts = (int) Math.max(12, r * 6);
        for (int i = 0; i < pts; i++) {
            double a = Math.PI * 2 * i / pts;
            level.sendParticles(type, c.x + Math.cos(a) * r, c.y + 0.15, c.z + Math.sin(a) * r, 1, 0, 0.05, 0, 0.0);
        }
    }

    // ------------------------------------------------------------------ enrage

    static boolean enraged(LuxtructosaurusEntity m) {
        return m.getHealth() <= m.getMaxHealth() * 0.5F;
    }

    /** Below half health: quicker and harder-hitting (re-applied if lost on reload). */
    private static void rage(LuxtructosaurusEntity m) {
        var speed = m.getAttribute(Attributes.MOVEMENT_SPEED);
        var hit = m.getAttribute(Attributes.ATTACK_DAMAGE);
        if (!enraged(m)) return;
        if (speed != null && speed.getModifier(RAGE_SPEED) == null) {
            speed.addTransientModifier(new AttributeModifier(RAGE_SPEED, "groid lux rage", 0.25, AttributeModifier.Operation.MULTIPLY_TOTAL));
            sound((ServerLevel) m.level(), m.blockPosition(), ACSoundRegistry.LUXTRUCTOSAURUS_SNORT, 3F, 0.8F);
        }
        if (hit != null && hit.getModifier(RAGE_HIT) == null)
            hit.addTransientModifier(new AttributeModifier(RAGE_HIT, "groid lux rage", 0.35, AttributeModifier.Operation.MULTIPLY_TOTAL));
    }
}
