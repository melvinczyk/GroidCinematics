package com.groid.cinematics.added.monsterexpansion.client;

public enum ShakeEasing {
   CONSTANT {
      public float apply(float progress) {
         return 1.0F;
      }
   },
   EASE_OUT_LINEAR {
      public float apply(float progress) {
         return 1.0F - progress;
      }
   },
   EASE_IN_LINEAR {
      public float apply(float progress) {
         return progress;
      }
   },
   EASE_IN_OUT {
      public float apply(float progress) {
         return 1.0F - Math.abs(progress * 2.0F - 1.0F);
      }
   },
   EASE_OUT_QUAD {
      public float apply(float progress) {
         float inv = 1.0F - progress;
         return inv * inv;
      }
   },
   EASE_IN_QUAD {
      public float apply(float progress) {
         return progress * progress;
      }
   },
   IMPACT {
      public float apply(float progress) {
         return (float)Math.pow((double)(1.0F - progress), 3.0D);
      }
   };

   private ShakeEasing() {
   }

   public abstract float apply(float var1);
}
