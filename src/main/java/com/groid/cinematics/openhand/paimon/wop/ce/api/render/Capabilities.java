// Ported 1:1 from "Cosmic Entropy" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.ce.api.render;

public record Capabilities(boolean tessellation, boolean imageLoadStore, boolean compute, boolean independentBlend, boolean indirectDraw, boolean multiDrawIndirect, int maxTextureSize, int maxColorAttachments, int maxVertexAttributes, long maxStorageBlockBytes, int maxUniformBlockBytes, int max3DTextureSize, int maxTextureUnits, int maxImageUnits, int maxStorageBufferBindings, int maxSamples) {
   public Capabilities(boolean tessellation, boolean imageLoadStore, boolean compute, boolean independentBlend, boolean indirectDraw, boolean multiDrawIndirect, int maxTextureSize, int maxColorAttachments, int maxVertexAttributes, long maxStorageBlockBytes, int maxUniformBlockBytes) {
      this(tessellation, imageLoadStore, compute, independentBlend, indirectDraw, multiDrawIndirect, maxTextureSize, maxColorAttachments, maxVertexAttributes, maxStorageBlockBytes, maxUniformBlockBytes, 0, 8, 4, 8, 1);
   }

   public boolean modernGpuPath() {
      return this.compute && this.indirectDraw && this.imageLoadStore;
   }

   public boolean programmableFields() {
      return this.imageLoadStore && this.max3DTextureSize > 0;
   }
}
