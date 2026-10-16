package com.groid.cinematics.compat.roaring;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.mcreator.roaring.entity.RoaringKnightIntroEntity;
import net.mcreator.roaring.init.RoaringModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * The Roaring Knight's scene, on the server: <b>the Unsealing</b>, every time a fight begins. The Knight comes into the world three
 * ways and all three play it:
 * <ul>
 * <li>the Dark World's own sequence (a player steps through a Dark Fountain, the mod smokes the floor for five seconds and makes
 *     its <i>intro</i> entity, which would play its spawn animation and then make the Knight; the sequence runs again each Overworld
 *     day after a kill): the intro is replaced at once by a held Knight and the scene plays the whole thing itself;</li>
 * <li>a Knight that simply joins the world (spawn egg, command, a respawner's bare re-form): held where it stands, same scene.</li>
 * </ul>
 * The Knight is held (no AI, unhurt, invisible, no target: its attack manager needs one) while a client-only copy of it performs, and
 * let go at the end of the scene, where the copy stood.
 */
public final class RoaringDirector {
    private static final String HELD = "GroidCineHeld";
    /** Dev: no scenes (to look at the Knight's own animations). */
    public static boolean quiet;
    /** True while we make a Knight ourselves (its join is ours, not a new fight to film). */
    private static boolean making;

    private RoaringDirector() {}

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (event.getEntity() instanceof RoaringKnightEntity k) {
            if (event.loadedFromDisk()) {
                // a scene that never ended (server stopped, chunk unloaded): let it go
                if (k.getPersistentData().contains(HELD)) release(k);
                return;
            }
            if (making || quiet || !CineConfig.on(CineConfig.ROARING) || !k.isAlive()) return;
            // the world is not ready for scenes during the join itself
            level.getServer().execute(() -> unseal(k));
        } else if (event.getEntity() instanceof RoaringKnightIntroEntity intro && !event.loadedFromDisk()) {
            if (quiet || !CineConfig.on(CineConfig.ROARING) || level.getNearestPlayer(intro, 64) == null) return;
            // the Dark World telling us a fight has begun: its intro never joins (its client copy would stand there), a held Knight
            // is made in its place and the scene is ours from its first tick
            Vec3 at = intro.position();
            event.setCanceled(true);
            level.getServer().execute(() -> fromIntro(level, at));
        }
    }

    private static void fromIntro(ServerLevel level, Vec3 at) {
        making = true;
        RoaringKnightEntity k;
        try {
            k = RoaringModEntities.ROARING_KNIGHT.get().spawn(level, ItemStack.EMPTY, null, BlockPos.containing(at), MobSpawnType.EVENT, false, false);
        } finally {
            making = false;
        }
        if (k == null) return;
        k.moveTo(at.x, at.y, at.z, 0, 0);
        unseal(k);
    }

    /** Dev: the mod's own intro entity where the Dark World would make it. */
    public static boolean summonIntro(ServerLevel level, Vec3 at, float yaw) {
        var intro = RoaringModEntities.ROARING_KNIGHT_INTRO.get().create(level);
        if (intro == null) return false;
        intro.moveTo(at.x, at.y, at.z, yaw, 0);
        return level.addFreshEntity(intro);
    }

    private static boolean inScene(RoaringKnightEntity k) {
        for (ActiveScene s : SceneManager.active()) if (s.subjectId() == k.getId() && s.level == k.level()) return true;
        return false;
    }

    /** Play the Unsealing on this Knight. False when it could not start. */
    public static boolean unseal(RoaringKnightEntity k) {
        if (!(k.level() instanceof ServerLevel level) || !k.isAlive() || k.getPersistentData().contains(HELD) || inScene(k)) return false;
        Player near = level.getNearestPlayer(k, 64);
        if (near == null) return false;
        RoaringBeats.Unseal b = new RoaringBeats.Unseal();
        Vec3 base = k.position();
        clearOf(level, base, k);
        near = level.getNearestPlayer(k, 64);
        Vec3 d = near.position().subtract(base);
        float yaw = d.horizontalDistanceSqr() > 1e-4 ? (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90F : k.getYRot();
        hold(k);
        ActiveScene scene = SceneManager.start(level, RoaringBeats.UNSEAL, base, yaw, b.end, (s, t) -> {
            if (!k.isAlive()) {
                s.stop();
                return;
            }
            if (t < b.release) {
                // held where it stood, turned to whoever came (the scene's front), unseen: the scene's copy of it is what they watch
                k.setPos(base);
                k.setDeltaMovement(Vec3.ZERO);
                k.setTarget(null);
                k.setInvisible(true);
                k.setYRot(yaw);
                k.yBodyRot = yaw;
                k.yHeadRot = yaw;
                k.yRotO = yaw;
                k.yBodyRotO = yaw;
                k.yHeadRotO = yaw;
            } else if (k.getPersistentData().contains(HELD)) {
                release(k);
            }
        }, () -> release(k));
        scene.setSubject(k);
        GroidCinematics.LOG.info("[cine] roaring unsealing at {}", k.blockPosition());
        return true;
    }

    /**
     * Anyone stood on the spot it will rise from (the Dark World makes it where the player arrived) is set down ten blocks off, facing
     * it, under the first black of the scene: they should watch it, not stand in it.
     */
    private static void clearOf(ServerLevel level, Vec3 base, RoaringKnightEntity k) {
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.position().subtract(base).horizontalDistanceSqr() > 36) continue;
            Vec3 out = new Vec3(p.getX() - base.x, 0, p.getZ() - base.z);
            if (out.lengthSqr() < 0.25) out = Vec3.directionFromRotation(0, p.getYRot()).scale(-1).multiply(1, 0, 1);
            if (out.lengthSqr() < 1e-4) out = new Vec3(0, 0, 1);
            out = out.normalize();
            for (double dist : new double[]{10, 8, 6}) {
                Vec3 to = base.add(out.scale(dist));
                BlockPos at = BlockPos.containing(to.x, p.getY(), to.z);
                for (int dy = 0; dy >= -3; dy--) {
                    BlockPos f = at.offset(0, dy, 0);
                    if (level.getBlockState(f).isAir() && level.getBlockState(f.above()).isAir() && !level.getBlockState(f.below()).isAir()) {
                        float yaw = (float) (Mth.atan2(-out.z, -out.x) * Mth.RAD_TO_DEG) - 90F;
                        p.teleportTo(level, to.x, f.getY(), to.z, yaw, 6F);
                        dist = 0;
                        break;
                    }
                }
                if (dist == 0) break;
            }
        }
    }

    private static void hold(RoaringKnightEntity k) {
        CompoundTag was = new CompoundTag();
        was.putBoolean("NoAI", k.isNoAi());
        was.putBoolean("Invulnerable", k.isInvulnerable());
        was.putBoolean("Invisible", k.isInvisible());
        k.getPersistentData().put(HELD, was);
        k.setNoAi(true);
        k.setInvulnerable(true);
        k.setInvisible(true);
        k.setTarget(null);
    }

    private static void release(RoaringKnightEntity k) {
        CompoundTag tag = k.getPersistentData();
        if (!tag.contains(HELD)) return;
        CompoundTag was = tag.getCompound(HELD);
        k.setNoAi(was.getBoolean("NoAI"));
        k.setInvulnerable(was.getBoolean("Invulnerable"));
        k.setInvisible(was.getBoolean("Invisible"));
        tag.remove(HELD);
        k.setAnimation("empty");
        if (k.getTarget() == null && k.level() instanceof ServerLevel level) {
            Player p = level.getNearestPlayer(k, 40);
            if (p != null && !p.isCreative() && !p.isSpectator()) k.setTarget(p);
        }
    }

}
