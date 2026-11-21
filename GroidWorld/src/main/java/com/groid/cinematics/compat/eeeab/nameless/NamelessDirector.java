package com.groid.cinematics.compat.eeeab.nameless;

import com.eeeab.animate.server.animation.AnimatedEntity;
import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityNamelessGuardian;
import com.groid.cinematics.CineConfig;
import com.groid.cine.scene.ActiveScene;
import com.groid.cine.scene.SceneManager;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Nameless Guardian's scenes, on the server. EEEAB gives it no home of its own; the pack's "Nameless Guardian Returns" datapack
 * builds it a chamber ({@code eeeabsmobs:nameless_guardian_chamber}) and summons it, dormant, in the middle. <b>The waking</b> plays
 * when a player first comes into its chamber (never for someone over it or past its walls), or when the mod wakes it first (someone
 * within its 5 blocks); once per Guardian. One with no chamber (an egg, a scroll, a command) wakes for someone within 16 blocks who
 * can see it. Through the first part it is held dormant (no AI, unhurt, inactive, turned to whoever came); at the release its own
 * activation plays, and it is let go, on them, when the scene ends.
 * <p>
 * Its first <b>madness</b> (the mod's powered state, at 60% health) is a scene: held, its core overloads, then its own roar plays out.
 * Its death is <b>its death</b>, over its own death animation and the blast it ends in.
 */
public final class NamelessDirector {
    private static final String HELD = "GroidCineHeld";
    /** The waking played (or skipped): never again for this one. Its later wakings (it goes back to sleep at its post) are its own. */
    private static final String WOKEN = "GroidNamelessWoken";
    /** Its first madness seen. */
    private static final String MAD = "GroidNamelessMad";
    private static final ResourceKey<Structure> CHAMBER = ResourceKey.create(Registries.STRUCTURE, new ResourceLocation("eeeabsmobs", "nameless_guardian_chamber"));
    private static final double NEAR = 32, LOOSE = 16;
    private static final Set<EntityNamelessGuardian> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());

    private NamelessDirector() {}

    public static List<EntityNamelessGuardian> tracked() {
        return new ArrayList<>(TRACKED);
    }

    /** In a scene of ours (held): the fight leaves it alone. */
    public static boolean held(EntityNamelessGuardian m) {
        return m.getPersistentData().contains(HELD);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof EntityNamelessGuardian m) || !(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(m);
        // a scene that never ended (server stopped, chunk unloaded): let it go
        if (event.loadedFromDisk() && held(m)) release(m);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty()) return;
        boolean on = CineConfig.on(CineConfig.NAMELESS_GUARDIAN);
        for (EntityNamelessGuardian m : new ArrayList<>(TRACKED)) {
            if (m.level() != level) continue;
            if (m.isRemoved()) {
                TRACKED.remove(m);
                continue;
            }
            if (held(m) || inScene(m) || !m.isAlive()) continue;
            CompoundTag tag = m.getPersistentData();
            if (m.getAnimation() == EntityNamelessGuardian.ROAR_ANIMATION && m.getAnimationTick() <= 3 && !tag.contains(MAD)) {
                tag.putBoolean(MAD, true);
                if (on) madness(level, m);
                continue;
            }
            if (!on || tag.contains(WOKEN)) continue;
            if (m.getAnimation() == EntityNamelessGuardian.ACTIVATE_ANIMATION && m.getAnimationTick() <= 3) {
                // the mod woke it first (someone got right up to it): the waking takes it from the top
                wake(level, m);
            } else if (!m.isActive() && m.getAnimation() == AnimatedEntity.NO_ANIMATION && arenaPlayer(level, m)) {
                wake(level, m);
            }
        }
    }

    /**
     * Someone in its arena: inside the chamber it stands in (the structure's own piece, within 10 blocks up or down), so the waking
     * never starts for someone walking over it. A Guardian with no chamber needs someone within 16 blocks who can see it.
     */
    public static boolean arenaPlayer(ServerLevel level, EntityNamelessGuardian m) {
        StructureStart home = level.structureManager().getStructureWithPieceAt(m.blockPosition(), CHAMBER);
        for (Player p : level.players()) {
            if (p.isSpectator() || p.isCreative() || !p.isAlive() || Math.abs(p.getY() - m.getY()) > 10 || p.distanceToSqr(m) > NEAR * NEAR) continue;
            if (home.isValid()) {
                StructureStart there = level.structureManager().getStructureWithPieceAt(p.blockPosition(), CHAMBER);
                if (there.isValid() && there.getChunkPos().equals(home.getChunkPos())) return true;
            } else if (p.distanceToSqr(m) <= LOOSE * LOOSE && m.hasLineOfSight(p)) return true;
        }
        return false;
    }

    private static boolean inScene(EntityNamelessGuardian m) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == m.level()) return true;
        return false;
    }

    private static Player nearest(ServerLevel level, EntityNamelessGuardian m) {
        Player best = null;
        for (Player p : level.players())
            if (!p.isSpectator() && !p.isCreative() && p.isAlive() && p.distanceToSqr(m) < 64 * 64 && (best == null || p.distanceToSqr(m) < best.distanceToSqr(m))) best = p;
        return best != null ? best : level.getNearestPlayer(m, 64);
    }

    private static float faceYaw(ServerLevel level, EntityNamelessGuardian m) {
        Player near = nearest(level, m);
        float yaw = m.getYRot();
        if (near != null) {
            Vec3 d = near.position().subtract(m.position());
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        return yaw;
    }

    private static void turn(EntityNamelessGuardian m, float yaw) {
        m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
        m.setYRot(yaw);
        m.yRotO = yaw;
        m.setYBodyRot(yaw);
        m.yBodyRotO = yaw;
        m.setYHeadRot(yaw);
        m.yHeadRotO = yaw;
    }

    /** The waking, on this Guardian (also {@code /groid nameless wake}). */
    public static void wake(ServerLevel level, EntityNamelessGuardian m) {
        NamelessBeats.Wake b = new NamelessBeats.Wake();
        float yaw = faceYaw(level, m);
        m.getPersistentData().putBoolean(WOKEN, true);
        hold(m);
        m.setAnimation(AnimatedEntity.NO_ANIMATION);
        m.setAnimationTick(0);
        m.setActive(false);
        ActiveScene scene = SceneManager.start(level, NamelessBeats.WAKE, m.position(), yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                // still dead: dark, still, turned to whoever came
                if (m.isActive()) m.setActive(false);
                turn(m, yaw);
            } else if (t == b.release) {
                m.setActive(true);
                m.playAnimation(EntityNamelessGuardian.ACTIVATE_ANIMATION);
            }
            // after the release its activation plays out as the mod made it; it stays held (no AI, unhurt) until the scene ends
        }, () -> {
            release(m);
            // awake, and on them at once (with no one to fight it would go straight back to sleep at its post)
            Player p = nearest(level, m);
            if (p != null && m.isAlive()) m.setTarget(p);
        });
        scene.setSubject(m);
    }

    /** Its first madness, on this Guardian (its roar begun; also {@code /groid nameless madness}). */
    public static void madness(ServerLevel level, EntityNamelessGuardian m) {
        NamelessBeats.Madness b = new NamelessBeats.Madness();
        float yaw = faceYaw(level, m);
        m.getPersistentData().putBoolean(MAD, true);
        hold(m);
        m.setAnimation(AnimatedEntity.NO_ANIMATION);
        m.setAnimationTick(0);
        ActiveScene scene = SceneManager.start(level, NamelessBeats.MADNESS, m.position(), yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.roar) turn(m, yaw);
            // its own roar: when it ends the mod makes it powered (its madness), as always
            else if (t == b.roar) m.playAnimation(EntityNamelessGuardian.ROAR_ANIMATION);
        }, () -> {
            release(m);
            Player p = nearest(level, m);
            if (p != null && m.isAlive()) m.setTarget(p);
        });
        scene.setSubject(m);
    }

    /** Its death: the scene over its own death animation (it is already dying: no hold). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof EntityNamelessGuardian m) || !(m.level() instanceof ServerLevel level) || !CineConfig.on(CineConfig.NAMELESS_GUARDIAN)) return;
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == level) s.stop();
        release(m);
        death(level, m);
    }

    /** Its death scene on this Guardian, now. */
    public static void death(ServerLevel level, EntityNamelessGuardian m) {
        NamelessBeats.Death b = new NamelessBeats.Death();
        ActiveScene scene = SceneManager.start(level, NamelessBeats.DEATH, m.position(), faceYaw(level, m), b.end, null, null);
        scene.setSubject(m);
    }

    private static void hold(EntityNamelessGuardian m) {
        CompoundTag tag = m.getPersistentData();
        if (tag.contains(HELD)) return;
        CompoundTag was = new CompoundTag();
        was.putBoolean("NoAI", m.isNoAi());
        was.putBoolean("Invulnerable", m.isInvulnerable());
        tag.put(HELD, was);
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setTarget(null);
        m.getNavigation().stop();
    }

    private static void release(EntityNamelessGuardian m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
        if (m.isAlive() && !m.isActive()) m.setActive(true);
    }
}
