package com.groid.cinematics.mutantmonsters.host;

import com.groid.cinematics.client.HostReskins;
import com.groid.cinematics.mutantmonsters.MutantCompat;
import fuzs.mutantmonsters.client.renderer.entity.MutantZombieRenderer;
import fuzs.mutantmonsters.world.entity.mutant.MutantZombie;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** The Mutant Zombie's own renderer and model, in soul sand (textures/entity/host/mutant_soul_zombie*.png). */
public final class MutantSoulRenderer extends MutantZombieRenderer {
    public MutantSoulRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        addLayer(new HostReskins.Glow<>(this, "mutant_soul_zombie"));
    }

    @Override
    public ResourceLocation getTextureLocation(MutantZombie e) {
        return HostReskins.tex("mutant_soul_zombie");
    }

    @SuppressWarnings("unchecked")
    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(
                (net.minecraft.world.entity.EntityType<MutantZombie>) (Object) MutantCompat.SOUL_MUTANT.get(), MutantSoulRenderer::new));
    }
}
