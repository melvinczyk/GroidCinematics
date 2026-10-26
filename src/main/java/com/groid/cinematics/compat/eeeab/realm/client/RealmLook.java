package com.groid.cinematics.compat.eeeab.realm.client;

import com.eeeab.eeeabsmobs.client.model.entity.ModelRealmWarden;
import com.eeeab.eeeabsmobs.client.render.ModRenderType;
import com.eeeab.eeeabsmobs.client.render.layer.LayerGlow;
import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;
import com.eeeab.eeeabsmobs.sever.init.EntityInit;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.util.List;

/**
 * The Realm Warden overloaded is red where it was blue: its glow and its booster's flame are drawn from its own textures turned red
 * ({@code tools/gen_realm_fx.py}) once it is in its second phase. Its two glow layers are wrapped (not replaced): the mod's own draws
 * as before unless we say otherwise. A scene of ours on it ({@link Driver}) decides how much of each shows: flickering as it shorts
 * out, dark while it is down, the red coming up as it gets back up, and dark again in death.
 */
public final class RealmLook {
    private static final ResourceLocation RED_GLOW = new ResourceLocation("groidcinematics", "textures/entity/realm/realm_warden_glow_red.png"),
            RED_FLAME = new ResourceLocation("groidcinematics", "textures/entity/realm/realm_warden_exhaust_red.png");

    /** How much of its blue glow (0 hidden, else shown) and of the red (its brightness) a scene wants now. */
    public record Glow(float blue, float red) {}

    /** A scene of ours that drives its glow. */
    public interface Driver {
        Glow glow(SceneCtx c, float time);
    }

    private RealmLook() {}

    public static void install(IEventBus modBus) {
        modBus.addListener(RealmLook::onLayers);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void onLayers(EntityRenderersEvent.AddLayers event) {
        LivingEntityRenderer r = event.getRenderer(EntityInit.REALM_WARDEN.get());
        if (r == null) return;
        try {
            // its model, playing our moves' clips over its own (RealmPose)
            ObfuscationReflectionHelper.setPrivateValue(LivingEntityRenderer.class, r,
                    new RealmPose.Model(event.getEntityModels().bakeLayer(com.eeeab.eeeabsmobs.client.model.util.ModModelLayer.REALM_WARDEN)), "f_115290_");
            List<RenderLayer> layers = ObfuscationReflectionHelper.getPrivateValue(LivingEntityRenderer.class, r, "f_115291_");
            int glows = 0;
            for (int i = 0; i < layers.size(); i++) {
                if (!(layers.get(i) instanceof LayerGlow g) || layers.get(i) instanceof Swap) continue;
                // the first is its glow, the second its booster's flame (RenderRealmWarden's order)
                layers.set(i, new Swap(r, g, glows++ == 0));
            }
        } catch (RuntimeException ex) {
            GroidCinematics.LOG.warn("[realm] could not wrap the Realm Warden's glow layers: {}", ex.toString());
        }
    }

    /** What shows of it now. */
    static Glow glow(EntityRealmWarden e, float partial) {
        SceneCtx c = ClientScenes.ctx();
        if (c != null && c.subject() == e && ClientScenes.script() instanceof Driver d) return d.glow(c, c.time(partial));
        return e.isSecondPhase() ? new Glow(0F, 1F) : new Glow(1F, 0F);
    }

    private static final class Swap extends RenderLayer<EntityRealmWarden, ModelRealmWarden> {
        private final RenderLayer<EntityRealmWarden, ModelRealmWarden> inner;
        private final boolean seams;

        Swap(RenderLayerParent<EntityRealmWarden, ModelRealmWarden> parent, RenderLayer<EntityRealmWarden, ModelRealmWarden> inner, boolean seams) {
            super(parent);
            this.inner = inner;
            this.seams = seams;
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, EntityRealmWarden e, float limb, float limbAmount, float partial,
                           float age, float headYaw, float headPitch) {
            Glow g = glow(e, partial);
            if (g.blue > 0.5F) inner.render(pose, buffers, light, e, limb, limbAmount, partial, age, headYaw, headPitch);
            if (g.red <= 0.01F || !e.isGlow()) return;
            if (seams) {
                RenderType rt = RenderType.eyes(RED_GLOW);
                getParentModel().renderToBuffer(pose, buffers.getBuffer(rt), 0xF000F0, OverlayTexture.NO_OVERLAY, g.red, g.red, g.red, 1F);
            } else {
                RenderType rt = ModRenderType.getGlowingTranslucentEffect(RED_FLAME);
                getParentModel().renderToBuffer(pose, buffers.getBuffer(rt), 0xF000F0, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 0.4F * g.red);
            }
        }
    }
}
