package com.groid.cinematics.wisp;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;

/** {@code /groid wisp} (operators): give a Wisp, reset what it remembers of a player, set how it feels about one and the name it knows them by. Players' own settings are on {@code /wisp}. */
public final class WispOpCommands {
    private WispOpCommands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        var wisp = Commands.literal("wisp");
        wisp.then(Commands.literal("give").executes(c -> Wisps.testGive(c.getSource().getPlayerOrException()) ? 1 : 0));
        wisp.then(Commands.literal("reset").executes(c -> {                    // a fresh start: its feelings, memories and moods about this player forgotten
            var d = c.getSource().getPlayerOrException().getPersistentData();
            for (String k : new java.util.ArrayList<>(d.getAllKeys())) if (k.startsWith("GroidWisp") && !k.equals("GroidWispColor") && !k.equals("GroidWispSpots")) d.remove(k);
            return 1;
        }));
        var feel = Commands.argument("player", EntityArgument.player());     // a player's Wisp emotion (its regard tier)
        for (var t : WispFeelings.Tier.values())
            feel.then(Commands.literal(t.name().toLowerCase()).executes(c -> {
                var p = EntityArgument.getPlayer(c, "player");
                WispFeelings.setTier(p, t, p.level().getGameTime());
                c.getSource().sendSuccess(() -> Component.literal(p.getName().getString() + "'s Wisp now feels: " + t.name().toLowerCase()), true);
                return 1;
            }));
        wisp.then(Commands.literal("feel").then(feel));
        wisp.then(Commands.literal("name").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("name", StringArgumentType.word()).executes(c -> {     // the real name the Wisp knows a player by
            var p = EntityArgument.getPlayer(c, "player");
            String n = StringArgumentType.getString(c, "name");
            WispRecall.setName(p, n);
            c.getSource().sendSuccess(() -> Component.literal("The Wisp knows " + p.getName().getString() + " as " + n), true);
            return 1;
        }))));
        return wisp;
    }
}
