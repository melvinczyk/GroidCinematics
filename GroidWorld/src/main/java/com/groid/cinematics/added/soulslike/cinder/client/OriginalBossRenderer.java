package com.groid.cinematics.added.soulslike.cinder.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.soulslike.cinder.CinderBossEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class OriginalBossRenderer extends GeoEntityRenderer<CinderBossEntity> {
   private final OriginalBossModel originalModel;
   private int renderPass = 0;
   private float[][] fields;
   private float[] shifts;

   public OriginalBossRenderer(EntityRendererProvider.Context context) {
      this(context, new OriginalBossModel());
   }

   private OriginalBossRenderer(EntityRendererProvider.Context context, OriginalBossModel model) {
      super(context, model);
      this.originalModel = model;
      this.shadowRadius = 0.8F;
   }

   public RenderType getRenderType(CinderBossEntity entity, ResourceLocation texture, MultiBufferSource buffers, float partialTick) {
      return OrderedBossRenderTypes.translucentCull(texture);
   }

   public void scaleModelForRender(float width, float height, PoseStack pose, CinderBossEntity boss, BakedGeoModel model, boolean rerender, float partialTick, int light, int overlay) {
      float size = boss.visualScale();
      super.scaleModelForRender(width * size, height * size, pose, boss, model, rerender, partialTick, light, overlay);
   }

   public void renderRecursively(PoseStack pose, CinderBossEntity boss, GeoBone bone, RenderType type, MultiBufferSource sources, VertexConsumer consumer, boolean rerender, float partialTick, int light, int overlay, float red, float green, float blue, float alpha) {
      int flat = ((double)Math.abs(bone.getScaleX()) < 1.0E-4D ? 1 : 0) + ((double)Math.abs(bone.getScaleY()) < 1.0E-4D ? 1 : 0) + ((double)Math.abs(bone.getScaleZ()) < 1.0E-4D ? 1 : 0);
      if (flat < 2) {
         String name = bone.getName();
         boolean helper = name.startsWith("lightning") || name.startsWith("kamehameha") || name.startsWith("orb_") || name.startsWith("beam") || name.startsWith("soc_orb") || name.startsWith("soc_beam") || name.startsWith("farron_fire_sword") || melkorWheel(name);
         if (!helper || this.originalModel.hasVisibleContent(boss, name)) {
            boolean effect = false;
            boolean selfEmissive = false;
            boolean circle = false;

            for(GeoBone parent = bone; parent != null; parent = parent.getParent()) {
               String ancestor = parent.getName();
               if (ancestor.startsWith("lightning") || ancestor.startsWith("kamehameha") || ancestor.startsWith("farron_fire_sword") || ancestor.startsWith("soc_orb") || ancestor.startsWith("soc_beam") || ancestor.startsWith("orb_") || ancestor.startsWith("beam") || ancestor.startsWith("light_circle")) {
                  effect = true;
               }

               if (ancestor.startsWith("lightning") || ancestor.startsWith("farron_fire_sword") || melkorWheel(ancestor)) {
                  selfEmissive = true;
               }

               if (ancestor.startsWith("light_circle")) {
                  circle = true;
               }
            }

            if (effect) {
               light = 15728880;
            } else {
               light = LightTexture.pack(Math.max(11, LightTexture.block(light)), Math.max(11, LightTexture.sky(light)));
            }

            if (selfEmissive || effect) {
               boolean solid = !selfEmissive && !circle;
               type = !boss.isWatcherModel() ? (solid ? OrderedBossRenderTypes.emissiveCullDepth(this.getTextureLocation(boss)) : OrderedBossRenderTypes.emissiveCull(this.getTextureLocation(boss))) : RenderType.entityTranslucentEmissive(this.getTextureLocation(boss));
            }

            consumer = sources.getBuffer(type);
            super.renderRecursively(pose, boss, bone, type, sources, consumer, rerender, partialTick, light, overlay, red, green, blue, alpha);
         }
      }
   }

   private static boolean melkorWheel(String name) {
      return name.startsWith("spinning_trail") || name.startsWith("trail_");
   }

   /** Draw pass of a bone (rebuilt from his bytecode, the decompiler could not): 1 for the front orb/beams, 2 for the ones behind, 0 for the rest, found up the parent chain. */
   private static int rank(GeoBone bone) {
      for(GeoBone b = bone; b != null; b = b.getParent()) {
         switch (b.getName()) {
            case "orb_middle", "beam_front", "beam2_front":
               return 1;
            case "orb_behind", "beam_behind", "beam2_behind":
               return 2;
            default:
         }
      }

      return 0;
   }

   public void actuallyRender(PoseStack pose, CinderBossEntity boss, BakedGeoModel model, RenderType type, MultiBufferSource sources, VertexConsumer consumer, boolean rerender, float partialTick, int light, int overlay, float red, float green, float blue, float alpha) {
      this.fields = this.originalModel.fields(boss);
      this.shifts = this.originalModel.shifts(boss);
      if (boss.isWatcherModel()) {
         super.actuallyRender(pose, boss, model, type, sources, consumer, rerender, partialTick, light, overlay, red, green, blue, alpha);
      } else {
         for(this.renderPass = 0; this.renderPass <= 2; ++this.renderPass) {
            super.actuallyRender(pose, boss, model, type, sources, consumer, rerender || this.renderPass > 0, partialTick, light, overlay, red, green, blue, alpha);
         }

         this.renderPass = 0;
      }
   }

   public void renderCubesOfBone(PoseStack pose, GeoBone bone, VertexConsumer consumer, int light, int overlay, float red, float green, float blue, float alpha) {
      if (rank(bone) == this.renderPass) {
         super.renderCubesOfBone(pose, bone, consumer, light, overlay, red, green, blue, alpha);
      }

   }

   public void createVerticesOfQuad(GeoQuad quad, Matrix4f pose, Vector3f normal, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
      float du = 0.0F;
      float dv = 0.0F;
      if (this.shifts != null) {
         GeoVertex[] v = quad.vertices();
         float u = 0.0F;
         float w = 0.0F;

         for(GeoVertex vertex : v) {
            u += vertex.texU();
            w += vertex.texV();
         }

         u /= (float)v.length;
         w /= (float)v.length;

         for(int i = 0; i < this.fields.length; ++i) {
            float[] f = this.fields[i];
            if (u >= f[0] && u <= f[2] && w >= f[1] && w <= f[3]) {
               du = this.shifts[i * 2];
               dv = this.shifts[i * 2 + 1];
               break;
            }
         }
      }

      for(GeoVertex vertex : quad.vertices()) {
         Vector3f p = vertex.position();
         Vector4f at = pose.transform(new Vector4f(p.x(), p.y(), p.z(), 1.0F));
         buffer.vertex((double)at.x(), (double)at.y(), (double)at.z()).color(red, green, blue, alpha).uv(vertex.texU() + du, vertex.texV() + dv).overlayCoords(overlay).uv2(light).normal(normal.x(), normal.y(), normal.z()).endVertex();
      }

   }

   public int getPackedOverlay(CinderBossEntity boss, float u, float partialTick) {
      return boss.originalHitboxActive() && !boss.currentAnimationName().startsWith("death") ? super.getPackedOverlay(boss, u, partialTick) : OverlayTexture.NO_OVERLAY;
   }

   protected void applyRotations(CinderBossEntity boss, PoseStack pose, float ageInTicks, float rotationYaw, float partialTick) {
      super.applyRotations(boss, pose, ageInTicks, rotationYaw, partialTick);
      String clip = boss.currentAnimationName();
      if (!boss.isWatcherModel() && (clip.equals("kamehameha") || clip.endsWith("_kamehameha"))) {
         float pitch = boss.getViewXRot(partialTick);
         if (pitch != 0.0F) {
            float pivot = boss.getBbHeight() * 0.6F;
            pose.translate(0.0F, pivot, 0.0F);
            pose.mulPose(Axis.XP.rotationDegrees(-pitch));
            pose.translate(0.0F, -pivot, 0.0F);
         }
      }
   }

   protected float getDeathMaxRotation(CinderBossEntity entity) {
      return 0.0F;
   }
}
