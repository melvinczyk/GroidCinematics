package com.groid.cinematics.added.creaking;

import com.groid.cinematics.added.creaking.entity.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;

/** GROID: the original's EntityAnimationFactory, cut to the ported mobs: hands the synced animation request to the entity's {@code animationprocedure} on each side. */
public final class CkAnimationSync {
    private CkAnimationSync() {}

    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e instanceof CreakingEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof CreakingTallEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof CreakingHoldEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof CreakingbossEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof EmberFlyEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof CreakingBossfightEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof TheCruncherEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
    }

    private static void sync(net.minecraft.world.entity.Entity e, Supplier<String> synced, Consumer<String> set, Consumer<String> play) {
        com.groid.cinematics.added.beast.BeastAnimSync.sync(e, synced, set, play);
    }
}
