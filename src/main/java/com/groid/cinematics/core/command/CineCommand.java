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
 *   <li>{@code boss <name> ...}: each boss mod's compat adds its own branch ({@code /groid boss ignis intro}).</li>
 *   <li>{@code wisp ...}: the Wisp's tests ({@link WispTestCommands}). Players' own Wisp settings stay on {@code /wisp}.</li>
 *   <li>{@code helvar ...}: Helvar's voice, host, riders, envoys and ledger ({@link HelvarTestCommands#helvar}).</li>
 *   <li>{@code world ...}: the world events: Regard, the Eye, the Fetching, dawn, the King ({@link HelvarTestCommands#world}).</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID)
public final class CineCommand {
    private static final List<Consumer<LiteralArgumentBuilder<CommandSourceStack>>> BOSSES = new ArrayList<>();

    private CineCommand() {}

    /** A boss mod's compat adds its branch under {@code /groid boss}. */
    public static void branch(Consumer<LiteralArgumentBuilder<CommandSourceStack>> b) {
        BOSSES.add(b);
    }

    @SubscribeEvent
    public static void onRegister(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("groid").requires(s -> s.hasPermission(2)).executes(ctx -> {
            ctx.getSource().sendSuccess(() -> Component.literal("/groid scene stop|list, boss <name>, wisp, helvar, world (tab completes the rest)"), false);
            return 1;
        });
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
        var boss = Commands.literal("boss");
        for (var b : BOSSES) b.accept(boss);
        root.then(boss);
        root.then(WispTestCommands.build());
        root.then(HelvarTestCommands.helvar());
        root.then(HelvarTestCommands.world());
        event.getDispatcher().register(root);
    }
}
