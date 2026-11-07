package com.groid.cinematics.added.kotm.vissiyah;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: Vissiyah's registrations, the boss and its three hatching phases (Kaiju Calamity by kodyd). */
public final class VissiyahReg {
    public static final RegistryObject<EntityType<VissiyahPhase.One>> ONE = KotmRegistry.mob("vissiyah_phase_one", VissiyahPhase.One::new, 2.0F, 2.0F, VissiyahPhase.One::createAttributes);
    public static final RegistryObject<EntityType<VissiyahPhase.Two>> TWO = KotmRegistry.mob("vissiyah_phase_two", VissiyahPhase.Two::new, 3.0F, 5.0F, VissiyahPhase.Two::createAttributes);
    public static final RegistryObject<EntityType<VissiyahPhase.Three>> THREE = KotmRegistry.mob("vissiyah_phase_three", VissiyahPhase.Three::new, 5.0F, 3.0F, VissiyahPhase.Three::createAttributes);
    public static final RegistryObject<EntityType<VissiyahEntity>> VISSIYAH = KotmRegistry.mob("vissiyah", VissiyahEntity::new, 5.0F, 11.0F, VissiyahEntity::createAttributes);
    public static final RegistryObject<SoundEvent> IDLE = KotmRegistry.sound("kc", "vissiyah_idle");
    public static final RegistryObject<SoundEvent> ROAR = KotmRegistry.sound("kc", "vissiyah_roar");
    public static final RegistryObject<SoundEvent> HURT = KotmRegistry.sound("kc", "vissiyah_hurt");
    public static final RegistryObject<SoundEvent> WALK = KotmRegistry.sound("kc", "kaiju_walking");

    private VissiyahReg() {}

    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(ONE.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kc", "vissiyah_one", "head"), 1.0F, 1.0F, KotmModel.texture("kc", "des_one_e")));
            e.registerEntityRenderer(TWO.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kc", "vissiyah_two", "head"), 1.0F, 2.0F, KotmModel.texture("kc", "des_twotex_e")));
            e.registerEntityRenderer(THREE.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kc", "vissiyah_three", "head"), 1.0F, 3.0F, KotmModel.texture("kc", "des_three_e")));
            e.registerEntityRenderer(VISSIYAH.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kc", "vissiyah", "head"), 1.0F, 5.0F, KotmModel.texture("kc", "des_four_e")));
        }
    }
}
