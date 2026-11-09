package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.m3h.entity.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * GROID: the original's EntityAnimationFactory, cut to the ported entities: each tick, on both sides, a one-shot animation the server set ({@code setAnimation}) is
 * taken into the entity's {@code animationprocedure}, which its GeckoLib controller plays, and the synced value is cleared. Without it the attacks hit but never animate.
 * GROID: it also starts the one-shot's root motion (M3hRootMotion) and runs the director (M3hDirector) each server tick.
 */
public final class M3hAnimations {
    private M3hAnimations() {}

    static void onTick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (!e.level().isClientSide() && e.getType().builtInRegistryHolder().key().location().getPath().startsWith("m3h_")) {
            M3hRootMotion.serverTick(e);
            M3hDirector.tick(e);
        }
        if (e instanceof ArzurosEntity s) {
            String a = s.getSyncedAnimation();
            if (!a.equals("undefined")) {
                s.setAnimation("undefined");
                s.animationprocedure = a;
                if (!e.level().isClientSide()) M3hRootMotion.start(e, a);
            }
        }
        if (e instanceof BasariosEntity s) {
            String a = s.getSyncedAnimation();
            if (!a.equals("undefined")) {
                s.setAnimation("undefined");
                s.animationprocedure = a;
                if (!e.level().isClientSide()) M3hRootMotion.start(e, a);
            }
        }
        if (e instanceof BariothEntity s) {
            String a = s.getSyncedAnimation();
            if (!a.equals("undefined")) {
                s.setAnimation("undefined");
                s.animationprocedure = a;
                if (!e.level().isClientSide()) M3hRootMotion.start(e, a);
            }
        }
        if (e instanceof BulldromeEntity s) {
            String a = s.getSyncedAnimation();
            if (!a.equals("undefined")) {
                s.setAnimation("undefined");
                s.animationprocedure = a;
                if (!e.level().isClientSide()) M3hRootMotion.start(e, a);
            }
        }
        if (e instanceof BullfangoEntity s) {
            String a = s.getSyncedAnimation();
            if (!a.equals("undefined")) {
                s.setAnimation("undefined");
                s.animationprocedure = a;
                if (!e.level().isClientSide()) M3hRootMotion.start(e, a);
            }
        }
        if (e instanceof NargacugaEntity s) {
            String a = s.getSyncedAnimation();
            if (!a.equals("undefined")) {
                s.setAnimation("undefined");
                s.animationprocedure = a;
                if (!e.level().isClientSide()) M3hRootMotion.start(e, a);
            }
        }
        if (e instanceof PopoEntity s) {
            String a = s.getSyncedAnimation();
            if (!a.equals("undefined")) {
                s.setAnimation("undefined");
                s.animationprocedure = a;
                if (!e.level().isClientSide()) M3hRootMotion.start(e, a);
            }
        }
        if (e instanceof RhenokaikaEntity s) {
            String a = s.getSyncedAnimation();
            if (!a.equals("undefined")) {
                s.setAnimation("undefined");
                s.animationprocedure = a;
                if (!e.level().isClientSide()) M3hRootMotion.start(e, a);
            }
        }
        if (e instanceof PlesiothEntity s) {
            String a = s.getSyncedAnimation();
            if (!a.equals("undefined")) {
                s.setAnimation("undefined");
                s.animationprocedure = a;
                if (!e.level().isClientSide()) M3hRootMotion.start(e, a);
            }
        }
        if (e instanceof TornadoEntity s) {
            String a = s.getSyncedAnimation();
            if (!a.equals("undefined")) {
                s.setAnimation("undefined");
                s.animationprocedure = a;
                if (!e.level().isClientSide()) M3hRootMotion.start(e, a);
            }
        }
        if (e instanceof TetsucabraEntity s) {
            String a = s.getSyncedAnimation();
            if (!a.equals("undefined")) {
                s.setAnimation("undefined");
                s.animationprocedure = a;
                if (!e.level().isClientSide()) M3hRootMotion.start(e, a);
            }
        }
        if (e instanceof UragaanEntity s) {
            String a = s.getSyncedAnimation();
            if (!a.equals("undefined")) {
                s.setAnimation("undefined");
                s.animationprocedure = a;
                if (!e.level().isClientSide()) M3hRootMotion.start(e, a);
            }
        }
        if (e instanceof ZamtriosEntity s) {
            String a = s.getSyncedAnimation();
            if (!a.equals("undefined")) {
                s.setAnimation("undefined");
                s.animationprocedure = a;
                if (!e.level().isClientSide()) M3hRootMotion.start(e, a);
            }
        }
    }
}
