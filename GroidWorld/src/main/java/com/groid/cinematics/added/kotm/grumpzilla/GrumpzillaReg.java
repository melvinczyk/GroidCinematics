package com.groid.cinematics.added.kotm.grumpzilla;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: Grumpzilla's registrations (KOTM Kaiju Chronicles). The original is 3.5 x 5 scaled 1.8 in getDimensions: the type carries the scaled size. */
public final class GrumpzillaReg {
    public static final RegistryObject<EntityType<GrumpzillaEntity>> GRUMPZILLA = KotmRegistry.fireImmuneMob("grumpzilla", GrumpzillaEntity::new, 6.3F, 9.0F, GrumpzillaEntity::createAttributes);
    public static final RegistryObject<SoundEvent> IDLE = KotmRegistry.sound("kc", "grumpy_idle");
    public static final RegistryObject<SoundEvent> HURT = KotmRegistry.sound("kc", "grumpy_hurt");
    public static final RegistryObject<SoundEvent> ROAR = KotmRegistry.sound("kc", "grumpy_roar");
    public static final RegistryObject<SoundEvent> WALK = KotmRegistry.sound("kc", "kaiju_walking");
    public static final RegistryObject<SoundEvent> HIT = KotmRegistry.sound("kc", "kc_hit");

    private GrumpzillaReg() {}

    /** Touches this class, so the statics above register. */
    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(GRUMPZILLA.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kc", "gumpzilla", "head"), 1.8F, 2.0F, KotmModel.texture("kc", "grumpzilla_e")));
        }
    }
}
