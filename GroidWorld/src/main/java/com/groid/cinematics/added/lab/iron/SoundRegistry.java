package com.groid.cinematics.added.lab.iron;
import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/** GROID: Iron's sounds as their nearest vanilla ones. */
public final class SoundRegistry {
    public static final Supplier<SoundEvent> ACID_ORB_IMPACT = () -> SoundEvents.SLIME_SQUISH;
    public static final Supplier<SoundEvent> SUNBEAM_IMPACT = () -> SoundEvents.GENERIC_EXPLODE;
    public static final Supplier<SoundEvent> ICE_SPIDER_SWING = () -> SoundEvents.PLAYER_ATTACK_SWEEP;
    public static final Supplier<SoundEvent> BLACK_HOLE_LOOP = () -> SoundEvents.BEACON_AMBIENT;
    public static final Supplier<SoundEvent> BLACK_HOLE_CAST = () -> SoundEvents.END_PORTAL_SPAWN;

    private SoundRegistry() {}
}
