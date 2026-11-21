package com.groid.cinematics.added.legend.entity.boss;

import net.minecraft.world.entity.LivingEntity;

final class CombatFlow {
   private CombatFlow.Role last = CombatFlow.Role.NONE;
   private boolean landed;
   private LivingEntity aimedAt;

   void start(LivingEntity target) {
      this.aimedAt = target;
      this.landed = false;
   }

   void hit(LivingEntity victim) {
      if (victim != null && victim == this.aimedAt) {
         this.landed = true;
      }

   }

   int finish(CombatFlow.Role role, int base, double dist, double reach) {
      this.last = role;
      float var10000;
      switch (role) {
         case CLOSER:
            var10000 = dist <= reach + 1.5D ? 0.0F : 0.5F;
            break;
         case COMBO:
            var10000 = this.landed && dist <= reach + 1.0D ? 0.6F : (dist > reach + 2.0D ? 0.4F : 0.8F);
            break;
         case STRIKE:
            var10000 = 0.85F;
            break;
         case RANGED:
            var10000 = 1.1F;
            break;
         case HEAVY:
            var10000 = 1.4F;
            break;
         case NONE:
            var10000 = 1.0F;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      float scale = var10000;
      int ticks = Math.round((float)base * scale);
      return Math.max(role == CombatFlow.Role.CLOSER && scale == 0.0F ? 3 : 2, ticks);
   }

   float bias(CombatFlow.Role role, double dist, double reach) {
      boolean close = dist <= reach + 1.5D;
      float var10000;
      switch (this.last) {
         case CLOSER:
            if (close) {
               switch (role) {
                  case COMBO:
                     return 3.0F;
                  case STRIKE:
                     return 2.0F;
                  case RANGED:
                     return 0.4F;
                  default:
                     var10000 = 0.7F;
               }
            } else {
               var10000 = 1.0F;
            }
            break;
         case COMBO:
            if (this.landed && close) {
               switch (role) {
                  case STRIKE:
                     return 2.5F;
                  case HEAVY:
                     return 1.3F;
                  default:
                     var10000 = 1.0F;
               }
            } else if (!close) {
               switch (role) {
                  case CLOSER:
                     return 3.0F;
                  case STRIKE:
                     return 1.5F;
                  default:
                     var10000 = 1.0F;
               }
            } else {
               var10000 = 1.0F;
            }
            break;
         case STRIKE:
            var10000 = this.landed && close ? (role == CombatFlow.Role.COMBO ? 1.5F : 1.0F) : (!close && role == CombatFlow.Role.CLOSER ? 1.5F : 1.0F);
            break;
         case RANGED:
         case HEAVY:
            if (dist > reach + 3.0D) {
               switch (role) {
                  case CLOSER:
                     return 2.5F;
                  case RANGED:
                     return 0.6F;
                  default:
                     var10000 = 1.0F;
               }
            } else {
               var10000 = close && role == CombatFlow.Role.COMBO ? 1.5F : 1.0F;
            }
            break;
         case NONE:
            var10000 = 1.0F;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   int weigh(int weight, CombatFlow.Role role, double dist, double reach) {
      return Math.max(1, Math.round((float)weight * 10.0F * this.bias(role, dist, reach)));
   }

   static enum Role {
      COMBO,
      CLOSER,
      STRIKE,
      RANGED,
      HEAVY,
      NONE;

      // $FF: synthetic method
      private static CombatFlow.Role[] $values() {
         return new CombatFlow.Role[]{COMBO, CLOSER, STRIKE, RANGED, HEAVY, NONE};
      }
   }
}
