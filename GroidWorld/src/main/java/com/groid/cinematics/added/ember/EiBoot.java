package com.groid.cinematics.added.ember;

import com.groid.cinematics.added.ember.client.renderer.*;
import com.groid.cinematics.core.command.CineCommand;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: switches on two bosses from Ember and Icicle (by its authors, All Rights Reserved, used on the owner's instruction for the private pack,
 * docs/THIRD_PARTY.md), ported 1:1 by tools/port_memory_mobs.py ember with their own AI: the Ice Sentinel (shield, missiles, spike bombs, ice beam, high
 * spikes, blizzard) and the Fire Gargoyle (magma balls and beam, fire tornado, meteors, the ancient flame circle), under {@code groidcinematics:ei_*}.
 * Nothing spawns them but {@code /groid ei summon}; they are memory bosses.
 */
public final class EiBoot {
    private EiBoot() {}

    private static final Map<String, RegistryObject<? extends EntityType<?>>> SUMMONABLE = new LinkedHashMap<>();

    public static void init(IEventBus modBus) {
        EiEntities.REGISTRY.register(modBus);
        EiMobEffects.REGISTRY.register(modBus);
        EiSounds.REGISTRY.register(modBus);
        EiParticles.REGISTRY.register(modBus);
        EiBlocks.REGISTRY.register(modBus);
        EiAttributes.REGISTRY.register(modBus);
        modBus.addListener(EiEntities::attributes);
        modBus.addListener(EiAttributes::players);
        MinecraftForge.EVENT_BUS.addListener(EiAnimationSync::tick);
        MinecraftForge.EVENT_BUS.addListener(EiAttributes::join);
        MinecraftForge.EVENT_BUS.addListener(EiAttributes::hurt);
        SUMMONABLE.put("ice_sentinel", EiEntities.ICE_SENTINEL);
        SUMMONABLE.put("fire_gargoyle", EiEntities.FIRE_GARGOYLE);
        CineCommand.branch(EiBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            modBus.addListener(Client::renderers);
            modBus.addListener(Client::layers);
            modBus.addListener(EiParticles::providers);
        });
    }

    // ---- /groid ei summon <mob> | cleanup ------------------------------------------------------------------------------------------------

    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("ei");
        var summon = Commands.literal("summon");
        SUMMONABLE.forEach((name, type) -> summon.then(Commands.literal(name).executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            Entity mob = type.get().spawn(src.getLevel(), BlockPos.containing(src.getPosition()), MobSpawnType.COMMAND);
            if (mob == null) {
                src.sendFailure(Component.literal("Could not spawn the " + name + "."));
                return 0;
            }
            if (mob instanceof net.minecraft.world.entity.Mob m) m.setPersistenceRequired();
            src.sendSuccess(() -> Component.literal("The " + name + " arrives."), true);
            return 1;
        })));
        d.then(summon);
        d.then(Commands.literal("cleanup").executes(ctx -> {
            List<Entity> found = new ArrayList<>();
            for (Entity e : ctx.getSource().getLevel().getAllEntities())
                if (e.getType().builtInRegistryHolder().key().location().getPath().startsWith("ei_")) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " Ember and Icicle entities from this dimension."), true);
            return n;
        }));
        root.then(d);
    }

    private static final class Client {
        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(EiEntities.ICE_SENTINEL.get(), IceSentinelRenderer::new);
            e.registerEntityRenderer(EiEntities.FIRE_GARGOYLE.get(), FireGargoyleRenderer::new);
            e.registerEntityRenderer(EiEntities.MAGMA_GARGOYLE_BALL.get(), MagmaGargoyleBallRenderer::new);
            e.registerEntityRenderer(EiEntities.AF_GMETEOR.get(), AFGmeteorRenderer::new);
            e.registerEntityRenderer(EiEntities.FGA_MAGMA_BEAM.get(), FGAMagmaBeamRenderer::new);
            e.registerEntityRenderer(EiEntities.FIRE_TORNADO_FGA.get(), FireTornadoFGARenderer::new);
            e.registerEntityRenderer(EiEntities.IS_SPIKE_BOMB_PROJECTILE.get(), ISSpikeBombProjectileRenderer::new);
            e.registerEntityRenderer(EiEntities.IS_MISSILE_PROJECTILE.get(), ISMissileProjectileRenderer::new);
            e.registerEntityRenderer(EiEntities.IS_ICE_BEAM_ATK.get(), ISIceBeamATKRenderer::new);
            e.registerEntityRenderer(EiEntities.IS_ICE_SPIKE.get(), ISIceSpikeRenderer::new);
            e.registerEntityRenderer(EiEntities.ANCIENT_FLAME_CIRCLE.get(), AncientFlameCircleRenderer::new);
            e.registerEntityRenderer(EiEntities.IS_HIGHSPIKEATK.get(), ISHighspikeatkRenderer::new);
        }

        static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
            e.registerLayerDefinition(com.groid.cinematics.added.ember.client.model.ModelISIceSpikeProjectile.LAYER_LOCATION, com.groid.cinematics.added.ember.client.model.ModelISIceSpikeProjectile::createBodyLayer);
        }
    }
}
