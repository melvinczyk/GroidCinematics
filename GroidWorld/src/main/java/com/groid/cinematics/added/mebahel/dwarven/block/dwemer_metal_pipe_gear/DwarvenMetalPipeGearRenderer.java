package com.groid.cinematics.added.mebahel.dwarven.block.dwemer_metal_pipe_gear;

import com.groid.cinematics.added.mebahel.dwarven.block.entity.custom.DwemerMetalPipeGearBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

@OnlyIn(Dist.CLIENT)
public class DwarvenMetalPipeGearRenderer extends GeoBlockRenderer<DwemerMetalPipeGearBlockEntity> {
   public DwarvenMetalPipeGearRenderer(BlockEntityRendererProvider.Context context) {
      super(new DwarvenMetalPipeGearModel());
   }

   public RenderType getRenderType(DwemerMetalPipeGearBlockEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
      return super.getRenderType(animatable, texture, bufferSource, partialTick);
   }
}
