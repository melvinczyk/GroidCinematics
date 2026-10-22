package com.groid.cinematics.dragon.client;

import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.dragon.DragonWaking;
import com.groid.cinematics.dragon.client.model.DragonModel;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;

/** The client's half: the dragon's renderer (in place of the game's), its model layer, and the Waking's script. */
public final class DragonClient {
    private DragonClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> e.registerLayerDefinition(DragonModel.LAYER_LOCATION, DragonModel::createBodyLayer));
        modBus.addListener(EventPriority.LOWEST, (EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(EntityType.ENDER_DRAGON, DragonRenderer::new));
        MinecraftForge.EVENT_BUS.addListener((EntityLeaveLevelEvent e) -> {
            if (e.getLevel().isClientSide()) DragonAnimState.forget(e.getEntity().getId());
        });
        ClientScenes.register(DragonWaking.KEY, DragonWakingScript::new);
        DragonShots.init();
        DragonBeams.init();
    }
}
