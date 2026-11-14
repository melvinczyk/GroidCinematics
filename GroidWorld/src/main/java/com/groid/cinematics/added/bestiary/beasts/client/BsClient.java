package com.groid.cinematics.added.bestiary.beasts.client;

import com.groid.cinematics.added.bestiary.SkarrnMod;
import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.ColossusIce;
import com.groid.cinematics.added.bestiary.beasts.Telegraph;
import com.groid.cinematics.added.bestiary.client.fx.AshFlakeParticle;
import com.groid.cinematics.added.bestiary.client.fx.FxManager;
import com.groid.cinematics.added.bestiary.client.render.LightningSpearRenderer;
import com.groid.cinematics.added.bestiary.client.render.SkarrnCorpseRenderer;
import com.groid.cinematics.added.bestiary.client.render.SkarrnRenderer;
import com.groid.cinematics.added.bestiary.client.rig.SkarrnAssets;
import com.groid.cinematics.added.bestiary.fx.FxPayload;
import com.groid.cinematics.added.bestiary.fx.SkarrnParticles;
import com.groid.cinematics.added.bestiary.neo.Bus;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.event.ClientTickEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.event.RegisterGuiLayersEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.event.RenderLevelStageEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.gui.VanillaGuiLayers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** GROID: by hand, the client half of Vaskar's Bestiary's BeastsClient, SkarrnClient and the shim's ForgeClient, for the six bosses only (tools/port_bestiary.py). */
public final class BsClient {
    private static final Bus BUS = Bus.INSTANCE;

    private BsClient() {}

    public static void init(IEventBus modBus) {
        for (Class<?> c : new Class<?>[]{Bolts.class, Chunks.class, ColossusFog.class, RotmireFog.class, Shake.class, SkyFire.class, Telegraphs.class, Wards.class})
            BUS.register(c);
        modBus.addListener((FMLClientSetupEvent e) -> {
            Telegraph.CLIENT = Telegraphs::add;
            BeastFx.CLIENT = BeastParticle::batch;
            FxPayload.CLIENT = FxManager::spawn;
            BUS.addListener(ClientTickEvent.Post.class, FxManager::onTick);
            BUS.addListener(RenderLevelStageEvent.class, FxManager::onRender);
        });
        modBus.addListener(BsClient::renderers);
        modBus.addListener(BsClient::layers);
        modBus.addListener(BsClient::particles);
        modBus.addListener((RegisterClientReloadListenersEvent e) -> e.registerReloadListener(new SkarrnAssets()));
        modBus.addListener((RegisterGuiOverlaysEvent e) -> {
            RegisterGuiLayersEvent l = new RegisterGuiLayersEvent(e);
            l.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, new ResourceLocation("groidcinematics", "bs_ink"), InkOverlay::render);
            l.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, new ResourceLocation("groidcinematics", "bs_beast_fall"), InkOverlay::fall);
        });
        var game = MinecraftForge.EVENT_BUS;
        game.addListener((TickEvent.ClientTickEvent e) -> BUS.post(e.phase == TickEvent.Phase.START ? new ClientTickEvent.Pre() : new ClientTickEvent.Post()));
        game.addListener((net.minecraftforge.client.event.RenderLevelStageEvent e) -> {
            RenderLevelStageEvent.Stage s = stage(e.getStage());
            if (s != null) BUS.post(new RenderLevelStageEvent(s, e));
        });
    }

    private static RenderLevelStageEvent.Stage stage(net.minecraftforge.client.event.RenderLevelStageEvent.Stage s) {
        var F = net.minecraftforge.client.event.RenderLevelStageEvent.Stage.class;
        if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_SKY) return RenderLevelStageEvent.Stage.AFTER_SKY;
        if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS) return RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS;
        if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_ENTITIES) return RenderLevelStageEvent.Stage.AFTER_ENTITIES;
        if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES;
        if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS;
        if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_PARTICLES) return RenderLevelStageEvent.Stage.AFTER_PARTICLES;
        if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_WEATHER) return RenderLevelStageEvent.Stage.AFTER_WEATHER;
        if (s == net.minecraftforge.client.event.RenderLevelStageEvent.Stage.AFTER_LEVEL) return RenderLevelStageEvent.Stage.AFTER_LEVEL;
        return null;
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(Beasts.SAND_MAW.get(), SandMawRenderer::new);
        e.registerEntityRenderer(Beasts.DEEP_MOTHER.get(), DeepMotherRenderer::new);
        e.registerEntityRenderer(Beasts.DEEP_ARM.get(), DeepArmRenderer::new);
        e.registerEntityRenderer(Beasts.INK_GLOB.get(), NoopRenderer::new);
        e.registerEntityRenderer(Beasts.METEOR.get(), MeteorRenderer::new);
        e.registerEntityRenderer(Beasts.EMBER_HEART.get(), EmberHeartRenderer::new);
        e.registerEntityRenderer(Beasts.TRAP_CROWN.get(), TrapCrownRenderer::new);
        e.registerEntityRenderer(Beasts.ACID_BLOB.get(), AcidBlobRenderer::new);
        e.registerEntityRenderer(Beasts.ACID_SPLAT.get(), AcidSplatRenderer::new);
        e.registerEntityRenderer(Beasts.ICE_COLOSSUS.get(), IceColossusRenderer::new);
        e.registerEntityRenderer(ColossusIce.SHARD.get(), IceShardRenderer::new);
        e.registerEntityRenderer(Beasts.CORPSE.get(), BeastCorpseRenderer::new);
        e.registerEntityRenderer(Beasts.POWER_BLOCK.get(), com.groid.cinematics.added.bestiary.ability.client.PowerBlockRenderer::new);
        e.registerEntityRenderer(SkarrnMod.SKARRN.get(), SkarrnRenderer::new);
        e.registerEntityRenderer(SkarrnMod.LIGHTNING_SPEAR.get(), LightningSpearRenderer::new);
        e.registerEntityRenderer(SkarrnMod.SKARRN_CORPSE.get(), SkarrnCorpseRenderer::new);
    }

    private static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        BeastModel.register(e, "sand_maw", "deep_mother", "deep_arm", "ember_heart", "ice_colossus", "ice_shard", "trap_crown", "frost_shard");
        e.registerLayerDefinition(AcidBlobRenderer.CORE_LAYER, AcidBlobRenderer::coreLayer);
        e.registerLayerDefinition(AcidBlobRenderer.SHELL_LAYER, AcidBlobRenderer::shellLayer);
    }

    private static void particles(RegisterParticleProvidersEvent e) {
        e.registerSpriteSet(BeastFx.SMOKE.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.SMOKE));
        e.registerSpriteSet(BeastFx.FLAME.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.FLAME));
        e.registerSpriteSet(BeastFx.THICK.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.THICK));
        e.registerSpriteSet(BeastFx.FIRE.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.FIRE));
        e.registerSpecial(BeastFx.CHUNK.get(), new Chunks.Provider());
        e.registerSpecial(BeastFx.BOLT.get(), new Bolts.Provider());
        e.registerSpecial(BeastFx.RIFT.get(), new Bolts.RiftProvider());
        e.registerSpecial(BeastFx.SKYFIRE.get(), new SkyFire.Provider());
        e.registerSpecial(BeastFx.WARD.get(), new Wards.Provider());
        e.registerSpriteSet(BeastFx.EMBER.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.EMBER));
        e.registerSpriteSet(BeastFx.FIERY.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.FIERY));
        e.registerSpriteSet(BeastFx.SPARK.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.SPARK));
        e.registerSpriteSet(BeastFx.FROST.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.FROST));
        e.registerSpriteSet(BeastFx.SHARD.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.SHARD));
        e.registerSpriteSet(BeastFx.SAND.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.SAND));
        e.registerSpriteSet(BeastFx.SPRAY.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.SPRAY));
        e.registerSpriteSet(BeastFx.INK.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.INK));
        e.registerSpriteSet(BeastFx.MAGMA.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.MAGMA));
        e.registerSpriteSet(BeastFx.DUST.get(), s -> new BeastParticle.Provider(s, BeastParticle.Kind.DUST));
        e.registerSpriteSet(SkarrnParticles.ASH_FLAKE.get(), AshFlakeParticle.Drift::new);
        e.registerSpriteSet(SkarrnParticles.ASH_PUFF.get(), AshFlakeParticle.Puff::new);
    }
}
