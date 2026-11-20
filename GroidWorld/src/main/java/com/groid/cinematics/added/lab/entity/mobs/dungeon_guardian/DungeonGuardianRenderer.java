package com.groid.cinematics.added.lab.entity.mobs.dungeon_guardian;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossModel;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * The Dungeon Guardian drawn: Zaevorath's model and animations with its set's skin ({@code textures/entity/dungeon_guardian/<set>.png}, made by
 * {@code tools/make_guardian_skins.py}), then two layers tinted in the phase's colour: the element plates (a grey mask, lit) and the glow (a grey mask,
 * full bright). One skin per set and two shared masks, instead of a texture per set and element.
 */
public class DungeonGuardianRenderer extends ZaevorathBossRenderer {
    private static final ResourceLocation PLATES = new ResourceLocation("groidcinematics", "textures/entity/dungeon_guardian/plates.png");
    private static final ResourceLocation GLOW = new ResourceLocation("groidcinematics", "textures/entity/dungeon_guardian/glow.png");

    public DungeonGuardianRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new Model());
        this.addRenderLayer(new Tint(this, PLATES, false));
        this.addRenderLayer(new Tint(this, GLOW, true));
    }

    static final class Model extends ZaevorathBossModel {
        /** Per set: its own geo ({@code geo/dungeon_guardian/<set>.geo.json}: Zaevorath's bones plus the set's added parts, docs/delve/KEEPERS.md) or the base body. */
        private static final java.util.Map<String, ResourceLocation> GEOS = new java.util.concurrent.ConcurrentHashMap<>();

        @Override
        public ResourceLocation getModelResource(ZaevorathBossEntity e) {
            String set = e instanceof DungeonGuardianEntity g ? g.profile().id() : GuardianProfile.DEFAULT;
            return GEOS.computeIfAbsent(set, id -> {
                ResourceLocation geo = new ResourceLocation("groidcinematics", "geo/dungeon_guardian/" + id + ".geo.json");
                return net.minecraft.client.Minecraft.getInstance().getResourceManager().getResource(geo).isPresent() ? geo : ZaevorathBossModel.MODEL;
            });
        }

        @Override
        public ResourceLocation getTextureResource(ZaevorathBossEntity e) {
            String set = e instanceof DungeonGuardianEntity g ? g.profile().id() : GuardianProfile.DEFAULT;
            return new ResourceLocation("groidcinematics", "textures/entity/dungeon_guardian/" + set + ".png");
        }
    }

    static final class Tint extends GeoRenderLayer<ZaevorathBossEntity> {
        private final ResourceLocation texture;
        private final boolean glow;

        Tint(GeoRenderer<ZaevorathBossEntity> renderer, ResourceLocation texture, boolean glow) {
            super(renderer);
            this.texture = texture;
            this.glow = glow;
        }

        @Override
        public void render(PoseStack pose, ZaevorathBossEntity e, BakedGeoModel model, RenderType type, MultiBufferSource buffers, VertexConsumer buffer,
                           float partialTick, int light, int overlay) {
            if (e.isHiddenModel() || glow && !e.isEmissiveEnabled()) return;
            int c = e.getShieldColorHex();
            float r = (c >> 16 & 255) / 255f, g = (c >> 8 & 255) / 255f, b = (c & 255) / 255f;
            RenderType rt = glow ? RenderType.eyes(texture) : RenderType.entityCutoutNoCull(texture);
            this.getRenderer().reRender(this.getDefaultBakedModel(e), pose, buffers, e, rt, buffers.getBuffer(rt), partialTick, light,
                    glow ? OverlayTexture.NO_OVERLAY : overlay, r, g, b, 1f);
        }
    }
}
