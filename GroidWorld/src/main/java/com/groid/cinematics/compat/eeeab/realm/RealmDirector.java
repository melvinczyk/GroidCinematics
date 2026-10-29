package com.groid.cinematics.compat.eeeab.realm;

import com.eeeab.animate.server.animation.AnimatedEntity;
import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;
import com.groid.cinematics.CineConfig;
import com.groid.cine.scene.ActiveScene;
import com.groid.cine.scene.SceneManager;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * The Realm Warden's scene, on the server. A dormant Warden (its ruin's) wakes when someone comes within its range, in its ACTIVATE
 * animation: that start is <b>the Warden Wakes</b>. One that comes into the world already awake (egg, command, a re-formed one) plays
 * the same scene when a player first comes into its arena (the ruins' own pieces: never for someone over it or past its walls). Through the first part it is held dormant (no AI, unhurt, inactive, turned to whoever
 * woke it); at the release its own activation plays, and it is let go when the scene ends.
 * <p>
 * When the mod puts it in its second phase, <b>Overload</b>: held again, it breaks down and gets back up red, and from then on hits
 * harder (ours on top of the mod's own second-phase bonus). Its death is <b>its death</b>: the body bursts into its parts and goes dark.
 */
public final class RealmDirector {
    private static final String HELD = "GroidCineHeld";
    private static final String PENDING = "GroidRealmPending";
    /** Woken by someone outside its arena (above it, beyond its walls): held dormant (the old NoAI kept here) until someone comes in. */
    private static final String DORMANT = "GroidRealmDormant";
    private static final ResourceKey<Structure> RUINS = ResourceKey.create(Registries.STRUCTURE, new ResourceLocation("eeeabsmobs", "coreforge_ruins"));
    /** Its second phase seen (the Overload played, or skipped): never again for this one. */
    private static final String OVERLOADED = "GroidRealmOverloaded";
    private static final UUID RED_ATTACK = UUID.fromString("5b0e7c1a-3f7d-4e62-9a8b-2d4c6e8f0a17");
    private static final UUID RED_SPEED = UUID.fromString("5b0e7c1a-3f7d-4e62-9a8b-2d4c6e8f0a18");
    private static final double NEAR = 40;
    private static final Set<EntityRealmWarden> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());

    private RealmDirector() {}

    public static List<EntityRealmWarden> tracked() {
        return new ArrayList<>(TRACKED);
    }

    /** In a scene of ours (held): the fight leaves it alone. */
    public static boolean held(EntityRealmWarden m) {
        return m.getPersistentData().contains(HELD);
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof EntityRealmWarden m) || !(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(m);
        // a scene that never ended (server stopped, chunk unloaded): let it go
        if (event.loadedFromDisk() && held(m)) release(m);
        if (event.loadedFromDisk()) undormant(m);
        if (!event.loadedFromDisk() && m.isAlwaysActive()) m.getPersistentData().putBoolean(PENDING, true);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty()) return;
        boolean on = CineConfig.on(CineConfig.REALM_WARDEN);
        for (EntityRealmWarden m : new ArrayList<>(TRACKED)) {
            if (m.level() != level) continue;
            if (m.isRemoved()) {
                TRACKED.remove(m);
                continue;
            }
            if (held(m) || inScene(m) || !m.isAlive()) continue;
            if (m.isSecondPhase() && !m.getPersistentData().contains(OVERLOADED)) {
                m.getPersistentData().putBoolean(OVERLOADED, true);
                if (on) overload(level, m);
                else empower(m);
                continue;
            }
            if (!on) continue;
            boolean arena = arenaPlayer(level, m);
            if (m.getPersistentData().contains(DORMANT)) {
                if (arena) {
                    undormant(m);
                    wake(level, m);
                }
            } else if (m.getAnimation() == EntityRealmWarden.ACTIVATE_ANIMATION && m.getAnimationTick() <= 3) {
                m.getPersistentData().remove(PENDING);
                if (arena) wake(level, m);
                else dormant(m);
            } else if (m.getPersistentData().contains(PENDING) && arena) {
                m.getPersistentData().remove(PENDING);
                wake(level, m);
            }
        }
    }

    /**
     * Someone in its arena: inside the Coreforge Ruins it stands in (the structure's own pieces, within 10 blocks up or down), so
     * the waking never starts for someone walking over its ruin or past its walls. A Warden outside its ruins (an egg, a command)
     * needs someone within 24 blocks who can see it.
     */
    public static boolean arenaPlayer(ServerLevel level, EntityRealmWarden m) {
        StructureStart home = level.structureManager().getStructureWithPieceAt(m.blockPosition(), RUINS);
        for (Player p : level.players()) {
            if (p.isSpectator() || !p.isAlive() || Math.abs(p.getY() - m.getY()) > 10 || p.distanceToSqr(m) > NEAR * NEAR) continue;
            if (home.isValid()) {
                StructureStart there = level.structureManager().getStructureWithPieceAt(p.blockPosition(), RUINS);
                if (there.isValid() && there.getChunkPos().equals(home.getChunkPos())) return true;
            } else if (p.distanceToSqr(m) <= 24 * 24 && m.hasLineOfSight(p)) return true;
        }
        return false;
    }

    /** Its activation called off: dark, still, no AI of its own until someone is in its arena. */
    private static void dormant(EntityRealmWarden m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(DORMANT)) tag.putBoolean(DORMANT, m.isNoAi());
        m.setNoAi(true);
        m.playAnimation(AnimatedEntity.NO_ANIMATION);
        m.setActive(false);
        m.setTarget(null);
    }

    private static void undormant(EntityRealmWarden m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(DORMANT)) return;
        m.setNoAi(tag.getBoolean(DORMANT));
        tag.remove(DORMANT);
    }

    private static boolean inScene(EntityRealmWarden m) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == m.level()) return true;
        return false;
    }

    private static float faceYaw(ServerLevel level, EntityRealmWarden m) {
        Player near = level.getNearestPlayer(m, 64);
        float yaw = m.getYRot();
        if (near != null) {
            Vec3 d = near.position().subtract(m.position());
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        return yaw;
    }

    /** The Warden Wakes, on this Warden (also {@code /groid realm wake}). */
    public static void wake(ServerLevel level, EntityRealmWarden m) {
        RealmBeats.Wake b = new RealmBeats.Wake();
        float yaw = faceYaw(level, m);
        hold(m);
        m.setAnimation(AnimatedEntity.NO_ANIMATION);
        m.setAnimationTick(0);
        ActiveScene scene = SceneManager.start(level, RealmBeats.WAKE, m.position(), yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                // still dead: dark, still, turned to whoever it will wake on
                if (m.isActive()) m.setActive(false);
                m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
                m.setYRot(yaw);
                m.yRotO = yaw;
                m.setYBodyRot(yaw);
                m.yBodyRotO = yaw;
                m.setYHeadRot(yaw);
                m.yHeadRotO = yaw;
            } else if (t == b.release) {
                m.playAnimation(EntityRealmWarden.ACTIVATE_ANIMATION);
            }
            // after the release its activation plays out as the mod made it; it stays held (no AI, unhurt) until the scene ends
        }, () -> release(m));
        scene.setSubject(m);
    }

    /** Overload, on this Warden (its second phase begun; also {@code /groid realm overload}). */
    public static void overload(ServerLevel level, EntityRealmWarden m) {
        RealmBeats.Overload b = new RealmBeats.Overload();
        float yaw = faceYaw(level, m);
        m.getPersistentData().putBoolean(OVERLOADED, true);
        hold(m);
        m.setAnimation(AnimatedEntity.NO_ANIMATION);
        m.setAnimationTick(0);
        ActiveScene scene = SceneManager.start(level, RealmBeats.OVERLOAD, m.position(), yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.rise) {
                // broken down: still, turned to them (the client folds it to its knees)
                m.setDeltaMovement(0, m.getDeltaMovement().y, 0);
                m.setYRot(yaw);
                m.yRotO = yaw;
                m.setYBodyRot(yaw);
                m.yBodyRotO = yaw;
                m.setYHeadRot(yaw);
                m.yHeadRotO = yaw;
            } else if (t == b.rise) {
                m.playAnimation(EntityRealmWarden.ACTIVATE_ANIMATION);
            } else if (t == b.burst) {
                // the overload bursts out of it: whoever stands close is thrown back (no harm: it is a scene)
                for (Player p : level.getEntitiesOfClass(Player.class, m.getBoundingBox().inflate(12), p -> !p.isSpectator() && !p.isCreative())) {
                    Vec3 d = p.position().subtract(m.position()).multiply(1, 0, 1);
                    d = d.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : d.normalize();
                    p.setDeltaMovement(p.getDeltaMovement().add(d.x * 1.4, 0.5, d.z * 1.4));
                    p.hurtMarked = true;
                }
            }
        }, () -> {
            release(m);
            empower(m);
        });
        scene.setSubject(m);
    }

    /** Overloaded: harder blows (every hit of its own and of ours scales from its attack damage) and a little faster. */
    private static void empower(EntityRealmWarden m) {
        var atk = m.getAttribute(Attributes.ATTACK_DAMAGE);
        if (atk != null && atk.getModifier(RED_ATTACK) == null)
            atk.addPermanentModifier(new AttributeModifier(RED_ATTACK, "Groid overload", 0.4, AttributeModifier.Operation.MULTIPLY_BASE));
        var spd = m.getAttribute(Attributes.MOVEMENT_SPEED);
        if (spd != null && spd.getModifier(RED_SPEED) == null)
            spd.addPermanentModifier(new AttributeModifier(RED_SPEED, "Groid overload", 0.15, AttributeModifier.Operation.MULTIPLY_BASE));
    }

    /** Its death: the scene over its own death animation (it is already dying: no hold). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof EntityRealmWarden m) || !(m.level() instanceof ServerLevel level) || !CineConfig.on(CineConfig.REALM_WARDEN)) return;
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == level) s.stop();
        release(m);
        death(level, m);
    }

    /** Its death scene on this Warden, now (also used by the dev test). */
    public static void death(ServerLevel level, EntityRealmWarden m) {
        RealmBeats.Death b = new RealmBeats.Death();
        ActiveScene scene = SceneManager.start(level, RealmBeats.DEATH, m.position(), faceYaw(level, m), b.end, null, null);
        scene.setSubject(m);
    }

    private static void hold(EntityRealmWarden m) {
        CompoundTag tag = m.getPersistentData();
        CompoundTag was = new CompoundTag();
        was.putBoolean("NoAI", m.isNoAi());
        was.putBoolean("Invulnerable", m.isInvulnerable());
        tag.put(HELD, was);
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setTarget(null);
    }

    private static void release(EntityRealmWarden m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
        if (!m.isActive()) m.setActive(true);
    }
}
