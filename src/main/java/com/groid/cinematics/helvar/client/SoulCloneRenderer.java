package com.groid.cinematics.helvar.client;

import com.groid.cinematics.helvar.clone.SoulClone;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Draws {@link SoulClone} as the player it was: their own skin (from the tab list while they are online, else fetched by name, else the
 * default skin for their account), the wide or slim body that skin wants, their armour and what they hold, and over it all a pale
 * soul-light, so it is never taken for the real one.
 */
public class SoulCloneRenderer extends HumanoidMobRenderer<SoulClone, PlayerModel<SoulClone>> {
    private record Skin(ResourceLocation tex, boolean slim) {}

    private static final Map<UUID, Skin> SKINS = new HashMap<>();
    private static final java.util.Set<UUID> FETCHING = new java.util.HashSet<>();

    private final PlayerModel<SoulClone> wide, slim;

    public SoulCloneRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
        wide = model;
        slim = new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        addLayer(new HumanoidArmorLayer<>(this, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(ctx.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), ctx.getModelManager()));
        addLayer(new Soul(this));
    }

    private static Skin skin(SoulClone c) {
        UUID id = c.owner();
        if (id == null) return new Skin(DefaultPlayerSkin.getDefaultSkin(), false);
        Skin known = SKINS.get(id);
        if (known != null) return known;
        var mc = Minecraft.getInstance();
        PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(id);
        if (info != null) {
            Skin s = new Skin(info.getSkinLocation(), "slim".equals(info.getModelName()));
            SKINS.put(id, s);
            return s;
        }
        if (FETCHING.add(id) && !c.ownerName().isEmpty()) {
            net.minecraft.world.level.block.entity.SkullBlockEntity.updateGameprofile(new GameProfile(id, c.ownerName()), filled -> mc.execute(() -> {
                var tex = mc.getSkinManager().getInsecureSkinInformation(filled).get(MinecraftProfileTexture.Type.SKIN);
                ResourceLocation loc = tex == null ? DefaultPlayerSkin.getDefaultSkin(id) : mc.getSkinManager().registerTexture(tex, MinecraftProfileTexture.Type.SKIN);
                SKINS.put(id, new Skin(loc, tex != null && "slim".equals(tex.getMetadata("model"))));
            }));
        }
        return new Skin(DefaultPlayerSkin.getDefaultSkin(id), DefaultPlayerSkin.getSkinModelName(id).equals("slim"));
    }

    @Override
    public void render(SoulClone c, float yaw, float partial, PoseStack ps, MultiBufferSource buffers, int light) {
        model = skin(c).slim() ? slim : wide;
        model.setAllVisible(true);
        // a bow is held drawn
        boolean bow = c.getMainHandItem().getItem() instanceof BowItem || c.getMainHandItem().getItem() instanceof CrossbowItem;
        model.rightArmPose = bow && c.isAggressive() ? HumanoidModel.ArmPose.BOW_AND_ARROW : HumanoidModel.ArmPose.ITEM;
        model.leftArmPose = HumanoidModel.ArmPose.ITEM;
        super.render(c, yaw, partial, ps, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(SoulClone c) {
        return skin(c).tex();
    }

    /** The soul in it: the skin again, full-bright and pale blue, faint and slowly pulsing. */
    private static final class Soul extends RenderLayer<SoulClone, PlayerModel<SoulClone>> {
        Soul(RenderLayerParent<SoulClone, PlayerModel<SoulClone>> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack ps, MultiBufferSource buffers, int light, SoulClone c, float limbSwing, float limbSwingAmount, float partial, float age,
                           float headYaw, float headPitch) {
            if (c.isInvisible()) return;
            float pulse = 0.16F + 0.06F * (float) Math.sin(age * 0.12F);
            getParentModel().renderToBuffer(ps, buffers.getBuffer(RenderType.eyes(skin(c).tex())), 0xF000F0, OverlayTexture.NO_OVERLAY, 0.45F, 0.9F, 1F, pulse * 1.8F);
        }
    }
}
