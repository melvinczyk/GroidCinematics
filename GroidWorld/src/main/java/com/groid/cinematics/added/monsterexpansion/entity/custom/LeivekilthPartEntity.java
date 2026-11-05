package com.groid.cinematics.added.monsterexpansion.entity.custom;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import com.groid.cinematics.added.monsterexpansion.entity.ModEntities;

public class LeivekilthPartEntity extends LargeMonsterPartEntity<LeivekilthEntity> {
   public LeivekilthPartEntity(EntityType<? extends LivingEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public LeivekilthPartEntity(LeivekilthEntity parent, float width, float height) {
      super((EntityType)ModEntities.LEIVEKILTH_PART.get(), parent, width, height);
   }

   public LeivekilthPartEntity(LeivekilthEntity parent, float width, float height, boolean pushes) {
      super((EntityType)ModEntities.LEIVEKILTH_PART.get(), parent, width, height, pushes);
   }
}
