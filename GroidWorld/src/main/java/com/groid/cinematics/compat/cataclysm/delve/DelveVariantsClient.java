package com.groid.cinematics.compat.cataclysm.delve;

import com.groid.cinematics.memory.delve.VariantTypes;
import com.github.L_Ender.cataclysm.client.render.entity.Aptrgangr_Renderer;
import com.github.L_Ender.cataclysm.client.render.entity.Kobolediator_Renderer;
import com.github.L_Ender.cataclysm.client.render.entity.The_Prowler_Renderer;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.Draugar.Aptrgangr_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.Kobolediator_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.The_Prowler_Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** The variants' renderers: the base's own, drawing the variant's texture (its glow and armour layers keep theirs). */
final class DelveVariantsClient {
    private DelveVariantsClient() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(DelveVariants.PETRIFIED_GLADIATOR.get(), ctx -> new Kobolediator_Renderer(ctx) {
            {
                addLayer(new com.groid.cinematics.memory.delve.client.VariantAddonLayer<>(this, "petrified_gladiator", () -> getModel().root()));
            }

            @Override
            public ResourceLocation getTextureLocation(Kobolediator_Entity mob) {
                return VariantTypes.skin("petrified_gladiator");
            }
        });
        e.registerEntityRenderer(DelveVariants.MUMMIFIED_APTRGANGR.get(), ctx -> new Aptrgangr_Renderer(ctx) {
            {
                addLayer(new com.groid.cinematics.memory.delve.client.VariantAddonLayer<>(this, "mummified_aptrgangr", () -> getModel().root()));
            }

            @Override
            public ResourceLocation getTextureLocation(Aptrgangr_Entity mob) {
                return VariantTypes.skin("mummified_aptrgangr");
            }
        });
        e.registerEntityRenderer(DelveVariants.CONTAINMENT_PROWLER.get(), ctx -> new The_Prowler_Renderer(ctx) {
            {   // its lava glow runs acid green: Cataclysm's own glow layer swapped for one on our recoloured copy
                layers.removeIf(l -> l instanceof com.github.L_Ender.cataclysm.client.render.layer.The_Prowler_Layer);
                net.minecraft.client.renderer.RenderType glow = net.minecraft.client.renderer.RenderType.eyes(VariantTypes.skin("containment_prowler_layer"));
                addLayer(new net.minecraft.client.renderer.entity.layers.EyesLayer<>(this) {
                    @Override
                    public net.minecraft.client.renderer.RenderType renderType() {
                        return glow;
                    }
                });
                addLayer(new com.groid.cinematics.memory.delve.client.VariantAddonLayer<>(this, "containment_prowler", () -> getModel().root()));   // its drums and vent stacks
            }

            @Override
            public ResourceLocation getTextureLocation(The_Prowler_Entity mob) {
                return VariantTypes.skin("containment_prowler");
            }

            @Override
            public ResourceLocation getGrowingTexture(The_Prowler_Entity mob, int stage) {
                return VariantTypes.skin("containment_prowler");
            }
        });
        e.registerEntityRenderer(DelveVariants.POLARIZED_PROWLER.get(), ctx -> new The_Prowler_Renderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(The_Prowler_Entity mob) {
                return VariantTypes.skin("polarized_prowler");
            }
        });
        e.registerEntityRenderer(DelveVariants.SOUL_GLADIATOR.get(), ctx -> new Kobolediator_Renderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(Kobolediator_Entity mob) {
                return VariantTypes.skin("soul_gladiator");
            }
        });
        e.registerEntityRenderer(DelveVariants.GILDED_GLADIATOR.get(), ctx -> new Kobolediator_Renderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(Kobolediator_Entity entity) {
                return VariantTypes.skin("gilded_gladiator");
            }
        });
        e.registerEntityRenderer(DelveVariants.VERDIGRIS_PROWLER.get(), ctx -> new The_Prowler_Renderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(The_Prowler_Entity entity) {
                return VariantTypes.skin("verdigris_prowler");
            }
        });
        e.registerEntityRenderer(DelveVariants.MOSSBOUND_APTRGANGR.get(), ctx -> new Aptrgangr_Renderer(ctx) {
            {
                addLayer(new com.groid.cinematics.memory.delve.client.VariantAddonLayer<>(this, "mossbound_aptrgangr", () -> getModel().root()));
            }

            @Override
            public ResourceLocation getTextureLocation(Aptrgangr_Entity entity) {
                return VariantTypes.skin("mossbound_aptrgangr");
            }
        });
        e.registerEntityRenderer(DelveVariants.LODESTONE_GLADIATOR.get(), ctx -> new Kobolediator_Renderer(ctx) {
            {
                addLayer(new com.groid.cinematics.memory.delve.client.VariantAddonLayer<>(this, "lodestone_gladiator", () -> getModel().root()));
            }

            @Override
            public ResourceLocation getTextureLocation(Kobolediator_Entity entity) {
                return VariantTypes.skin("lodestone_gladiator");
            }
        });
        e.registerEntityRenderer(DelveVariants.SCULKBOUND_GLADIATOR.get(), ctx -> new Kobolediator_Renderer(ctx) {
            {
                addLayer(new com.groid.cinematics.memory.delve.client.VariantAddonLayer<>(this, "sculkbound_gladiator", () -> getModel().root()));
            }

            @Override
            public ResourceLocation getTextureLocation(Kobolediator_Entity entity) {
                return VariantTypes.skin("sculkbound_gladiator");
            }
        });
        e.registerEntityRenderer(DelveVariants.BRAZEN_PROWLER.get(), ctx -> new The_Prowler_Renderer(ctx) {
            {
                addLayer(new com.groid.cinematics.memory.delve.client.VariantAddonLayer<>(this, "brazen_prowler", () -> getModel().root()));
            }

            @Override
            public ResourceLocation getTextureLocation(The_Prowler_Entity entity) {
                return VariantTypes.skin("brazen_prowler");
            }
        });
        e.registerEntityRenderer(DelveVariants.BARROW_APTRGANGR.get(), ctx -> new Aptrgangr_Renderer(ctx) {
            {
                addLayer(new com.groid.cinematics.memory.delve.client.VariantAddonLayer<>(this, "barrow_aptrgangr", () -> getModel().root()));
            }

            @Override
            public ResourceLocation getTextureLocation(Aptrgangr_Entity entity) {
                return VariantTypes.skin("barrow_aptrgangr");
            }
        });
        e.registerEntityRenderer(DelveVariants.BRASS_PROWLER.get(), ctx -> new The_Prowler_Renderer(ctx) {
            {
                addLayer(new com.groid.cinematics.memory.delve.client.VariantAddonLayer<>(this, "brass_prowler", () -> getModel().root()));
            }

            @Override
            public ResourceLocation getTextureLocation(The_Prowler_Entity entity) {
                return VariantTypes.skin("brass_prowler");
            }
        });
    }
}
