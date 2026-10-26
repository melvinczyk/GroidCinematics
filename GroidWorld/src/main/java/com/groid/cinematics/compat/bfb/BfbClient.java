package com.groid.cinematics.compat.bfb;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.compat.bfb.helvar.HelvarBeats;
import com.groid.cinematics.compat.bfb.helvar.client.HelvarAura;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import com.groid.cinematics.compat.bfb.helvar.client.HelvarDeathScript;
import com.groid.cinematics.compat.bfb.helvar.client.HelvarFallScript;
import com.groid.cinematics.compat.bfb.helvar.client.HelvarIntroScript;
import com.groid.cinematics.compat.bfb.helvar.client.HelvarMusic;
import com.groid.cinematics.compat.bfb.helvar.client.HelvarRenderer;
import com.groid.cinematics.compat.bfb.helvar.client.HelvarShots;
import com.groid.cinematics.compat.bfb.helvar.client.HelvarVillainScript;
import com.groid.cine.client.ClientScenes;
import com.groid.cine.client.CullingCompat;
import com.groid.cinematics.cinema.dev.AutoShot;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.unusual.block_factorys_bosses.client.camera.BossesRiseClientCinematicCamera;
import net.unusual.block_factorys_bosses.init.BossesRiseEntities;

import java.util.Set;

/**
 * Block Factory's Bosses, client side: Helvar's scene scripts and his renderer (ours over theirs, so scenes can pose him).
 * While one of his scenes plays, Block Factory's own cinematic camera is kept off; its voiced cinematic sounds (intro,
 * fake death, resurrection, death) are never played, ours replacing them (his combat sounds are left alone).
 */
final class BfbClient {
    /** Block Factory's own cinematic voice lines: ours replace them. */
    private static final Set<String> REPLACED = Set.of("entity.knight.intro", "entity.knight.resurrection", "entity.knight.fake_death",
            "entity.knight.death");

    private BfbClient() {}

    /** His sword in a player's hands: the sword of his own model, at his scale for them; steel, or lit with souls (his phase 2 texture). */
    private static void weapon() {
        var sword = new ResourceLocation("block_factorys_bosses", "knight_sword");
        String tex = "textures/entity/knight_boss";
        com.groid.cinematics.gear.weapon.client.WeaponModels.geo(sword, com.groid.cinematics.GroidCinematics.id("item/weapon/helvar_sword"),
                new com.groid.cinematics.gear.weapon.client.GeoWeapon(com.groid.cinematics.GroidCinematics.id("geo/weapon/helvar_sword.geo.json"), 1.0F,
                        new ResourceLocation[] {new ResourceLocation("block_factorys_bosses", tex + ".png"), new ResourceLocation("block_factorys_bosses", tex + "_phase2.png")},
                        new ResourceLocation[] {new ResourceLocation("block_factorys_bosses", tex + "_emissive.png"),
                                new ResourceLocation("block_factorys_bosses", tex + "_phase2_emissive.png")}));
        com.groid.cinematics.gear.weapon.client.WeaponHud.marks("block_factorys_bosses:knight_sword#0", "block_factorys_bosses:large_sword|minecraft:blaze_powder", "block_factorys_bosses:anchor|minecraft:anvil");
        com.groid.cinematics.gear.weapon.client.WeaponHud.marks("block_factorys_bosses:knight_sword#1", "block_factorys_bosses:dagger|minecraft:echo_shard", "block_factorys_bosses:kraken_trident_item|minecraft:trident");
    }

    static void init(IEventBus modBus) {
        weapon();
        if (AutoShot.mode().startsWith("helvar")) {
            AutoShot.otherPlan = HelvarShots::plan;
            // a fresh superflat world each run (the gradle task deletes it), one arena placed clean in it
            AutoShot.world = "helvar_flat";
            AutoShot.flat = true;
            if (AutoShot.mode().startsWith("helvaropening")) {            // the opening: a normal generated world, each part where it belongs
                AutoShot.world = "opening_real";
                AutoShot.flat = false;
            }
            if (AutoShot.mode().equals("helvartableau")) {              // staged in the Nether: a flat soul sand valley of its own
                AutoShot.world = "helvar_tableau";
                AutoShot.netherFlat = true;
            }
        }
        // registered after Block Factory's (mods.toml: AFTER), so ours is the one kept
        modBus.addListener(EventPriority.LOWEST, (EntityRenderersEvent.RegisterRenderers e) ->
                e.registerEntityRenderer(BossesRiseEntities.UNDERWORLD_KNIGHT.get(), HelvarRenderer::new));
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            // the scenes that stand alone in the dark: only their own sounds are heard
            ClientScenes.hush(k -> k.equals(HelvarBeats.VILLAIN) || k.equals(HelvarBeats.WATCHER) || k.equals(HelvarBeats.PALADIN)
                    || k.startsWith(com.groid.cinematics.compat.bfb.helvar.HelvarOpening.KEY));
            // the opening's four, in their own skins and gear
            com.groid.cine.fx.PlayerActor.cast(com.groid.cinematics.GroidCinematics.id("opening/players.json"));
            ClientScenes.register(HelvarBeats.INTRO, HelvarIntroScript::new);
            ClientScenes.register(HelvarBeats.FALL, HelvarFallScript::new);
            ClientScenes.register(HelvarBeats.DEATH, () -> new HelvarDeathScript(false));
            ClientScenes.register(HelvarBeats.FINAL, () -> new HelvarDeathScript(true));
            ClientScenes.register(HelvarBeats.VILLAIN, HelvarVillainScript::new);
            ClientScenes.register(HelvarBeats.WATCHER, com.groid.cinematics.compat.bfb.helvar.client.HelvarWatcherScript::new);
            ClientScenes.register(HelvarBeats.PALADIN, com.groid.cinematics.compat.bfb.helvar.client.HelvarPaladinScript::new);
            ClientScenes.register(HelvarBeats.TABLEAU, com.groid.cinematics.compat.bfb.helvar.client.HelvarTableauScript::new);
            for (var part : com.groid.cinematics.compat.bfb.helvar.HelvarOpening.Part.values())
                ClientScenes.register(part.key(), () -> new com.groid.cinematics.compat.bfb.helvar.client.OpeningScript(part));
            CullingCompat.protect(new ResourceLocation("block_factorys_bosses", "underworld_knight"));
            // the pile of bones he sits on: drawn in every scene of his, however wide the shot (it was culled out of his intro)
            CullingCompat.protect(new ResourceLocation("block_factorys_bosses", "pile_of_bones"));
            com.groid.cine.client.CineVisible.always(new ResourceLocation("block_factorys_bosses", "pile_of_bones"), k -> k.startsWith("helvar"));
        }));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase != TickEvent.Phase.END) return;
            if (helvarScene() && BossesRiseClientCinematicCamera.isCameraActive()) BossesRiseClientCinematicCamera.stopCinematicCamera();
            if (CineConfig.on(CineConfig.HELVAR)) {
                HelvarAura.tick();
                HelvarMusic.tick();
            }
        });
        MinecraftForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
            if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || !CineConfig.on(CineConfig.HELVAR)) return;
            HelvarAura.render(e.getPoseStack(), Minecraft.getInstance().renderBuffers().bufferSource(), e.getCamera().getPosition(), e.getPartialTick());
        });
        MinecraftForge.EVENT_BUS.addListener((PlaySoundEvent e) -> {
            var s = e.getSound();
            // ours replace them always (his death and fall cue their sound a tick before our scene reaches the client)
            if (s == null || !CineConfig.on(CineConfig.HELVAR)) return;
            var id = s.getLocation();
            if (id.getNamespace().equals("block_factorys_bosses") && REPLACED.contains(id.getPath()) || HelvarMusic.replaces(id)) e.setSound(null);
        });
    }

    private static boolean helvarScene() {
        return ClientScenes.running(HelvarBeats.INTRO) || ClientScenes.running(HelvarBeats.FALL) || ClientScenes.running(HelvarBeats.DEATH) || ClientScenes.running(HelvarBeats.FINAL)
                || ClientScenes.running(HelvarBeats.VILLAIN) || ClientScenes.running(HelvarBeats.WATCHER) || ClientScenes.running(HelvarBeats.PALADIN) || ClientScenes.running(HelvarBeats.TABLEAU);
    }
}
