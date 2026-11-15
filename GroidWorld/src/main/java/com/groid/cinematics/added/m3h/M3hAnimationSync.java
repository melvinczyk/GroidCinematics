package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.m3h.entity.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * GROID: the original's EntityAnimationFactory, cut to the ported monsters. The AI procedures ask for an animation with {@code setAnimation(name)}, which only sets
 * the synced ANIMATION value; this hands it to the entity's {@code animationprocedure} on each side (and clears the synced value to "undefined"), which is what the
 * GeckoLib "procedure" controller plays and what stops the "movement" controller meanwhile. Without it no attack, roar, leap or wild-assault animation ever plays:
 * the monsters glide through their leaps and stand on their targets in their idle loop while the hits land.
 */
public final class M3hAnimationSync {
    private M3hAnimationSync() {}

    /** On both sides, like the original: the server's copy is what the timers read back ({@code animationprocedure.equals("sleep")}). */
    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e instanceof ArzurosEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof BariothEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof BasariosEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof BulldromeEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof BullfangoEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof NargacugaEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof PlesiothEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof PopoEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof RhenokaikaEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof TetsucabraEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof UragaanEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof ZamtriosEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof BlangongaEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof KhezuEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof DeepSeaSomnacanthEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
        else if (e instanceof TornadoEntity m) sync(m, m::getSyncedAnimation, m::setAnimation, a -> m.animationprocedure = a);
    }

    /** Each monster's leap timers, as its timer sets them while it is calm (after our pacing): entity class, timer prefix, first count. */
    private static final String[][] LEAPS = {{"ArzurosEntity", "Arzuros", "27"}, {"BariothEntity", "Barioth", "27"}, {"BasariosEntity", "Basarios", "27"},
            {"NargacugaEntity", "Nargacuga", "27"}, {"RhenokaikaEntity", "Rheno", "27"}, {"TetsucabraEntity", "Tetsucabra", "90"},
            {"UragaanEntity", "Ura", "68"}, {"ZamtriosEntity", "Zamtrios", "27"},
            {"BlangongaEntity", "Blangonga", "27"}, {"KhezuEntity", "Khezu", "90"}, {"DeepSeaSomnacanthEntity", "DSS", "27"}};

    /**
     * The timers only set the leap's counters while the monster is calm, and the leap fires when they read 0. One that spawns beside a player turns on it in its
     * first tick, so its first target change roared and leapt at once, the leap overwriting the roar: they start set.
     */
    public static void join(net.minecraftforge.event.entity.EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        String type = event.getEntity().getClass().getSimpleName();
        var data = event.getEntity().getPersistentData();
        for (String[] l : LEAPS)
            if (type.equals(l[0]) && !data.contains(l[1] + "LeapTimer")) {
                data.putDouble(l[1] + "LeapTimer", Double.parseDouble(l[2]));
                data.putDouble(l[1] + "LeapTimerATK", 1.0D);
            }
    }

    private static void sync(net.minecraft.world.entity.Entity e, Supplier<String> synced, Consumer<String> set, Consumer<String> play) {
        com.groid.cinematics.added.beast.BeastAnim.sync(e, synced, play);   // GROID 0.250: the beast state machine (BeastAnim)
    }
}
