package com.groid.cinematics.compat.vzling.wraith;

import com.groid.cinematics.compat.vzling.wraith.client.model.SoulSkeletonModel;
import com.groid.cinematics.compat.vzling.wraith.client.model.item.WraithGreatswordItemModel;
import com.groid.cinematics.compat.vzling.wraith.client.model.item.WraithMaceItemModel;
import com.groid.cinematics.compat.vzling.wraith.client.model.wraith.AncientWraithModel;
import com.groid.cinematics.compat.vzling.wraith.client.renderer.SoulSkeletonRenderer;
import com.groid.cinematics.compat.vzling.wraith.client.renderer.wraith.AncientWraithRenderer;
import com.groid.cinematics.compat.vzling.wraith.client.trail.TrailManager;
import com.groid.cinematics.compat.vzling.wraith.client.trail.emitter.SlashTrailEmitter;
import com.groid.cinematics.compat.vzling.wraith.client.util.ModelAnchorUtil;
import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import com.groid.cinematics.compat.vzling.wraith.entity.boss.AncientWraithEntity;
import com.groid.cinematics.compat.vzling.wraith.init.ModEffect;
import com.groid.cinematics.compat.vzling.wraith.init.ModEntity;
import com.groid.cinematics.compat.vzling.wraith.init.ModItem;
import com.groid.cinematics.compat.vzling.wraith.init.ModParticle;
import com.groid.cinematics.compat.vzling.wraith.init.ModSoundEvent;
import com.groid.cinematics.core.command.CineCommand;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.LayerDefinitions;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/**
 * GROID: the Ancient Wraith from Anka Mobs by Lenf, shuixingshow and maple_leaf (2.1, ported with the authors' permission; docs/notices/NOTICE-ankamobs.txt), with the
 * Soul Skeletons he raises. He is built on the vzling library (its skills, animation and boss base), so he lives here and is switched on only when vzling is
 * loaded. A memory boss: never spawned by the world, no altar, no tokens, no treasure chest. {@code /groid wraith summon|cleanup}.
 * Not ported: the Purgatorite Flower, the Demagic Skull, their items, armour, altars, music discs, the black hole shader and the squash render mixins.
 */
public final class WraithCompat {
    private WraithCompat() {}

    public static void init(IEventBus modBus) {
        ModEntity.ENTITY_TYPES.register(modBus);
        ModItem.ITEMS.register(modBus);
        ModEffect.MOB_EFFECTS.register(modBus);
        ModSoundEvent.SOUND_EVENTS.register(modBus);
        ModParticle.PARTICLE_TYPES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(ModEntity.ANCIENT_WRAITH.get(), AncientWraithEntity.createAttributes().build());
            e.put(ModEntity.SOUL_SKELETON.get(), SoulSkeletonEntity.createAttributes().build());
        });
        CineCommand.branch(WraithCommands::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> {
                e.registerLayerDefinition(AncientWraithModel.LAYER_LOCATION, AncientWraithModel::createBodyLayer);
                e.registerLayerDefinition(WraithMaceItemModel.LAYER_LOCATION, WraithMaceItemModel::createBodyLayer);
                e.registerLayerDefinition(WraithGreatswordItemModel.LAYER_LOCATION, WraithGreatswordItemModel::createBodyLayer);
                e.registerLayerDefinition(SoulSkeletonModel.LAYER_LOCATION, SoulSkeletonModel::createBodyLayer);
                e.registerLayerDefinition(SoulSkeletonModel.LAYER_LOCATION_O, () -> LayerDefinition.create(HumanoidModel.createMesh(LayerDefinitions.OUTER_ARMOR_DEFORMATION, 0.0F), 64, 32));
                e.registerLayerDefinition(SoulSkeletonModel.LAYER_LOCATION_I, () -> LayerDefinition.create(HumanoidModel.createMesh(LayerDefinitions.INNER_ARMOR_DEFORMATION, 0.0F), 64, 32));
            });
            modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
                e.registerEntityRenderer(ModEntity.ANCIENT_WRAITH.get(), AncientWraithRenderer::new);
                e.registerEntityRenderer(ModEntity.SOUL_SKELETON.get(), SoulSkeletonRenderer::new);
            });
            modBus.addListener((RegisterParticleProvidersEvent e) -> e.registerSpecial(ModParticle.SLASH_TRAIL.get(), new SlashTrailEmitter.Provider()));
            // their ClientEvent, cut to the slash trail: model anchors are captured after each living render, the trails tick and draw after particles
            MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
                if (e.phase != TickEvent.Phase.END) return;
                if (Minecraft.getInstance().level == null) ModelAnchorUtil.clear();
                TrailManager.tick(Minecraft.getInstance().level);
            });
            MinecraftForge.EVENT_BUS.addListener((RenderLivingEvent.Post<?, ?> e) -> ModelAnchorUtil.capture(e.getEntity(), e.getPartialTick()));
            MinecraftForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
                if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES)
                    TrailManager.render(Minecraft.getInstance().renderBuffers().bufferSource(), e.getPoseStack(), e.getCamera(), e.getPartialTick());
            });
        }
    }
}
