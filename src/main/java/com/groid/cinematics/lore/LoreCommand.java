package com.groid.cinematics.lore;

import com.groid.cinematics.lore.helvar.Bearers;
import com.groid.cinematics.lore.helvar.HelvarVoice;
import com.groid.cinematics.lore.helvar.RogueSummon;
import com.groid.cinematics.net.CineNetwork;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** {@code /groidlore} (operators): try the world-lore touches without waiting for them. */
public final class LoreCommand {
    private LoreCommand() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent e) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("groidlore").requires(s -> s.hasPermission(2));
        root.then(Commands.literal("face").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            CineNetwork.send(p, new CineNetwork.HelvarSpeak("c_start1", "c_laugh1", true));
            return 1;
        }));
        for (HelvarVoice.Kind k : HelvarVoice.Kind.values())
            root.then(Commands.literal("say").then(Commands.literal(k.name().toLowerCase()).executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                HelvarVoice.speak(p.serverLevel(), p.blockPosition(), p, k);
                return 1;
            })));
        var wisp = Commands.literal("wisp").executes(c -> com.groid.cinematics.lore.helvar.wisp.Wisps.call(c.getSource().getPlayerOrException()) ? 1 : 0);
        for (var k : com.groid.cinematics.lore.helvar.wisp.Wisps.Kind.values())       // test: the wisp comes with this warning (cooldowns apply: wait 45 s to repeat one)
            wisp.then(Commands.literal(k.name().toLowerCase()).executes(c -> {
                com.groid.cinematics.lore.helvar.wisp.Wisps.warn(c.getSource().getPlayerOrException(), k, "north-east");
                return 1;
            }));
        root.then(wisp);
        root.then(Commands.literal("wispbanter").executes(c -> com.groid.cinematics.lore.helvar.wisp.WispBanter.test(c.getSource().getPlayerOrException()) ? 1 : 0));
        root.then(Commands.literal("wispown").then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos()).executes(c -> {
            var p = c.getSource().getPlayerOrException();
            return com.groid.cinematics.lore.helvar.wisp.Wisps.testOwn(p, net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "pos")) ? 1 : 0;
        })));
        root.then(Commands.literal("wispgivetest").executes(c -> com.groid.cinematics.lore.helvar.wisp.Wisps.testGive(c.getSource().getPlayerOrException()) ? 1 : 0));
        root.then(Commands.literal("wispreset").executes(c -> {                    // a fresh start with the Wisp: its feelings, memories and moods about this player forgotten (tests)
            var d = c.getSource().getPlayerOrException().getPersistentData();
            for (String k : new java.util.ArrayList<>(d.getAllKeys())) if (k.startsWith("GroidWisp") && !k.equals("GroidWispColor") && !k.equals("GroidWispSpots")) d.remove(k);
            return 1;
        }));
        root.then(Commands.literal("wispregard").then(Commands.argument("value", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(-100, 100)).executes(c -> {     // set how the Wisp feels about you (tests)
            var p = c.getSource().getPlayerOrException();
            long now = p.level().getGameTime();
            com.groid.cinematics.lore.helvar.wisp.WispFeelings.add(p, com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c, "value") - com.groid.cinematics.lore.helvar.wisp.WispFeelings.regard(p, now), now);
            return 1;
        })));
        var feel = Commands.literal("wispfeel");                                   // set a player's Wisp emotion (its regard tier) by hand
        for (var t : com.groid.cinematics.lore.helvar.wisp.WispFeelings.Tier.values())
            feel.then(Commands.argument("player", net.minecraft.commands.arguments.EntityArgument.player()).then(Commands.literal(t.name().toLowerCase()).executes(c -> {
                var p = net.minecraft.commands.arguments.EntityArgument.getPlayer(c, "player");
                com.groid.cinematics.lore.helvar.wisp.WispFeelings.setTier(p, t, p.level().getGameTime());
                c.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal(p.getName().getString() + "'s Wisp now feels: " + t.name().toLowerCase()), true);
                return 1;
            })));
        root.then(feel);
        root.then(Commands.literal("wispname").then(Commands.argument("player", net.minecraft.commands.arguments.EntityArgument.player()).then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(c -> {     // the real name the Wisp knows a player by
            var p = net.minecraft.commands.arguments.EntityArgument.getPlayer(c, "player");
            String n = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name");
            com.groid.cinematics.lore.helvar.wisp.WispRecall.setName(p, n);
            c.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("The Wisp knows " + p.getName().getString() + " as " + n), true);
            return 1;
        }))));
        root.then(Commands.literal("wispgrave").executes(c -> {
            com.groid.cinematics.lore.helvar.wisp.Wisps.testGrave(c.getSource().getPlayerOrException());
            return 1;
        }));
        root.then(Commands.literal("wispread").executes(c -> com.groid.cinematics.lore.helvar.wisp.Wisps.readout(c.getSource().getPlayerOrException()) ? 1 : 0));
        root.then(Commands.literal("heat").then(Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 400)).executes(c -> {
            c.getSource().getPlayerOrException().getPersistentData().putInt(com.groid.cinematics.lore.helvar.army.SoulRiders.HEAT, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "amount"));
            return 1;
        })));
        root.then(Commands.literal("ledger").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            CineNetwork.send(p, new CineNetwork.LedgerWrite(EntityType.ZOMBIE.getDescriptionId(), p.getX() + p.getLookAngle().x * 4, p.getY(), p.getZ() + p.getLookAngle().z * 4, CineNetwork.LedgerWrite.KEPT));
            return 1;
        }));
        root.then(Commands.literal("banner").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            Mob m = (Mob) EntityType.ZOMBIE.create(p.serverLevel());
            var look = p.getLookAngle();
            m.moveTo(p.getX() + look.x * 5, p.getY(), p.getZ() + look.z * 5, p.getYRot() + 180, 0);
            m.finalizeSpawn(p.serverLevel(), p.serverLevel().getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.COMMAND, null, null);
            Bearers.raise(m);
            p.serverLevel().addFreshEntity(m);
            return 1;
        }));
        root.then(Commands.literal("brand").executes(c -> {       // test: the last envoy keeps four pieces of your soul (see Brand)
            ServerPlayer p = c.getSource().getPlayerOrException();
            if (RogueSummon.last == null || !RogueSummon.last.isAlive()) return 0;
            for (int i = 0; i < 4; i++) com.groid.cinematics.lore.helvar.Brand.strike(p, RogueSummon.last);
            return 1;
        }));
        root.then(Commands.literal("hound").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            return com.groid.cinematics.lore.helvar.army.Hounds.spawn(p.serverLevel(), p, 7, 10, 20L * 90, false, true) != null ? 1 : 0;
        }));
        var fetching = Commands.literal("fetching");
        fetching.then(Commands.literal("start").executes(c -> com.groid.cinematics.lore.helvar.army.Fetching.start(c.getSource().getServer()) ? 1 : 0));
        fetching.then(Commands.literal("end").executes(c -> {
            com.groid.cinematics.lore.helvar.army.Fetching.end(c.getSource().getServer(), false);
            return 1;
        }));
        fetching.then(Commands.literal("status").executes(c -> {
            var d = com.groid.cinematics.lore.helvar.army.Fetching.data(c.getSource().getServer());
            c.getSource().sendSuccess(() -> Component.literal("Fetching " + (d.active ? "ACTIVE" : "quiet") + ", " + d.kills + " hounds slain, began at tick " + d.startedAt), false);
            return 1;
        }));
        root.then(fetching);
        root.then(Commands.literal("soulriderfar").executes(c -> com.groid.cinematics.lore.helvar.army.SoulRiders.huntFar(c.getSource().getPlayerOrException().serverLevel(), c.getSource().getPlayerOrException()) ? 1 : 0));
        root.then(Commands.literal("soulriderclose").executes(c -> com.groid.cinematics.lore.helvar.army.SoulRiders.huntNear(c.getSource().getPlayerOrException().serverLevel(), c.getSource().getPlayerOrException()) ? 1 : 0));
        root.then(Commands.literal("soulrider").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            if (!com.groid.cinematics.lore.helvar.army.SoulRiders.hunt(p.serverLevel(), p)) {
                c.getSource().sendFailure(Component.literal("No ground for a rider (or GeckoLib is missing)."));
                return 0;
            }
            return 1;
        }));
        root.then(Commands.literal("paleriderclose").executes(c -> com.groid.cinematics.lore.helvar.army.SoulRiders.huntPaleNear(c.getSource().getPlayerOrException().serverLevel(), c.getSource().getPlayerOrException()) ? 1 : 0));
        root.then(Commands.literal("palerider").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            if (!com.groid.cinematics.lore.helvar.army.SoulRiders.huntPale(p.serverLevel(), p)) {
                c.getSource().sendFailure(Component.literal("No ground for a rider (or GeckoLib is missing)."));
                return 0;
            }
            return 1;
        }));
        root.then(Commands.literal("paleomen").executes(c -> {
            com.groid.cinematics.net.CineNetwork.send(c.getSource().getPlayerOrException(), new com.groid.cinematics.net.CineNetwork.PaleOmen(1F));
            return 1;
        }));
        root.then(Commands.literal("soulknight").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            if (!com.groid.cinematics.lore.helvar.army.SoulRiders.spawnKnight(p.serverLevel(), p)) {
                c.getSource().sendFailure(Component.literal("No ground for a knight (or GeckoLib is missing)."));
                return 0;
            }
            return 1;
        }));
        root.then(Commands.literal("rogue").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            if (!RogueSummon.summon(p.serverLevel(), p)) {
                c.getSource().sendFailure(Component.literal("No room to rise nearby."));
                return 0;
            }
            // turn to face it
            double dx = RogueSummon.last.getX() - p.getX(), dz = RogueSummon.last.getZ() - p.getZ();
            p.connection.teleport(p.getX(), p.getY(), p.getZ(), (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90), 12F);
            return 1;
        }));
        // a Treacherous Candle (Jaden's Nether Expansion) three blocks ahead, walked through its beats by hand: place, lit, done, lost
        for (String step : new String[]{"place", "lit", "done", "lost"}) {
            root.then(Commands.literal("candle").then(Commands.literal(step).executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                var level = p.serverLevel();
                var look = p.getLookAngle();
                var pos = net.minecraft.core.BlockPos.containing(p.getX() + look.x * 3, p.getY(), p.getZ() + look.z * 3);
                var block = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("netherexp", "treacherous_candle"));
                if (block == null || block == net.minecraft.world.level.block.Blocks.AIR) {
                    c.getSource().sendFailure(Component.literal("Jaden's Nether Expansion is not installed."));
                    return 0;
                }
                var st = level.getBlockState(pos);
                if (step.equals("place")) st = block.defaultBlockState();
                else if (!st.is(block)) {
                    c.getSource().sendFailure(Component.literal("Place the candle first."));
                    return 0;
                }
                if (step.equals("lit")) st = set(st, "lit", true);
                if (step.equals("done")) st = set(st, "completed", true);
                if (step.equals("lost")) st = set(set(st, "lit", false), "completed", false);
                level.setBlock(pos, st, 3);
                com.groid.cinematics.lore.helvar.SanctumWatcher.track(level, pos, p);
                return 1;
            })));
        }
        // Helvar's host: the whole army ahead of you at once (any tier), the horn from afar, a camp planted where you look, or one unit
        var host = Commands.literal("host");
        host.then(Commands.literal("spawn").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            com.groid.cinematics.lore.helvar.army.HostDirector.spawnNow(p.serverLevel(), p, 62, p.getYRot() + 90);
            return 1;
        }).then(Commands.argument("tier", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 4)).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            com.groid.cinematics.lore.helvar.army.HostDirector.spawnNow(p.serverLevel(), p, 62, p.getYRot() + 90,
                    com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "tier"));
            return 1;
        })));
        host.then(Commands.literal("warn").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            com.groid.cinematics.lore.helvar.army.HostDirector.muster(p.serverLevel(), p, null);
            return 1;
        }));
        var unit = Commands.literal("unit");
        for (String kind : new String[]{"legionary", "archer", "standard", "drummer", "binder", "clerk", "cav", "zombie", "mutant", "charred",
                "revenant", "ossuary", "mknight", "beast", "bearer", "banner"}) {
            unit.then(Commands.literal(kind).executes(c -> {
                ServerPlayer p = c.getSource().getPlayerOrException();
                var level = p.serverLevel();
                var look = p.getLookAngle();
                var at = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        net.minecraft.core.BlockPos.containing(p.getX() + look.x * 9, 0, p.getZ() + look.z * 9));
                var m = com.groid.cinematics.lore.helvar.army.Units.unit(level, kind, at, java.util.UUID.randomUUID());
                if (m == null) {
                    c.getSource().sendFailure(Component.literal("No body for '" + kind + "' (its mod is missing)."));
                    return 0;
                }
                m.getPersistentData().putString("GroidCamp", m.getUUID().toString());     // a loose unit: kept like a camp's, not cleaned away
                level.addFreshEntity(m);
                return 1;
            }));
        }
        host.then(unit);
        host.then(Commands.literal("camp").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            var level = p.serverLevel();
            var look = p.getLookAngle();
            var at = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    net.minecraft.core.BlockPos.containing(p.getX() + look.x * 14, 0, p.getZ() + look.z * 14));
            var m = com.groid.cinematics.lore.helvar.army.Units.unit(level, "standard", at, java.util.UUID.randomUUID());
            if (m == null) return 0;
            m.getPersistentData().putString("GroidCamp", m.getUUID().toString());          // a camp's, before it joins (Abilities#joined)
            level.addFreshEntity(m);
            com.groid.cinematics.lore.helvar.army.Camps.plantNow(level, m);
            return 1;
        }));
        root.then(host);
        // the Entered: /groidlore clone enter | hunt | call | free  (on yourself: your gear as it is now)
        var clone = Commands.literal("clone");
        clone.then(Commands.literal("enter").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            com.groid.cinematics.lore.helvar.clone.Ledger.enter(p);
            return 1;
        }));
        clone.then(Commands.literal("hunt").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            if (!com.groid.cinematics.lore.helvar.clone.Ledger.huntNow(p)) c.getSource().sendFailure(Component.literal("Not entered (use 'enter'), or no wild ground near."));
            return 1;
        }));
        clone.then(Commands.literal("call").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            var level = p.serverLevel();
            var look = p.getLookAngle();
            var at = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    net.minecraft.core.BlockPos.containing(p.getX() + look.x * 10, 0, p.getZ() + look.z * 10));
            var std = com.groid.cinematics.lore.helvar.army.Units.unit(level, "standard", at, java.util.UUID.randomUUID());
            if (std == null || !com.groid.cinematics.lore.helvar.clone.Ledger.call(level, std, p, true)) {
                c.getSource().sendFailure(Component.literal("Nothing to read: no name in the ledger (use 'enter')."));
                return 0;
            }
            return 1;
        }));
        clone.then(Commands.literal("free").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            return com.groid.cinematics.lore.helvar.clone.Ledger.free(p.getServer(), p.getUUID()) ? 1 : 0;
        }));
        root.then(clone);
        // After the Enforcer (docs/post_enforcer.md): Regard, the Eye (with its settings, live), the dawn ledger, a dream, a Herald, the King
        var regard = Commands.literal("regard");
        regard.then(Commands.literal("on").executes(c -> {
            com.groid.cinematics.lore.helvar.eye.Regard.set(c.getSource().getServer(), true);
            c.getSource().sendSuccess(() -> Component.literal("Helvar's Regard is ON."), true);
            return 1;
        }));
        regard.then(Commands.literal("off").executes(c -> {
            com.groid.cinematics.lore.helvar.eye.Regard.set(c.getSource().getServer(), false);
            c.getSource().sendSuccess(() -> Component.literal("Helvar's Regard is OFF."), true);
            return 1;
        }));
        regard.then(Commands.literal("status").executes(c -> {
            boolean on = com.groid.cinematics.lore.helvar.eye.Regard.on(c.getSource().getServer());
            c.getSource().sendSuccess(() -> Component.literal("Regard " + (on ? "ON" : "off") + (com.groid.cinematics.CineConfig.REGARD_REQUIRED.get() ? "" : " (not required: the post-Enforcer mechanics run anyway)") + "."), false);
            return 1;
        }));
        root.then(regard);
        var eye = Commands.literal("eye");
        eye.then(Commands.literal("start").executes(c -> {
            boolean ok = com.groid.cinematics.lore.helvar.eye.Eye.start(c.getSource().getServer());
            if (!ok) c.getSource().sendFailure(Component.literal("The Eye is already open."));
            return ok ? 1 : 0;
        }));
        eye.then(Commands.literal("end").executes(c -> {
            com.groid.cinematics.lore.helvar.eye.Eye.end(c.getSource().getServer());
            return 1;
        }));
        eye.then(Commands.literal("status").executes(c -> {
            String msg = com.groid.cinematics.lore.helvar.eye.Eye.status(c.getSource().getServer());
            c.getSource().sendSuccess(() -> Component.literal(msg), false);
            return 1;
        }));
        eye.then(Commands.literal("config").executes(c -> {
            c.getSource().sendSuccess(() -> Component.literal("Eye: enabled " + com.groid.cinematics.CineConfig.EYE_ENABLED.get() + ", chance " + com.groid.cinematics.CineConfig.EYE_CHANCE.get()
                    + " a night, open " + com.groid.cinematics.CineConfig.EYE_SECONDS.get() + " s, heat every " + com.groid.cinematics.CineConfig.EYE_HEAT_TICKS.get() + " ticks, cover "
                    + com.groid.cinematics.CineConfig.EYE_COVER.get() + " blocks, banner every " + com.groid.cinematics.CineConfig.EYE_BANNER_SECONDS.get() + " s, hound every "
                    + com.groid.cinematics.CineConfig.EYE_HOUND_SECONDS.get() + " s, regard required " + com.groid.cinematics.CineConfig.REGARD_REQUIRED.get()), false);
            return 1;
        }));
        eye.then(Commands.literal("enabled").then(Commands.argument("value", com.mojang.brigadier.arguments.BoolArgumentType.bool()).executes(c -> {
            var v = com.mojang.brigadier.arguments.BoolArgumentType.getBool(c, "value");
            com.groid.cinematics.CineConfig.EYE_ENABLED.set(v);
            com.groid.cinematics.CineConfig.EYE_ENABLED.save();
            c.getSource().sendSuccess(() -> Component.literal("The Eye is " + (v ? "enabled." : "disabled.")), true);
            return 1;
        })));
        eye.then(Commands.literal("regardrequired").then(Commands.argument("value", com.mojang.brigadier.arguments.BoolArgumentType.bool()).executes(c -> {
            var v = com.mojang.brigadier.arguments.BoolArgumentType.getBool(c, "value");
            com.groid.cinematics.CineConfig.REGARD_REQUIRED.set(v);
            com.groid.cinematics.CineConfig.REGARD_REQUIRED.save();
            c.getSource().sendSuccess(() -> Component.literal("The post-Enforcer mechanics " + (v ? "need Regard." : "no longer need Regard.")), true);
            return 1;
        })));
        eye.then(Commands.literal("chance").then(Commands.argument("value", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(0, 1)).executes(c -> {
            double v = com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c, "value");
            com.groid.cinematics.CineConfig.EYE_CHANCE.set(v);
            com.groid.cinematics.CineConfig.EYE_CHANCE.save();
            c.getSource().sendSuccess(() -> Component.literal("The Eye opens on " + v + " of nights."), true);
            return 1;
        })));
        eye.then(eyeInt("seconds", 20, 3600, com.groid.cinematics.CineConfig.EYE_SECONDS, "Seconds the Eye stays open"));
        eye.then(eyeInt("heat", 1, 1200, com.groid.cinematics.CineConfig.EYE_HEAT_TICKS, "Ticks per heat while seen"));
        eye.then(eyeInt("cover", 1, 16, com.groid.cinematics.CineConfig.EYE_COVER, "Solid blocks overhead needed to hide"));
        eye.then(eyeInt("banners", 0, 3600, com.groid.cinematics.CineConfig.EYE_BANNER_SECONDS, "Seconds between banner-bearers (0 off)"));
        eye.then(eyeInt("hounds", 0, 3600, com.groid.cinematics.CineConfig.EYE_HOUND_SECONDS, "Seconds between scent-hounds (0 off)"));
        root.then(eye);
        root.then(Commands.literal("dawn").executes(c -> {
            var d = com.groid.cinematics.lore.helvar.eye.Dawn.data(c.getSource().getServer());
            com.groid.cinematics.lore.helvar.eye.Dawn.show(c.getSource().getServer(), Math.max(d.kept, 13));
            return 1;
        }));
        root.then(Commands.literal("dream").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            CineNetwork.send(p, new CineNetwork.LedgerDream(p.getGameProfile().getName()));
            return 1;
        }));
        root.then(Commands.literal("king").executes(c -> {
            if (!com.groid.cinematics.lore.helvar.eye.KingStirs.stir(c.getSource().getServer())) {
                c.getSource().sendFailure(Component.literal("No one is in the Nether to feel it (go there, or use /groidlore kingtest)."));
                return 0;
            }
            return 1;
        }));
        root.then(Commands.literal("kingtest").executes(c -> {
            CineNetwork.send(c.getSource().getPlayerOrException(), new CineNetwork.KingStir(com.groid.cinematics.lore.helvar.eye.KingStirs.DURATION));
            return 1;
        }));
        root.then(Commands.literal("herald").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            var level = p.serverLevel();
            var bell = com.groid.cinematics.lore.helvar.army.HostDirector.village(level, p.blockPosition(), 200);
            if (bell == null) bell = p.blockPosition();                      // no village near: it reads at your feet
            if (com.groid.cinematics.lore.helvar.eye.Herald.send(level, bell, p) == null) {
                c.getSource().sendFailure(Component.literal("No ground for a Herald, one is already on its way there, or GeckoLib is missing."));
                return 0;
            }
            return 1;
        }));
        root.then(Commands.literal("edict").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            p.getInventory().add(com.groid.cinematics.lore.helvar.eye.Herald.edict());
            return 1;
        }));
        e.getDispatcher().register(root);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> eyeInt(String name, int lo, int hi, net.minecraftforge.common.ForgeConfigSpec.IntValue cfg, String what) {
        return Commands.literal(name).then(Commands.argument("value", com.mojang.brigadier.arguments.IntegerArgumentType.integer(lo, hi)).executes(c -> {
            int v = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "value");
            cfg.set(v);
            cfg.save();
            c.getSource().sendSuccess(() -> Component.literal(what + ": " + v), true);
            return 1;
        }));
    }

    private static net.minecraft.world.level.block.state.BlockState set(net.minecraft.world.level.block.state.BlockState s, String name, boolean v) {
        return s.getBlock().getStateDefinition().getProperty(name) instanceof net.minecraft.world.level.block.state.properties.BooleanProperty b ? s.setValue(b, v) : s;
    }
}
