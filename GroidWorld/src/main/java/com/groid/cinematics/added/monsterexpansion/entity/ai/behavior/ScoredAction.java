package com.groid.cinematics.added.monsterexpansion.entity.ai.behavior;

import java.util.function.Function;
import net.minecraft.world.entity.LivingEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.IBehavioralEntity;

public class ScoredAction<E extends LivingEntity & IBehavioralEntity<?>> {
   public final Function<E, Double> scorer;
   public final Function<E, BehaviorStatus> action;

   public ScoredAction(Function<E, Double> scorer, Function<E, BehaviorStatus> action) {
      this.scorer = scorer;
      this.action = action;
   }
}
