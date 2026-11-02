package com.groid.cinematics.added.asterion.game;

import net.minecraft.world.damagesource.DamageSource;

/** GROID: Asterion's Afterblow weapon (it stores blocked damage and returns it) is not ported, so damage passes through unchanged. */
public final class WeaponCombatSystem {
    private WeaponCombatSystem() {}
    public static float afterblowDamage(DamageSource source, float amount, long gameTime) { return amount; }
}
