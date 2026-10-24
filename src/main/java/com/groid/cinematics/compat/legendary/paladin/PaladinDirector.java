package com.groid.cinematics.compat.legendary.paladin;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Possessed Paladin's scenes, on the server.
 * <ul>
 * <li><b>The Cursed Oath</b>: the way every fight begins. The arena's sleeper ({@code is_Sleep}) is woken by a player coming within
 *     {@link #APPROACH} blocks; a Paladin that joins the world already awake (a scroll, an egg, a command) gets the short
 *     {@link PaladinBeats.WakeShort} instead. He is held from the trigger (no AI: the mod's own awakening is his aiStep and does
 *     not run; unhurt) while the scene plays, marked woken, and let go standing, facing the player, to fight.</li>
 * <li><b>Orion</b>: the mod moves him to his second phase at half health ({@link PossessedPaladinEntity#getIsSecondPhase()});
 *     the scene holds him through the change (the fight's clock stops for 20-odd seconds on every client watching) and lets him go
 *     mid-fight. Once per him.</li>
 * <li><b>Released</b>: his death. The mod runs its own removal off {@code deathTime} (removed at 100); the clock is held at
 *     {@link PaladinBeats.Death#HOLD} through the scene and let go at its end, so he is removed in the dark after it.</li>
 * </ul>
 */
public final class PaladinDirector {
    private static final String HELD = "GroidCineHeld";
    private static final String DONE_WAKE = "GroidCineWoken", DONE_PHASE = "GroidCinePhase", DONE_DEATH = "GroidCineDead";
    /** How close a player must come to the sleeper (and to an un-woken Paladin) to start his scene. */
    public static final double APPROACH = 26;
    private static final Set<PossessedPaladinEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    /** Dev: no scenes (to look at his own animations, or to film a scene by command alone). */
    public static boolean quiet;

    private static final java.util.Map<net.minecraft.world.entity.Mob, Boolean> PAUSED = new java.util.WeakHashMap<>();

    private PaladinDirector() {}

    /** Every other creature near the scene is stopped (no AI) until {@link #thaw}. */
    private static void pauseOthers(PossessedPaladinEntity e) {
        for (net.minecraft.world.entity.Mob m : e.level().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, e.getBoundingBox().inflate(60), x -> x != e)) {
            if (!PAUSED.containsKey(m)) PAUSED.put(m, m.isNoAi());
            m.setNoAi(true);
            m.setTarget(null);
        }
    }

    private static void thaw() {
        PAUSED.forEach((m, was) -> {
            if (!m.isRemoved()) m.setNoAi(was);
        });
        PAUSED.clear();
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof PossessedPaladinEntity e) || !(event.getLevel() instanceof ServerLevel level)) return;
        // one cast in a scene of ours (the opening's fights): not his story, never woken, fought or mourned by us
        if (com.groid.cinematics.cinema.scene.Staged.is(e)) return;
        // and none of his scenes while the opening is being filmed (a crypt's own sleeping Paladin must not wake into his intro)
        if (com.groid.cinematics.cinema.scene.SceneManager.anyActive("helvar_opening_")) return;
        TRACKED.add(e);
        if (event.loadedFromDisk()) {
            // a scene that never ended (server stopped, chunk unloaded): let him go
            if (e.getPersistentData().contains(HELD)) release(e);
            return;
        }
        if (quiet || !CineConfig.on(CineConfig.PALADIN) || !e.isAlive() || level.getNearestPlayer(e, 64) == null) return;
        // held at once: his first aiStep would otherwise start the mod's own wakening
        hold(e, e.getYRot());
        boolean sleeper = e.isSleep();
        level.getServer().execute(() -> {
            if (!(sleeper ? wake(e) : wakeShort(e))) release(e);
        });
    }

    /** Dev: where every Paladin the director knows is (and whether he is still in the world). */
    public static String where() {
        StringBuilder sb = new StringBuilder();
        for (PossessedPaladinEntity e : TRACKED) sb.append(e.blockPosition().toShortString()).append(e.isRemoved() ? " removed " + e.getRemovalReason() : "").append("; ");
        return sb.toString();
    }

    private static boolean inScene(PossessedPaladinEntity e) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == e.getId() && s.level == e.level()) return true;
        return false;
    }

    /** Plays the Cursed Oath on this Paladin. False when it could not start. */
    public static boolean wake(PossessedPaladinEntity e) {
        if (!(e.level() instanceof ServerLevel level) || !e.isAlive() || e.isRemoved() || inScene(e)) return false;
        Player near = level.getNearestPlayer(e, 64);
        if (near == null) return false;
        PaladinBeats.Wake b = new PaladinBeats.Wake();
        Vec3 base = e.position();
        float yaw = yawTo(base, near, e.getYRot());
        hold(e, yaw);
        ActiveScene scene = SceneManager.start(level, PaladinBeats.WAKE, base, yaw, b.end, (s, t) -> {
            if (!e.isAlive() || e.isRemoved()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                pauseOthers(e);
                e.setPos(base);
                e.setDeltaMovement(Vec3.ZERO);
                hold(e, yaw);
                if (t >= b.rise) {
                    // he is awake now (the mod's data says so; our scene is the waking)
                    e.setSleep(false);
                    e.setAwakened(true);
                }
            } else if (e.getPersistentData().contains(HELD)) {
                e.getPersistentData().putBoolean(DONE_WAKE, true);
                release(e);
            }
        }, () -> {
            thaw();
            release(e);
        });
        scene.setSubject(e);
        GroidCinematics.LOG.info("[cine] paladin cursed oath at {}", e.blockPosition());
        return true;
    }

    /** Plays the short stinger on a Paladin who joined the world awake (a scroll's, an egg's, a command's). */
    public static boolean wakeShort(PossessedPaladinEntity e) {
        if (!(e.level() instanceof ServerLevel level) || !e.isAlive() || e.isRemoved() || inScene(e)) return false;
        Player near = level.getNearestPlayer(e, 64);
        if (near == null) return false;
        PaladinBeats.WakeShort b = new PaladinBeats.WakeShort();
        Vec3 base = e.position();
        float yaw = yawTo(base, near, e.getYRot());
        hold(e, yaw);
        ActiveScene scene = SceneManager.start(level, PaladinBeats.WAKE_SHORT, base, yaw, b.end, (s, t) -> {
            if (!e.isAlive() || e.isRemoved()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                pauseOthers(e);
                e.setPos(base);
                e.setDeltaMovement(Vec3.ZERO);
                hold(e, yaw);
            } else if (e.getPersistentData().contains(HELD)) {
                e.getPersistentData().putBoolean(DONE_WAKE, true);
                release(e);
            }
        }, () -> {
            thaw();
            release(e);
        });
        scene.setSubject(e);
        GroidCinematics.LOG.info("[cine] paladin stinger at {}", e.blockPosition());
        return true;
    }

    /** Plays Orion on this Paladin (his second phase). False when it could not start. */
    public static boolean phase(PossessedPaladinEntity e) {
        if (!(e.level() instanceof ServerLevel level) || !e.isAlive() || e.isRemoved() || inScene(e)) return false;
        Player near = level.getNearestPlayer(e, 64);
        if (near == null) return false;
        PaladinBeats.Phase b = new PaladinBeats.Phase();
        Vec3 base = e.position();
        float yaw = yawTo(base, near, e.getYRot());
        hold(e, yaw);
        e.getPersistentData().putBoolean(DONE_PHASE, true);
        ActiveScene scene = SceneManager.start(level, PaladinBeats.PHASE2, base, yaw, b.end, (s, t) -> {
            if (!e.isAlive() || e.isRemoved()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                // mid-fight: held where he stood, his phase already the mod's own (half health)
                pauseOthers(e);
                e.setPos(base);
                e.setDeltaMovement(Vec3.ZERO);
                hold(e, yaw);
                // the curse's skin torn off: his red second form (the mod moves its phase in his AI, which is held, so it is moved here,
                // at the tearing, and every renderer of his — body, eyes, wings, blades — reads it)
                if (t >= b.torn && e.getPhase() < 2) e.setPhase(2);
            } else if (e.getPersistentData().contains(HELD)) {
                release(e);
            }
        }, () -> {
            thaw();
            release(e);
        });
        scene.setSubject(e);
        GroidCinematics.LOG.info("[cine] paladin orion at {}", e.blockPosition());
        return true;
    }

    private static void startDeath(ServerLevel level, PossessedPaladinEntity e) {
        if (level.getNearestPlayer(e, 64) == null) return;
        e.getPersistentData().putBoolean(DONE_DEATH, true);
        // he dies in the curse's red form, however he was brought down
        if (e.getPhase() < 2) e.setPhase(2);
        PaladinBeats.Death b = new PaladinBeats.Death();
        Vec3 at = e.position();
        float yaw = yawTo(at, level.getNearestPlayer(e, 64), e.getYRot());
        ActiveScene scene = SceneManager.start(level, PaladinBeats.DEATH, at, yaw, b.end, (s, t) -> {
            pauseOthers(e);
            if (e.isRemoved()) return;
            // his death clock is held (the mod removes him at 100) until our scene has let him go in the dark
            if (t < b.release) e.deathTime = Math.min(e.deathTime, PaladinBeats.Death.HOLD);
        }, PaladinDirector::thaw);
        scene.setSubject(e);
        GroidCinematics.LOG.info("[cine] paladin released at {}", e.blockPosition());
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty() || !CineConfig.on(CineConfig.PALADIN)) return;
        for (PossessedPaladinEntity e : new ArrayList<>(TRACKED)) {
            if (e.level() != level) continue;
            if (e.isRemoved()) {
                TRACKED.remove(e);
                continue;
            }
            if (e.isSleep() && !e.getIsAwakened()) com.groid.cinematics.core.command.BossReset.noteOrigin(e);
            if (quiet || inScene(e) || com.groid.cinematics.cinema.scene.Staged.is(e) || com.groid.cinematics.cinema.scene.SceneManager.anyActive("helvar_opening_")) continue;
            if (e.isDeadOrDying()) {
                if (e.deathTime <= 3 && !e.getPersistentData().getBoolean(DONE_DEATH)) startDeath(level, e);
                continue;
            }
            CompoundTag tag = e.getPersistentData();
            Player near = level.getNearestPlayer(e, APPROACH);
            if (near == null) continue;
            if (tag.getBoolean(DONE_WAKE)) {
                // woken; his second phase is the next scene of his fight (once)
                if (e.getIsSecondPhase() && !tag.getBoolean(DONE_PHASE)) phase(e);
            } else if (e.isSleep()) {
                wake(e);
            } else if (e.getIsAwakened()) {
                // the mod woke him on its own before we could: his scene has passed
                tag.putBoolean(DONE_WAKE, true);
            } else {
                wakeShort(e);
            }
        }
    }

    /**
     * Puts every loaded Paladin back to his dormant state: scene stopped, scene marks cleared, full health, asleep, first phase,
     * back at his spawn, so the Cursed Oath plays again for the next player. Returns how many were reset.
     */
    public static int resetAll() {
        int n = 0;
        for (PossessedPaladinEntity e : new ArrayList<>(TRACKED)) if (reset(e)) n++;
        return n;
    }

    public static boolean reset(PossessedPaladinEntity e) {
        if (e.isRemoved() || !e.isAlive() || !(e.level() instanceof ServerLevel)) return false;
        com.groid.cinematics.core.command.BossReset.stopScenes(e);
        release(e);
        CompoundTag tag = e.getPersistentData();
        tag.remove(HELD);
        tag.remove(DONE_WAKE);
        tag.remove(DONE_PHASE);
        tag.remove(DONE_DEATH);
        try {
            var f = net.miauczel.legendary_monsters.entity.AnimatedMonster.OriginClasses.IAnimatedBoss.class.getDeclaredField("totalDamageTaken");
            f.setAccessible(true);
            f.setFloat(e, 0F);
        } catch (ReflectiveOperationException ex) {
            GroidCinematics.LOG.warn("[cine] paladin reset: {}", ex.toString());
        }
        e.setPhase(0);
        e.setAwakened(false);
        e.setSleep(true);
        e.setTarget(null);
        e.setNoAi(false);
        e.setInvulnerable(false);
        e.setHealth(e.getMaxHealth());
        e.removeAllEffects();
        if (!com.groid.cinematics.core.command.BossReset.home(e)) {
            net.minecraft.core.BlockPos home = e.getSpawnBlockPos();
            if (home != null && home.distSqr(e.blockPosition()) < 512 * 512) e.teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
        }
        e.setDeltaMovement(Vec3.ZERO);
        thaw();
        GroidCinematics.LOG.info("[cine] paladin reset at {}", e.blockPosition());
        return true;
    }

    private static float yawTo(Vec3 from, Player to, float fallback) {
        if (to == null) return fallback;
        Vec3 d = to.position().subtract(from);
        return d.horizontalDistanceSqr() < 1e-4 ? fallback : (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    /** Held: no AI, unhurt, his position kept, turned to {@code yaw}. */
    /** Dev: a staged Paladin's state, for the log. */
    public static String stageState(net.minecraft.world.entity.Entity entity) {
        if (!(entity instanceof PossessedPaladinEntity e)) return "?";
        return "sleep " + e.isSleep() + " awake " + e.getIsAwakened() + " noai " + e.isNoAi() + " target " + (e.getTarget() == null ? "none" : e.getTarget().getName().getString())
                + " at " + e.blockPosition().toShortString();
    }

    /** A staged Paladin (a scene's cast) awake and fighting at once, not asleep in his crypt. */
    public static void stageReady(net.minecraft.world.entity.Entity entity) {
        if (!(entity instanceof PossessedPaladinEntity e)) return;
        e.setSleep(false);
        e.setAwakened(true);
    }

    private static void hold(PossessedPaladinEntity e, float yaw) {
        CompoundTag tag = e.getPersistentData();
        if (!tag.contains(HELD)) {
            CompoundTag was = new CompoundTag();
            was.putBoolean("NoAI", e.isNoAi());
            was.putBoolean("Invulnerable", e.isInvulnerable());
            tag.put(HELD, was);
        }
        e.setNoAi(true);
        e.setInvulnerable(true);
        e.setTarget(null);
        e.setYRot(yaw);
        e.yRotO = yaw;
        e.setYBodyRot(yaw);
        e.yBodyRotO = yaw;
        e.setYHeadRot(yaw);
        e.yHeadRotO = yaw;
    }

    private static void release(PossessedPaladinEntity e) {
        CompoundTag tag = e.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        e.setNoAi(was.getBoolean("NoAI"));
        e.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
        // his home (the mod walks him back to it out of a fight): a template placed without the mod's spawn setup keeps the one it was
        // saved with, in another world's coordinates, and he would be sent there the moment he is let go
        net.minecraft.core.BlockPos home = e.getSpawnBlockPos();
        if (home == null || home.distSqr(e.blockPosition()) > 64 * 64) e.setSpawnBlockPos(e.blockPosition());
        if (e.isAlive() && e.getTarget() == null && e.level() instanceof ServerLevel level) {
            Player p = level.getNearestPlayer(e, 40);
            if (p != null && !p.isCreative() && !p.isSpectator()) e.setTarget(p);
        }
    }
}
