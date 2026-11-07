package com.groid.cinematics.added.kotm.anguirus;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: Kaiju Calamity's Snifferous, the picks doc's Anguirus (its model is anguirus_fish; by kodyd). */
public final class AnguirusReg {
    public static final RegistryObject<EntityType<AnguirusEntity>> ANGUIRUS = KotmRegistry.fireImmuneMob("anguirus", AnguirusEntity::new, 3.6F, 3.6F, AnguirusEntity::createAttributes);
    public static final RegistryObject<SoundEvent> IDLE = KotmRegistry.sound("kc", "snifferous_idle");
    public static final RegistryObject<SoundEvent> ROAR = KotmRegistry.sound("kc", "snifferous_roar");
    public static final RegistryObject<SoundEvent> HURT = KotmRegistry.sound("kc", "snifferous_hurt");
    public static final RegistryObject<SoundEvent> WALK = KotmRegistry.sound("kc", "kaiju_walking");

    private AnguirusReg() {}

    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(ANGUIRUS.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kc", "anguirus_fish", "head"), 1.2F, 2.0F, KotmModel.texture("kc", "snifferous_e")));
        }
    }
}
