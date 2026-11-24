package com.groid.cinematics.added.kotm.gumborah.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.kotm.gumborah.BakedModel;
import com.groid.cinematics.added.kotm.gumborah.KingGumborahEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class KingGumborahRenderer extends EntityRenderer<KingGumborahEntity> {
   private static final ResourceLocation[] BEAM_TEX = new ResourceLocation[]{new ResourceLocation("groidcinematics", "textures/kotm/gum/entities/beam_blue.png"), new ResourceLocation("groidcinematics", "textures/kotm/gum/entities/beam_red.png"), new ResourceLocation("groidcinematics", "textures/kotm/gum/entities/beam_purple.png")};
   private final BakedModel model = KingGumborahEntity.model();
   private final int ring2 = this.model.bone("magnetic_ring2");
   private final int ring3 = this.model.bone("magnetic_ring3");
   private final int[] heads = new int[]{this.model.bone("left_head"), this.model.bone("right_head"), this.model.bone("head")};
   private Matrix4f[] mats;

   public KingGumborahRenderer(EntityRendererProvider.Context var1) {
      super(var1);
      this.shadowRadius = 3.0F;
   }



   public ResourceLocation getTextureLocation(KingGumborahEntity var1) {
      return ModelDraw.texture(this.model.textures[0]);
   }

   public void render(KingGumborahEntity var1, float var2, float var3, PoseStack var4, MultiBufferSource var5, int var6) {
      float var7 = Mth.lerp(var3, var1.walkWeightO, var1.walkWeight);
      float var8 = Mth.lerp(var3, var1.sitWeightO, var1.sitWeight);
      this.mats = this.model.pose(var1.layers(this.model, var3, var7, var8), (float[])null, this.mats);
      float var9 = Mth.rotLerp(var3, var1.yRotO, var1.getYRot());
      int[] var10 = new int[this.model.bones.length];
      if (var1.auraMode() != 0) {
         if (this.ring2 >= 0) {
            var10[this.ring2] = 15728880;
         }

         if (this.ring3 >= 0) {
            var10[this.ring3] = 15728880;
         }
      }

      float var11 = 1.0F;
      float var12 = 1.0F;
      float var13 = 1.0F;
      if (var1.hurtTime > 0 || var1.isDeadOrDying()) {
         var12 = 0.55F;
         var13 = 0.6F;
      }

      int var14 = ModelDraw.minBlockLight(var6, 6);
      var4.pushPose();
      var4.mulPose((new Quaternionf()).rotationY((float)Math.toRadians((double)(180.0F - var9))));
      var4.scale(0.075F, 0.075F, 0.075F);
      ModelDraw.draw(this.model, this.mats, var4, var5, var14, OverlayTexture.NO_OVERLAY, (boolean[])null, (int[])null, var10, var11, var12, var13);
      float var15 = var1.isDeadOrDying() ? Math.max(0.0F, 1.0F - ((float)var1.deathTime + var3) / 30.0F) : 1.0F;
      GumWounds.draw(var1, this.model, this.mats, var4, var5, var14);
      GumGlow.render(this.model, this.mats, var4, var5, (float)var1.tickCount + var3, 1.0F - var8 * 0.85F, var15);
      float var16 = var1.beamStrength(var3);
      if (var16 > 0.0F) {
         this.drawBeams(var1, var3, var9, var16, var4, var5);
      }

      var4.popPose();
      super.render(var1, var2, var3, var4, var5, var6);
   }

   private void drawBeams(KingGumborahEntity var1, float var2, float var3, float var4, PoseStack var5, MultiBufferSource var6) {
      double var7 = Mth.lerp((double)var2, var1.xo, var1.getX());
      double var9 = Mth.lerp((double)var2, var1.yo, var1.getY());
      double var11 = Mth.lerp((double)var2, var1.zo, var1.getZ());
      Quaternionf var13 = (new Quaternionf()).rotationY((float)Math.toRadians((double)(var3 - 180.0F)));
      Entity var14 = var1.beamTarget();
      float var15 = (float)var1.tickCount + var2;

      for(int var19 : var1.beamHeads()) {
         int var20 = this.heads[var19];
         if (var20 >= 0) {
            float[] var21 = GumBeamFx.mouth(var19);
            Vector3f var22 = this.mats[var20].transformPosition(new Vector3f(var21[0], var21[1], var21[2]));
            Vector3f var23;
            if (var14 != null && var14.isAlive()) {
               double var24 = Mth.lerp((double)var2, var14.xo, var14.getX());
               double var26 = Mth.lerp((double)var2, var14.yo, var14.getY()) + (double)var14.getBbHeight() * 0.5D;
               double var28 = Mth.lerp((double)var2, var14.zo, var14.getZ());
               var23 = new Vector3f((float)(var24 - var7), (float)(var26 - var9), (float)(var28 - var11));
               var13.transform(var23);
               var23.mul(13.333333F);
            } else {
               var23 = (new Vector3f(var22)).add((new Vector3f(0.0F, -0.35F, -1.0F)).normalize().mul(640.0F));
            }

            // GROID: gum beams take the KOTM kit's pink beam (Ben's Titans' evolved Dagonzilla beam) instead of its lightning
            GumBeamFx.beam(this, var5, var6, var1.gum() ? (var19 == 1 ? com.groid.cinematics.added.kotm.fx.FxPalette.PINK.inner() : com.groid.cinematics.added.kotm.fx.FxPalette.PINK.outer()) : BEAM_TEX[KingGumborahEntity.beamColor(var19)], var22, var23, var15 + (float)var19 * 7.0F, var4);
         }
      }

   }

   private void beam(PoseStack var1, MultiBufferSource var2, ResourceLocation var3, Vector3f var4, Vector3f var5, float var6, float var7) {
      Vector3f var8 = (new Vector3f(var5)).sub(var4);
      float var9 = var8.length();
      if (!(var9 < 0.001F)) {
         var8.div(var9);
         Vector3f var10 = Math.abs(var8.y) > 0.95F ? new Vector3f(1.0F, 0.0F, 0.0F) : new Vector3f(0.0F, 1.0F, 0.0F);
         Vector3f var11 = (new Vector3f(var8)).cross(var10).normalize();
         Vector3f var12 = (new Vector3f(var8)).cross(var11).normalize();
         VertexConsumer var13 = var2.getBuffer(RenderType.eyes(var3));
         Matrix4f var14 = var1.last().pose();
         Matrix3f var15 = var1.last().normal();
         float var16 = 0.85F + 0.15F * (float)Math.sin((double)(var6 * 2.3F));
         float var17 = -var6 * 0.35F;
         float var18 = var9 / 48.0F;
         float var19 = 7.0F * var7 * var16;
         float var20 = 18.0F * var7;
         float var21 = 1.0F * var7;
         float var22 = 0.45F * var7;
         quad(var13, var14, var15, var4, var5, var11, var19, var17, var17 + var18, var21);
         quad(var13, var14, var15, var4, var5, var12, var19, var17 * 1.3F, var17 * 1.3F + var18, var21);
         quad(var13, var14, var15, var4, var5, var11, var20, var17 * 0.6F, var17 * 0.6F + var18 * 0.5F, var22);
         quad(var13, var14, var15, var4, var5, var12, var20, var17 * 0.7F, var17 * 0.7F + var18 * 0.5F, var22);
      }

   }

   private static void quad(VertexConsumer var0, Matrix4f var1, Matrix3f var2, Vector3f var3, Vector3f var4, Vector3f var5, float var6, float var7, float var8, float var9) {
      float var10 = var5.x * var6 * 0.5F;
      float var11 = var5.y * var6 * 0.5F;
      float var12 = var5.z * var6 * 0.5F;
      vert(var0, var1, var2, var3.x - var10, var3.y - var11, var3.z - var12, 0.0F, var7, var9);
      vert(var0, var1, var2, var3.x + var10, var3.y + var11, var3.z + var12, 1.0F, var7, var9);
      vert(var0, var1, var2, var4.x + var10, var4.y + var11, var4.z + var12, 1.0F, var8, var9);
      vert(var0, var1, var2, var4.x - var10, var4.y - var11, var4.z - var12, 0.0F, var8, var9);
   }

   private static void vert(VertexConsumer var0, Matrix4f var1, Matrix3f var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      var0.vertex(var1, var3, var4, var5).color(var8, var8, var8, 1.0F).uv(var6, var7).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(var2, 0.0F, 1.0F, 0.0F);
      var0.endVertex();
   }
}
