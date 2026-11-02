package com.groid.cinematics.added.abyssal.entity.ai;

import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

public class SunkenTitanSpeechManager {
    private static final Map<UUID, Long> speechCooldowns = new HashMap<UUID, Long>();

    public static void announceSkill(TideSourcerEntity boss, int state, int variant) {
        boolean isBasic;
        if (boss.level().isClientSide() || boss.isClone) {
            return;
        }
        long currentTime = boss.level().getGameTime();
        long lastSpoke = speechCooldowns.getOrDefault(boss.getUUID(), 0L);
        boolean isPhase = state == 100;
        boolean isEpic = state >= 6 && state <= 10;
        boolean bl = isBasic = state >= 1 && state <= 4;
        if (isBasic && (currentTime - lastSpoke < 300L || boss.getRandom().nextFloat() > 0.3f)) {
            return;
        }
        if (isEpic && currentTime - lastSpoke < 100L) {
            return;
        }
        String translationKey = "";
        int maxLines = 1;
        if (isBasic) {
            translationKey = "chat.groidcinematics.abyssal.skill.basic";
            maxLines = 4;
        } else if (state == 6) {
            translationKey = "chat.groidcinematics.abyssal.skill.echo_pulse";
            maxLines = 3;
        } else if (state == 7) {
            translationKey = "chat.groidcinematics.abyssal.skill.mirage";
            maxLines = 3;
        } else if (state == 8) {
            translationKey = "chat.groidcinematics.abyssal.skill.armory";
            maxLines = 3;
        } else if (state == 9) {
            translationKey = "chat.groidcinematics.abyssal.skill.coral";
            maxLines = 3;
        } else if (state == 10) {
            translationKey = "chat.groidcinematics.abyssal.skill.trench";
            maxLines = 3;
        } else if (state == 100) {
            translationKey = "chat.groidcinematics.abyssal.skill.phase_transition";
            maxLines = 4;
        }
        if (!translationKey.isEmpty()) {
            int lineIndex = boss.getRandom().nextInt(maxLines) + 1;
            MutableComponent message = Component.translatable((String)(translationKey + "." + lineIndex));
            for (ServerPlayer player : boss.bossEvent.getPlayers()) {
                player.sendSystemMessage((Component)message);
            }
            speechCooldowns.put(boss.getUUID(), currentTime);
        }
    }
}

