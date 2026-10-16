// Ported 1:1 from "Cosmic Entropy" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.ce.api.render;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public record PipelineState(PipelineState.Depth depth, PipelineState.Cull cull, PipelineState.BlendState blend, PipelineState.BlendColor blendColor, List<PipelineState.AttachmentBlend> attachmentBlends, PipelineState.Stencil stencil, PipelineState.Polygon polygon, PipelineState.ColorMask colorMask, boolean framebufferSrgb, PipelineState.LogicOp logicOp) {
   public static final PipelineState OPAQUE = new PipelineState(PipelineState.Depth.OPAQUE, PipelineState.Cull.BACK, PipelineState.BlendState.OPAQUE, PipelineState.BlendColor.ZERO, List.of(), PipelineState.Stencil.OFF, PipelineState.Polygon.FILL, PipelineState.ColorMask.ALL, false, PipelineState.LogicOp.NONE);
   public static final PipelineState TRANSLUCENT = new PipelineState(PipelineState.Depth.READ_ONLY, PipelineState.Cull.NONE, PipelineState.BlendState.PREMULTIPLIED, PipelineState.BlendColor.ZERO, List.of(), PipelineState.Stencil.OFF, PipelineState.Polygon.FILL, PipelineState.ColorMask.ALL, false, PipelineState.LogicOp.NONE);
   public static final PipelineState ADDITIVE = new PipelineState(PipelineState.Depth.READ_ONLY, PipelineState.Cull.NONE, PipelineState.BlendState.ADDITIVE, PipelineState.BlendColor.ZERO, List.of(), PipelineState.Stencil.OFF, PipelineState.Polygon.FILL, PipelineState.ColorMask.ALL, false, PipelineState.LogicOp.NONE);
   public static final PipelineState FULLSCREEN = new PipelineState(PipelineState.Depth.OFF, PipelineState.Cull.NONE, PipelineState.BlendState.OPAQUE, PipelineState.BlendColor.ZERO, List.of(), PipelineState.Stencil.OFF, PipelineState.Polygon.FILL, PipelineState.ColorMask.ALL, false, PipelineState.LogicOp.NONE);
   public static final PipelineState WEIGHTED_OIT = new PipelineState(PipelineState.Depth.READ_ONLY, PipelineState.Cull.NONE, PipelineState.BlendState.OPAQUE, PipelineState.BlendColor.ZERO, List.of(new PipelineState.AttachmentBlend(0, new PipelineState.BlendState(true, PipelineState.Equation.ADD, PipelineState.Equation.ADD, PipelineState.Factor.ONE, PipelineState.Factor.ONE, PipelineState.Factor.ONE, PipelineState.Factor.ONE)), new PipelineState.AttachmentBlend(1, new PipelineState.BlendState(true, PipelineState.Equation.ADD, PipelineState.Equation.ADD, PipelineState.Factor.ZERO, PipelineState.Factor.ONE_MINUS_SRC_COLOR, PipelineState.Factor.ZERO, PipelineState.Factor.ONE_MINUS_SRC_ALPHA))), PipelineState.Stencil.OFF, PipelineState.Polygon.FILL, PipelineState.ColorMask.ALL, false, PipelineState.LogicOp.NONE);

   public PipelineState(PipelineState.Depth depth, PipelineState.Cull cull, PipelineState.BlendState blend, PipelineState.BlendColor blendColor, List<PipelineState.AttachmentBlend> attachmentBlends, PipelineState.Stencil stencil, PipelineState.Polygon polygon, PipelineState.ColorMask colorMask, boolean framebufferSrgb, PipelineState.LogicOp logicOp) {
      Objects.requireNonNull(depth);
      Objects.requireNonNull(cull);
      Objects.requireNonNull(blend);
      Objects.requireNonNull(blendColor);
      attachmentBlends = List.copyOf(attachmentBlends);
      Objects.requireNonNull(stencil);
      Objects.requireNonNull(polygon);
      Objects.requireNonNull(colorMask);
      Objects.requireNonNull(logicOp);
      Set<Integer> seen = new HashSet();

      for(PipelineState.AttachmentBlend a : attachmentBlends) {
         if (!seen.add(a.attachment())) {
            throw new IllegalArgumentException("Duplicate per-attachment blend");
         }
      }

      if (logicOp == PipelineState.LogicOp.NONE || !blend.enabled() && !attachmentBlends.stream().anyMatch((ax) -> ax.state().enabled())) {
         this.depth = depth;
         this.cull = cull;
         this.blend = blend;
         this.blendColor = blendColor;
         this.attachmentBlends = attachmentBlends;
         this.stencil = stencil;
         this.polygon = polygon;
         this.colorMask = colorMask;
         this.framebufferSrgb = framebufferSrgb;
         this.logicOp = logicOp;
      } else {
         throw new IllegalArgumentException("Color logic operations and blending cannot be enabled together");
      }
   }

   public PipelineState withDepth(PipelineState.Depth value) {
      return new PipelineState(value, this.cull, this.blend, this.blendColor, this.attachmentBlends, this.stencil, this.polygon, this.colorMask, this.framebufferSrgb, this.logicOp);
   }

   public PipelineState withCull(PipelineState.Cull value) {
      return new PipelineState(this.depth, value, this.blend, this.blendColor, this.attachmentBlends, this.stencil, this.polygon, this.colorMask, this.framebufferSrgb, this.logicOp);
   }

   public PipelineState withBlend(PipelineState.BlendState value) {
      return new PipelineState(this.depth, this.cull, value, this.blendColor, List.of(), this.stencil, this.polygon, this.colorMask, this.framebufferSrgb, this.logicOp);
   }

   public PipelineState withBlendColor(PipelineState.BlendColor value) {
      return new PipelineState(this.depth, this.cull, this.blend, value, this.attachmentBlends, this.stencil, this.polygon, this.colorMask, this.framebufferSrgb, this.logicOp);
   }

   public PipelineState withAttachmentBlends(List<PipelineState.AttachmentBlend> value) {
      return new PipelineState(this.depth, this.cull, this.blend, this.blendColor, value, this.stencil, this.polygon, this.colorMask, this.framebufferSrgb, this.logicOp);
   }

   public PipelineState withStencil(PipelineState.Stencil value) {
      return new PipelineState(this.depth, this.cull, this.blend, this.blendColor, this.attachmentBlends, value, this.polygon, this.colorMask, this.framebufferSrgb, this.logicOp);
   }

   public PipelineState withPolygon(PipelineState.Polygon value) {
      return new PipelineState(this.depth, this.cull, this.blend, this.blendColor, this.attachmentBlends, this.stencil, value, this.colorMask, this.framebufferSrgb, this.logicOp);
   }

   public PipelineState withColorMask(PipelineState.ColorMask value) {
      return new PipelineState(this.depth, this.cull, this.blend, this.blendColor, this.attachmentBlends, this.stencil, this.polygon, value, this.framebufferSrgb, this.logicOp);
   }

   public PipelineState withSrgb(boolean value) {
      return new PipelineState(this.depth, this.cull, this.blend, this.blendColor, this.attachmentBlends, this.stencil, this.polygon, this.colorMask, value, this.logicOp);
   }

   public PipelineState withLogicOp(PipelineState.LogicOp value) {
      return new PipelineState(this.depth, this.cull, this.blend, this.blendColor, this.attachmentBlends, this.stencil, this.polygon, this.colorMask, this.framebufferSrgb, value);
   }

   public static record AttachmentBlend(int attachment, PipelineState.BlendState state) {
      public AttachmentBlend(int attachment, PipelineState.BlendState state) {
         if (attachment >= 0 && attachment <= 7) {
            Objects.requireNonNull(state);
            this.attachment = attachment;
            this.state = state;
         } else {
            throw new IllegalArgumentException("Blend attachment 0..7");
         }
      }
   }

   public static record BlendColor(float red, float green, float blue, float alpha) {
      public static final PipelineState.BlendColor ZERO = new PipelineState.BlendColor(0.0F, 0.0F, 0.0F, 0.0F);

      public BlendColor(float red, float green, float blue, float alpha) {
         if (Float.isFinite(red) && Float.isFinite(green) && Float.isFinite(blue) && Float.isFinite(alpha)) {
            this.red = red;
            this.green = green;
            this.blue = blue;
            this.alpha = alpha;
         } else {
            throw new IllegalArgumentException("Blend color");
         }
      }
   }

   public static record BlendState(boolean enabled, PipelineState.Equation rgbEquation, PipelineState.Equation alphaEquation, PipelineState.Factor srcRgb, PipelineState.Factor dstRgb, PipelineState.Factor srcAlpha, PipelineState.Factor dstAlpha) {
      public static final PipelineState.BlendState OPAQUE = new PipelineState.BlendState(false, PipelineState.Equation.ADD, PipelineState.Equation.ADD, PipelineState.Factor.ONE, PipelineState.Factor.ZERO, PipelineState.Factor.ONE, PipelineState.Factor.ZERO);
      public static final PipelineState.BlendState PREMULTIPLIED = new PipelineState.BlendState(true, PipelineState.Equation.ADD, PipelineState.Equation.ADD, PipelineState.Factor.ONE, PipelineState.Factor.ONE_MINUS_SRC_ALPHA, PipelineState.Factor.ONE, PipelineState.Factor.ONE_MINUS_SRC_ALPHA);
      public static final PipelineState.BlendState ADDITIVE = new PipelineState.BlendState(true, PipelineState.Equation.ADD, PipelineState.Equation.ADD, PipelineState.Factor.ONE, PipelineState.Factor.ONE, PipelineState.Factor.ONE, PipelineState.Factor.ONE);
      public static final PipelineState.BlendState MULTIPLY = new PipelineState.BlendState(true, PipelineState.Equation.ADD, PipelineState.Equation.ADD, PipelineState.Factor.DST_COLOR, PipelineState.Factor.ZERO, PipelineState.Factor.ONE, PipelineState.Factor.ONE_MINUS_SRC_ALPHA);
      public static final PipelineState.BlendState SCREEN = new PipelineState.BlendState(true, PipelineState.Equation.ADD, PipelineState.Equation.ADD, PipelineState.Factor.ONE, PipelineState.Factor.ONE_MINUS_SRC_COLOR, PipelineState.Factor.ONE, PipelineState.Factor.ONE_MINUS_SRC_ALPHA);

      public BlendState {
         Objects.requireNonNull(rgbEquation);
         Objects.requireNonNull(alphaEquation);
         Objects.requireNonNull(srcRgb);
         Objects.requireNonNull(dstRgb);
         Objects.requireNonNull(srcAlpha);
         Objects.requireNonNull(dstAlpha);
      }

      public static PipelineState.BlendState min() {
         return new PipelineState.BlendState(true, PipelineState.Equation.MIN, PipelineState.Equation.MIN, PipelineState.Factor.ONE, PipelineState.Factor.ONE, PipelineState.Factor.ONE, PipelineState.Factor.ONE);
      }

      public static PipelineState.BlendState max() {
         return new PipelineState.BlendState(true, PipelineState.Equation.MAX, PipelineState.Equation.MAX, PipelineState.Factor.ONE, PipelineState.Factor.ONE, PipelineState.Factor.ONE, PipelineState.Factor.ONE);
      }
   }

   public static record ColorMask(boolean red, boolean green, boolean blue, boolean alpha) {
      public static final PipelineState.ColorMask ALL = new PipelineState.ColorMask(true, true, true, true);
      public static final PipelineState.ColorMask NONE = new PipelineState.ColorMask(false, false, false, false);
      public static final PipelineState.ColorMask RGB = new PipelineState.ColorMask(true, true, true, false);
   }

   public static enum Compare {
      NEVER,
      LESS,
      EQUAL,
      LEQUAL,
      GREATER,
      NOTEQUAL,
      GEQUAL,
      ALWAYS;

      // $FF: synthetic method
      private static PipelineState.Compare[] $values() {
         return new PipelineState.Compare[]{NEVER, LESS, EQUAL, LEQUAL, GREATER, NOTEQUAL, GEQUAL, ALWAYS};
      }
   }

   public static record Cull(PipelineState.CullMode mode, PipelineState.FrontFace frontFace) {
      public static final PipelineState.Cull BACK = new PipelineState.Cull(PipelineState.CullMode.BACK, PipelineState.FrontFace.CCW);
      public static final PipelineState.Cull NONE = new PipelineState.Cull(PipelineState.CullMode.NONE, PipelineState.FrontFace.CCW);

      public Cull {
         Objects.requireNonNull(mode);
         Objects.requireNonNull(frontFace);
      }
   }

   public static enum CullMode {
      NONE,
      FRONT,
      BACK,
      FRONT_AND_BACK;

      // $FF: synthetic method
      private static PipelineState.CullMode[] $values() {
         return new PipelineState.CullMode[]{NONE, FRONT, BACK, FRONT_AND_BACK};
      }
   }

   public static record Depth(boolean test, boolean write, PipelineState.Compare function, boolean clamp, boolean polygonOffset, float offsetFactor, float offsetUnits) {
      public static final PipelineState.Depth OPAQUE = new PipelineState.Depth(true, true, PipelineState.Compare.LEQUAL, false, false, 0.0F, 0.0F);
      public static final PipelineState.Depth READ_ONLY = new PipelineState.Depth(true, false, PipelineState.Compare.LEQUAL, false, false, 0.0F, 0.0F);
      public static final PipelineState.Depth OFF = new PipelineState.Depth(false, false, PipelineState.Compare.ALWAYS, false, false, 0.0F, 0.0F);

      public Depth(boolean test, boolean write, PipelineState.Compare function, boolean clamp, boolean polygonOffset, float offsetFactor, float offsetUnits) {
         Objects.requireNonNull(function);
         if (Float.isFinite(offsetFactor) && Float.isFinite(offsetUnits)) {
            this.test = test;
            this.write = write;
            this.function = function;
            this.clamp = clamp;
            this.polygonOffset = polygonOffset;
            this.offsetFactor = offsetFactor;
            this.offsetUnits = offsetUnits;
         } else {
            throw new IllegalArgumentException("Depth bias");
         }
      }

      public PipelineState.Depth withBias(float factor, float units) {
         return new PipelineState.Depth(this.test, this.write, this.function, this.clamp, true, factor, units);
      }

      public PipelineState.Depth withClamp(boolean value) {
         return new PipelineState.Depth(this.test, this.write, this.function, value, this.polygonOffset, this.offsetFactor, this.offsetUnits);
      }
   }

   public static enum Equation {
      ADD,
      SUBTRACT,
      REVERSE_SUBTRACT,
      MIN,
      MAX;

      // $FF: synthetic method
      private static PipelineState.Equation[] $values() {
         return new PipelineState.Equation[]{ADD, SUBTRACT, REVERSE_SUBTRACT, MIN, MAX};
      }
   }

   public static enum Factor {
      ZERO,
      ONE,
      SRC_COLOR,
      ONE_MINUS_SRC_COLOR,
      DST_COLOR,
      ONE_MINUS_DST_COLOR,
      SRC_ALPHA,
      ONE_MINUS_SRC_ALPHA,
      DST_ALPHA,
      ONE_MINUS_DST_ALPHA,
      CONSTANT_COLOR,
      ONE_MINUS_CONSTANT_COLOR,
      CONSTANT_ALPHA,
      ONE_MINUS_CONSTANT_ALPHA,
      SRC_ALPHA_SATURATE;

      // $FF: synthetic method
      private static PipelineState.Factor[] $values() {
         return new PipelineState.Factor[]{ZERO, ONE, SRC_COLOR, ONE_MINUS_SRC_COLOR, DST_COLOR, ONE_MINUS_DST_COLOR, SRC_ALPHA, ONE_MINUS_SRC_ALPHA, DST_ALPHA, ONE_MINUS_DST_ALPHA, CONSTANT_COLOR, ONE_MINUS_CONSTANT_COLOR, CONSTANT_ALPHA, ONE_MINUS_CONSTANT_ALPHA, SRC_ALPHA_SATURATE};
      }
   }

   public static enum FrontFace {
      CCW,
      CW;

      // $FF: synthetic method
      private static PipelineState.FrontFace[] $values() {
         return new PipelineState.FrontFace[]{CCW, CW};
      }
   }

   public static enum LogicOp {
      NONE,
      CLEAR,
      SET,
      COPY,
      COPY_INVERTED,
      NOOP,
      INVERT,
      AND,
      NAND,
      OR,
      NOR,
      XOR,
      EQUIV,
      AND_REVERSE,
      AND_INVERTED,
      OR_REVERSE,
      OR_INVERTED;

      // $FF: synthetic method
      private static PipelineState.LogicOp[] $values() {
         return new PipelineState.LogicOp[]{NONE, CLEAR, SET, COPY, COPY_INVERTED, NOOP, INVERT, AND, NAND, OR, NOR, XOR, EQUIV, AND_REVERSE, AND_INVERTED, OR_REVERSE, OR_INVERTED};
      }
   }

   public static record Polygon(PipelineState.PolygonMode front, PipelineState.PolygonMode back, float lineWidth, float pointSize) {
      public static final PipelineState.Polygon FILL = new PipelineState.Polygon(PipelineState.PolygonMode.FILL, PipelineState.PolygonMode.FILL, 1.0F, 1.0F);

      public Polygon {
         Objects.requireNonNull(front);
         Objects.requireNonNull(back);
         if (Float.isFinite(lineWidth) && Float.isFinite(pointSize) && !(lineWidth <= 0.0F) && !(pointSize <= 0.0F)) {
            if (front != back) {
               throw new IllegalArgumentException("OpenGL core supports one polygon mode for FRONT_AND_BACK");
            }
         } else {
            throw new IllegalArgumentException("Line/point size");
         }
      }

      public static PipelineState.Polygon wire(float width) {
         return new PipelineState.Polygon(PipelineState.PolygonMode.LINE, PipelineState.PolygonMode.LINE, width, 1.0F);
      }

      public static PipelineState.Polygon points(float size) {
         return new PipelineState.Polygon(PipelineState.PolygonMode.POINT, PipelineState.PolygonMode.POINT, 1.0F, size);
      }
   }

   public static enum PolygonMode {
      FILL,
      LINE,
      POINT;

      // $FF: synthetic method
      private static PipelineState.PolygonMode[] $values() {
         return new PipelineState.PolygonMode[]{FILL, LINE, POINT};
      }
   }

   public static record Stencil(boolean enabled, PipelineState.StencilFace front, PipelineState.StencilFace back) {
      public static final PipelineState.Stencil OFF = new PipelineState.Stencil(false, PipelineState.StencilFace.KEEP, PipelineState.StencilFace.KEEP);

      public Stencil {
         Objects.requireNonNull(front);
         Objects.requireNonNull(back);
      }

      public static PipelineState.Stencil both(PipelineState.StencilFace face) {
         return new PipelineState.Stencil(true, face, face);
      }
   }

   public static record StencilFace(PipelineState.Compare function, int reference, int readMask, int writeMask, PipelineState.StencilOp stencilFail, PipelineState.StencilOp depthFail, PipelineState.StencilOp pass) {
      public static final PipelineState.StencilFace KEEP = new PipelineState.StencilFace(PipelineState.Compare.ALWAYS, 0, 255, 255, PipelineState.StencilOp.KEEP, PipelineState.StencilOp.KEEP, PipelineState.StencilOp.KEEP);

      public StencilFace {
         Objects.requireNonNull(function);
         Objects.requireNonNull(stencilFail);
         Objects.requireNonNull(depthFail);
         Objects.requireNonNull(pass);
      }

      public static PipelineState.StencilFace write(int reference) {
         return new PipelineState.StencilFace(PipelineState.Compare.ALWAYS, reference, 255, 255, PipelineState.StencilOp.KEEP, PipelineState.StencilOp.KEEP, PipelineState.StencilOp.REPLACE);
      }

      public static PipelineState.StencilFace testEqual(int reference) {
         return new PipelineState.StencilFace(PipelineState.Compare.EQUAL, reference, 255, 0, PipelineState.StencilOp.KEEP, PipelineState.StencilOp.KEEP, PipelineState.StencilOp.KEEP);
      }
   }

   public static enum StencilOp {
      KEEP,
      ZERO,
      REPLACE,
      INCR,
      INCR_WRAP,
      DECR,
      DECR_WRAP,
      INVERT;

      // $FF: synthetic method
      private static PipelineState.StencilOp[] $values() {
         return new PipelineState.StencilOp[]{KEEP, ZERO, REPLACE, INCR, INCR_WRAP, DECR, DECR_WRAP, INVERT};
      }
   }
}
