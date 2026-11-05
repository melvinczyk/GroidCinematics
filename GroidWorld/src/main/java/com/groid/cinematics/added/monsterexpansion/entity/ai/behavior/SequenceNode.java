package com.groid.cinematics.added.monsterexpansion.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.IBehavioralEntity;

public class SequenceNode<E extends LivingEntity & IBehavioralEntity<?>> extends CompositeNode<E> {
   public SequenceNode(BehaviorNode<E>... children) {
      super(children);
   }

   public BehaviorStatus tick(E entity) {
      for(BehaviorNode<E> child : this.children) {
         BehaviorStatus status = child.tick(entity);
         if (status != BehaviorStatus.SUCCESS) {
            return status;
         }
      }

      return BehaviorStatus.SUCCESS;
   }
}
