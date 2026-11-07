package com.groid.cinematics.added.kotm.kinghog;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Kinghog's registrations (Hog Kong of KOTM Kaiju Calamity, by kodyd). */
public final class KinghogReg {
    public static final RegistryObject<EntityType<KinghogEntity>> KINGHOG = KotmRegistry.fireImmuneMob("kinghog", KinghogEntity::new, 5.0F, 7.5F, KinghogEntity::createAttributes);
    public static final RegistryObject<SoundEvent> IDLE = KotmRegistry.sound("kc", "hog_idle");
    public static final RegistryObject<SoundEvent> HURT = KotmRegistry.sound("kc", "hog_hurt");
    public static final RegistryObject<SoundEvent> ROAR = KotmRegistry.sound("kc", "hog_roar");
    public static final RegistryObject<SoundEvent> STEP = KotmRegistry.sound("kc", "kaiju_walking");
    public static final RegistryObject<SoundEvent> HIT = KotmRegistry.sound("kc", "kc_hit");

    private KinghogReg() {}

    /** Touches this class, so the statics above register. */
    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(KINGHOG.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kc", "kinghog", "head"), 1.8F, 3.0F, KotmModel.texture("kc", "kinghog_e")));
        }
    }
}
