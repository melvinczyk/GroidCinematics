package com.groid.cinematics.added.specialmobs.entity.ai;

public interface IAmmoUser {
   default boolean hasAmmo() {
      return true;
   }

   default void consumeAmmo() {
   }
}
