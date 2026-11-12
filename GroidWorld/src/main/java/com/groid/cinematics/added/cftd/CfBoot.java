package com.groid.cinematics.added.cftd;

import com.groid.cinematics.added.cftd.client.renderer.*;
import com.groid.cinematics.core.command.CineCommand;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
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
 * GROID: switches on three bosses from Call From The Depth (by RN6, Academic Free License 3.0, docs/THIRD_PARTY.md), ported by tools/port_memory_mobs.py with
 * their own AI procedures: the Agony Soul, the Marble Guardian (the original's Injured Ancient Guard on the marble guard model, with its shields) and the Deep
 * Darkest Spawn (both phases, with the Jaws it calls), under {@code groidcinematics:cf_*}. Nothing spawns them but {@code /groid cf summon}; they are memory bosses.
 */
public final class CfBoot {
    private CfBoot() {}

    private static final Map<String, RegistryObject<? extends EntityType<?>>> SUMMONABLE = new LinkedHashMap<>();

    public static void init(IEventBus modBus) {
        CfEntities.REGISTRY.register(modBus);
        CfBlocks.REGISTRY.register(modBus);
        CfMobEffects.REGISTRY.register(modBus);
        CfSounds.REGISTRY.register(modBus);
        CfParticles.REGISTRY.register(modBus);
        modBus.addListener(CfEntities::attributes);
        MinecraftForge.EVENT_BUS.addListener(CfBoot::tick);
        MinecraftForge.EVENT_BUS.addListener(CfAnimationSync::tick);
        SUMMONABLE.put("agony_soul", CfEntities.AGONYSOUL);
        SUMMONABLE.put("marble_guardian", CfEntities.INJURED_ANCIENT_GUARD);
        SUMMONABLE.put("deep_darkest_spawn", CfEntities.DEEPDARKESTSPAWN);
        SUMMONABLE.put("deep_darkest_spawn_two", CfEntities.DEEPDARKESTSPWANSECONDPHASE);
        CineCommand.branch(CfBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            modBus.addListener(Client::renderers);
            modBus.addListener(CfParticles::providers);
        });
    }

    // ---- the original's server work queue (CallfromthedepthMod.queueServerWork) --------------------------------------------------------------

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

    // ---- /groid cf summon <mob> | cleanup ------------------------------------------------------------------------------------------------

    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("cf");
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
                if (e.getType().builtInRegistryHolder().key().location().getPath().startsWith("cf_")) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " Call From The Depth entities from this dimension."), true);
            return n;
        }));
        root.then(d);
    }

    private static final class Client {
        @SuppressWarnings({"unchecked", "rawtypes"})
        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(CfEntities.AGONYSOUL.get(), AgonysoulRenderer::new);
            e.registerEntityRenderer(CfEntities.DEEPDARKESTSPAWN.get(), DeepdarkestspawnRenderer::new);
            e.registerEntityRenderer(CfEntities.DEEPDARKESTSPWANSECONDPHASE.get(), DeepdarkestspwansecondphaseRenderer::new);
            e.registerEntityRenderer(CfEntities.INJURED_ANCIENT_GUARD.get(), InjuredmarbleguardRenderer::new);
            e.registerEntityRenderer(CfEntities.MARBLEGUARDSHIELD.get(), MarbleguardshieldRenderer::new);
            e.registerEntityRenderer(CfEntities.MARBLEGUARDSHIELDREPAIR.get(), MarbleguardshieldrepairRenderer::new);
            e.registerEntityRenderer(CfEntities.JAWS.get(), JawsRenderer::new);
            e.registerEntityRenderer(CfEntities.SHELTERDESPAIR.get(), ShelterdespairRenderer::new);
            e.registerEntityRenderer(CfEntities.SHELTERVENOM.get(), SheltervenomRenderer::new);
        }
    }
}
