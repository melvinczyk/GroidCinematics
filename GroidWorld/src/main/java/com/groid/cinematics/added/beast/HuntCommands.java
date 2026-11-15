package com.groid.cinematics.added.beast;

import com.groid.cinematics.core.command.CineCommand;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/**
 * GROID: {@code /groid beast ...} (operators, for testing the Hunt on the nearest Hunt beast within 64 blocks):
 * {@code info} (act, stance, wounds, theme), {@code zones} (where its hit zones stand), {@code hit <part> <amount>} (a blow on that part from you),
 * {@code body <amount>} (a blow on the whole beast), {@code hp <fraction>}, {@code meter <value>} (its theme's meter), {@code reset}.
 */
public final class HuntCommands {
    private HuntCommands() {}

    public static void init() {
        CineCommand.branch(HuntCommands::command);
    }

    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var h = Commands.literal("beast").requires(s -> s.hasPermission(2));
        h.then(Commands.literal("info").executes(c -> say(c, m -> Hunt.describe(m) + String.format(" hp %.0f/%.0f gait %s", m.getHealth(), m.getMaxHealth(), BeastGait.describe(m)))));
        // what the client draws (singleplayer dev only): its gait clip, rate and speed there, the procedure clip it plays
        h.then(Commands.literal("client").executes(c -> say(c, m -> {
            var cl = net.minecraft.client.Minecraft.getInstance().level;
            var ce = cl == null ? null : cl.getEntity(m.getId());
            if (!(ce instanceof Mob cm)) return "no client copy";
            String[] g = BeastGait.current(cm);
            if (c.getInput().endsWith("pose")) return "pose " + BeastPose.describe(cm) + " action " + BeastAnim.current(cm);
            return String.format(java.util.Locale.ROOT, "client gait %s clip %s proc %s pos %.2f,%.2f yaw %.0f | server pos %.2f,%.2f nav %s", BeastGait.describe(cm),
                    g == null ? "-" : g[0], BeastParts.playing(cm), cm.getX(), cm.getZ(), cm.yBodyRot, m.getX(), m.getZ(), m.getNavigation().isDone() ? "done" : "moving");
        })));
        h.then(Commands.literal("pose").executes(c -> say(c, m -> {   // the client's blend space: the slots with weight, the action's weight, the look
            var cl = net.minecraft.client.Minecraft.getInstance().level;
            var ce = cl == null ? null : cl.getEntity(m.getId());
            return ce instanceof Mob cm ? "pose " + BeastPose.describe(cm) + " action " + BeastAnim.current(cm) : "no client copy";
        })));
        // dev: the nearest beast starts one of its kit's moves by name now (testing a move without waiting for it to choose it)
        h.then(Commands.literal("move").then(Commands.argument("id", StringArgumentType.greedyString()).executes(c -> say(c, m -> {
            String id = StringArgumentType.getString(c, "id");
            return BeastKit.force(m, id) ? "started " + id : "could not start " + id + " (busy, or no such move)";
        }))));
        h.then(Commands.literal("pick").then(Commands.literal("on").executes(c -> { BeastKit.PICK = true; return 1; })).then(Commands.literal("off").executes(c -> { BeastKit.PICK = false; return 1; })));
        h.then(Commands.literal("gaitlog").executes(c -> {
            BeastGait.LOG = !BeastGait.LOG;
            c.getSource().sendSuccess(() -> Component.literal("gait log " + BeastGait.LOG), false);
            return 1;
        }));
        h.then(Commands.literal("zones").executes(c -> say(c, m -> {
            BeastParts bp = BeastParts.get(m);
            String[] g = BeastGait.current(m);
            return (g == null ? "-" : g[0]) + " " + BeastParts.playing(m) + " | " + (bp == null ? "no zones" : bp.describe());
        })));
        h.then(Commands.literal("hit").then(Commands.argument("part", StringArgumentType.word()).then(Commands.argument("amount", FloatArgumentType.floatArg(0)).executes(c -> {
            String part = StringArgumentType.getString(c, "part");
            float amt = FloatArgumentType.getFloat(c, "amount");
            return say(c, m -> {
                BeastParts bp = BeastParts.get(m);
                if (bp == null) return "no zones";
                for (var pe : bp.parts())
                    if (pe instanceof BeastPart p && p.partName().equals(part)) {
                        boolean ok = p.hurt(source(c, m), amt);
                        return "hit " + part + " " + amt + " landed=" + ok + " -> " + Hunt.describe(m) + String.format(" hp %.0f", m.getHealth());
                    }
                return "no part " + part;
            });
        }))));
        h.then(Commands.literal("body").then(Commands.argument("amount", FloatArgumentType.floatArg(0)).executes(c -> {
            float amt = FloatArgumentType.getFloat(c, "amount");
            return say(c, m -> "body " + m.hurt(source(c, m), amt) + " -> " + Hunt.describe(m));
        })));
        h.then(Commands.literal("hp").then(Commands.argument("f", FloatArgumentType.floatArg(0, 1)).executes(c -> {
            float f = FloatArgumentType.getFloat(c, "f");
            return say(c, m -> {
                m.setHealth(m.getMaxHealth() * f);
                return String.format("hp %.0f", m.getHealth());
            });
        })));
        h.then(Commands.literal("meter").then(Commands.argument("v", FloatArgumentType.floatArg(0, 100)).executes(c -> {
            float v = FloatArgumentType.getFloat(c, "v");
            return say(c, m -> {
                Hunt.state(m).meter = v;
                return "meter " + v;
            });
        })));
        h.then(Commands.literal("reset").executes(c -> say(c, m -> {
            Hunt.State s = Hunt.state(m);
            s.stance = 0;
            s.legStance = 0;
            s.staggers = 0;
            java.util.Arrays.fill(s.wound, 0);
            s.flees = 0;
            s.roared = false;
            s.lastStand = false;
            s.limp = 0;
            s.themeOn = false;
            s.meter = 0;
            m.getPersistentData().remove("BeastBroken");
            m.setHealth(m.getMaxHealth());
            Hunt.markDirty(m);
            return "reset";
        })));
        root.then(h);
    }

    private static DamageSource source(CommandContext<CommandSourceStack> c, Mob m) {
        return c.getSource().getEntity() instanceof Player p ? m.level().damageSources().playerAttack(p) : m.level().damageSources().generic();
    }

    private static int say(CommandContext<CommandSourceStack> c, java.util.function.Function<Mob, String> f) {
        ServerLevel level = c.getSource().getLevel();
        var at = c.getSource().getPosition();
        Mob best = null;
        double bd = 64 * 64;
        for (Mob m : level.getEntitiesOfClass(Mob.class, new AABB(at, at).inflate(64), Hunt::enabled)) {
            double d = m.distanceToSqr(at);
            if (d < bd) {
                bd = d;
                best = m;
            }
        }
        if (best == null) {
            c.getSource().sendFailure(Component.literal("no Hunt beast within 64 blocks"));
            return 0;
        }
        String out = "[hunt] " + best.getType().builtInRegistryHolder().key().location().getPath() + " #" + best.getId() + " " + f.apply(best);
        c.getSource().sendSuccess(() -> Component.literal(out), false);
        org.apache.logging.log4j.LogManager.getLogger("hunt").info(out);
        return 1;
    }
}
