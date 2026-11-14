package com.groid.cinematics.added.ember;

import com.groid.cinematics.added.ember.entity.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;

/** GROID: the original's EntityAnimationFactory, cut to the ported mobs: hands the synced animation request to the entity's {@code animationprocedure} on each side. */
public final class EiAnimationSync {
    private EiAnimationSync() {}

    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e instanceof MagmaGargoyleBallEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof FireGargoyleEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof AFGmeteorEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof FGAMagmaBeamEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof FireTornadoFGAEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof IceSentinelEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof ISSpikeBombProjectileEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof ISMissileProjectileEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof ISIceBeamATKEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof AncientFlameCircleEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof ISHighspikeatkEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
    }

    private static void sync(net.minecraft.world.entity.Entity e, Supplier<String> synced, Consumer<String> set, Consumer<String> play) {
        com.groid.cinematics.added.beast.BeastAnimSync.sync(e, synced, set, play);   // the request is held 3 ticks (a jittery client lost it)
    }
}
