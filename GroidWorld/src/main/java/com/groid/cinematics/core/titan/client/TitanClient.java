package com.groid.cinematics.core.titan.client;

import com.groid.cinematics.core.titan.Titans;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * A titan's legs drawn as hitboxes of their own with the game's hitboxes (F3+B), and its fall to its knees: the server says when
 * it goes down and gets up ({@code TitanDown}); the renderers lower and pitch it forward by {@link #downed}.
 */
public final class TitanClient {
    /** Entity id: game time it went down, game time it rose ({@code Long.MAX_VALUE} while down). */
    private static final Map<Integer, long[]> DOWN = new HashMap<>();

    private TitanClient() {}

    public static void down(int entity, int ticks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        long now = mc.level.getGameTime();
        if (ticks > 0) {
            DOWN.put(entity, new long[] {now, Long.MAX_VALUE});
        } else {
            long[] d = DOWN.get(entity);
            if (d != null) d[1] = now;
        }
    }

    /** 0 standing to 1 down on its knees, eased. */
    public static float downed(Entity e, float partial) {
        long[] d = DOWN.get(e.getId());
        if (d == null) return 0F;
        float now = e.level().getGameTime() + partial;
        float in = Mth.clamp((now - d[0]) / 12F, 0F, 1F);
        float out = d[1] == Long.MAX_VALUE ? 1F : 1F - Mth.clamp((now - d[1]) / 20F, 0F, 1F);
        if (out <= 0F) {
            DOWN.remove(e.getId());
            return 0F;
        }
        float k = Math.min(in, out);
        return k * k * (3 - 2 * k);
    }

    /** Fallen to its knees: lowered a third of its height and pitched forward about its feet. In world units, before the draw scale. */
    public static void pose(PoseStack pose, LivingEntity e, float partial) {
        float k = downed(e, partial);
        if (k <= 0F) return;
        float b = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot) * Mth.DEG_TO_RAD;
        pose.translate(0, -e.getBbHeight() * 0.3F * k, 0);
        pose.mulPose(new org.joml.Quaternionf().rotateAxis(22F * Mth.DEG_TO_RAD * k, Mth.cos(b), 0, Mth.sin(b)));
    }

    @SubscribeEvent
    public static void hitboxes(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !mc.getEntityRenderDispatcher().shouldRenderHitBoxes()) return;
        Vec3 cam = event.getCamera().getPosition();
        float partial = event.getPartialTick();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        PoseStack pose = event.getPoseStack();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity le) || e.distanceToSqr(cam) > 256 * 256) continue;
            Titans.Profile p = Titans.profile(e);
            if (p == null) continue;
            AABB[] legs = Titans.legs(le, Titans.scale(p), partial);
            for (int i = 0; i < legs.length; i++)
                LevelRenderer.renderLineBox(pose, buffers.getBuffer(RenderType.lines()), legs[i].move(-cam.x, -cam.y, -cam.z), 1F, i == 0 ? 0.55F : 0.35F, 0.1F, 1F);
        }
        buffers.endBatch(RenderType.lines());
    }
}
