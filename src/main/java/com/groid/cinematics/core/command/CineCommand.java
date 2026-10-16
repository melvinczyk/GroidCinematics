package com.groid.cinematics.core.command;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * {@code /groidcine} (operators): {@code stop} ends every scene running; each boss mod's compat adds its own branch to play
 * its scenes on demand ({@code /groidcine ignis intro|soulfire|berserk|death}).
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID)
public final class CineCommand {
    private static final List<Consumer<LiteralArgumentBuilder<CommandSourceStack>>> BRANCHES = new ArrayList<>();

    private CineCommand() {}

    public static void branch(Consumer<LiteralArgumentBuilder<CommandSourceStack>> b) {
        BRANCHES.add(b);
    }

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("groidcine").requires(s -> s.hasPermission(2));
        root.then(Commands.literal("stop").executes(ctx -> {
            int n = 0;
            for (ActiveScene s : new ArrayList<>(SceneManager.active())) {
                s.stop();
                n++;
            }
            int count = n;
            ctx.getSource().sendSuccess(() -> Component.literal("Stopped " + count + " scene(s)."), true);
            return n;
        }));
        root.then(Commands.literal("list").executes(ctx -> {
            for (ActiveScene s : SceneManager.active()) {
                ctx.getSource().sendSuccess(() -> Component.literal(s.key + " #" + s.id + " at tick " + s.tick() + "/" + s.duration()), false);
            }
            return SceneManager.active().size();
        }));
        for (var b : BRANCHES) b.accept(root);
        event.getDispatcher().register(root);
    }
}
