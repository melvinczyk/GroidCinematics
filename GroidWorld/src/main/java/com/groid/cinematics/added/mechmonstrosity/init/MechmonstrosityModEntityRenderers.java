/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.EntityType
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.EntityRenderersEvent$RegisterRenderers
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.groid.cinematics.added.mechmonstrosity.init;

import com.groid.cinematics.added.mechmonstrosity.client.renderer.MBA03Renderer;
import com.groid.cinematics.added.mechmonstrosity.client.renderer.MBA05Renderer;
import com.groid.cinematics.added.mechmonstrosity.client.renderer.MBA14Renderer;
import com.groid.cinematics.added.mechmonstrosity.client.renderer.MechMonstrosity02Renderer;
import com.groid.cinematics.added.mechmonstrosity.client.renderer.MechMonstrosityRenderer;
import com.groid.cinematics.added.mechmonstrosity.client.renderer.RocketRenderer;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class MechmonstrosityModEntityRenderers {
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer((EntityType)MechmonstrosityModEntities.MECH_MONSTROSITY.get(), MechMonstrosityRenderer::new);
        event.registerEntityRenderer((EntityType)MechmonstrosityModEntities.MBA_03.get(), MBA03Renderer::new);
        event.registerEntityRenderer((EntityType)MechmonstrosityModEntities.ROCKET.get(), RocketRenderer::new);
        event.registerEntityRenderer((EntityType)MechmonstrosityModEntities.MBA_05.get(), MBA05Renderer::new);
        event.registerEntityRenderer((EntityType)MechmonstrosityModEntities.MBA_14.get(), MBA14Renderer::new);
        event.registerEntityRenderer((EntityType)MechmonstrosityModEntities.MECH_MONSTROSITY_02.get(), MechMonstrosity02Renderer::new);
        event.registerEntityRenderer(MechmonstrosityModEntities.MECH_BEAM.get(), com.groid.cinematics.added.mechmonstrosity.client.fx.MechBeamRenderer::new);
        event.registerEntityRenderer(MechmonstrosityModEntities.MECH_BULLET.get(), com.groid.cinematics.added.mechmonstrosity.client.fx.MechBulletRenderer::new);
        event.registerEntityRenderer(MechmonstrosityModEntities.MECH_ARC.get(), com.groid.cinematics.added.mechmonstrosity.client.fx.MechArcRenderer::new);
        event.registerEntityRenderer(MechmonstrosityModEntities.MECH_WAVE.get(), com.groid.cinematics.added.mechmonstrosity.client.fx.MechWaveRenderer::new);
    }
}

