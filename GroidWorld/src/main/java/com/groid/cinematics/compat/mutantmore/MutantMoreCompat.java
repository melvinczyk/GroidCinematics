package com.groid.cinematics.compat.mutantmore;

import com.alexander.mutantmore.entities.MutantWitherSkeleton;
import com.alexander.mutantmore.renderers.entities.MutantWitherSkeletonRenderer;
import com.groid.cinematics.helvar.client.HostReskins;
import com.groid.cinematics.helvar.army.HostEntities;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

/** Mutant More (only loaded with it, and GeckoLib for the tentacles): the Mutant Soul Knight of Helvar's host. */
public final class MutantMoreCompat {
    public static RegistryObject<EntityType<MutantSoulKnight>> KNIGHT;

    private MutantMoreCompat() {}

    public static void init(IEventBus modBus) {
        KNIGHT = HostEntities.ENTITIES.register("mutant_soul_knight", () -> EntityType.Builder.<MutantSoulKnight>of(MutantSoulKnight::new, MobCategory.MONSTER)
                .sized(1.25F, 3.9F).fireImmune().clientTrackingRange(10).build("groidcinematics:mutant_soul_knight"));
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(KNIGHT.get(), attributes().build()));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(
                (EntityType<MutantWitherSkeleton>) (Object) KNIGHT.get(), SoulKnightRenderer::new)));
    }

    /** Its own numbers (the mod's are read from its config, which is not loaded yet when attributes are made). */
    private static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder attributes() {
        return net.minecraft.world.entity.Mob.createMobAttributes()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 320).add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, 10)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS, 4).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 48).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.3)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 14).add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_KNOCKBACK, 1.2);
    }

    /** The mod's own renderer and model, in the soul knight's black (textures/entity/host/mutant_soul_knight*.png). */
    static final class SoulKnightRenderer extends MutantWitherSkeletonRenderer {
        SoulKnightRenderer(EntityRendererProvider.Context ctx) {
            super(ctx);
            addLayer(new HostReskins.Glow<>(this, "mutant_soul_knight"));
        }

        @Override
        public ResourceLocation getTextureLocation(MutantWitherSkeleton e) {
            return HostReskins.tex("mutant_soul_knight");
        }
    }
}
