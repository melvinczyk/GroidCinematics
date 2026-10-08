package com.groid.cinematics.roaring;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** The Roaring Knight mod (only loaded with it installed). */
public final class RoaringCompat {
    private RoaringCompat() {}

    public static void init(IEventBus modBus) {
        MinecraftForge.EVENT_BUS.register(RoaringDirector.class);
        com.groid.cinematics.command.CineCommand.branch(RoaringCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            com.groid.cinematics.client.ClientScenes.register(RoaringBeats.AURA, com.groid.cinematics.roaring.client.RoaringAuraScript::new);
            com.groid.cinematics.client.CullingCompat.protect(new net.minecraft.resources.ResourceLocation("roaring", "roaring_knight"));
        })));
    }
}
