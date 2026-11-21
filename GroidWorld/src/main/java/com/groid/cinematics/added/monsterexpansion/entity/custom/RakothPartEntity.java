package com.groid.cinematics.added.monsterexpansion.entity.custom;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import com.groid.cinematics.added.monsterexpansion.entity.ModEntities;

public class RakothPartEntity extends LargeMonsterPartEntity<RakothEntity> {
   public RakothPartEntity(EntityType<? extends LivingEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public RakothPartEntity(RakothEntity parent, float width, float height) {
      super((EntityType)ModEntities.RAKOTH_PART.get(), parent, width, height);
   }
}
