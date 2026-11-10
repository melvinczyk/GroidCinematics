package com.groid.cinematics.added.soulslike.cinder.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.soulslike.cinder.lo.LoClips;
import com.groid.cinematics.added.soulslike.cinder.lo.LothricEntity;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public final class LothricRenderer extends EntityRenderer<LothricEntity> {
   private static final int FULL_BRIGHT = 15728880;
   private static final double BLEND_TICKS = 3.0D;
   private static final Map<LothricEntity, LothricRenderer.BlendState> BLENDS = new WeakHashMap();

   private static int loopLength(String clip) {
      int[] info = (int[])LoClips.CLIPS.get(clip);
      return info != null && info[1] == 1 ? info[0] : 0;
   }

   public LothricRenderer(EntityRendererProvider.Context context) {
      super(context);
      this.shadowRadius = 1.2F;
   }

   public ResourceLocation getTextureLocation(LothricEntity entity) {
      return new ResourceLocation("minecraft", "textures/item/light_gray_dye.png");
   }

   public boolean shouldRender(LothricEntity e, Frustum frustum, double x, double y, double z) {
      return e.shouldRender(x, y, z) && frustum.isVisible(e.getBoundingBoxForCulling().inflate(8.0D));
   }

   public void render(LothricEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
      String clip = entity.currentAnimationName();
      if (clip.isEmpty()) {
         clip = "idle_loop";
      }

      int loopLength = loopLength(clip);
      double now = (double)((float)entity.level().getGameTime() + partialTick);
      LothricRenderer.BlendState s = (LothricRenderer.BlendState)BLENDS.computeIfAbsent(entity, (e) -> new LothricRenderer.BlendState());
      if (!clip.equals(s.clip) || entity.clipStart() != s.start) {
         if (s.clip != null) {
            s.fromClip = s.clip;
            s.fromTime = AjRigRenderer.clipTime(entity.level(), s.start, loopLength(s.clip), partialTick);
            s.switchedAt = now;
         }

         s.clip = clip;
         s.start = entity.clipStart();
      }

      float weight = s.fromClip == null ? 0.0F : (float)(1.0D - (now - s.switchedAt) / 3.0D);
      AjRigRenderer.Blend blend = weight > 0.0F ? new AjRigRenderer.Blend(s.fromClip, s.fromTime, weight) : null;
      float bodyYaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
      Function<ResourceLocation, VertexConsumer> buffer = (texture) -> buffers.getBuffer(OrderedBossRenderTypes.translucentCull(texture));
      AjRigRenderer.draw("lothran_boss_test_1", clip, entity.clipStart(), loopLength, blend, entity.originalVariant(), bodyYaw, 0.0F, entity.level(), partialTick, pose, buffer, (Predicate<String>)null, (Function<ResourceLocation, VertexConsumer>)null, 15728880);
      super.render(entity, yaw, partialTick, pose, buffers, light);
   }

   private static final class BlendState {
      String clip;
      String fromClip;
      int start;
      double fromTime;
      double switchedAt;
   }
}
