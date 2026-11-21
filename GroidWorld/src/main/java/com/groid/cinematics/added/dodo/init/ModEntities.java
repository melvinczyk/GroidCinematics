package com.groid.cinematics.added.dodo.init;

import com.groid.cinematics.added.dodo.entity.InternalAnimationMonster.IABossMonsters.Dead_Horn_Entity;
import com.groid.cinematics.added.dodo.entity.effect.Cm_Falling_Block_Entity;
import com.groid.cinematics.added.dodo.entity.effect.EntityWitherBreath;
import com.groid.cinematics.added.dodo.entity.effect.ScreenShake_Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: Dodo's Mobs' entity types, cut to the Dead Horn and the effects it makes, as groidcinematics:dodo_&lt;original id&gt;. */
public class ModEntities {
   public static final DeferredRegister<EntityType<?>> ENTITY_TYPE = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");
   public static final RegistryObject<EntityType<ScreenShake_Entity>> SCREEN_SHAKE = ENTITY_TYPE.register("dodo_screen_shake", () -> EntityType.Builder.<ScreenShake_Entity>of(ScreenShake_Entity::new, MobCategory.MISC).noSummon().sized(0.0F, 0.0F).setUpdateInterval(Integer.MAX_VALUE).build("dodo_screen_shake"));
   public static final RegistryObject<EntityType<Cm_Falling_Block_Entity>> CM_FALLING_BLOCK = ENTITY_TYPE.register("dodo_cm_falling_block", () -> EntityType.Builder.<Cm_Falling_Block_Entity>of(Cm_Falling_Block_Entity::new, MobCategory.MISC).sized(0.98F, 0.98F).clientTrackingRange(10).updateInterval(20).build("dodo_cm_falling_block"));
   public static final RegistryObject<EntityType<EntityWitherBreath>> WITHERBREATH = ENTITY_TYPE.register("dodo_witherbreath", () -> EntityType.Builder.<EntityWitherBreath>of(EntityWitherBreath::new, MobCategory.MISC).sized(0.4F, 0.4F).clientTrackingRange(8).build("dodo_witherbreath"));
   public static final RegistryObject<EntityType<Dead_Horn_Entity>> DEAD_HORN = ENTITY_TYPE.register("dodo_dead_horn", () -> EntityType.Builder.of(Dead_Horn_Entity::new, MobCategory.MONSTER).sized(6.0F, 7.0F).clientTrackingRange(8).build("dodo_dead_horn"));
}
