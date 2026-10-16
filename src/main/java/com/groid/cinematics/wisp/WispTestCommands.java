package com.groid.cinematics.wisp;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.network.chat.Component;

/** {@code /groid wisp} (operators): try the Wisp's behaviours and set its feelings by hand. Players' own settings are on {@code /wisp}. */
public final class WispTestCommands {
    private WispTestCommands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        var wisp = Commands.literal("wisp");
        var call = Commands.literal("call").executes(c -> Wisps.call(c.getSource().getPlayerOrException()) ? 1 : 0);
        for (var k : Wisps.Kind.values())       // the wisp comes with this warning (cooldowns apply: wait 45 s to repeat one)
            call.then(Commands.literal(k.name().toLowerCase()).executes(c -> {
                Wisps.warn(c.getSource().getPlayerOrException(), k, "north-east");
                return 1;
            }));
        wisp.then(call);
        wisp.then(Commands.literal("banter").executes(c -> WispBanter.test(c.getSource().getPlayerOrException()) ? 1 : 0));
        wisp.then(Commands.literal("own").then(Commands.argument("pos", BlockPosArgument.blockPos())
                .executes(c -> Wisps.testOwn(c.getSource().getPlayerOrException(), BlockPosArgument.getLoadedBlockPos(c, "pos")) ? 1 : 0)));
        wisp.then(Commands.literal("give").executes(c -> Wisps.testGive(c.getSource().getPlayerOrException()) ? 1 : 0));
        wisp.then(Commands.literal("grave").executes(c -> {
            Wisps.testGrave(c.getSource().getPlayerOrException());
            return 1;
        }));
        wisp.then(Commands.literal("read").executes(c -> Wisps.readout(c.getSource().getPlayerOrException()) ? 1 : 0));
        wisp.then(Commands.literal("reset").executes(c -> {                    // a fresh start: its feelings, memories and moods about this player forgotten
            var d = c.getSource().getPlayerOrException().getPersistentData();
            for (String k : new java.util.ArrayList<>(d.getAllKeys())) if (k.startsWith("GroidWisp") && !k.equals("GroidWispColor") && !k.equals("GroidWispSpots")) d.remove(k);
            return 1;
        }));
        wisp.then(Commands.literal("regard").then(Commands.argument("value", DoubleArgumentType.doubleArg(-100, 100)).executes(c -> {     // how the Wisp feels about you
            var p = c.getSource().getPlayerOrException();
            long now = p.level().getGameTime();
            WispFeelings.add(p, DoubleArgumentType.getDouble(c, "value") - WispFeelings.regard(p, now), now);
            return 1;
        })));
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
