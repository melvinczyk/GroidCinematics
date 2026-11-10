package com.groid.cinematics.added.soulslike.cinder.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.soulslike.cinder.CinderBossEntity;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemDisplayContext;

final class AjRigModel {
   private static final Map<ResourceLocation, Optional<AjRigModel>> MODELS = new HashMap();
   private static final Map<ResourceLocation, Optional<AjRigModel.Texture>> TEXTURES = new HashMap();
   private static NativeImage placeholder;
   private final BlockModel model;
   private final List<AjRigModel.Part> parts;

   private AjRigModel(BlockModel model, List<AjRigModel.Part> parts) {
      this.model = model;
      this.parts = parts;
   }

   static Optional<AjRigModel> get(ResourceLocation location) {
      return (Optional)MODELS.computeIfAbsent(location, AjRigModel::load);
   }

   void loadTextures() {
      TextureManager manager = Minecraft.getInstance().getTextureManager();

      for(AjRigModel.Part part : this.parts) {
         if (!(manager.getTexture(part.texture.file, (AbstractTexture)null) instanceof AjRigModel.StripTexture)) {
            manager.register(part.texture.file, new AjRigModel.StripTexture(part.texture.file));
         }
      }

   }

   void render(ItemDisplayContext display, PoseStack pose, Function<ResourceLocation, VertexConsumer> buffers, long tick, int light) {
      pose.pushPose();
      this.model.getTransforms().getTransform(display).apply(false, pose);
      pose.translate(-0.5F, -0.5F, -0.5F);
      PoseStack.Pose last = pose.last();

      for(AjRigModel.Part part : this.parts) {
         VertexConsumer consumer = (VertexConsumer)buffers.apply(part.texture.file);

         for(BakedQuad quad : part.byFrame[part.texture.frameAt(tick)]) {
            consumer.putBulkData(last, quad, 1.0F, 1.0F, 1.0F, 1.0F, light, OverlayTexture.NO_OVERLAY, true);
         }
      }

      pose.popPose();
   }

   private static Optional<AjRigModel> load(ResourceLocation location) {
      try {
         BlockModel model = blockModel(location);
         if (model == null) {
            throw new IllegalStateException("missing model file");
         } else {
            Map<ResourceLocation, List<BakedQuad>[]> byTexture = new LinkedHashMap();
            Map<ResourceLocation, AjRigModel.Texture> textures = new HashMap();

            for(BlockElement element : model.getElements()) {
               for(Map.Entry<Direction, BlockElementFace> face : element.faces.entrySet()) {
                  ResourceLocation tex = model.getMaterial(((BlockElementFace)face.getValue()).texture).texture();
                  if (!tex.equals(MissingTextureAtlasSprite.getLocation())) {
                     Optional<AjRigModel.Texture> texture = texture(tex);
                     if (!texture.isEmpty()) {
                        AjRigModel.Texture t = (AjRigModel.Texture)texture.get();
                        textures.put(t.file, t);
                        List<BakedQuad>[] frames = (List[])byTexture.computeIfAbsent(t.file, (f) -> newFrames(t.frames()));

                        for(int i = 0; i < frames.length; ++i) {
                           frames[i].add(BlockModel.bakeFace(element, (BlockElementFace)face.getValue(), sprite(t, i), (Direction)face.getKey(), BlockModelRotation.X0_Y0, location));
                        }
                     }
                  }
               }
            }

            List<AjRigModel.Part> parts = new ArrayList();
            byTexture.forEach((file, framesx) -> parts.add(new AjRigModel.Part((AjRigModel.Texture)textures.get(file), framesx)));
            return Optional.of(new AjRigModel(model, parts));
         }
      } catch (Exception var13) {
         CinderBossEntity.LOGGER.error("Cannot load rig model {}", location, var13);
         return Optional.empty();
      }
   }

   private static List<BakedQuad>[] newFrames(int n) {
      List<BakedQuad>[] frames = new List[n];

      for(int i = 0; i < n; ++i) {
         frames[i] = new ArrayList();
      }

      return frames;
   }

   private static BlockModel blockModel(ResourceLocation location) throws Exception {
      ResourceManager rm = Minecraft.getInstance().getResourceManager();
      Optional<Resource> resource = rm.getResource(location.withPath((p) -> "models/" + p + ".json"));
      if (resource.isEmpty()) {
         return null;
      } else {
         InputStreamReader reader = new InputStreamReader(((Resource)resource.get()).open(), StandardCharsets.UTF_8);

         BlockModel model;
         try {
            model = BlockModel.fromStream(reader);
         } catch (Throwable var8) {
            try {
               reader.close();
            } catch (Throwable var7) {
               var8.addSuppressed(var7);
            }

            throw var8;
         }

         reader.close();
         model.name = location.toString();
         if (model.getParentLocation() != null) {
            model.parent = blockModel(model.getParentLocation());
         }

         return model;
      }
   }

   private static Optional<AjRigModel.Texture> texture(ResourceLocation location) {
      return (Optional)TEXTURES.computeIfAbsent(location, (loc) -> {
         ResourceLocation file = loc.withPath((p) -> "textures/" + p + ".png");

         try {
            Resource resource = Minecraft.getInstance().getResourceManager().getResourceOrThrow(file);
            DataInputStream in = new DataInputStream(resource.open());

            int w;
            int h;
            try {
               in.skipNBytes(16L);
               w = in.readInt();
               h = in.readInt();
            } catch (Throwable var12) {
               try {
                  in.close();
               } catch (Throwable var11) {
                  var12.addSuppressed(var11);
               }

               throw var12;
            }

            in.close();
            AnimationMetadataSection anim = (AnimationMetadataSection)resource.metadata().getSection(AnimationMetadataSection.SERIALIZER).orElse(AnimationMetadataSection.EMPTY);
            FrameSize size = anim.calculateFrameSize(w, h);
            ArrayList<int[]> frames = new ArrayList<>();
            anim.forEachFrame((indexx, timex) -> frames.add(new int[]{indexx, timex}));
            int count = w / size.width() * (h / size.height());
            if (frames.isEmpty()) {
               for(int i = 0; i < count; ++i) {
                  frames.add(new int[]{i, anim.getDefaultFrameTime()});
               }
            }

            frames.removeIf((f) -> f[1] <= 0 || f[0] < 0 || f[0] >= count);
            int[] index = frames.stream().mapToInt((f) -> f[0]).toArray();
            int[] time = frames.stream().mapToInt((f) -> f[1]).toArray();
            return Optional.of(new AjRigModel.Texture(file, w, h, size.width(), size.height(), index, time, Arrays.stream(time).sum()));
         } catch (Exception var13) {
            CinderBossEntity.LOGGER.error("Cannot read rig texture {}", file, var13);
            return Optional.empty();
         }
      });
   }

   private static TextureAtlasSprite sprite(AjRigModel.Texture t, int frame) {
      if (placeholder == null) {
         placeholder = new NativeImage(1, 1, false);
      }

      int columns = t.width / t.frameWidth;
      SpriteContents contents = new SpriteContents(t.file, new FrameSize(t.frameWidth, t.frameHeight), placeholder, AnimationMetadataSection.EMPTY);
      return new TextureAtlasSprite(t.file, contents, t.width, t.height, frame % columns * t.frameWidth, frame / columns * t.frameHeight) {
         public float uvShrinkRatio() {
            return 0.0F;
         }
      };
   }

   private static record Part(AjRigModel.Texture texture, List<BakedQuad>[] byFrame) {
   }

   private static final class StripTexture extends AbstractTexture {
      private final ResourceLocation file;

      StripTexture(ResourceLocation file) {
         this.file = file;
      }

      public void load(ResourceManager resources) throws IOException {
         InputStream in = resources.open(this.file);

         try {
            NativeImage image = NativeImage.read(in);

            try {
               TextureUtil.prepareImage(this.getId(), 0, image.getWidth(), image.getHeight());
               image.upload(0, 0, 0, 0, 0, image.getWidth(), image.getHeight(), false, false, false, false);
            } catch (Throwable var8) {
               if (image != null) {
                  try {
                     image.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }
               }

               throw var8;
            }

            if (image != null) {
               image.close();
            }
         } catch (Throwable var9) {
            if (in != null) {
               try {
                  in.close();
               } catch (Throwable var6) {
                  var9.addSuppressed(var6);
               }
            }

            throw var9;
         }

         if (in != null) {
            in.close();
         }

      }
   }

   private static record Texture(ResourceLocation file, int width, int height, int frameWidth, int frameHeight, int[] index, int[] time, int total) {
      int frameAt(long tick) {
         int t = (int)Math.floorMod(tick, (long)this.total);

         for(int i = 0; i < this.index.length; ++i) {
            if (t < this.time[i]) {
               return this.index[i];
            }

            t -= this.time[i];
         }

         return this.index[0];
      }

      int frames() {
         return this.width / this.frameWidth * (this.height / this.frameHeight);
      }
   }
}
