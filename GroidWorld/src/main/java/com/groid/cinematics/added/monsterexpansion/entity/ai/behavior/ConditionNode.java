package com.groid.cinematics.added.monsterexpansion.entity.ai.behavior;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.IBehavioralEntity;

public class ConditionNode<E extends LivingEntity & IBehavioralEntity<?>> implements BehaviorNode<E> {
   private final Predicate<E> predicate;

   public ConditionNode(Predicate<E> predicate) {
      this.predicate = predicate;
   }

   public BehaviorStatus tick(E entity) {
      return this.predicate.test(entity) ? BehaviorStatus.SUCCESS : BehaviorStatus.FAILURE;
   }
}
