package com.groid.cinematics.helvar;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.helvar.army.Fetching;
import com.groid.cinematics.helvar.eye.Dawn;
import com.groid.cinematics.helvar.eye.Eye;
import com.groid.cinematics.helvar.eye.KingStirs;
import com.groid.cinematics.helvar.eye.Regard;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * The world events an operator can switch by hand, each straight under {@code /groid}: {@code regard on|off|status}, {@code eye start|end|status},
 * {@code fetching start|end|status}, {@code dawn} (the dawn ledger, now), {@code king} (the King stirs). Their settings are in the settings screen.
 */
public final class WorldEventCommands {
    private WorldEventCommands() {}

    public static List<LiteralArgumentBuilder<CommandSourceStack>> build() {
        var regard = Commands.literal("regard");
        regard.then(Commands.literal("on").executes(c -> {
            Regard.set(c.getSource().getServer(), true);
            c.getSource().sendSuccess(() -> Component.literal("Helvar's Regard is ON."), true);
            return 1;
        }));
        regard.then(Commands.literal("off").executes(c -> {
            Regard.set(c.getSource().getServer(), false);
            c.getSource().sendSuccess(() -> Component.literal("Helvar's Regard is OFF."), true);
            return 1;
        }));
        regard.then(Commands.literal("status").executes(c -> {
            boolean on = Regard.on(c.getSource().getServer());
            c.getSource().sendSuccess(() -> Component.literal("Regard " + (on ? "ON" : "off") + (CineConfig.REGARD_REQUIRED.get() ? "" : " (not required: the post-Enforcer mechanics run anyway)") + "."), false);
            return 1;
        }));

        var eye = Commands.literal("eye");
        eye.then(Commands.literal("start").executes(c -> {
            boolean ok = Eye.start(c.getSource().getServer());
            if (!ok) c.getSource().sendFailure(Component.literal("The Eye is already open."));
            return ok ? 1 : 0;
        }));
        eye.then(Commands.literal("end").executes(c -> {
            Eye.end(c.getSource().getServer());
            return 1;
        }));
        eye.then(Commands.literal("status").executes(c -> {
            String msg = Eye.status(c.getSource().getServer());
            c.getSource().sendSuccess(() -> Component.literal(msg), false);
            return 1;
        }));

        var fetching = Commands.literal("fetching");
        fetching.then(Commands.literal("start").executes(c -> Fetching.start(c.getSource().getServer()) ? 1 : 0));
        fetching.then(Commands.literal("end").executes(c -> {
            Fetching.end(c.getSource().getServer(), false);
            return 1;
        }));
        fetching.then(Commands.literal("status").executes(c -> {
            var d = Fetching.data(c.getSource().getServer());
            c.getSource().sendSuccess(() -> Component.literal("Fetching " + (d.active ? "ACTIVE" : "quiet") + ", " + d.kills + " hounds slain, began at tick " + d.startedAt), false);
            return 1;
        }));

        var dawn = Commands.literal("dawn").executes(c -> {
            var d = Dawn.data(c.getSource().getServer());
            Dawn.show(c.getSource().getServer(), Math.max(d.kept, 13));
            return 1;
        });
        var king = Commands.literal("king").executes(c -> {
            if (!KingStirs.stir(c.getSource().getServer())) {
                c.getSource().sendFailure(Component.literal("No one is in the Nether to feel it."));
                return 0;
            }
            return 1;
        });
        return List.of(regard, eye, fetching, dawn, king);
    }
}
