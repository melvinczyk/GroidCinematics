package com.groid.cinematics.added.mythology;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/**
 * GROID: Mobs of Mythology's Automaton (PixelDreamStudios, 3.1.0), as groidcinematics:myth_automaton. Its geo, animations, texture and voice ship in
 * the mobs_of_mythology namespace. The mod's other mobs, items and structures are not ported. The delve spawns it (docs/delve/MEBAHEL.md).
 */
public final class MythologyBoot {
   private MythologyBoot() {}

   static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");
   static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, "groidcinematics");
   public static final RegistryObject<EntityType<AutomatonEntity>> AUTOMATON = ENTITIES.register("myth_automaton",
         () -> EntityType.Builder.of(AutomatonEntity::new, MobCategory.MONSTER).sized(1.5F, 2.9F).build("myth_automaton"));
   public static final RegistryObject<SoundEvent> ROBOTIC_VOICE = SOUNDS.register("myth/robotic_voice",
         () -> SoundEvent.createVariableRangeEvent(new ResourceLocation("groidcinematics", "myth/robotic_voice")));

   public static void init(IEventBus modBus) {
      ENTITIES.register(modBus);
      SOUNDS.register(modBus);
      modBus.addListener((EntityAttributeCreationEvent e) -> e.put(AUTOMATON.get(), AutomatonEntity.createAttributes().build()));
      DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener(Client::renderers));
   }

   static final class Client {
      static void renderers(EntityRenderersEvent.RegisterRenderers e) {
         e.registerEntityRenderer(AUTOMATON.get(), ctx -> {
            GeoEntityRenderer<AutomatonEntity> r = new GeoEntityRenderer<>(ctx, new DefaultedEntityGeoModel<AutomatonEntity>(new ResourceLocation("mobs_of_mythology", "automaton")) {
               @Override
               public ResourceLocation getModelResource(AutomatonEntity a) {
                  return new ResourceLocation("mobs_of_mythology", "geo/entity/automaton.geo.json");
               }

               @Override
               public ResourceLocation getTextureResource(AutomatonEntity a) {
                  return new ResourceLocation("mobs_of_mythology", "textures/entity/automaton.png");
               }

               @Override
               public ResourceLocation getAnimationResource(AutomatonEntity a) {
                  return new ResourceLocation("mobs_of_mythology", "animations/entity/automaton.animation.json");
               }
            });
            r.withScale(1.0F);
            return r;
         });
      }
   }
}
