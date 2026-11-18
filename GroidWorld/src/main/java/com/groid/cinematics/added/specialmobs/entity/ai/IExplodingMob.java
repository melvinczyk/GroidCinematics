package com.groid.cinematics.added.specialmobs.entity.ai;

public interface IExplodingMob {
   void setSwellDir(int var1);

   int getSwellDir();

   default double getExtraRange() {
      return 0.0D;
   }
}
