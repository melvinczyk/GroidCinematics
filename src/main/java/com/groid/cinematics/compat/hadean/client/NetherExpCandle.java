package com.groid.cinematics.compat.hadean.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

/**
 * The Treacherous Candle of Jaden's Nether Expansion (the Sanctum's seal on Ignis and on the Enforcer), drawn as the real block. Found by
 * registry name only, so the mod stays optional: without it {@link #state} is null and the scene draws its own candle.
 */
public final class NetherExpCandle {
    private static final ResourceLocation ID = new ResourceLocation("netherexp", "treacherous_candle");

    private NetherExpCandle() {}

    @Nullable
    public static BlockState state(boolean lit) {
        Block b = ForgeRegistries.BLOCKS.getValue(ID);
        if (b == null || b == Blocks.AIR) return null;
        BlockState s = b.defaultBlockState();
        Property<?> p = b.getStateDefinition().getProperty("lit");
        if (p instanceof BooleanProperty bp) s = s.setValue(bp, lit);
        return s;
    }

    /** The candle standing on {@code base}, {@code scale} times a block, turned {@code yaw} degrees. False if the mod is not there. */
    public static boolean draw(PoseStack ps, MultiBufferSource buffers, Vec3 cam, Vec3 base, float scale, float yaw, boolean lit) {
        BlockState s = state(lit);
        if (s == null) return false;
        ps.pushPose();
        ps.translate(base.x - cam.x, base.y - cam.y, base.z - cam.z);
        ps.mulPose(Axis.YP.rotationDegrees(yaw));
        ps.scale(scale, scale, scale);
        ps.translate(-0.5, 0, -0.5);
        try {
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(s, ps, buffers, 0xF000F0, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
        } finally {
            ps.popPose();
        }
        return true;
    }
}
