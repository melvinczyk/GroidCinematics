package com.groid.cinematics.client;

import com.groid.cinematics.lore.helvar.wisp.WispSpot;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.function.Supplier;

/** {@code /wispspot}: where your Wisp hovers, changed in game and saved to the client config. */
public final class WispSpotCommand {
    private WispSpotCommand() {}

    public static void register(RegisterClientCommandsEvent e) {
        var root = Commands.literal("wispspot").executes(c -> show(c.getSource()));
        root.then(Commands.literal("left").executes(c -> set(c.getSource(), WispSpot.SIDE_V, Math.abs(WispSpot.side()) < 0.1 ? WispSpot.SIDE : Math.abs(WispSpot.side()))));
        root.then(Commands.literal("right").executes(c -> set(c.getSource(), WispSpot.SIDE_V, -(Math.abs(WispSpot.side()) < 0.1 ? WispSpot.SIDE : Math.abs(WispSpot.side())))));
        root.then(Commands.literal("side").then(Commands.argument("blocks", DoubleArgumentType.doubleArg(-6, 6)).executes(c -> set(c.getSource(), WispSpot.SIDE_V, DoubleArgumentType.getDouble(c, "blocks")))));
        root.then(Commands.literal("ahead").then(Commands.argument("blocks", DoubleArgumentType.doubleArg(-4, 8)).executes(c -> set(c.getSource(), WispSpot.AHEAD_V, DoubleArgumentType.getDouble(c, "blocks")))));
        root.then(Commands.literal("height").then(Commands.argument("blocks", DoubleArgumentType.doubleArg(-3, 3)).executes(c -> set(c.getSource(), WispSpot.HEIGHT_V, DoubleArgumentType.getDouble(c, "blocks")))));
        root.then(Commands.literal("reset").executes(c -> {
            WispSpot.SIDE_V.set(WispSpot.SIDE);
            WispSpot.AHEAD_V.set(WispSpot.AHEAD);
            WispSpot.HEIGHT_V.set(WispSpot.HEIGHT);
            WispSpot.SPEC.save();
            return show(c.getSource());
        }));
        e.getDispatcher().register(root);
    }

    private static int set(CommandSourceStack src, ForgeConfigSpec.DoubleValue v, double to) {
        v.set(to);
        WispSpot.SPEC.save();
        return show(src);
    }

    private static int show(CommandSourceStack src) {
        double side = WispSpot.side();
        Supplier<Component> msg = () -> Component.literal(String.format("Your Wisp hovers %.1f to your %s, %.1f ahead, %.1f %s your eyes. /wispspot left|right|side|ahead|height <blocks>|reset",
                Math.abs(side), side >= 0 ? "left" : "right", WispSpot.ahead(), Math.abs(WispSpot.height()), WispSpot.height() >= 0 ? "above" : "below"));
        src.sendSuccess(msg, false);
        return 1;
    }
}
