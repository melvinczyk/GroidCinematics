package com.groid.cinematics.memory;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** {@code /groid memory ...}: {@code orb <tier> [unquiet]} gives yourself an orb, {@code enter <tier> [unquiet]} starts a memory without spending one, {@code leave} ends yours. */
public final class MemoryCommands {
    private MemoryCommands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        var tiers = Commands.argument("tier", StringArgumentType.word()).suggests((c, b) -> {
            for (OrbTier t : OrbTier.values()) b.suggest(t.id);
            return b.buildFuture();
        });
        return Commands.literal("memory")
                .then(Commands.literal("orb").then(tiers.executes(c -> orb(c.getSource(), tier(c.getSource(), StringArgumentType.getString(c, "tier")), false))
                        .then(Commands.argument("unquiet", BoolArgumentType.bool()).executes(c -> orb(c.getSource(), tier(c.getSource(), StringArgumentType.getString(c, "tier")), BoolArgumentType.getBool(c, "unquiet"))))))
                .then(Commands.literal("enter").then(Commands.argument("tier", StringArgumentType.word()).executes(c -> enter(c.getSource(), tier(c.getSource(), StringArgumentType.getString(c, "tier")), false, null))
                        .then(Commands.argument("kind", StringArgumentType.word()).suggests((c, b) -> {
                            b.suggest("trial");
                            b.suggest("labyrinth");
                            return b.buildFuture();
                        }).executes(c -> enter(c.getSource(), tier(c.getSource(), StringArgumentType.getString(c, "tier")), false, kind(StringArgumentType.getString(c, "kind"))))
                                .then(Commands.argument("unquiet", BoolArgumentType.bool()).executes(c -> enter(c.getSource(), tier(c.getSource(), StringArgumentType.getString(c, "tier")), BoolArgumentType.getBool(c, "unquiet"), kind(StringArgumentType.getString(c, "kind"))))))))
                .then(Commands.literal("leave").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    if (MemoryRealm.leave(p)) return 1;
                    c.getSource().sendFailure(Component.literal("You are not in a memory."));
                    return 0;
                }));
    }

    private static OrbTier tier(CommandSourceStack s, String id) {
        for (OrbTier t : OrbTier.values()) if (t.id.equals(id)) return t;
        s.sendFailure(Component.literal("Tiers: artifact, heirloom, esoteric"));
        return null;
    }

    private static int orb(CommandSourceStack s, OrbTier t, boolean unquiet) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if (t == null) return 0;
        ServerPlayer p = s.getPlayerOrException();
        var st = Orbs.stack(t, unquiet);
        if (!p.getInventory().add(st)) p.drop(st, false);
        return 1;
    }

    private static MemoryRealm.Kind kind(String id) {
        return id.equals("labyrinth") ? MemoryRealm.Kind.LABYRINTH : MemoryRealm.Kind.TRIAL;
    }

    private static int enter(CommandSourceStack s, OrbTier t, boolean unquiet, MemoryRealm.Kind kind) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return t != null && MemoryRealm.enter(s.getPlayerOrException(), t, unquiet, true, kind) ? 1 : 0;
    }
}
