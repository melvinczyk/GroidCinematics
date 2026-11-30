package com.groid.cinematics.added.beast;

import net.minecraftforge.client.event.EntityRenderersEvent;

/** GROID (client): hook for the worn-part layer, kept apart so the server never loads client classes. */
final class AddonClient {
    private AddonClient() {}

    static void layers(EntityRenderersEvent.AddLayers e) {
        AddonLayer.layers(e);
    }
}
