// Ported from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.finish.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import java.util.HashMap;
import java.util.Map;

public final class FinishRenderBuffers {
   private static final ThreadLocal<Map<String, BufferBuilder>> BUFFERS = ThreadLocal.withInitial(HashMap::new);

   private FinishRenderBuffers() {
   }

   public static BufferBuilder get(String owner) {
      return (BufferBuilder)((Map)BUFFERS.get()).computeIfAbsent(owner, (ignored) -> new BufferBuilder(2048));
   }

   public static void discardEmptyOrUnused(BufferBuilder builder) {
      BufferBuilder.RenderedBuffer batch = builder.endOrDiscardIfEmpty();
      if (batch != null) {
         batch.release();
      }

   }
}
