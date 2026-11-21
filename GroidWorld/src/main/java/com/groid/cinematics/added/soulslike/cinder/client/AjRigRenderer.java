package com.groid.cinematics.added.soulslike.cinder.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.math.Transformation;
import com.groid.cinematics.added.soulslike.cinder.CinderBossEntity;
import com.groid.cinematics.added.soulslike.cinder.effect.CinderRigEntity;
import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public final class AjRigRenderer extends EntityRenderer<CinderRigEntity> {
   private static final int FULL_BRIGHT = 15728880;
   private static final Map<String, AjRigRenderer.Rig> RIGS = new HashMap();
   private static final Set<String> AXE_BONES = Set.of("inc_axe", "inc_axe_handle");
   private static final Set<String> TELEPORT_BONES = Set.of("player");

   public AjRigRenderer(EntityRendererProvider.Context context) {
      super(context);
   }

   public ResourceLocation getTextureLocation(CinderRigEntity entity) {
      return new ResourceLocation("minecraft", "textures/item/light_gray_dye.png");
   }

   public boolean shouldRender(CinderRigEntity e, Frustum f, double x, double y, double z) {
      return true;
   }

   public void render(CinderRigEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
      if (entity.rig().lightning()) {
         pose.translate(0.0D, (double)Math.floorMod(entity.getId(), 16) * 0.004D, 0.0D);
      }

      if (entity.rig() == CinderRigEntity.Rig.BEAM) {
         Vec3 drop = CinderScript.local(Vec3.ZERO, entity.getViewYRot(partialTick), entity.getViewXRot(partialTick), 0.0D, -1.0D, 0.0D);
         pose.translate(drop.x, drop.y, drop.z);
      }

      String variant = entity.visualVariant();
      boolean solid = entity.rig().orb() || entity.rig() == CinderRigEntity.Rig.BEAM || entity.rig() == CinderRigEntity.Rig.LIGHT_WAVE || entity.rig() == CinderRigEntity.Rig.LO_LIGHT_WAVE;
      Function<ResourceLocation, VertexConsumer> glowing = (texture) -> buffers.getBuffer(solid ? OrderedBossRenderTypes.emissiveCullDepth(texture) : OrderedBossRenderTypes.emissiveCull(texture));
      boolean lit = entity.rig() == CinderRigEntity.Rig.CLOCK;
      Function<ResourceLocation, VertexConsumer> shaded = (texture) -> buffers.getBuffer(OrderedBossRenderTypes.translucentCull(texture));
      int clockLight = LightTexture.pack(Math.max(13, LightTexture.block(light)), Math.max(13, LightTexture.sky(light)));
      boolean teleport = entity.rig() == CinderRigEntity.Rig.LO_TELEPORT;
      boolean axe = entity.rig() == CinderRigEntity.Rig.LO_INCANTATION || teleport;
      Function<ResourceLocation, VertexConsumer> axeBuffers = (texture) -> buffers.getBuffer(OrderedBossRenderTypes.emissiveCullDepth(texture));
      draw(entity.ajRig(), entity.visualClip(), entity.visualClipStart(), 0, (AjRigRenderer.Blend)null, variant.isEmpty() ? null : variant, entity.getViewYRot(partialTick), entity.getViewXRot(partialTick), entity.level(), partialTick, pose, lit ? shaded : glowing, teleport ? TELEPORT_BONES::contains : (axe ? AXE_BONES::contains : null), axeBuffers, lit ? clockLight : 15728880);
   }

   public static void draw(String rigName, String clipName, int clipStart, String variant, float yaw, float pitch, Level level, float partialTick, PoseStack pose, Function<ResourceLocation, VertexConsumer> buffers, int light) {
      draw(rigName, clipName, clipStart, 0, variant, yaw, pitch, level, partialTick, pose, buffers, light);
   }

   public static void draw(String rigName, String clipName, int clipStart, int loopLength, String variant, float yaw, float pitch, Level level, float partialTick, PoseStack pose, Function<ResourceLocation, VertexConsumer> buffers, int light) {
      draw(rigName, clipName, clipStart, loopLength, (AjRigRenderer.Blend)null, variant, yaw, pitch, level, partialTick, pose, buffers, (Predicate<String>)null, (Function<ResourceLocation, VertexConsumer>)null, light);
   }

   public static void draw(String rigName, String clipName, int clipStart, int loopLength, AjRigRenderer.Blend from, String variant, float yaw, float pitch, Level level, float partialTick, PoseStack pose, Function<ResourceLocation, VertexConsumer> buffers, Predicate<String> depthBones, Function<ResourceLocation, VertexConsumer> depthBuffers, int light) {
      AjRigRenderer.Rig rig = (AjRigRenderer.Rig)RIGS.computeIfAbsent(rigName, AjRigRenderer.Rig::load);
      if (rig != null) {
         AjRigRenderer.Clip clip = (AjRigRenderer.Clip)rig.clips.get(clipName);
         double time = clipTime(level, clipStart, loopLength, partialTick);
         int frame = clip == null ? 0 : (int)Math.floor(time);
         if (variant == null) {
            variant = clip == null ? "default" : clip.variantAt(Math.max(0, frame + 1));
         }

         AjRigRenderer.Clip old = from != null && !(from.weight <= 0.0F) ? (AjRigRenderer.Clip)rig.clips.get(from.clip) : null;
         pose.pushPose();
         pose.mulPose((new Quaternionf()).rotationYXZ(-yaw * ((float)Math.PI / 180F), pitch * ((float)Math.PI / 180F), 0.0F));

         for(Map.Entry<String, AjRigRenderer.Bone> e : rig.bones.entrySet()) {
            AjRigRenderer.Bone bone = (AjRigRenderer.Bone)e.getValue();
            Integer cmd = (Integer)((Map)rig.variants.getOrDefault(variant, Map.of())).getOrDefault(e.getKey(), bone.defaultModel);
            Transformation t = sample(clip, (String)e.getKey(), time, bone.rest);
            if (old != null) {
               t = sample(old, (String)e.getKey(), from.time, bone.rest).slerp(t, 1.0F - from.weight);
            }

            pose.pushPose();
            pose.mulPoseMatrix(t.getMatrix());
            pose.mulPose(Axis.YP.rotation((float)Math.PI));
            AjRigModel model = (AjRigModel)rig.models.get(cmd);
            boolean depth = depthBones != null && depthBones.test((String)e.getKey());
            if (model != null) {
               model.render(bone.display, pose, depth ? depthBuffers : buffers, level.getGameTime(), light);
            }

            pose.popPose();
         }

         pose.popPose();
      }
   }

   public static double clipTime(Level level, int clipStart, int loopLength, float partialTick) {
      double time = (double)((float)(level.getGameTime() - (long)clipStart) + partialTick - 1.0F);
      if (loopLength > 0 && time > 0.0D) {
         time %= (double)loopLength;
      }

      return time;
   }

   private static Transformation sample(AjRigRenderer.Clip clip, String bone, double time, Transformation rest) {
      if (clip == null) {
         return rest;
      } else {
         int frame = (int)Math.floor(time);
         return clip.at(bone, frame, rest).slerp(clip.at(bone, frame + 1, rest), (float)(time - (double)frame));
      }
   }

   public static record Blend(String clip, double time, float weight) {
   }

   private static record Bone(ItemDisplayContext display, int defaultModel, Transformation rest) {
   }

   private static record Clip(List<Map<String, Transformation>> frames, NavigableMap<Integer, String> variants) {
      Transformation at(String bone, int frame, Transformation rest) {
         for(int i = Math.min(frame, this.frames.size() - 1); i >= 0; --i) {
            Transformation t = (Transformation)((Map)this.frames.get(i)).get(bone);
            if (t != null) {
               return t;
            }
         }

         return rest;
      }

      String variantAt(int frame) {
         Map.Entry<Integer, String> e = this.variants.floorEntry(frame);
         return e == null ? "default" : (String)e.getValue();
      }
   }

   private static record Rig(Map<Integer, AjRigModel> models, Map<String, AjRigRenderer.Bone> bones, Map<String, Map<String, Integer>> variants, Map<String, AjRigRenderer.Clip> clips) {
      static AjRigRenderer.Rig load(String name) {
         ResourceLocation id = new ResourceLocation("groidcinematics", "aj_rigs/cinder/" + name + ".json");

         try {
            InputStream in = Minecraft.getInstance().getResourceManager().open(id);

            AjRigRenderer.Rig var27;
            try {
               JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
               Map<String, AjRigRenderer.Bone> bones = new LinkedHashMap();

               for(Map.Entry<String, JsonElement> e : root.getAsJsonObject("bones").entrySet()) {
                  JsonObject b = ((JsonElement)e.getValue()).getAsJsonObject();
                  bones.put((String)e.getKey(), new AjRigRenderer.Bone(display(b.get("display").getAsString()), b.get("default").getAsInt(), matrix(b.getAsJsonArray("rest"))));
               }

               Map<String, Map<String, Integer>> variants = new HashMap();

               for(Map.Entry<String, JsonElement> e : root.getAsJsonObject("variants").entrySet()) {
                  Map<String, Integer> per = new HashMap();

                  for(Map.Entry<String, JsonElement> v : ((JsonElement)e.getValue()).getAsJsonObject().entrySet()) {
                     per.put((String)v.getKey(), ((JsonElement)v.getValue()).getAsInt());
                  }

                  variants.put((String)e.getKey(), per);
               }

               Map<String, AjRigRenderer.Clip> clips = new HashMap();

               for(Map.Entry<String, JsonElement> e : root.getAsJsonObject("clips").entrySet()) {
                  JsonObject c = ((JsonElement)e.getValue()).getAsJsonObject();
                  List<Map<String, Transformation>> frames = new ArrayList();

                  for(JsonElement f : c.getAsJsonArray("frames")) {
                     Map<String, Transformation> per = new HashMap();

                     for(Map.Entry<String, JsonElement> b : f.getAsJsonObject().entrySet()) {
                        per.put((String)b.getKey(), matrix(((JsonElement)b.getValue()).getAsJsonArray()));
                     }

                     frames.add(per);
                  }

                  TreeMap<Integer, String> vf = new TreeMap();

                  for(Map.Entry<String, JsonElement> v : c.getAsJsonObject("variants").entrySet()) {
                     vf.put(Integer.parseInt((String)v.getKey()), ((JsonElement)v.getValue()).getAsString());
                  }

                  clips.put((String)e.getKey(), new AjRigRenderer.Clip(frames, vf));
               }

               Map<Integer, AjRigModel> models = new HashMap();

               for(Map.Entry<String, JsonElement> e : root.getAsJsonObject("models").entrySet()) {
                  AjRigModel.get(new ResourceLocation(((JsonElement)e.getValue()).getAsString())).ifPresent((m) -> {
                     m.loadTextures();
                     models.put(Integer.parseInt((String)e.getKey()), m);
                  });
               }

               var27 = new AjRigRenderer.Rig(models, bones, variants, clips);
            } catch (Throwable var17) {
               if (in != null) {
                  try {
                     in.close();
                  } catch (Throwable var16) {
                     var17.addSuppressed(var16);
                  }
               }

               throw var17;
            }

            if (in != null) {
               in.close();
            }

            return var27;
         } catch (Exception var18) {
            CinderBossEntity.LOGGER.error("Cannot load Animated Java rig {}", name, var18);
            return null;
         }
      }

      private static Transformation matrix(JsonArray a) {
         float[] f = new float[16];

         for(int i = 0; i < 16; ++i) {
            f[i] = a.get(i).getAsFloat();
         }

         return new Transformation((new Matrix4f()).setTransposed(f));
      }

      private static ItemDisplayContext display(String name) {
         for(ItemDisplayContext c : ItemDisplayContext.values()) {
            if (c.getSerializedName().equals(name)) {
               return c;
            }
         }

         return ItemDisplayContext.NONE;
      }
   }
}
