package com.groid.cinematics.compat.dnl;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import dev.hexnowloading.dungeonnowloading.entity.boss.FairkeeperBorosEntity;
import dev.hexnowloading.dungeonnowloading.entity.boss.FairkeeperOurosEntity;
import dev.hexnowloading.dungeonnowloading.entity.boss.FairkeeperSerpentCallerEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Fairkeepers' scene, on the server: <b>the Duel of Duality</b>, every time a Serpent Caller is woken (the Redstone Idol used on it, or
 * anything else that sets it active: a command, a re-run of the fight). The mod runs its own awakening untouched (it makes Boros and Ouros
 * about 58 ticks in, and they burst through the temple and cross the room); the scene films it, the players held and kept from harm
 * the whole time, and the two serpents are held still where the awakening ends (idle) until the scene is over.
 */
public final class FairkeeperDirector {
    private static final String HELD = "GroidCineHeld";
    private static final Set<FairkeeperSerpentCallerEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<FairkeeperSerpentCallerEntity, Boolean> WAS = new WeakHashMap<>();

    private FairkeeperDirector() {}

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof FairkeeperSerpentCallerEntity c) || !(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(c);
        // loaded already awake (a fight under way): nothing to play
        WAS.put(c, c.isActivated());
        if (event.loadedFromDisk()) releaseBoth(c);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty()) return;
        for (FairkeeperSerpentCallerEntity c : new ArrayList<>(TRACKED)) {
            if (c.level() != level) continue;
            if (c.isRemoved()) {
                TRACKED.remove(c);
                WAS.remove(c);
                continue;
            }
            boolean on = c.isActivated(), was = WAS.getOrDefault(c, on);
            WAS.put(c, on);
            if (on && !was && c.isAlive() && CineConfig.on(CineConfig.FAIRKEEPERS) && !inScene(c)) wake(level, c);
        }
    }

    private static boolean inScene(FairkeeperSerpentCallerEntity c) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == c.getId() && s.level == c.level()) return true;
        return false;
    }

    /** Plays the Duel of Duality for this caller, which has just been woken. */
    public static void wake(ServerLevel level, FairkeeperSerpentCallerEntity c) {
        FairkeeperBeats.Wake b = new FairkeeperBeats.Wake();
        boolean[] held = {false};
        ActiveScene scene = SceneManager.start(level, FairkeeperBeats.WAKE, c.position(), c.getYRot(), b.end, (s, t) -> {
            if (!c.isAlive()) {
                s.stop();
                return;
            }
            // once the awakening is over (they are idle), they stand where they are until the scene is
            if (!held[0] && t >= b.title - 4) {
                held[0] = true;
                hold(c.getBoros());
                hold(c.getOuros());
            }
            if (t == b.release) releaseBoth(c);
        }, () -> releaseBoth(c));
        scene.setSubject(c);
        GroidCinematics.LOG.info("[cine] Serpent Caller woken at {}: the Duel of Duality", c.blockPosition().toShortString());
    }

    private static void hold(net.minecraft.world.entity.Entity e) {
        if (!(e instanceof Mob m) || (!(m instanceof FairkeeperBorosEntity) && !(m instanceof FairkeeperOurosEntity))) return;
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) {
            CompoundTag was = new CompoundTag();
            was.putBoolean("NoAI", m.isNoAi());
            was.putBoolean("Invulnerable", m.isInvulnerable());
            tag.put(HELD, was);
        }
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setTarget(null);
    }

    private static void releaseBoth(FairkeeperSerpentCallerEntity c) {
        release(c.getBoros());
        release(c.getOuros());
    }

    private static void release(net.minecraft.world.entity.Entity e) {
        if (!(e instanceof Mob m) || !m.getPersistentData().contains(HELD)) return;
        CompoundTag was = m.getPersistentData().getCompound(HELD);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
        m.getPersistentData().remove(HELD);
        if (m.getTarget() == null && m.level() instanceof ServerLevel level) {
            Player p = level.getNearestPlayer(m, 48);
            if (p != null && !p.isCreative() && !p.isSpectator()) m.setTarget(p);
        }
    }

    /** Every loaded Serpent Caller back to its idle, un-woken state: both serpents and the pillars gone, ready for the Idol again. */
    public static int resetAll() {
        int n = 0;
        for (FairkeeperSerpentCallerEntity c : new ArrayList<>(TRACKED)) if (reset(c)) n++;
        return n;
    }

    private static boolean reset(FairkeeperSerpentCallerEntity c) {
        if (c.isRemoved() || !(c.level() instanceof ServerLevel)) return false;
        com.groid.cinematics.core.command.BossReset.stopScenes(c);
        net.minecraft.world.entity.Entity boros = c.getBoros(), ouros = c.getOuros();
        if (boros != null) boros.discard();
        if (ouros != null) ouros.discard();
        c.setBorosId(null);
        c.setOurosId(null);
        c.removePillars();
        c.stopAllBossMusic();
        c.setActivated(false);
        c.transitionTo(FairkeeperSerpentCallerEntity.FairkeeperSerpentCallerAnimationState.IDLE);
        WAS.put(c, false);
        GroidCinematics.LOG.info("[cine] serpent caller reset at {}", c.blockPosition().toShortString());
        return true;
    }
}
