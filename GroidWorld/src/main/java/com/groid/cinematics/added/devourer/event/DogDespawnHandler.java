package com.groid.cinematics.added.devourer.event;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.boss.DevourerPhase;
import com.groid.cinematics.added.devourer.network.ClientboundPhase2Packet;
import com.groid.cinematics.added.devourer.network.DogNetwork;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class DogDespawnHandler {
    private DogDespawnHandler() {
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity livingEntity = event.getEntity();
        if (!(livingEntity instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player = (ServerPlayer)livingEntity;
        if (DogConfig.COMMON.despawnMode() != DogConfig.DespawnMode.DEATH_COUNTDOWN) {
            return;
        }
        DevourerHeadEntity head = DogDespawnHandler.findFight(player);
        if (head == null) {
            return;
        }
        int left = head.spendDeath();
        if (left < 0) {
            return;
        }
        DogDespawnHandler.announce(player, head, left);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        ServerPlayer player;
        Object object = event.getEntity();
        if (!(object instanceof ServerPlayer) || !((object = (player = (ServerPlayer)object).level()) instanceof ServerLevel)) {
            return;
        }
        ServerLevel level = (ServerLevel)object;
        for (Entity entity : level.getEntities().getAll()) {
            DevourerHeadEntity head;
            if (!(entity instanceof DevourerHeadEntity) || !(head = (DevourerHeadEntity)entity).isAlive() || !head.isDeparting()) continue;
            Vec3 vortex = head.getVortexPos();
            DogNetwork.sendToPlayer(player, new ClientboundPhase2Packet((byte)0, vortex.x, vortex.y, vortex.z));
            return;
        }
    }

    @Nullable
    private static DevourerHeadEntity findFight(ServerPlayer player) {
        Level level = player.level();
        if (!(level instanceof ServerLevel)) {
            return null;
        }
        ServerLevel level2 = (ServerLevel)level;
        double radius = (Double)DogConfig.COMMON.despawnRadius.get();
        for (Entity entity : level2.getEntities().getAll()) {
            DevourerHeadEntity head;
            if (!(entity instanceof DevourerHeadEntity) || !(head = (DevourerHeadEntity)entity).isAlive() || head.isDeparting() || head.getPhase() == DevourerPhase.DEVOUR || !(head.distanceToSqr((Entity)player) < radius * radius)) continue;
            return head;
        }
        return null;
    }

    private static void announce(ServerPlayer died, DevourerHeadEntity head, int left) {
        MutableComponent message = left == 0 ? Component.translatable((String)"dog.despawn.countdown.spent").withStyle(ChatFormatting.DARK_PURPLE) : Component.translatable((String)"dog.despawn.countdown.remaining", (Object[])new Object[]{died.getDisplayName(), left}).withStyle(ChatFormatting.LIGHT_PURPLE);
        double radius = (Double)DogConfig.COMMON.despawnRadius.get();
        for (ServerPlayer player : ((ServerLevel)head.level()).players()) {
            if (!(player.distanceToSqr((Entity)head) < radius * radius)) continue;
            player.sendSystemMessage((Component)message);
        }
        if (died.distanceToSqr((Entity)head) >= radius * radius) {
            died.sendSystemMessage((Component)message);
        }
    }
}

