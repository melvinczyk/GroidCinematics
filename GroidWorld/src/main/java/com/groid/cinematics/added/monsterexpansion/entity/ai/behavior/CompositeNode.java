package com.groid.cinematics.added.monsterexpansion.entity.ai.behavior;

import java.util.Arrays;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.IBehavioralEntity;

public abstract class CompositeNode<E extends LivingEntity & IBehavioralEntity<?>> implements BehaviorNode<E> {
   protected final List<BehaviorNode<E>> children;

   public CompositeNode(BehaviorNode<E>... children) {
      this.children = Arrays.asList(children);
   }
}
