package com.groid.cinematics.compat.azazel;

import com.benji.netherman.entity.AzazelEntity;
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
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Divine Chariot's scenes, on the server.
 * <ul>
 * <li><b>The Descent</b>, every time a Chariot comes into the world: the rite at the Blackstone Socle (the mod spawns it in its
 *     "spawn" state), a spawn egg or command, or Entity Respawner re-forming a dead one with none of its saved state. All of them
 *     make it join the world, so all of them are caught there: it is held (unseen, unhurt, in the mod's own spawn state, which it
 *     does nothing in) and <i>waits</i>; the first time anyone is near enough to watch, the scene plays and it is let go, praying,
 *     to be woken by the first blow as the mod made it.</li>
 * <li><b>The Mind Broken</b>, its death. The mod ends it itself: at 5% health it enters its death state, speaks its last line,
 *     and after ten seconds drops its gold, makes its barrel and removes itself (that is what Entity Respawner sees). We take the
 *     moment it enters that state, show our scene in its place, and then put it back where the mod left it, ten seconds in, so the
 *     mod's own ending runs unchanged. Dying any other way (an instant kill) is turned into the same.</li>
 * </ul>
 * Its mercy offer (a weapon handed over, and it leaves) is the mod's, untouched.
 */
public final class AzazelDirector {
    static final String HELD = "GroidCineHeld";
    static final String WAITING = "GroidCineWaiting";
    /** Its scene is over and the mod is finishing it: not one to film again. */
    static final String DONE = "GroidCineDone";
    /** The mod's states (AzazelEntity.ATTACK_STATE): 9 its death, 10 its spawn (it does nothing in it and cannot be hurt). */
    private static final int DEATH = 9, SPAWN = 10;
    private static final double WATCH = 56;
    /** Dev: no scenes (to look at the Chariot as the mod made it). */
    public static boolean quiet;

    private static final Set<AzazelEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    /** The mod's phase (0 whole, 1 half health, 2 a quarter) each Chariot has been seen at: a rise is a scene. */
    private static final Map<AzazelEntity, Integer> PHASES = new WeakHashMap<>();

    private AzazelDirector() {}

    private static boolean enabled() {
        return !quiet && CineConfig.on(CineConfig.AZAZEL);
    }

    // ------------------------------------------------------------------ the Descent

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof AzazelEntity a) || !(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(a);
        PHASES.put(a, a.getEntityData().get(AzazelEntity.PHASE_STATE));
        CompoundTag tag = a.getPersistentData();
        if (event.loadedFromDisk()) {
            // a scene that never ended (server stopped, chunk unloaded): back to waiting, the scene plays again
            if (tag.contains(HELD)) {
                tag.remove(HELD);
                tag.putBoolean(WAITING, true);
            }
            return;
        }
        if (!a.isAlive() || tag.contains(WAITING) || tag.contains(HELD)) return;
        // Paimon stands: the rite raises him instead (his Door), and the Chariot only comes once he is ash (docs/PAIMON.md)
        if (com.groid.cinematics.openhand.paimon.PaimonGate.summonedInstead(a)) {
            event.setCanceled(true);
            return;
        }
        if (!enabled()) return;
        // however it came (the rite, an egg, a command, a re-form), it waits for its scene, unseen, from its first moment
        wait(a);
    }

    /**
     * The Teacher is called with his own rite, but while Paimon stands (he has not been broken, and the Chariot has not fallen) it is his hand that answers: the
     * Chariot never comes into the world, and Paimon rises in its place, on the spot, with his own scene. Once he is ash the next call brings the Chariot.
     */
    private static boolean handAnswers(ServerLevel level, AzazelEntity a, EntityJoinLevelEvent event) {
        var server = level.getServer();
        if (!com.groid.cinematics.openhand.paimon.PaimonGate.exists() || AzazelLedger.has(server, com.groid.cinematics.openhand.paimon.PaimonGate.ASH)
                || AzazelLedger.has(server, AzazelLedger.CHARIOT_DEAD)) return false;
        Vec3 at = a.position();
        event.setCanceled(true);
        server.execute(() -> {
            var near = level.getEntitiesOfClass(com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(96),
                    com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity::isTruePaimon);
            if (!near.isEmpty()) return;                                              // he is already there: the rite is simply refused
            var p = com.groid.cinematics.openhand.paimon.PaimonGate.raise(level, at, true);
            if (p != null) com.groid.cinematics.openhand.paimon.PaimonScenes.summon(level, p);
        });
        GroidCinematics.LOG.info("[cine] the Chariot was called at {}: Paimon answers in its place", a.blockPosition());
        return true;
    }

    /** Puts the Chariot away until someone watches. */
    private static void wait(AzazelEntity a) {
        CompoundTag tag = a.getPersistentData();
        if (!tag.contains(HELD)) {
            CompoundTag was = new CompoundTag();
            was.putBoolean("Invulnerable", a.isInvulnerable());
            was.putBoolean("Invisible", a.isInvisible());
            was.putBoolean("Aggro", a.getEntityData().get(AzazelEntity.IS_AGGRO));
            tag.put(HELD, was);
        }
        tag.putBoolean(WAITING, true);
        a.setInvulnerable(true);
        a.setInvisible(true);
        a.setTarget(null);
        pinState(a);
    }

    /** The mod's spawn state, its clock kept from ending: it stands in it and does nothing. */
    private static void pinState(AzazelEntity a) {
        a.getEntityData().set(AzazelEntity.ATTACK_STATE, SPAWN);
        a.getEntityData().set(AzazelEntity.MERCY_TICK, 2);
    }

    static boolean inScene(AzazelEntity a) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == a.getId() && s.level == a.level()) return true;
        return false;
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        // the very end of the tick: after the mod's tick and after every blow of it, before anything is sent to a client
        if (event.phase != TickEvent.Phase.END || TRACKED.isEmpty()) return;
        for (AzazelEntity a : new ArrayList<>(TRACKED)) {
            if (a.isRemoved()) {
                TRACKED.remove(a);
                continue;
            }
            if (!(a.level() instanceof ServerLevel level) || inScene(a)) continue;
            CompoundTag tag = a.getPersistentData();
            if (tag.contains(WAITING)) {
                pinState(a);
                if (!a.isAlive()) continue;
                Player near = watcher(level, a);
                if (near != null && enabled()) descend(level, a, near);
                else if (!enabled()) release(a, false);
            } else if (a.getEntityData().get(AzazelEntity.ATTACK_STATE) == DEATH && !tag.contains(HELD) && !tag.contains(DONE) && enabled()) {
                fall(level, a);
            } else {
                int phase = a.getEntityData().get(AzazelEntity.PHASE_STATE), seen = PHASES.getOrDefault(a, 0);
                if (phase > seen) {
                    PHASES.put(a, phase);
                    int state = a.getEntityData().get(AzazelEntity.ATTACK_STATE);
                    if (phase <= AzazelBeats.PHASE.length && state < 6 && !tag.contains(HELD) && !tag.contains(DONE) && a.isAlive() && enabled()) phase(level, a, phase);
                }
            }
        }
    }

    private static Player watcher(ServerLevel level, AzazelEntity a) {
        Player p = level.getNearestPlayer(a, WATCH);
        return p == null || p.isSpectator() ? null : p;
    }

    private static float facing(Vec3 base, Player near, AzazelEntity a) {
        Vec3 d = near.position().subtract(base);
        if (d.horizontalDistanceSqr() < 4) d = Vec3.directionFromRotation(0, near.getYRot()).scale(-1);
        return (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    /** Play the Descent on this Chariot. */
    public static boolean descend(ServerLevel level, AzazelEntity a, Player near) {
        if (!a.isAlive() || inScene(a)) return false;
        AzazelBeats.Descent b = new AzazelBeats.Descent();
        Vec3 base = a.position();
        float yaw = facing(base, near, a);
        CompoundTag tag = a.getPersistentData();
        if (!tag.contains(HELD)) wait(a);
        tag.remove(WAITING);
        ActiveScene scene = SceneManager.start(level, AzazelBeats.DESCENT, base, yaw, b.end, (s, t) -> {
            if (!a.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                holdStill(a, base, yaw);
            } else if (a.getPersistentData().contains(HELD)) {
                release(a, true);
            }
        }, () -> release(a, true));
        scene.setSubject(a);
        GroidCinematics.LOG.info("[cine] azazel descent at {}", a.blockPosition());
        return true;
    }

    private static void holdStill(AzazelEntity a, Vec3 base, float yaw) {
        a.setPos(base);
        a.setDeltaMovement(Vec3.ZERO);
        a.setTarget(null);
        a.setInvisible(true);
        a.setInvulnerable(true);
        a.setYRot(yaw);
        a.yBodyRot = yaw;
        a.yHeadRot = yaw;
        a.yRotO = yaw;
        a.yBodyRotO = yaw;
        a.yHeadRotO = yaw;
        pinState(a);
    }

    /** Lets a held Chariot go. {@code scene}: as the Descent ends, to pray as it does when the mod makes it; else (scenes off) as it was. */
    private static void release(AzazelEntity a, boolean scene) {
        CompoundTag tag = a.getPersistentData();
        tag.remove(WAITING);
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        tag.remove(HELD);
        a.setInvulnerable(was.getBoolean("Invulnerable"));
        a.setInvisible(was.getBoolean("Invisible"));
        var data = a.getEntityData();
        data.set(AzazelEntity.ATTACK_STATE, 0);
        data.set(AzazelEntity.MERCY_TICK, 0);
        data.set(AzazelEntity.IS_AGGRO, was.getBoolean("Aggro"));
    }

    // ------------------------------------------------------------------ the phases

    /** Play the phase scene ({@code 1}: the Mask Cracks, {@code 2}: the Mask Falls) on this Chariot, mid-fight. */
    public static boolean phase(ServerLevel level, AzazelEntity a, int phase) {
        Player near = level.getNearestPlayer(a, 96);
        if (near == null || inScene(a)) return false;
        AzazelBeats.Phase b = new AzazelBeats.Phase(phase);
        Vec3 base = a.position();
        float yaw = facing(base, near, a);
        CompoundTag was = new CompoundTag();
        was.putBoolean("Invulnerable", a.isInvulnerable());
        was.putBoolean("Invisible", a.isInvisible());
        was.putBoolean("Aggro", a.getEntityData().get(AzazelEntity.IS_AGGRO));
        a.getPersistentData().put(HELD, was);
        a.setInvulnerable(true);
        a.setInvisible(true);
        a.setTarget(null);
        pinState(a);
        ActiveScene scene = SceneManager.start(level, AzazelBeats.PHASE[phase - 1], base, yaw, b.end, (s, t) -> {
            if (!a.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.release) holdStill(a, base, yaw);
            else if (a.getPersistentData().contains(HELD)) release(a, true);
        }, () -> release(a, true));
        scene.setSubject(a);
        GroidCinematics.LOG.info("[cine] azazel phase {} at {}", phase, a.blockPosition());
        return true;
    }

    // ------------------------------------------------------------------ the Mind Broken

    /** Dying any way but the mod's own (an instant kill): into the mod's death state, and so into the scene. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof AzazelEntity a) || !(a.level() instanceof ServerLevel level) || !enabled()) return;
        if (a.getPersistentData().contains(HELD) || a.getPersistentData().contains(DONE) || inScene(a)) return;
        event.setCanceled(true);
        a.setHealth(1F);
        a.getEntityData().set(AzazelEntity.ATTACK_STATE, DEATH);
        a.getEntityData().set(AzazelEntity.MERCY_TICK, 0);
        // the server tick sees it (state 9, no scene yet) and plays it
        GroidCinematics.LOG.info("[cine] azazel killed outright at {}: into the Mind Broken", a.blockPosition());
    }

    /** Play the Mind Broken on this Chariot (it is in the mod's death state). */
    public static boolean fall(ServerLevel level, AzazelEntity a) {
        Player near = level.getNearestPlayer(a, 96);
        if (near == null || inScene(a)) return false;
        AzazelBeats.Fall b = new AzazelBeats.Fall();
        Vec3 base = a.position();
        float yaw = facing(base, near, a);
        CompoundTag was = new CompoundTag();
        was.putBoolean("Invulnerable", a.isInvulnerable());
        was.putBoolean("Invisible", a.isInvisible());
        was.putBoolean("Aggro", a.getEntityData().get(AzazelEntity.IS_AGGRO));
        a.getPersistentData().put(HELD, was);
        a.setInvulnerable(true);
        a.setInvisible(true);
        a.setTarget(null);
        pinState(a);
        boolean[] written = {false};
        ActiveScene scene = SceneManager.start(level, AzazelBeats.FALL, base, yaw, b.end, (s, t) -> {
            if (!a.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.release) holdStill(a, base, yaw);
            // his mind has broken and what it held is the player's: the world knows
            if (t >= b.absorb && !written[0]) {
                written[0] = true;
                AzazelLedger.set(level.getServer(), AzazelLedger.CHARIOT_DEAD);
            }
        }, () -> finish(level, a));
        scene.setSubject(a);
        GroidCinematics.LOG.info("[cine] azazel mind broken at {}", a.blockPosition());
        return true;
    }

    /** Back to where the mod left it (ten seconds into its death, its last second to run): its own ending takes it from here. */
    private static void finish(ServerLevel level, AzazelEntity a) {
        AzazelLedger.set(level.getServer(), AzazelLedger.CHARIOT_DEAD);
        CompoundTag tag = a.getPersistentData();
        tag.remove(HELD);
        tag.remove(WAITING);
        tag.putBoolean(DONE, true);
        if (!a.isAlive()) return;
        // still unseen: the mod's death state shows its death animation from the top, and it is gone a tick after
        a.setInvulnerable(false);
        a.getEntityData().set(AzazelEntity.ATTACK_STATE, DEATH);
        a.getEntityData().set(AzazelEntity.MERCY_TICK, 199);
    }

    /** Dev: the chariots near this player, whatever state they are in. */
    public static java.util.List<AzazelEntity> near(ServerPlayer p, double r) {
        return p.level().getEntitiesOfClass(AzazelEntity.class, p.getBoundingBox().inflate(r));
    }
}
