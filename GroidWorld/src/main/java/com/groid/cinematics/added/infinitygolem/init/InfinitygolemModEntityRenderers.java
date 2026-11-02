package com.groid.cinematics.added.infinitygolem.init;

import com.groid.cinematics.added.infinitygolem.client.renderer.InfinityGolemRenderer;
import com.groid.cinematics.added.infinitygolem.client.renderer.MagmaBlastRenderer;
import com.groid.cinematics.added.infinitygolem.client.renderer.ShockwaveRenderer;
import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModEntities;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class InfinitygolemModEntityRenderers {
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer((EntityType)InfinitygolemModEntities.INFINITY_GOLEM.get(), InfinityGolemRenderer::new);
        event.registerEntityRenderer((EntityType)InfinitygolemModEntities.TEST_ONE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer((EntityType)InfinitygolemModEntities.SHOCKWAVE.get(), ShockwaveRenderer::new);
        event.registerEntityRenderer((EntityType)InfinitygolemModEntities.MAGMA_BLAST.get(), MagmaBlastRenderer::new);
    }
}

