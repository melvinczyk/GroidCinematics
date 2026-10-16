// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonFxS2C;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonNetwork;
import com.groid.cinematics.openhand.paimon.wop.realm.PersistentPaimonCombat;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public final class PaimonEffects {
   public static final int TELL = 0;
   public static final int ACTIVE = 1;
   public static final int IMPACT = 2;
   public static final int FOLLOW = 3;
   public static final int SPECIAL = 4;
   public static final int WAVE = 5;
   private final PaimonEntity boss;
   private final Map<Integer, PaimonEffects.Effect> effects = new LinkedHashMap();
   private int serial;

   public PaimonEffects(PaimonEntity boss) {
      this.boss = boss;
   }

   public int add(MoveId move, int cue, Vec3 from, Vec3 to, float radius, int duration, int seed) {
      PaimonEffects.Effect effect = new PaimonEffects.Effect(++this.serial, move.ordinal(), cue, from, to, radius, Math.max(1, duration), seed);
      this.effects.put(effect.id, effect);
      PaimonNetwork.tracking(this.boss, this.packet(effect, 0));
      return effect.id;
   }

   public void move(int id, Vec3 from, Vec3 to) {
      PaimonEffects.Effect effect = (PaimonEffects.Effect)this.effects.get(id);
      if (effect != null) {
         effect.from = from;
         effect.to = to;
      }

   }

   public void remove(int id) {
      PaimonEffects.Effect effect = (PaimonEffects.Effect)this.effects.remove(id);
      if (effect != null) {
         PaimonNetwork.tracking(this.boss, this.packet(effect, 1));
      }

   }

   public void tick() {
      Iterator<PaimonEffects.Effect> it = this.effects.values().iterator();

      while(it.hasNext()) {
         PaimonEffects.Effect e = (PaimonEffects.Effect)it.next();
         ++e.age;
         if (e.age > e.duration) {
            PaimonNetwork.tracking(this.boss, this.packet(e, 1));
            it.remove();
         } else if (e.cue == 3 || e.age % 4 == 0) {
            PaimonNetwork.tracking(this.boss, this.packet(e, 0));
         }
      }

   }

   public void clear() {
      PersistentPaimonCombat.clear(this.boss);
      this.effects.clear();
      PaimonEffects.Effect empty = new PaimonEffects.Effect(0, 0, 0, this.boss.position(), this.boss.position(), 0.0F, 1, 0);
      PaimonNetwork.tracking(this.boss, this.packet(empty, 2));
   }

   public void sync(ServerPlayer player) {
      for(PaimonEffects.Effect e : this.effects.values()) {
         PaimonNetwork.send(player, this.packet(e, 0));
      }

   }

   private PaimonFxS2C packet(PaimonEffects.Effect e, int operation) {
      return new PaimonFxS2C(this.boss.level().dimension().location(), this.boss.getId(), this.boss.getUUID(), e.id, operation, e.move, e.cue, e.from, e.to, e.radius, e.age, e.duration, e.seed);
   }

   private static final class Effect {
      final int id;
      final int move;
      final int cue;
      final int duration;
      final int seed;
      final float radius;
      Vec3 from;
      Vec3 to;
      int age;

      Effect(int id, int move, int cue, Vec3 from, Vec3 to, float radius, int duration, int seed) {
         this.id = id;
         this.move = move;
         this.cue = cue;
         this.from = from;
         this.to = to;
         this.radius = radius;
         this.duration = duration;
         this.seed = seed;
      }
   }
}
