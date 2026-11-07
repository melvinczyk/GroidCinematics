package com.groid.cinematics.added.kotm.gumborah;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.gumborah.client.GumParticle;
import com.groid.cinematics.added.kotm.gumborah.client.KingGumborahRenderer;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: King Gumborah's registrations, standing in for the original's mod class and GumRegistry (King Gumborah by Slavien; see docs/THIRD_PARTY.md for its licence line). */
public final class GumborahReg {
    public static final RegistryObject<EntityType<KingGumborahEntity>> KING_GUMBORAH = KotmRegistry.helperLiving("king_gumborah", KingGumborahEntity::new, 6.0F, 16.8F, KingGumborahEntity::createAttributes);
    public static final RegistryObject<SoundEvent> ALPHA_ROAR = KotmRegistry.sound("gum", "alpha_roar");
    private static final Map<String, RegistryObject<SoundEvent>> SOUNDS = new LinkedHashMap<>();
    public static final SimpleParticleType BLUE_LIGHTNING = new SimpleParticleType(true) {};
    public static final SimpleParticleType RED_LIGHTNING = new SimpleParticleType(true) {};
    public static final SimpleParticleType PURPLE_LIGHTNING = new SimpleParticleType(true) {};
    public static final SimpleParticleType STUN = new SimpleParticleType(true) {};

    static {
        SOUNDS.put("ambient", KotmRegistry.sound("gum", "ambient"));
        SOUNDS.put("hurt", KotmRegistry.sound("gum", "hurt"));
        SOUNDS.put("bite_windup", KotmRegistry.sound("gum", "bite_windup"));
        SOUNDS.put("bite", KotmRegistry.sound("gum", "bite"));
        SOUNDS.put("beam_charge", KotmRegistry.sound("gum", "beam_charge"));
        SOUNDS.put("beam_ready", KotmRegistry.sound("gum", "beam_ready"));
        SOUNDS.put("beam_fire", KotmRegistry.sound("gum", "beam_fire"));
        SOUNDS.put("beam_hum", KotmRegistry.sound("gum", "beam_hum"));
        SOUNDS.put("beam_end", KotmRegistry.sound("gum", "beam_end"));
        SOUNDS.put("beam_throw", KotmRegistry.sound("gum", "beam_throw"));
        SOUNDS.put("wing_flap", KotmRegistry.sound("gum", "wing_flap"));
        SOUNDS.put("land", KotmRegistry.sound("gum", "land"));
        SOUNDS.put("victory", KotmRegistry.sound("gum", "victory"));
        SOUNDS.put("celebrate", KotmRegistry.sound("gum", "celebrate"));
        SOUNDS.put("fall_asleep", KotmRegistry.sound("gum", "fall_asleep"));
        SOUNDS.put("wake_up", KotmRegistry.sound("gum", "wake_up"));
        SOUNDS.put("snore", KotmRegistry.sound("gum", "snore"));
        SOUNDS.put("death", KotmRegistry.sound("gum", "death"));
        SOUNDS.put("death_thud", KotmRegistry.sound("gum", "death_thud"));
        SOUNDS.put("death_burst", KotmRegistry.sound("gum", "death_burst"));
        SOUNDS.put("kick_roar", KotmRegistry.sound("gum", "kick_roar"));
        SOUNDS.put("laugh_roar", KotmRegistry.sound("gum", "laugh_roar"));
        KotmRegistry.SUMMONABLE.put("king_gumborah", KING_GUMBORAH);
    }

    private GumborahReg() {}

    public static SoundEvent sound(String name) {
        RegistryObject<SoundEvent> s = SOUNDS.get(name);
        return s == null ? null : s.get();
    }

    public static ResourceLocation id(String name) {
        return new ResourceLocation("groidcinematics", "kotm_gum_" + name);
    }

    public static SimpleParticleType lightning(int i) {
        return i == 0 ? BLUE_LIGHTNING : i == 1 ? RED_LIGHTNING : PURPLE_LIGHTNING;
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterEvent e) -> e.register(ForgeRegistries.Keys.PARTICLE_TYPES, h -> {
            h.register(id("blue_lightning"), BLUE_LIGHTNING);
            h.register(id("red_lightning"), RED_LIGHTNING);
            h.register(id("purple_lightning"), PURPLE_LIGHTNING);
            h.register(id("stun"), STUN);
        }));
    }

    public static final class Client {
        private Client() {}

        public static void particles(RegisterParticleProvidersEvent e) {
            e.registerSpriteSet(BLUE_LIGHTNING, s -> new GumParticle.Provider(s, 9, false));
            e.registerSpriteSet(RED_LIGHTNING, s -> new GumParticle.Provider(s, 8, false));
            e.registerSpriteSet(PURPLE_LIGHTNING, s -> new GumParticle.Provider(s, 8, false));
            e.registerSpriteSet(STUN, s -> new GumParticle.Provider(s, 1, true));
        }

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(KING_GUMBORAH.get(), KingGumborahRenderer::new);
        }
    }
}
