package com.groid.cinematics.added.mebahel;

import com.groid.cinematics.added.mebahel.draugr.block.block_scan.BlockScanRenderer;
import com.groid.cinematics.added.mebahel.draugr.entity.draugr.DraugrRenderer;
import com.groid.cinematics.added.mebahel.draugr.entity.draugr_archer.DraugrArcherRenderer;
import com.groid.cinematics.added.mebahel.draugr.entity.draugr_overlord.DraugrOverlordRenderer;
import com.groid.cinematics.added.mebahel.draugr.entity.draugr_scourge.DraugrScourgeRenderer;
import com.groid.cinematics.added.mebahel.draugr.entity.draugr_wight.DraugrWightRenderer;
import com.groid.cinematics.added.mebahel.draugr.entity.flame_atronach.FlameAtronachRenderer;
import com.groid.cinematics.added.mebahel.draugr.entity.infernal_draugr.InfernalDraugrRenderer;
import com.groid.cinematics.added.mebahel.draugr.entity.skeleton_warrior.SkeletonWarriorHeadRenderer;
import com.groid.cinematics.added.mebahel.draugr.entity.skeleton_warrior.SkeletonWarriorRenderer;
import com.groid.cinematics.added.mebahel.draugr.particle.FallingFlameParticle;
import com.groid.cinematics.added.mebahel.draugr.particle.GroundFlameBurstParticle;
import com.groid.cinematics.added.mebahel.draugr.particle.SnowFlakeParticle;
import com.groid.cinematics.added.mebahel.draugr.projectile.FrostSpikeProjectileRenderer;
import com.groid.cinematics.added.mebahel.draugr.projectile.FrostbiteProjectileRenderer;
import com.groid.cinematics.added.mebahel.draugr.projectile.ebony_arrow.EbonyArrowRenderer;
import com.groid.cinematics.added.mebahel.draugr.projectile.firebolt_projectile.FireBoltProjectileRenderer;
import com.groid.cinematics.added.mebahel.dwarven.block.dwemer_metal_pipe_gear.DwarvenMetalPipeGearRenderer;
import com.groid.cinematics.added.mebahel.dwarven.entity.dwarven_centurion.DwarvenCenturionRenderer;
import com.groid.cinematics.added.mebahel.dwarven.entity.dwarven_sphere.DwarvenSphereRenderer;
import com.groid.cinematics.added.mebahel.dwarven.entity.dwarven_spider.DwarvenSpiderRenderer;
import com.groid.cinematics.added.mebahel.dwarven.entity.dwarven_spider_guardian.DwarvenSpiderGuardianRenderer;
import com.groid.cinematics.added.mebahel.dwarven.particle.SteamParticle;
import com.groid.cinematics.added.mebahel.dwarven.projectiles.dwemer_centurion.SteamProjectileRenderer;
import com.groid.cinematics.added.mebahel.dwarven.projectiles.ebony_arrow.DwarvenArrowRenderer;
import com.groid.cinematics.added.mebahel.dwarven.sound.DwemerSphereWalkSoundHandler;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** GROID: the two mods' client initializers (renderers, block-entity renderers, particles, the sphere's rolling sound), for Forge. */
public final class MebahelClient {
   private MebahelClient() {}

   static void init(IEventBus modBus) {
      modBus.addListener(MebahelClient::renderers);
      modBus.addListener(MebahelClient::particles);
      modBus.addListener(MebahelClient::setup);
      MinecraftForge.EVENT_BUS.addListener(DwemerSphereWalkSoundHandler::onClientTick);
   }

   private static void renderers(EntityRenderersEvent.RegisterRenderers e) {
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities.STEAM_PROJECTILE, SteamProjectileRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities.DWARVEN_ARROW, DwarvenArrowRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities.DWARVEN_SPHERE, DwarvenSphereRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities.DWARVEN_CENTURION, DwarvenCenturionRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities.DWARVEN_SPIDER, DwarvenSpiderRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities.DWARVEN_SPIDER_GUARDIAN, DwarvenSpiderGuardianRenderer::new);
      e.registerBlockEntityRenderer(com.groid.cinematics.added.mebahel.dwarven.block.entity.ModBlockEntities.DWARVEN_METAL_PIPE_GEAR, DwarvenMetalPipeGearRenderer::new);

      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.BLOCK_SCAN_ENTITY, BlockScanRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.DRAUGR_OVERLORD, DraugrOverlordRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.SKELETON_WARRIOR_HEAD, SkeletonWarriorHeadRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.SKELETON_WARRIOR, SkeletonWarriorRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.DRAUGR_SCOURGE, DraugrScourgeRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.DRAUGR_WIGHT, DraugrWightRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.DRAUGR_ARCHER, DraugrArcherRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.DRAUGR, DraugrRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.FLAME_ATRONACH, FlameAtronachRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.INFERNAL_DRAUGR, InfernalDraugrRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.FROSTBITE_PROJECTILE, FrostbiteProjectileRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.FROST_SPIKE_PROJECTILE, FrostSpikeProjectileRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.FIREBOLT_PROJECTILE, FireBoltProjectileRenderer::new);
      e.registerEntityRenderer(com.groid.cinematics.added.mebahel.draugr.entity.ModEntities.EBONY_ARROW, EbonyArrowRenderer::new);
   }

   private static void particles(RegisterParticleProvidersEvent e) {
      e.registerSpriteSet(com.groid.cinematics.added.mebahel.dwarven.particle.ModParticles.STEAM_PARTICLE, SteamParticle.Factory::new);
      e.registerSpriteSet(com.groid.cinematics.added.mebahel.draugr.particle.ModParticles.SNOWFLAKE_PARTICLE, SnowFlakeParticle.Factory::new);
      e.registerSpriteSet(com.groid.cinematics.added.mebahel.draugr.particle.ModParticles.SNOWFLAKE_HAND_PARTICLE, SnowFlakeParticle.Factory::new);
      e.registerSpriteSet(com.groid.cinematics.added.mebahel.draugr.particle.ModParticles.FLAME_ATRONACH_HAND_PARTICLE, FallingFlameParticle.Factory::new);
      e.registerSpriteSet(com.groid.cinematics.added.mebahel.draugr.particle.ModParticles.GROUND_FLAME_PARTICLE, GroundFlameBurstParticle.Factory::new);
   }

   /** The plants are cut-out (their models name no render type: Fabric's BlockRenderLayerMap did this in Elder Scrolls Core's client). */
   @SuppressWarnings("deprecation")
   private static void setup(FMLClientSetupEvent e) {
      e.enqueueWork(() -> {
         for (var b : new net.minecraft.world.level.block.Block[]{com.groid.cinematics.added.mebahel.core.block.ModBlocks.GLOWING_WALL_MUSHROOM,
               com.groid.cinematics.added.mebahel.core.block.ModBlocks.CRIMSON_NIRNROOT, com.groid.cinematics.added.mebahel.core.block.ModBlocks.NIRNROOT,
               com.groid.cinematics.added.mebahel.core.block.ModBlocks.DEATHBELL, com.groid.cinematics.added.mebahel.core.block.ModBlocks.HANGING_MOSS,
               com.groid.cinematics.added.mebahel.core.block.ModBlocks.HANGING_MOSS_PLANT}) {
            ItemBlockRenderTypes.setRenderLayer(b, RenderType.cutout());
         }
      });
   }
}
