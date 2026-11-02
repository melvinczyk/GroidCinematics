package com.groid.cinematics.added.soulslike.melkor;

import com.groid.cinematics.added.soulslike.melkor.entity.MelkorClockEntity;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorFirePillarEntity;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorFireWaveEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class MelkorRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ENTITY_TYPES, (String)"groidcinematics");
    public static final RegistryObject<EntityType<MelkorEntity>> MELKOR = ENTITY_TYPES.register("melkor", () -> EntityType.Builder.of(MelkorEntity::new, (MobCategory)MobCategory.MONSTER).sized(1.2f, 6.4f).fireImmune().setUpdateInterval(1).setTrackingRange(10).build("melkor"));
    public static final RegistryObject<EntityType<MelkorClockEntity>> MELKOR_CLOCK = ENTITY_TYPES.register("melkor_clock", () -> EntityType.Builder.of(MelkorClockEntity::new, (MobCategory)MobCategory.MISC).sized(0.5f, 0.5f).fireImmune().noSummon().setUpdateInterval(1).setTrackingRange(10).setShouldReceiveVelocityUpdates(false).build("melkor_clock"));
    public static final RegistryObject<EntityType<MelkorFirePillarEntity>> MELKOR_FIRE_PILLAR = ENTITY_TYPES.register("melkor_fire_pillar", () -> EntityType.Builder.of(MelkorFirePillarEntity::new, (MobCategory)MobCategory.MISC).sized(1.0f, 4.0f).fireImmune().noSummon().setUpdateInterval(1).setTrackingRange(8).setShouldReceiveVelocityUpdates(false).build("melkor_fire_pillar"));
    public static final RegistryObject<EntityType<MelkorFireWaveEntity>> MELKOR_FIRE_WAVE = ENTITY_TYPES.register("melkor_fire_wave", () -> EntityType.Builder.of(MelkorFireWaveEntity::new, (MobCategory)MobCategory.MISC).sized(1.0f, 1.0f).fireImmune().noSummon().setUpdateInterval(1).setTrackingRange(8).setShouldReceiveVelocityUpdates(false).build("melkor_fire_wave"));

    private MelkorRegistry() {
    }
}

