package com.groid.cinematics.compat.eeeab.delve;

import com.groid.cinematics.memory.delve.VariantTypes;
import com.eeeab.eeeabsmobs.client.render.entity.RenderImmortalExecutioner;
import com.eeeab.eeeabsmobs.sever.entity.mob.immortal.EntityImmortalExecutioner;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** The variants' renderers: the base's own, drawing the variant's texture (its glow and armour layers keep theirs). */
final class DelveVariantsClient {
    private DelveVariantsClient() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(DelveVariants.TESLA_EXECUTIONER.get(), ctx -> new RenderImmortalExecutioner(ctx) {
            {
                addLayer(new com.groid.cinematics.memory.delve.client.VariantAddonLayer<>(this, "tesla_executioner", () -> getModel().root()));
            }

            @Override
            public ResourceLocation getTextureLocation(EntityImmortalExecutioner mob) {
                return VariantTypes.skin("tesla_executioner");
            }
        });
        e.registerEntityRenderer(DelveVariants.SOUL_EXECUTIONER.get(), ctx -> new RenderImmortalExecutioner(ctx) {
            {
                addLayer(new com.groid.cinematics.memory.delve.client.VariantAddonLayer<>(this, "soul_executioner", () -> getModel().root()));
            }

            @Override
            public ResourceLocation getTextureLocation(EntityImmortalExecutioner mob) {
                return VariantTypes.skin("soul_executioner");
            }
        });
        e.registerEntityRenderer(DelveVariants.RIME_EXECUTIONER.get(), ctx -> new RenderImmortalExecutioner(ctx) {
            {
                addLayer(new com.groid.cinematics.memory.delve.client.VariantAddonLayer<>(this, "rime_executioner", () -> getModel().root()));
            }

            @Override
            public ResourceLocation getTextureLocation(EntityImmortalExecutioner mob) {
                return VariantTypes.skin("rime_executioner");
            }
        });
        e.registerEntityRenderer(DelveVariants.BLIGHTED_EXECUTIONER.get(), ctx -> new RenderImmortalExecutioner(ctx) {
            {
                addLayer(new com.groid.cinematics.memory.delve.client.VariantAddonLayer<>(this, "blighted_executioner", () -> getModel().root()));   // canisters, core, spikes
            }

            @Override
            public ResourceLocation getTextureLocation(EntityImmortalExecutioner mob) {
                return VariantTypes.skin("blighted_executioner");
            }
        });
    }
}
