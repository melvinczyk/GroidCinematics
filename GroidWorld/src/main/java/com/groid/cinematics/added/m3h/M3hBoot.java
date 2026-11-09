package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.m3h.client.renderer.*;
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
 * GROID: switches on the M3H monsters (Monster Hunter: Heaven and Hell by its MCreator author, docs/THIRD_PARTY.md), ported 1:1 by tools/port_m3h.py: the original
 * entities, AI procedures, hitboxes, projectiles and effects, under {@code groidcinematics:m3h_*}. Nothing spawns them but {@code /groid m3h summon}. This holds what
 * the original's main class did for them: its registers and its server work queue ({@link #queueServerWork}).
 */
public final class M3hBoot {
    private M3hBoot() {}

    /** What {@code /groid m3h summon} can name. */
    private static final Map<String, RegistryObject<? extends EntityType<?>>> SUMMONABLE = new LinkedHashMap<>();

    public static void init(IEventBus modBus) {
        M3hEntities.REGISTRY.register(modBus);
        M3hMobEffects.REGISTRY.register(modBus);
        M3hSounds.REGISTRY.register(modBus);
        M3hParticles.REGISTRY.register(modBus);
        modBus.addListener(M3hEntities::attributes);
        MinecraftForge.EVENT_BUS.addListener(M3hBoot::tick);
        MinecraftForge.EVENT_BUS.addListener(M3hAnimationSync::tick);
        MinecraftForge.EVENT_BUS.addListener(M3hAnimationSync::join);
        MinecraftForge.EVENT_BUS.addListener(M3hCombat::tick);
        SUMMONABLE.put("arzuros", M3hEntities.ARZUROS);
        SUMMONABLE.put("barioth", M3hEntities.BARIOTH);
        SUMMONABLE.put("basarios", M3hEntities.BASARIOS);
        SUMMONABLE.put("bulldrome", M3hEntities.BULLDROME);
        SUMMONABLE.put("nargacuga", M3hEntities.NARGACUGA);
        SUMMONABLE.put("plesioth", M3hEntities.PLESIOTH);
        SUMMONABLE.put("popo", M3hEntities.POPO);
        SUMMONABLE.put("rhenokaika", M3hEntities.RHENOKAIKA);
        SUMMONABLE.put("tetsucabra", M3hEntities.TETSUCABRA);
        SUMMONABLE.put("uragaan", M3hEntities.URAGAAN);
        SUMMONABLE.put("zamtrios", M3hEntities.ZAMTRIOS);
        CineCommand.branch(M3hBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            modBus.addListener(Client::renderers);
            modBus.addListener(M3hParticles::providers);
        });
    }

    // ---- the original's server work queue (MhheavenandhellMod.queueServerWork) ----------------------------------------------------------

    private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> WORK = new ConcurrentLinkedQueue<>();

    /** The procedures' delays (mostly a hit timed to its animation's frame) run at {@link M3hCombat#TEMPO}, as the animations do. */
    public static void queueServerWork(int tick, Runnable action) {
        if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) WORK.add(new AbstractMap.SimpleEntry<>(action, M3hCombat.beat(tick)));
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

    // ---- /groid m3h summon <mob> | cleanup ------------------------------------------------------------------------------------------------

    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("m3h");
        var summon = Commands.literal("summon");
        SUMMONABLE.forEach((name, type) -> summon.then(Commands.literal(name).executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            Entity mob = type.get().spawn(src.getLevel(), BlockPos.containing(src.getPosition()), MobSpawnType.COMMAND);
            if (mob == null) {
                src.sendFailure(Component.literal("Could not spawn the " + name + "."));
                return 0;
            }
            if (mob instanceof net.minecraft.world.entity.Mob m) m.setPersistenceRequired();   // Bulldrome and Popo are not persistent of themselves
            src.sendSuccess(() -> Component.literal("The " + name + " arrives."), true);
            return 1;
        })));
        d.then(summon);
        d.then(Commands.literal("cleanup").executes(ctx -> {
            List<Entity> found = new ArrayList<>();
            for (Entity e : ctx.getSource().getLevel().getAllEntities())
                if (e.getType().builtInRegistryHolder().key().location().getPath().startsWith("m3h_")) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " M3H entities from this dimension."), true);
            return n;
        }));
        root.then(d);
    }

    // ---- renderers (the original's MhheavenandhellModEntityRenderers, cut down) -----------------------------------------------------------

    private static final class Client {
        @SuppressWarnings({"unchecked", "rawtypes"})
        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(M3hEntities.ARZUROS.get(), ArzurosRenderer::new);
            e.registerEntityRenderer(M3hEntities.BARIOTH.get(), BariothRenderer::new);
            e.registerEntityRenderer(M3hEntities.BASARIOS.get(), BasariosRenderer::new);
            e.registerEntityRenderer(M3hEntities.BULLDROME.get(), BulldromeRenderer::new);
            e.registerEntityRenderer(M3hEntities.BULLFANGO.get(), BullfangoRenderer::new);
            e.registerEntityRenderer(M3hEntities.NARGACUGA.get(), NargacugaRenderer::new);
            e.registerEntityRenderer(M3hEntities.PLESIOTH.get(), PlesiothRenderer::new);
            e.registerEntityRenderer(M3hEntities.POPO.get(), PopoRenderer::new);
            e.registerEntityRenderer(M3hEntities.RHENOKAIKA.get(), RhenokaikaRenderer::new);
            e.registerEntityRenderer(M3hEntities.TETSUCABRA.get(), TetsucabraRenderer::new);
            e.registerEntityRenderer(M3hEntities.URAGAAN.get(), UragaanRenderer::new);
            e.registerEntityRenderer(M3hEntities.ZAMTRIOS.get(), ZamtriosRenderer::new);
            e.registerEntityRenderer(M3hEntities.TORNADO.get(), TornadoRenderer::new);
            e.registerEntityRenderer(M3hEntities.ARZU_WA_HITBOX.get(), ArzuWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.BARI_WA_HITBOX.get(), BariWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.BASAR_WA_HITBOX.get(), BasarWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.NARGA_WA_HITBOX.get(), NargaWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.PLES_WA_HITBOX.get(), PlesWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.RHENO_WA_HITBOX.get(), RhenoWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.TETSU_WA_HITBOX.get(), TetsuWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.URAG_WA_HITBOX.get(), UragWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.ZAM_WA_HITBOX.get(), ZamWAHitboxRenderer::new);
            e.registerEntityRenderer((EntityType) M3hEntities.NARGACUGA_BULLET.get(), ThrownItemRenderer::new);
            e.registerEntityRenderer((EntityType) M3hEntities.STRONG_FIREBALL.get(), ThrownItemRenderer::new);
            e.registerEntityRenderer((EntityType) M3hEntities.WIND_BALL.get(), ThrownItemRenderer::new);
        }
    }
}
