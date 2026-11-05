package com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.custom;

import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.BehaviorTree;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.ParallelNode;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.SelectorNode;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.WeightedSelectorNode;
import com.groid.cinematics.added.monsterexpansion.entity.custom.LeivekilthEntity;

public class LeivekilthWaterBehaviorTree extends BehaviorTree<LeivekilthEntity> {
   public LeivekilthWaterBehaviorTree() {
      this.root = new ParallelNode<>(new SelectorNode<>(new WeightedSelectorNode<>()));
   }
}
