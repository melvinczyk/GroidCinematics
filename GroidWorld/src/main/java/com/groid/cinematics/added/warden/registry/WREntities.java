package com.groid.cinematics.added.warden.registry;

import com.groid.cinematics.added.warden.entity.AbyssalWarden;
import com.groid.cinematics.added.warden.entity.EchoPulse;
import com.groid.cinematics.added.warden.entity.FxEntity;
import com.groid.cinematics.added.warden.entity.LeapMarker;
import com.groid.cinematics.added.warden.entity.SculkHand;
import com.groid.cinematics.added.warden.entity.SculkMound;
import com.groid.cinematics.added.warden.entity.SculkSpawn;
import com.groid.cinematics.added.warden.entity.SculkSpike;
import com.groid.cinematics.added.warden.entity.Shockwave;
import com.groid.cinematics.added.warden.entity.ShriekerTotem;
import com.groid.cinematics.added.warden.entity.SonicWave;
import com.groid.cinematics.added.warden.entity.SoulOrb;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class WREntities {
   public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");
   public static final RegistryObject<EntityType<AbyssalWarden>> ABYSSAL_WARDEN = ENTITY_TYPES.register("wr_abyssal_warden", () -> Builder.of(AbyssalWarden::new, MobCategory.MONSTER).sized(1.3F, 3.2F).clientTrackingRange(10).updateInterval(1).fireImmune().build("wr_abyssal_warden"));
   public static final RegistryObject<EntityType<SculkSpawn>> SCULK_SPAWN = ENTITY_TYPES.register("wr_sculk_spawn", () -> Builder.of(SculkSpawn::new, MobCategory.MONSTER).sized(0.8F, 0.9F).clientTrackingRange(8).build("wr_sculk_spawn"));
   public static final RegistryObject<EntityType<SculkSpike>> SCULK_SPIKE = ENTITY_TYPES.register("wr_sculk_spike", () -> Builder.<SculkSpike>of(SculkSpike::new, MobCategory.MISC).sized(1.0F, 1.8F).clientTrackingRange(8).updateInterval(2).build("wr_sculk_spike"));
   public static final RegistryObject<EntityType<SonicWave>> SONIC_WAVE = fx("sonic_wave", SonicWave::new, 1.2F);
   public static final RegistryObject<EntityType<Shockwave>> SHOCKWAVE = fx("shockwave", Shockwave::new, 1.0F);
   public static final RegistryObject<EntityType<EchoPulse>> ECHO_PULSE = fx("echo_pulse", EchoPulse::new, 1.0F);
   public static final RegistryObject<EntityType<SculkMound>> SCULK_MOUND = fx("sculk_mound", SculkMound::new, 1.4F);
   public static final RegistryObject<EntityType<LeapMarker>> LEAP_MARKER = fx("leap_marker", LeapMarker::new, 1.0F);
   public static final RegistryObject<EntityType<SoulOrb>> SOUL_ORB = fx("soul_orb", SoulOrb::new, 0.6F);
   public static final RegistryObject<EntityType<SculkHand>> SCULK_HAND = fx("sculk_hand", SculkHand::new, 1.2F);
   public static final RegistryObject<EntityType<ShriekerTotem>> SHRIEKER_TOTEM = ENTITY_TYPES.register("wr_shrieker_totem", () -> Builder.of(ShriekerTotem::new, MobCategory.MONSTER).sized(0.9F, 1.9F).clientTrackingRange(10).fireImmune().noSave().build("wr_shrieker_totem"));

   private static <T extends FxEntity> RegistryObject<EntityType<T>> fx(String name, EntityType.EntityFactory<T> factory, float size) {
      return ENTITY_TYPES.register("wr_" + name, () -> Builder.of(factory, MobCategory.MISC).sized(size, size).clientTrackingRange(10).updateInterval(1).fireImmune().noSave().build("wr_" + name));
   }

   private WREntities() {
   }
}
