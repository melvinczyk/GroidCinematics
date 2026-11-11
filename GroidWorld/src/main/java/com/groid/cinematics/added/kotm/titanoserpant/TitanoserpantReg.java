package com.groid.cinematics.added.kotm.titanoserpant;

import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Titanoserpant's registrations (King Of The Mobsters, Caligan Beta Update, by kodyd). */
public final class TitanoserpantReg {
    public static final RegistryObject<EntityType<TitanoserpantEntity>> TITANOSERPANT = KotmRegistry.mob("titanoserpant", TitanoserpantEntity::new, 2.5F, 3.8F, TitanoserpantEntity::createAttributes);
    public static final RegistryObject<SoundEvent> IDLE = KotmRegistry.sound("kom", "titanoidle");
    public static final RegistryObject<SoundEvent> HURT = KotmRegistry.sound("kom", "titanohurt");
    public static final RegistryObject<SoundEvent> ROAR = KotmRegistry.sound("kom", "titanoroar");
    public static final RegistryObject<SoundEvent> DEAD = KotmRegistry.sound("kom", "titanodead");
    public static final RegistryObject<SoundEvent> FLAP = KotmRegistry.sound("kom", "titanolongflap");
    public static final RegistryObject<SoundEvent> SONAR = KotmRegistry.sound("kom", "sonarblast");

    private TitanoserpantReg() {}

    public static void init() {}

    public static final class Client {
        private Client() {}

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(TITANOSERPANT.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("kom", "titanoserpant", "head"), 1.0F, 2.0F, KotmModel.texture("kom", "titanoserpant_e")));
        }
    }
}
