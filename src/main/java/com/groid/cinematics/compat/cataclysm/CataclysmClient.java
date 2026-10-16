package com.groid.cinematics.compat.cataclysm;

import com.github.L_Ender.cataclysm.init.ModEntities;
import com.groid.cinematics.compat.cataclysm.ignis.IgnisBeats;
import com.groid.cinematics.compat.cataclysm.ignis.client.IgnisBerserkScript;
import com.groid.cinematics.compat.cataclysm.ignis.client.IgnisCineRenderer;
import com.groid.cinematics.compat.cataclysm.ignis.client.IgnisDeathScript;
import com.groid.cinematics.compat.cataclysm.ignis.client.IgnisIntroScript;
import com.groid.cinematics.compat.cataclysm.ignis.client.IgnisSoulfireScript;
import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.CullingCompat;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Cataclysm's client side: Ignis's scene scripts, and his renderer replaced by our posable one. */
final class CataclysmClient {
    private CataclysmClient() {}

    static void init(IEventBus modBus) {
        String shotMode = com.groid.cinematics.cinema.dev.AutoShot.mode();
        if (shotMode.startsWith("maledictus") && !shotMode.equals("maledictus")) {
            // a performance filmed on its own: a flat world, nothing else in it
            com.groid.cinematics.cinema.dev.AutoShot.world = "maledictus_flat";
            com.groid.cinematics.cinema.dev.AutoShot.flat = true;
        }
        if (com.groid.cinematics.cinema.dev.AutoShot.mode().startsWith("remnant")) {
            // a fresh superflat world each run (delete run/saves/remnant_flat first): the whole Cursed Pyramid placed clean in it
            com.groid.cinematics.cinema.dev.AutoShot.world = "remnant_flat";
            com.groid.cinematics.cinema.dev.AutoShot.flat = true;
            com.groid.cinematics.cinema.dev.AutoShot.deepFlat = true;
        }
        if (com.groid.cinematics.cinema.dev.AutoShot.mode().equals("scyllareal")) {
            com.groid.cinematics.cinema.dev.AutoShot.world = "scylla_real";
        } else if (com.groid.cinematics.cinema.dev.AutoShot.mode().startsWith("scylla")) {
            // a fresh superflat world each run (delete run/saves/scylla_flat first): the whole Acropolis placed clean in it
            com.groid.cinematics.cinema.dev.AutoShot.world = "scylla_flat";
            com.groid.cinematics.cinema.dev.AutoShot.flat = true;
            com.groid.cinematics.cinema.dev.AutoShot.deepFlat = true;
        }
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            // enqueued: runs after Cataclysm's own setup has registered its renderer, so ours replaces it
            EntityRenderers.register(ModEntities.IGNIS.get(), IgnisCineRenderer::new);
            EntityRenderers.register(ModEntities.MALEDICTUS.get(), com.groid.cinematics.compat.cataclysm.maledictus.client.MaledictusCineRenderer::new);
            EntityRenderers.register(ModEntities.SCYLLA.get(), com.groid.cinematics.compat.cataclysm.scylla.client.ScyllaCineRenderer::new);
            ClientScenes.register(IgnisBeats.INTRO, IgnisIntroScript::new);
            ClientScenes.register(IgnisBeats.SOULFIRE, IgnisSoulfireScript::new);
            ClientScenes.register(IgnisBeats.BERSERK, IgnisBerserkScript::new);
            ClientScenes.register(IgnisBeats.DEATH, IgnisDeathScript::new);
            ClientScenes.register(com.groid.cinematics.compat.cataclysm.monstrosity.MonstrosityBeats.CHARTER,
                    com.groid.cinematics.compat.cataclysm.monstrosity.client.MonstrosityCharterScript::new);
            ClientScenes.register(com.groid.cinematics.compat.cataclysm.harbinger.HarbingerBeats.BOOT, () -> new com.groid.cinematics.compat.cataclysm.harbinger.client.HarbingerBootScript(false));
            ClientScenes.register(com.groid.cinematics.compat.cataclysm.harbinger.HarbingerBeats.BOOT_SHORT, () -> new com.groid.cinematics.compat.cataclysm.harbinger.client.HarbingerBootScript(true));
            CullingCompat.protect(new ResourceLocation("cataclysm", "the_harbinger"));
            com.groid.cinematics.compat.cataclysm.scylla.client.ScyllaScripts.register();
            CullingCompat.protect(new ResourceLocation("cataclysm", "scylla"));
            com.groid.cinematics.compat.cataclysm.maledictus.client.MaledictusPreview.register();
            ClientScenes.register(com.groid.cinematics.compat.cataclysm.maledictus.MaledictusBeats.RISE, () -> new com.groid.cinematics.compat.cataclysm.maledictus.client.MaledictusRiseScript(true));
            ClientScenes.register(com.groid.cinematics.compat.cataclysm.maledictus.MaledictusBeats.RISE_SHORT, () -> new com.groid.cinematics.compat.cataclysm.maledictus.client.MaledictusRiseScript(false));
            ClientScenes.register(com.groid.cinematics.compat.cataclysm.maledictus.MaledictusBeats.DEATH, com.groid.cinematics.compat.cataclysm.maledictus.client.MaledictusDeathScript::new);
            ClientScenes.register(com.groid.cinematics.compat.cataclysm.leviathan.LeviathanBeats.WAKE, () -> new com.groid.cinematics.compat.cataclysm.leviathan.client.LeviathanWakeScript(true));
            ClientScenes.register(com.groid.cinematics.compat.cataclysm.leviathan.LeviathanBeats.WAKE_SHORT, () -> new com.groid.cinematics.compat.cataclysm.leviathan.client.LeviathanWakeScript(false));
            ClientScenes.register(com.groid.cinematics.compat.cataclysm.leviathan.LeviathanBeats.PHASE2, com.groid.cinematics.compat.cataclysm.leviathan.client.LeviathanPhaseScript::new);
            ClientScenes.register(com.groid.cinematics.compat.cataclysm.leviathan.LeviathanBeats.DEATH, com.groid.cinematics.compat.cataclysm.leviathan.client.LeviathanDeathScript::new);
            CullingCompat.protect(new ResourceLocation("cataclysm", "the_leviathan"));
            CullingCompat.protect(new ResourceLocation("cataclysm", "maledictus"));
            ClientScenes.register(com.groid.cinematics.compat.cataclysm.remnant.RemnantBeats.WAKE, () -> new com.groid.cinematics.compat.cataclysm.remnant.client.RemnantWakeScript(false));
            ClientScenes.register(com.groid.cinematics.compat.cataclysm.remnant.RemnantBeats.WAKE_SHORT, () -> new com.groid.cinematics.compat.cataclysm.remnant.client.RemnantWakeScript(true));
            CullingCompat.protect(new ResourceLocation("cataclysm", "ancient_remnant"));
            CullingCompat.protect(new ResourceLocation("cataclysm", "ignis"));
            CullingCompat.protect(new ResourceLocation("cataclysm", "netherite_monstrosity"));
        }));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ClientTickEvent e) -> {
            if (e.phase == net.minecraftforge.event.TickEvent.Phase.END) com.groid.cinematics.compat.cataclysm.CataFx.sweep();
        });
        MinecraftForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
            if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
                com.groid.cinematics.compat.cataclysm.ignis.client.IgnisStage.beginFrame(e.getPoseStack().last().pose(), e.getCamera().getPosition());
            }
        });
    }
}
