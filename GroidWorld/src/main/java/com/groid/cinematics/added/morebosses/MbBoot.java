package com.groid.cinematics.added.morebosses;

import com.groid.cinematics.added.morebosses.client.renderer.*;
import com.groid.cinematics.core.command.CineCommand;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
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
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: switches on the Copper Monstrosity from Lu's More Bosses and Mobs (by That LucaTube and JorginhoAMM, All Rights Reserved, docs/THIRD_PARTY.md),
 * ported by tools/port_memory_mobs.py with its own AI: the boss, its Wind Burst, the Oil Engineer and Oil Drop it calls, under {@code groidcinematics:mb_*}.
 * Nothing spawns it but {@code /groid mb summon}; it is a memory boss.
 */
public final class MbBoot {
    private MbBoot() {}

    private static final Map<String, RegistryObject<? extends EntityType<?>>> SUMMONABLE = new LinkedHashMap<>();

    public static void init(IEventBus modBus) {
        MbEntities.REGISTRY.register(modBus);
        modBus.addListener(MbEntities::attributes);
        MinecraftForge.EVENT_BUS.addListener(MbBoot::tick);
        MinecraftForge.EVENT_BUS.addListener(MbAnimationSync::tick);
        SUMMONABLE.put("copper_monstrosity", MbEntities.COPPER_MONSTROSITY);
        SUMMONABLE.put("oil_engineer", MbEntities.OIL_ENGINEER);
        CineCommand.branch(MbBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            modBus.addListener(Client::renderers);
            modBus.addListener(Client::layers);
        });
    }

    // ---- the original's server work queue (MorebossesMod.queueServerWork) ---------------------------------------------------------------------

    private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> WORK = new ConcurrentLinkedQueue<>();

    public static void queueServerWork(int tick, Runnable action) {
        if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) WORK.add(new AbstractMap.SimpleEntry<>(action, tick));
    }

    private static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        List<AbstractMap.SimpleEntry<Runnable, Integer>> due = new ArrayList<>();
        WORK.forEach(w -> {
            w.setValue(w.getValue() - 1);
            if (w.getValue() == 0) due.add(w);
        });
        due.forEach(w -> w.getKey().run());
        WORK.removeAll(due);
    }

    // ---- /groid mb summon <mob> | cleanup ------------------------------------------------------------------------------------------------

    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("mb");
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
                if (e.getType().builtInRegistryHolder().key().location().getPath().startsWith("mb_")) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " More Bosses entities from this dimension."), true);
            return n;
        }));
        root.then(d);
    }

    private static final class Client {
        static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
            e.registerLayerDefinition(com.groid.cinematics.added.morebosses.client.model.ModelCustomModel.LAYER_LOCATION, com.groid.cinematics.added.morebosses.client.model.ModelCustomModel::createBodyLayer);
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(MbEntities.COPPER_MONSTROSITY.get(), CopperMonstrosityRenderer::new);
            e.registerEntityRenderer(MbEntities.OIL_ENGINEER.get(), OilEngineerRenderer::new);
            e.registerEntityRenderer(MbEntities.WIND_BURST.get(), WindBurstRenderer::new);
            e.registerEntityRenderer((EntityType) MbEntities.OIL_DROP.get(), ThrownItemRenderer::new);
        }
    }
}
