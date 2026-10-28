package com.groid.cinematics.compat.azazel;

import com.benji.netherman.entity.AzazelEntity;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;

/**
 * {@code /groid azazel descend|fall|purge|seal on|off|status|ledger get|set|clear|quiet on|off}: the Descent at the player's feet (a Chariot made, as an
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
                            if (e instanceof AzazelEntity) {           // his mirrors too
                                e.discard();
                                n++;
                            }
                        }
                    }
                    int count = n;
                    ctx.getSource().sendSuccess(() -> Component.literal("Removed " + count + " Divine Chariot(s)."), true);
                    return n;
                }))
                .then(Commands.literal("wheel")                   // the sky wheel, shown to you 200 blocks east with this count (dev; the real one follows the Mansion)
                        .then(Commands.argument("left", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 99)).executes(ctx -> {
                            var p = ctx.getSource().getPlayerOrException();
                            SkyWheel.force(p, new SkyWheel.Show(true, (int) p.getX() + 200, (int) p.getZ(),
                                    com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "left"), true));
                            return 1;
                        })))
                .then(Commands.literal("seal")                    // the mansion's border, world-wide
                        .then(Commands.literal("off").executes(ctx -> {
                            MansionSeal.setOff(ctx.getSource().getServer(), true);
                            ctx.getSource().sendSuccess(() -> Component.literal("Azazel's mansion seal is OFF: anyone may enter by the doors. The walls still cannot be dug, built into or blasted."), true);
                            return 1;
                        }))
                        .then(Commands.literal("on").executes(ctx -> {
                            MansionSeal.setOff(ctx.getSource().getServer(), false);
                            ctx.getSource().sendSuccess(() -> Component.literal("Azazel's mansion seal is ON: only players who have felled every apex boss may enter (the walls cannot be dug, built into or blasted either way)."), true);
                            return 1;
                        }))
                        .then(Commands.literal("status").executes(ctx -> {
                            boolean on = !MansionSeal.isOff();
                            ctx.getSource().sendSuccess(() -> Component.literal("Azazel's mansion seal is " + (on ? "ON" : "OFF") + "."), false);
                            return on ? 1 : 0;
                        })))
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
                .then(Commands.literal("true")
                        .then(Commands.literal("spawn").executes(ctx -> {
                            // a dormant True Azazel in front of the player (as the mod's egg makes him), on his throne's spot
                            var src = ctx.getSource();
                            var level = src.getLevel();
                            var at = src.getPosition().add(net.minecraft.world.phys.Vec3.directionFromRotation(0, src.getRotation().y).scale(22));
                            var type = com.benji.netherman.NetherExp.AZAZEL_HUMAN.get();
                            var a = type.create(level);
                            if (a == null) return 0;
                            a.moveTo(at.x, at.y, at.z, src.getRotation().y + 180F, 0);
                            return level.addFreshEntity(a) ? 1 : 0;
                        }))
                        .then(Commands.literal("wake").executes(ctx -> setTrueState(ctx.getSource(), 1)))
                        .then(Commands.literal("hurt").then(Commands.argument("percent", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 100)).executes(ctx -> {
                            var a = nearestTrue(ctx.getSource());
                            if (a == null) return 0;
                            a.setHealth(a.getMaxHealth() * com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "percent") / 100F);
                            return 1;
                        })))
                        .then(Commands.literal("kill").executes(ctx -> {
                            var a = nearestTrue(ctx.getSource());
                            if (a == null) return 0;
                            a.setHealth(0F);
                            return 1;
                        }))
                        .then(Commands.literal("purge").executes(ctx -> {
                            int n = 0;
                            for (var level : ctx.getSource().getServer().getAllLevels()) {
                                for (var e : level.getAllEntities()) {
                                    if (e instanceof com.benji.netherman.entity.AzazelHumanEntity) {
                                        e.discard();
                                        n++;
                                    }
                                }
                            }
                            int count = n;
                            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + count + " True Azazel(s)."), true);
                            return n;
                        }))
                        .then(Commands.literal("quiet")
                                .then(Commands.literal("on").executes(ctx -> {
                                    AzazelTrueDirector.quiet = true;
                                    return 1;
                                }))
                                .then(Commands.literal("off").executes(ctx -> {
                                    AzazelTrueDirector.quiet = false;
                                    return 1;
                                }))))
                .then(Commands.literal("move")
                        .then(Commands.argument("name", StringArgumentType.word())
                                .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(AzazelFight.NAMES, b))
                                .executes(ctx -> move(ctx.getSource(), StringArgumentType.getString(ctx, "name"), -1))
                                .then(Commands.argument("phase", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 2)).executes(ctx ->
                                        move(ctx.getSource(), StringArgumentType.getString(ctx, "name"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "phase"))))))
                .then(Commands.literal("trial").executes(ctx -> {     // his Mask Cracks trial now, on everyone near him
                    var a = nearest(ctx.getSource());
                    if (a == null || !(a.level() instanceof net.minecraft.server.level.ServerLevel level)) return 0;
                    if (!AzazelTrial.start(level, a, AzazelFight.foes(level, a), () -> {})) {
                        ctx.getSource().sendFailure(Component.literal("A trial is running already, or no one is in range of him."));
                        return 0;
                    }
                    return 1;
                }))
                .then(Commands.literal("auto")
                        .then(Commands.literal("on").executes(ctx -> {
                            AzazelFight.manual = false;
                            return 1;
                        }))
                        .then(Commands.literal("off").executes(ctx -> {
                            AzazelFight.manual = true;
                            return 1;
                        })))
                .then(Commands.literal("aggro").executes(ctx -> {
                    var a = nearest(ctx.getSource());
                    if (a == null) return 0;
                    a.getEntityData().set(AzazelEntity.IS_AGGRO, true);
                    var pl = ctx.getSource().getPlayer();
                    if (pl != null) a.setTarget(pl);
                    return 1;
                }))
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

    private static com.benji.netherman.entity.AzazelHumanEntity nearestTrue(CommandSourceStack src) {
        var pos = src.getPosition();
        var a = src.getLevel().getEntitiesOfClass(com.benji.netherman.entity.AzazelHumanEntity.class, new AABB(pos, pos).inflate(96)).stream().filter(e -> e.isAlive())
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (a == null) src.sendFailure(Component.literal("No True Azazel within 96 blocks."));
        return a;
    }

    /** What the mod's mask does to him: his state 1 (waking) (the director takes it from there). */
    private static int setTrueState(CommandSourceStack src, int state) {
        var a = nearestTrue(src);
        if (a == null) return 0;
        a.getEntityData().set(com.benji.netherman.entity.AzazelHumanEntity.BOSS_STATE, state);
        a.getEntityData().set(com.benji.netherman.entity.AzazelHumanEntity.DIALOGUE_TICK, 0);
        return 1;
    }

    private static int move(CommandSourceStack src, String name, int phase) {
        var a = nearest(src);
        if (a == null) return 0;
        int len = AzazelFight.force(a, name, phase);
        if (len < 0) {
            src.sendFailure(Component.literal("No such move, or no one in range of him."));
            return 0;
        }
        src.sendSuccess(() -> Component.literal(name + ": " + len + " ticks"), false);
        return len;
    }

    private static AzazelEntity nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var a = src.getLevel().getEntitiesOfClass(AzazelEntity.class, new AABB(pos, pos).inflate(96)).stream().filter(e -> e.isAlive() && !MirrorChariot.isMirror(e))
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (a == null) src.sendFailure(Component.literal("No Divine Chariot within 96 blocks."));
        return a;
    }
}
