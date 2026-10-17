package com.groid.cinematics.compat.cataclysm.remnant;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Ancient_Remnant.Ancient_Remnant_Entity;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Ancient Remnant's scene, on the server. It sleeps until a player gives it the Necklace of the Desert (right-click),
 * which Cataclysm answers by spending the necklace, fixing its home, hanging the necklace on it and starting its own 80-tick
 * awakening (attack state 2). Here the necklace is taken first: the interaction is cancelled, the necklace spent, and
 * <b>The Dry One</b> plays with the Titan held (no AI, unhurt) in its sleep (attack state 1); at the {@code power} beat
 * Cataclysm's own handling is carried out by hand and the Titan let go to wake as its mod made it.
 * <p>
 * It works for any Remnant however it came to be (the spawn egg, the pyramid's structure, the Entity Respawner re-forming a
 * dead one as a bare, sleeping entity with no necklace): the trigger is the necklace, not the spawn. Should something else
 * hang the necklace on one (a command, NBT), a short version plays.
 */
public final class RemnantDirector {
    private static final String HELD = "GroidCineHeld";
    private static final Set<Ancient_Remnant_Entity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<Ancient_Remnant_Entity, Boolean> WAS = new WeakHashMap<>();

    private RemnantDirector() {}

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Ancient_Remnant_Entity r) || !(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(r);
        WAS.put(r, r.getNecklace());
        // a scene that never ended (server stopped, chunk unloaded): let it go
        if (event.loadedFromDisk() && r.getPersistentData().contains(HELD)) release(r);
    }

    /** The necklace: ours before Cataclysm's own handling. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onUse(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Ancient_Remnant_Entity r) || !(event.getLevel() instanceof ServerLevel)) return;
        if (!event.getItemStack().is(ModItems.NECKLACE_OF_THE_DESERT.get()) || r.getNecklace() || !CineConfig.on(CineConfig.REMNANT)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (r.getPersistentData().contains(HELD) || inScene(r)) return;
        Player p = event.getEntity();
        if (wake(r, p, true) && !p.isCreative()) event.getItemStack().shrink(1);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty()) return;
        for (Ancient_Remnant_Entity r : new ArrayList<>(TRACKED)) {
            if (r.level() != level) continue;
            if (r.isRemoved()) {
                TRACKED.remove(r);
                WAS.remove(r);
                continue;
            }
            boolean on = r.getNecklace();
            if (!on) com.groid.cinematics.core.command.BossReset.noteOrigin(r);
            boolean was = WAS.getOrDefault(r, on);
            WAS.put(r, on);
            // woken by something that is not the necklace (a command, NBT): the short version
            if (on && !was && r.isAlive() && !r.getPersistentData().contains(HELD) && !inScene(r) && CineConfig.on(CineConfig.REMNANT)) {
                wake(r, level.getNearestPlayer(r, 64), false);
            }
        }
    }

    private static boolean inScene(Ancient_Remnant_Entity r) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == r.getId() && s.level == r.level()) return true;
        return false;
    }

    /**
     * Play The Dry One on this Remnant. {@code fromNecklace}: it is asleep and the necklace is being offered (the full scene);
     * otherwise it has already been woken, and the short version is played from the power-up on. False when it could not start.
     */
    public static boolean wake(Ancient_Remnant_Entity r, @Nullable Player near, boolean fromNecklace) {
        if (!(r.level() instanceof ServerLevel level) || !r.isAlive() || r.getPersistentData().contains(HELD) || inScene(r)) {
            GroidCinematics.LOG.info("[cine] remnant wake refused: alive={} held={}", r.isAlive(), r.getPersistentData().contains(HELD));
            return false;
        }
        RemnantBeats.Wake b = new RemnantBeats.Wake();
        float yaw = r.getYRot();
        if (near != null) {
            Vec3 d = near.position().subtract(r.position());
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        final float faceYaw = yaw;
        final int skip = fromNecklace ? 0 : b.power - 40;
        clearMarker(level, r);
        hold(r);
        r.setNecklace(false);
        r.setAttackState(1);
        ActiveScene scene = SceneManager.start(level, fromNecklace ? RemnantBeats.WAKE : RemnantBeats.WAKE_SHORT, r.position(), yaw, b.end - skip, (s, t0) -> {
            int t = t0 + skip;
            if (!r.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.power) {
                r.setDeltaMovement(Vec3.ZERO);
                r.setTarget(null);
                r.setNecklace(false);
                if (r.getAttackState() != 1) r.setAttackState(1);
            }
            if (t == b.power) {
                // Cataclysm's own handling of the necklace, carried out here: hung on it, its home fixed, and it wakes (80 ticks)
                r.setHomePos(GlobalPos.of(level.dimension(), r.blockPosition()));
                r.setNecklace(true);
                r.setAttackState(2);
                WAS.put(r, true);
                // its AI back for the awakening goal; still unhurt until it stands
                CompoundTag was = r.getPersistentData().getCompound(HELD);
                r.setNoAi(was.getBoolean("NoAI"));
            }
            if (t >= b.release && r.getPersistentData().contains(HELD)) release(r);
        }, () -> release(r));
        scene.setSubject(r);
        return true;
    }

    /** The pyramid's data marker (a structure block) under the Titan, left behind when the structure is placed by command: a purple-and-black cube. */
    private static void clearMarker(ServerLevel level, Ancient_Remnant_Entity r) {
        BlockPos at = r.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-2, -2, -2), at.offset(2, 1, 2))) {
            if (level.getBlockState(p).is(Blocks.STRUCTURE_BLOCK)) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        }
    }

    private static void hold(Ancient_Remnant_Entity r) {
        CompoundTag tag = r.getPersistentData();
        CompoundTag was = new CompoundTag();
        was.putBoolean("NoAI", r.isNoAi());
        was.putBoolean("Invulnerable", r.isInvulnerable());
        tag.put(HELD, was);
        r.setNoAi(true);
        r.setInvulnerable(true);
        r.setTarget(null);
    }

    private static void release(Ancient_Remnant_Entity r) {
        CompoundTag tag = r.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        r.setNoAi(was.getBoolean("NoAI"));
        r.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
        if (r.getNecklace() && r.getTarget() == null && r.level() instanceof ServerLevel level) {
            Player p = level.getNearestPlayer(r, 40);
            if (p != null && !p.isCreative() && !p.isSpectator()) r.setTarget(p);
        }
    }

    /** Every loaded Remnant back asleep (its attack state 1, no necklace) where it first lay. */
    public static int resetAll() {
        int n = 0;
        for (Ancient_Remnant_Entity r : new ArrayList<>(TRACKED)) if (reset(r)) n++;
        return n;
    }

    private static boolean reset(Ancient_Remnant_Entity r) {
        if (r.isRemoved() || !r.isAlive() || !(r.level() instanceof ServerLevel)) return false;
        com.groid.cinematics.core.command.BossReset.stopScenes(r);
        release(r);
        r.getPersistentData().remove(HELD);
        r.setNoAi(false);
        r.setInvulnerable(false);
        r.setTarget(null);
        r.removeAllEffects();
        r.setHealth(r.getMaxHealth());
        r.setNecklace(false);
        r.setAttackState(1);
        WAS.put(r, false);
        com.groid.cinematics.core.command.BossReset.home(r);
        GroidCinematics.LOG.info("[cine] remnant reset at {}", r.blockPosition());
        return true;
    }
}
