package com.groid.cinematics.added.monsterexpansion.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.IBehavioralEntity;

public class SelectorNode<E extends LivingEntity & IBehavioralEntity<?>> extends CompositeNode<E> {
   public SelectorNode(BehaviorNode<E>... children) {
      super(children);
   }

   public BehaviorStatus tick(E entity) {
      for(BehaviorNode<E> child : this.children) {
         BehaviorStatus status = child.tick(entity);
         if (status != BehaviorStatus.FAILURE) {
            return status;
         }
      }

      return BehaviorStatus.FAILURE;
   }
}
