package com.groid.cinematics.added.mechmonstrosity;

import com.groid.cinematics.added.mechmonstrosity.client.model.ModelSDHDF;
import com.groid.cinematics.added.mechmonstrosity.entity.MBA03Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MBA05Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MBA14Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosity02Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.entity.RocketEntity;
import com.groid.cinematics.added.mechmonstrosity.init.EntityAnimationFactory;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModAttributes;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntities;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModEntityRenderers;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModParticleTypes;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModParticles;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModSounds;
import com.groid.cinematics.added.mechmonstrosity.procedures.EntityHIT02Procedure;
import com.groid.cinematics.added.mechmonstrosity.procedures.EntityHIT03Procedure;
import com.groid.cinematics.added.mechmonstrosity.procedures.EntityHITProcedure;
import com.groid.cinematics.added.mechmonstrosity.procedures.EntityTickProcedure;
import com.groid.cinematics.core.command.CineCommand;
import com.groid.cinematics.added.mechmonstrosity.procedures.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

import java.util.ArrayList;
import java.util.List;

/**
 * GROID: switches on the ported Mech Monstrosity ("MechMonstrosity" 1.19.2 Beta 0.2.1 by bbsdbz / Judica, made with MCreator, ported to 1.20.1 and GeckoLib 4
 * with the author's permission; docs/notices/NOTICE-mechmonstrosity.txt). Registered from {@code HandMobs.init}, which runs only with GeckoLib installed. Not ported: its
 * creative tab, spawn eggs and the MBA-03 hand weapon (the boss still fires the MBA-03 projectile). Summon it with {@code /groid mechmonstrosity summon}.
 */
public final class MechMonstrosityBoot {
    private MechMonstrosityBoot() {}

    public static void init(IEventBus modBus) {
        MechmonstrosityModSounds.REGISTRY.register(modBus);
        MechmonstrosityModEntities.REGISTRY.register(modBus);
        MechmonstrosityModParticleTypes.REGISTRY.register(modBus);
        MechmonstrosityModAttributes.ATTRIBUTES.register(modBus);
        modBus.register(MechmonstrosityModEntities.class);          // common setup and attributes
        modBus.register(MechmonstrosityModAttributes.class);        // the attack-data attributes on the boss
        MinecraftForge.EVENT_BUS.register(EntityAnimationFactory.class);
        MinecraftForge.EVENT_BUS.register(MechmonstrosityMod.class);  // the delayed-work queue
        MinecraftForge.EVENT_BUS.register(EntityTickProcedure.class);   // the world-wide hooks MCreator made of its procedures (all keyed to the boss's marks)
        MinecraftForge.EVENT_BUS.register(EntityHITProcedure.class);
        MinecraftForge.EVENT_BUS.register(EntityHIT02Procedure.class);
        MinecraftForge.EVENT_BUS.register(EntityHIT03Procedure.class);
        CineCommand.branch(MechMonstrosityBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    /** {@code /groid mechmonstrosity summon|cleanup} (operators; for testing the fight). */
    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("mechmonstrosity");
        d.then(Commands.literal("summon").executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            ServerLevel level = src.getLevel();
            Entity boss = MechmonstrosityModEntities.MECH_MONSTROSITY.get().spawn(level, BlockPos.containing(src.getPosition()), MobSpawnType.COMMAND);
            if (boss == null) {
                src.sendFailure(Component.literal("Could not spawn the Mech Monstrosity."));
                return 0;
            }
            src.sendSuccess(() -> Component.literal("The Mech Monstrosity rises."), true);
            return 1;
        }));
        d.then(Commands.literal("cleanup").executes(ctx -> {
            ServerLevel level = ctx.getSource().getLevel();
            List<Entity> found = new ArrayList<>();
            for (Entity e : level.getAllEntities())
                if (e instanceof MechMonstrosityEntity || e instanceof MechMonstrosity02Entity || e instanceof MBA03Entity || e instanceof MBA05Entity
                        || e instanceof MBA14Entity || e instanceof RocketEntity) found.add(e);
            for (Entity e : found) e.discard();
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " Mech Monstrosity entit" + (n == 1 ? "y" : "ies") + " from this dimension."), true);
            return n;
        }));
        d.then(Commands.literal("attack").then(Commands.argument("name", StringArgumentType.word())
                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(new com.groid.cinematics.added.mechmonstrosity.combat.MechDirector().names(), b))
                .executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    String name = StringArgumentType.getString(ctx, "name");
                    ServerLevel level = src.getLevel();
                    MechMonstrosityEntity boss = null;
                    for (Entity e : level.getAllEntities()) if (e instanceof MechMonstrosityEntity m && m.isAlive()) { boss = m; break; }
                    if (boss == null) {
                        src.sendFailure(Component.literal("No Mech Monstrosity here."));
                        return 0;
                    }
                    LivingEntity target = null;                    // a dev target: a mob tagged "mechtarget" (so a camera can stand off to the side), else the nearest player
                    for (Entity e : level.getAllEntities()) if (e instanceof LivingEntity l && l.isAlive() && e.getTags().contains("mechtarget")) { target = l; break; }
                    if (target == null) target = level.getNearestPlayer(boss, 100);
                    if (target != null) boss.setTarget(target);
                    if (!boss.director.start(boss, name)) {
                        src.sendFailure(Component.literal("Unknown attack " + name));
                        return 0;
                    }
                    src.sendSuccess(() -> Component.literal("Mech Monstrosity: " + name), true);
                    return 1;
                })));
        root.then(d);
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.register(MechmonstrosityModEntityRenderers.class);
            modBus.register(MechmonstrosityModParticles.class);
            modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> e.registerLayerDefinition(ModelSDHDF.LAYER_LOCATION, ModelSDHDF::createBodyLayer));
        }
    }
}
