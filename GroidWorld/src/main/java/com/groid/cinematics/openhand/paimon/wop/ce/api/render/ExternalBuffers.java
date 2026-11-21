// Ported 1:1 from "Cosmic Entropy" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.ce.api.render;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class ExternalBuffers {
   private static final ArrayList<ExternalBuffers.ProviderEntry> PROVIDERS = new ArrayList();
   private static long revision;

   public static synchronized long revision() {
      return revision;
   }

   public static ExternalBuffers.BufferView resolve(String id) {
      RenderGraph.id(id);
      List<ExternalBuffers.ProviderEntry> snapshot;
      synchronized(ExternalBuffers.class) {
         snapshot = List.copyOf(PROVIDERS);
      }

      for(ExternalBuffers.ProviderEntry e : snapshot) {
         try {
            ExternalBuffers.BufferView v = e.provider().resolve(id);
            if (v != null) {
               return v;
            }
         } catch (Throwable var5) {
         }
      }

      return null;
   }

   public static void declare(RenderGraph.Builder graph, String id, int minBytes, ExternalBuffers.Kind kind) {
      RenderGraph.id(id);
      graph.resource(id, new RenderGraph.ExternalBuffer(minBytes, kind));
   }

   private ExternalBuffers() {
   }

   public static record BufferView(int buffer, int bytes, ExternalBuffers.Kind kind) {
      public BufferView(int buffer, int bytes, ExternalBuffers.Kind kind) {
         if (buffer > 0 && bytes >= 1) {
            Objects.requireNonNull(kind);
            this.buffer = buffer;
            this.bytes = bytes;
            this.kind = kind;
         } else {
            throw new IllegalArgumentException("External buffer view");
         }
      }
   }

   public static enum Kind {
      GENERIC,
      UNIFORM,
      STORAGE,
      VERTEX,
      INDEX,
      INDIRECT;

      // $FF: synthetic method
      private static ExternalBuffers.Kind[] $values() {
         return new ExternalBuffers.Kind[]{GENERIC, UNIFORM, STORAGE, VERTEX, INDEX, INDIRECT};
      }
   }

   @FunctionalInterface
   public interface Provider {
      ExternalBuffers.BufferView resolve(String var1);
   }

   public static record ProviderEntry(String id, int priority, ExternalBuffers.Provider provider) {
   }
}
