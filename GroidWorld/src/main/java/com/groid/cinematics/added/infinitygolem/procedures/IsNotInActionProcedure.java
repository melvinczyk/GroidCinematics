package com.groid.cinematics.added.infinitygolem.procedures;

import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;

public class IsNotInActionProcedure {
    public static boolean execute(Entity entity) {
        LivingEntity _livingEntity0;
        if (entity == null) {
            return false;
        }
        return (entity instanceof LivingEntity && (_livingEntity0 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()) ? _livingEntity0.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).getBaseValue() : 0.0) <= 2.0;
    }
}

