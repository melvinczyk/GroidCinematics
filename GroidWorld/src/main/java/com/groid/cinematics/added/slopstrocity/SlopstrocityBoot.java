package com.groid.cinematics.added.slopstrocity;

import com.groid.cinematics.added.slopstrocity.content.entity.boss.Slopstrocity;
import com.groid.cinematics.added.slopstrocity.content.registry.SlopstrocityEntityTypes;
import com.groid.cinematics.added.slopstrocity.content.registry.SlopstrocitySoundEvents;
import com.groid.cinematics.added.slopstrocity.content.registry.SlopstrocityStructureProcessorsTypes;
import com.groid.cinematics.added.slopstrocity.events.client.SlopstrocityClientMiscEvents;
import com.groid.cinematics.added.slopstrocity.events.client.SlopstrocityClientSetupEvents;
import com.groid.cinematics.added.slopstrocity.events.common.SlopstrocityCommonMiscEvents;
import com.groid.cinematics.added.slopstrocity.network.SlopNet;
import com.groid.cinematics.core.command.CineCommand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * GROID: switches on the ported Slopstrocity ("Slopstrocity" by Meme Man, LaDiamond and Boxknight, MIT, NeoForge 1.21.1; docs/notices/NOTICE-slopstrocity.txt). His own mod registered
 * everything by annotation and NeoForge events; here it is registered from {@code HandMobs.init}. It uses vanilla model animation, not GeckoLib.
 */
public final class SlopstrocityBoot {
    private SlopstrocityBoot() {}

    public static void init(IEventBus modBus) {
        SlopstrocityEntityTypes.ENTITY_TYPES.register(modBus);
        SlopstrocitySoundEvents.SOUND_EVENTS.register(modBus);
        SlopstrocityStructureProcessorsTypes.STRUCTURE_PROCESSOR_TYPES.register(modBus);
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(SlopNet::register));
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(SlopstrocityEntityTypes.SLOPSTROCITY.get(), Slopstrocity.createAttributes().build()));
        MinecraftForge.EVENT_BUS.register(SlopstrocityCommonMiscEvents.class);
        CineCommand.branch(SlopstrocityCommands::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.register(SlopstrocityClientSetupEvents.class);
            MinecraftForge.EVENT_BUS.register(SlopstrocityClientMiscEvents.class);
        }
    }
}
