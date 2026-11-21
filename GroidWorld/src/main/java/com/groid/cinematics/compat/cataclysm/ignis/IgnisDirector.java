package com.groid.cinematics.compat.cataclysm.ignis;

import com.github.L_Ender.cataclysm.blockentities.AltarOfFire_Block_Entity;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignis_Entity;
import com.github.L_Ender.cataclysm.init.ModBlocks;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cine.scene.ActiveScene;
import com.groid.cine.scene.SceneManager;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Ignis's scenes, on the server: when each starts, and Ignis (and his altar) held to its beats.
 * <ul>
 * <li><b>The Rekindling</b>: Burning Ashes laid on an Altar of Fire. The altar's own countdown is held back (its public
 *     {@code summoningticks}) so that Cataclysm itself summons him at our {@code ignite} beat, with everything its summon
 *     does (his home, the blocks cleared); he is then held: no AI, unhurt, floating, turned to his summoner, lowered onto
 *     the altar, and let go at the end.</li>
 * <li><b>Soulfire</b> and <b>No Quarter</b>: his own PHASE_2 / PHASE_3 animation starting (at two thirds and a third of his
 *     health): held at its tick 20 while our part plays, then let run.</li>
 * <li><b>The Extinguished Fire</b>: his death; his death clock held back so he lies there through it.</li>
 * </ul>
 * Whatever holds him is written on him ({@code GroidCineHeld}) and undone when the scene ends; if the server stops or his
 * chunk unloads mid-scene, it is undone when he is next loaded.
 */
public final class IgnisDirector {
    private static final String HELD = "GroidCineHeld";
    private static final String DONE = "GroidCineDone";
    /** Altars ashes were just laid on (checked the tick after, once the altar has taken them), with who laid them. */
    private static final List<Pending> PENDING = new ArrayList<>();
    private static final Set<Ignis_Entity> TRACKED = Collections.newSetFromMap(new WeakHashMap<>());

    private record Pending(ServerLevel level, BlockPos pos, UUID player, long at) {}

    private IgnisDirector() {}

    // ------------------------------------------------------------------ the Rekindling

    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !CineConfig.on(CineConfig.IGNIS)) return;
        if (!event.getItemStack().is(ModItems.BURNING_ASHES.get())) return;
        if (!level.getBlockState(event.getPos()).is(ModBlocks.ALTAR_OF_FIRE.get())) return;
        PENDING.add(new Pending(level, event.getPos().immutable(), event.getEntity().getUUID(), level.getGameTime()));
    }

    /** Called by dev tools: the Rekindling on this altar, as if {@code player} had just laid the ashes. */
    public static void begin(ServerLevel level, BlockPos altar, @Nullable Player player) {
        if (level.getBlockEntity(altar) instanceof AltarOfFire_Block_Entity be) startIntro(level, altar, be, player);
    }

    private static void startIntro(ServerLevel level, BlockPos altar, AltarOfFire_Block_Entity be, @Nullable Player summoner) {
        Vec3 a = Vec3.atBottomCenterOf(altar);
        if (SceneManager.find(IgnisBeats.INTRO, a, 4) != null) return;
        if (summoner == null) summoner = level.getNearestPlayer(a.x, a.y, a.z, 64, false);
        // the scene faces whoever laid the ashes (seen from the altar)
        float yaw = 0;
        if (summoner != null) {
            Vec3 d = summoner.position().subtract(a);
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        IgnisBeats.Intro b = new IgnisBeats.Intro();
        final UUID summonerId = summoner == null ? null : summoner.getUUID();
        final float faceYaw = yaw;
        SceneManager.start(level, IgnisBeats.INTRO, a, yaw, b.end, (scene, t) -> {
            Ignis_Entity ignis = scene.subject() instanceof Ignis_Entity i ? i : null;
            if (t < b.ignite + 1) {
                // the altar's countdown, held so that its summon falls on our beat
                if (!(level.getBlockEntity(altar) instanceof AltarOfFire_Block_Entity alt) || !alt.getItem(0).is(ModItems.BURNING_ASHES.get())) {
                    if (ignis == null) scene.stop();           // the ashes taken back: no summon, no scene
                    return;
                }
                alt.summoningticks = Math.min(alt.summoningticks, holdAltar(b, t));
                return;
            }
            if (ignis == null) {
                if (t > b.ignite + 10) scene.stop();          // the altar did not summon him (peaceful?)
                return;
            }
            if (!ignis.isAlive()) {
                scene.stop();
                return;
            }
            // lowered from where the altar put him onto the altar, turned to his summoner
            double k = Mth.clamp((t - b.forged) / (double) (b.rise + 20 - b.forged), 0, 1);
            k = k * k * (3 - 2 * k);
            double y = Mth.lerp(k, altar.getY() + 3.0, altar.getY() + 1.0);
            ignis.setDeltaMovement(Vec3.ZERO);
            ignis.setPos(a.x, y, a.z);
            face(ignis, faceYaw);
            if (t == b.title && summonerId != null) {
                // a target: Cataclysm starts his theme under the title
                Player p = level.getPlayerByUUID(summonerId);
                if (p != null && !p.isCreative() && !p.isSpectator()) ignis.setTarget(p);
            }
        }, () -> {
            for (Ignis_Entity i : TRACKED) if (i.level() == level && i.position().distanceToSqr(a) < 12 * 12) release(i);
        });
    }

    /** The altar's countdown at scene tick t: never past what makes it summon at {@code ignite} (and never back to its first tick). */
    public static int holdAltar(IgnisBeats.Intro b, int t) {
        return Math.max(2, 123 - b.ignite + t);
    }

    // ------------------------------------------------------------------ tracking him

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof Ignis_Entity ignis) || !(event.getLevel() instanceof ServerLevel level)) return;
        TRACKED.add(ignis);
        if (event.loadedFromDisk()) {
            // a scene that never ended (server stopped, chunk unloaded): let him go
            if (ignis.getPersistentData().contains(HELD)) release(ignis);
            return;
        }
        ActiveScene intro = SceneManager.find(IgnisBeats.INTRO, ignis.position(), 6);
        if (intro != null && intro.subjectId() < 0) {
            intro.setSubject(ignis);
            hold(ignis);
            ignis.setNoGravity(true);
            GroidCinematics.LOG.info("[cine] Ignis summoned into the Rekindling");
        } else if (intro == null && ignis.isAlive() && CineConfig.on(CineConfig.IGNIS) && !ignis.getTags().contains("groidcine_nointro")) {
            // joined the world any other way (the boss respawner block, a spawn egg, /summon, Entity Respawner): the Rekindling without the altar
            bareIntro(level, ignis);
        }
    }

    /** The Rekindling for an Ignis with no altar: he is held out of sight where he stands, and the pillar of fire forges him there. */
    private static void bareIntro(ServerLevel level, Ignis_Entity ignis) {
        Vec3 a = ignis.position();
        Player summoner = level.getNearestPlayer(a.x, a.y, a.z, 64, false);
        float yaw = 0;
        if (summoner != null) {
            Vec3 d = summoner.position().subtract(a);
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        IgnisBeats.Intro b = new IgnisBeats.Intro();
        final float faceYaw = yaw;
        final UUID summonerId = summoner == null ? null : summoner.getUUID();
        hold(ignis);
        ignis.setNoGravity(true);
        ignis.setInvisible(true);
        ActiveScene scene = SceneManager.start(level, IgnisBeats.INTRO, a, yaw, b.end, (s, t) -> {
            if (!ignis.isAlive() || ignis.isRemoved()) {
                s.stop();
                return;
            }
            ignis.setDeltaMovement(Vec3.ZERO);
            if (t <= b.ignite) {
                // out of sight: as high over the arena as the world goes (his model draws through invisibility)
                ignis.setPos(a.x, level.getMaxBuildHeight() - 6, a.z);
                return;
            }
            ignis.setInvisible(false);
            double k = Mth.clamp((t - b.forged) / (double) (b.rise + 20 - b.forged), 0, 1);
            k = k * k * (3 - 2 * k);
            ignis.setPos(a.x, Mth.lerp(k, a.y + 2.0, a.y), a.z);
            face(ignis, faceYaw);
            if (t == b.title && summonerId != null) {
                Player p = level.getPlayerByUUID(summonerId);
                if (p != null && !p.isCreative() && !p.isSpectator()) ignis.setTarget(p);
            }
        }, () -> release(ignis));
        if (scene != null) scene.setSubject(ignis);
        GroidCinematics.LOG.info("[cine] Ignis joined the world at {}: the Rekindling without an altar", ignis.blockPosition().toShortString());
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (!PENDING.isEmpty()) checkPending(level);
        if (TRACKED.isEmpty() || !CineConfig.on(CineConfig.IGNIS)) return;
        for (Ignis_Entity ignis : new ArrayList<>(TRACKED)) {
            if (ignis.level() != level) continue;
            if (ignis.isRemoved()) {
                TRACKED.remove(ignis);
                continue;
            }
            if (inScene(ignis)) continue;
            if (ignis.isDeadOrDying()) {
                if (ignis.deathTime <= 3 && com.groid.cinematics.boss.BossFights.fell(ignis) && !done(ignis, "death")) startDeath(level, ignis);
                continue;
            }
            if (ignis.getAnimation() == Ignis_Entity.PHASE_2 && ignis.getAnimationTick() <= 3 && !done(ignis, "soul")) {
                startPhase(level, ignis, IgnisBeats.SOULFIRE, "soul");
            } else if (ignis.getAnimation() == Ignis_Entity.PHASE_3 && ignis.getAnimationTick() <= 3 && !done(ignis, "berserk")) {
                startPhase(level, ignis, IgnisBeats.BERSERK, "berserk");
            }
        }
    }

    private static void checkPending(ServerLevel level) {
        for (Pending p : new ArrayList<>(PENDING)) {
            if (p.level != level) continue;
            if (level.getGameTime() - p.at > 4) {
                PENDING.remove(p);
                continue;
            }
            if (level.getBlockEntity(p.pos) instanceof AltarOfFire_Block_Entity be && be.getItem(0).is(ModItems.BURNING_ASHES.get())) {
                PENDING.remove(p);
                startIntro(level, p.pos, be, level.getPlayerByUUID(p.player));
            }
        }
    }

    private static boolean inScene(Ignis_Entity ignis) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == ignis.getId() && s.level == ignis.level()) return true;
        return false;
    }

    private static boolean done(Ignis_Entity ignis, String what) {
        return ignis.getPersistentData().getCompound(DONE).getBoolean(what);
    }

    private static void markDone(Ignis_Entity ignis, String what) {
        CompoundTag d = ignis.getPersistentData().getCompound(DONE);
        d.putBoolean(what, true);
        ignis.getPersistentData().put(DONE, d);
    }

    // ------------------------------------------------------------------ Soulfire, No Quarter

    private static void startPhase(ServerLevel level, Ignis_Entity ignis, String key, String what) {
        markDone(ignis, what);
        boolean soul = key.equals(IgnisBeats.SOULFIRE);
        IgnisBeats.Soulfire sb = soul ? new IgnisBeats.Soulfire() : null;
        IgnisBeats.Berserk bb = soul ? null : new IgnisBeats.Berserk();
        int release = soul ? sb.release : bb.release;
        int end = soul ? sb.end : bb.end;
        hold(ignis);
        Player near = level.getNearestPlayer(ignis, 64);
        float yaw = ignis.getYRot();
        if (near != null) {
            Vec3 d = near.position().subtract(ignis.position());
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        ActiveScene scene = SceneManager.start(level, key, ignis.position(), yaw, end, (s, t) -> {
            if (!ignis.isAlive()) {
                s.stop();
                return;
            }
            ignis.setDeltaMovement(Vec3.ZERO);
            var anim = soul ? Ignis_Entity.PHASE_2 : Ignis_Entity.PHASE_3;
            if (t < release && ignis.getAnimation() == anim) ignis.setAnimationTick(soul ? sb.animTick(t) : bb.animTick(t));
        }, () -> release(ignis));
        scene.setSubject(ignis);
    }

    // ------------------------------------------------------------------ the Extinguished Fire

    private static void startDeath(ServerLevel level, Ignis_Entity ignis) {
        markDone(ignis, "death");
        IgnisBeats.Death b = new IgnisBeats.Death();
        Player near = level.getNearestPlayer(ignis, 64);
        float yaw = ignis.getYRot();
        if (near != null) {
            Vec3 d = near.position().subtract(ignis.position());
            if (d.horizontalDistanceSqr() > 1e-4) yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F;
        }
        ActiveScene scene = SceneManager.start(level, IgnisBeats.DEATH, ignis.position(), yaw, b.end, (s, t) -> {
            if (ignis.isRemoved()) return;
            if (t < b.release) {
                // he lies there through the scene: his death clock and his collapse held
                ignis.deathTime = Math.min(ignis.deathTime, IgnisBeats.Death.REMOVED_AT - IgnisBeats.Death.FADE - 1);
                if (ignis.getAnimation() == Ignis_Entity.IGNIS_DEATH) ignis.setAnimationTick(b.animTick(t));
            }
        }, null);
        scene.setSubject(ignis);
    }

    // ------------------------------------------------------------------ holding him

    private static void face(Entity e, float yaw) {
        e.setYRot(yaw);
        e.yRotO = yaw;
        e.setYHeadRot(yaw);
        e.setYBodyRot(yaw);
        if (e instanceof net.minecraft.world.entity.LivingEntity l) {
            l.yBodyRotO = yaw;
            l.yHeadRotO = yaw;
        }
    }

    /** No AI and no harm until {@link #release}; what he was before is written on him. */
    private static void hold(Ignis_Entity ignis) {
        CompoundTag tag = ignis.getPersistentData();
        if (!tag.contains(HELD)) {
            CompoundTag was = new CompoundTag();
            was.putBoolean("NoAI", ignis.isNoAi());
            was.putBoolean("Invulnerable", ignis.isInvulnerable());
            was.putBoolean("NoGravity", ignis.isNoGravity());
            was.putBoolean("Invisible", ignis.isInvisible());
            tag.put(HELD, was);
        }
        ignis.setNoAi(true);
        ignis.setInvulnerable(true);
        ignis.setTarget(null);
    }

    private static void release(Ignis_Entity ignis) {
        CompoundTag tag = ignis.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        ignis.setNoAi(was.getBoolean("NoAI"));
        ignis.setInvulnerable(was.getBoolean("Invulnerable"));
        ignis.setNoGravity(was.getBoolean("NoGravity"));
        ignis.setInvisible(was.getBoolean("Invisible"));
        tag.remove(HELD);
        if (ignis.getTarget() == null && ignis.level() instanceof ServerLevel level) {
            Player p = level.getNearestPlayer(ignis, 40);
            if (p instanceof ServerPlayer sp && !sp.isCreative() && !sp.isSpectator()) ignis.setTarget(sp);
        }
    }
}
