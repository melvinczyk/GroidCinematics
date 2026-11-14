package com.groid.cinematics.added.bestiary.beasts;

import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

/**
 * GROID: in place of Vaskar's Bestiary's boss talk (a screen of spoken lines and answers; tools/port_bestiary.py). No boss speaks in a memory: nothing installs
 * a voice ({@link Hooks#VOICE} stays null), so BossVoice is silent; this class is only what BossVoice's code names.
 */
public abstract class BossTalk implements Hooks.Voice {
    public void again(ServerPlayer p, Mob who, String name) {}

    public void talk(ServerPlayer p, Mob who, String name, int choice, Set<Integer> asked) {}
}
