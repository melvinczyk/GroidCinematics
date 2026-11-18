package com.groid.cinematics.added.specialmobs.core.register;

import com.groid.cinematics.added.specialmobs.bestiary.MobFamily;
import com.groid.cinematics.added.specialmobs.entity.projectile.BugSpitEntity;
import com.groid.cinematics.added.specialmobs.util.AnnotationHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: entity types as groidcinematics:sm_&lt;name&gt; (sm_ninjaskeleton, sm_bug_spit). The species register themselves through
 * {@link #register} when {@link MobFamily} loads. The one projectile is the spitters' bug spit; the others (bone shrapnel, incorporeal and slab
 * fireballs, the fishing bobber) belonged to unported species, as did the mob boat.
 */
public class SMEntities {
   public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");
   public static final RegistryObject<EntityType<BugSpitEntity>> BUG_SPIT = register("bug_spit",
         EntityType.Builder.<BugSpitEntity>of(BugSpitEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));

   public static <T extends Entity> RegistryObject<EntityType<T>> register(String name, EntityType.Builder<T> builder) {
      return REGISTRY.register("sm_" + name, () -> builder.build("groidcinematics:sm_" + name));
   }

   /** Each species' attributes: its family's vanilla attributes with the species' changes (BestiaryInfo) applied. */
   public static void createAttributes(EntityAttributeCreationEvent event) {
      for (MobFamily.Species<?> species : MobFamily.getAllSpecies()) {
         if (species.entityType == null) continue;           // a family's vanilla replacement: not registered (GROID)
         event.put(species.entityType.get(), species.config.GENERAL.attributeChanges.build(AnnotationHelper.createAttributes(species), AnnotationHelper.createAttributes(species)));
      }
   }
}
