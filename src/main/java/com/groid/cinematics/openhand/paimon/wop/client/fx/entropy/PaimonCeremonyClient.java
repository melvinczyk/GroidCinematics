// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx.entropy;

import com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonCameraShakeClient;
import com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonFxCast;
import com.groid.cinematics.openhand.paimon.wop.combat.EncounterState;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonFxS2C;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class PaimonCeremonyClient {
   private static ClientLevel world;
   private static long lastTick = Long.MIN_VALUE;
   private static final Map<UUID, PaimonCeremonyClient.Tracked> active = new LinkedHashMap();
   private static final PaimonAwakeningAfterglow afterglow = new PaimonAwakeningAfterglow();
   public static List<PaimonCeremonyClient.Scene> testScenes;

   private PaimonCeremonyClient() {
   }

   public static boolean active() {
      return testScenes != null ? !testScenes.isEmpty() : !active.isEmpty() || afterglow.active();
   }

   public static List<PaimonCeremonyClient.Scene> scenes() {
      if (testScenes != null) {
         return List.copyOf(testScenes);
      } else {
         Minecraft mc = Minecraft.getInstance();
         float partial = mc.getFrameTime();
         ArrayList<PaimonCeremonyClient.Scene> out = new ArrayList();
         ArrayList<PaimonCeremonyClient.Scene> all = new ArrayList();

         for(PaimonCeremonyClient.Tracked t : active.values()) {
            all.add(t.scene);
         }

         all.addAll(afterglow.snapshot());

         for(PaimonCeremonyClient.Scene s : all) {
            out.add(new PaimonCeremonyClient.Scene(s.id, s.center, s.arena, s.mode, s.age + (double)partial, s.yaw, s.phaseTwo, s.fighting, s.clock + (double)partial));
         }

         return out;
      }
   }

   public static void tick() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != world) {
         clear();
         world = mc.level;
      }

      if (world != null) {
         long now = world.getGameTime();
         if (now != lastTick) {
            lastTick = now;
            afterglow.tick();
            Set<UUID> seen = new HashSet();

            for(Entity entity : world.entitiesForRendering()) {
               if (entity instanceof PaimonEntity) {
                  PaimonEntity boss = (PaimonEntity)entity;
                  int mode = boss.deathCutscene() ? 2 : (boss.state() == EncounterState.REVIVING ? 1 : 0);
                  // GROID: the True Paimon's death is our Ash scene: his own death ceremony (the red orb) is not drawn over it
                  if (mode == 2 && com.groid.cinematics.cinema.client.ClientScenes.running(com.groid.cinematics.openhand.paimon.PaimonScenes.ASH)) mode = 0;
                  // GROID: and his rise is our Apotheosis scene: his own revival ceremony is not drawn over it
                  if (mode == 1 && boss.isTruePaimon()) mode = 0;
                  boolean fighting = boss.isAlive() && boss.state().fighting() && !boss.deathCutscene();
                  if (mode == 0 && !fighting) {
                     afterglow.cancel(boss.getUUID());
                  } else {
                     UUID id = boss.getUUID();
                     seen.add(id);
                     int observed = boss.visualSceneTicks();
                     PaimonCeremonyClient.Tracked old = (PaimonCeremonyClient.Tracked)active.get(id);
                     double age = old != null && old.scene.mode == mode && observed == old.observed ? old.scene.age + 1.0D : (double)observed;
                     PaimonCeremonyClient.Scene scene = new PaimonCeremonyClient.Scene(id, boss.position(), boss.arenaCenter(), mode, age, boss.getYRot(), boss.secondPhase(), fighting, (double)now);
                     afterglow.handoff(old == null ? null : old.scene, scene);
                     if (old == null) {
                        active.put(id, new PaimonCeremonyClient.Tracked(scene, observed));
                     } else {
                        old.scene = scene;
                        old.observed = observed;
                        old.missing = 0;
                     }

                     if (mode != 0 && old != null) {
                        int[] beats = mode == 2 ? new int[]{48, 102, 154, 230} : new int[]{52, 142, 252, 366, 468, 548, 580};

                        for(int beat : beats) {
                           if ((int)age == beat) {
                              PaimonCameraShakeClient.impact(scene.center, mode == 2 && beat == 230 ? 0.9F : (mode == 1 && beat == 580 ? 0.78F : 0.38F));
                           }
                        }
                     }
                  }
               }
            }

            for(Map.Entry<UUID, PaimonCeremonyClient.Tracked> entry : active.entrySet()) {
               if (!seen.contains(entry.getKey())) {
                  PaimonCeremonyClient.Tracked t = (PaimonCeremonyClient.Tracked)entry.getValue();
                  ++t.missing;
                  PaimonCeremonyClient.Scene s = t.scene;
                  if (s.mode == 2) {
                     t.scene = new PaimonCeremonyClient.Scene(s.id, s.center, s.arena, 2, s.age + 1.0D, s.yaw, s.phaseTwo, false, (double)now);
                  }
               }
            }

            active.entrySet().removeIf((e) -> ((PaimonCeremonyClient.Tracked)e.getValue()).scene.mode == 2 ? ((PaimonCeremonyClient.Tracked)e.getValue()).scene.age > 340.0D || ((PaimonCeremonyClient.Tracked)e.getValue()).missing > 100 : ((PaimonCeremonyClient.Tracked)e.getValue()).missing > 2);
         }
      }
   }

   public static void clear() {
      active.clear();
      afterglow.clear();
      lastTick = Long.MIN_VALUE;
   }

   public static record Scene(UUID id, Vec3 center, Vec3 arena, int mode, double age, float yaw, boolean phaseTwo, boolean fighting, double clock) {
      public PaimonFxCast cast(int start, int duration, float radius) {
         return new PaimonFxCast(new PaimonFxS2C(new ResourceLocation("groidcinematics", "fallen_caldera"), 0, this.id, 0, 0, 4, 2, this.center, this.center.add(0.0D, 20.0D, 0.0D), radius, (int)Math.max(0.0D, Math.min((double)duration, this.age - (double)start)), duration, 9900));
      }
   }

   private static final class Tracked {
      PaimonCeremonyClient.Scene scene;
      int observed;
      int missing;

      Tracked(PaimonCeremonyClient.Scene s, int age) {
         this.scene = s;
         this.observed = age;
      }
   }
}
