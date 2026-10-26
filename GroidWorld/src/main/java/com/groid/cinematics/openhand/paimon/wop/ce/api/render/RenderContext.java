// Ported 1:1 from "Cosmic Entropy" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.ce.api.render;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.EnumSet;
import java.util.Set;
import org.joml.Matrix4fc;

public interface RenderContext {
   RenderContext.Frame frame();

   Capabilities capabilities();

   boolean resourceAvailable(String var1);

   void target(String var1);

   int targetWidth();

   int targetHeight();

   void drawBuffers(int... var1);

   void clear(float var1, float var2, float var3, float var4, boolean var5);

   void clearAttachment(int var1, float var2, float var3, float var4, float var5);

   void clearDepthStencil(float var1, int var2);

   void raster(RenderContext.Raster var1);

   void state(PipelineState var1);

   void viewport(int var1, int var2, int var3, int var4);

   void viewportTarget();

   void scissor(int var1, int var2, int var3, int var4);

   void scissorOff();

   void program(String var1);

   void material(String var1);

   void uniform(String var1, int var2);

   void uniform(String var1, float var2);

   void uniform(String var1, float var2, float var3);

   void uniform(String var1, float var2, float var3, float var4);

   void uniform(String var1, float var2, float var3, float var4, float var5);

   void uniform(String var1, Matrix4fc var2);

   void uniform(String var1, float[] var2);

   void uniformVec4Array(String var1, float[] var2);

   void texture(String var1, int var2, int var3, String var4);

   void texture3D(String var1, int var2, String var3);

   void sampling(int var1, RenderGraph.Sampling var2);

   void upload(String var1, long var2, int var4, ByteBuffer var5);

   void uploadMesh(String var1, long var2, ByteBuffer var4, IntBuffer var5);

   void uniformBuffer(String var1, int var2, String var3);

   void storageBuffer(String var1, int var2, RenderGraph.Access var3);

   void image(String var1, int var2, int var3, RenderGraph.Access var4);

   void image3D(String var1, int var2, RenderGraph.Access var3);

   void draw(String var1, int var2);

   void drawFromBuffer(String var1, String var2, int var3);

   void drawStream(String var1, int var2);

   void drawBufferMesh(RenderGraph.VertexLayout var1, String var2, String var3, int var4, int var5);

   void drawBufferMeshIndirect(RenderGraph.VertexLayout var1, String var2, String var3, String var4, int var5);

   void multiDrawBufferMeshIndirect(RenderGraph.VertexLayout var1, String var2, String var3, String var4, int var5, int var6, int var7);

   void drawIndirect(String var1, String var2, int var3);

   void multiDrawIndirect(String var1, String var2, int var3, int var4, int var5);

   void fullscreen();

   void patchVertices(int var1);

   void dispatch(int var1, int var2, int var3);

   void memoryBarrier(EnumSet<RenderContext.Barrier> var1);

   void blit(String var1, String var2, boolean var3, boolean var4);

   public static enum Barrier {
      VERTEX_ATTRIBUTE,
      ELEMENT_ARRAY,
      UNIFORM,
      TEXTURE_FETCH,
      SHADER_IMAGE,
      COMMAND,
      PIXEL_BUFFER,
      TEXTURE_UPDATE,
      BUFFER_UPDATE,
      FRAMEBUFFER,
      TRANSFORM_FEEDBACK,
      ATOMIC_COUNTER,
      SHADER_STORAGE;

      // $FF: synthetic method
      private static RenderContext.Barrier[] $values() {
         return new RenderContext.Barrier[]{VERTEX_ATTRIBUTE, ELEMENT_ARRAY, UNIFORM, TEXTURE_FETCH, SHADER_IMAGE, COMMAND, PIXEL_BUFFER, TEXTURE_UPDATE, BUFFER_UPDATE, FRAMEBUFFER, TRANSFORM_FEEDBACK, ATOMIC_COUNTER, SHADER_STORAGE};
      }
   }

   public static enum Blend {
      OPAQUE,
      PREMULTIPLIED,
      ADDITIVE,
      WEIGHTED_OIT;

      // $FF: synthetic method
      private static RenderContext.Blend[] $values() {
         return new RenderContext.Blend[]{OPAQUE, PREMULTIPLIED, ADDITIVE, WEIGHTED_OIT};
      }
   }

   public interface Frame {
      Matrix4fc view();

      Matrix4fc projection();

      Matrix4fc viewProjection();

      Matrix4fc inverseViewProjection();

      Matrix4fc previousViewProjection();

      Matrix4fc previousInverseViewProjection();

      double cameraX();

      double cameraY();

      double cameraZ();

      double previousCameraX();

      double previousCameraY();

      double previousCameraZ();

      long tick();

      float partialTick();

      int width();

      int height();

      long index();

      boolean historyValid();

      default RenderStage renderStage() {
         return RenderStage.FINAL;
      }

      default Compatibility.StagePrecision stagePrecision() {
         return Compatibility.StagePrecision.UNAVAILABLE;
      }

      default Compatibility.Mode compatibilityMode() {
         return Compatibility.Mode.NATIVE;
      }

      default Set<String> rendererIds() {
         return Set.of("minecraft");
      }

      default float seconds() {
         return ((float)(this.tick() % 1048576L) + this.partialTick()) / 20.0F;
      }

      boolean visible(double var1, double var3, double var5, float var7, double var8);
   }

   public static record Raster(PipelineState state) {
      public static final RenderContext.Raster OPAQUE = new RenderContext.Raster(PipelineState.OPAQUE);
      public static final RenderContext.Raster TRANSLUCENT = new RenderContext.Raster(PipelineState.TRANSLUCENT);
      public static final RenderContext.Raster ADDITIVE = new RenderContext.Raster(PipelineState.ADDITIVE);
      public static final RenderContext.Raster FULLSCREEN = new RenderContext.Raster(PipelineState.FULLSCREEN);
      public static final RenderContext.Raster OIT = new RenderContext.Raster(PipelineState.WEIGHTED_OIT);

      public Raster {
         if (state == null) {
            throw new IllegalArgumentException("Pipeline state");
         }
      }

      public Raster(boolean depthTest, boolean depthWrite, boolean cullBackFaces, RenderContext.Blend blend) {
         this(legacy(depthTest, depthWrite, cullBackFaces, blend));
      }

      private static PipelineState legacy(boolean depthTest, boolean depthWrite, boolean cullBackFaces, RenderContext.Blend blend) {
         if (blend == null) {
            throw new IllegalArgumentException("Blend");
         } else {
            PipelineState.Depth depth = new PipelineState.Depth(depthTest, depthWrite, PipelineState.Compare.LEQUAL, false, false, 0.0F, 0.0F);
            PipelineState.Cull cull = cullBackFaces ? PipelineState.Cull.BACK : PipelineState.Cull.NONE;
            PipelineState var10000;
            switch (blend) {
               case OPAQUE:
                  var10000 = PipelineState.OPAQUE;
                  break;
               case PREMULTIPLIED:
                  var10000 = PipelineState.TRANSLUCENT;
                  break;
               case ADDITIVE:
                  var10000 = PipelineState.ADDITIVE;
                  break;
               case WEIGHTED_OIT:
                  var10000 = PipelineState.WEIGHTED_OIT;
                  break;
               default:
                  throw new IncompatibleClassChangeError();
            }

            PipelineState base = var10000;
            return new PipelineState(depth, cull, base.blend(), base.blendColor(), base.attachmentBlends(), base.stencil(), base.polygon(), base.colorMask(), base.framebufferSrgb(), base.logicOp());
         }
      }

      public boolean depthTest() {
         return this.state.depth().test();
      }

      public boolean depthWrite() {
         return this.state.depth().write();
      }

      public boolean cullBackFaces() {
         return this.state.cull().mode() == PipelineState.CullMode.BACK;
      }

      public RenderContext.Blend blend() {
         if (!this.state.attachmentBlends().isEmpty()) {
            return RenderContext.Blend.WEIGHTED_OIT;
         } else if (!this.state.blend().enabled()) {
            return RenderContext.Blend.OPAQUE;
         } else {
            return this.state.blend().equals(PipelineState.BlendState.ADDITIVE) ? RenderContext.Blend.ADDITIVE : RenderContext.Blend.PREMULTIPLIED;
         }
      }
   }
}
