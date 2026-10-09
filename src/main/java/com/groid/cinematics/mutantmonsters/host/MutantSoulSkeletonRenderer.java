package com.groid.cinematics.mutantmonsters.host;

import com.groid.cinematics.client.HostReskins;
import com.groid.cinematics.mutantmonsters.MutantCompat;
import fuzs.mutantmonsters.client.renderer.entity.MutantSkeletonRenderer;
import fuzs.mutantmonsters.world.entity.mutant.MutantSkeleton;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** The Mutant Skeleton's own renderer and model, in the castle's soul-bleached bone (textures/entity/host/mutant_soul_skeleton*.png). */
public final class MutantSoulSkeletonRenderer extends MutantSkeletonRenderer {
    public MutantSoulSkeletonRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        addLayer(new HostReskins.Glow<>(this, "mutant_soul_skeleton"));
    }

    @Override
    public ResourceLocation getTextureLocation(MutantSkeleton e) {
        return HostReskins.tex("mutant_soul_skeleton");
    }

    @SuppressWarnings("unchecked")
    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(
                (net.minecraft.world.entity.EntityType<MutantSkeleton>) (Object) MutantCompat.SOUL_SKELETON.get(), MutantSoulSkeletonRenderer::new));
    }
}
