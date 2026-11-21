package com.groid.cinematics.added.specialmobs.client.misc;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderStateShard.LightmapStateShard;
import net.minecraft.client.renderer.RenderStateShard.OverlayStateShard;
import net.minecraft.client.renderer.RenderStateShard.ShaderStateShard;
import net.minecraft.client.renderer.RenderStateShard.TransparencyStateShard;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.resources.ResourceLocation;

/** GROID: a RenderType subclass (never built) so the protected render state shards can be named without the original's access transformer. */
public class SMRenderTypes extends RenderType {
   private SMRenderTypes() {
      super("specialmobs_unused", DefaultVertexFormat.NEW_ENTITY, Mode.QUADS, 256, false, false, () -> {}, () -> {});
   }

   public static RenderType entityCutoutNoCullBlend(ResourceLocation resourceLocation) {
      RenderType.CompositeState state = CompositeState.builder().setTextureState(new RenderStateShard.TextureStateShard(resourceLocation, false, false)).setTransparencyState(CRUMBLING_TRANSPARENCY).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).setShaderState(RENDERTYPE_ENTITY_ALPHA_SHADER).createCompositeState(true);
      return RenderType.create("specialmobs_entity_cutout_no_cull_blend", DefaultVertexFormat.NEW_ENTITY, Mode.QUADS, 256, true, false, state);
   }
}
