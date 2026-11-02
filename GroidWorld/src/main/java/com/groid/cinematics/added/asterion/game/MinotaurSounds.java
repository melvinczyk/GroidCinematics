package com.groid.cinematics.added.asterion.game;

import com.groid.cinematics.added.asterion.network.MinotaurGlobalSoundPayload;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.port.compat.MathCompat;
import com.groid.cinematics.added.asterion.port.legacy.network.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;

public final class MinotaurSounds {
    private MinotaurSounds() {
    }

    public static SoundEvent globalSound(int index) {
        return switch (index) {
            case 0 -> Asterion.MINOTAUR_ROAR;
            case 1 -> Asterion.MINOTAUR_ENTRY_ROAR;
            case 2 -> Asterion.MINOTAUR_CHARGE_ROAR;
            case 3 -> Asterion.MINOTAUR_AGGRO;
            default -> null;
        };
    }

    public static boolean playGlobal(ServerLevel level, SoundEvent sound, float volume, float pitch) {
        int index = -1;
        for (int i = 0; i < 4; ++i) {
            if (MinotaurSounds.globalSound(i) != sound) continue;
            index = i;
            break;
        }
        if (index < 0) {
            return false;
        }
        MinotaurGlobalSoundPayload payload = new MinotaurGlobalSoundPayload(index, MathCompat.clamp(volume, 0.75f, 1.0f), MathCompat.clamp(pitch, 0.5f, 2.0f), level.getRandom().nextLong());
        boolean sent = false;
        for (ServerPlayer player : level.players()) {
            if (!ServerPlayNetworking.canSend(player, MinotaurGlobalSoundPayload.TYPE)) continue;
            ServerPlayNetworking.send(player, payload);
            sent = true;
        }
        return sent;
    }
}

