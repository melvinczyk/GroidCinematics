package com.groid.cinematics.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.helvar.army.HostEntities;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Draws Helvar's reskins: other bodies (the game's, other mods') in his colours (tools/host_mobs/reskins.py), their soul-light from a
 * _glow texture drawn full-bright over them by {@link Glow}.
 */
public final class HostReskins {
    private HostReskins() {}

    public static ResourceLocation tex(String name) {
        return GroidCinematics.id("textures/entity/host/" + name + ".png");
    }

    /** The soul-light of a reskin, full-bright and gently pulsing. */
    public static final class Glow<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
        private final ResourceLocation glow;

        public Glow(RenderLayerParent<T, M> parent, String name) {
            super(parent);
            glow = tex(name + "_glow");
        }

        @Override
        public void render(PoseStack ps, MultiBufferSource buffers, int light, T e, float limbSwing, float limbSwingAmount, float partial, float age,
                           float headYaw, float headPitch) {
            if (e.isInvisible()) return;
            float pulse = 0.8F + 0.2F * (float) Math.sin(age * 0.15F);
            getParentModel().renderToBuffer(ps, buffers.getBuffer(RenderType.eyes(glow)), 0xF000F0, OverlayTexture.NO_OVERLAY, pulse, pulse, pulse, 1F);
        }
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(HostEntities.SOUL_FX.get(), SoulFxRenderer::new));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(HostEntities.TREACHEROUS_CANDLE.get(), TreacherousCandleRenderer::new));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(HostEntities.SOUL_CLONE.get(), SoulCloneRenderer::new));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(HostEntities.SOUL_ZOMBIE.get(), ctx -> {
            ZombieRenderer r = new ZombieRenderer(ctx) {
                @Override
                public ResourceLocation getTextureLocation(Zombie z) {
                    return tex("soul_zombie");
                }
            };
            r.addLayer(new Glow<>(r, "soul_zombie"));
            return r;
        }));
    }

    @SuppressWarnings("unused")
    private static <T extends LivingEntity, M extends EntityModel<T>> void glow(LivingEntityRenderer<T, M> r, String name) {
        r.addLayer(new Glow<>(r, name));
    }
}
