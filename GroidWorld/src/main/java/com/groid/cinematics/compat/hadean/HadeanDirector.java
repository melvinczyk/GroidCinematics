package com.groid.cinematics.compat.hadean;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cine.scene.ActiveScene;
import com.groid.cine.scene.SceneManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import vzling.hadean.breathe.entity.mob.boss.HadeanEnforcerEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Hadean Enforcer's scenes, on the server.
 * <ul>
 * <li><b>The Last Oath</b>: every way he comes into the world. The Enforcer Altar (a Hadean Echo dropped over it, 120 ticks) makes him
 *     with the mod's spawn process set; an egg, a command or a respawner's bare re-form make him without. All of them join the world,
 *     so there is one hook. He is held from his join (no AI: the mod's own spawn sequence, its animation and its 290 ticks, is its
 *     aiStep and does not run; unhurt) while a scene shows him kneeling, chained and waking, and let go standing, the spawn marked done.</li>
 * <li><b>The Gate Holds</b>: his death. The mod runs it on {@code deathTime} (a 120 tick animation; at 120 it blasts, remakes the altar
 *     where it was summoned, places the treasure chest and removes him); the clock is held at {@link HadeanBeats.Death#HOLD} through the
 *     scene and let go at its blast beat.</li>
 * </ul>
 */
public final class HadeanDirector {
    private static final String HELD = "GroidCineHeld", DONE = "GroidCineDone";
    private static final Set<HadeanEnforcerEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    /** Dev: no scenes (to look at his own animations). */
    public static boolean quiet;

    private HadeanDirector() {}

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof HadeanEnforcerEntity e) || !(event.getLevel() instanceof ServerLevel level)) return;
        // one cast in a scene of ours (the opening's fights): not his story, never woken, fought or mourned by us
        if (com.groid.cine.scene.Staged.is(e)) return;
        // and none of his scenes while the opening is being filmed (a crypt's own sleeping Paladin must not wake into his intro)
        if (com.groid.cine.scene.SceneManager.anyActive("helvar_opening_")) return;
        TRACKED.add(e);
        if (event.loadedFromDisk()) {
            // a scene that never ended (server stopped, chunk unloaded): let him go
            if (e.getPersistentData().contains(HELD)) release(e);
            return;
        }
        if (quiet || !CineConfig.on(CineConfig.HADEAN) || !e.isAlive() || level.getNearestPlayer(e, 64) == null) return;
        // held at once: his first aiStep would otherwise start the mod's own spawn sequence
        hold(e, e.getYRot());
        level.getServer().execute(() -> {
            if (!wake(e)) release(e);
        });
    }

    /**
     * Any Enforcer's death turns Regard on, scene or no scene. {@link #startDeath} only runs when his death scene can play (a player within 64,
     * caught in his first death ticks), so a kill outside that left the Eye, the Heralds and the dawn ledger off for good.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(net.minecraftforge.event.entity.living.LivingDeathEvent event) {
        if (event.getEntity() instanceof HadeanEnforcerEntity e && e.level() instanceof ServerLevel level) com.groid.cinematics.helvar.eye.Regard.set(level.getServer(), true);
    }

    /** A player who has ever killed an Enforcer (the game's own kill statistic) turns Regard on: worlds where he fell before Regard existed, or unseen. */
    @SubscribeEvent
    public static void onLogin(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer p) || p.getServer() == null) return;
        var type = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation("hadean_breathe", "hadean_enforcer"));
        if (type != null && p.getStats().getValue(net.minecraft.stats.Stats.ENTITY_KILLED.get(type)) > 0) com.groid.cinematics.helvar.eye.Regard.set(p.getServer(), true);
    }

    private static boolean inScene(HadeanEnforcerEntity e) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == e.getId() && s.level == e.level()) return true;
        return false;
    }

    /** Plays the Last Oath on this Enforcer. False when it could not start. */
    public static boolean wake(HadeanEnforcerEntity e) {
        if (!(e.level() instanceof ServerLevel level) || !e.isAlive() || e.isRemoved() || inScene(e)) return false;
        Player near = level.getNearestPlayer(e, 64);
        if (near == null) return false;
        HadeanBeats.Wake b = new HadeanBeats.Wake();
        Vec3 base = e.position();
        float yaw = yawTo(base, near, e.getYRot());
        hold(e, yaw);
        ActiveScene scene = SceneManager.start(level, HadeanBeats.WAKE, base, yaw, b.end, (s, t) -> {
            if (!e.isAlive() || e.isRemoved()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                // kneeling where the altar was, turned to whoever came (the scene's front)
                e.setPos(base);
                e.setDeltaMovement(Vec3.ZERO);
                hold(e, yaw);
            } else if (e.getPersistentData().contains(HELD)) {
                release(e);
            }
        }, () -> release(e));
        scene.setSubject(e);
        GroidCinematics.LOG.info("[cine] hadean last oath at {}", e.blockPosition());
        return true;
    }

    /** Dev: his own clips scrubbed for the camera (see {@code HadeanLookScript}). */
    public static boolean look(HadeanEnforcerEntity e) {
        if (!(e.level() instanceof ServerLevel level) || !e.isAlive() || inScene(e)) return false;
        Player near = level.getNearestPlayer(e, 64);
        Vec3 base = e.position();
        float yaw = yawTo(base, near, e.getYRot());
        hold(e, yaw);
        ActiveScene scene = SceneManager.start(level, "hadean_look", base, yaw, com.groid.cinematics.compat.hadean.client.HadeanLookScript.LENGTH, (s, t) -> {
            e.setPos(base);
            hold(e, yaw);
        }, () -> release(e));
        scene.setSubject(e);
        return true;
    }

    private static boolean exploding;

    /**
     * His death blast (the mod: power 8, mob griefing, at deathTime 120) is kept as it is for everything but the arena: it lands in the
     * middle of our scene, in a hall of a thousand chests and block entities, and tore the server for twenty seconds (the scene stuttering and
     * its lines replaying). The same blast, the same hurt and knock-back, and the same fire, with the blocks left standing.
     */
    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Start event) {
        if (exploding || !CineConfig.on(CineConfig.HADEAN) || !(event.getExplosion().getExploder() instanceof HadeanEnforcerEntity e) || !e.isDeadOrDying()) return;
        event.setCanceled(true);
        exploding = true;
        try {
            Vec3 at = event.getExplosion().getPosition();
            event.getLevel().explode(e, at.x, at.y, at.z, 8F, Level.ExplosionInteraction.NONE);
        } finally {
            exploding = false;
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty() || !CineConfig.on(CineConfig.HADEAN)) return;
        for (HadeanEnforcerEntity e : new ArrayList<>(TRACKED)) {
            if (e.level() != level) continue;
            if (e.isRemoved()) {
                TRACKED.remove(e);
                continue;
            }
            if (!inScene(e) && e.isDeadOrDying() && e.deathTime <= 3 && com.groid.cinematics.boss.BossFights.fell(e) && !e.getPersistentData().getBoolean(DONE) && !quiet) startDeath(level, e);
        }
    }

    private static void startDeath(ServerLevel level, HadeanEnforcerEntity e) {
        if (level.getNearestPlayer(e, 64) == null) return;
        e.getPersistentData().putBoolean(DONE, true);
        com.groid.cinematics.helvar.eye.Regard.set(level.getServer(), true);          // the lock is broken: Helvar has taken notice
        HadeanBeats.Death b = new HadeanBeats.Death();
        Vec3 at = e.position();
        float yaw = yawTo(at, level.getNearestPlayer(e, 64), e.getYRot());
        ActiveScene scene = SceneManager.start(level, HadeanBeats.DEATH, at, yaw, b.end, (s, t) -> {
            if (e.isRemoved()) return;
            // his death clock is held (at 120 the mod blasts, remakes the altar, places the chest and removes him) until our blast
            if (t < b.blast) e.deathTime = Math.min(e.deathTime, HadeanBeats.Death.HOLD);
        }, null);
        scene.setSubject(e);
        GroidCinematics.LOG.info("[cine] hadean gate holds at {}", e.blockPosition());
    }

    private static float yawTo(Vec3 from, Player to, float fallback) {
        if (to == null) return fallback;
        Vec3 d = to.position().subtract(from);
        return d.horizontalDistanceSqr() < 1e-4 ? fallback : (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    /** Held: no AI, unhurt, the spawn sequence marked done (our scene is the spawn), turned to {@code yaw}. */
    /** A staged Enforcer (a scene's cast) ready to fight at once: his own spawn sequence (rising from the altar) skipped. */
    public static void stageReady(net.minecraft.world.entity.Entity entity) {
        if (!(entity instanceof HadeanEnforcerEntity e)) return;
        e.setSpawnProcess(false);
        e.setSpawned(true);
        e.setSpawnTick(0);
    }

    private static void hold(HadeanEnforcerEntity e, float yaw) {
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
        e.setSpawnProcess(false);
        e.setSpawned(true);
        e.setSpawnTick(0);
        e.setHealth(e.getMaxHealth());
        e.setYRot(yaw);
        e.yRotO = yaw;
        e.setYBodyRot(yaw);
        e.yBodyRotO = yaw;
        e.setYHeadRot(yaw);
        e.yHeadRotO = yaw;
    }

    private static void release(HadeanEnforcerEntity e) {
        CompoundTag tag = e.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        e.setNoAi(was.getBoolean("NoAI"));
        e.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
        if (e.getTarget() == null && e.level() instanceof ServerLevel level) {
            Player p = level.getNearestPlayer(e, 40);
            if (p != null && !p.isCreative() && !p.isSpectator()) e.setTarget(p);
        }
    }
}
