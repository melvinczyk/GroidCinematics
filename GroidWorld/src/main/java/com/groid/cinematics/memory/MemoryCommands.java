package com.groid.cinematics.memory;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import com.groid.cinematics.memory.delve.RoomShowcase;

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
                .then(Commands.literal("ashes").executes(c -> {
                            var pl = c.getSource().getPlayerOrException();
                            c.getSource().sendSuccess(() -> Component.literal(Ashes.balance(pl.server, pl.getUUID()) + " Ashes"), false);
                            return 1;
                        })
                        .then(Commands.literal("add").then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer()).executes(c -> {
                            var pl = c.getSource().getPlayerOrException();
                            Ashes.add(pl.server, pl.getUUID(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n"));
                            c.getSource().sendSuccess(() -> Component.literal(Ashes.balance(pl.server, pl.getUUID()) + " Ashes"), false);
                            return 1;
                        }))))
                .then(Commands.literal("smith").executes(c -> {
                            SmithShop.open(c.getSource().getPlayerOrException());
                            return 1;
                        })
                        .then(Commands.literal("sockets").executes(c -> {                    // dev: the sockets tab
                            SmithShop.open(c.getSource().getPlayerOrException(), 1);
                            return 1;
                        }))
                        .then(Commands.literal("pick").then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0)).executes(c -> {   // dev: click offer n of the open screen
                            SmithShop.devPick(c.getSource().getPlayerOrException(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n"));
                            return 1;
                        })))
                        .then(Commands.literal("win").executes(c -> {                        // dev: every Hall boss beaten once, and Ascended once with "win asc" (opens their shelves)
                                    var pl = c.getSource().getPlayerOrException();
                                    for (Hall.Shrine sh : Hall.shrines()) if (sh.boss() != null) Hall.devWin(pl, sh.boss());
                                    return 1;
                                })
                                .then(Commands.literal("asc").executes(c -> {
                                    var pl = c.getSource().getPlayerOrException();
                                    for (Hall.Shrine sh : Hall.shrines()) if (sh.boss() != null) Hall.devWin(pl, Hall.ascended(sh.boss()));
                                    return 1;
                                })))
                        .then(Commands.literal("give").executes(c -> devSockets(c.getSource(), 4, "esoteric"))   // dev: an Esoteric chestplate with tiered sockets (four by default; give <n> [rarity])
                                .then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 8))
                                        .executes(c -> devSockets(c.getSource(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n"), "esoteric"))
                                        .then(Commands.argument("rarity", StringArgumentType.word()).suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(new String[]{"rare", "artifact", "heirloom", "esoteric"}, b))
                                                .executes(c -> devSockets(c.getSource(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n"), StringArgumentType.getString(c, "rarity")))))))
                .then(Commands.literal("dungeon")
                        .then(Commands.literal("list").executes(c -> dungeonList(c.getSource())))
                        .then(Commands.literal("unlock").then(Commands.argument("set", StringArgumentType.word()).suggests((c, b) -> dungeonSets(b))
                                .executes(c -> dungeonUnlock(c.getSource(), StringArgumentType.getString(c, "set"), 1))
                                .then(Commands.argument("descent", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, com.groid.cinematics.memory.delve.Descents.MAX))
                                        .executes(c -> dungeonUnlock(c.getSource(), StringArgumentType.getString(c, "set"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "descent"))))))
                        .then(Commands.literal("enter").then(Commands.argument("tier", StringArgumentType.word()).then(Commands.argument("set", StringArgumentType.word()).suggests((c, b) -> dungeonSets(b))
                                .executes(c -> dungeonEnter(c.getSource(), StringArgumentType.getString(c, "tier"), StringArgumentType.getString(c, "set"), 1))
                                .then(Commands.argument("descent", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, com.groid.cinematics.memory.delve.Descents.MAX))
                                        .executes(c -> dungeonEnter(c.getSource(), StringArgumentType.getString(c, "tier"), StringArgumentType.getString(c, "set"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "descent"))))))))
                .then(Commands.literal("delve")
                        .then(Commands.literal("next").executes(c -> delve(c.getSource(), d -> d.advance(c.getSource().getPlayer()), "Advanced.")))
                        .then(Commands.literal("rooms").executes(c -> {
                            var d = MemoryRealm.delve(c.getSource().getPlayerOrException());
                            if (d == null) return 0;
                            for (String l : d.devRoomList().split("\n")) c.getSource().sendSuccess(() -> Component.literal(l), false);
                            return 1;
                        }))
                        .then(Commands.literal("visit").then(Commands.argument("room", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0)).executes(c -> {
                            var d = MemoryRealm.delve(c.getSource().getPlayerOrException());
                            if (d == null) return 0;
                            String r = d.devGoto(c.getSource().getPlayerOrException(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "room"));
                            c.getSource().sendSuccess(() -> Component.literal(r), false);
                            return 1;
                        })))
                        .then(Commands.literal("take").then(Commands.argument("secret", BoolArgumentType.bool()).executes(c -> {
                            var d = MemoryRealm.delve(c.getSource().getPlayerOrException());
                            if (d == null) return 0;
                            String r = d.devTakeNearest(c.getSource().getPlayerOrException(), BoolArgumentType.getBool(c, "secret"));
                            c.getSource().sendSuccess(() -> Component.literal(r), false);
                            return 1;
                        })))
                        .then(Commands.literal("bond").then(Commands.argument("id", StringArgumentType.word()).executes(c -> {
                            String r = com.groid.cinematics.memory.delve.Bonds.devSpawn(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "id"));
                            c.getSource().sendSuccess(() -> Component.literal(r), false);
                            return 1;
                        })))
                        .then(Commands.literal("skip").executes(c -> delve(c.getSource(), d -> d.skip(), "Skipped.")))
                        .then(Commands.literal("state").executes(c -> {
                            var d = MemoryRealm.delve(c.getSource().getPlayerOrException());
                            c.getSource().sendSuccess(() -> Component.literal(d == null ? "No delve." : d.describe()), false);
                            return d == null ? 0 : 1;
                        }))
                        .then(Commands.literal("echoes").then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0)).executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            var rec = com.groid.cinematics.memory.delve.Remembrance.of(p.server, p.getUUID());
                            rec.echoes += com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n");
                            com.groid.cinematics.memory.delve.Remembrance.changed(p.server);
                            c.getSource().sendSuccess(() -> Component.literal(rec.echoes + " Echoes; pact " + rec.pact + "; owned " + rec.owned), false);
                            return 1;
                        })))
                        // dev: /groid memory delve classxp <class> <n>: class XP for the talents (rank 10 = 1350)
                        .then(Commands.literal("classxp").then(Commands.argument("class", StringArgumentType.word()).then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0)).executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            var rec = com.groid.cinematics.memory.delve.Remembrance.of(p.server, p.getUUID());
                            String cls = StringArgumentType.getString(c, "class");
                            rec.add(com.groid.cinematics.memory.delve.Talents.XP + cls, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n"));
                            com.groid.cinematics.memory.delve.Remembrance.changed(p.server);
                            c.getSource().sendSuccess(() -> Component.literal(cls + ": " + com.groid.cinematics.memory.delve.Talents.xp(rec, cls) + " XP, rank " + com.groid.cinematics.memory.delve.Talents.rank(com.groid.cinematics.memory.delve.Talents.xp(rec, cls))), false);
                            return 1;
                        }))))
                        // dev: /groid memory delve screen <0 unlocks|1 class pick|2 trade-off>: the entrance's screens
                        .then(Commands.literal("screen").then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 2)).executes(c -> delve(c.getSource(), d -> d.devEntrance(c.getSource().getPlayer(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n")), "Opened."))))
                        // dev: /groid memory delve equip <class>: the class kit as a class pick gives it (tests that the run's own gear stays)
                        .then(Commands.literal("equip").then(Commands.argument("class", StringArgumentType.word()).executes(c -> {
                            var cl = com.groid.cinematics.memory.delve.Classes.of(StringArgumentType.getString(c, "class"));
                            com.groid.cinematics.memory.delve.Classes.equip(c.getSource().getPlayerOrException(), cl);
                            return 1;
                        })))
                        // dev: /groid memory delve kitstats: every item a class kit, evolution or path names, with its real attributes, to run/kit_stats.json (tools/audit_kits.py reads it)
                        .then(Commands.literal("kitstats").executes(c -> {
                            String r = com.groid.cinematics.memory.delve.KitStats.dump(c.getSource().getServer());
                            c.getSource().sendSuccess(() -> Component.literal(r), false);
                            return 1;
                        }))
                        .then(Commands.literal("pact").then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, com.groid.cinematics.memory.delve.Pact.MAX)).executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            int n = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n");
                            var rec = com.groid.cinematics.memory.delve.Remembrance.of(p.server, p.getUUID());
                            rec.pact = Math.max(rec.pact, n);
                            com.groid.cinematics.memory.delve.Remembrance.changed(p.server);
                            var held = p.getMainHandItem();
                            if (held.getItem() instanceof MemoryOrb) com.groid.cinematics.memory.delve.Pact.set(held, n);
                            c.getSource().sendSuccess(() -> Component.literal("Pact " + n + " open" + (held.getItem() instanceof MemoryOrb ? " and set on the orb." : ".")), false);
                            return 1;
                        })))
                        .then(Commands.literal("verbs").executes(c -> {
                            var d = MemoryRealm.delve(c.getSource().getPlayerOrException());
                            c.getSource().sendSuccess(() -> Component.literal(d == null ? "No delve." : d.devVerbs()), false);
                            return d == null ? 0 : 1;
                        }))
                        .then(Commands.literal("build").executes(c -> delve(c.getSource(), d -> d.buildScreen(c.getSource().getPlayer()), "Build.")))
                        // dev: a named foe waiting in a room of that kind (miniboss, guardian, nemesis), walked into: /groid memory delve foe guardian draugr_overlord
                        .then(Commands.literal("foe").then(Commands.argument("kind", StringArgumentType.word()).then(Commands.argument("variant", StringArgumentType.word()).executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            var d = MemoryRealm.delve(p);
                            if (d == null) return 0;
                            String r = d.devRoom(p, com.groid.cinematics.memory.delve.RoomKind.valueOf(StringArgumentType.getString(c, "kind").toUpperCase(java.util.Locale.ROOT)), StringArgumentType.getString(c, "variant"));
                            c.getSource().sendSuccess(() -> Component.literal(r), false);
                            return 1;
                        }))))
                        .then(Commands.literal("relic").then(Commands.argument("id", StringArgumentType.word()).executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            var d = MemoryRealm.delve(p);
                            if (d != null) d.devRelic(p, StringArgumentType.getString(c, "id"));
                            return d != null ? 1 : 0;
                        })))
                        .then(Commands.literal("facet").then(Commands.argument("id", StringArgumentType.word()).executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            var held = p.getMainHandItem();
                            if (!(held.getItem() instanceof MemoryOrb)) return 0;
                            String id = StringArgumentType.getString(c, "id").toUpperCase(java.util.Locale.ROOT);
                            com.groid.cinematics.memory.delve.Facet.put(held, id.equals("NONE") ? null : com.groid.cinematics.memory.delve.Facet.valueOf(id), "");
                            return 1;
                        })))
                        .then(Commands.literal("grant").then(Commands.argument("id", StringArgumentType.word()).executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            var d = MemoryRealm.delve(p);
                            boolean ok = d != null && d.grant(p, StringArgumentType.getString(c, "id"));
                            if (!ok) c.getSource().sendFailure(Component.literal("No delve, or no such boon or curse."));
                            return ok ? 1 : 0;
                        }))))
                .then(rooms("rooms"))
                .then(Commands.literal("hall").then(Commands.literal("portal").executes(c -> {
                    c.getSource().sendSuccess(() -> Component.literal("The Delve portals are " + (Hall.portalEnabled() ? "open." : "shut (the dungeon is not built yet).")), false);
                    return 1;
                }).then(Commands.argument("open", BoolArgumentType.bool()).executes(c -> {
                    boolean on = BoolArgumentType.getBool(c, "open");
                    Hall.portalEnabled(on);
                    c.getSource().sendSuccess(() -> Component.literal("The Delve portals are " + (on ? "open (dev)." : "shut.")), true);
                    return 1;
                }))).then(Commands.literal("use").then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos()).executes(c -> {
                    var pl = c.getSource().getPlayerOrException();
                    boolean used = Hall.use(pl, net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "pos"));
                    c.getSource().sendSuccess(() -> Component.literal(used ? "Used." : "Not an altar."), false);
                    return used ? 1 : 0;
                }))))
                .then(Commands.literal("fight").then(Commands.argument("boss", StringArgumentType.greedyString()).executes(c -> {   // dev: the fight at a shrine by its name, no orb (you must be in the hall)
                    ServerPlayer pl = c.getSource().getPlayerOrException();
                    String want = StringArgumentType.getString(c, "boss").trim();
                    for (var sh : Hall.shrines())
                        if (sh.name().equalsIgnoreCase(want)) {
                            Hall.devStart(pl, sh, OrbTier.ESOTERIC);
                            return Hall.fighting(pl) ? 1 : 0;
                        }
                    c.getSource().sendFailure(Component.literal("No shrine named " + want));
                    return 0;
                })))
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

    /** The room showcase commands: {@code /groid memory rooms ...} and {@code /groid delve ...}. */
    private static LiteralArgumentBuilder<CommandSourceStack> rooms(String name) {
        return Commands.literal(name)
                        .then(Commands.literal("place").then(set().executes(c -> RoomShowcase.place(c.getSource(), set(c), false))
                                .then(Commands.literal("force").executes(c -> RoomShowcase.place(c.getSource(), set(c), true)))))
                        .then(Commands.literal("status").then(set().executes(c -> RoomShowcase.status(c.getSource(), set(c)))))
                        .then(Commands.literal("save").then(set().executes(c -> RoomShowcase.save(c.getSource(), set(c), null, false))
                                .then(Commands.literal("force").executes(c -> RoomShowcase.save(c.getSource(), set(c), null, true)))
                                .then(roomArg().executes(c -> RoomShowcase.save(c.getSource(), set(c), StringArgumentType.getString(c, "room"), false))
                                        .then(Commands.literal("force").executes(c -> RoomShowcase.save(c.getSource(), set(c), StringArgumentType.getString(c, "room"), true))))))
                        .then(Commands.literal("restore").then(set().then(roomArg().executes(c -> RoomShowcase.restore(c.getSource(), set(c), StringArgumentType.getString(c, "room"), false))
                                .then(Commands.literal("orig").executes(c -> RoomShowcase.restore(c.getSource(), set(c), StringArgumentType.getString(c, "room"), true))))))
                        .then(Commands.literal("goto").then(set().then(roomArg().executes(c -> RoomShowcase.go(c.getSource(), set(c), StringArgumentType.getString(c, "room"))))))
                        .then(Commands.literal("clear").then(set().executes(c -> RoomShowcase.clear(c.getSource(), set(c), false))
                                .then(Commands.literal("force").executes(c -> RoomShowcase.clear(c.getSource(), set(c), true)))));
    }

    /** {@code /groid delve place|status|save|restore|goto|clear <set>}: the same room showcase, where the room editing lives. */
    public static LiteralArgumentBuilder<CommandSourceStack> delve() {
        return rooms("delve");
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> set() {
        return Commands.argument("set", StringArgumentType.word()).suggests((c, b) -> {
            for (String id : RoomShowcase.sets()) b.suggest(id);
            return b.buildFuture();
        });
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> roomArg() {
        return Commands.argument("room", StringArgumentType.word()).suggests((c, b) -> {
            for (String id : RoomShowcase.labels(StringArgumentType.getString(c, "set"))) b.suggest(id);
            return b.buildFuture();
        });
    }

    private static String set(com.mojang.brigadier.context.CommandContext<CommandSourceStack> c) {
        return StringArgumentType.getString(c, "set");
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

    private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> dungeonSets(com.mojang.brigadier.suggestion.SuggestionsBuilder b) {
        b.suggest("all");
        for (var n : com.groid.cinematics.memory.delve.Descents.tree()) b.suggest(n.id());
        return b.buildFuture();
    }

    /** {@code dungeon list}: for each dungeon, whether it is open, attuned, its highest Descent, mastered, and the Endless best. */
    /** Dev: a diamond chestplate of Apotheosis rarity {@code rarity} with {@code n} tiered sockets, their tiers cycling Common, Uncommon, Rare, Ancient, Epic, Mythic. */
    private static int devSockets(net.minecraft.commands.CommandSourceStack src, int n, String rarity) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var pl = src.getPlayerOrException();
        var it = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_CHESTPLATE);
        var d = it.getOrCreateTagElement("affix_data");
        int[] cycle = {0, 1, 2, 5, 3, 4}, t = new int[n];
        for (int k = 0; k < n; k++) t[k] = cycle[k % cycle.length];
        d.putInt("sockets", n);
        d.putString("rarity", "apotheosis:" + rarity);
        d.putIntArray(SmithShop.TIERS, t);
        pl.getInventory().add(it);
        return 1;
    }

    private static int dungeonList(CommandSourceStack s) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = s.getPlayerOrException();
        var rec = com.groid.cinematics.memory.delve.Remembrance.of(p.server, p.getUUID());
        var tree = com.groid.cinematics.memory.delve.Descents.tree();
        for (var n : tree) {
            boolean open = com.groid.cinematics.memory.delve.Descents.open(tree, rec, n.id());
            s.sendSuccess(() -> Component.literal(n.id() + (n.parent() == null ? "" : " <- " + n.parent()) + " power " + n.power() + ": " + (!open ? "locked" : com.groid.cinematics.memory.delve.Descents.attuned(rec, n.id()) ? "attuned" : "open")
                    + ", Descent " + com.groid.cinematics.memory.delve.Descents.highest(tree, rec, n.id()) + "/" + n.maxDescent()
                    + (com.groid.cinematics.memory.delve.Descents.mastered(rec, n.id()) ? ", mastered" : "") + ", endless " + rec.count(com.groid.cinematics.memory.delve.Descents.endlessKey(n.id()))), false);
        }
        return 1;
    }

    private static int dungeonUnlock(CommandSourceStack s, String set, int descent) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = s.getPlayerOrException();
        var rec = com.groid.cinematics.memory.delve.Remembrance.of(p.server, p.getUUID());
        var tree = com.groid.cinematics.memory.delve.Descents.tree();
        if (set.equals("all")) for (var n : tree) com.groid.cinematics.memory.delve.Descents.unlock(tree, rec, n.id(), descent);
        else if (com.groid.cinematics.memory.delve.Descents.node(tree, set) == null) {
            s.sendFailure(Component.literal("No such dungeon. See /groid memory dungeon list."));
            return 0;
        } else com.groid.cinematics.memory.delve.Descents.unlock(tree, rec, set, descent);
        com.groid.cinematics.memory.delve.Remembrance.changed(p.server);
        s.sendSuccess(() -> Component.literal("Unlocked " + set + " to Descent " + descent + " (parents attuned)."), false);
        return 1;
    }

    private static int dungeonEnter(CommandSourceStack s, String tier, String set, int descent) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        OrbTier t = tier(s, tier);
        if (t == null) return 0;
        if (com.groid.cinematics.memory.delve.Descents.node(com.groid.cinematics.memory.delve.Descents.tree(), set) == null) {
            s.sendFailure(Component.literal("No such dungeon."));
            return 0;
        }
        ServerPlayer p = s.getPlayerOrException();
        MemoryRealm.nextDungeon(p.getUUID(), set, descent);
        return MemoryRealm.enter(p, t, false, true, MemoryRealm.Kind.DELVE) ? 1 : 0;
    }

    private static int enter(CommandSourceStack s, OrbTier t, boolean unquiet, MemoryRealm.Kind kind) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return t != null && MemoryRealm.enter(s.getPlayerOrException(), t, unquiet, true, kind) ? 1 : 0;
    }
}
