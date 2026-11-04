package com.groid.cinematics.compat.cataclysm.delve;

import com.groid.cinematics.memory.delve.VariantTypes;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignited_Revenant_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.Draugar.Aptrgangr_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.NewNetherite_Monstrosity.Netherite_Monstrosity_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.Kobolediator_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.The_Prowler_Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

/**
 * Delve boss variants built on Cataclysm's mobs (docs/delve/ENCOUNTERS.md, "Adding a variant"): each is the base's class under its own id, so it is its own
 * boss to the Groid Tags and the fight tracker. One line here, one in {@link DelveVariantsClient}, a texture and its kit in encounters.json.
 */
public final class DelveVariants {
    public static final RegistryObject<EntityType<Kobolediator_Entity>> PETRIFIED_GLADIATOR = VariantTypes.add("petrified_gladiator", "cataclysm:kobolediator", Kobolediator_Entity::new, Kobolediator_Entity::kobolediator);
    public static final RegistryObject<EntityType<Aptrgangr_Entity>> MUMMIFIED_APTRGANGR = VariantTypes.add("mummified_aptrgangr", "cataclysm:aptrgangr", Aptrgangr_Entity::new, Aptrgangr_Entity::aptrgangr);
    public static final RegistryObject<EntityType<The_Prowler_Entity>> CONTAINMENT_PROWLER = VariantTypes.add("containment_prowler", "cataclysm:the_prowler", The_Prowler_Entity::new, The_Prowler_Entity::the_prowler);
    public static final RegistryObject<EntityType<Ignited_Revenant_Entity>> POLARIZED_REVENANT = VariantTypes.add("polarized_revenant", "cataclysm:ignited_revenant", Ignited_Revenant_Entity::new, Ignited_Revenant_Entity::ignited_revenant);
    public static final RegistryObject<EntityType<Maledictus_Entity>> SOUL_MALEDICTUS = VariantTypes.add("soul_maledictus", "cataclysm:maledictus", Maledictus_Entity::new, Maledictus_Entity::maledictus);
    public static final RegistryObject<EntityType<Netherite_Monstrosity_Entity>> MELTDOWN_MONSTROSITY = VariantTypes.add("meltdown_monstrosity", "cataclysm:netherite_monstrosity", Netherite_Monstrosity_Entity::new, Netherite_Monstrosity_Entity::netherite_monstrosity);

    private DelveVariants() {}

    /** Loads the fields above (they register themselves) and the renderers on a client. */
    public static void init(IEventBus modBus) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener(DelveVariantsClient::renderers));
    }
}
