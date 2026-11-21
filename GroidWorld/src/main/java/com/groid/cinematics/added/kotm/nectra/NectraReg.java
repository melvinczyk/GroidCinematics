package com.groid.cinematics.added.kotm.nectra;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Nectra's registrations (KOTM Sharp Sweet by Kody P). */
public final class NectraReg {
    public static final RegistryObject<EntityType<NectraEntity>> NECTRA = KotmRegistry.mob("nectra", NectraEntity::new, 3.0F, 4.5F, NectraEntity::createAttributes);
    public static final RegistryObject<SoundEvent> IDLE = KotmRegistry.sound("sharp", "nectra_idle");
    public static final RegistryObject<SoundEvent> ROAR = KotmRegistry.sound("sharp", "nectra_roar");
    public static final RegistryObject<SoundEvent> ABILITY = KotmRegistry.sound("sharp", "nectra_ability");
    public static final RegistryObject<SoundEvent> HURT = KotmRegistry.sound("sharp", "nectra_hurt");

    private NectraReg() {}

    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(NECTRA.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("sharp", "nectra", "head"), 1.3F, 1.5F, null));
        }
    }
}
