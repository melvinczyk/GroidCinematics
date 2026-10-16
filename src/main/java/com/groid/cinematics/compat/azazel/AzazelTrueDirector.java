package com.groid.cinematics.compat.azazel;

import com.benji.netherman.entity.AzazelHumanEntity;
import com.benji.netherman.network.AzazelCutscenePacket;
import com.benji.netherman.network.ServerPayloadHandler;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The True Azazel's scenes, on the server. The Cult of Azazel mod runs him as a small machine ({@code BOSS_STATE}): 0 dormant on his throne,
 * its mask used on him -> 1 (waking) -> 2 (ten lines, a screen) -> 3 (the offer: Bow or Refuse, a screen, ten seconds) -> 4 (a breath) ->
 * 5 (the fight); 100 and 101 his death (a screen, then his loot and his removal at 180 ticks). Every scene here holds him the same way the
 * Chariot's are held: invisible, unhurt, pinned in the mod's quiet state 1 with its clock kept at zero (it does nothing in it), the
 * client filming a copy of him; and the mod's own state is put back where it was, so its own ending runs unchanged.
 * <ul>
 * <li><b>The Sleeper Wakes</b> instead of states 1 and 2 (and the ten lines the mod prints, which are voiced here, in order).</li>
 * <li><b>The offer</b>: state 3 is held while the player answers on <i>our</i> screen; the answer plays <b>The Bow</b> or <b>The Refusal</b>,
 *     and only then is the mod's own answer handler run for them (it teleports a bowing player home and makes them his cultist;
 *     it begins the fight for a refusing one).</li>
 * <li><b>Two phases</b> (70% and 30%), and <b>The Hand Opens</b> (state 100) in the fight.</li>
 * </ul>
 */
public final class AzazelTrueDirector {
    private static final String HELD = "GroidCineHeld";
    /** What the scene has been (so it is not filmed twice). */
    private static final String WOKE = "GroidCineWoke", DONE = "GroidCineDone", CHOOSING = "GroidCineChoosing", P1 = "GroidCinePhase1", P2 = "GroidCinePhase2";
    private static final int QUIET = 1, OFFER = 3, FIGHT = 5, DYING = 100, DEAD = 101;
    /** How long the offer waits for an answer before the mod's own ten seconds are let run (its answer: the fight). */
    private static final int WAIT = 20 * 90;
    private static final Set<AzazelHumanEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<AzazelHumanEntity, Integer> CHOOSING_SINCE = new WeakHashMap<>();
    /** Dev: no scenes (to look at him as the mod made him). */
    public static boolean quiet;

    private AzazelTrueDirector() {}

    private static boolean enabled() {
        return !quiet && CineConfig.on(CineConfig.AZAZEL_TRUE);
    }

    private static int state(AzazelHumanEntity a) {
        return a.getEntityData().get(AzazelHumanEntity.BOSS_STATE);
    }

    private static void state(AzazelHumanEntity a, int s, int tick) {
        a.getEntityData().set(AzazelHumanEntity.BOSS_STATE, s);
        a.getEntityData().set(AzazelHumanEntity.DIALOGUE_TICK, tick);
    }

    private static boolean inScene(AzazelHumanEntity a) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == a.getId() && s.level == a.level()) return true;
        return false;
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof AzazelHumanEntity a) || !(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(a);
        CompoundTag tag = a.getPersistentData();
        if (event.loadedFromDisk() && tag.contains(HELD)) {
            // a scene that never ended (server stopped, chunk unloaded): the entity back as it was, the scene to play again
            release(a);
        }
    }

    // ------------------------------------------------------------------ the tick

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        // the very end of the tick: after the mod's tick, before anything is sent to a client
        if (event.phase != TickEvent.Phase.END || TRACKED.isEmpty()) return;
        for (AzazelHumanEntity a : new ArrayList<>(TRACKED)) {
            if (a.isRemoved()) {
                TRACKED.remove(a);
                CHOOSING_SINCE.remove(a);
                continue;
            }
            if (!(a.level() instanceof ServerLevel level) || !a.isAlive() || !enabled()) continue;
            CompoundTag tag = a.getPersistentData();
            if (inScene(a)) continue;
            int st = state(a);
            if (tag.contains(HELD)) continue;
            if (tag.contains(CHOOSING)) {
                // the offer stands: his clock kept from running out while they decide (and from the mod's own screen)
                int since = CHOOSING_SINCE.merge(a, 1, Integer::sum);
                if (st != OFFER || since > WAIT) {
                    tag.remove(CHOOSING);
                    CHOOSING_SINCE.remove(a);
                } else {
                    state(a, OFFER, 0);
                }
                continue;
            }
            if ((st == 1 || st == 2) && !tag.contains(WOKE)) {
                wake(level, a);
            } else if (st == DYING && !tag.contains(DONE)) {
                fall(level, a);
            } else if (st == FIGHT) {
                float f = a.getHealth() / a.getMaxHealth();
                if (f <= 0.70F && !tag.contains(P1)) phase(level, a, 1);
                else if (a.phase2Triggered && !tag.contains(P2)) phase(level, a, 2);
            }
        }
    }

    private static float facing(AzazelHumanEntity a, Player near) {
        Vec3 d = near.position().subtract(a.position());
        if (d.horizontalDistanceSqr() < 4) return a.getYRot();
        return (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    // ------------------------------------------------------------------ holding him

    /** Puts him away from the world for a scene: unseen, unhurt, in the mod's quiet state. */
    private static void hold(AzazelHumanEntity a) {
        CompoundTag was = new CompoundTag();
        was.putBoolean("Invulnerable", a.isInvulnerable());
        was.putBoolean("Invisible", a.isInvisible());
        was.putInt("State", state(a));
        was.putInt("Tick", a.getEntityData().get(AzazelHumanEntity.DIALOGUE_TICK));
        was.putInt("Forced", a.forcedAttackGoal);
        a.getPersistentData().put(HELD, was);
        a.setInvulnerable(true);
        a.setInvisible(true);
        a.setTarget(null);
        state(a, QUIET, 0);
    }

    private static void holdStill(AzazelHumanEntity a, Vec3 base, float yaw) {
        a.setPos(base);
        a.setDeltaMovement(Vec3.ZERO);
        a.setTarget(null);
        a.setInvisible(true);
        a.setInvulnerable(true);
        a.getNavigation().stop();
        a.setYRot(yaw);
        a.yBodyRot = yaw;
        a.yHeadRot = yaw;
        a.yRotO = yaw;
        a.yBodyRotO = yaw;
        a.yHeadRotO = yaw;
        state(a, QUIET, 0);
    }

    /** Lets him go: as he was before the scene, in the state the mod left him ({@code toState}: or another, if the scene decided). */
    private static void release(AzazelHumanEntity a) {
        CompoundTag tag = a.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        tag.remove(HELD);
        a.setInvulnerable(was.getBoolean("Invulnerable"));
        a.setInvisible(was.getBoolean("Invisible"));
        a.forcedAttackGoal = was.getInt("Forced");
        state(a, was.getInt("State"), was.getInt("Tick"));
    }

    // ------------------------------------------------------------------ the Sleeper Wakes

    /** Play the Sleeper Wakes on this Azazel (the mod has just begun its own: state 1). */
    public static boolean wake(ServerLevel level, AzazelHumanEntity a) {
        Player near = level.getNearestPlayer(a, 96);
        if (near == null || inScene(a)) return false;
        AzazelTrueBeats.Wake b = new AzazelTrueBeats.Wake();
        Vec3 base = a.position();
        float yaw = a.getYRot();
        CompoundTag tag = a.getPersistentData();
        tag.putBoolean(WOKE, true);
        hold(a);
        ActiveScene scene = SceneManager.start(level, AzazelTrueBeats.WAKE, base, yaw, b.end, (s, t) -> {
            if (!a.isAlive()) {
                s.stop();
                return;
            }
            holdStill(a, base, yaw);
        }, () -> offer(a));
        scene.setSubject(a);
        GroidCinematics.LOG.info("[cine] true azazel wakes at {}", a.blockPosition());
        return true;
    }

    /** The scene is over: the offer is made. The mod's state 3; our screen asks; the mod's own screen is not wanted. */
    private static void offer(AzazelHumanEntity a) {
        CompoundTag tag = a.getPersistentData();
        tag.remove(HELD);
        a.setInvulnerable(false);
        a.setInvisible(false);
        if (!a.isAlive()) return;
        state(a, OFFER, 0);
        tag.putBoolean(CHOOSING, true);
        CHOOSING_SINCE.put(a, 0);
    }

    /** The answer to the offer, from a client's screen ({@code action}: 0 bow, 1 refuse). */
    public static void choose(ServerPlayer p, int id, int action) {
        if (!(p.level().getEntity(id) instanceof AzazelHumanEntity a) || !(a.level() instanceof ServerLevel level) || !a.isAlive()) return;
        CompoundTag tag = a.getPersistentData();
        if (!tag.contains(CHOOSING) || state(a) != OFFER || p.distanceTo(a) > 80 || inScene(a)) return;
        tag.remove(CHOOSING);
        CHOOSING_SINCE.remove(a);
        Vec3 base = a.position();
        float yaw = facing(a, p);
        hold(a);
        boolean bow = action == 0;
        int end = bow ? new AzazelTrueBeats.Bow().end : new AzazelTrueBeats.Refuse().end;
        ActiveScene scene = SceneManager.start(level, bow ? AzazelTrueBeats.BOW : AzazelTrueBeats.REFUSE, base, yaw, end, (s, t) -> {
            if (!a.isAlive()) {
                s.stop();
                return;
            }
            holdStill(a, base, yaw);
        }, () -> answer(a, p, action));
        scene.setSubject(a);
        GroidCinematics.LOG.info("[cine] true azazel offer answered: {} by {}", bow ? "bow" : "refuse", p.getName().getString());
    }

    /** The scene of the answer is over: the mod's own answer runs, as if the player had just pressed the button. */
    private static void answer(AzazelHumanEntity a, ServerPlayer p, int action) {
        CompoundTag tag = a.getPersistentData();
        tag.remove(HELD);
        a.setInvulnerable(false);
        a.setInvisible(false);
        if (!a.isAlive()) return;
        state(a, OFFER, 0);
        try {
            ServerPayloadHandler.handleAzazelCutscene(new AzazelCutscenePacket(action, a.getId()), p);
        } catch (Throwable e) {
            GroidCinematics.LOG.error("[cine] the mod's own answer to the offer failed", e);
        }
    }

    // ------------------------------------------------------------------ the phases

    /** Play phase scene {@code n} (1: the first crack, 2: the spear unbound) mid-fight. */
    public static boolean phase(ServerLevel level, AzazelHumanEntity a, int n) {
        Player near = level.getNearestPlayer(a, 96);
        if (near == null || inScene(a)) return false;
        AzazelTrueBeats.Phase b = new AzazelTrueBeats.Phase(n);
        Vec3 base = a.position();
        float yaw = facing(a, near);
        a.getPersistentData().putBoolean(n == 1 ? P1 : P2, true);
        if (n == 2) a.getPersistentData().putBoolean(P1, true);
        hold(a);
        ActiveScene scene = SceneManager.start(level, AzazelTrueBeats.PHASE[n - 1], base, yaw, b.end, (s, t) -> {
            if (!a.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.release) holdStill(a, base, yaw);
            else if (a.getPersistentData().contains(HELD)) release(a);
        }, () -> release(a));
        scene.setSubject(a);
        GroidCinematics.LOG.info("[cine] true azazel phase {} at {}", n, a.blockPosition());
        return true;
    }

    // ------------------------------------------------------------------ the Hand Opens

    /** Dying any way but the mod's own (an instant kill): into the mod's death state, and so into the scene. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof AzazelHumanEntity a) || !(a.level() instanceof ServerLevel) || !enabled()) return;
        CompoundTag tag = a.getPersistentData();
        if (tag.contains(HELD) || tag.contains(DONE) || inScene(a) || state(a) >= DYING) return;
        event.setCanceled(true);
        a.setHealth(1F);
        state(a, DYING, 0);
        GroidCinematics.LOG.info("[cine] true azazel killed outright at {}: into the Hand Opens", a.blockPosition());
    }

    /** Play the Hand Opens on this Azazel (it is in the mod's death state). */
    public static boolean fall(ServerLevel level, AzazelHumanEntity a) {
        Player near = level.getNearestPlayer(a, 96);
        if (near == null || inScene(a)) return false;
        AzazelTrueBeats.Death b = new AzazelTrueBeats.Death();
        Vec3 base = a.position();
        float yaw = facing(a, near);
        hold(a);
        a.getPersistentData().putBoolean(DONE, true);
        boolean[] written = {false};
        ActiveScene scene = SceneManager.start(level, AzazelTrueBeats.DEATH, base, yaw, b.end, (s, t) -> {
            if (!a.isAlive()) {
                s.stop();
                return;
            }
            holdStill(a, base, yaw);
            if (t >= b.absorb && !written[0]) {
                written[0] = true;
                AzazelLedger.set(level.getServer(), AzazelLedger.TRUE_DEAD);
            }
        }, () -> finish(level, a));
        scene.setSubject(a);
        GroidCinematics.LOG.info("[cine] true azazel dies at {}", a.blockPosition());
        return true;
    }

    /** Back where the mod left it, ten ticks before its end (his loot, the barrel and his removal are the mod's, unchanged). */
    private static void finish(ServerLevel level, AzazelHumanEntity a) {
        AzazelLedger.set(level.getServer(), AzazelLedger.TRUE_DEAD);
        a.getPersistentData().remove(HELD);
        if (!a.isAlive()) return;
        a.setInvulnerable(false);
        // still unseen: the mod's death shows its own fall from the top, and he is gone ten ticks on
        state(a, DEAD, 170);
    }

    public static java.util.List<AzazelHumanEntity> near(ServerPlayer p, double r) {
        return p.level().getEntitiesOfClass(AzazelHumanEntity.class, p.getBoundingBox().inflate(r));
    }
}
