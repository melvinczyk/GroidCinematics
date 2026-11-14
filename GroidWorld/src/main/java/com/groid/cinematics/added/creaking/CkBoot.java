package com.groid.cinematics.added.creaking;

import com.groid.cinematics.added.creaking.client.renderer.*;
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
 * GROID: switches on the Cruncher from The Creaking Forest (by Citron, GPLv3, docs/notices/NOTICE-creakingforest.txt), ported by tools/port_memory_mobs.py
 * creaking with its own AI procedures: the fight (creaking_bossfight: the near and far blows, the shockwave, the nerves under the floor, the falling
 * ceiling, the Creakings it calls, the weak point it bares), what it calls and the blocks of its room, under {@code groidcinematics:ck_*}. Nothing spawns
 * it but the Memory Hall and {@code /groid ck summon}; it is a memory boss.
 */
public final class CkBoot {
    private CkBoot() {}

    private static final Map<String, RegistryObject<? extends EntityType<?>>> SUMMONABLE = new LinkedHashMap<>();

    public static void init(IEventBus modBus) {
        CkEntities.REGISTRY.register(modBus);
        CkBlocks.REGISTRY.register(modBus);
        CkMobEffects.REGISTRY.register(modBus);
        CkSounds.REGISTRY.register(modBus);
        CkParticles.REGISTRY.register(modBus);
        modBus.addListener(CkEntities::attributes);
        MinecraftForge.EVENT_BUS.addListener(CkBoot::tick);
        MinecraftForge.EVENT_BUS.addListener(CkAnimationSync::tick);
        SUMMONABLE.put("cruncher", CkEntities.CREAKING_BOSSFIGHT);
        CineCommand.branch(CkBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            modBus.addListener(Client::renderers);
            modBus.addListener(CkParticles::providers);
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

    // ---- /groid ck summon <mob> | cleanup ------------------------------------------------------------------------------------------------

    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("ck");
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
                if (e.getType().builtInRegistryHolder().key().location().getPath().startsWith("ck_")) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " Creaking Forest entities from this dimension."), true);
            return n;
        }));
        root.then(d);
    }

    private static final class Client {
        @SuppressWarnings({"unchecked", "rawtypes"})
        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(CkEntities.CREAKING.get(), CreakingRenderer::new);
            e.registerEntityRenderer(CkEntities.LOOK_ENTITY.get(), LookEntityRenderer::new);
            e.registerEntityRenderer(CkEntities.CREAKING_TALL.get(), CreakingTallRenderer::new);
            e.registerEntityRenderer(CkEntities.CREAKING_HOLD.get(), CreakingHoldRenderer::new);
            e.registerEntityRenderer(CkEntities.CREAKINGBOSS.get(), CreakingbossRenderer::new);
            e.registerEntityRenderer(CkEntities.AMBER_FLY.get(), EmberFlyRenderer::new);
            e.registerEntityRenderer(CkEntities.AMBERENTITY.get(), AmberentityRenderer::new);
            e.registerEntityRenderer(CkEntities.LOCATORENTITY.get(), LocatorentityRenderer::new);
            e.registerEntityRenderer(CkEntities.CREAKING_BOSSFIGHT.get(), CreakingBossfightRenderer::new);
            e.registerEntityRenderer(CkEntities.BOSS_HITENTITY.get(), BossHitentityRenderer::new);
            e.registerEntityRenderer(CkEntities.THE_CRUNCHER.get(), TheCruncherRenderer::new);
        }
    }
}
