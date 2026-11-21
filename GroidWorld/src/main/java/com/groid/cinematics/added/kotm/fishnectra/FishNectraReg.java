package com.groid.cinematics.added.kotm.fishnectra;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: Kaiju Calamity's Nectra, by kodyd (not Sharp Sweet's, which is added/kotm/nectra). */
public final class FishNectraReg {
    public static final RegistryObject<EntityType<FishNectraEntity>> FISH_NECTRA = KotmRegistry.mob("fish_nectra", FishNectraEntity::new, 3.0F, 5.0F, FishNectraEntity::createAttributes);
    public static final RegistryObject<EntityType<ManaRay>> MANA_RAY = KotmRegistry.projectile("mana_ray", ManaRay::new, 0.5F, 0.5F);
    public static final RegistryObject<SoundEvent> IDLE = KotmRegistry.sound("kc", "nectra_idle");
    public static final RegistryObject<SoundEvent> ROAR = KotmRegistry.sound("kc", "nectra_roar");
    public static final RegistryObject<SoundEvent> HURT = KotmRegistry.sound("kc", "nectra_hurt");
    public static final RegistryObject<SoundEvent> ABILITY_P = KotmRegistry.sound("kc", "nectra_ability_p");

    private FishNectraReg() {}

    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(FISH_NECTRA.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kc", "fish_nectra", "head"), 1.0F, 3.0F, KotmModel.texture("kc", "nectra_queen_e")));
            e.registerEntityRenderer(MANA_RAY.get(), NoopRenderer::new);
        }
    }
}
