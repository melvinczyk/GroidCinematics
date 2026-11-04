package com.groid.cinematics.compat.mutantmonsters.delve;

import com.groid.cinematics.memory.delve.VariantTypes;
import fuzs.mutantmonsters.client.renderer.entity.MutantCreeperRenderer;
import fuzs.mutantmonsters.world.entity.mutant.MutantCreeper;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** The variants' renderers: the base's own, drawing the variant's texture (its glow and armour layers keep theirs). */
final class DelveVariantsClient {
    private DelveVariantsClient() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(DelveVariants.IRRADIATED_CREEPER.get(), ctx -> new MutantCreeperRenderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(MutantCreeper mob) {
                return VariantTypes.skin("irradiated_creeper");
            }
        });
    }
}
