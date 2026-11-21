package com.groid.cine.command;

import com.groid.cine.net.CineNet;
import com.groid.cine.scene.ActiveScene;
import com.groid.cine.scene.SceneManager;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The operator's scene controls, as a {@code scene} node a mod mounts under its own command (Groid World: {@code /groid scene ...}):
 * <pre>
 * scene list                      every running scene, its tick, who watches
 * scene stop [id]                 end one (or all): their end hooks run, ferried viewers go home
 * scene pause|resume [id]         hold the clock (on every viewer's screen too) or let it go
 * scene step [ticks] [id]         a held scene runs on a few ticks, then holds again
 * scene seek &lt;tick&gt; [id]          jump ahead (the server's cues between run at once; never back)
 * scene view &lt;id&gt; [players]       watch a running scene from anywhere (ferried to it, and home after)
 * scene debug overlay|director|off   the scene overlay, or walk the set while the camera is drawn (see CineDebug)
 * </pre>
 * {@code id} may be left out when one scene is running.
 */
public final class SceneCommands {
    private SceneCommands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> scene() {
        var scene = Commands.literal("scene");
        scene.then(Commands.literal("list").executes(ctx -> {
            for (ActiveScene s : SceneManager.active()) {
                ctx.getSource().sendSuccess(() -> Component.literal(s.key + " #" + s.id + " at tick " + s.tick() + "/" + s.duration()
                        + (s.paused() ? " (held)" : "") + " in " + s.level.dimension().location()), false);
            }
            return SceneManager.active().size();
        }));
        scene.then(Commands.literal("stop")
                .executes(ctx -> {
                    int n = 0;
                    for (ActiveScene s : new ArrayList<>(SceneManager.active())) {
                        s.stop();
                        n++;
                    }
                    int count = n;
                    ctx.getSource().sendSuccess(() -> Component.literal("Stopped " + count + " scene(s)."), true);
                    return n;
                })
                .then(Commands.argument("id", IntegerArgumentType.integer(1)).executes(ctx -> {
                    ActiveScene s = pick(ctx);
                    if (s == null) return 0;
                    s.stop();
                    ctx.getSource().sendSuccess(() -> Component.literal("Stopped '" + s.key + "'."), true);
                    return 1;
                })));
        scene.then(Commands.literal("pause").executes(ctx -> pause(ctx, true)).then(Commands.argument("id", IntegerArgumentType.integer(1)).executes(ctx -> pause(ctx, true))));
        scene.then(Commands.literal("resume").executes(ctx -> pause(ctx, false)).then(Commands.argument("id", IntegerArgumentType.integer(1)).executes(ctx -> pause(ctx, false))));
        scene.then(Commands.literal("step")
                .executes(ctx -> step(ctx, 1))
                .then(Commands.argument("ticks", IntegerArgumentType.integer(1, 1200))
                        .executes(ctx -> step(ctx, IntegerArgumentType.getInteger(ctx, "ticks")))
                        .then(Commands.argument("id", IntegerArgumentType.integer(1)).executes(ctx -> step(ctx, IntegerArgumentType.getInteger(ctx, "ticks"))))));
        scene.then(Commands.literal("seek").then(Commands.argument("tick", IntegerArgumentType.integer(0))
                .executes(ctx -> seek(ctx))
                .then(Commands.argument("id", IntegerArgumentType.integer(1)).executes(ctx -> seek(ctx)))));
        scene.then(Commands.literal("view").then(Commands.argument("id", IntegerArgumentType.integer(1))
                .executes(ctx -> view(ctx, List.of(ctx.getSource().getPlayerOrException())))
                .then(Commands.argument("players", EntityArgument.players())
                        .executes(ctx -> view(ctx, new ArrayList<>(EntityArgument.getPlayers(ctx, "players")))))));
        scene.then(Commands.literal("debug")
                .executes(ctx -> debug(ctx, 1))
                .then(Commands.literal("overlay").executes(ctx -> debug(ctx, 1)))
                .then(Commands.literal("director").executes(ctx -> debug(ctx, 2)))
                .then(Commands.literal("off").executes(ctx -> debug(ctx, 0))));
        return scene;
    }

    /** The scene named by the {@code id} argument, or the only one running. */
    @Nullable
    private static ActiveScene pick(CommandContext<CommandSourceStack> ctx) {
        ActiveScene s;
        try {
            s = SceneManager.byId(IntegerArgumentType.getInteger(ctx, "id"));
        } catch (IllegalArgumentException none) {
            List<ActiveScene> all = SceneManager.active();
            s = all.size() == 1 ? all.get(0) : null;
            if (all.size() > 1) {
                ctx.getSource().sendFailure(Component.literal(all.size() + " scenes are running: name one by its id (scene list)."));
                return null;
            }
        }
        if (s == null) ctx.getSource().sendFailure(Component.literal("No such scene running."));
        return s;
    }

    private static int pause(CommandContext<CommandSourceStack> ctx, boolean on) {
        ActiveScene s = pick(ctx);
        if (s == null) return 0;
        SceneManager.pause(s, on);
        ctx.getSource().sendSuccess(() -> Component.literal((on ? "Held '" : "Running '") + s.key + "' at tick " + s.tick() + "."), true);
        return 1;
    }

    private static int step(CommandContext<CommandSourceStack> ctx, int ticks) {
        ActiveScene s = pick(ctx);
        if (s == null) return 0;
        SceneManager.step(s, ticks);
        ctx.getSource().sendSuccess(() -> Component.literal("'" + s.key + "' runs " + ticks + " tick(s) from " + s.tick() + "."), false);
        return 1;
    }

    private static int seek(CommandContext<CommandSourceStack> ctx) {
        ActiveScene s = pick(ctx);
        if (s == null) return 0;
        int to = IntegerArgumentType.getInteger(ctx, "tick");
        if (!SceneManager.seek(s, to)) {
            ctx.getSource().sendFailure(Component.literal("'" + s.key + "' is at tick " + s.tick() + ": a scene only seeks forward."));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.literal("'" + s.key + "' now at tick " + s.tick() + "."), true);
        return 1;
    }

    private static int view(CommandContext<CommandSourceStack> ctx, List<ServerPlayer> players) {
        ActiveScene s = pick(ctx);
        if (s == null) return 0;
        int n = 0;
        for (ServerPlayer p : players) if (SceneManager.join(p, s)) n++;
        int count = n;
        ctx.getSource().sendSuccess(() -> Component.literal(count + " player(s) now watching '" + s.key + "'."), true);
        return n;
    }

    private static int debug(CommandContext<CommandSourceStack> ctx, int mode) throws CommandSyntaxException {
        CineNet.send(ctx.getSource().getPlayerOrException(), new CineNet.Debug(mode));
        return 1;
    }
}
