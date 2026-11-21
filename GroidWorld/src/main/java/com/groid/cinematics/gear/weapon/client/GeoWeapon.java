package com.groid.cinematics.gear.weapon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * A boss weapon drawn from the boss's own GeckoLib model: the weapon's bones lifted out of it (tools/gen_weapons.py), with his own
 * textures, one per form (and the glow of each, drawn full bright). The item's own renderer is kept for everything that is not a player's
 * hands ({@link WeaponModels} says which, just before the item renderer calls this).
 */
public final class GeoWeapon extends BlockEntityWithoutLevelRenderer {
    private final ResourceLocation geo;
    private final ResourceLocation[] textures;
    private final ResourceLocation[] glows;
    private final float scale;
    private final Thing thing = new Thing();
    private GeoObjectRenderer<Thing> renderer;
    @Nullable
    private BlockEntityWithoutLevelRenderer own;
    /** The form to draw next (set by the model, used once), or -1: the item's own renderer draws it. */
    private int next = -1;

    /** {@code glows[i]} may be null (that form does not glow). */
    public GeoWeapon(ResourceLocation geo, float scale, ResourceLocation[] textures, ResourceLocation[] glows) {
        // the vanilla parts (dispatcher, entity models) are only for vanilla's own items: none here, and this may be made before the game has them
        super(null, null);
        this.geo = geo;
        this.scale = scale;
        this.textures = textures;
        this.glows = glows;
    }

    void over(BlockEntityWithoutLevelRenderer own) {
        this.own = own;
    }

    void next(int form) {
        next = form;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int form = next;
        next = -1;
        if (form < 0) {
            if (own != null) own.renderByItem(stack, ctx, pose, buffers, light, overlay);
            return;
        }
        if (renderer == null) renderer = renderer();
        thing.form = Math.min(form, textures.length - 1);
        renderer.render(pose, thing, buffers, null, null, light);
    }

    private GeoObjectRenderer<Thing> renderer() {
        GeoObjectRenderer<Thing> r = new GeoObjectRenderer<>(new GeoModel<Thing>() {
            @Override
            public ResourceLocation getModelResource(Thing t) {
                return geo;
            }

            @Override
            public ResourceLocation getTextureResource(Thing t) {
                return textures[t.form];
            }

            @Override
            public ResourceLocation getAnimationResource(Thing t) {
                return new ResourceLocation(com.groid.cinematics.GroidCinematics.MOD_ID, "animations/weapon/empty.animation.json");
            }
        }) {
            @Override
            public void preRender(PoseStack pose, Thing t, BakedGeoModel model, @Nullable MultiBufferSource buffers, @Nullable VertexConsumer buffer,
                                  boolean reRender, float partial, int light, int overlay, float r, float g, float b, float a) {
                // GeoObjectRenderer centres the object on its block (the grip, for ours); then the boss's scale for a player
                if (reRender) return;
                super.preRender(pose, t, model, buffers, buffer, false, partial, light, overlay, r, g, b, a);
                pose.scale(scale, scale, scale);
            }
        };
        r.addRenderLayer(new GeoRenderLayer<>(r) {
            @Override
            public void render(PoseStack pose, Thing t, BakedGeoModel model, RenderType type, MultiBufferSource buffers, VertexConsumer buffer, float partial,
                               int light, int overlay) {
                ResourceLocation glow = glows[t.form];
                if (glow == null) return;
                RenderType eyes = RenderType.eyes(glow);
                getRenderer().reRender(model, pose, buffers, t, eyes, buffers.getBuffer(eyes), partial, LightTexture.FULL_BRIGHT, overlay, 1, 1, 1, 1);
            }
        });
        return r;
    }

    /** What GeckoLib draws: the weapon in one of its forms (no animations of its own). */
    static final class Thing implements GeoAnimatable {
        private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
        int form;

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            return cache;
        }

        @Override
        public double getTick(Object o) {
            return Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime();
        }
    }
}
