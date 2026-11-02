package com.groid.cinematics.added.soulslike.nightlord.attack;

import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordEntity;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.LivingEntity;

public record TimedAction(double atSeconds, BiConsumer<NightLordEntity, LivingEntity> action) {
    public void run(NightLordEntity boss, LivingEntity target) {
        this.action.accept(boss, target);
    }
}

