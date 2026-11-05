package com.groid.cinematics.added.monsterexpansion.entity.custom;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import com.groid.cinematics.added.monsterexpansion.entity.ModEntities;

public class RhyzaPartEntity extends LargeMonsterPartEntity<RhyzaEntity> {
   public RhyzaPartEntity(EntityType<? extends LivingEntity> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
   }

   public RhyzaPartEntity(RhyzaEntity parent, float width, float height) {
      super((EntityType)ModEntities.RHYZA_PART.get(), parent, width, height);
   }
}
