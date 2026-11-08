package com.groid.cinematics.added.kotm.m3h;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.KotmRegistry;
import com.groid.cinematics.added.kotm.client.KotmModel;
import com.groid.cinematics.added.kotm.client.KotmRenderer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the M3H monsters' registrations (Monster Hunter: Heaven and Hell, {@code mhheavenandhell}): {@code kotm_<name>}, summoned with {@code /groid kotm summon <name>}. */
public final class M3hReg {
    // Bulldrome and Popo are grown to boss size: their boxes are the original's times their render scale (Client below)
    public static final RegistryObject<EntityType<M3hBeasts.Arzuros>> ARZUROS = KotmRegistry.mob("arzuros", M3hBeasts.Arzuros::new, 5.0F, 2.5F, M3hBeasts.Arzuros::createAttributes);
    public static final RegistryObject<EntityType<M3hBeasts.Barioth>> BARIOTH = KotmRegistry.mob("barioth", M3hBeasts.Barioth::new, 6.0F, 3.0F, M3hBeasts.Barioth::createAttributes);
    public static final RegistryObject<EntityType<M3hBeasts.Basarios>> BASARIOS = KotmRegistry.fireImmuneMob("basarios", M3hBeasts.Basarios::new, 5.0F, 3.0F, M3hBeasts.Basarios::createAttributes);
    public static final RegistryObject<EntityType<M3hBeasts.Bulldrome>> BULLDROME = KotmRegistry.mob("bulldrome", M3hBeasts.Bulldrome::new, 3.2F, 3.2F, M3hBeasts.Bulldrome::createAttributes);
    public static final RegistryObject<EntityType<M3hBeasts.Nargacuga>> NARGACUGA = KotmRegistry.mob("nargacuga", M3hBeasts.Nargacuga::new, 7.0F, 5.0F, M3hBeasts.Nargacuga::createAttributes);
    public static final RegistryObject<EntityType<M3hBeasts.Plesioth>> PLESIOTH = KotmRegistry.mob("plesioth", M3hBeasts.Plesioth::new, 10.0F, 6.0F, M3hBeasts.Plesioth::createAttributes);
    public static final RegistryObject<EntityType<M3hBeasts.Popo>> POPO = KotmRegistry.mob("popo", M3hBeasts.Popo::new, 4.5F, 4.5F, M3hBeasts.Popo::createAttributes);
    public static final RegistryObject<EntityType<M3hBeasts.Rhenokaika>> RHENOKAIKA = KotmRegistry.mob("rhenokaika", M3hBeasts.Rhenokaika::new, 5.0F, 4.5F, M3hBeasts.Rhenokaika::createAttributes);
    public static final RegistryObject<EntityType<M3hBeasts.Tetsucabra>> TETSUCABRA = KotmRegistry.mob("tetsucabra", M3hBeasts.Tetsucabra::new, 6.0F, 3.0F, M3hBeasts.Tetsucabra::createAttributes);
    public static final RegistryObject<EntityType<M3hBeasts.Uragaan>> URAGAAN = KotmRegistry.fireImmuneMob("uragaan", M3hBeasts.Uragaan::new, 8.0F, 6.0F, M3hBeasts.Uragaan::createAttributes);
    public static final RegistryObject<EntityType<M3hBeasts.Zamtrios>> ZAMTRIOS = KotmRegistry.mob("zamtrios", M3hBeasts.Zamtrios::new, 6.5F, 5.0F, M3hBeasts.Zamtrios::createAttributes);

    public static final RegistryObject<SoundEvent> HEAVY_AMBIENT = KotmRegistry.sound("m3h", "heavymonsterambient");
    public static final RegistryObject<SoundEvent> AMPHIBIAN_AMBIENT = KotmRegistry.sound("m3h", "amphibianambient");
    public static final RegistryObject<SoundEvent> NARGA_AMBIENT = KotmRegistry.sound("m3h", "nargaambient");
    public static final RegistryObject<SoundEvent> ARZU_ROAR = KotmRegistry.sound("m3h", "arzuroar");
    public static final RegistryObject<SoundEvent> BARI_ROAR = KotmRegistry.sound("m3h", "bariroar");
    public static final RegistryObject<SoundEvent> BASAR_ROAR = KotmRegistry.sound("m3h", "basaroar");
    public static final RegistryObject<SoundEvent> NARGA_ROAR = KotmRegistry.sound("m3h", "nargaroar");
    public static final RegistryObject<SoundEvent> PLESI_ROAR = KotmRegistry.sound("m3h", "plesiroar");
    public static final RegistryObject<SoundEvent> TETSU_ROAR = KotmRegistry.sound("m3h", "tetsuroar");
    public static final RegistryObject<SoundEvent> URAG_ROAR = KotmRegistry.sound("m3h", "uragroar");
    public static final RegistryObject<SoundEvent> ZAM_ROAR = KotmRegistry.sound("m3h", "zamroar");
    public static final RegistryObject<SoundEvent> SCRATCH = KotmRegistry.sound("m3h", "scratch");
    public static final RegistryObject<SoundEvent> SMASH = KotmRegistry.sound("m3h", "smash");
    public static final RegistryObject<SoundEvent> FWOOSH = KotmRegistry.sound("m3h", "fwoosh");
    public static final RegistryObject<SoundEvent> HEAVY_SHOT = KotmRegistry.sound("m3h", "heavyshot");
    public static final RegistryObject<SoundEvent> CHARGE_BIPED = KotmRegistry.sound("m3h", "chargebiped");
    public static final RegistryObject<SoundEvent> CHARGE_QUAD = KotmRegistry.sound("m3h", "chargequad");
    public static final RegistryObject<SoundEvent> BOULDER_ROLL = KotmRegistry.sound("m3h", "boulderroll");

    private M3hReg() {}

    /** Touches this class, so the statics above register. */
    public static void init() {}

    public static final class Client {
        private Client() {}

        private static <T extends KotmBeast> void r(EntityRenderersEvent.RegisterRenderers e, RegistryObject<EntityType<T>> type, String geo, float scale, float shadow) {
            e.registerEntityRenderer(type.get(), ctx -> new KotmRenderer<>(ctx, new KotmModel<>("m3h", geo, "head"), scale, shadow, null));
        }

        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            r(e, ARZUROS, "arzurosremaster", 1.0F, 4.0F);
            r(e, BARIOTH, "bariothremaster", 1.0F, 5.0F);
            r(e, BASARIOS, "basariosremaster", 1.0F, 4.0F);
            r(e, BULLDROME, "bulldrome", 1.6F, 1.6F);
            r(e, NARGACUGA, "nargacugaremaster", 1.0F, 4.0F);
            r(e, PLESIOTH, "plesiothremaster", 1.0F, 8.0F);
            r(e, POPO, "poporemaster", 1.5F, 3.0F);
            r(e, RHENOKAIKA, "rhenokaikaremaster", 1.0F, 5.0F);
            r(e, TETSUCABRA, "tetsucabraremaster", 1.0F, 6.0F);
            r(e, URAGAAN, "uragaanremaster", 1.0F, 7.0F);
            r(e, ZAMTRIOS, "zamtriosremaster", 1.0F, 6.0F);
        }
    }
}
