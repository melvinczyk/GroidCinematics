package com.groid.cinematics.helvar;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.helvar.army.Camps;
import com.groid.cinematics.helvar.army.Fetching;
import com.groid.cinematics.helvar.army.HostDirector;
import com.groid.cinematics.helvar.army.Hounds;
import com.groid.cinematics.helvar.army.SoulRiders;
import com.groid.cinematics.helvar.army.Units;
import com.groid.cinematics.helvar.clone.Ledger;
import com.groid.cinematics.helvar.eye.Dawn;
import com.groid.cinematics.helvar.eye.Eye;
import com.groid.cinematics.helvar.eye.Herald;
import com.groid.cinematics.helvar.eye.KingStirs;
import com.groid.cinematics.helvar.eye.Regard;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.UUID;
import java.util.function.BiPredicate;

/**
 * {@code /groid helvar} and {@code /groid world} (operators): try Helvar's world-lore touches without waiting for them.
 * {@code helvar} is his voice and his bodies (host, riders, envoys, the Entered); {@code world} is the events that run on their own
 * (Regard, the Eye and its settings, the Fetching, the dawn ledger, the King).
 */
public final class HelvarTestCommands {
    private HelvarTestCommands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> helvar() {
        var root = Commands.literal("helvar");
        root.then(Commands.literal("face").executes(c -> {
            CineNetwork.send(player(c), new CineNetwork.HelvarSpeak("c_start1", "c_laugh1", true));
            return 1;
        }));
        var say = Commands.literal("say");
        for (HelvarVoice.Kind k : HelvarVoice.Kind.values())
            say.then(Commands.literal(k.name().toLowerCase()).executes(c -> {
                ServerPlayer p = player(c);
                HelvarVoice.speak(p.serverLevel(), p.blockPosition(), p, k);
                return 1;
            }));
        root.then(say);
        root.then(Commands.literal("heat").then(Commands.argument("amount", IntegerArgumentType.integer(0, 400)).executes(c -> {
            player(c).getPersistentData().putInt(SoulRiders.HEAT, IntegerArgumentType.getInteger(c, "amount"));
            return 1;
        })));
        root.then(Commands.literal("ledger").executes(c -> {
            ServerPlayer p = player(c);
            CineNetwork.send(p, new CineNetwork.LedgerWrite(EntityType.ZOMBIE.getDescriptionId(), p.getX() + p.getLookAngle().x * 4, p.getY(), p.getZ() + p.getLookAngle().z * 4, CineNetwork.LedgerWrite.KEPT));
            return 1;
        }));
        root.then(Commands.literal("dream").executes(c -> {
            ServerPlayer p = player(c);
            CineNetwork.send(p, new CineNetwork.LedgerDream(p.getGameProfile().getName()));
            return 1;
        }));
        root.then(Commands.literal("banner").executes(c -> {
            ServerPlayer p = player(c);
            Mob m = (Mob) EntityType.ZOMBIE.create(p.serverLevel());
            var look = p.getLookAngle();
            m.moveTo(p.getX() + look.x * 5, p.getY(), p.getZ() + look.z * 5, p.getYRot() + 180, 0);
            m.finalizeSpawn(p.serverLevel(), p.serverLevel().getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.COMMAND, null, null);
            Bearers.raise(m);
            p.serverLevel().addFreshEntity(m);
            return 1;
        }));
        root.then(Commands.literal("rogue").executes(c -> {
            ServerPlayer p = player(c);
            if (!RogueSummon.summon(p.serverLevel(), p)) {
                c.getSource().sendFailure(Component.literal("No room to rise nearby."));
                return 0;
            }
            // turn to face it
            double dx = RogueSummon.last.getX() - p.getX(), dz = RogueSummon.last.getZ() - p.getZ();
            p.connection.teleport(p.getX(), p.getY(), p.getZ(), (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90), 12F);
            return 1;
        }));
        root.then(Commands.literal("brand").executes(c -> {       // the last envoy keeps four pieces of your soul (see Brand)
            ServerPlayer p = player(c);
            if (RogueSummon.last == null || !RogueSummon.last.isAlive()) return 0;
            for (int i = 0; i < 4; i++) Brand.strike(p, RogueSummon.last);
            return 1;
        }));
        root.then(Commands.literal("hound").executes(c -> {
            ServerPlayer p = player(c);
            return Hounds.spawn(p.serverLevel(), p, 7, 10, 20L * 90, false, true) != null ? 1 : 0;
        }));
        root.then(Commands.literal("herald").executes(c -> {
            ServerPlayer p = player(c);
            var level = p.serverLevel();
            var bell = HostDirector.village(level, p.blockPosition(), 200);
            if (bell == null) bell = p.blockPosition();                      // no village near: it reads at your feet
            if (Herald.send(level, bell, p) == null) {
                c.getSource().sendFailure(Component.literal("No ground for a Herald, one is already on its way there, or GeckoLib is missing."));
                return 0;
            }
            return 1;
        }));
        root.then(Commands.literal("edict").executes(c -> {
            player(c).getInventory().add(Herald.edict());
            return 1;
        }));
        // the riders: /groid helvar rider soul [near|far] | pale [near] | knight | omen
        var rider = Commands.literal("rider");
        rider.then(Commands.literal("soul").executes(c -> spawned(c, SoulRiders::hunt, "rider"))
                .then(Commands.literal("near").executes(c -> spawned(c, SoulRiders::huntNear, "rider")))
                .then(Commands.literal("far").executes(c -> spawned(c, SoulRiders::huntFar, "rider"))));
        rider.then(Commands.literal("pale").executes(c -> spawned(c, SoulRiders::huntPale, "rider"))
                .then(Commands.literal("near").executes(c -> spawned(c, SoulRiders::huntPaleNear, "rider"))));
        rider.then(Commands.literal("knight").executes(c -> spawned(c, SoulRiders::spawnKnight, "knight")));
        rider.then(Commands.literal("omen").executes(c -> {
            CineNetwork.send(player(c), new CineNetwork.PaleOmen(1F));
            return 1;
        }));
        root.then(rider);
        // a Treacherous Candle (Jaden's Nether Expansion) three blocks ahead, walked through its beats by hand: place, lit, done, lost
        var candle = Commands.literal("candle");
        for (String step : new String[]{"place", "lit", "done", "lost"})
            candle.then(Commands.literal(step).executes(c -> candle(c, step)));
        root.then(candle);
        root.then(host());
        root.then(entered());
        return root;
    }

    public static LiteralArgumentBuilder<CommandSourceStack> world() {
        var root = Commands.literal("world");
        // After the Enforcer (docs/post_enforcer.md): Regard, the Eye (with its settings, live), the dawn ledger, the King
        var regard = Commands.literal("regard");
        regard.then(Commands.literal("on").executes(c -> {
            Regard.set(c.getSource().getServer(), true);
            c.getSource().sendSuccess(() -> Component.literal("Helvar's Regard is ON."), true);
            return 1;
        }));
        regard.then(Commands.literal("off").executes(c -> {
            Regard.set(c.getSource().getServer(), false);
            c.getSource().sendSuccess(() -> Component.literal("Helvar's Regard is OFF."), true);
            return 1;
        }));
        regard.then(Commands.literal("status").executes(c -> {
            boolean on = Regard.on(c.getSource().getServer());
            c.getSource().sendSuccess(() -> Component.literal("Regard " + (on ? "ON" : "off") + (CineConfig.REGARD_REQUIRED.get() ? "" : " (not required: the post-Enforcer mechanics run anyway)") + "."), false);
            return 1;
        }));
        root.then(regard);
        root.then(eye());
        root.then(com.groid.cinematics.openhand.OpenHandCommands.hand());
        root.then(com.groid.cinematics.openhand.OpenHandCommands.calling());
        root.then(com.groid.cinematics.openhand.OpenHandCommands.paimon());
        var fetching = Commands.literal("fetching");
        fetching.then(Commands.literal("start").executes(c -> Fetching.start(c.getSource().getServer()) ? 1 : 0));
        fetching.then(Commands.literal("end").executes(c -> {
            Fetching.end(c.getSource().getServer(), false);
            return 1;
        }));
        fetching.then(Commands.literal("status").executes(c -> {
            var d = Fetching.data(c.getSource().getServer());
            c.getSource().sendSuccess(() -> Component.literal("Fetching " + (d.active ? "ACTIVE" : "quiet") + ", " + d.kills + " hounds slain, began at tick " + d.startedAt), false);
            return 1;
        }));
        root.then(fetching);
        root.then(Commands.literal("dawn").executes(c -> {
            var d = Dawn.data(c.getSource().getServer());
            Dawn.show(c.getSource().getServer(), Math.max(d.kept, 13));
            return 1;
        }));
        root.then(Commands.literal("king").executes(c -> {
            if (!KingStirs.stir(c.getSource().getServer())) {
                c.getSource().sendFailure(Component.literal("No one is in the Nether to feel it (go there, or use /groid world king preview)."));
                return 0;
            }
            return 1;
        }).then(Commands.literal("preview").executes(c -> {          // only your own screen shakes, wherever you are
            CineNetwork.send(player(c), new CineNetwork.KingStir(KingStirs.DURATION));
            return 1;
        })));
        return root;
    }

    /** Helvar's host: the whole army ahead of you at once (any tier), the horn from afar, a camp planted where you look, or one unit. */
    private static LiteralArgumentBuilder<CommandSourceStack> host() {
        var host = Commands.literal("host");
        host.then(Commands.literal("spawn").executes(c -> {
            ServerPlayer p = player(c);
            HostDirector.spawnNow(p.serverLevel(), p, 62, p.getYRot() + 90);
            return 1;
        }).then(Commands.argument("tier", IntegerArgumentType.integer(1, 4)).executes(c -> {
            ServerPlayer p = player(c);
            HostDirector.spawnNow(p.serverLevel(), p, 62, p.getYRot() + 90, IntegerArgumentType.getInteger(c, "tier"));
            return 1;
        })));
        host.then(Commands.literal("warn").executes(c -> {
            ServerPlayer p = player(c);
            HostDirector.muster(p.serverLevel(), p, null);
            return 1;
        }));
        var unit = Commands.literal("unit");
        for (String kind : new String[]{"legionary", "archer", "standard", "drummer", "binder", "clerk", "cav", "zombie", "mutant", "charred",
                "revenant", "ossuary", "mknight", "beast", "bearer", "banner"}) {
            unit.then(Commands.literal(kind).executes(c -> {
                ServerPlayer p = player(c);
                var level = p.serverLevel();
                var m = Units.unit(level, kind, ahead(p, 9), UUID.randomUUID());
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
            ServerPlayer p = player(c);
            var level = p.serverLevel();
            var m = Units.unit(level, "standard", ahead(p, 14), UUID.randomUUID());
            if (m == null) return 0;
            m.getPersistentData().putString("GroidCamp", m.getUUID().toString());          // a camp's, before it joins (Abilities#joined)
            level.addFreshEntity(m);
            Camps.plantNow(level, m);
            return 1;
        }));
        return host;
    }

    /** The Entered: enter | hunt | call | free (on yourself: your gear as it is now). */
    private static LiteralArgumentBuilder<CommandSourceStack> entered() {
        var clone = Commands.literal("clone");
        clone.then(Commands.literal("enter").executes(c -> {
            Ledger.enter(player(c));
            return 1;
        }));
        clone.then(Commands.literal("hunt").executes(c -> {
            if (!Ledger.huntNow(player(c))) c.getSource().sendFailure(Component.literal("Not entered (use 'enter'), or no wild ground near."));
            return 1;
        }));
        clone.then(Commands.literal("call").executes(c -> {
            ServerPlayer p = player(c);
            var level = p.serverLevel();
            var std = Units.unit(level, "standard", ahead(p, 10), UUID.randomUUID());
            if (std == null || !Ledger.call(level, std, p, true)) {
                c.getSource().sendFailure(Component.literal("Nothing to read: no name in the ledger (use 'enter')."));
                return 0;
            }
            return 1;
        }));
        clone.then(Commands.literal("free").executes(c -> {
            ServerPlayer p = player(c);
            return Ledger.free(p.getServer(), p.getUUID()) ? 1 : 0;
        }));
        return clone;
    }

    /** The Eye: start, end, status, and its settings (saved to the common config, live). */
    private static LiteralArgumentBuilder<CommandSourceStack> eye() {
        var eye = Commands.literal("eye");
        eye.then(Commands.literal("start").executes(c -> {
            boolean ok = Eye.start(c.getSource().getServer());
            if (!ok) c.getSource().sendFailure(Component.literal("The Eye is already open."));
            return ok ? 1 : 0;
        }));
        eye.then(Commands.literal("end").executes(c -> {
            Eye.end(c.getSource().getServer());
            return 1;
        }));
        eye.then(Commands.literal("status").executes(c -> {
            String msg = Eye.status(c.getSource().getServer());
            c.getSource().sendSuccess(() -> Component.literal(msg), false);
            return 1;
        }));
        eye.then(Commands.literal("config").executes(c -> {
            c.getSource().sendSuccess(() -> Component.literal("Eye: enabled " + CineConfig.EYE_ENABLED.get() + ", chance " + CineConfig.EYE_CHANCE.get()
                    + " a night, open " + CineConfig.EYE_SECONDS.get() + " s, heat every " + CineConfig.EYE_HEAT_TICKS.get() + " ticks, cover "
                    + CineConfig.EYE_COVER.get() + " blocks, banner every " + CineConfig.EYE_BANNER_SECONDS.get() + " s, hound every "
                    + CineConfig.EYE_HOUND_SECONDS.get() + " s, regard required " + CineConfig.REGARD_REQUIRED.get()), false);
            return 1;
        }));
        eye.then(Commands.literal("enabled").then(Commands.argument("value", BoolArgumentType.bool()).executes(c -> {
            var v = BoolArgumentType.getBool(c, "value");
            CineConfig.EYE_ENABLED.set(v);
            CineConfig.EYE_ENABLED.save();
            c.getSource().sendSuccess(() -> Component.literal("The Eye is " + (v ? "enabled." : "disabled.")), true);
            return 1;
        })));
        eye.then(Commands.literal("regardrequired").then(Commands.argument("value", BoolArgumentType.bool()).executes(c -> {
            var v = BoolArgumentType.getBool(c, "value");
            CineConfig.REGARD_REQUIRED.set(v);
            CineConfig.REGARD_REQUIRED.save();
            c.getSource().sendSuccess(() -> Component.literal("The post-Enforcer mechanics " + (v ? "need Regard." : "no longer need Regard.")), true);
            return 1;
        })));
        eye.then(Commands.literal("chance").then(Commands.argument("value", DoubleArgumentType.doubleArg(0, 1)).executes(c -> {
            double v = DoubleArgumentType.getDouble(c, "value");
            CineConfig.EYE_CHANCE.set(v);
            CineConfig.EYE_CHANCE.save();
            c.getSource().sendSuccess(() -> Component.literal("The Eye opens on " + v + " of nights."), true);
            return 1;
        })));
        eye.then(eyeInt("seconds", 20, 3600, CineConfig.EYE_SECONDS, "Seconds the Eye stays open"));
        eye.then(eyeInt("heat", 1, 1200, CineConfig.EYE_HEAT_TICKS, "Ticks per heat while seen"));
        eye.then(eyeInt("cover", 1, 16, CineConfig.EYE_COVER, "Solid blocks overhead needed to hide"));
        eye.then(eyeInt("banners", 0, 3600, CineConfig.EYE_BANNER_SECONDS, "Seconds between banner-bearers (0 off)"));
        eye.then(eyeInt("hounds", 0, 3600, CineConfig.EYE_HOUND_SECONDS, "Seconds between scent-hounds (0 off)"));
        return eye;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> eyeInt(String name, int lo, int hi, ForgeConfigSpec.IntValue cfg, String what) {
        return Commands.literal(name).then(Commands.argument("value", IntegerArgumentType.integer(lo, hi)).executes(c -> {
            int v = IntegerArgumentType.getInteger(c, "value");
            cfg.set(v);
            cfg.save();
            c.getSource().sendSuccess(() -> Component.literal(what + ": " + v), true);
            return 1;
        }));
    }

    private static int candle(CommandContext<CommandSourceStack> c, String step) throws CommandSyntaxException {
        ServerPlayer p = player(c);
        var level = p.serverLevel();
        var look = p.getLookAngle();
        var pos = BlockPos.containing(p.getX() + look.x * 3, p.getY(), p.getZ() + look.z * 3);
        var block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("netherexp", "treacherous_candle"));
        if (block == null || block == Blocks.AIR) {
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
        SanctumWatcher.track(level, pos, p);
        return 1;
    }

    /** A rider or knight sent at the player; a failure says why. */
    private static int spawned(CommandContext<CommandSourceStack> c, BiPredicate<ServerLevel, ServerPlayer> spawn, String what) throws CommandSyntaxException {
        ServerPlayer p = player(c);
        if (!spawn.test(p.serverLevel(), p)) {
            c.getSource().sendFailure(Component.literal("No ground for a " + what + " (or GeckoLib is missing)."));
            return 0;
        }
        return 1;
    }

    private static ServerPlayer player(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        return c.getSource().getPlayerOrException();
    }

    /** The ground {@code blocks} ahead of where the player looks. */
    private static BlockPos ahead(ServerPlayer p, double blocks) {
        var look = p.getLookAngle();
        return p.serverLevel().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(p.getX() + look.x * blocks, 0, p.getZ() + look.z * blocks));
    }

    private static BlockState set(BlockState s, String name, boolean v) {
        return s.getBlock().getStateDefinition().getProperty(name) instanceof BooleanProperty b ? s.setValue(b, v) : s;
    }
}
