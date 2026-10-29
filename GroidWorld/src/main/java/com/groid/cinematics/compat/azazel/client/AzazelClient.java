package com.groid.cinematics.compat.azazel.client;

import com.benji.netherman.NetherExp;
import com.groid.cinematics.compat.azazel.AzazelBeats;
import com.groid.cinematics.compat.azazel.AzazelTrueBeats;
import com.groid.cine.client.ClientScenes;
import com.groid.cine.client.CullingCompat;
import com.groid.cinematics.cinema.dev.AutoShot;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Cult of Azazel, client side: the Chariot's scene scripts and its renderer (ours over theirs, so a held one is not drawn as a ghost). */
public final class AzazelClient {
    private AzazelClient() {}

    public static void init(IEventBus modBus) {
        if (AutoShot.mode().startsWith("azaz")) {
            AutoShot.otherPlan = AutoShot.mode().startsWith("azaztrue") ? AzazelTrueShots::plan : AzazelShots::plan;
            // a fresh world each run (the gradle task deletes it): the Nether is the Nether whatever the overworld is
            AutoShot.world = "azazel_flat";
            AutoShot.flat = true;
        }
        // registered after the mod's own (mods.toml: AFTER), so ours is the one kept
        modBus.addListener(EventPriority.LOWEST, (EntityRenderersEvent.RegisterRenderers e) ->
                e.registerEntityRenderer(NetherExp.AZAZEL.get(), AzazelCineRenderer::new));
        modBus.addListener(EventPriority.LOWEST, (EntityRenderersEvent.RegisterRenderers e) ->
                e.registerEntityRenderer(NetherExp.AZAZEL_HUMAN.get(), AzazelTrueRenderer::new));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(com.groid.cinematics.compat.azazel.AzazelFx.TYPE.get(), AzazelFxRenderer::new));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(com.groid.cinematics.compat.azazel.AzazelFx.GEM_COPY.get(), GemCopyRenderer::new));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(com.groid.cinematics.compat.azazel.AzazelFx.MIRROR.get(), AzazelCineRenderer::new));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(AzazelTrueChoice.class);
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            ClientScenes.register(AzazelTrueBeats.WAKE, AzazelTrueWakeScript::new);
            ClientScenes.register(AzazelTrueBeats.REFUSE, AzazelTrueRefuseScript::new);
            ClientScenes.register(AzazelTrueBeats.BOW, AzazelTrueBowScript::new);
            ClientScenes.register(AzazelTrueBeats.PHASE[0], () -> new AzazelTruePhaseScript(1));
            ClientScenes.register(AzazelTrueBeats.PHASE[1], () -> new AzazelTruePhaseScript(2));
            ClientScenes.register(AzazelTrueBeats.DEATH, AzazelTrueDeathScript::new);
            CullingCompat.protect(new ResourceLocation("netherman", "azazel_human"));
            ClientScenes.register(AzazelBeats.DESCENT, AzazelDescentScript::new);
            ClientScenes.register(AzazelBeats.FALL, AzazelFallScript::new);
            ClientScenes.register(AzazelBeats.PHASE[0], () -> new AzazelPhaseScript(1));
            ClientScenes.register(AzazelBeats.PHASE[1], () -> new AzazelPhaseScript(2));
            CullingCompat.protect(new ResourceLocation("netherman", "azazel"));
        }));
    }
}
