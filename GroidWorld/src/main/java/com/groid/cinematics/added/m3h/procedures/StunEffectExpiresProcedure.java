package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.entity.ArzurosEntity;
import com.groid.cinematics.added.m3h.entity.NargacugaEntity;
import com.groid.cinematics.added.m3h.entity.RhenokaikaEntity;
import com.groid.cinematics.added.m3h.entity.TetsucabraEntity;
import com.groid.cinematics.added.m3h.entity.UragaanEntity;
import net.minecraft.world.entity.Entity;

public class StunEffectExpiresProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         if (entity instanceof ArzurosEntity) {
            ((ArzurosEntity)entity).setAnimation("empty");
         }

         if (entity instanceof NargacugaEntity) {
            ((NargacugaEntity)entity).setAnimation("empty");
         }

         if (entity instanceof RhenokaikaEntity) {
            ((RhenokaikaEntity)entity).setAnimation("empty");
         }

         if (entity instanceof TetsucabraEntity) {
            ((TetsucabraEntity)entity).setAnimation("empty");
         }

         if (entity instanceof UragaanEntity) {
            ((UragaanEntity)entity).setAnimation("empty");
         }

      }
   }
}
