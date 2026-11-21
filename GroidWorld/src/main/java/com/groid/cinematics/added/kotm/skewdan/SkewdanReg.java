package com.groid.cinematics.added.kotm.skewdan;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Skewdan's registrations (King Of The Mobsters, Caligan Beta Update, by kodyd). */
public final class SkewdanReg {
    public static final RegistryObject<EntityType<SkewdanEntity>> SKEWDAN = KotmRegistry.fireImmuneMob("skewdan", SkewdanEntity::new, 4.2F, 5.5F, SkewdanEntity::createAttributes);
    public static final RegistryObject<SoundEvent> IDLE = KotmRegistry.sound("kom", "dan_idle");
    public static final RegistryObject<SoundEvent> HURT = KotmRegistry.sound("kom", "dan_hurt");
    public static final RegistryObject<SoundEvent> ROAR = KotmRegistry.sound("kom", "dan_roar");
    public static final RegistryObject<SoundEvent> DEAD = KotmRegistry.sound("kom", "dan_dead");
    public static final RegistryObject<SoundEvent> ATTACK = KotmRegistry.sound("kom", "editskewdanattack");

    private SkewdanReg() {}

    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(SKEWDAN.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kom", "edit_skewdan", "head"), 1.0F, 2.5F, KotmModel.texture("kom", "skew_e")));
        }
    }
}
