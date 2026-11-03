package com.groid.cinematics.memory;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.suggestion.SuggestionsBuilder;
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
                            b.suggest("delve");
                            return b.buildFuture();
                        }).executes(c -> enter(c.getSource(), tier(c.getSource(), StringArgumentType.getString(c, "tier")), false, kind(StringArgumentType.getString(c, "kind"))))
                                .then(Commands.argument("unquiet", BoolArgumentType.bool()).executes(c -> enter(c.getSource(), tier(c.getSource(), StringArgumentType.getString(c, "tier")), BoolArgumentType.getBool(c, "unquiet"), kind(StringArgumentType.getString(c, "kind"))))))))
                .then(Commands.literal("delve")
                        .then(Commands.literal("next").executes(c -> delve(c.getSource(), d -> d.advance(c.getSource().getPlayer()), "Advanced.")))
                        .then(Commands.literal("skip").executes(c -> delve(c.getSource(), d -> d.skip(), "Skipped.")))
                        .then(Commands.literal("state").executes(c -> {
                            var d = MemoryRealm.delve(c.getSource().getPlayerOrException());
                            c.getSource().sendSuccess(() -> Component.literal(d == null ? "No delve." : d.describe()), false);
                            return d == null ? 0 : 1;
                        }))
                        .then(Commands.literal("grant").then(Commands.argument("id", StringArgumentType.word()).executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            var d = MemoryRealm.delve(p);
                            boolean ok = d != null && d.grant(p, StringArgumentType.getString(c, "id"));
                            if (!ok) c.getSource().sendFailure(Component.literal("No delve, or no such boon or curse."));
                            return ok ? 1 : 0;
                        }))))
                .then(Commands.literal("room")
                        .then(Commands.literal("list").executes(c -> roomList(c.getSource().getPlayerOrException())))
                        .then(Commands.literal("spawn").executes(c -> roomSpawnAll(c.getSource())))
                        .then(Commands.literal("clear").executes(c -> roomClear(c.getSource())))
                        .then(Commands.argument("id", StringArgumentType.word()).suggests((c, b) -> roomSuggestions(c.getSource().getPlayer(), b))
                                .executes(c -> room(c.getSource(), StringArgumentType.getString(c, "id"), false))
                                .then(Commands.argument("high", BoolArgumentType.bool()).executes(c -> room(c.getSource(), StringArgumentType.getString(c, "id"), BoolArgumentType.getBool(c, "high"))))))
                .then(Commands.literal("leave").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    if (MemoryRealm.leave(p)) return 1;
                    c.getSource().sendFailure(Component.literal("You are not in a memory."));
                    return 0;
                }));
    }

    private static int delve(CommandSourceStack s, java.util.function.Consumer<com.groid.cinematics.memory.delve.Delve> f, String ok) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var d = MemoryRealm.delve(s.getPlayerOrException());
        if (d == null) {
            s.sendFailure(Component.literal("You are not in a delve."));
            return 0;
        }
        f.accept(d);
        s.sendSuccess(() -> Component.literal(ok), false);
        return 1;
    }

    /** {@code /groid memory room <id> [high]} (dev): the player's delve with one room of the set placed alone, stood in from its first doorway (or up high). {@code <id>#n} picks a variant. */
    private static int room(CommandSourceStack s, String id, boolean high) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if (!(s.getSource() instanceof ServerPlayer p)) {
            s.sendFailure(Component.literal("The room commands are for a player."));
            return 0;
        }
        var d = MemoryRealm.delve(p);
        if (d == null) {
            s.sendFailure(Component.literal("You are not in a delve."));
            return 0;
        }
        boolean ok = d.showcase(p, id, high);
        if (!ok) s.sendFailure(Component.literal("No such room in the set: " + id));
        return ok ? 1 : 0;
    }

    /** {@code /groid memory room spawn}: every room of the active set placed alone, one per grid slot; player stood in first doorway (or up high). */
    private static int roomSpawnAll(CommandSourceStack s) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        if (!(s.getSource() instanceof ServerPlayer p)) {
            s.sendFailure(Component.literal("The room commands are for a player."));
            return 0;
        }
        var d = MemoryRealm.delve(p);
        if (d == null) {
            s.sendFailure(Component.literal("You are not in a delve."));
            return 0;
        }
        boolean ok = d.spawnAll(p, false);
        if (!ok) s.sendFailure(Component.literal("Failed to spawn all rooms."));
        return ok ? 1 : 0;
    }

    /** {@code /groid memory room clear}: the dev room is done, the run ends and the floor goes back. */
    private static int roomClear(CommandSourceStack s) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = s.getPlayerOrException();
        if (MemoryRealm.leave(p)) return 1;
        s.sendFailure(Component.literal("You are not in a memory."));
        return 0;
    }

    private static java.util.List<String> roomList(ServerPlayer p) {
        var d = MemoryRealm.delve(p);
        java.util.List<String> out = new java.util.ArrayList<>();
        if (d == null) return out;
        for (com.groid.cinematics.memory.delve.Theme.Piece piece : d.theme().pieces()) out.add(piece.id());
        return out;
    }

    private static java.util.concurrent.CompletableFuture<java.util.List<String>> roomSuggestions(ServerPlayer p, net.minecraft.commands.suggestion.SuggestionsBuilder b) {
        var d = MemoryRealm.delve(p);
        if (d == null) return b.buildFuture();
        for (String id : roomList(p)) b.suggest(id);
        return b.buildFuture();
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
        return id.equals("labyrinth") ? MemoryRealm.Kind.LABYRINTH : id.equals("delve") ? MemoryRealm.Kind.DELVE : MemoryRealm.Kind.TRIAL;
    }

    private static int enter(CommandSourceStack s, OrbTier t, boolean unquiet, MemoryRealm.Kind kind) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return t != null && MemoryRealm.enter(s.getPlayerOrException(), t, unquiet, true, kind) ? 1 : 0;
    }
}
