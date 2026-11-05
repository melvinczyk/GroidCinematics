package com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.custom;

import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.ActionNode;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.BehaviorTree;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.ParallelNode;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.ScoredAction;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.SelectorNode;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.WeightedSelectorNode;
import com.groid.cinematics.added.monsterexpansion.entity.custom.LeivekilthEntity;

public class LeivekilthAerialBehaviorTree extends BehaviorTree<LeivekilthEntity> {
   public LeivekilthAerialBehaviorTree() {
      this.root = new ParallelNode<>(new SelectorNode<>(new WeightedSelectorNode<>(new ScoredAction<>(LeivekilthEntity::tryAirTailswipe, LeivekilthEntity::startAirTailswipe), new ScoredAction<>(LeivekilthEntity::tryAirBreath, LeivekilthEntity::startAirBreath), new ScoredAction<>(LeivekilthEntity::trySupercoolDetonation, LeivekilthEntity::startSupercoolDetonation), new ScoredAction<>(LeivekilthEntity::tryAirBombard, LeivekilthEntity::startAirBombard))), new ActionNode<>(LeivekilthEntity::updateAerialMovement));
   }
}
