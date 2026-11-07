package com.groid.cinematics.added.kotm.anglopine;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Anglopine's registrations (KOTM Earth and Water by Kody P). */
public final class AnglopineReg {
    public static final RegistryObject<EntityType<AnglopineEntity>> ANGLOPINE = KotmRegistry.fireImmuneMob("anglopine", AnglopineEntity::new, 4.0F, 6.0F, AnglopineEntity::createAttributes);
    public static final RegistryObject<SoundEvent> ROAR = KotmRegistry.sound("earth", "anglopine_roar");
    public static final RegistryObject<SoundEvent> IDLE = KotmRegistry.sound("earth", "anglopine_idle");
    public static final RegistryObject<SoundEvent> HURT = KotmRegistry.sound("earth", "anglopine_hurt");
    public static final RegistryObject<SoundEvent> DEAD = KotmRegistry.sound("earth", "anglopine_dead");
    public static final RegistryObject<SoundEvent> WALK = KotmRegistry.sound("earth", "monster_walk");

    private AnglopineReg() {}

    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(ANGLOPINE.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("earth", "anglopine", "head"), 1.6F, 2.0F, KotmModel.texture("earth", "the_anglopine_e")));
        }
    }
}
