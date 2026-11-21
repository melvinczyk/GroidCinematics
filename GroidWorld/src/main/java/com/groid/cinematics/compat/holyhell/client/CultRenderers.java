package com.groid.cinematics.compat.holyhell.client;

import com.dead_comedian.holyhell.client.renderer.AngelRenderer;
import com.dead_comedian.holyhell.client.renderer.CherubRenderer;
import com.dead_comedian.holyhell.client.renderer.HereticRenderer;
import com.dead_comedian.holyhell.client.renderer.KamikazeRenderer;
import com.dead_comedian.holyhell.client.renderer.RevenantRenderer;
import com.dead_comedian.holyhell.entity.AngelEntity;
import com.dead_comedian.holyhell.entity.CherubEntity;
import com.dead_comedian.holyhell.entity.HereticEntity;
import com.dead_comedian.holyhell.entity.KamikazeEntity;
import com.dead_comedian.holyhell.entity.RevenantEntity;
import com.groid.cinematics.compat.holyhell.HolyHellCompat;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * The cult's HolyHell bodies drawn with HolyHell's own renderers, models and clips, on skins recoloured at run time from HolyHell's own textures ({@link CultSkins}),
 * and larger: the Seraph twice its size.
 */
public final class CultRenderers {
    private CultRenderers() {}

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerEntityRenderer(HolyHellCompat.SERAPH.get(), Seraph::new);
            e.registerEntityRenderer(HolyHellCompat.ZEALOT.get(), Zealot::new);
            e.registerEntityRenderer(HolyHellCompat.OFFERING.get(), Offering::new);
            e.registerEntityRenderer(HolyHellCompat.VEILKEEPER.get(), Veilkeeper::new);
            e.registerEntityRenderer(HolyHellCompat.PENITENT.get(), Penitent::new);
        });
    }

    private static final ResourceLocation ANGEL = new ResourceLocation("holyhell", "textures/entity/angel.png"),
            HERETIC = new ResourceLocation("holyhell", "textures/entity/heretic.png"),
            KAMIKAZE = new ResourceLocation("holyhell", "textures/entity/kamikaze_angel.png"),
            CHERUB = new ResourceLocation("holyhell", "textures/entity/cherub.png"),
            REVENANT = new ResourceLocation("holyhell", "textures/entity/revenant.png");

    static final class Seraph extends AngelRenderer {
        Seraph(EntityRendererProvider.Context c) {
            super(c);
            shadowRadius = 1.2F;
        }

        @Override
        public ResourceLocation getTextureLocation(AngelEntity e) {
            return CultSkins.get(ANGEL, CultSkins.Look.CRIMSON);
        }

        @Override
        protected void scale(AngelEntity e, PoseStack pose, float pt) {
            pose.scale(2.0F, 2.0F, 2.0F);
        }
    }

    static final class Zealot extends HereticRenderer {
        Zealot(EntityRendererProvider.Context c) {
            super(c);
        }

        @Override
        public ResourceLocation getTextureLocation(HereticEntity e) {
            return CultSkins.get(HERETIC, CultSkins.Look.GILT);
        }

        @Override
        protected void scale(HereticEntity e, PoseStack pose, float pt) {
            pose.scale(1.3F, 1.3F, 1.3F);
        }
    }

    static final class Offering extends KamikazeRenderer {
        Offering(EntityRendererProvider.Context c) {
            super(c);
        }

        @Override
        public ResourceLocation getTextureLocation(KamikazeEntity e) {
            return CultSkins.get(KAMIKAZE, CultSkins.Look.GILT);
        }
    }

    static final class Veilkeeper extends CherubRenderer {
        Veilkeeper(EntityRendererProvider.Context c) {
            super(c);
        }

        @Override
        public ResourceLocation getTextureLocation(CherubEntity e) {
            return CultSkins.get(CHERUB, CultSkins.Look.GILT);
        }

        @Override
        protected void scale(CherubEntity e, PoseStack pose, float pt) {
            pose.scale(1.5F, 1.5F, 1.5F);
        }
    }

    static final class Penitent extends RevenantRenderer {
        Penitent(EntityRendererProvider.Context c) {
            super(c);
        }

        @Override
        public ResourceLocation getTextureLocation(RevenantEntity e) {
            return CultSkins.get(REVENANT, CultSkins.Look.GILT);
        }

        @Override
        protected void scale(RevenantEntity e, PoseStack pose, float pt) {
            pose.scale(1.12F, 1.12F, 1.12F);
        }
    }
}
