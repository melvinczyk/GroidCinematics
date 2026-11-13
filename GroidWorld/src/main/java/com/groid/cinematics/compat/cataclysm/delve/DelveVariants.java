package com.groid.cinematics.compat.cataclysm.delve;

import com.groid.cinematics.memory.delve.VariantTypes;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.Draugar.Aptrgangr_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.Kobolediator_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.The_Prowler_Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

/**
 * Delve boss variants built on Cataclysm's mobs (docs/delve/ENCOUNTERS.md, "Adding a variant"): each is the base's class under its own id, so it is its own
 * boss to the Groid Tags and the fight tracker. Not the Ignited Revenant: its renderer draws its own body texture, so a skin never shows. Never a Mythic (tier 5) base: no delve holds one (docs/delve/ENCOUNTERS.md). One line here, one in {@link DelveVariantsClient}, a texture and its kit in encounters.json.
 */
public final class DelveVariants {
    public static final RegistryObject<EntityType<Kobolediator_Entity>> PETRIFIED_GLADIATOR = VariantTypes.add("petrified_gladiator", "cataclysm:kobolediator", Kobolediator_Entity::new, Kobolediator_Entity::kobolediator);
    public static final RegistryObject<EntityType<Aptrgangr_Entity>> MUMMIFIED_APTRGANGR = VariantTypes.add("mummified_aptrgangr", "cataclysm:aptrgangr", Aptrgangr_Entity::new, Aptrgangr_Entity::aptrgangr);
    public static final RegistryObject<EntityType<The_Prowler_Entity>> CONTAINMENT_PROWLER = VariantTypes.add("containment_prowler", "cataclysm:the_prowler", The_Prowler_Entity::new, The_Prowler_Entity::the_prowler);
    public static final RegistryObject<EntityType<The_Prowler_Entity>> POLARIZED_PROWLER = VariantTypes.add("polarized_prowler", "cataclysm:the_prowler", The_Prowler_Entity::new, The_Prowler_Entity::the_prowler);
    public static final RegistryObject<EntityType<Kobolediator_Entity>> SOUL_GLADIATOR = VariantTypes.add("soul_gladiator", "cataclysm:kobolediator", Kobolediator_Entity::new, Kobolediator_Entity::kobolediator);

    public static final RegistryObject<EntityType<Kobolediator_Entity>> GILDED_GLADIATOR = VariantTypes.add("gilded_gladiator", "cataclysm:kobolediator", Kobolediator_Entity::new, Kobolediator_Entity::kobolediator);
    public static final RegistryObject<EntityType<The_Prowler_Entity>> VERDIGRIS_PROWLER = VariantTypes.add("verdigris_prowler", "cataclysm:the_prowler", The_Prowler_Entity::new, The_Prowler_Entity::the_prowler);
    public static final RegistryObject<EntityType<Aptrgangr_Entity>> MOSSBOUND_APTRGANGR = VariantTypes.add("mossbound_aptrgangr", "cataclysm:aptrgangr", Aptrgangr_Entity::new, Aptrgangr_Entity::aptrgangr);
    public static final RegistryObject<EntityType<Kobolediator_Entity>> LODESTONE_GLADIATOR = VariantTypes.add("lodestone_gladiator", "cataclysm:kobolediator", Kobolediator_Entity::new, Kobolediator_Entity::kobolediator);
    public static final RegistryObject<EntityType<Kobolediator_Entity>> SCULKBOUND_GLADIATOR = VariantTypes.add("sculkbound_gladiator", "cataclysm:kobolediator", Kobolediator_Entity::new, Kobolediator_Entity::kobolediator);
    public static final RegistryObject<EntityType<The_Prowler_Entity>> BRAZEN_PROWLER = VariantTypes.add("brazen_prowler", "cataclysm:the_prowler", The_Prowler_Entity::new, The_Prowler_Entity::the_prowler);
    public static final RegistryObject<EntityType<Aptrgangr_Entity>> BARROW_APTRGANGR = VariantTypes.add("barrow_aptrgangr", "cataclysm:aptrgangr", Aptrgangr_Entity::new, Aptrgangr_Entity::aptrgangr);
    public static final RegistryObject<EntityType<The_Prowler_Entity>> BRASS_PROWLER = VariantTypes.add("brass_prowler", "cataclysm:the_prowler", The_Prowler_Entity::new, The_Prowler_Entity::the_prowler);
    private DelveVariants() {}

    /** Loads the fields above (they register themselves) and the renderers on a client. */
    public static void init(IEventBus modBus) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener(DelveVariantsClient::renderers));
    }
}
