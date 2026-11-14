package com.groid.cinematics.added.legend;

import com.groid.cinematics.added.legend.arena.LegendArena;
import com.groid.cinematics.added.legend.client.fx.HerobrineFxParticles;
import com.groid.cinematics.added.legend.client.fx.NaeusFxParticles;
import com.groid.cinematics.added.legend.client.renderer.*;
import com.groid.cinematics.added.legend.monument.Legend;
import com.groid.cinematics.core.command.CineCommand;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * GROID: switches on the six Legendary Bosses (docs/THIRD_PARTY.md; tools/port_legendary.py) as memory bosses, under {@code groidcinematics:lb_*}:
 * Herobrine, Notch, Null, Entity 303, Naeus, BlackBone, with what they summon and cast. Nothing spawns them but the Memory Hall and
 * {@code /groid lb summon <legend>} (the bare legend) or {@code /groid lb arena <legend>} (its Monument and trial where you stand, as the Hall builds it).
 */
public final class LbBoot {
    private LbBoot() {}

    public static void init(IEventBus modBus) {
        LbEntities.REGISTRY.register(modBus);
        LbEffects.REGISTRY.register(modBus);
        LbParticles.REGISTRY.register(modBus);
        LbBlocks.REGISTRY.register(modBus);
        LbItems.REGISTRY.register(modBus);
        modBus.addListener(LbEntities::attributes);
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(LbNet::register));
        CineCommand.branch(LbBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            modBus.addListener(Client::renderers);
            modBus.addListener(Client::particles);
        });
    }

    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("lb");
        var summon = Commands.literal("summon");
        var arena = Commands.literal("arena");
        for (Legend legend : Legend.values()) {
            summon.then(Commands.literal(legend.id()).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                Entity mob = legend.entityType().spawn(src.getLevel(), BlockPos.containing(src.getPosition()), MobSpawnType.COMMAND);
                if (mob == null) return 0;
                src.sendSuccess(() -> Component.literal(legend.id() + " arrives."), true);
                return 1;
            }));
            arena.then(Commands.literal(legend.id()).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                var p = src.getPlayerOrException();
                BlockPos c = BlockPos.containing(src.getPosition()).below();
                var f = LegendArena.begin(src.getLevel(), c, legend, p);
                var at = f.start();
                p.teleportTo(at.x, at.y, at.z);
                src.sendSuccess(() -> Component.literal("The Monument stirs for " + legend.id() + "."), true);
                return 1;
            }));
        }
        d.then(summon).then(arena);
        d.then(Commands.literal("cleanup").executes(ctx -> {
            List<Entity> found = new ArrayList<>();
            for (Entity e : ctx.getSource().getLevel().getAllEntities())
                if (e.getType().builtInRegistryHolder().key().location().getPath().startsWith("lb_")) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " Legendary Bosses entities from this dimension."), true);
            return n;
        }));
        root.then(d);
    }

    private static final class Client {
        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(LbEntities.HEROBRINE.get(), HerobrineGeoRenderer::new);
            e.registerEntityRenderer(LbEntities.ENTITY_303.get(), Entity303GeoRenderer::boss);
            e.registerEntityRenderer(LbEntities.ENTITY_303_CLONE.get(), Entity303GeoRenderer::clone);
            e.registerEntityRenderer(LbEntities.ENTITY_303_MINI.get(), Entity303GeoRenderer::mini);
            e.registerEntityRenderer(LbEntities.NULL.get(), NullGeoRenderer::new);
            e.registerEntityRenderer(LbEntities.NOTCH.get(), NotchGeoRenderer::new);
            e.registerEntityRenderer(LbEntities.NAEUS.get(), NaeusGeoRenderer::new);
            e.registerEntityRenderer(LbEntities.DREAD_SKELETON.get(), DreadSkeletonRenderer::new);
            e.registerEntityRenderer(LbEntities.NAEUS_GRASP.get(), NaeusGraspRenderer::new);
            e.registerEntityRenderer(LbEntities.BLACKBONE.get(), BlackBoneGeoRenderer::new);
            e.registerEntityRenderer(LbEntities.BEDROCK_SKULL.get(), BedrockSkullRenderer::new);
            e.registerEntityRenderer(LbEntities.MONUMENT_STATUE.get(), MonumentStatueRenderer::new);
        }

        static void particles(RegisterParticleProvidersEvent e) {
            e.registerSpecial(LbParticles.HEROBRINE_FX.get(), new HerobrineFxParticles.Provider());
            e.registerSpecial(LbParticles.NAEUS_FX.get(), new NaeusFxParticles.Provider());
        }
    }
}
