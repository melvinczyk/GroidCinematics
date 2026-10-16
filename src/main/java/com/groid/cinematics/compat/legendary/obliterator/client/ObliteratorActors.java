package com.groid.cinematics.compat.legendary.obliterator.client;

import com.groid.cinematics.cinema.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.phys.Vec3;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.TheObliterator.TheObliteratorEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.SpaceStation.Flameborn.AnnihilationPursuer.AnnihilationPursuerEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.SpaceStation.WanderingEyeEntity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The End's own creatures standing in a scene, in their real skins: client-only copies of an Annihilation Pursuer, a Wandering Eye, an
 * Enderman, that never join the world (the vision's cast). Their animations are started by hand from the scene's clock.
 */
final class ObliteratorActors {
    private static final Map<Entity, String> MODE = new WeakHashMap<>();

    private ObliteratorActors() {}

    static void place(Entity e, Vec3 at, float yaw, float pitch) {
        e.setPos(at.x, at.y, at.z);
        e.xo = at.x;
        e.yo = at.y;
        e.zo = at.z;
        e.xOld = at.x;
        e.yOld = at.y;
        e.zOld = at.z;
        e.setYRot(yaw);
        e.yRotO = yaw;
        e.setXRot(pitch);
        e.xRotO = pitch;
        if (e instanceof LivingEntity l) {
            l.yBodyRot = yaw;
            l.yBodyRotO = yaw;
            l.yHeadRot = yaw;
            l.yHeadRotO = yaw;
        }
    }

    /** Draws {@code e} in its own skin at {@code at}, turned {@code yaw}, {@code scale} times its size, lit {@code light} (a packed light value). */
    static void draw(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, Entity e, Vec3 at, float yaw, float pitch, float scale, int light) {
        place(e, at, yaw, pitch);
        pose.pushPose();
        pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
        if (scale != 1F) pose.scale(scale, scale, scale);
        try {
            Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e).render(e, yaw, partial, pose, buffers, light);
        } catch (Throwable ignored) {
            // a creature that cannot be drawn outside the world: skipped
        }
        pose.popPose();
        buffers.endBatch();
    }

    static float yawToward(Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        return (float) Math.toDegrees(Math.atan2(-d.x, d.z));
    }

    /**
     * The Pursuer {@code key}, posed by the clock: {@code mode} "sleep", "awaken" or "idle", started {@code elapsed} ticks ago (changed only when
     * the mode changes, so the animation runs on); {@code time} the scene's clock, which drives the actor's own age (it is never ticked).
     */
    static AnnihilationPursuerEntity pursuer(String key, String mode, int elapsed, float time) {
        Entity e = Ghost.actor("legendary_monsters:annihilation_pursuer", key);
        if (!(e instanceof AnnihilationPursuerEntity p)) return null;
        p.tickCount = (int) time;
        if (!mode.equals(MODE.get(p))) {
            p.stopAllAnimationStates();
            AnimationState s = switch (mode) {
                case "sleep" -> p.sleepAnimationState;
                case "awaken" -> p.awakenAnimationState;
                case "idle2" -> p.idle2AnimationState;
                case "stomp" -> p.stompComboAnimationState;
                case "slam" -> p.teleportSlamAnimationState;
                default -> p.idleAnimationState;
            };
            s.start(p.tickCount - Math.max(0, elapsed));
            MODE.put(p, mode);
        }
        return p;
    }

    /** The Obliterator's own body, a client-only copy, in the animation {@code anim} ("spawn": a body built round the eye; "idle"; "roar_teleport") started {@code elapsed} ticks ago. */
    static TheObliteratorEntity body(String key, String anim, int elapsed, float time) {
        Entity e = Ghost.actor("legendary_monsters:the_obliterator", key);
        if (!(e instanceof TheObliteratorEntity m)) return null;
        m.tickCount = (int) time;
        if (!anim.equals(MODE.get(m))) {
            m.stopAllAnimationStates();
            (anim.equals("spawn") ? m.spawnAnimationState : m.getAnimationState(anim)).start(m.tickCount - Math.max(0, elapsed));
            MODE.put(m, anim);
        }
        return m;
    }

    /** A creature on the run: its legs going at {@code speed} (0..1), stepped once per scene tick. */
    static void stride(Entity e, float speed) {
        if (e instanceof LivingEntity l) l.walkAnimation.update(speed, 0.4F);
    }

    /** A Wandering Eye, floating (its idle running). */
    static WanderingEyeEntity eye(String key, float time) {
        Entity e = Ghost.actor("legendary_monsters:wandering_eye", key);
        if (!(e instanceof WanderingEyeEntity w)) return null;
        w.tickCount = (int) time;
        if (!"idle".equals(MODE.get(w))) {
            w.idleAnimationState.start(w.tickCount);
            MODE.put(w, "idle");
        }
        return w;
    }

    static void forget() {
        MODE.clear();
        Ghost.forget();
    }
}
