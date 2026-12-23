package com.groid.cine.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Actors: client-only copies of any entity ({@link Ghost#actor}) drawn solid, in their own skins and lit by the world, the way the entity
 * itself is drawn. Nothing joins the world, so an actor is posed entirely from the scene's clock: where it stands, its walk, its swing and
 * its animation clock ({@link #clock}). Drive that clock with a {@link com.groid.cine.perform.Warp} and the actor moves in slow motion.
 * While an actor is drawn, {@link #drawing()} is true (a scene that hides the world's mobs lets the actors through).
 */
public final class Actor {
    private static int drawing;
    private static final java.util.Set<net.minecraft.world.entity.EntityType<?>> FAILED = new java.util.HashSet<>();

    private Actor() {}

    public static boolean drawing() {
        return drawing > 0;
    }

    /** The world's light where {@code at} is (block and sky), packed. */
    public static int light(Vec3 at) {
        var level = Minecraft.getInstance().level;
        if (level == null) return 0xF000F0;
        return LevelRenderer.getLightColor(level, BlockPos.containing(at.x, at.y + 0.5, at.z));
    }

    /** Packed light of at least {@code block} (0..15) block light over the world's own: a fire, a torch, the scene's key light. */
    public static int lit(Vec3 at, int block) {
        int l = light(at);
        return net.minecraft.client.renderer.LightTexture.pack(Math.max(block, net.minecraft.client.renderer.LightTexture.block(l)),
                net.minecraft.client.renderer.LightTexture.sky(l));
    }

    /**
     * Draws {@code e} at {@code at} facing {@code yaw}, {@code scale} times its size, at actor time {@code time} (ticks: its tickCount and
     * the fraction between, which every model animates from), lit {@code light} (packed; {@link #light} for the world's). {@code tilt}:
     * degrees pitched over about the feet, across the way it faces (positive falls backwards). {@code setup} poses it first.
     */
    public static void draw(Entity e, Vec3 at, float yaw, float scale, float time, int light, float tilt, PoseStack pose,
                            MultiBufferSource.BufferSource buffers, Vec3 cam, @Nullable Consumer<Entity> setup) {
        float frac = time - (float) Math.floor(time);
        place(e, at, yaw);
        e.tickCount = (int) Math.floor(time);
        if (setup != null) setup.accept(e);
        pose.pushPose();
        pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
        if (tilt != 0F) {
            double ry = Math.toRadians(yaw);
            pose.mulPose(new org.joml.Quaternionf().fromAxisAngleDeg((float) Math.cos(ry), 0F, (float) Math.sin(ry), tilt));
        }
        if (scale != 1F) pose.scale(scale, scale, scale);
        drawing++;
        try {
            var r = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e);
            r.render(e, yaw, frac, pose, buffers, light);
        } catch (Throwable ex) {
            // a renderer that cannot draw a body outside the world: no actor (said once: a missing one is hard to find otherwise)
            if (FAILED.add(e.getType())) com.groid.cine.CinematicEngine.LOG.warn("[cine] the actor {} could not be drawn", e.getType(), ex);
        } finally {
            drawing--;
            pose.popPose();
        }
    }

    /** Puts {@code e} at {@code at} facing {@code yaw}, with nothing left over to interpolate from. */
    public static void place(Entity e, Vec3 at, float yaw) {
        e.setPos(at.x, at.y, at.z);
        e.xo = at.x;
        e.yo = at.y;
        e.zo = at.z;
        e.xOld = at.x;
        e.yOld = at.y;
        e.zOld = at.z;
        e.setYRot(yaw);
        e.yRotO = yaw;
        e.setXRot(0);
        e.xRotO = 0;
        if (e instanceof LivingEntity l) {
            l.yBodyRot = yaw;
            l.yBodyRotO = yaw;
            l.yHeadRot = yaw;
            l.yHeadRotO = yaw;
        }
    }

    /** The head turned {@code yaw} degrees from the body and pitched {@code pitch} (down positive). */
    public static void look(Entity e, float yaw, float pitch) {
        if (e instanceof LivingEntity l) {
            l.yHeadRot = l.yBodyRot + yaw;
            l.yHeadRotO = l.yHeadRot;
        }
        e.setXRot(pitch);
        e.xRotO = pitch;
    }

    /**
     * The legs: {@code distance} walked so far (in the limb clock's units: about 1 a block at a walk) at stride {@code amp} (0 standing, 1 a full
     * walk, more a run), sampled at {@code frac} between ticks (what {@link #draw} hands the renderer).
     */
    public static void walk(Entity e, float distance, float amp, float frac) {
        if (!(e instanceof LivingEntity l)) return;
        var w = l.walkAnimation;
        // position(frac) = position - speed * (1 - frac): put it so that reads back exactly `distance`, the speed (old and new) steady at `amp`.
        // update(0, 0) moves the position on by the speed and copies the speed into the old speed, changing nothing else
        float target = distance + amp * (1F - frac);
        w.setSpeed(target - w.position() - amp);
        w.update(0F, 0F);
        w.setSpeed(amp);
        w.update(0F, 0F);
    }

    /** The arm swing: {@code k} 0..1 through one swing, or below 0 for none. */
    public static void swing(Entity e, float k) {
        if (!(e instanceof LivingEntity l)) return;
        float a = k < 0 ? 0 : Mth.clamp(k, 0F, 1F);
        l.attackAnim = a;
        l.oAttackAnim = a;
        l.swinging = k >= 0 && k < 1;
        l.swingTime = (int) (a * 6);
    }

    /** The hurt flash and recoil the renderer draws, {@code ticks} after a blow (0: none). */
    public static void hurt(Entity e, int ticks) {
        if (!(e instanceof LivingEntity l)) return;
        l.hurtTime = Math.max(0, ticks);
        l.hurtDuration = 10;
    }
}
