package com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.custom;

import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.ActionNode;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.BehaviorTree;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.ParallelNode;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.ScoredAction;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.SelectorNode;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.WeightedSelectorNode;
import com.groid.cinematics.added.monsterexpansion.entity.custom.LeivekilthEntity;

public class LeivekilthGroundBehaviorTree extends BehaviorTree<LeivekilthEntity> {
   public LeivekilthGroundBehaviorTree() {
      this.root = new ParallelNode<>(new SelectorNode<>(new WeightedSelectorNode<>(new ScoredAction<>(LeivekilthEntity::tryRightSlam, LeivekilthEntity::startRightSlam), new ScoredAction<>(LeivekilthEntity::tryHeadStab, LeivekilthEntity::startHeadStab), new ScoredAction<>(LeivekilthEntity::tryTurn, LeivekilthEntity::startTurn), new ScoredAction<>(LeivekilthEntity::tryRightBreath, LeivekilthEntity::startRightBreath), new ScoredAction<>(LeivekilthEntity::tryLeftBreath, LeivekilthEntity::startLeftBreath), new ScoredAction<>(LeivekilthEntity::tryRoar, LeivekilthEntity::startRoar), new ScoredAction<>(LeivekilthEntity::trySwipe, LeivekilthEntity::startSwipe), new ScoredAction<>(LeivekilthEntity::tryTailswipe, LeivekilthEntity::startTailswipe), new ScoredAction<>(LeivekilthEntity::tryBite, LeivekilthEntity::startBite), new ScoredAction<>(LeivekilthEntity::tryPressureBreath, LeivekilthEntity::startPressureBreath), new ScoredAction<>(LeivekilthEntity::tryBellyFlop, LeivekilthEntity::startBellyFlop), new ScoredAction<>(LeivekilthEntity::tryBellySlam, LeivekilthEntity::startBellySlam))), new ActionNode<>(LeivekilthEntity::updateGroundMovement));
   }
}
