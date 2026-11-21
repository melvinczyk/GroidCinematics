package com.groid.cinematics.added.specialmobs.client;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialBlazeRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialCreeperRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialEndermanRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialGhastRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialMagmaCubeRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialSilverfishRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialSkeletonRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialSlimeRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialSpiderRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialWitchRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.family.SpecialZombieRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.projectile.BugSpitRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.species.ArmoredBlazeRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.species.ImplodingCreeperRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.species.NinjaSkeletonRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.species.PotionSlimeRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.species.RunicEndermanRenderer;
import com.groid.cinematics.added.specialmobs.client.renderer.entity.species.SpecialZombieVillagerRenderer;
import com.groid.cinematics.added.specialmobs.core.register.SMEntities;
import com.groid.cinematics.added.specialmobs.entity.blaze.ArmoredBlazeEntity;
import com.groid.cinematics.added.specialmobs.entity.creeper.ImplodingCreeperEntity;
import com.groid.cinematics.added.specialmobs.entity.enderman.RunicEndermanEntity;
import com.groid.cinematics.added.specialmobs.entity.skeleton.NinjaSkeletonEntity;
import com.groid.cinematics.added.specialmobs.entity.slime.PotionSlimeEntity;
import com.groid.cinematics.added.specialmobs.entity.witherskeleton.NinjaWitherSkeletonEntity;
import com.groid.cinematics.added.specialmobs.entity.zombie.MadScientistZombieEntity;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.model.CreeperModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * GROID: Special Mobs' ClientRegister, for the ported species: the outer-layer model definitions and the renderers (a family's renderer for each of its
 * species, a species' own where it has one). Registered from SpecialMobsBoot; the fishing-rod property, boats, piglins and config button are cut.
 */
public final class SpecialMobsClient {
   private SpecialMobsClient() {}

   public static void init(IEventBus modBus) {
      modBus.addListener(SpecialMobsClient::layers);
      modBus.addListener(SpecialMobsClient::renderers);
   }

   private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
      event.registerLayerDefinition(SMModelLayers.CREEPER_OUTER_LAYER, () -> CreeperModel.createBodyLayer(new CubeDeformation(0.25F)));
      event.registerLayerDefinition(SMModelLayers.BLAZE_OUTER_LAYER, () -> SMModelLayers.blazeBodyLayer(new CubeDeformation(0.25F)));
      event.registerLayerDefinition(SMModelLayers.BLAZE_OUTER_ARMOR_LAYER, () -> SMModelLayers.blazeBodyLayer(new CubeDeformation(1.0F)));
      event.registerLayerDefinition(SMModelLayers.ENDERMAN_OUTER_LAYER, () -> SMModelLayers.endermanBodyLayer(new CubeDeformation(0.25F)));
      event.registerLayerDefinition(SMModelLayers.GHAST_OUTER_LAYER, () -> SMModelLayers.ghastBodyLayer(new CubeDeformation(0.25F)));
      event.registerLayerDefinition(SMModelLayers.MAGMA_CUBE_OUTER_LAYER, () -> SMModelLayers.magmaCubeBodyLayer(new CubeDeformation(0.25F)));
      event.registerLayerDefinition(SMModelLayers.SILVERFISH_OUTER_LAYER, () -> SMModelLayers.silverfishBodyLayer(new CubeDeformation(0.25F)));
      event.registerLayerDefinition(SMModelLayers.SLIME_OUTER_LAYER, () -> SMModelLayers.slimeOuterBodyLayer(new CubeDeformation(0.25F)));
      event.registerLayerDefinition(SMModelLayers.SPIDER_OUTER_LAYER, () -> SMModelLayers.spiderBodyLayer(new CubeDeformation(0.25F)));
   }

   private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
      Set<MobFamily.Species<?>> own = new HashSet<>();
      species(event, own, ArmoredBlazeEntity.SPECIES, ArmoredBlazeRenderer::new);
      species(event, own, ImplodingCreeperEntity.SPECIES, ImplodingCreeperRenderer::new);
      species(event, own, MadScientistZombieEntity.SPECIES, SpecialZombieVillagerRenderer::new);
      species(event, own, NinjaSkeletonEntity.SPECIES, ctx -> new NinjaSkeletonRenderer(ctx, ModelLayers.SKELETON));
      species(event, own, NinjaWitherSkeletonEntity.SPECIES, ctx -> new NinjaSkeletonRenderer(ctx, ModelLayers.WITHER_SKELETON));
      species(event, own, PotionSlimeEntity.SPECIES, PotionSlimeRenderer::new);
      species(event, own, RunicEndermanEntity.SPECIES, RunicEndermanRenderer::new);
      family(event, own, MobFamily.CREEPER, SpecialCreeperRenderer::new);
      family(event, own, MobFamily.ZOMBIE, SpecialZombieRenderer::new);
      family(event, own, MobFamily.SKELETON, ctx -> new SpecialSkeletonRenderer(ctx, ModelLayers.SKELETON));
      family(event, own, MobFamily.WITHER_SKELETON, ctx -> new SpecialSkeletonRenderer(ctx, ModelLayers.WITHER_SKELETON));
      family(event, own, MobFamily.SLIME, SpecialSlimeRenderer::new);
      family(event, own, MobFamily.MAGMA_CUBE, SpecialMagmaCubeRenderer::new);
      family(event, own, MobFamily.SPIDER, SpecialSpiderRenderer::new);
      family(event, own, MobFamily.CAVE_SPIDER, SpecialSpiderRenderer::new);
      family(event, own, MobFamily.SILVERFISH, SpecialSilverfishRenderer::new);
      family(event, own, MobFamily.ENDERMAN, SpecialEndermanRenderer::new);
      family(event, own, MobFamily.WITCH, SpecialWitchRenderer::new);
      family(event, own, MobFamily.GHAST, SpecialGhastRenderer::new);
      family(event, own, MobFamily.BLAZE, SpecialBlazeRenderer::new);
      entity(event, SMEntities.BUG_SPIT.get(), BugSpitRenderer::new);
   }

   @SuppressWarnings("rawtypes")
   private static void family(EntityRenderersEvent.RegisterRenderers event, Set<MobFamily.Species<?>> own, MobFamily<?, ?> family, EntityRendererProvider factory) {
      for (MobFamily.Species<?> s : family.variants) {
         if (!own.contains(s)) species(event, own, s, factory);
      }
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static void species(EntityRenderersEvent.RegisterRenderers event, Set<MobFamily.Species<?>> own, MobFamily.Species<?> species, EntityRendererProvider factory) {
      own.add(species);
      event.registerEntityRenderer((EntityType) species.entityType.get(), factory);
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static <T extends Entity> void entity(EntityRenderersEvent.RegisterRenderers event, EntityType<T> type, EntityRendererProvider factory) {
      event.registerEntityRenderer(type, factory);
   }
}
