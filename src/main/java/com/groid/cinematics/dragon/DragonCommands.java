package com.groid.cinematics.dragon;

import com.groid.cinematics.compat.betterendisland.EndIslandCompat;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** {@code /groid dragon}: state, wake, sleep, move, clip, phase, health (operators; for testing the fight). */
final class DragonCommands {
    private DragonCommands() {}

    static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("dragon");
        d.then(Commands.literal("state").executes(ctx -> run(ctx, b -> say(ctx, "dragon " + b.stage + " phase " + b.phase + " middle " + b.middleDone + " move " + (b.move == null ? "-" : b.move.name)
                + " grounded " + b.grounded + " health " + Math.round(b.dragon.getHealth()) + "/" + Math.round(b.dragon.getMaxHealth()) + " crystals " + b.crystals.alive()))));
        d.then(Commands.literal("summon").executes(ctx -> {
            var level = ctx.getSource().getServer().getLevel(net.minecraft.world.level.Level.END);
            boolean ok = level != null && EndIslandCompat.loaded() && EndIslandCompat.summon(level);
            ctx.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal(ok ? "the ritual begins" : "Better End Island is not loaded"), false);
            return ok ? 1 : 0;
        }));
        d.then(Commands.literal("wake").executes(ctx -> run(ctx, b -> b.wake(ctx.getSource().getPlayer()))));
        d.then(Commands.literal("begin").executes(ctx -> run(ctx, b -> {
            b.stage = DragonBrain.Stage.WAKING;
            b.begin();
        })));
        d.then(Commands.literal("sleep").executes(ctx -> run(ctx, b -> {
            b.stage = DragonBrain.Stage.ASLEEP;
            b.move = null;
            b.dragon.getPersistentData().putBoolean(DragonBrain.AWAKE, false);
            b.dragon.setHealth(b.dragon.getMaxHealth());
            b.phase = DragonBrain.GROUND;
            b.middleDone = false;
            b.dragon.getPersistentData().putInt(DragonBrain.PHASE_TAG, 1);
            b.dragon.getPersistentData().putBoolean(DragonBrain.MIDDLE_TAG, false);
            b.grounded = true;
            b.eyes = false;
            b.dragon.setPos(b.home.x, b.home.y, b.home.z);
            b.anim("ground_idle", 0.35F);
        })));
        d.then(Commands.literal("move").then(Commands.argument("name", StringArgumentType.word())
                .suggests((c, s) -> SharedSuggestionProvider.suggest(DragonMoves.NAMES, s))
                .executes(ctx -> run(ctx, b -> {
                    Player p = ctx.getSource().getPlayer() != null ? ctx.getSource().getPlayer() : b.target();
                    var m = p == null ? null : DragonMoves.named(b, StringArgumentType.getString(ctx, "name"), p);
                    if (m == null) say(ctx, "no such move");
                    else b.start(m);
                }))));
        d.then(Commands.literal("clip").then(Commands.argument("name", StringArgumentType.word())
                .executes(ctx -> run(ctx, b -> b.anim(StringArgumentType.getString(ctx, "name"), 1)))
                .then(Commands.argument("speed", FloatArgumentType.floatArg(0.05F, 5F))
                        .executes(ctx -> run(ctx, b -> b.anim(StringArgumentType.getString(ctx, "name"), FloatArgumentType.getFloat(ctx, "speed")))))));
        d.then(Commands.literal("ground").executes(ctx -> run(ctx, b -> {
            b.grounded = !b.grounded;
            b.anim("-", 1);
        })));
        d.then(Commands.literal("phase").then(Commands.argument("n", IntegerArgumentType.integer(1, 3)).executes(ctx -> run(ctx, b -> {
            b.stage = DragonBrain.Stage.FIGHT;
            b.eyes = true;
            b.move = null;
            b.setPhase(IntegerArgumentType.getInteger(ctx, "n"));
            b.grounded = b.phase != DragonBrain.AIR;
        }))));
        d.then(Commands.literal("health").then(Commands.argument("share", FloatArgumentType.floatArg(0.001F, 1F)).executes(ctx -> run(ctx, b ->
                b.dragon.setHealth(b.dragon.getMaxHealth() * FloatArgumentType.getFloat(ctx, "share"))))));
        root.then(d);
    }

    private interface Act {
        void on(DragonBrain b);
    }

    private static int run(CommandContext<CommandSourceStack> ctx, Act a) {
        DragonBrain b = find(ctx.getSource().getLevel());
        if (b == null) {
            ctx.getSource().sendFailure(Component.literal("[dragon] no dragon of ours in this dimension"));
            return 0;
        }
        a.on(b);
        return 1;
    }

    @Nullable
    private static DragonBrain find(ServerLevel level) {
        List<DragonBrain> all = DragonBrain.in(level);
        return all.isEmpty() ? null : all.get(0);
    }

    private static void say(CommandContext<CommandSourceStack> ctx, String s) {
        ctx.getSource().sendSuccess(() -> Component.literal("[dragon] " + s), false);
    }
}
