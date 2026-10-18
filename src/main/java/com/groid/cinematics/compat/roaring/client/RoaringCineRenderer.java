package com.groid.cinematics.compat.roaring.client;

import com.groid.cinematics.compat.roaring.kaizo.client.KaizoClient;
import com.groid.cinematics.compat.roaring.kaizo.client.KaizoLayers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mcreator.roaring.client.renderer.RoaringKnightRenderer;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

import software.bernie.geckolib.cache.object.BakedGeoModel;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.Map;

/**
 * The mod's Knight renderer, drawing nothing for a Knight the Unsealing is holding (the scene's copy of it is what is on screen). The
 * mod's own renderer draws its afterimage trail before anything GeckoLib can be asked to skip, so only not drawing it at all will do.
 */
public final class RoaringCineRenderer extends RoaringKnightRenderer {
    /** Marks the scene's client-only copy: its renderer-made trail is swapped for an empty one that stays empty. */
    public static final String ACTOR_TAG = "groidcine_actor";
    private static Field trails;
    private static boolean trailsFailed;
    private final java.util.Set<Integer> quieted = new java.util.HashSet<>();

    public RoaringCineRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        KaizoLayers.install(this);
    }

    @Override
    public void preRender(PoseStack pose, RoaringKnightEntity entity, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer, boolean isReRender,
                          float partialTick, int light, int overlay, float red, float green, float blue, float alpha) {
        super.preRender(pose, entity, model, buffers, buffer, isReRender, partialTick, light, overlay, red, green, blue, alpha);
        KaizoLayers.pose(entity, model, partialTick);
    }

    /** In the second phase the Rapid Cut shows its two doubles (KaizoLayers) and not the Knight itself. */
    @Override
    public void actuallyRender(PoseStack pose, RoaringKnightEntity entity, BakedGeoModel model, RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
                               boolean isReRender, float partialTick, int light, int overlay, float red, float green, float blue, float alpha) {
        if (isReRender || !KaizoLayers.hidesKnight(entity)) {
            super.actuallyRender(pose, entity, model, type, buffers, buffer, isReRender, partialTick, light, overlay, red, green, blue, alpha);
        }
    }

    @Override
    public void render(RoaringKnightEntity entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (System.getProperty("groidcine.debug") != null && entity.tickCount % 10 == 0) {
            com.groid.cinematics.GroidCinematics.LOG.info("[cine] roaring renderer: knight {} held={} at {}", entity.getId(), RoaringClientEvents.held(entity), entity.position());
        }
        if (RoaringClientEvents.held(entity)) return;
        if (entity.getTags().contains(ACTOR_TAG) || KaizoClient.isPhaseTwo(entity)) silenceTrail(entity);
        super.render(entity, yaw, partial, pose, buffers, light);
    }

    /**
     * The mod's renderer keeps a trail of ghosts for anything alive and draws them (once per frame it is drawn, where it expects once a
     * tick, and offset in world axes): in the scene's tilted frame they land anywhere. The copy gets a trail that takes nothing.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void silenceTrail(RoaringKnightEntity e) {
        if (trailsFailed || !quieted.add(e.getId())) return;
        try {
            if (trails == null) {
                trails = RoaringKnightRenderer.class.getDeclaredField("trails");
                trails.setAccessible(true);
            }
            ((Map) trails.get(this)).put(e.getId(), new ArrayDeque() {
                @Override
                public void addLast(Object o) {}
            });
        } catch (Throwable ex) {
            trailsFailed = true;
            com.groid.cinematics.GroidCinematics.LOG.warn("[cine] cannot silence the Roaring Knight's trail", ex);
        }
    }
}
