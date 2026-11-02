package com.groid.cinematics.added.mechmonstrosity.procedures;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;

public class AnimationCProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).getBaseValue() == 1.0 && ((MechMonstrosityEntity)entity).animationprocedure.equals("A04")) {
            if (entity instanceof MechMonstrosityEntity) {
               ((MechMonstrosityEntity)entity).setAnimation("empty");
            }

            if (entity instanceof MechMonstrosityEntity) {
               ((MechMonstrosityEntity)entity).setAnimation("A041");
            }
         }

      }
   }
}
