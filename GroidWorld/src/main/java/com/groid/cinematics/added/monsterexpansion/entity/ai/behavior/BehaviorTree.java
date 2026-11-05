package com.groid.cinematics.added.monsterexpansion.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.IBehavioralEntity;

public class BehaviorTree<E extends LivingEntity & IBehavioralEntity<?>> {
   protected BehaviorNode<E> root;

   public BehaviorTree() {
   }

   public BehaviorStatus tick(E entity) {
      return this.root.tick(entity);
   }
}
