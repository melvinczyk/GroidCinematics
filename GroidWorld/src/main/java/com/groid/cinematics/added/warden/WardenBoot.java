package com.groid.cinematics.added.warden;

import com.groid.cinematics.added.warden.client.AbyssalBossBar;
import com.groid.cinematics.added.warden.client.ClientFightEffects;
import com.groid.cinematics.added.warden.client.ClientSetup;
import com.groid.cinematics.added.warden.entity.AbyssalWarden;
import com.groid.cinematics.added.warden.entity.SculkSpawn;
import com.groid.cinematics.added.warden.entity.ShriekerTotem;
import com.groid.cinematics.added.warden.network.WRNetwork;
import com.groid.cinematics.added.warden.registry.WREffects;
import com.groid.cinematics.added.warden.registry.WREntities;
import com.groid.cinematics.added.warden.registry.WRParticles;
import com.groid.cinematics.added.warden.registry.WRSounds;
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
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * GROID: switches on the Abyssal Warden (Warden Reborn 2.0.1 by jastkub, MIT, docs/notices/NOTICE-wardenreborn.txt), ported by tools/port_warden.py with
 * his own AI under {@code groidcinematics:wr_*}: the slam, sonic boom, spikes, burrow, soul beam, echo, seize, leap, grasp, soul harvest, shrieker
 * totems and Sculk Spawn. Nothing spawns him but the Memory Hall and {@code /groid wr summon}.
 */
public final class WardenBoot {
    private WardenBoot() {}

    public static void init(IEventBus modBus) {
        WREntities.ENTITY_TYPES.register(modBus);
        WRSounds.SOUND_EVENTS.register(modBus);
        WRParticles.PARTICLE_TYPES.register(modBus);
        WREffects.EFFECTS.register(modBus);
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(WRNetwork::register));
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(WREntities.ABYSSAL_WARDEN.get(), AbyssalWarden.createAttributes().build());
            e.put(WREntities.SCULK_SPAWN.get(), SculkSpawn.createAttributes().build());
            e.put(WREntities.SHRIEKER_TOTEM.get(), ShriekerTotem.createAttributes().build());
        });
        CineCommand.branch(WardenBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("wr");
        d.then(Commands.literal("summon").executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            Entity mob = WREntities.ABYSSAL_WARDEN.get().spawn(src.getLevel(), BlockPos.containing(src.getPosition()), MobSpawnType.COMMAND);
            if (mob == null) {
                src.sendFailure(Component.literal("Could not spawn the Abyssal Warden."));
                return 0;
            }
            src.sendSuccess(() -> Component.literal("The Abyssal Warden rises."), true);
            return 1;
        }));
        d.then(Commands.literal("cleanup").executes(ctx -> {
            List<Entity> found = new ArrayList<>();
            for (Entity e : ctx.getSource().getLevel().getAllEntities())
                if (e.getType().builtInRegistryHolder().key().location().getPath().startsWith("wr_")) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + "."), true);
            return n;
        }));
        root.then(d);
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.register(ClientSetup.class);
            MinecraftForge.EVENT_BUS.register(ClientFightEffects.class);
            MinecraftForge.EVENT_BUS.register(AbyssalBossBar.class);
        }
    }
}
