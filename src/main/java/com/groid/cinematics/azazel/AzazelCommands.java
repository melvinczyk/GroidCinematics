package com.groid.cinematics.azazel;

import com.benji.netherman.entity.AzazelEntity;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/**
 * {@code /groidcine azazel descend|fall|purge|ledger get|set|clear|quiet on|off}: the Descent at the player's feet (a Chariot made, as an
 * egg would), the nearest Chariot put into the mod's own death state (its health taken, so the Mind Broken plays as it would in a
 * fight), the world's ledger, the director silenced (dev).
 */
public final class AzazelCommands {
    private AzazelCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("azazel")
                .then(Commands.literal("descend").executes(ctx -> {
                    var src = ctx.getSource();
                    var level = src.getLevel();
                    var at = src.getPosition().add(net.minecraft.world.phys.Vec3.directionFromRotation(0, src.getRotation().y).scale(14));
                    var type = com.benji.netherman.NetherExp.AZAZEL.get();
                    AzazelEntity a = type.create(level);
                    if (a == null) return 0;
                    a.moveTo(at.x, at.y, at.z, src.getRotation().y + 180F, 0);
                    return level.addFreshEntity(a) ? 1 : 0;
                }))
                .then(Commands.literal("fall").executes(ctx -> {
                    var a = nearest(ctx.getSource());
                    if (a == null) return 0;
                    // what a last blow does: the mod's own health hook sends it into its death state
                    a.setHealth(1F);
                    return 1;
                }))
                .then(Commands.literal("purge").executes(ctx -> {
                    // dev: every Chariot in every level, gone with no death (a /kill would be a last blow, and play the Mind Broken)
                    int n = 0;
                    for (var level : ctx.getSource().getServer().getAllLevels()) {
                        for (var e : level.getAllEntities()) {
                            if (e instanceof AzazelEntity) {
                                e.discard();
                                n++;
                            }
                        }
                    }
                    int count = n;
                    ctx.getSource().sendSuccess(() -> Component.literal("Removed " + count + " Divine Chariot(s)."), true);
                    return n;
                }))
                .then(Commands.literal("ledger")
                        .then(Commands.literal("get").executes(ctx -> {
                            boolean dead = AzazelLedger.has(ctx.getSource().getServer(), AzazelLedger.CHARIOT_DEAD);
                            ctx.getSource().sendSuccess(() -> Component.literal("chariot_dead = " + dead), false);
                            return dead ? 1 : 0;
                        }))
                        .then(Commands.literal("set").then(Commands.argument("flag", StringArgumentType.word()).executes(ctx ->
                                AzazelLedger.set(ctx.getSource().getServer(), StringArgumentType.getString(ctx, "flag")) ? 1 : 0)))
                        .then(Commands.literal("clear").then(Commands.argument("flag", StringArgumentType.word()).executes(ctx ->
                                AzazelLedger.clear(ctx.getSource().getServer(), StringArgumentType.getString(ctx, "flag")) ? 1 : 0))))
                .then(Commands.literal("quiet")
                        .then(Commands.literal("on").executes(ctx -> {
                            AzazelDirector.quiet = true;
                            return 1;
                        }))
                        .then(Commands.literal("off").executes(ctx -> {
                            AzazelDirector.quiet = false;
                            return 1;
                        }))));
    }

    private static AzazelEntity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var a = src.getLevel().getEntitiesOfClass(AzazelEntity.class, new AABB(pos, pos).inflate(96)).stream().filter(e -> e.isAlive())
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (a == null) src.sendFailure(Component.literal("No Divine Chariot within 96 blocks."));
        return a;
    }
}
