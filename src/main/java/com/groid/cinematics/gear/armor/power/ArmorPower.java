package com.groid.cinematics.gear.armor.power;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * What a boss's armor set lets its wearer do: two or three moves on the power keys ({@link Powers#PRIMARY}, {@link Powers#ULTIMATE}, {@link Powers#THIRD}) and, if the
 * set has one, something it always does. One per set, registered by the boss mod's compat (so only class-loaded with that mod) through
 * {@link Powers#register}. Server side; the wearer's client is told the cooldowns and the moves' animations by {@link Powers}.
 */
public abstract class ArmorPower {
    /** Whether the set has a move on {@code slot} (every set has the first two; some a third, {@link Powers#THIRD}). */
    public boolean has(int slot) {
        return slot == Powers.PRIMARY || slot == Powers.ULTIMATE;
    }

    /** Ticks before a move can be used again: {@code slot} {@link Powers#PRIMARY}, {@link Powers#ULTIMATE} or {@link Powers#THIRD}. */
    public abstract int cooldown(int slot);

    /** The move begins. False if it cannot now (nothing to aim at, nothing to spend): no cooldown is spent. */
    public abstract boolean use(ServerPlayer p, int slot, Powers.Use u);

    /** Every tick the set is worn. */
    public void tick(ServerPlayer p, Powers.Use u) {}

    /** Something died near the wearer (within {@link Powers#NEAR_DEATH} blocks). */
    public void nearbyDeath(ServerPlayer p, LivingEntity dead, Powers.Use u) {}

    /** The wearer is about to take {@code amount}: what they take instead. */
    public float hurt(ServerPlayer p, DamageSource source, float amount, Powers.Use u) {
        return amount;
    }

    /** The set has thrusters: holding jump in the air flies (client side, see client/PowerKeys). */
    public boolean jetpack() {
        return false;
    }

    /** The wearer's animation while the {@link #jetpack} is lit (the Harbinger's hover; the Infernal Dragon's wingbeats). */
    public String jetLoop() {
        return "harbinger_hover";
    }
}
