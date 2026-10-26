package com.groid.cinematics.compat.ydtwo;

import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.CullingCompat;
import com.groid.cinematics.compat.ydtwo.twisted.TwistedBeats;
import com.groid.cinematics.compat.ydtwo.twisted.TwistedCommands;
import com.groid.cinematics.compat.ydtwo.twisted.TwistedDirector;
import com.groid.cinematics.compat.ydtwo.twisted.TwistedFight;
import com.groid.cinematics.core.command.CineCommand;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Yazz's Dungeons: The Sequel (only loaded with it installed). The Twisted Warden's armor and its moves; the Twisted Warden itself (its intro scene and its fight). */
public final class YdtwoCompat {
    private YdtwoCompat() {}

    public static void init() {
        com.groid.cinematics.gear.armor.power.Powers.register("twisted", new TwistedPower());
        MinecraftForge.EVENT_BUS.register(TwistedDirector.class);
        MinecraftForge.EVENT_BUS.register(TwistedFight.class);
        CineCommand.branch(TwistedCommands::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> YdtwoCompat::client);
    }

    private static void client() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            ClientScenes.register(TwistedBeats.WAKE, com.groid.cinematics.compat.ydtwo.twisted.client.TwistedScript::new);
            CullingCompat.protect(new ResourceLocation("ydtwo", "twisted_warden"));
        }));
    }
}
