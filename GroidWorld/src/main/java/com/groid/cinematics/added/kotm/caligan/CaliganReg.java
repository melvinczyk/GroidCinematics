package com.groid.cinematics.added.kotm.caligan;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Caligan's registrations (King Of The Mobsters, Caligan Beta Update, by kodyd). */
public final class CaliganReg {
    public static final RegistryObject<EntityType<CaliganEntity>> CALIGAN = KotmRegistry.fireImmuneMob("caligan", CaliganEntity::new, 5.0F, 12.0F, CaliganEntity::createAttributes);
    public static final RegistryObject<SoundEvent> IDLE = KotmRegistry.sound("kom", "caliganidle");
    public static final RegistryObject<SoundEvent> ROAR = KotmRegistry.sound("kom", "caliganroar");
    public static final RegistryObject<SoundEvent> DEAD = KotmRegistry.sound("kom", "caligandead");
    public static final RegistryObject<SoundEvent> SAW = KotmRegistry.sound("kom", "caligansaw");
    public static final RegistryObject<SoundEvent> BEAM = KotmRegistry.sound("kom", "caliganbeam");
    public static final RegistryObject<SoundEvent> GUN = KotmRegistry.sound("kom", "caligun");
    public static final RegistryObject<SoundEvent> STEP = KotmRegistry.sound("kom", "monstersteps");

    private CaliganReg() {}

    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(CALIGAN.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kom", "caligan", "head"), 1.0F, 3.0F, KotmModel.texture("kom", "caligan_e")));
        }
    }
}
