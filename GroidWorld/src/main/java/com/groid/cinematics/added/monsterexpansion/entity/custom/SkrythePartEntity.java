package com.groid.cinematics.added.monsterexpansion.entity.custom;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import com.groid.cinematics.added.monsterexpansion.entity.ModEntities;

public class SkrythePartEntity extends LargeMonsterPartEntity<SkrytheEntity> {
   public SkrythePartEntity(EntityType<? extends LivingEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public SkrythePartEntity(SkrytheEntity parent, float width, float height, boolean pushes) {
      super((EntityType)ModEntities.SKRYTHE_PART.get(), parent, width, height, pushes);
   }

   public SkrythePartEntity(SkrytheEntity parent, float width, float height) {
      super((EntityType)ModEntities.SKRYTHE_PART.get(), parent, width, height);
   }
}
