package com.groid.cinematics.compat.eeeab.delve;

import com.groid.cinematics.memory.delve.VariantTypes;
import com.eeeab.eeeabsmobs.sever.entity.mob.immortal.EntityImmortalExecutioner;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

/**
 * Delve boss variants built on EEEAB's Mobs's mobs (docs/delve/ENCOUNTERS.md, "Adding a variant"): each is the base's class under its own id, so it is its own
 * boss to the Groid Tags and the fight tracker. One line here, one in {@link DelveVariantsClient}, a texture and its kit in encounters.json.
 */
public final class DelveVariants {
    public static final RegistryObject<EntityType<EntityImmortalExecutioner>> TESLA_EXECUTIONER = VariantTypes.add("tesla_executioner", "eeeabsmobs:immortal_executioner", EntityImmortalExecutioner::new, EntityImmortalExecutioner::setAttributes);
    public static final RegistryObject<EntityType<EntityImmortalExecutioner>> SOUL_EXECUTIONER = VariantTypes.add("soul_executioner", "eeeabsmobs:immortal_executioner", EntityImmortalExecutioner::new, EntityImmortalExecutioner::setAttributes);

    public static final RegistryObject<EntityType<EntityImmortalExecutioner>> RIME_EXECUTIONER = VariantTypes.add("rime_executioner", "eeeabsmobs:immortal_executioner", EntityImmortalExecutioner::new, EntityImmortalExecutioner::setAttributes);
    public static final RegistryObject<EntityType<EntityImmortalExecutioner>> BLIGHTED_EXECUTIONER = VariantTypes.add("blighted_executioner", "eeeabsmobs:immortal_executioner", EntityImmortalExecutioner::new, EntityImmortalExecutioner::setAttributes);
    private DelveVariants() {}

    /** Loads the fields above (they register themselves) and the renderers on a client. */
    public static void init(IEventBus modBus) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener(DelveVariantsClient::renderers));
    }
}
