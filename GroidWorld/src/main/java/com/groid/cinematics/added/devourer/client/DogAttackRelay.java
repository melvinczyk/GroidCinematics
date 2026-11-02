package com.groid.cinematics.added.devourer.client;

import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.segment.DevourerSegmentEntity;
import com.groid.cinematics.added.devourer.network.DogNetwork;
import com.groid.cinematics.added.devourer.network.ServerboundDogAttackPacket;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class DogAttackRelay {
    private DogAttackRelay() {
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (!event.getEntity().level().isClientSide) {
            return;
        }
        Entity target = event.getTarget();
        if (target instanceof DevourerHeadEntity || target instanceof DevourerSegmentEntity) {
            DogNetwork.CHANNEL.sendToServer(new ServerboundDogAttackPacket(target.getId()));
        }
    }
}

