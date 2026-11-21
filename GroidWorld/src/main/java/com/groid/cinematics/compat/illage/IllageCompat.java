package com.groid.cinematics.compat.illage;

import com.groid.cinematics.helvar.army.HostEntities;
import com.groid.cinematics.openhand.calling.Calling;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

/**
 * Illage and Spillage: Respillaged (only loaded with it installed). The Hierophant, the cult's high priest, is its Spiritcaller in Azazel's colours with workings of the
 * cult's own; it is only ever called by the Calling, so this registers the body and hands the Calling the means to raise it.
 */
public final class IllageCompat {
    public static RegistryObject<EntityType<Hierophant>> HIEROPHANT;

    private IllageCompat() {}

    public static void init(IEventBus modBus) {
        HIEROPHANT = HostEntities.ENTITIES.register("hierophant", () -> EntityType.Builder.of(Hierophant::new, MobCategory.MONSTER)
                .sized(1.3F, 4.4F).fireImmune().clientTrackingRange(16).build("groidcinematics:hierophant"));
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(HIEROPHANT.get(), Hierophant.attributes().build()));
        Calling.bossFactory = (level, at) -> {
            Hierophant h = HIEROPHANT.get().create(level);
            if (h == null) return null;
            h.moveTo(at.x, at.y, at.z, level.random.nextFloat() * 360F, 0);
            h.finalizeSpawn(level, level.getCurrentDifficultyAt(h.blockPosition()), MobSpawnType.EVENT, null, null);
            h.setPersistenceRequired();
            level.addFreshEntity(h);
            return (LivingEntity) h;
        };
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener((EntityRenderersEvent.RegisterRenderers e) ->
                e.registerEntityRenderer(HIEROPHANT.get(), com.groid.cinematics.compat.illage.client.HierophantRenderer::new)));
    }
}
