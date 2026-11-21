package com.groid.cinematics.compat.legendary.obliterator.hunt.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.legendary.obliterator.hunt.HuntEntities;
import com.groid.cinematics.compat.legendary.obliterator.hunt.HuntMob;
import com.groid.cinematics.compat.legendary.obliterator.hunt.SeekerDrone;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Draws a Hunt mob from entity/hunt/&lt;name&gt; (geo, texture, animations), its lantern and iris full-bright from the _glowmask. */
public final class HuntRenderer extends GeoEntityRenderer<HuntMob> {
    public HuntRenderer(EntityRendererProvider.Context ctx, String name, float scale, float shadow) {
        super(ctx, new DefaultedEntityGeoModel<>(GroidCinematics.id("hunt/" + name), true));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        withScale(scale);
        shadowRadius = shadow;
    }

    @Override
    public void render(HuntMob mob, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        super.render(mob, yaw, partial, pose, buffers, light);
        float k = mob.beamStrength();
        if (k <= 0.01F || mob.isDeadOrDying()) return;
        // the pose sits on the mob: world points are drawn relative to where it stands
        Vec3 at = new Vec3(Mth.lerp(partial, mob.xOld, mob.getX()), Mth.lerp(partial, mob.yOld, mob.getY()), Mth.lerp(partial, mob.zOld, mob.getZ()));
        HuntBeam.draw(pose, buffers, at, mob.beamFrom(), mob.beamTo(), k, mob.beamRings(), SeekerDrone.RING_DROP, mob.tickCount + partial);
    }

    @Override
    protected float getDeathMaxRotation(HuntMob animatable) {
        return 0F;                                    // its own death animation
    }

    @SuppressWarnings("unchecked")
    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            if (!HuntEntities.available()) return;
            e.registerEntityRenderer((EntityType<HuntMob>) HuntEntities.type(HuntEntities.LANCE), ctx -> new HuntRenderer(ctx, HuntEntities.LANCE, 0.8F, 0.9F));
            e.registerEntityRenderer((EntityType<HuntMob>) HuntEntities.type(HuntEntities.DRONE), ctx -> new HuntRenderer(ctx, HuntEntities.DRONE, 0.9F, 0.3F));
            e.registerEntityRenderer((EntityType<com.groid.cinematics.compat.legendary.obliterator.hunt.AlphaBeam>) HuntEntities.beamType(), AlphaBeamRenderer::new);
        });
    }
}
