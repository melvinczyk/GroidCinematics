package com.groid.cinematics.added.monsterexpansion.event;

import com.groid.cinematics.added.monsterexpansion.MonsterExpansion;
import com.groid.cinematics.added.monsterexpansion.client.DistortionShader;
import com.groid.cinematics.added.monsterexpansion.particles.ModParticles;
import com.groid.cinematics.added.monsterexpansion.particles.client.BigDustParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.BigFlameBallParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.BreathParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.CoreMistParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.DebrisParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.DrivingWindParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.DustParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.FlameBallParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.FlameGlobParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.FlashParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.FrostMoteParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.IceShardParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.ShockwaveParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.SmokeParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.SoundMineSphereParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.SoundRippleParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.StunStarParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.TrackflyGoldParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.TrackflyParticle;
import com.groid.cinematics.added.monsterexpansion.particles.client.VolatileGlobParticle;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;

/** GROID: the original's client mod-bus events cut to particles and the distortion shaders (registered by MonsterExpansionBoot; the quest overlay, item client extensions and the Greatsword glint layer are not ported). */
public class ModEventBusEventsClient {
   public static void registerParticles(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet((ParticleType)ModParticles.SHOCKWAVE.get(), ShockwaveParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.SOUND_RIPPLE.get(), SoundRippleParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.SOUND_MINE_SPHERE.get(), SoundMineSphereParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.DEBRIS.get(), DebrisParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.DUST.get(), DustParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.BIG_DUST.get(), BigDustParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.FLASH.get(), FlashParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.CORE_MIST.get(), CoreMistParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.DRIVING_WIND.get(), DrivingWindParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.ICE_SHARD.get(), IceShardParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.FROST_MOTE.get(), FrostMoteParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.VOLATILE_GLOB.get(), VolatileGlobParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.STUN_STAR.get(), StunStarParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.BREATH.get(), BreathParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.FLAME_GLOB.get(), FlameGlobParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.FLAME_BALL.get(), FlameBallParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.BIG_FLAME_BALL.get(), BigFlameBallParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.SMOKE.get(), SmokeParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.TRACKFLY.get(), TrackflyParticle.Provider::new);
      event.registerSpriteSet((ParticleType)ModParticles.TRACKFLY_GOLD.get(), TrackflyGoldParticle.Provider::new);
   }

   public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
      event.registerShader(new ShaderInstance(event.getResourceProvider(), MonsterExpansion.id("rendertype_distortion_entity"), DefaultVertexFormat.NEW_ENTITY), (shader) -> DistortionShader.ENTITY_INSTANCE = shader);
      event.registerShader(new ShaderInstance(event.getResourceProvider(), MonsterExpansion.id("rendertype_distortion_particle"), DefaultVertexFormat.PARTICLE), (shader) -> DistortionShader.PARTICLE_INSTANCE = shader);
      event.registerShader(new ShaderInstance(event.getResourceProvider(), MonsterExpansion.id("rendertype_entity_refraction"), DefaultVertexFormat.NEW_ENTITY), (shader) -> DistortionShader.ENTITY_REFRACTION_INSTANCE = shader);
      event.registerShader(new ShaderInstance(event.getResourceProvider(), MonsterExpansion.id("particle_refraction"), DefaultVertexFormat.PARTICLE), (shader) -> DistortionShader.PARTICLE_REFRACTION_INSTANCE = shader);
   }
}
