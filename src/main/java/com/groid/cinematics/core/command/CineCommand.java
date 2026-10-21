package com.groid.cinematics.core.command;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import com.groid.cinematics.helvar.HelvarTestCommands;
import com.groid.cinematics.wisp.WispTestCommands;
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
 * {@code /groid} (operators): every test and control command of the mod, under one root.
 * <ul>
 *   <li>{@code scene stop|list}: the scenes running.</li>
 *   <li>{@code boss <name> ...}: each boss mod's compat adds its own branch ({@code /groid ignis intro}).</li>
 *   <li>{@code wisp ...}: the Wisp's tests ({@link WispTestCommands}). Players' own Wisp settings stay on {@code /wisp}.</li>
 *   <li>{@code helvar ...}: Helvar's voice, host, riders, envoys and ledger ({@link HelvarTestCommands#helvar}).</li>
 *   <li>{@code world ...}: the world events: Regard, the Eye, the Fetching, dawn, the King ({@link HelvarTestCommands#world}).</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID)
public final class CineCommand {
    private static final List<Consumer<LiteralArgumentBuilder<CommandSourceStack>>> BOSSES = new ArrayList<>();

    static {
        BOSSES.add(BossReset::command);
    }

    private CineCommand() {}

    /** A boss mod's compat adds its branch directly under {@code /groid}. */
    public static void branch(Consumer<LiteralArgumentBuilder<CommandSourceStack>> b) {
        BOSSES.add(b);
    }

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("groid").requires(s -> s.hasPermission(2)).executes(ctx -> {
            ctx.getSource().sendSuccess(() -> Component.literal("/groid <boss>, age, altar, eye, fetching, regard, dawn, king, wisp, helvar, scene (tab completes the rest)"), false);
            return 1;
        });
        // the settings screen: /groid, /groid config
        root.executes(ctx -> {
            if (ctx.getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer p) {
                com.groid.cinematics.core.config.ConfigSync.open(p);
                return 1;
            }
            ctx.getSource().sendSuccess(() -> Component.literal("/groid opens the settings screen for a player; /groid <boss>, age, altar, eye, fetching, regard, dawn, king, wisp, helvar, scene, moves, reset..."), false);
            return 1;
        });
        root.then(Commands.literal("config").executes(ctx -> {
            if (!(ctx.getSource().getEntity() instanceof net.minecraft.server.level.ServerPlayer p)) {
                ctx.getSource().sendFailure(Component.literal("The settings screen is for a player"));
                return 0;
            }
            com.groid.cinematics.core.config.ConfigSync.open(p);
            return 1;
        }));
        var scene = Commands.literal("scene");
        scene.then(Commands.literal("stop").executes(ctx -> {
            int n = 0;
            for (ActiveScene s : new ArrayList<>(SceneManager.active())) {
                s.stop();
                n++;
            }
            int count = n;
            ctx.getSource().sendSuccess(() -> Component.literal("Stopped " + count + " scene(s)."), true);
            return n;
        }));
        scene.then(Commands.literal("list").executes(ctx -> {
            for (ActiveScene s : SceneManager.active()) {
                ctx.getSource().sendSuccess(() -> Component.literal(s.key + " #" + s.id + " at tick " + s.tick() + "/" + s.duration()), false);
            }
            return SceneManager.active().size();
        }));
        root.then(scene);
        for (var b : BOSSES) b.accept(root);                                  // /groid <boss> ...
        root.then(WispTestCommands.build());
        root.then(HelvarTestCommands.helvar());
        for (var child : HelvarTestCommands.world().getArguments()) root.then(child);      // regard, eye, fetching, dawn, king
        root.then(com.groid.cinematics.openhand.OpenHandCommands.age());
        root.then(com.groid.cinematics.openhand.OpenHandCommands.altar());
        root.then(com.groid.cinematics.openhand.OpenHandCommands.paimon());
        root.then(com.groid.cinematics.openhand.OpenHandCommands.caravan());
        root.then(com.groid.cinematics.openhand.OpenHandCommands.pilgrim());
        event.getDispatcher().register(root);
    }
}
