package com.groid.cinematics.added.lab.iron;
import java.util.function.Supplier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

/** GROID: Iron's effects as vanilla ones: Rend (armour shred) as Weakness; Abyssal Shroud (never given here) as Invisibility. */
public final class MobEffectRegistry {
    public static final Supplier<MobEffect> REND = () -> MobEffects.WEAKNESS;
    public static final Supplier<MobEffect> ABYSSAL_SHROUD = () -> MobEffects.INVISIBILITY;

    private MobEffectRegistry() {}
}
