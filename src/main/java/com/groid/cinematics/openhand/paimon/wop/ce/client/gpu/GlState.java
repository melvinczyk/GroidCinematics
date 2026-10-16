// Ported 1:1 from "Cosmic Entropy" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.ce.client.gpu;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL42C;

public final class GlState {
   private final IntBuffer viewport = BufferUtils.createIntBuffer(4);
   private final IntBuffer scissorBox = BufferUtils.createIntBuffer(4);
   private final IntBuffer polygonMode = BufferUtils.createIntBuffer(2);
   private final ByteBuffer colorMask = BufferUtils.createByteBuffer(4);
   private final int[] textures = new int[8];
   private final int[] textures3d = new int[8];
   private final int[] samplers = new int[8];
   private final int[] ubos = new int[8];
   private final int[] ssbos = new int[8];
   private final long[] uboStart = new long[8];
   private final long[] uboSize = new long[8];
   private final long[] ssboStart = new long[8];
   private final long[] ssboSize = new long[8];
   private static final int[] UNPACK = new int[]{3317, 3314, 32878, 3316, 3315, 32877, 3312};
   private final int[] unpackValues = new int[UNPACK.length];
   private int program;
   private int vao;
   private int array;
   private int unpack;
   private int readFbo;
   private int drawFbo;
   private int readBuffer;
   private int drawBufferCount;
   private int indirect;
   private int active;
   private int depthFunc;
   private int srcRGB;
   private int dstRGB;
   private int srcA;
   private int dstA;
   private int eqRGB;
   private int eqA;
   private int ubo;
   private int ssbo;
   private int logicOpMode;
   private final int[] drawBuffers = new int[8];
   private final int[] blendSrcRGBi = new int[8];
   private final int[] blendDstRGBi = new int[8];
   private final int[] blendSrcAi = new int[8];
   private final int[] blendDstAi = new int[8];
   private final int[] blendEqRGBi = new int[8];
   private final int[] blendEqAi = new int[8];
   private final boolean[] blendEnabledi = new boolean[8];
   private boolean depth;
   private boolean blend;
   private boolean cull;
   private boolean scissor;
   private boolean srgb;
   private boolean stencil;
   private boolean discard;
   private boolean depthWrite;
   private boolean depthClamp;
   private boolean polygonOffsetFill;
   private boolean logicOp;
   private boolean hasSamplers;
   private boolean hasSsbo;
   private boolean hasIndependentBlend;
   private float lineWidth;
   private float pointSize;
   private float polygonOffsetFactor;
   private float polygonOffsetUnits;
   private int stencilFrontFunc;
   private int stencilFrontRef;
   private int stencilFrontReadMask;
   private int stencilFrontWriteMask;
   private int stencilFrontFail;
   private int stencilFrontDepthFail;
   private int stencilFrontPass;
   private int stencilBackFunc;
   private int stencilBackRef;
   private int stencilBackReadMask;
   private int stencilBackWriteMask;
   private int stencilBackFail;
   private int stencilBackDepthFail;
   private int stencilBackPass;
   private final int[][] images = new int[4][6];
   private boolean hasTessellation;
   private boolean hasImages;
   private int copyRead;
   private int copyWrite;
   private int patchVertices;
   private int cullMode;
   private int frontFace;

   public void forgetFramebuffer(int id) {
      if (this.readFbo == id) {
         this.readFbo = 0;
      }

      if (this.drawFbo == id) {
         this.drawFbo = 0;
      }

   }

   public void capture() {
      this.hasSamplers = GL.getCapabilities().OpenGL33;
      this.hasSsbo = GL.getCapabilities().OpenGL43;
      this.hasTessellation = GL.getCapabilities().OpenGL40;
      this.hasIndependentBlend = GL.getCapabilities().OpenGL40;
      this.hasImages = GL.getCapabilities().OpenGL42;
      this.copyRead = GL42C.glGetInteger(36662);
      this.copyWrite = GL42C.glGetInteger(36663);
      this.cullMode = GL42C.glGetInteger(2885);
      this.frontFace = GL42C.glGetInteger(2886);
      if (this.hasTessellation) {
         this.patchVertices = GL42C.glGetInteger(36466);
      }

      if (this.hasImages) {
         for(int i = 0; i < 4; ++i) {
            int[] a = this.images[i];
            a[0] = GL42C.glGetIntegeri(36666, i);
            a[1] = GL42C.glGetIntegeri(36667, i);
            a[2] = GL42C.glGetIntegeri(36668, i);
            a[3] = GL42C.glGetIntegeri(36669, i);
            a[4] = GL42C.glGetIntegeri(36670, i);
            a[5] = GL42C.glGetIntegeri(36974, i);
         }
      }

      this.program = GL42C.glGetInteger(35725);
      this.vao = GL42C.glGetInteger(34229);
      this.array = GL42C.glGetInteger(34964);
      this.unpack = GL42C.glGetInteger(35055);
      this.readFbo = GL42C.glGetInteger(36010);
      this.drawFbo = GL42C.glGetInteger(36006);
      this.readBuffer = GL42C.glGetInteger(3074);
      this.drawBufferCount = Math.min(8, GL42C.glGetInteger(34852));

      for(int i = 0; i < this.drawBufferCount; ++i) {
         this.drawBuffers[i] = GL42C.glGetInteger('蠥' + i);
         if (this.hasIndependentBlend) {
            this.blendEnabledi[i] = GL42C.glIsEnabledi(3042, i);
            this.blendSrcRGBi[i] = GL42C.glGetIntegeri(32969, i);
            this.blendDstRGBi[i] = GL42C.glGetIntegeri(32968, i);
            this.blendSrcAi[i] = GL42C.glGetIntegeri(32971, i);
            this.blendDstAi[i] = GL42C.glGetIntegeri(32970, i);
            this.blendEqRGBi[i] = GL42C.glGetIntegeri(32777, i);
            this.blendEqAi[i] = GL42C.glGetIntegeri(34877, i);
         }
      }

      this.indirect = this.hasTessellation ? GL42C.glGetInteger(36675) : 0;
      this.active = GL42C.glGetInteger(34016);
      GL42C.glGetIntegerv(2978, this.viewport);
      GL42C.glGetIntegerv(3088, this.scissorBox);
      GL42C.glGetIntegerv(2880, this.polygonMode);
      GL42C.glGetBooleanv(3107, this.colorMask);
      this.lineWidth = GL42C.glGetFloat(2849);
      this.pointSize = GL42C.glGetFloat(2833);
      this.polygonOffsetFactor = GL42C.glGetFloat(32824);
      this.polygonOffsetUnits = GL42C.glGetFloat(10752);
      this.depth = GL42C.glIsEnabled(2929);
      this.blend = GL42C.glIsEnabled(3042);
      this.cull = GL42C.glIsEnabled(2884);
      this.scissor = GL42C.glIsEnabled(3089);
      this.srgb = GL42C.glIsEnabled(36281);
      this.stencil = GL42C.glIsEnabled(2960);
      this.discard = GL42C.glIsEnabled(35977);
      this.depthClamp = GL42C.glIsEnabled(34383);
      this.polygonOffsetFill = GL42C.glIsEnabled(32823);
      this.logicOp = GL42C.glIsEnabled(3058);
      this.logicOpMode = GL42C.glGetInteger(3056);
      this.depthWrite = GL42C.glGetBoolean(2930);
      this.depthFunc = GL42C.glGetInteger(2932);
      this.srcRGB = GL42C.glGetInteger(32969);
      this.dstRGB = GL42C.glGetInteger(32968);
      this.srcA = GL42C.glGetInteger(32971);
      this.dstA = GL42C.glGetInteger(32970);
      this.eqRGB = GL42C.glGetInteger(32777);
      this.eqA = GL42C.glGetInteger(34877);
      this.stencilFrontFunc = GL42C.glGetInteger(2962);
      this.stencilFrontRef = GL42C.glGetInteger(2967);
      this.stencilFrontReadMask = GL42C.glGetInteger(2963);
      this.stencilFrontWriteMask = GL42C.glGetInteger(2968);
      this.stencilFrontFail = GL42C.glGetInteger(2964);
      this.stencilFrontDepthFail = GL42C.glGetInteger(2965);
      this.stencilFrontPass = GL42C.glGetInteger(2966);
      this.stencilBackFunc = GL42C.glGetInteger(34816);
      this.stencilBackRef = GL42C.glGetInteger(36003);
      this.stencilBackReadMask = GL42C.glGetInteger(36004);
      this.stencilBackWriteMask = GL42C.glGetInteger(36005);
      this.stencilBackFail = GL42C.glGetInteger(34817);
      this.stencilBackDepthFail = GL42C.glGetInteger(34818);
      this.stencilBackPass = GL42C.glGetInteger(34819);

      for(int i = 0; i < 8; ++i) {
         GL42C.glActiveTexture('蓀' + i);
         this.textures[i] = GL42C.glGetInteger(32873);
         this.textures3d[i] = GL42C.glGetInteger(32874);
         if (this.hasSamplers) {
            this.samplers[i] = GL42C.glGetIntegeri(35097, i);
         }
      }

      for(int i = 0; i < UNPACK.length; ++i) {
         this.unpackValues[i] = GL42C.glGetInteger(UNPACK[i]);
      }

      this.ubo = GL42C.glGetInteger(35368);
      if (this.hasSsbo) {
         this.ssbo = GL42C.glGetInteger(37075);
      }

      for(int i = 0; i < 8; ++i) {
         this.ubos[i] = GL42C.glGetIntegeri(35368, i);
         this.uboStart[i] = GL42C.glGetInteger64i(35369, i);
         this.uboSize[i] = GL42C.glGetInteger64i(35370, i);
         if (this.hasSsbo) {
            this.ssbos[i] = GL42C.glGetIntegeri(37075, i);
            this.ssboStart[i] = GL42C.glGetInteger64i(37076, i);
            this.ssboSize[i] = GL42C.glGetInteger64i(37077, i);
         }
      }

   }

   public void prepare() {
      GL42C.glActiveTexture(33984);
      GL42C.glBindBuffer(35052, 0);
      if (this.hasTessellation) {
         GL42C.glBindBuffer(36671, 0);
      }

      for(int option : UNPACK) {
         GL42C.glPixelStorei(option, option == 3317 ? 4 : 0);
      }

      GL42C.glDisable(2884);
      GL42C.glDisable(3089);
      GL42C.glDisable(36281);
      GL42C.glDisable(2960);
      GL42C.glDisable(35977);
      GL42C.glDisable(34383);
      GL42C.glDisable(32823);
      GL42C.glDisable(3058);
      GL42C.glPolygonMode(1032, 6914);
      GL42C.glLineWidth(1.0F);
      GL42C.glPointSize(1.0F);
      GL42C.glColorMask(true, true, true, true);
      GL42C.glBlendEquationSeparate(32774, 32774);
      if (this.hasSamplers) {
         for(int i = 0; i < 8; ++i) {
            GL42C.glBindSampler(i, 0);
         }
      }

   }

   private static void toggle(int cap, boolean value) {
      if (value) {
         GL42C.glEnable(cap);
      } else {
         GL42C.glDisable(cap);
      }

   }

   private static void restoreRange(int target, int index, int id, long offset, long size) {
      if (id != 0 && size > 0L) {
         GL42C.glBindBufferRange(target, index, id, offset, size);
      } else {
         GL42C.glBindBufferBase(target, index, id);
      }

   }

   public void restore() {
      GL42C.glBindBuffer(36662, this.copyRead);
      GL42C.glBindBuffer(36663, this.copyWrite);
      GL42C.glCullFace(this.cullMode);
      GL42C.glFrontFace(this.frontFace);
      if (this.hasTessellation) {
         GL42C.glPatchParameteri(36466, this.patchVertices);
      }

      if (this.hasImages) {
         for(int i = 0; i < 4; ++i) {
            int[] a = this.images[i];
            GL42C.glBindImageTexture(i, a[0], a[1], a[2] != 0, a[3], a[4], a[5]);
         }
      }

      GL42C.glUseProgram(this.program);
      GL42C.glBindVertexArray(this.vao);
      GL42C.glBindBuffer(34962, this.array);
      GL42C.glBindBuffer(35052, this.unpack);
      GL42C.glBindFramebuffer(36008, this.readFbo);
      GL42C.glReadBuffer(this.readBuffer);
      GL42C.glBindFramebuffer(36009, this.drawFbo);
      if (this.drawFbo == 0) {
         GL42C.glDrawBuffer(this.drawBuffers[0]);
      } else {
         IntBuffer db = BufferUtils.createIntBuffer(this.drawBufferCount);

         for(int i = 0; i < this.drawBufferCount; ++i) {
            db.put(this.drawBuffers[i]);
         }

         db.flip();
         GL42C.glDrawBuffers(db);
      }

      if (this.hasTessellation) {
         GL42C.glBindBuffer(36671, this.indirect);
      }

      GL42C.glViewport(this.viewport.get(0), this.viewport.get(1), this.viewport.get(2), this.viewport.get(3));
      GL42C.glScissor(this.scissorBox.get(0), this.scissorBox.get(1), this.scissorBox.get(2), this.scissorBox.get(3));
      GL42C.glPolygonMode(1032, this.polygonMode.get(0));
      GL42C.glLineWidth(this.lineWidth);
      GL42C.glPointSize(this.pointSize);
      GL42C.glPolygonOffset(this.polygonOffsetFactor, this.polygonOffsetUnits);
      GL42C.glLogicOp(this.logicOpMode);
      GL42C.glColorMask(this.colorMask.get(0) != 0, this.colorMask.get(1) != 0, this.colorMask.get(2) != 0, this.colorMask.get(3) != 0);
      toggle(2929, this.depth);
      toggle(3042, this.blend);
      toggle(2884, this.cull);
      toggle(3089, this.scissor);
      toggle(36281, this.srgb);
      toggle(2960, this.stencil);
      toggle(35977, this.discard);
      toggle(34383, this.depthClamp);
      toggle(32823, this.polygonOffsetFill);
      toggle(3058, this.logicOp);
      GL42C.glDepthMask(this.depthWrite);
      GL42C.glDepthFunc(this.depthFunc);
      GL42C.glStencilFuncSeparate(1028, this.stencilFrontFunc, this.stencilFrontRef, this.stencilFrontReadMask);
      GL42C.glStencilMaskSeparate(1028, this.stencilFrontWriteMask);
      GL42C.glStencilOpSeparate(1028, this.stencilFrontFail, this.stencilFrontDepthFail, this.stencilFrontPass);
      GL42C.glStencilFuncSeparate(1029, this.stencilBackFunc, this.stencilBackRef, this.stencilBackReadMask);
      GL42C.glStencilMaskSeparate(1029, this.stencilBackWriteMask);
      GL42C.glStencilOpSeparate(1029, this.stencilBackFail, this.stencilBackDepthFail, this.stencilBackPass);
      GL42C.glBlendFuncSeparate(this.srcRGB, this.dstRGB, this.srcA, this.dstA);
      GL42C.glBlendEquationSeparate(this.eqRGB, this.eqA);
      if (this.hasIndependentBlend) {
         for(int i = 0; i < this.drawBufferCount; ++i) {
            if (this.blendEnabledi[i]) {
               GL42C.glEnablei(3042, i);
            } else {
               GL42C.glDisablei(3042, i);
            }

            GL42C.glBlendFuncSeparatei(i, this.blendSrcRGBi[i], this.blendDstRGBi[i], this.blendSrcAi[i], this.blendDstAi[i]);
            GL42C.glBlendEquationSeparatei(i, this.blendEqRGBi[i], this.blendEqAi[i]);
         }
      }

      for(int i = 0; i < 8; ++i) {
         GL42C.glActiveTexture('蓀' + i);
         GL42C.glBindTexture(3553, this.textures[i]);
         GL42C.glBindTexture(32879, this.textures3d[i]);
         if (this.hasSamplers) {
            GL42C.glBindSampler(i, this.samplers[i]);
         }
      }

      for(int i = 0; i < UNPACK.length; ++i) {
         GL42C.glPixelStorei(UNPACK[i], this.unpackValues[i]);
      }

      GL42C.glActiveTexture(this.active);

      for(int i = 0; i < 8; ++i) {
         restoreRange(35345, i, this.ubos[i], this.uboStart[i], this.uboSize[i]);
         if (this.hasSsbo) {
            restoreRange(37074, i, this.ssbos[i], this.ssboStart[i], this.ssboSize[i]);
         }
      }

      GL42C.glBindBuffer(35345, this.ubo);
      if (this.hasSsbo) {
         GL42C.glBindBuffer(37074, this.ssbo);
      }

   }
}
