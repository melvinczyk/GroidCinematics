package com.groid.cinematics.added.beast;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Function;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * GROID (client): {@link HuntWounds} for a GeckoLib beast whose parts are {@link MultipartWounds} boxes (the Kraken): wounds drawn on the skin of the bones
 * each hurt or broken box covers. The box states come from the server ({@link MultipartWounds#tick} sends them as the Hunt's part states).
 */
public final class BoxWounds<T extends Mob & GeoEntity> extends GeoRenderLayer<T> {
    private final Function<T, ? extends WoundBoxes> boxes;
    private final int blood;

    public BoxWounds(GeoRenderer<T> renderer, Function<T, ? extends WoundBoxes> boxes, int blood) {
        super(renderer);
        this.boxes = boxes;
        this.blood = blood;
    }

    @Override
    public void render(PoseStack pose, T e, BakedGeoModel model, RenderType renderType, MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        Hunt.State s = Hunt.peek(e);
        WoundBoxes w = this.boxes.apply(e);
        if (s == null || w == null || s.parts.length != w.size()) return;
        boolean any = false;
        for (byte b : s.parts) any |= b > 0;
        if (!any) return;
        ResourceLocation tex = HuntWounds.make(this.getTextureResource(e), s.parts, this.blood, (i, tw, th) -> HuntWounds.rects(model, w.bones(i), tw, th));
        if (tex == null) return;
        RenderType rt = RenderType.entityTranslucent(tex);
        this.getRenderer().reRender(model, pose, buffers, e, rt, buffers.getBuffer(rt), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
    }
}
