package com.groid.cinematics.added.kotm.jetoxuwar;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: Jet Oxuwar's registrations (Kaiju Calamity). */
public final class JetOxuwarReg {
    public static final RegistryObject<EntityType<JetOxuwarEntity>> JET_OXUWAR = KotmRegistry.mob("jet_oxuwar", JetOxuwarEntity::new, 4.5F, 6.0F, JetOxuwarEntity::createAttributes);
    public static final RegistryObject<SoundEvent> WALKING = KotmRegistry.sound("kc", "kaiju_walking");

    private JetOxuwarReg() {}

    /** Touches this class, so the statics above register. */
    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(JET_OXUWAR.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kc", "oxuwar", "head"), 1.0F, 3.0F, KotmModel.texture("kc", "jet_jag_e")));
        }
    }
}
