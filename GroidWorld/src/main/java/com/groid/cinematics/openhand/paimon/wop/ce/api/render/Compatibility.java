// Ported 1:1 from "Cosmic Entropy" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.ce.api.render;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class Compatibility {
   private static volatile Compatibility.Snapshot snapshot = new Compatibility.Snapshot(Compatibility.Mode.NATIVE, false, false, false, false, false, Set.of("vanilla"), defaultStages(), Set.of(), "platform not initialized");

   private static Map<RenderStage, Compatibility.StagePrecision> defaultStages() {
      EnumMap<RenderStage, Compatibility.StagePrecision> m = new EnumMap(RenderStage.class);

      for(RenderStage s : RenderStage.values()) {
         m.put(s, Compatibility.StagePrecision.UNAVAILABLE);
      }

      m.put(RenderStage.FINAL, Compatibility.StagePrecision.EXACT);
      return m;
   }

   public static Compatibility.Snapshot snapshot() {
      return snapshot;
   }

   public static Compatibility.StagePrecision stagePrecision(RenderStage stage) {
      return (Compatibility.StagePrecision)snapshot.stages().getOrDefault(stage, Compatibility.StagePrecision.UNAVAILABLE);
   }

   public static void update(Compatibility.Snapshot next) {
      snapshot = (Compatibility.Snapshot)Objects.requireNonNull(next);
   }

   private Compatibility() {
   }

   public static enum Mode {
      NATIVE,
      COOPERATIVE,
      PASSIVE_POST,
      DISABLED;

      // $FF: synthetic method
      private static Compatibility.Mode[] $values() {
         return new Compatibility.Mode[]{NATIVE, COOPERATIVE, PASSIVE_POST, DISABLED};
      }
   }

   public static enum Policy {
      SAFE,
      COOPERATIVE,
      VANILLA_ONLY;

      // $FF: synthetic method
      private static Compatibility.Policy[] $values() {
         return new Compatibility.Policy[]{SAFE, COOPERATIVE, VANILLA_ONLY};
      }
   }

   public static record Snapshot(Compatibility.Mode mode, boolean irisPresent, boolean shaderPackActive, boolean veilPresent, boolean sodiumPresent, boolean embeddiumPresent, Set<String> renderers, Map<RenderStage, Compatibility.StagePrecision> stages, Set<String> externalAttachments, String note) {
      public Snapshot {
         Objects.requireNonNull(mode);
         renderers = Set.copyOf(renderers);
         stages = Map.copyOf(stages);
         externalAttachments = Set.copyOf(externalAttachments);
         note = note == null ? "" : note;
      }

      public boolean allows(RenderStage stage, Compatibility.Policy policy) {
         if (this.mode != Compatibility.Mode.DISABLED && this.stages.getOrDefault(stage, Compatibility.StagePrecision.UNAVAILABLE) != Compatibility.StagePrecision.UNAVAILABLE) {
            if (policy != Compatibility.Policy.VANILLA_ONLY || !this.shaderPackActive && !this.renderers.stream().anyMatch((r) -> !r.equals("minecraft"))) {
               if (!this.shaderPackActive) {
                  return true;
               } else {
                  return stage == RenderStage.FINAL && policy == Compatibility.Policy.SAFE;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }

      public boolean hasAttachment(String id) {
         return this.externalAttachments.contains(id);
      }

      public Compatibility.StagePrecision stagePrecision(RenderStage stage) {
         return (Compatibility.StagePrecision)this.stages.getOrDefault(stage, Compatibility.StagePrecision.UNAVAILABLE);
      }
   }

   public static enum StagePrecision {
      EXACT,
      SAFE_EMULATION,
      UNAVAILABLE;

      // $FF: synthetic method
      private static Compatibility.StagePrecision[] $values() {
         return new Compatibility.StagePrecision[]{EXACT, SAFE_EMULATION, UNAVAILABLE};
      }
   }
}
