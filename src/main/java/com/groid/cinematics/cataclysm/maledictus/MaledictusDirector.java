package com.groid.cinematics.cataclysm.maledictus;

import com.github.L_Ender.cataclysm.blockentities.Cursed_tombstone_Entity;
import com.github.L_Ender.cataclysm.blocks.Cursed_Tombstone_Block;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.scene.ActiveScene;
import com.groid.cinematics.scene.SceneManager;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Maledictus's scenes, on the server.
 * <ul>
 * <li><b>The Rising</b>: a Cursed Tombstone is lit (and powered). Its own countdown (the block entity's {@code tickCount}, 63
 *     ticks to the summon) is held so that he is summoned on our {@code emerge} beat; he is then held (no AI, unhurt, turned
 *     to the nearest player) and let go at the end. Any Maledictus that joins the world another way (spawn egg, the boss
 *     respawner) gets the scene without the tombstone.</li>
 * <li><b>His death</b>: his death clock held so he lies there through it.</li>
 * </ul>
 */
public final class MaledictusDirector {
    private static final String HELD = "GroidCineHeld", DONE = "GroidCineDone";
    private static final List<Pending> PENDING = new ArrayList<>();
    private static final Set<Maledictus_Entity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());

    private record Pending(ServerLevel level, BlockPos pos, long at) {}

    private MaledictusDirector() {}

    // ------------------------------------------------------------------ the Rising

    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !CineConfig.on(CineConfig.MALEDICTUS)) return;
        if (!(level.getBlockState(event.getPos()).getBlock() instanceof Cursed_Tombstone_Block)) return;
        PENDING.add(new Pending(level, event.getPos().immutable(), level.getGameTime()));
    }

    /** Dev: the Rising at this tombstone (lit and powered if it is not). */
    public static void light(ServerLevel level, BlockPos pos) {
        var state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof Cursed_Tombstone_Block)) return;
        level.setBlock(pos, state.setValue(Cursed_Tombstone_Block.LIT, true).setValue(Cursed_Tombstone_Block.POWERED, true), 3);
        PENDING.add(new Pending(level, pos.immutable(), level.getGameTime()));
    }

    private static void checkPending(ServerLevel level) {
        for (Pending p : new ArrayList<>(PENDING)) {
            if (p.level != level) continue;
            if (level.getGameTime() - p.at > 12000) {
                PENDING.remove(p);
                continue;
            }
            var state = level.getBlockState(p.pos);
            if (!(state.getBlock() instanceof Cursed_Tombstone_Block)) {
                PENDING.remove(p);
                continue;
            }
            if (state.getValue(Cursed_Tombstone_Block.LIT) && state.getValue(Cursed_Tombstone_Block.POWERED)
                    && level.getBlockEntity(p.pos) instanceof Cursed_tombstone_Entity be && be.tickCount >= 1) {
                PENDING.remove(p);
                startRise(level, p.pos, be);
            }
        }
    }

    private static void startRise(ServerLevel level, BlockPos pos, Cursed_tombstone_Entity tomb) {
        Vec3 a = Vec3.atBottomCenterOf(pos);
        if (SceneManager.find(MaledictusBeats.RISE, a, 4) != null) return;
        Player near = level.getNearestPlayer(a.x, a.y, a.z, 64, false);
        float yaw = yawTo(a, near, 0);
        MaledictusBeats.Rise b = new MaledictusBeats.Rise(true);
        final double groundY = a.y;
        final double[] hover = {Double.NaN};
        final int[] until = {0};
        SceneManager.start(level, MaledictusBeats.RISE, a, yaw, b.end, (scene, t) -> {
            Maledictus_Entity m = scene.subject() instanceof Maledictus_Entity e ? e : null;
            if (t < b.emerge - 2) {
                // the stone's countdown, held a breath short of the summon, until our beat
                if (level.getBlockEntity(pos) instanceof Cursed_tombstone_Entity be) be.tickCount = Math.min(be.tickCount, 62);
                return;
            }
            if (m == null) {
                if (t > b.emerge + 12) scene.stop();           // the stone did not summon him
                return;
            }
            holdTick(level, m, t, b);
            perform(m, t, b, groundY, hover, until);
        }, () -> {
            for (Maledictus_Entity m : TRACKED) if (m.level() == level && m.position().distanceToSqr(a) < 16 * 16) release(m);
        });
    }

    private static void startShort(ServerLevel level, Maledictus_Entity m) {
        MaledictusBeats.Rise b = new MaledictusBeats.Rise(false);
        hold(m);
        ActiveScene scene = SceneManager.start(level, MaledictusBeats.RISE_SHORT, m.position(), yawTo(m.position(), level.getNearestPlayer(m, 64), m.getYRot()), b.end,
                (s, t) -> {
                    if (!m.isAlive()) {
                        s.stop();
                        return;
                    }
                    holdTick(level, m, t, b);
                }, () -> release(m));
        scene.setSubject(m);
    }

    /** Cataclysm's attack states of his animations (what the client plays when the state changes), and how long each runs (ticks). */
    private static final int FALL_LOOP = 4, FALL_END = 5;

    /**
     * His descent, in his own animations: with no AI nothing tells his client to play any, so the state is set here and put back
     * to idle when its animation is done. He comes down out of the air on the debt (the fall, the landing). The rest of his
     * performance (the bowed rising, the fists, the halberd levelled and raised) is posed on the client ({@code MaledictusStage}):
     * his combat attacks would look like a fight.
     */
    private static void perform(Maledictus_Entity m, int t, MaledictusBeats.Rise b, double groundY, double[] hover, int[] until) {
        if (until[0] > 0 && t >= until[0]) {
            m.setAttackState(0);
            until[0] = 0;
        }
        if (t == b.helvar + 70 && Double.isNaN(hover[0])) hover[0] = m.getY();
        if (t == b.descend) {
            m.setFlying(false);
            play(m, FALL_LOOP, 200, t, until);
        }
        if (t >= b.descend && t < b.land && !Double.isNaN(hover[0])) {
            double k = Mth.clamp((t - b.descend) / (double) (b.land - b.descend), 0, 1);
            k = k * k;
            m.setPos(m.getX(), Mth.lerp(k, hover[0], groundY), m.getZ());
        }
        if (t == b.land) {
            m.setPos(m.getX(), groundY, m.getZ());
            play(m, FALL_END, 28, t, until);
        }
    }

    private static void play(Maledictus_Entity m, int state, int ticks, int t, int[] until) {
        m.setAttackState(state);
        m.attackTicks = 0;
        until[0] = t + ticks;
    }

    private static void holdTick(ServerLevel level, Maledictus_Entity m, int t, MaledictusBeats.Rise b) {
        if (!m.isAlive()) return;
        if (t < b.release) {
            m.setDeltaMovement(Vec3.ZERO);
            Player p = level.getNearestPlayer(m, 64);
            float yaw = yawTo(m.position(), p, m.getYRot());
            m.setYRot(yaw);
            m.yRotO = yaw;
            m.setYBodyRot(yaw);
            m.yBodyRotO = yaw;
            m.setYHeadRot(yaw);
            m.yHeadRotO = yaw;
        } else if (m.getPersistentData().contains(HELD)) {
            release(m);
        }
    }

    private static float yawTo(Vec3 from, Player to, float fallback) {
        if (to == null) return fallback;
        Vec3 d = to.position().subtract(from);
        return d.horizontalDistanceSqr() < 1e-4 ? fallback : (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    // ------------------------------------------------------------------ tracking him

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Maledictus_Entity m) || !(event.getLevel() instanceof ServerLevel level)) return;
        TRACKED.add(m);
        if (event.loadedFromDisk()) {
            if (m.getPersistentData().contains(HELD)) release(m);
            return;
        }
        if (!CineConfig.on(CineConfig.MALEDICTUS)) return;
        ActiveScene rise = SceneManager.find(MaledictusBeats.RISE, m.position(), 6);
        if (rise != null && rise.subjectId() < 0) {
            rise.setSubject(m);
            hold(m);
        } else if (rise == null && SceneManager.find(MaledictusBeats.RISE_SHORT, m.position(), 6) == null) {
            startShort(level, m);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (!PENDING.isEmpty()) checkPending(level);
        if (TRACKED.isEmpty() || !CineConfig.on(CineConfig.MALEDICTUS)) return;
        for (Maledictus_Entity m : new ArrayList<>(TRACKED)) {
            if (m.level() != level) continue;
            if (m.isRemoved()) {
                TRACKED.remove(m);
                continue;
            }
            if (m.isDeadOrDying() && m.deathTime <= 3 && !m.getPersistentData().getCompound(DONE).getBoolean("death") && !inScene(m)) startDeath(level, m);
        }
    }

    private static boolean inScene(Maledictus_Entity m) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == m.level()) return true;
        return false;
    }

    // ------------------------------------------------------------------ his death

    private static void startDeath(ServerLevel level, Maledictus_Entity m) {
        CompoundTag d = m.getPersistentData().getCompound(DONE);
        d.putBoolean("death", true);
        m.getPersistentData().put(DONE, d);
        MaledictusBeats.Death b = new MaledictusBeats.Death();
        Player near = level.getNearestPlayer(m, 64);
        ActiveScene scene = SceneManager.start(level, MaledictusBeats.DEATH, m.position(), yawTo(m.position(), near, m.getYRot()), b.end, (s, t) -> {
            if (m.isRemoved()) return;
            // he lies there through the scene: his death clock held
            if (t < b.release) m.deathTime = Math.min(m.deathTime, MaledictusBeats.Death.HOLD);
        }, null);
        scene.setSubject(m);
    }

    // ------------------------------------------------------------------ holding him

    private static void hold(Maledictus_Entity m) {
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

    private static void release(Maledictus_Entity m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
        tag.remove(HELD);
        if (m.getTarget() == null && m.level() instanceof ServerLevel level) {
            Player p = level.getNearestPlayer(m, 40);
            if (p != null && !p.isCreative() && !p.isSpectator()) m.setTarget(p);
        }
    }
}
