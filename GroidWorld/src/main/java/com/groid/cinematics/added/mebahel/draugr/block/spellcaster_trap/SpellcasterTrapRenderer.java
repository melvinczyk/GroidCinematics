package com.groid.cinematics.added.mebahel.draugr.block.spellcaster_trap;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.base.AbstractSpellCasterTrapBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

@OnlyIn(Dist.CLIENT)
public class SpellcasterTrapRenderer extends GeoBlockRenderer<AbstractSpellCasterTrapBlockEntity> {
   public SpellcasterTrapRenderer(BlockEntityRendererProvider.Context context) {
      super(new SpellcasterTrapModel());
      this.addRenderLayer(new SpellCasterTrapGemLayer(this));
   }
}
