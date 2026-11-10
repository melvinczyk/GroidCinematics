package com.groid.cinematics.added.soulslike.cinder.script;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

public final class FightScores {
   private static final Map<Entity, Object2IntOpenHashMap<String>> SCORES = new WeakHashMap();
   private static final Set<String> FIGHTER = Set.of("boss_target", "in_boss_fight", "boss_damage_hitbox", "slb_mob_fighter");
   private static final ThreadLocal<Entity> ACTING = new ThreadLocal();

   private FightScores() {
   }

   public static void act(Entity boss, Runnable body) {
      Entity before = (Entity)ACTING.get();
      ACTING.set(boss);

      try {
         body.run();
      } finally {
         ACTING.set(before);
      }

   }

   public static <T> T call(Entity boss, Supplier<T> body) {
      Entity before = (Entity)ACTING.get();
      ACTING.set(boss);

      Object var3;
      try {
         var3 = body.get();
      } finally {
         ACTING.set(before);
      }

      return (T)var3;
   }

   public static int actingFight() {
      Object var1 = ACTING.get();
      int var10000;
      if (var1 instanceof FightScores.Fight f) {
         var10000 = f.fightId();
      } else {
         var10000 = 0;
      }

      return var10000;
   }

   private static String key(Entity e, String objective) {
      Entity acting = (Entity)ACTING.get();
      if (acting != e && acting instanceof FightScores.Fight a) {
         if (e instanceof FightScores.Fight b) {
            if (a.fightId() != b.fightId() && FIGHTER.contains(objective)) {
               return "vs" + a.fightId() + "." + objective;
            }
         }
      }

      return objective;
   }

   private static Object2IntOpenHashMap<String> of(Entity e) {
      return (Object2IntOpenHashMap)SCORES.computeIfAbsent(e, (k) -> new Object2IntOpenHashMap());
   }

   public static int get(Entity e, String objective) {
      Object2IntOpenHashMap<String> map = (Object2IntOpenHashMap)SCORES.get(e);
      return map == null ? 0 : map.getInt(key(e, objective));
   }

   public static boolean has(Entity e, String objective) {
      Object2IntOpenHashMap<String> map = (Object2IntOpenHashMap)SCORES.get(e);
      return map != null && map.containsKey(key(e, objective));
   }

   public static void set(Entity e, String objective, int value) {
      of(e).put(key(e, objective), value);
   }

   public static void add(Entity e, String objective, int delta) {
      of(e).addTo(key(e, objective), delta);
   }

   public static boolean hasTag(Entity e, String tag) {
      return e.getTags().contains(tag);
   }

   public static void clear(Entity e) {
      SCORES.remove(e);
   }

   public static CompoundTag save(Entity e) {
      CompoundTag tag = new CompoundTag();
      Object2IntOpenHashMap<String> map = (Object2IntOpenHashMap)SCORES.get(e);
      if (map != null) {
         map.object2IntEntrySet().forEach((en) -> tag.putInt((String)en.getKey(), en.getIntValue()));
      }

      return tag;
   }

   public static void load(Entity e, CompoundTag tag) {
      Object2IntOpenHashMap<String> map = of(e);
      map.clear();

      for(String key : tag.getAllKeys()) {
         map.put(key, tag.getInt(key));
      }

   }

   public interface Fight {
      int fightId();
   }
}
