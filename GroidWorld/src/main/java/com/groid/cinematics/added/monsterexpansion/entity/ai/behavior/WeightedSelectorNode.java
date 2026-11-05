package com.groid.cinematics.added.monsterexpansion.entity.ai.behavior;

import java.util.Arrays;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.IBehavioralEntity;

public class WeightedSelectorNode<E extends LivingEntity & IBehavioralEntity<?>> implements BehaviorNode<E> {
   private final List<ScoredAction<E>> scoredActions;

   @SafeVarargs
   public WeightedSelectorNode(ScoredAction<E>... actions) {
      this.scoredActions = Arrays.asList(actions);
   }

   public BehaviorStatus tick(E entity) {
      List<WeightedSelectorNode.ActionScore<E>> candidates = this.scoredActions.stream().map((action) -> new WeightedSelectorNode.ActionScore<E>(action, action.scorer.apply(entity))).filter((as) -> as.score > 0.0D).toList();
      if (candidates.isEmpty()) {
         return BehaviorStatus.FAILURE;
      } else {
         double totalWeight = 0.0D;

         for(WeightedSelectorNode.ActionScore<E> candidate : candidates) {
            totalWeight += candidate.score;
         }

         double randomValue = entity.getRandom().nextDouble() * totalWeight;

         for(WeightedSelectorNode.ActionScore<E> candidate : candidates) {
            randomValue -= candidate.score;
            if (randomValue <= 0.0D) {
               return (BehaviorStatus)candidate.scoredAction.action.apply(entity);
            }
         }

         return (BehaviorStatus)((WeightedSelectorNode.ActionScore)candidates.get(candidates.size() - 1)).scoredAction.action.apply(entity);
      }
   }

   private static class ActionScore<E extends LivingEntity & IBehavioralEntity<?>> {
      final ScoredAction<E> scoredAction;
      final double score;

      ActionScore(ScoredAction<E> scoredAction, double score) {
         this.scoredAction = scoredAction;
         this.score = score;
      }
   }
}
