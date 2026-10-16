package com.groid.cinematics.compat.legendary.obliterator;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.miauczel.legendary_monsters.block.blockentity.TeleportMachineBlockEntity;
import net.miauczel.legendary_monsters.block.custom.TeleportMachineBlock;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.TheObliterator.TheObliteratorEntity;
import net.miauczel.legendary_monsters.item.ModItems;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Obliterator's scenes, on the server.
 * <ul>
 * <li><b>The Door</b>: an Eye Crystal set in a Teleport Machine. The machine's own ritual ({@code activeTicks}, it summons at 70) is held
 *     at 60 through our dark, our eye and our hounds, then let run to the summon; the boss is held (no AI, unhurt) through its own
 *     spawn animation, and let go at the end. A boss that joins the world another way (spawn egg, the boss respawner) gets the scene
 *     from its spawn.</li>
 * <li><b>Its second and third forms</b> (states 2 and 48): its own animations play, and the goals that run them are left alone (they
 *     set the phase flags themselves); only the scene is added.</li>
 * <li><b>Its end</b>: its death clock held, so its wreck (and the eye over it) lies there through the scene.</li>
 * <li><b>The Seal Breaks</b>: the Ender Dragon dies (every Dragon, every fight: a new Dragon is a new jailer). Its death clock is held
 *     at {@link ObliteratorBeats.Freed#HOLD} and it is kept where it hangs while the scene plays, then let finish.</li>
 * </ul>
 */
public final class ObliteratorDirector {
    private static final String HELD = "GroidCineHeld", DONE = "GroidCineDone";
    private static final List<Pending> PENDING = new ArrayList<>();
    private static final Set<TheObliteratorEntity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());

    private record Pending(ServerLevel level, BlockPos pos, long at) {}

    private ObliteratorDirector() {}

    // ------------------------------------------------------------------ the Door

    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !CineConfig.on(CineConfig.OBLITERATOR)) return;
        if (!event.getItemStack().is(ModItems.EYE_CRYSTAL.get())) return;
        if (!(level.getBlockState(event.getPos()).getBlock() instanceof TeleportMachineBlock)) return;
        PENDING.add(new Pending(level, event.getPos().immutable(), level.getGameTime()));
    }

    /** Dev: the Door at this machine, as if the crystal had just been set in it. */
    public static void begin(ServerLevel level, BlockPos machine, Player summoner) {
        if (level.getBlockEntity(machine) instanceof TeleportMachineBlockEntity be) {
            be.active = true;
            startWake(level, machine, be, summoner);
        }
    }

    private static void checkPending(ServerLevel level) {
        for (Pending p : new ArrayList<>(PENDING)) {
            if (p.level != level) continue;
            if (level.getGameTime() - p.at > 4) {
                PENDING.remove(p);
                continue;
            }
            if (level.getBlockEntity(p.pos) instanceof TeleportMachineBlockEntity be && be.active) {
                PENDING.remove(p);
                startWake(level, p.pos, be, level.getNearestPlayer(p.pos.getX() + 0.5, p.pos.getY(), p.pos.getZ() + 0.5, 24, false));
            }
        }
    }

    private static void startWake(ServerLevel level, BlockPos machine, TeleportMachineBlockEntity be, Player summoner) {
        Vec3 a = Vec3.atBottomCenterOf(machine);
        if (SceneManager.find(ObliteratorBeats.WAKE, a, 6) != null) return;
        float yaw = yawTo(a, summoner, 0);
        ObliteratorBeats.Wake b = new ObliteratorBeats.Wake(true);
        SceneManager.start(level, ObliteratorBeats.WAKE, a, yaw, b.end, (scene, t) -> {
            TheObliteratorEntity m = scene.subject() instanceof TheObliteratorEntity e ? e : null;
            if (m != null) {
                hold(m, yaw);
                if (t >= b.release && m.getPersistentData().contains(HELD)) release(m);
                return;
            }
            if (t < b.spawn - 10) {
                // the machine's ritual, held a few ticks short of the summon, until our beat
                if (level.getBlockEntity(machine) instanceof TeleportMachineBlockEntity mb) mb.activeTicks = Math.min(mb.activeTicks, 60);
                else scene.stop();
            } else if (t > b.spawn + 30) {
                scene.stop();                                       // the machine did not summon it (peaceful?)
            }
        }, () -> {
            for (TheObliteratorEntity m : TRACKED) if (m.level() == level && m.position().distanceToSqr(a) < 80 * 80) release(m);
        });
    }

    private static void startShort(ServerLevel level, TheObliteratorEntity m) {
        ObliteratorBeats.Wake b = new ObliteratorBeats.Wake(false);
        float face = yawTo(m.position(), level.getNearestPlayer(m, 64), m.getYRot());
        hold(m, face);
        ActiveScene scene = SceneManager.start(level, ObliteratorBeats.WAKE_SHORT, m.position(), yawTo(m.position(), level.getNearestPlayer(m, 64), m.getYRot()), b.end,
                (s, t) -> {
                    if (!m.isAlive()) {
                        s.stop();
                        return;
                    }
                    hold(m, m.getYRot());
                    if (t >= b.release) release(m);
                }, () -> release(m));
        scene.setSubject(m);
    }

    private static float yawTo(Vec3 from, Player to, float fallback) {
        if (to == null) return fallback;
        Vec3 d = to.position().subtract(from);
        return d.horizontalDistanceSqr() < 1e-4 ? fallback : (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    // ------------------------------------------------------------------ tracking it

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof TheObliteratorEntity m) || !(event.getLevel() instanceof ServerLevel level)) return;
        TRACKED.add(m);
        if (event.loadedFromDisk()) {
            if (m.getPersistentData().contains(HELD)) release(m);
            return;
        }
        if (!CineConfig.on(CineConfig.OBLITERATOR)) return;
        ActiveScene wake = SceneManager.find(ObliteratorBeats.WAKE, m.position(), 12);
        if (wake != null && wake.subjectId() < 0) {
            wake.setSubject(m);
            hold(m, wake.yaw);
        } else if (wake == null && SceneManager.find(ObliteratorBeats.WAKE_SHORT, m.position(), 12) == null && m.getAttackState() == 1) {
            startShort(level, m);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (!PENDING.isEmpty()) checkPending(level);
        if (level.dimension() == Level.END && CineConfig.on(CineConfig.OBLITERATOR)) checkDragons(level);
        if (TRACKED.isEmpty() || !CineConfig.on(CineConfig.OBLITERATOR)) return;
        for (TheObliteratorEntity m : new ArrayList<>(TRACKED)) {
            if (m.level() != level) continue;
            if (m.isRemoved()) {
                TRACKED.remove(m);
                continue;
            }
            if (inScene(m)) continue;
            if (m.isDeadOrDying()) {
                if (m.deathTime <= 3 && !done(m, "death")) startDeath(level, m);
            } else if (m.getAttackState() == 2 && m.attackTicks <= 3 && !done(m, "p2")) {
                startPhase(level, m, "p2", ObliteratorBeats.PHASE2, new ObliteratorBeats.Phase2().end);
            } else if (m.getAttackState() == 48 && m.attackTicks <= 3 && !done(m, "p3")) {
                startPhase(level, m, "p3", ObliteratorBeats.PHASE3, new ObliteratorBeats.Phase3().end);
            }
        }
    }

    // ------------------------------------------------------------------ the Dragon's death

    /** A Dragon that has begun to die and has not had its scene yet: whichever way it was killed, in whichever fight. */
    private static void checkDragons(ServerLevel level) {
        if (level.players().isEmpty()) return;
        for (EnderDragon d : level.getEntities(EntityTypeTest.forClass(EnderDragon.class), e -> e.dragonDeathTime > 0 && e.dragonDeathTime < ObliteratorBeats.Freed.HOLD + 20)) {
            if (d.getPersistentData().getBoolean(DONE)) continue;
            if (SceneManager.find(ObliteratorBeats.FREED, d.position(), 300) != null) continue;
            startFreed(level, d);
        }
    }

    private static void startFreed(ServerLevel level, EnderDragon d) {
        d.getPersistentData().putBoolean(DONE, true);
        com.groid.cinematics.compat.legendary.obliterator.hunt.HuntState.open(level.getServer());   // the jailer is dead: the Hunt is on, in every world
        ObliteratorBeats.Freed b = new ObliteratorBeats.Freed();
        Vec3 at = d.position();
        float yaw = yawTo(at, level.getNearestPlayer(d, 160), d.getYRot());
        Vec3[] lock = {null};
        ActiveScene scene = SceneManager.start(level, ObliteratorBeats.FREED, at, yaw, b.end, (s, t) -> {
            if (d.isRemoved() || !d.isAlive() && d.dragonDeathTime <= 0) {
                if (t < b.release) s.stop();
                return;
            }
            // "Marked. You will be found.": everyone who saw it is marked enough for the hound it sends off at the end
            if (t == b.mark) for (ServerPlayer p : level.players()) {
                if (p.isSpectator() || p.isCreative() || (!s.watching(p) && p.distanceToSqr(at) > 300 * 300)) continue;
                com.groid.cinematics.compat.legendary.obliterator.hunt.Mark.set(p, Math.max(com.groid.cinematics.compat.legendary.obliterator.hunt.Mark.get(p),
                        com.groid.cinematics.compat.legendary.obliterator.hunt.Mark.HUNTED));
                com.groid.cinematics.compat.legendary.obliterator.hunt.Pursuers.arm(p, (b.end - t) / 20 + 40);
            }
            if (t >= b.release) return;
            // its death is held where it has got to (the clock would carry it up, and on to its end)
            if (d.dragonDeathTime >= ObliteratorBeats.Freed.HOLD) {
                if (lock[0] == null) lock[0] = d.position();
                d.dragonDeathTime = ObliteratorBeats.Freed.HOLD;
                d.setPos(lock[0]);
                d.setDeltaMovement(Vec3.ZERO);
            }
        }, null);
        scene.setSubject(d);
    }

    private static boolean inScene(TheObliteratorEntity m) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == m.level()) return true;
        return false;
    }

    private static boolean done(TheObliteratorEntity m, String what) {
        return m.getPersistentData().getCompound(DONE).getBoolean(what);
    }

    private static void markDone(TheObliteratorEntity m, String what) {
        CompoundTag d = m.getPersistentData().getCompound(DONE);
        d.putBoolean(what, true);
        m.getPersistentData().put(DONE, d);
    }

    // ------------------------------------------------------------------ its forms, its end

    private static void startPhase(ServerLevel level, TheObliteratorEntity m, String what, String key, int length) {
        markDone(m, what);
        ActiveScene scene = SceneManager.start(level, key, m.position(), m.getYRot(), length, (s, t) -> {
            if (!m.isAlive()) s.stop();
        }, null);
        scene.setSubject(m);
    }

    private static void startDeath(ServerLevel level, TheObliteratorEntity m) {
        markDone(m, "death");
        // the Obliterator is dead: its eyes close and its hounds go home, in every world, for good
        com.groid.cinematics.compat.legendary.obliterator.hunt.HuntState.end(level.getServer());
        com.groid.cinematics.compat.legendary.obliterator.hunt.Pursuers.endAll(level.getServer());
        ObliteratorBeats.Death b = new ObliteratorBeats.Death();
        ActiveScene scene = SceneManager.start(level, ObliteratorBeats.DEATH, m.position(), m.getYRot(), b.end, (s, t) -> {
            if (m.isRemoved()) return;
            // its wreck lies there through the scene: the death clock held (it is removed at 102)
            if (t < b.release) m.deathTime = Math.min(m.deathTime, ObliteratorBeats.Death.HOLD);
        }, null);
        scene.setSubject(m);
    }

    // ------------------------------------------------------------------ holding it

    /** Held: no AI, unhurt, turned to {@code yaw} (it faces whoever set the crystal). */
    private static void hold(TheObliteratorEntity m, float yaw) {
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
        m.setYRot(yaw);
        m.yRotO = yaw;
        m.setYBodyRot(yaw);
        m.yBodyRotO = yaw;
        m.setYHeadRot(yaw);
        m.yHeadRotO = yaw;
    }

    private static void release(TheObliteratorEntity m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
        m.setAttackState(0);
        if (m.getTarget() == null && m.level() instanceof ServerLevel level) {
            Player p = level.getNearestPlayer(m, 60);
            if (p != null && !p.isCreative() && !p.isSpectator()) m.setTarget(p);
        }
    }
}
