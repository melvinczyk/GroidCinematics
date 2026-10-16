package com.groid.cinematics.helvar.client;

import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.compat.hadean.client.HadeanFx;
import com.groid.cinematics.compat.hadean.client.NetherExpCandle;
import com.groid.cinematics.helvar.army.TreacherousCandle;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;

/**
 * A Treacherous Candle of Helvar's fight: the Sanctum's own candle (Jaden's Nether Expansion's block model, the one the Enforcer's scene
 * draws; a blue candle without that mod), its blue flame burning tall, its light pooled on the floor with his seal turning in it. Each
 * blow it takes makes the flame gutter lower.
 */
public final class TreacherousCandleRenderer extends EntityRenderer<TreacherousCandle> {
    private static final ResourceLocation SEAL = com.groid.cinematics.GroidCinematics.id("textures/fx/helvar_seal.png");
    private static final float SCALE = 1.0F, TIP = 1.45F;

    public TreacherousCandleRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(TreacherousCandle e) {
        return HadeanFx.WHITE;
    }

    @Override
    public void render(TreacherousCandle e, float yaw, float partial, PoseStack ps, MultiBufferSource buf, int light) {
        Vec3 o = e.getPosition(partial);
        float t = e.tickCount + partial;
        float rise = Mth.clamp(t / 12F, 0, 1);
        float held = 1F - e.struck() / (float) TreacherousCandle.HOLDS;
        // the candle itself, standing up out of the floor as it is set
        Vec3 base = o.add(0, -1.2 * (1 - rise), 0);
        if (!NetherExpCandle.draw(ps, buf, o, base, SCALE, e.getId() * 37F, true)) {
            ps.pushPose();
            ps.translate(base.x - o.x, base.y - o.y, base.z - o.z);
            ps.mulPose(Axis.YP.rotationDegrees(e.getId() * 37F));
            ps.scale(1.6F, 1.6F, 1.6F);
            ps.translate(-0.5, 0, -0.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(Blocks.BLUE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 4).setValue(CandleBlock.LIT, true),
                    ps, buf, 0xF000F0, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
            ps.popPose();
        }
        // its flame: tall and blue, guttering lower with each blow
        float flick = 0.85F + 0.15F * Mth.sin(t * 0.9F + e.getId()) * Mth.sin(t * 0.37F);
        Vec3 tip = base.add(0, TIP, 0);
        HadeanFx.flame(ps, buf, o, tip.add(0, 0.12, 0), 0.32F * (0.45F + 0.55F * held) * flick, HadeanFx.BLUE, rise, t, e.getId());
        HadeanFx.flame(ps, buf, o, tip.add(0, 0.05, 0), 0.14F * flick, HadeanFx.PALE, rise, t, e.getId() + 1);
        // its light on the floor, his seal turning in it
        Vec3 floor = o.add(0, 0.05, 0);
        Draw.ring(buf.getBuffer(CineRenderTypes.glow()), ps, o, floor, 0.1, 2.8, 40, HelvarFxDraw.col(HadeanFx.BLUE, 0.3F * rise * held), 0);
        double r = 1.3, ang = t * 0.02 + e.getId();
        Vec3 ex = new Vec3(Math.cos(ang) * r, 0, Math.sin(ang) * r), ez = new Vec3(-Math.sin(ang) * r, 0, Math.cos(ang) * r);
        Draw.quadUv(buf.getBuffer(CineRenderTypes.additive(SEAL)), ps, o, floor.subtract(ex).subtract(ez), floor.add(ex).subtract(ez), floor.add(ex).add(ez), floor.subtract(ex).add(ez),
                HelvarFxDraw.col(HadeanFx.BLUE, 0.7F * rise * held), 0, 0, 1, 1);
    }
}
