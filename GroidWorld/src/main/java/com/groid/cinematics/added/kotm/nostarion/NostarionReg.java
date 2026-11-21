package com.groid.cinematics.added.kotm.nostarion;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Nostarion's registrations (KOTM Kaiju Cherry, net.mcreator.kc). */
public final class NostarionReg {
    public static final RegistryObject<EntityType<NostarionEntity>> NOSTARION = KotmRegistry.mob("nostarion", NostarionEntity::new, 4.0F, 5.0F, NostarionEntity::createAttributes);
    public static final RegistryObject<SoundEvent> ROAR = KotmRegistry.sound("kc", "nostarion_roar");
    public static final RegistryObject<SoundEvent> ABILITY = KotmRegistry.sound("kc", "nostarion_ability");
    public static final RegistryObject<SoundEvent> HIT = KotmRegistry.sound("kc", "kc_hit");

    private NostarionReg() {}

    /** Touches this class, so the statics above register. */
    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            // no head bone: the original's model never turned the head
            e.registerEntityRenderer(NOSTARION.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kc", "nostarioncompletecherry", null), 1.5F, 2.0F, KotmModel.texture("kc", "nostarion_e")));
        }
    }
}
