package com.groid.cinematics.compat.vzling.wraith.init;

import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import com.groid.cinematics.compat.vzling.wraith.entity.boss.AncientWraithEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: their ModEntity cut to the Ancient Wraith and the Soul Skeletons he raises, in our namespace. */
public final class ModEntity {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "groidcinematics");
    public static final RegistryObject<EntityType<AncientWraithEntity>> ANCIENT_WRAITH = ENTITY_TYPES.register("ancient_wraith", () -> EntityType.Builder.of(AncientWraithEntity::new, MobCategory.MONSTER)
            .sized(2.25F, 4.0F).fireImmune().build("groidcinematics:ancient_wraith"));
    public static final RegistryObject<EntityType<SoulSkeletonEntity>> SOUL_SKELETON = ENTITY_TYPES.register("soul_skeleton", () -> EntityType.Builder.<SoulSkeletonEntity>of(SoulSkeletonEntity::new, MobCategory.MISC)
            .sized(0.6F, 1.8F).fireImmune().build("groidcinematics:soul_skeleton"));

    private ModEntity() {}
}
