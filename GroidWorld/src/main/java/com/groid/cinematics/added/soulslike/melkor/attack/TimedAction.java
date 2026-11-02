package com.groid.cinematics.added.soulslike.melkor.attack;

import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import java.util.function.BiConsumer;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public record TimedAction(double atSeconds, BiConsumer<MelkorEntity, LivingEntity> action) {
    public void run(MelkorEntity boss, @Nullable LivingEntity target) {
        this.action.accept(boss, target);
    }
}

