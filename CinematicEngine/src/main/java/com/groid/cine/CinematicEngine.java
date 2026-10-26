package com.groid.cine;

import com.groid.cine.net.CineNet;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Cinematic Engine: cutscenes filmed the way Papon's are. The server decides when a scene runs ({@code scene/SceneManager}) and who watches it;
 * every viewer is sent the scene's key and clock once, and their client works out each camera shot, effect, sound and line from that clock
 * ({@code client/CineScript}, or a {@code client/Storyboard} built from beats). Viewers far away or in another dimension can be ferried to the
 * scene and back ({@code scene/Ferry}). Mods register their scripts by key; the engine knows nothing of any one mod.
 */
@Mod(CinematicEngine.MOD_ID)
public final class CinematicEngine {
    public static final String MOD_ID = "cinematicengine";
    public static final Logger LOG = LogUtils.getLogger();

    public CinematicEngine() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, EngineConfig.SPEC);
        bus.addListener(this::setup);
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(CineNet::register);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
