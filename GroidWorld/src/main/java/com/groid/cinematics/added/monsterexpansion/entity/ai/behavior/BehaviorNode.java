package com.groid.cinematics.added.monsterexpansion.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.IBehavioralEntity;

public interface BehaviorNode<E extends LivingEntity & IBehavioralEntity<?>> {
   BehaviorStatus tick(E var1);
}
