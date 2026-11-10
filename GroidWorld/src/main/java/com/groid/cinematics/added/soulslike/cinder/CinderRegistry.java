package com.groid.cinematics.added.soulslike.cinder;

import com.groid.cinematics.added.soulslike.cinder.aw.AbyssWatcherEntity;
import com.groid.cinematics.added.soulslike.cinder.effect.CinderRigEntity;
import com.groid.cinematics.added.soulslike.cinder.lo.LothricEntity;
import com.groid.cinematics.added.soulslike.cinder.soc.SoulOfCinderEntity;
import com.groid.cinematics.added.soulslike.cinder.te.TimeEraserEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class CinderRegistry {
   public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "groidcinematics");
   public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");
   public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, "groidcinematics");
   public static final RegistryObject<Block> FOG_WALL = BLOCKS.register("fog_wall", () -> new HalfTransparentBlock(Properties.of().strength(-1.0F, 3600000.0F).noLootTable().noOcclusion().isViewBlocking((s, l, p) -> false).isSuffocating((s, l, p) -> false).isValidSpawn((s, l, p, t) -> false).pushReaction(PushReaction.BLOCK).sound(SoundType.WOOL)));
   public static final RegistryObject<EntityType<SoulOfCinderEntity>> SOUL_OF_CINDER = ENTITIES.register("soul_of_cinder", () -> Builder.of(SoulOfCinderEntity::new, MobCategory.MONSTER).sized(1.5F, 3.75F).fireImmune().setTrackingRange(12).setUpdateInterval(1).build("soul_of_cinder"));
   public static final RegistryObject<EntityType<AbyssWatcherEntity>> ABYSS_WATCHER = ENTITIES.register("abyss_watcher", () -> Builder.of(AbyssWatcherEntity::new, MobCategory.MONSTER).sized(1.5F, 3.75F).fireImmune().setTrackingRange(12).setUpdateInterval(1).build("abyss_watcher"));
   public static final RegistryObject<EntityType<TimeEraserEntity>> MELKOR = ENTITIES.register("time_eraser", () -> Builder.of(TimeEraserEntity::new, MobCategory.MONSTER).sized(1.2F, 5.4F).fireImmune().setTrackingRange(10).setUpdateInterval(1).build("time_eraser"));
   public static final RegistryObject<EntityType<LothricEntity>> LOTHRIC = ENTITIES.register("lothric", () -> Builder.of(LothricEntity::new, MobCategory.MONSTER).sized(2.2F, 4.0F).fireImmune().setTrackingRange(12).setUpdateInterval(1).build("lothric"));
   public static final RegistryObject<EntityType<CinderRigEntity>> RIG = ENTITIES.register("cinder_rig", () -> Builder.of(CinderRigEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).fireImmune().noSave().clientTrackingRange(8).updateInterval(1).build("cinder_rig"));
   public static final RegistryObject<Item> CINDER_EGG = ITEMS.register("soul_of_cinder_spawn_egg", () -> new FacingSpawnEggItem(SOUL_OF_CINDER, 3352866, 14907170));
   public static final RegistryObject<Item> WATCHER_EGG = ITEMS.register("abyss_watcher_spawn_egg", () -> new FacingSpawnEggItem(ABYSS_WATCHER, 2633013, 8557997));
   public static final RegistryObject<Item> LOTHRIC_EGG = ITEMS.register("lothric_spawn_egg", () -> new FacingSpawnEggItem(LOTHRIC, 1710618, 13938487));

   private CinderRegistry() {
   }
}
