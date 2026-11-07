package com.groid.cinematics.added.kotm.lucimus;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Lucimus' registrations (Kaiju Calamity by kodyd). */
public final class LucimusReg {
    public static final RegistryObject<EntityType<LucimusEntity>> LUCIMUS = KotmRegistry.mob("lucimus", LucimusEntity::new, 4.0F, 7.0F, LucimusEntity::createAttributes);
    public static final RegistryObject<EntityType<LucimusPart>> PART = KotmRegistry.helperLiving("lucimus_part", LucimusPart::new, 4.0F, 7.0F, LucimusPart::createAttributes);
    public static final RegistryObject<EntityType<FallingStar>> STAR = KotmRegistry.helperLiving("falling_star", FallingStar::new, 0.8F, 0.8F, FallingStar::createAttributes);
    public static final RegistryObject<SoundEvent> IDLE = KotmRegistry.sound("kc", "lucimus_idle");
    public static final RegistryObject<SoundEvent> ROAR = KotmRegistry.sound("kc", "lucimus_roar");
    public static final RegistryObject<SoundEvent> WALK = KotmRegistry.sound("kc", "kaiju_walking");
    public static final RegistryObject<SoundEvent> STAR_IDLE = KotmRegistry.sound("kc", "star_idle");

    private LucimusReg() {}

    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(LUCIMUS.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kc", "lucimus", "neck"), 1.0F, 0.0F, KotmModel.texture("kc", "lucitex_fixed_e")));
            e.registerEntityRenderer(PART.get(), NoopRenderer::new);
            e.registerEntityRenderer(STAR.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kc", "fallingstar", null), 1.0F, 0.0F, KotmModel.texture("kc", "star")));
        }
    }
}
