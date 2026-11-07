package com.groid.cinematics.added.kotm.grugantuar;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Grugantuar's registrations (KOTM Grugantuar by Kody P). */
public final class GrugantuarReg {
    public static final RegistryObject<EntityType<GrugantuarEntity>> GRUGANTUAR = KotmRegistry.mob("grugantuar", GrugantuarEntity::new, 3.0F, 6.0F, GrugantuarEntity::createAttributes);
    public static final RegistryObject<SoundEvent> SPAWN = KotmRegistry.sound("grug", "grugspawn");
    public static final RegistryObject<SoundEvent> ABILITY = KotmRegistry.sound("grug", "grugsability");
    public static final RegistryObject<SoundEvent> ATTACK = KotmRegistry.sound("grug", "grugattack");
    public static final RegistryObject<SoundEvent> SMASH = KotmRegistry.sound("grug", "grugsmash");
    public static final RegistryObject<SoundEvent> PUSH = KotmRegistry.sound("grug", "grugpush");
    public static final RegistryObject<SoundEvent> UPPERCUT = KotmRegistry.sound("grug", "gruguppercut");

    private GrugantuarReg() {}

    /** Touches this class, so the statics above register. */
    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(GRUGANTUAR.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("grug", "grugantuar", "head"), 1.2F, 1.8F, KotmModel.texture("grug", "grugantuar_e")));
        }
    }
}
