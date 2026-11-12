package com.groid.cinematics.added.cftd;

import com.groid.cinematics.added.cftd.entity.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;

/** GROID: the original's EntityAnimationFactory, cut to the ported mobs: hands the synced animation request to the entity's {@code animationprocedure} on each side. */
public final class CfAnimationSync {
    private CfAnimationSync() {}

    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e instanceof AgonysoulEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof DeepdarkestspawnEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof DeepdarkestspwansecondphaseEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof InjuredmarbleguardEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof MarbleguardshieldEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof MarbleguardshieldrepairEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof JawsEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof ShelterdespairEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof SheltervenomEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
    }

    private static void sync(net.minecraft.world.entity.Entity e, Supplier<String> synced, Consumer<String> set, Consumer<String> play) {
        com.groid.cinematics.added.beast.BeastAnimSync.sync(e, synced, set, play);   // the request is held 3 ticks (a jittery client lost it)
    }
}
