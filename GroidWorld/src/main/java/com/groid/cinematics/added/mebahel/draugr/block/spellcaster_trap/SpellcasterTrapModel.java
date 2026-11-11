package com.groid.cinematics.added.mebahel.draugr.block.spellcaster_trap;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.base.AbstractSpellCasterTrapBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class SpellcasterTrapModel extends GeoModel<AbstractSpellCasterTrapBlockEntity> {
   private static final float RAD = ((float)Math.PI / 180F);
   private static final float SMOOTH_PITCH = 0.18F;
   private static final ResourceLocation NORMAL_TEXTURE = new ResourceLocation("mebahelcreaturesdraugr", "textures/block/spellcaster_trap.png");
   private static final ResourceLocation BROKEN_TEXTURE = new ResourceLocation("mebahelcreaturesdraugr", "textures/block/spellcaster_trap_broken.png");

   public ResourceLocation getModelResource(AbstractSpellCasterTrapBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/spellcaster_trap.geo.json");
   }

   public ResourceLocation getTextureResource(AbstractSpellCasterTrapBlockEntity animatable) {
      if (animatable.isPlayerOwned()) {
         return BROKEN_TEXTURE;
      } else {
         return animatable.isBroken() ? BROKEN_TEXTURE : NORMAL_TEXTURE;
      }
   }

   public ResourceLocation getAnimationResource(AbstractSpellCasterTrapBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/spellcaster_trap.animation.json");
   }

   public void setCustomAnimations(AbstractSpellCasterTrapBlockEntity animatable, long instanceId, AnimationState<AbstractSpellCasterTrapBlockEntity> animationState) {
      super.setCustomAnimations(animatable, instanceId, animationState);
      CoreGeoBone head = (CoreGeoBone)this.getBone("head").orElse((Object)null);
      if (head == null) {
         head = (CoreGeoBone)this.getBone("Head").orElse((Object)null);
      }

      if (head != null) {
         if (animatable.isPlayerOwned()) {
            head.setRotY(0.0F);
            head.setRotX(0.0F);
         } else {
            float targetYawRad = animatable.getCrystalYawDegrees() * ((float)Math.PI / 180F);
            float targetPitchRad = animatable.getCrystalPitchDegrees() * ((float)Math.PI / 180F);
            float currentPitch = head.getRotX();
            head.setRotY(targetYawRad);
            head.setRotX(this.lerp(currentPitch, targetPitchRad, 0.18F));
         }
      }

      CoreGeoBone gemSocket = (CoreGeoBone)this.getBone("gem_socket").orElse((Object)null);
      if (gemSocket != null) {
         boolean showGem = animatable.isPlayerOwned() && !animatable.isBroken() && animatable.hasGemInserted();
         gemSocket.setHidden(!showGem);
      }

   }

   private float lerp(float current, float target, float factor) {
      return current + (target - current) * factor;
   }
}
