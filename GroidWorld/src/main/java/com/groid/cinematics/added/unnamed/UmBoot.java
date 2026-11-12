package com.groid.cinematics.added.unnamed;

import com.groid.cinematics.added.unnamed.client.renderer.*;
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
 * GROID: switches on the Unnamed Monster monsters (by BitZero, CC BY-NC 3.0, docs/THIRD_PARTY.md), ported 1:1 by tools/port_unnamed.py: the original
 * entities, AI procedures, projectiles, effects and particles, under {@code groidcinematics:um_*}. Nothing spawns them but {@code /groid um summon}. This holds
 * what the original's main class did for them: its registers and its server work queue ({@link #queueServerWork}).
 */
public final class UmBoot {
    private UmBoot() {}

    /** What {@code /groid um summon} can name. */
    private static final Map<String, RegistryObject<? extends EntityType<?>>> SUMMONABLE = new LinkedHashMap<>();

    public static void init(IEventBus modBus) {
        UmEntities.REGISTRY.register(modBus);
        UmMobEffects.REGISTRY.register(modBus);
        UmSounds.REGISTRY.register(modBus);
        UmParticles.REGISTRY.register(modBus);
        modBus.addListener(UmEntities::attributes);
        MinecraftForge.EVENT_BUS.addListener(UmBoot::tick);
        MinecraftForge.EVENT_BUS.addListener(UmAnimationSync::tick);
        MinecraftForge.EVENT_BUS.addListener(UmCombat::tick);
        MinecraftForge.EVENT_BUS.addListener(UmCombat::hurt);
        MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.added.beast.BeastBody::separate);   // M3H and Unnamed beasts alike
        MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.added.beast.BeastParts::tick);
        com.groid.cinematics.added.beast.BeastKits.init();   // the beasts' own extra moves
        com.groid.cinematics.added.beast.fx.Cfx.init(modBus);   // their hit effects (Cursed Fate's sprites, tinted)
        MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.added.beast.BeastKit::tick);
        MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.added.beast.BeastKit::levelTick);
        MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.added.beast.BeastFeel::tick);
        MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.added.beast.BeastGait::tick);   // client: walk/run clip and its rate (M3H too)
        MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.added.beast.BeastContact::tick);   // its zones strike what they swing through
        SUMMONABLE.put("anjanath", UmEntities.ANJANATH);
        SUMMONABLE.put("barroth", UmEntities.BARROTH);
        SUMMONABLE.put("jade_barroth", UmEntities.JADE_BARROTH);
        SUMMONABLE.put("great_girros", UmEntities.GREAT_GIRROS);
        SUMMONABLE.put("great_jagras", UmEntities.GREAT_JAGRAS);
        SUMMONABLE.put("jyuratodus", UmEntities.JYURATODUS);
        SUMMONABLE.put("rathalos", UmEntities.RATHALOS);
        SUMMONABLE.put("zinogre", UmEntities.ZINOGRE);
        SUMMONABLE.put("stygian_zinogre", UmEntities.STYGIAN_ZINOGRE);
        CineCommand.branch(UmBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            modBus.addListener(Client::renderers);
            modBus.addListener(UmParticles::providers);
            modBus.addListener(com.groid.cinematics.added.beast.fx.Cfx::providers);
            MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.added.beast.BeastSolidClient::tick);   // the trunk is solid (M3H too)
        });
    }

    // ---- the original's server work queue (UnnamedMonsterMod.queueServerWork) --------------------------------------------------------------

    private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> WORK = new ConcurrentLinkedQueue<>();

    /** The procedures' delays (mostly a hit timed to its animation's frame) run at {@link UmCombat#TEMPO}, as the animations do. */
    public static void queueServerWork(int tick, Runnable action) {
        if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) WORK.add(new AbstractMap.SimpleEntry<>(action, UmCombat.beat(tick)));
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

    // ---- /groid um summon <mob> | cleanup -------------------------------------------------------------------------------------------------

    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("um");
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
                if (e.getType().builtInRegistryHolder().key().location().getPath().startsWith("um_")) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " Unnamed Monster entities from this dimension."), true);
            return n;
        }));
        root.then(d);
    }

    // ---- renderers (the original's UnnamedMonsterModEntityRenderers, cut down) ---------------------------------------------------------------

    private static final class Client {
        @SuppressWarnings({"unchecked", "rawtypes"})
        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(UmEntities.ANJANATH.get(), AnjanathRenderer::new);
            e.registerEntityRenderer(UmEntities.BARROTH.get(), BarrothRenderer::new);
            e.registerEntityRenderer(UmEntities.JADE_BARROTH.get(), JadeBarrothRenderer::new);
            e.registerEntityRenderer(UmEntities.GREAT_GIRROS.get(), GreatGirrosRenderer::new);
            e.registerEntityRenderer(UmEntities.GIRROS.get(), GirrosRenderer::new);
            e.registerEntityRenderer(UmEntities.GREAT_JAGRAS.get(), GreatJagrasRenderer::new);
            e.registerEntityRenderer(UmEntities.JYURATODUS.get(), JyuratodusRenderer::new);
            e.registerEntityRenderer(UmEntities.RATHALOS.get(), RathalosRenderer::new);
            e.registerEntityRenderer(UmEntities.ZINOGRE.get(), ZinogreRenderer::new);
            e.registerEntityRenderer(UmEntities.STYGIAN_ZINOGRE.get(), StygianZinogreRenderer::new);
            e.registerEntityRenderer((EntityType) UmEntities.GREAT_GIRROS_SPIT.get(), ThrownItemRenderer::new);
            e.registerEntityRenderer((EntityType) UmEntities.JADE_BARROTH_SNOWBALL.get(), ThrownItemRenderer::new);
        }
    }
}
