package com.groid.cinematics.compat.mutantmonsters;

import com.groid.cinematics.helvar.army.HostEntities;
import com.groid.cinematics.compat.mutantmonsters.host.MutantSoulSkeleton;
import com.groid.cinematics.compat.mutantmonsters.host.MutantSoulZombie;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

/** Mutant Monsters (only loaded with it installed): the Mutant Soul Zombie and the Mutant Soul Skeleton of Helvar's host. */
public final class MutantCompat {
    public static RegistryObject<EntityType<MutantSoulZombie>> SOUL_MUTANT;
    public static RegistryObject<EntityType<MutantSoulSkeleton>> SOUL_SKELETON;

    private MutantCompat() {}

    public static void init(IEventBus modBus) {
        SOUL_MUTANT = HostEntities.ENTITIES.register("mutant_soul_zombie", () -> EntityType.Builder.<MutantSoulZombie>of(MutantSoulZombie::new, MobCategory.MONSTER)
                .sized(1.8F, 3.2F).clientTrackingRange(10).build("groidcinematics:mutant_soul_zombie"));
        SOUL_SKELETON = HostEntities.ENTITIES.register("mutant_soul_skeleton", () -> EntityType.Builder.<MutantSoulSkeleton>of(MutantSoulSkeleton::new, MobCategory.MONSTER)
                .sized(1.2F, 3.6F).fireImmune().clientTrackingRange(10).build("groidcinematics:mutant_soul_skeleton"));
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(SOUL_MUTANT.get(), MutantSoulZombie.attributes().build());
            e.put(SOUL_SKELETON.get(), MutantSoulSkeleton.attributes().build());
        });
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            com.groid.cinematics.compat.mutantmonsters.host.MutantSoulRenderer.register(modBus);
            com.groid.cinematics.compat.mutantmonsters.host.MutantSoulSkeletonRenderer.register(modBus);
        });
    }
}
