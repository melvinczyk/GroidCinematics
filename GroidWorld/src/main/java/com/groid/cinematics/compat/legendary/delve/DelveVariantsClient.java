package com.groid.cinematics.compat.legendary.delve;

import com.groid.cinematics.memory.delve.VariantTypes;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.RuinedPyramid.DuneSentinelEntity;
import net.miauczel.legendary_monsters.entity.client.Render.DuneSentinelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** The variants' renderers: the base's own, drawing the variant's texture (its glow and armour layers keep theirs). */
final class DelveVariantsClient {
    private DelveVariantsClient() {}

    static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(DelveVariants.FROST_SENTINEL.get(), ctx -> new DuneSentinelRenderer(ctx) {
            @Override
            public ResourceLocation getTextureLocation(DuneSentinelEntity mob) {
                return VariantTypes.skin("frost_sentinel");
            }
        });
    }
}
