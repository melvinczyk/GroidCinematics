package com.groid.cinematics.added.kotm.dragan;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Dragan's registrations (KOTM Sharp Sweet by Kody P). */
public final class DraganReg {
    public static final RegistryObject<EntityType<DraganEntity>> DRAGAN = KotmRegistry.fireImmuneMob("dragan", DraganEntity::new, 3.5F, 6.0F, DraganEntity::createAttributes);
    public static final RegistryObject<SoundEvent> IDLE = KotmRegistry.sound("sharp", "dragan_idle");
    public static final RegistryObject<SoundEvent> ROAR = KotmRegistry.sound("sharp", "dragan_roar");
    public static final RegistryObject<SoundEvent> HURT = KotmRegistry.sound("sharp", "dragan_hurt");
    public static final RegistryObject<SoundEvent> BEAM = KotmRegistry.sound("sharp", "dragan_beam");

    private DraganReg() {}

    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(DRAGAN.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("sharp", "thedragan", "head"), 2.0F, 1.5F, KotmModel.texture("sharp", "dragan_e")));
        }
    }
}
