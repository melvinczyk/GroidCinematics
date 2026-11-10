package com.groid.cinematics.added.antarchy.entity.royal.attack;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class RoyalEffectController {
   private final Map<String, RoyalEffectController.Effect> active = new HashMap();

   public void tick() {
      Iterator<Map.Entry<String, RoyalEffectController.Effect>> iterator = this.active.entrySet().iterator();

      while(iterator.hasNext()) {
         Map.Entry<String, RoyalEffectController.Effect> entry = (Map.Entry)iterator.next();
         RoyalEffectController.Effect effect = (RoyalEffectController.Effect)entry.getValue();
         effect.tick().run();
         RoyalEffectController.Effect next = effect.advance();
         if (next.age() >= next.duration()) {
            next.end().run();
            iterator.remove();
         } else {
            entry.setValue(next);
         }
      }

   }

   public void start(String id, int duration, Runnable onStart, Runnable tick, Runnable end) {
      this.stop(id);
      onStart.run();
      this.active.put(id, new RoyalEffectController.Effect(tick, end, Math.max(1, duration), 0));
   }

   public boolean active(String id) {
      return this.active.containsKey(id);
   }

   public void stop(String id) {
      RoyalEffectController.Effect effect = (RoyalEffectController.Effect)this.active.remove(id);
      if (effect != null) {
         effect.end().run();
      }

   }

   public void clear() {
      for(RoyalEffectController.Effect effect : this.active.values()) {
         effect.end().run();
      }

      this.active.clear();
   }

   private static record Effect(Runnable tick, Runnable end, int duration, int age) {
      private RoyalEffectController.Effect advance() {
         return new RoyalEffectController.Effect(this.tick, this.end, this.duration, this.age + 1);
      }
   }
}
