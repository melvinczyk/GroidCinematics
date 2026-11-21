package com.groid.cinematics.added.legend.client.fx;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class HerobrineGhosts {
   private static final Map<Integer, List<HerobrineGhosts.Ghost>> BY_ENTITY = new HashMap();

   static void add(int entity, Vec3 at, float[] tint, int life, float strength) {
      long now = now();
      BY_ENTITY.values().removeIf((ghosts) -> {
         ghosts.removeIf((ghost) -> now - ghost.born >= (long)ghost.life);
         return ghosts.isEmpty();
      });
      ((List)BY_ENTITY.computeIfAbsent(entity, (id) -> new ArrayList())).add(new HerobrineGhosts.Ghost(at, tint, now, life, strength));
   }

   public static boolean any(Entity entity) {
      return BY_ENTITY.containsKey(entity.getId());
   }

   public static void forEach(Entity entity, float partialTick, HerobrineGhosts.Drawer drawer) {
      List<HerobrineGhosts.Ghost> ghosts = (List)BY_ENTITY.get(entity.getId());
      if (ghosts != null) {
         long now = now();
         ghosts.removeIf((ghostx) -> now - ghostx.born >= (long)ghostx.life);
         if (ghosts.isEmpty()) {
            BY_ENTITY.remove(entity.getId());
         } else {
            for(HerobrineGhosts.Ghost ghost : ghosts) {
               float t = ((float)(now - ghost.born) + partialTick) / (float)ghost.life;
               float alpha = ghost.strength * (1.0F - t) * (1.0F - t);
               if (alpha > 0.004F) {
                  drawer.draw(ghost.at, ghost.tint, alpha);
               }
            }

         }
      }
   }

   private static long now() {
      Minecraft mc = Minecraft.getInstance();
      return mc.level != null ? mc.level.getGameTime() : 0L;
   }

   private HerobrineGhosts() {
      double var3;   // GROID: the decompiler left out its declaration
      double var2;   // GROID: the decompiler left out its declaration
      double var1;   // GROID: the decompiler left out its declaration
   }

   @FunctionalInterface
   public interface Drawer {
      void draw(Vec3 var1, float[] var2, float var3);
   }

   private static record Ghost(Vec3 at, float[] tint, long born, int life, float strength) {
   }
}
