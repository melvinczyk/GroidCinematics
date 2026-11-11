package com.groid.cinematics.added.unnamed;

import com.groid.cinematics.added.unnamed.entity.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * GROID: the original's EntityAnimationFactory, cut to the ported monsters. The AI procedures ask for an animation with {@code setAnimation(name)}, which only
 * sets the synced ANIMATION value; this hands it to the entity's {@code animationprocedure} on each side, which is what the GeckoLib "procedure" controller
 * plays. Without it no skill animation ever plays.
 */
public final class UmAnimationSync {
    private UmAnimationSync() {}

    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e instanceof AnjanathEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof BarrothEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof JadeBarrothEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof GreatGirrosEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof GirrosEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof GreatJagrasEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof JyuratodusEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof RathalosEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof ZinogreEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof StygianZinogreEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
    }

    private static void sync(net.minecraft.world.entity.Entity e, Supplier<String> synced, Consumer<String> set, Consumer<String> play) {
        com.groid.cinematics.added.beast.BeastAnimSync.sync(e, synced, set, play);   // GROID 0.199: the request is held 3 ticks (a jittery client lost it)
    }
}
