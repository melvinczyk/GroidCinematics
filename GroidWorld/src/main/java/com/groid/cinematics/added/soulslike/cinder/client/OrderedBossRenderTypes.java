package com.groid.cinematics.added.soulslike.cinder.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.resources.ResourceLocation;

final class OrderedBossRenderTypes extends RenderType {
   private static final Function<ResourceLocation, RenderType> TRANSLUCENT_CULL = Util.memoize((texture) -> create("entity_translucent_cull", DefaultVertexFormat.NEW_ENTITY, Mode.QUADS, 1536, true, false, CompositeState.builder().setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER).setTextureState(new RenderStateShard.TextureStateShard(texture, false, false)).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).createCompositeState(true)));
   private static final Function<ResourceLocation, RenderType> EMISSIVE_CULL = Util.memoize((texture) -> create("entity_translucent_emissive_cull", DefaultVertexFormat.NEW_ENTITY, Mode.QUADS, 1536, true, false, CompositeState.builder().setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER).setTextureState(new RenderStateShard.TextureStateShard(texture, false, false)).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(CULL).setWriteMaskState(COLOR_WRITE).setOverlayState(OVERLAY).createCompositeState(true)));
   private static final Function<ResourceLocation, RenderType> EMISSIVE_CULL_DEPTH = Util.memoize((texture) -> create("entity_translucent_emissive_cull_depth", DefaultVertexFormat.NEW_ENTITY, Mode.QUADS, 1536, true, false, CompositeState.builder().setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_EMISSIVE_SHADER).setTextureState(new RenderStateShard.TextureStateShard(texture, false, false)).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(CULL).setWriteMaskState(COLOR_DEPTH_WRITE).setOverlayState(OVERLAY).createCompositeState(true)));

   private OrderedBossRenderTypes() {
      super("unused", DefaultVertexFormat.NEW_ENTITY, Mode.QUADS, 1536, true, false, () -> {
      }, () -> {
      });
   }

   static RenderType translucentCull(ResourceLocation texture) {
      return (RenderType)TRANSLUCENT_CULL.apply(texture);
   }

   static RenderType emissiveCull(ResourceLocation texture) {
      return (RenderType)EMISSIVE_CULL.apply(texture);
   }

   static RenderType emissiveCullDepth(ResourceLocation texture) {
      return (RenderType)EMISSIVE_CULL_DEPTH.apply(texture);
   }
}
