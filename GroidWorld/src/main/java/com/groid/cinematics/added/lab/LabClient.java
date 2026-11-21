package com.groid.cinematics.added.lab;

import com.groid.cinematics.added.lab.entity.mobs.confluct.ConfluctAcidRenderer;
import com.groid.cinematics.added.lab.entity.mobs.confluct.abomination_beam.AbominationBeamRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.aqua_quake_beam.AquaQuakeBeamRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_ball.CatalyticBallRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_beam.CatalyticBeamRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt.CatalyticBoltHomingRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt.CatalyticBoltRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_eruption_beam.CatalyticEruptionBeamRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_eruption_field.CatalyticEruptionFieldRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_field.CatalyticFieldRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_portal.CatalyticPortalRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_strike.CatalyticStrikeRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.eruption_ground_decal.EruptionGroundDecalRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.luna_bolt.LunaBoltRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.radioactive_tree.RadioactiveTreeRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_rock.RisingMagmaRockRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_spike.RisingMagmaSpikeRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.waning_moon.WaningMoonRenderer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.zaevorath_head.ZaevorathHeadRenderer;
import com.groid.cinematics.added.lab.entity.projectiles.aqua_vortex.AquaVortexRenderer;
import com.groid.cinematics.added.lab.entity.projectiles.supernova.supermassive_black_hole.SupermassiveBlackHoleRenderer;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorLaserRenderer;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorPathRenderer;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorRadiusRenderer;
import com.groid.cinematics.added.lab.entity.visual.end_portal_visual.EndPortalVisualRenderer;
import com.groid.cinematics.added.lab.entity.visual.flying_block_visual.TOFlyingBlockVisualRenderer;
import com.groid.cinematics.added.lab.iron.FireballRenderer;
import com.groid.cinematics.added.lab.api.render.RendererNull;
import com.github.alexmodguy.alexscaves.client.render.entity.WaveRenderer;
import com.groid.cinematics.added.lab.particle.AbyssSpikeParticle;
import com.groid.cinematics.added.lab.particle.AcidBubbleEnergyParticle;
import com.groid.cinematics.added.lab.particle.AcidDropEnergyParticle;
import com.groid.cinematics.added.lab.particle.AcidDropParticle;
import com.groid.cinematics.added.lab.particle.AcidicSmokeParticle;
import com.groid.cinematics.added.lab.particle.CursedBlastParticle;
import com.groid.cinematics.added.lab.particle.LavaDropEnergyParticle;
import com.groid.cinematics.added.lab.particle.MoonBubbleEnergyParticle;
import com.groid.cinematics.added.lab.particle.PurpleStarInwardParticle;
import com.groid.cinematics.added.lab.particle.PurpleStarOutwardParticle;
import com.groid.cinematics.added.lab.particle.WaterBubbleEnergyParticle;
import com.groid.cinematics.added.lab.particle.WaterBubbleParticle;
import com.groid.cinematics.added.lab.particle.WaterDropEnergyParticle;
import com.groid.cinematics.added.lab.particle.WaterDropParticle;
import com.groid.cinematics.added.lab.particle.WaterParticle;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarAquaParticle;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarFireParticle;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarLunaParticle;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarNatureParticle;
import com.groid.cinematics.added.lab.particle.charging_trail.ChargingTrailParticle;
import com.groid.cinematics.added.lab.particle.charging_trail_depth.ChargingTrailDepthParticle;
import com.groid.cinematics.added.lab.particle.colorful_bubble.ColorfulBubbleParticle;
import com.groid.cinematics.added.lab.particle.coral_bubble.BlueCoralBubbleParticle;
import com.groid.cinematics.added.lab.particle.coral_bubble.PinkCoralBubbleParticle;
import com.groid.cinematics.added.lab.particle.coral_bubble.RedCoralBubbleParticle;
import com.groid.cinematics.added.lab.particle.coral_bubble.YellowCoralBubbleParticle;
import com.groid.cinematics.added.lab.particle.custom_cozy_smoke.CustomCozySmokeParticle;
import com.groid.cinematics.added.lab.particle.glowing_enchantment.GlowingEnchantmentParticle;
import com.groid.cinematics.added.lab.particle.jump_indicator.JumpIndicatorParticle;
import com.groid.cinematics.added.lab.particle.jump_indicator.JumpIndicatorPurpleParticle;
import com.groid.cinematics.added.lab.particle.reverse_blastwave.ReverseBlastwaveParticle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

/** GROID: the lab's renderers and particle providers (from Travel Optics' TravelopticsRenderers, only what its fights use). */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class LabClient {
    private LabClient() {}

    static void init(IEventBus bus) {
        bus.addListener(LabClient::renderers);
        bus.addListener(LabClient::particles);
        bus.addListener(LabClient::layers);
        MinecraftForge.EVENT_BUS.register(com.groid.cinematics.added.lab.shaders.ImpactFrameHandler.class);
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer((EntityType)LabEntities.ZAEVORATH_BOSS.get(), ZaevorathBossRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.DUNGEON_GUARDIAN.get(), com.groid.cinematics.added.lab.entity.mobs.dungeon_guardian.DungeonGuardianRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.CONFLUCT_ACID.get(), ConfluctAcidRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.AQUA_VORTEX_ENTITY.get(), AquaVortexRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.SUPERMASSIVE_BLACK_HOLE.get(), SupermassiveBlackHoleRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.CATALYTIC_BEAM.get(), CatalyticBeamRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.CATALYTIC_FIELD_AOE.get(), CatalyticFieldRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.CATALYTIC_STRIKE.get(), CatalyticStrikeRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.CATALYTIC_BALL.get(), CatalyticBallRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.CATALYTIC_BOLT.get(), CatalyticBoltRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.CATALYTIC_BOLT_HOMING.get(), CatalyticBoltHomingRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.CATALYTIC_PORTAL.get(), CatalyticPortalRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.ZAEVORATH_HEAD.get(), ZaevorathHeadRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.RADIOACTIVE_TREE.get(), RadioactiveTreeRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.ERUPTION_GROUND_DECAL.get(), EruptionGroundDecalRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.AQUA_QUAKE_BEAM.get(), AquaQuakeBeamRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.CATALYTIC_RAIN_FIELD.get(), NoopRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.ERUPTION_FIREBALL.get(), context -> new FireballRenderer(context, 1.0f));
        event.registerEntityRenderer((EntityType)LabEntities.ELEMENTAL_BURN_EFFECT.get(), RendererNull::new);
        event.registerEntityRenderer((EntityType)LabEntities.ABOMINATION_BEAM.get(), AbominationBeamRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.WANING_MOON.get(), WaningMoonRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.LUNA_BOLT.get(), LunaBoltRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.RISING_MAGMA_ROCK.get(), RisingMagmaRockRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.RISING_MAGMA_SPIKE.get(), RisingMagmaSpikeRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.KEEPER_PROP.get(), com.groid.cinematics.added.lab.entity.mobs.dungeon_guardian.KeeperPropRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.CATALYTIC_ERUPTION_BEAM.get(), CatalyticEruptionBeamRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.CATALYTIC_ERUPTION_FIELD.get(), CatalyticEruptionFieldRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.SCREEN_SHAKE.get(), RendererNull::new);
        event.registerEntityRenderer((EntityType)LabEntities.FLYING_BLOCK.get(), TOFlyingBlockVisualRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.ATTACK_INDICATOR_RADIUS.get(), AttackIndicatorRadiusRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.ATTACK_INDICATOR_PATH.get(), AttackIndicatorPathRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.END_PORTAL_VISUAL.get(), EndPortalVisualRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.ATTACK_INDICATOR_LASER.get(), AttackIndicatorLaserRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.EXTENDED_WAVE.get(), WaveRenderer::new);
        event.registerEntityRenderer((EntityType)LabEntities.TARGET_AREA.get(), NoopRenderer::new);
    }

    private static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CatalyticBallRenderer.MODEL_LAYER_LOCATION, CatalyticBallRenderer::createBodyLayer);
    }

    private static void particles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet((ParticleType)LabParticles.CURSED_BLAST.get(), CursedBlastParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.ABYSS_SPIKE_PARTICLE.get(), AbyssSpikeParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.WATER_PARTICLE.get(), WaterParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.WATER_BUBBLE_PARTICLE.get(), WaterBubbleParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.WATER_DROP_PARTICLE.get(), WaterDropParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.ACID_DROP_PARTICLE.get(), AcidDropParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.BLUE_CORAL_BUBBLE_PARTICLE.get(), BlueCoralBubbleParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.YELLOW_CORAL_BUBBLE_PARTICLE.get(), YellowCoralBubbleParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.RED_CORAL_BUBBLE_PARTICLE.get(), RedCoralBubbleParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.PINK_CORAL_BUBBLE_PARTICLE.get(), PinkCoralBubbleParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.GLOWING_ENCHANT.get(), GlowingEnchantmentParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.PURPLE_STAR_INWARD_PARTICLE.get(), PurpleStarInwardParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.PURPLE_STAR_OUTWARD_PARTICLE.get(), PurpleStarOutwardParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.COLORFUL_BUBBLE.get(), ColorfulBubbleParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.REVERSE_BLASTWAVE.get(), ReverseBlastwaveParticle.Provider::new);
        event.registerSpecial((ParticleType)LabParticles.CHARGING_TRAIL.get(), (ParticleProvider)new ChargingTrailParticle.Provider());
        event.registerSpecial((ParticleType)LabParticles.CHARGING_TRAIL_DEPTH.get(), (ParticleProvider)new ChargingTrailDepthParticle.Provider());
        event.registerSpriteSet((ParticleType)LabParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(), AcidBubbleEnergyParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(), WaterBubbleEnergyParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.ACIDIC_SMOKE_PARTICLE.get(), AcidicSmokeParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.CUSTOM_COZY_SMOKE.get(), CustomCozySmokeParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.ACID_DROP_ENERGY_PARTICLE.get(), AcidDropEnergyParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.WATER_DROP_ENERGY_PARTICLE.get(), WaterDropEnergyParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.LAVA_DROP_ENERGY_PARTICLE.get(), LavaDropEnergyParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.ANIMATED_STAR_AQUA.get(), AnimatedStarAquaParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.ANIMATED_STAR_FIRE.get(), AnimatedStarFireParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.ANIMATED_STAR_NATURE.get(), AnimatedStarNatureParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.MOON_BUBBLE_ENERGY.get(), MoonBubbleEnergyParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.ANIMATED_STAR_LUNA.get(), AnimatedStarLunaParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.JUMP_INDICATOR.get(), JumpIndicatorParticle.Provider::new);
        event.registerSpriteSet((ParticleType)LabParticles.JUMP_INDICATOR_PURPLE.get(), JumpIndicatorPurpleParticle.Provider::new);
    }
}
