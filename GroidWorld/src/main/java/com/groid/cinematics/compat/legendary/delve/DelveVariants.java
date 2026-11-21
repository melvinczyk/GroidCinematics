package com.groid.cinematics.compat.legendary.delve;

import com.groid.cinematics.memory.delve.VariantTypes;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.RuinedPyramid.DuneSentinelEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

/**
 * Delve boss variants built on Legendary Monsters's mobs (docs/delve/ENCOUNTERS.md, "Adding a variant"): each is the base's class under its own id, so it is its own
 * boss to the Groid Tags and the fight tracker. One line here, one in {@link DelveVariantsClient}, a texture and its kit in encounters.json.
 */
public final class DelveVariants {
    public static final RegistryObject<EntityType<DuneSentinelEntity>> FROST_SENTINEL = VariantTypes.add("frost_sentinel", "legendary_monsters:dune_sentinel", DuneSentinelEntity::new, DuneSentinelEntity::createAttributes);

    private DelveVariants() {}

    /** Loads the fields above (they register themselves) and the renderers on a client. */
    public static void init(IEventBus modBus) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener(DelveVariantsClient::renderers));
    }
}
