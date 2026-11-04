package com.groid.cinematics.compat.eeeab.delve;

import com.groid.cinematics.memory.delve.VariantTypes;
import com.eeeab.eeeabsmobs.client.render.entity.RenderImmortalExecutioner;
import com.eeeab.eeeabsmobs.client.render.entity.RenderMagicGolem;
import com.eeeab.eeeabsmobs.sever.entity.mob.immortal.EntityMagicGolem;
import com.eeeab.eeeabsmobs.sever.entity.mob.immortal.EntityImmortalExecutioner;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** The variants' renderers: the base's own, drawing the variant's texture (its glow and armour layers keep theirs). */
final class DelveVariantsClient {
    private DelveVariantsClient() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(DelveVariants.POLARIZED_GOLEM.get(), ctx -> new RenderMagicGolem(ctx) {
            @Override
            public ResourceLocation getTextureLocation(EntityMagicGolem mob) {
                return VariantTypes.skin("polarized_golem");
            }
        });
        e.registerEntityRenderer(DelveVariants.TESLA_EXECUTIONER.get(), ctx -> new RenderImmortalExecutioner(ctx) {
            @Override
            public ResourceLocation getTextureLocation(EntityImmortalExecutioner mob) {
                return VariantTypes.skin("tesla_executioner");
            }
        });
        e.registerEntityRenderer(DelveVariants.SOUL_EXECUTIONER.get(), ctx -> new RenderImmortalExecutioner(ctx) {
            @Override
            public ResourceLocation getTextureLocation(EntityImmortalExecutioner mob) {
                return VariantTypes.skin("soul_executioner");
            }
        });
    }
}
