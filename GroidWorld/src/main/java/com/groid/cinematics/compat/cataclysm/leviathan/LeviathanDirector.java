package com.groid.cinematics.compat.cataclysm.leviathan;

import com.github.L_Ender.cataclysm.blockentities.AltarOfAbyss_Block_Entity;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.The_Leviathan_Entity;
import com.github.L_Ender.cataclysm.init.ModBlocks;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.groid.cinematics.CineConfig;
import com.groid.cine.scene.ActiveScene;
import com.groid.cine.scene.SceneManager;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
 * The Leviathan's scenes, on the server.
 * <ul>
 * <li><b>The Awakening</b>: an Abyssal Sacrifice laid on an Altar of Abyss. The altar's own countdown ({@code summoningticks}, it
 *     summons at 122) is held so that the Titan is summoned just before our {@code emerge} beat; he is then held (no AI, unhurt,
 *     no gravity) and <i>flown</i>: in from the dark far behind the rift, through it, over the altar, turning to face the
 *     summoner; and let go at the end. Any Leviathan that joins the world another way (spawn egg, the boss respawner) gets the
 *     scene without the altar, from where it stands.</li>
 * </ul>
 */
public final class LeviathanDirector {
    private static final String HELD = "GroidCineHeld", DONE = "GroidCineDone";
    private static final List<Pending> PENDING = new ArrayList<>();
    private static final Set<The_Leviathan_Entity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());

    private record Pending(ServerLevel level, BlockPos pos, long at) {}

    private LeviathanDirector() {}

    /** One of the Titan's own animations by name (dev: to see what each does). */
    static com.github.L_Ender.lionfishapi.server.animation.Animation animation(String name) {
        return switch (name) {
            case "stun" -> The_Leviathan_Entity.LEVIATHAN_STUN;
            case "phase2" -> The_Leviathan_Entity.LEVIATHAN_PHASE2;
            case "dimension" -> The_Leviathan_Entity.LEVIATHAN_BREAK_DIMENSION;
            case "tail" -> The_Leviathan_Entity.LEVIATHAN_TAIL_WHIPS;
            case "bite" -> The_Leviathan_Entity.LEVIATHAN_BITE;
            case "blast" -> The_Leviathan_Entity.LEVIATHAN_ABYSS_BLAST;
            case "rush" -> The_Leviathan_Entity.LEVIATHAN_RUSH;
            case "hold" -> The_Leviathan_Entity.LEVIATHAN_TENTACLE_HOLD;
            case "death" -> The_Leviathan_Entity.LEVIATHAN_DEATH;
            case "strike" -> The_Leviathan_Entity.LEVIATHAN_TENTACLE_STRIKE_UPPER_R;
            default -> null;
        };
    }

    // ------------------------------------------------------------------ the Awakening

    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !CineConfig.on(CineConfig.LEVIATHAN)) return;
        if (!event.getItemStack().is(ModItems.ABYSSAL_SACRIFICE.get())) return;
        if (!level.getBlockState(event.getPos()).is(ModBlocks.ALTAR_OF_ABYSS.get())) return;
        PENDING.add(new Pending(level, event.getPos().immutable(), level.getGameTime()));
    }

    /** Dev: the Awakening at this altar, as if the sacrifice had just been laid on it. */
    public static void begin(ServerLevel level, BlockPos altar, Player player) {
        if (level.getBlockEntity(altar) instanceof AltarOfAbyss_Block_Entity be) {
            be.setItem(0, new ItemStack(ModItems.ABYSSAL_SACRIFICE.get()));
            startWake(level, altar, be, player);
        }
    }

    private static void checkPending(ServerLevel level) {
        for (Pending p : new ArrayList<>(PENDING)) {
            if (p.level != level) continue;
            if (level.getGameTime() - p.at > 4) {
                PENDING.remove(p);
                continue;
            }
            if (level.getBlockEntity(p.pos) instanceof AltarOfAbyss_Block_Entity be && be.getItem(0).is(ModItems.ABYSSAL_SACRIFICE.get())) {
                PENDING.remove(p);
                startWake(level, p.pos, be, level.getNearestPlayer(p.pos.getX() + 0.5, p.pos.getY(), p.pos.getZ() + 0.5, 16, false));
            }
        }
    }

    /** The altar's countdown at scene tick t: never past what makes it summon (at 122) a few ticks before {@code emerge}. */
    static int holdAltar(LeviathanBeats.Wake b, int t) {
        return Math.max(2, 123 - (b.emerge - 10) + t);
    }

    private static void startWake(ServerLevel level, BlockPos altar, AltarOfAbyss_Block_Entity be, Player summoner) {
        Vec3 a = Vec3.atBottomCenterOf(altar).add(0, 1, 0);
        if (SceneManager.find(LeviathanBeats.WAKE, a, 4) != null) return;
        float yaw = yawTo(a, summoner, 0);
        LeviathanBeats.Wake b = new LeviathanBeats.Wake(true);
        Flight flight = new Flight(a, yaw, b);
        SceneManager.start(level, LeviathanBeats.WAKE, a, yaw, b.end, (scene, t) -> {
            The_Leviathan_Entity m = scene.subject() instanceof The_Leviathan_Entity e ? e : null;
            if (t < b.emerge - 10) {
                // the altar's countdown, held until our beat (and the sacrifice taken back: no scene)
                if (!(level.getBlockEntity(altar) instanceof AltarOfAbyss_Block_Entity alt) || !alt.getItem(0).is(ModItems.ABYSSAL_SACRIFICE.get())) {
                    if (m == null) scene.stop();
                    return;
                }
                alt.summoningticks = Math.min(alt.summoningticks, holdAltar(b, t));
                return;
            }
            if (m == null) {
                if (t > b.emerge + 20) scene.stop();            // the altar did not summon it (peaceful?)
                return;
            }
            fly(m, flight, t, b);
        }, () -> {
            for (The_Leviathan_Entity m : TRACKED) if (m.level() == level && m.position().distanceToSqr(a) < 80 * 80) release(m);
        });
    }

    private static void startShort(ServerLevel level, The_Leviathan_Entity m) {
        LeviathanBeats.Wake b = new LeviathanBeats.Wake(false);
        hold(m);
        Vec3 a = m.position();
        float yaw = yawTo(a, level.getNearestPlayer(m, 96), m.getYRot());
        Flight flight = new Flight(a, yaw, b);
        ActiveScene scene = SceneManager.start(level, LeviathanBeats.WAKE_SHORT, a, yaw, b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            fly(m, flight, t, b);
        }, () -> release(m));
        scene.setSubject(m);
    }

    // ------------------------------------------------------------------ flying him

    /**
     * Where the Titan goes: from {@code start}, far behind the rift and out of sight in the dark water, through the {@code rift}
     * (behind and above the altar) and over the altar to {@code end}, where he hangs, turned to the summoner.
     */
    private static final class Flight {
        final Vec3 rift, start, end;
        final float faceYaw;

        Flight(Vec3 a, float yaw, LeviathanBeats.Wake b) {
            Vec3 front = Vec3.directionFromRotation(0, yaw);
            this.faceYaw = yaw;
            this.end = LeviathanBeats.endAt(a);
            this.rift = LeviathanBeats.riftAt(a, front);
            Vec3 d = rift.subtract(end).normalize();
            this.start = rift.add(d.scale(48));
        }

        /** His position at scene tick t. */
        Vec3 at(int t, LeviathanBeats.Wake b) {
            int into = b.emerge - 44;
            if (t <= into) return start;
            if (t < b.emerge) {
                double k = (t - into) / 44.0;
                return start.lerp(rift, k * k);
            }
            double k = Mth.clamp((t - b.emerge) / (double) LeviathanBeats.GLIDE, 0, 1);
            double e = 1 - Math.pow(1 - k, 2.2);
            Vec3 p = rift.lerp(end, e);
            // a slow weave as he comes
            Vec3 side = new Vec3(-(end.z - rift.z), 0, end.x - rift.x).normalize();
            return p.add(side.scale(Math.sin(k * Math.PI * 1.4) * 6 * (1 - k)));
        }
    }

    private static void fly(The_Leviathan_Entity m, Flight f, int t, LeviathanBeats.Wake b) {
        if (!m.isAlive()) return;
        // his own animations, played while he is held: the arms thrown wide as he settles, the roar
        if (t == b.arrive - 16) animate(m, The_Leviathan_Entity.LEVIATHAN_BREAK_DIMENSION);
        if (t == b.kneel - 4) animate(m, The_Leviathan_Entity.LEVIATHAN_PHASE2);
        if (t < b.release) {
            Vec3 p = f.at(t, b), q = f.at(t + 2, b);
            m.setPos(p.x, p.y, p.z);
            m.setDeltaMovement(Vec3.ZERO);
            Vec3 d = q.subtract(p);
            float yaw = d.horizontalDistanceSqr() < 1e-4 ? f.faceYaw : (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
            float pitch = d.lengthSqr() < 1e-6 ? 0F : (float) -(Mth.atan2(d.y, Math.sqrt(d.horizontalDistanceSqr())) * Mth.RAD_TO_DEG);
            // over the altar he turns to face the summoner and levels out
            double turn = Mth.clamp((t - (b.arrive - 40)) / 40.0, 0, 1);
            turn = turn * turn * (3 - 2 * turn);
            yaw = f.faceYaw + Mth.wrapDegrees(yaw - f.faceYaw) * (float) (1 - turn);
            pitch *= (float) (1 - turn);
            m.setYRot(yaw);
            m.yRotO = yaw;
            m.setYBodyRot(yaw);
            m.yBodyRotO = yaw;
            m.setYHeadRot(yaw);
            m.yHeadRotO = yaw;
            m.setXRot(pitch);
            m.xRotO = pitch;
        } else if (m.getPersistentData().contains(HELD)) {
            release(m);
        }
    }

    private static void animate(The_Leviathan_Entity m, com.github.L_Ender.lionfishapi.server.animation.Animation a) {
        com.github.L_Ender.lionfishapi.server.animation.AnimationHandler.INSTANCE.sendAnimationMessage(m, a);
    }

    private static float yawTo(Vec3 from, Player to, float fallback) {
        if (to == null) return fallback;
        Vec3 d = to.position().subtract(from);
        return d.horizontalDistanceSqr() < 1e-4 ? fallback : (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
    }

    // ------------------------------------------------------------------ tracking him

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof The_Leviathan_Entity m) || !(event.getLevel() instanceof ServerLevel level)) return;
        TRACKED.add(m);
        if (event.loadedFromDisk()) {
            if (m.getPersistentData().contains(HELD)) release(m);
            return;
        }
        if (!CineConfig.on(CineConfig.LEVIATHAN)) return;
        ActiveScene wake = SceneManager.find(LeviathanBeats.WAKE, m.position(), 12);
        if (wake != null && wake.subjectId() < 0) {
            wake.setSubject(m);
            hold(m);
        } else if (wake == null && SceneManager.find(LeviathanBeats.WAKE_SHORT, m.position(), 12) == null) {
            startShort(level, m);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (!PENDING.isEmpty()) checkPending(level);
        if (TRACKED.isEmpty() || !CineConfig.on(CineConfig.LEVIATHAN)) return;
        for (The_Leviathan_Entity m : new ArrayList<>(TRACKED)) {
            if (m.level() != level) continue;
            if (m.isRemoved()) {
                TRACKED.remove(m);
                continue;
            }
            if (inScene(m)) continue;
            if (m.isDeadOrDying()) {
                if (m.deathTime <= 3 && com.groid.cinematics.boss.BossFights.fell(m) && !done(m, "death")) startDeath(level, m);
            } else if (m.getAnimation() == The_Leviathan_Entity.LEVIATHAN_PHASE2 && m.getAnimationTick() <= 3 && !done(m, "phase2")) {
                startPhase(level, m);
            }
        }
    }

    private static boolean inScene(The_Leviathan_Entity m) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == m.getId() && s.level == m.level()) return true;
        return false;
    }

    private static boolean done(The_Leviathan_Entity m, String what) {
        return m.getPersistentData().getCompound(DONE).getBoolean(what);
    }

    private static void markDone(The_Leviathan_Entity m, String what) {
        CompoundTag d = m.getPersistentData().getCompound(DONE);
        d.putBoolean(what, true);
        m.getPersistentData().put(DONE, d);
    }

    // ------------------------------------------------------------------ half health, death

    private static void startPhase(ServerLevel level, The_Leviathan_Entity m) {
        markDone(m, "phase2");
        LeviathanBeats.Phase b = new LeviathanBeats.Phase();
        hold(m);
        ActiveScene scene = SceneManager.start(level, LeviathanBeats.PHASE2, m.position(), m.getYRot(), b.end, (s, t) -> {
            if (!m.isAlive()) {
                s.stop();
                return;
            }
            m.setDeltaMovement(Vec3.ZERO);
            if (t < b.release && m.getAnimation() == The_Leviathan_Entity.LEVIATHAN_PHASE2) m.setAnimationTick(Math.min(m.getAnimationTick(), LeviathanBeats.Phase.HOLD));
        }, () -> release(m));
        scene.setSubject(m);
    }

    private static void startDeath(ServerLevel level, The_Leviathan_Entity m) {
        markDone(m, "death");
        LeviathanBeats.Death b = new LeviathanBeats.Death();
        ActiveScene scene = SceneManager.start(level, LeviathanBeats.DEATH, m.position(), m.getYRot(), b.end, (s, t) -> {
            if (m.isRemoved()) return;
            // it lies in the water through the scene: its death clock and its last pose held
            if (t < b.release) {
                m.deathTime = Math.min(m.deathTime, 100);
                if (m.getAnimation() == The_Leviathan_Entity.LEVIATHAN_DEATH) m.setAnimationTick(Math.min(m.getAnimationTick(), LeviathanBeats.Death.HOLD));
            }
        }, null);
        scene.setSubject(m);
    }

    // ------------------------------------------------------------------ holding him

    private static void hold(The_Leviathan_Entity m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) {
            CompoundTag was = new CompoundTag();
            was.putBoolean("NoAI", m.isNoAi());
            was.putBoolean("Invulnerable", m.isInvulnerable());
            was.putBoolean("NoGravity", m.isNoGravity());
            tag.put(HELD, was);
        }
        m.setNoAi(true);
        m.setInvulnerable(true);
        m.setNoGravity(true);
        m.setTarget(null);
    }

    private static void release(The_Leviathan_Entity m) {
        CompoundTag tag = m.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        m.setNoAi(was.getBoolean("NoAI"));
        m.setInvulnerable(was.getBoolean("Invulnerable"));
        m.setNoGravity(was.getBoolean("NoGravity"));
        tag.remove(HELD);
        if (m.getTarget() == null && m.level() instanceof ServerLevel level) {
            Player p = level.getNearestPlayer(m, 60);
            if (p != null && !p.isCreative() && !p.isSpectator()) m.setTarget(p);
        }
    }
}
