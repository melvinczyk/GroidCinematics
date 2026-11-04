package com.groid.cinematics.compat.cataclysm.delve;

import com.groid.cinematics.memory.delve.VariantTypes;
import com.github.L_Ender.cataclysm.client.render.entity.Aptrgangr_Renderer;
import com.github.L_Ender.cataclysm.client.render.entity.Ignited_Revenant_Renderer;
import com.github.L_Ender.cataclysm.client.render.entity.Kobolediator_Renderer;
import com.github.L_Ender.cataclysm.client.render.entity.Maledictus_Renderer;
import com.github.L_Ender.cataclysm.client.render.entity.New_Netherite_Monstrosity_Renderer;
import com.github.L_Ender.cataclysm.client.render.entity.The_Prowler_Renderer;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.Ignited_Revenant_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.Draugar.Aptrgangr_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.NewNetherite_Monstrosity.Netherite_Monstrosity_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.Kobolediator_Entity;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.The_Prowler_Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** The variants' renderers: the base's own, drawing the variant's texture (its glow and armour layers keep theirs). */
final class DelveVariantsClient {
    private DelveVariantsClient() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(DelveVariants.PETRIFIED_GLADIATOR.get(), ctx -> new Kobolediator_Renderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(Kobolediator_Entity mob) {
                return VariantTypes.skin("petrified_gladiator");
            }
        });
        e.registerEntityRenderer(DelveVariants.MUMMIFIED_APTRGANGR.get(), ctx -> new Aptrgangr_Renderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(Aptrgangr_Entity mob) {
                return VariantTypes.skin("mummified_aptrgangr");
            }
        });
        e.registerEntityRenderer(DelveVariants.CONTAINMENT_PROWLER.get(), ctx -> new The_Prowler_Renderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(The_Prowler_Entity mob) {
                return VariantTypes.skin("containment_prowler");
            }
        });
        e.registerEntityRenderer(DelveVariants.POLARIZED_REVENANT.get(), ctx -> new Ignited_Revenant_Renderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(Ignited_Revenant_Entity mob) {
                return VariantTypes.skin("polarized_revenant");
            }
        });
        e.registerEntityRenderer(DelveVariants.SOUL_MALEDICTUS.get(), ctx -> new Maledictus_Renderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(Maledictus_Entity mob) {
                return VariantTypes.skin("soul_maledictus");
            }
        });
        e.registerEntityRenderer(DelveVariants.MELTDOWN_MONSTROSITY.get(), ctx -> new New_Netherite_Monstrosity_Renderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(Netherite_Monstrosity_Entity mob) {
                return VariantTypes.skin("meltdown_monstrosity");
            }
        });
    }
}
