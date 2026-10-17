package com.groid.cinematics.compat.cataclysm.harbinger;

import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Harbinger_Entity;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Harbinger's scene, on the server. It sleeps (Cataclysm's {@code isAct} false) until a Nether Star is used on it, which
 * Cataclysm answers by spending the star, setting {@code isAct}, fixing its home and healing it, and then it runs its own
 * 40-tick power-up. Here the star is taken first: the interaction is cancelled, the star spent, and <b>Boot</b> plays with
 * the machine held (no AI, unhurt) and still asleep; at the {@code power} beat Cataclysm's own activation is carried out
 * by hand, and the machine is let go when it stands.
 * <p>
 * It works for any Harbinger however it came to be (the spawn egg, a structure, the Entity Respawner re-forming a dead one
 * as a bare, sleeping entity): the trigger is the star, not the spawn. Should something else wake one (a command, NBT), a
 * short Boot plays from the power-up on.
 */
public final class HarbingerDirector {
    private static final String HELD = "GroidCineHeld";
    private static final Set<The_Harbinger_Entity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());
    /** Whether each one was awake last tick (to see something else waking it). */
    private static final java.util.Map<The_Harbinger_Entity, Boolean> WAS = new WeakHashMap<>();

    private HarbingerDirector() {}

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof The_Harbinger_Entity h) || !(event.getLevel() instanceof ServerLevel)) return;
        TRACKED.add(h);
        WAS.put(h, h.getIsAct());
        // a scene that never ended (server stopped, chunk unloaded): let it go
        if (event.loadedFromDisk() && h.getPersistentData().contains(HELD)) release(h);
    }

    /** The Nether Star: ours before Cataclysm's own handling. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onUse(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof The_Harbinger_Entity h) || !(event.getLevel() instanceof ServerLevel)) return;
        if (!event.getItemStack().is(Items.NETHER_STAR) || h.getIsAct() || !CineConfig.on(CineConfig.HARBINGER)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (h.getPersistentData().contains(HELD) || inScene(h)) return;
        Player p = event.getEntity();
        if (boot(h, p, true) && !p.isCreative()) event.getItemStack().shrink(1);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRACKED.isEmpty()) return;
        for (The_Harbinger_Entity h : new ArrayList<>(TRACKED)) {
            if (h.level() != level) continue;
            if (h.isRemoved()) {
                TRACKED.remove(h);
                WAS.remove(h);
                continue;
            }
            boolean act = h.getIsAct();
            if (!act) com.groid.cinematics.core.command.BossReset.noteOrigin(h);
            boolean was = WAS.getOrDefault(h, act);
            WAS.put(h, act);
            // woken by something that is not the star (a command, NBT): its power-up, filmed
            if (act && !was && h.isAlive() && !h.getPersistentData().contains(HELD) && !inScene(h) && CineConfig.on(CineConfig.HARBINGER)) {
                boot(h, level.getNearestPlayer(h, 64), false);
            }
        }
    }

    private static boolean inScene(The_Harbinger_Entity h) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == h.getId() && s.level == h.level()) return true;
        return false;
    }

    /**
     * Play Boot on this Harbinger. {@code fromStar}: it is asleep and the star is being offered (the full scene); otherwise it
     * is already waking, and only the power-up is played. False when the scene could not start.
     */
    public static boolean boot(The_Harbinger_Entity h, @Nullable Player near, boolean fromStar) {
        if (!(h.level() instanceof ServerLevel level) || !h.isAlive() || h.getPersistentData().contains(HELD) || inScene(h)) {
            com.groid.cinematics.GroidCinematics.LOG.info("[cine] harbinger boot refused: alive={} held={}", h.isAlive(), h.getPersistentData().contains(HELD));
            return false;
        }
        HarbingerBeats.Boot b = new HarbingerBeats.Boot();
        // the scene faces whoever offered the star (seen from the machine)
        float yaw = h.getYRot();
        if (near != null) {
            Vec3 d = near.position().subtract(h.position());
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        final float faceYaw = yaw;
        // the short version starts the full one's clock at the power-up less a breath
        final int skip = fromStar ? 0 : b.power - 16;
        hold(h);
        if (fromStar && h.getIsAct()) h.setIsAct(false);
        ActiveScene scene = SceneManager.start(level, fromStar ? HarbingerBeats.BOOT : HarbingerBeats.BOOT_SHORT, h.position(), yaw, b.end - skip, (s, t0) -> {
            int t = t0 + skip;
            if (!h.isAlive()) {
                s.stop();
                return;
            }
            h.setDeltaMovement(Vec3.ZERO);
            h.setTarget(null);
            if (t < b.release) {
                h.setYRot(faceYaw);
                h.yRotO = faceYaw;
                h.setYBodyRot(faceYaw);
                h.yBodyRotO = faceYaw;
            }
            // its three heads turn to look at you from the scan on (the Wither's own head-tracking)
            if (near != null && t >= b.scan && t < b.release) for (int i = 0; i < 3; i++) h.setAlternativeTarget(i, near.getId());
            else if (t >= b.release) for (int i = 0; i < 3; i++) h.setAlternativeTarget(i, 0);
            if (fromStar && t < b.power && h.getIsAct()) h.setIsAct(false);
            if (fromStar && t == b.power) {
                // Cataclysm's own handling of the star, carried out here: awake, its home fixed, healed whole
                h.setIsAct(true);
                h.setHomePos(GlobalPos.of(level.dimension(), h.blockPosition()));
                h.heal(h.getMaxHealth());
            }
            if (t >= b.release && h.getPersistentData().contains(HELD)) release(h);
        }, () -> release(h));
        scene.setSubject(h);
        return true;
    }

    private static void hold(The_Harbinger_Entity h) {
        CompoundTag tag = h.getPersistentData();
        CompoundTag was = new CompoundTag();
        was.putBoolean("NoAI", h.isNoAi());
        was.putBoolean("Invulnerable", h.isInvulnerable());
        tag.put(HELD, was);
        h.setNoAi(true);
        h.setInvulnerable(true);
        h.setTarget(null);
    }

    private static void release(The_Harbinger_Entity h) {
        CompoundTag tag = h.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        h.setNoAi(was.getBoolean("NoAI"));
        h.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
        if (h.getIsAct() && h.getTarget() == null && h.level() instanceof ServerLevel level) {
            Player p = level.getNearestPlayer(h, 40);
            if (p != null && !p.isCreative() && !p.isSpectator()) h.setTarget(p);
        }
    }

    /** Every loaded Harbinger back to sleep ({@code isAct} false) where it first stood. */
    public static int resetAll() {
        int n = 0;
        for (The_Harbinger_Entity h : new ArrayList<>(TRACKED)) if (reset(h)) n++;
        return n;
    }

    private static boolean reset(The_Harbinger_Entity h) {
        if (h.isRemoved() || !h.isAlive() || !(h.level() instanceof ServerLevel)) return false;
        com.groid.cinematics.core.command.BossReset.stopScenes(h);
        release(h);
        h.getPersistentData().remove(HELD);
        h.setNoAi(false);
        h.setInvulnerable(false);
        h.setTarget(null);
        h.removeAllEffects();
        h.setIsLaserMode(false);
        h.setIsCharge(false);
        h.setIsAct(false);
        h.setHealth(h.getMaxHealth());
        WAS.put(h, false);
        com.groid.cinematics.core.command.BossReset.home(h);
        com.groid.cinematics.GroidCinematics.LOG.info("[cine] harbinger reset at {}", h.blockPosition());
        return true;
    }
}
