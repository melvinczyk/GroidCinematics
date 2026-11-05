package com.groid.cinematics.added.monsterexpansion.capabilities;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;

/** GROID: only the two player capabilities the mobs use (the roar stun and the animation driver); the weapon, armour, roll and quest ones are not ported. */
public class ModCapabilities {
    public static final Capability<IPlayerStun> PLAYER_STUN = CapabilityManager.get(new CapabilityToken<IPlayerStun>() {});
    public static final Capability<IActionAnimator> ACTION_ANIMATOR = CapabilityManager.get(new CapabilityToken<IActionAnimator>() {});

    private ModCapabilities() {}
}
