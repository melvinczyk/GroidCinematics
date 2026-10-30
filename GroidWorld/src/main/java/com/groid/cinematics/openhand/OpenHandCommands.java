package com.groid.cinematics.openhand;

import com.groid.cinematics.compat.azazel.AzazelLedger;
import com.groid.cinematics.openhand.calling.Calling;
import com.groid.cinematics.openhand.mob.OccultMob;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;

/**
 * Operator tests for the Age of the Open Hand, under {@code /groid}: {@code age} (the stage, and an on/off switch for the post-Helvar age) and {@code altar} (the altar and
 * what it calls: plant, skip ahead, choose the rung, break a seal, grow, end).
 */
public final class OpenHandCommands {
    private OpenHandCommands() {}

    private static int say(CommandSourceStack s, String m) {
        s.sendSuccess(() -> Component.literal(m), true);
        return 1;
    }

    /** {@code /groid age [status] | on | off}: the post-Helvar age. {@code on} = Helvar is gone (his events stop), {@code off} = he reigns again. */
    public static LiteralArgumentBuilder<CommandSourceStack> age() {
        var root = Commands.literal("age");
        Command<CommandSourceStack> status = c -> say(c.getSource(), "Stage " + OpenHand.stage(c.getSource().getServer())
                + " (0 Helvar reigns, 1 the Closed Door, 2 the Gilding, 3 the Hand Opens). Helvar gone: " + OpenHand.helvarGone(c.getSource().getServer()));
        root.executes(status);
        root.then(Commands.literal("status").executes(status));
        root.then(Commands.literal("on").executes(c -> {
            OpenHand.helvarEntered(c.getSource().getServer());
            return say(c.getSource(), "Post-Helvar age ON: Helvar is dead to the world (flag helvar_entered).");
        }));
        root.then(Commands.literal("off").executes(c -> {
            AzazelLedger.clear(c.getSource().getServer(), AzazelLedger.HELVAR_ENTERED);
            return say(c.getSource(), "Post-Helvar age OFF: Helvar reigns again (flag cleared).");
        }));
        return root;
    }

    /** {@code /groid paimon}: raise the True Paimon or an Echo before you, break him to ash, rebirth him, his state. */
    public static LiteralArgumentBuilder<CommandSourceStack> paimon() {
        var root = Commands.literal("paimon");
        root.then(Commands.literal("status").executes(c -> {
            var server = c.getSource().getServer();
            return say(c.getSource(), !com.groid.cinematics.openhand.paimon.PaimonGate.exists() ? "Paimon is not registered (GeckoLib is needed) or switched off."
                    : "Paimon: " + (AzazelLedger.has(server, com.groid.cinematics.openhand.paimon.PaimonGate.ASH) ? "ash (the Mansion's door is open)" : "standing (he holds the Mansion's door)")
                    + (com.groid.cinematics.openhand.paimon.PaimonGate.open(server) ? "; the door is open to those past the Apex rule." : "; the door is shut."));
        }));
        for (String tier : new String[]{"true", "echo"})
            root.then(Commands.literal(tier).executes(c -> {
                var p = c.getSource().getPlayerOrException();
                var look = p.getLookAngle().multiply(1, 0, 1).normalize().scale(9);
                var m = com.groid.cinematics.openhand.paimon.PaimonGate.raise(p.serverLevel(), p.position().add(look), tier.equals("true"));
                return say(c.getSource(), m == null ? "Paimon is not registered." : (tier.equals("true") ? "The True Paimon" : "An Echo of Paimon") + " rises.");
            }));
        // his own workings by name (MoveId, the ported fight), at whatever he is fighting, else you
        var move = Commands.literal("move");
        for (var id : com.groid.cinematics.openhand.paimon.wop.combat.MoveId.values())
            move.then(Commands.literal(id.name().toLowerCase(java.util.Locale.ROOT)).executes(c -> {
                var p = c.getSource().getPlayerOrException();
                var all = p.serverLevel().getEntitiesOfClass(com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity.class, p.getBoundingBox().inflate(64));
                if (all.isEmpty()) return say(c.getSource(), "No Paimon within 64.");
                all.get(0).debugAttack(id);
                return say(c.getSource(), "Paimon: " + id.title + ".");
            }));
        root.then(move);
        // his scenes, played before you (the door and the rebirth raise him for them)
        var scene = Commands.literal("scene");
        for (String k : new String[]{"door", "rebirth", "ash"})
            scene.then(Commands.literal(k).executes(c -> {
                var p = c.getSource().getPlayerOrException();
                var at = p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(9));
                var m = com.groid.cinematics.openhand.paimon.PaimonGate.raise(p.serverLevel(), at, !k.equals("rebirth"));
                if (m == null) return say(c.getSource(), "Paimon is not registered.");
                switch (k) {
                    case "door" -> com.groid.cinematics.openhand.paimon.PaimonScenes.door(p.serverLevel(), m);
                    case "rebirth" -> com.groid.cinematics.openhand.paimon.PaimonScenes.rebirth(p.serverLevel(), m);
                    default -> {
                        m.held = com.groid.cinematics.openhand.paimon.PaimonScenes.ashLength();
                        m.heldAt = m.position();
                        com.groid.cinematics.openhand.paimon.PaimonScenes.ash(p.serverLevel(), m);
                    }
                }
                return say(c.getSource(), "Paimon: " + k + ".");
            }));
        root.then(scene);
        root.then(Commands.literal("phase").then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 2)).executes(c -> {
            var p = c.getSource().getPlayerOrException();
            var all = p.serverLevel().getEntitiesOfClass(com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity.class, p.getBoundingBox().inflate(64));
            int n = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n");
            all.forEach(m -> m.debugPhase(n));
            return say(c.getSource(), all.size() + " Paimon set to phase " + n + ".");
        })));
        // the last blow, as a player's: the True Paimon in his second phase goes to his Ash scene, and a Chariot he stood for comes after it
        root.then(Commands.literal("fell").executes(c -> {
            var p = c.getSource().getPlayerOrException();
            var all = p.serverLevel().getEntitiesOfClass(com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity.class, p.getBoundingBox().inflate(64),
                    com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity::isTruePaimon);
            if (all.isEmpty()) return say(c.getSource(), "No True Paimon within 64.");
            var m = all.get(0);
            m.held = 0;
            m.debugPhase(2);
            com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> m.setHealth(1F));   // the last blow, whole (the caps would hold it)
            m.die(p.damageSources().playerAttack(p));
            return say(c.getSource(), "Paimon is felled.");
        }));
        // his first fall, as a player's: the True Paimon in his first phase goes down, into his Apotheosis and his second shape
        root.then(Commands.literal("rise").executes(c -> {
            var p = c.getSource().getPlayerOrException();
            var all = p.serverLevel().getEntitiesOfClass(com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity.class, p.getBoundingBox().inflate(64),
                    com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity::isTruePaimon);
            if (all.isEmpty()) return say(c.getSource(), "No True Paimon within 64.");
            var m = all.get(0);
            m.held = 0;
            m.debugPhase(1);
            com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> m.setHealth(1F));
            m.die(p.damageSources().playerAttack(p));
            return say(c.getSource(), "Paimon falls, and rises.");
        }));
        root.then(Commands.literal("ash").executes(c -> {
            AzazelLedger.set(c.getSource().getServer(), com.groid.cinematics.openhand.paimon.PaimonGate.ASH);
            return say(c.getSource(), "Paimon is ash (flag paimon_ash).");
        }));
        root.then(Commands.literal("reborn").executes(c -> {
            com.groid.cinematics.openhand.paimon.PaimonGate.reborn(c.getSource().getServer());
            return say(c.getSource(), "Paimon is reborn (flag cleared, unless the Chariot has fallen).");
        }));
        return root;
    }

    public static LiteralArgumentBuilder<CommandSourceStack> altar() {
        var root = Commands.literal("altar");
        root.then(Commands.literal("status").executes(c -> {
            for (String l : Calling.status(c.getSource().getServer())) say(c.getSource(), l);
            return 1;
        }));
        root.then(Commands.literal("start").executes(c -> {
            var p = c.getSource().getPlayerOrException();
            Calling.plantHere(c.getSource().getServer().overworld(), p.blockPosition().offset(8, 0, 0));
            return say(c.getSource(), "An altar is planted beside you. The Gathering begins" + (Calling.enabled() ? "." : " (the Calling is not enabled: it is switched off, or GeckoLib is missing)."));
        }));
        root.then(Commands.literal("plant").executes(c -> {
            var at = Calling.plantNearPlayer(c.getSource().getServer().overworld());
            return at == null ? say(c.getSource(), "No suitable ground within 120 blocks of any player.") : say(c.getSource(), "An altar is planted at " + at.toShortString() + ".");
        }));
        root.then(Commands.literal("rite").executes(c -> Calling.toRite(c.getSource().getServer()) ? say(c.getSource(), "The Gathering is finished.") : say(c.getSource(), "No altar is gathering.")));
        root.then(Commands.literal("call").executes(c -> {
            if (Calling.toRite(c.getSource().getServer())) say(c.getSource(), "The Gathering is finished; run again in a second.");
            return Calling.riteAlmost(c.getSource().getServer()) ? say(c.getSource(), "The rite is three seconds from done.") : say(c.getSource(), "No altar is in its rite yet.");
        }));
        var rung = Commands.literal("rung");
        for (Calling.Rung r : Calling.Rung.values())
            rung.then(Commands.literal(r.name().toLowerCase(java.util.Locale.ROOT)).executes(c -> {
                int n = Calling.force(c.getSource().getServer(), r);
                return say(c.getSource(), n == 0 ? "No altar is gathering or in its rite." : "The rite will call " + r.label + " whatever its strength.");
            }));
        root.then(rung);
        root.then(Commands.literal("move").then(Commands.argument("working", com.mojang.brigadier.arguments.StringArgumentType.word())
                .suggests((c, b) -> {
                    for (String n : new String[]{"flaying", "rake", "rush", "steps", "through", "hook", "spin", "horizon", "snatch", "phantoms", "pounce", "unbinding",
                            "brand", "fall", "muster", "backhand", "charge", "splitter", "stomp", "crown", "kneel", "grasp", "starfall", "chains", "opens"}) b.suggest(n);
                    return b.buildFuture();
                })
                .executes(c -> {
                    String w = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "working");
                    var src = c.getSource();
                    var near = src.getLevel().getEntitiesOfClass(com.groid.cinematics.openhand.mob.LadderBoss.class, new net.minecraft.world.phys.AABB(src.getPosition(), src.getPosition()).inflate(64));
                    if (near.isEmpty()) return say(src, "Nothing of the altar's ladder within 64.");
                    var b = near.get(0);
                    return say(src, b.force(w) ? b.getName().getString() + " will use " + w + " next." : "Its workings: " + String.join(", ", b.workingNames()) + ".");
                })));
        root.then(Commands.literal("seal").executes(c -> Calling.breakSeal(c.getSource().getServer()) ? say(c.getSource(), "A seal is broken.") : say(c.getSource(), "No seal stands.")));
        root.then(Commands.literal("grow").then(Commands.argument("radius", DoubleArgumentType.doubleArg(12, 120)).executes(c ->
                Calling.growTo(c.getSource().getServer(), DoubleArgumentType.getDouble(c, "radius")) ? say(c.getSource(), "The altar's ground is wider.") : say(c.getSource(), "Nothing the altar called stands."))));
        root.then(Commands.literal("end").executes(c -> say(c.getSource(), "Altars ended: " + Calling.clear(c.getSource().getServer()) + ".")));
        var mob = Commands.literal("mob");
        for (String k : new String[]{"occultore", "seeping", "weaver", "gilded_occultore", "believer", "bell_ringer", "called_thing", "lord_of_gehinnom"})
            mob.then(Commands.literal(k).executes(c -> {
                var p = c.getSource().getPlayerOrException();
                EntityType<? extends OccultMob> t = HandMobs.byName(k);
                if (t == null) return say(c.getSource(), k + " is not registered (GeckoLib is needed).");
                OccultMob m = t.create(p.serverLevel());
                var look = p.getLookAngle().multiply(1, 0, 1).normalize().scale(6);
                m.moveTo(p.getX() + look.x, p.getY(), p.getZ() + look.z, p.getYRot() + 180, 0);
                m.finalizeSpawn(p.serverLevel(), p.serverLevel().getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.COMMAND, null, null);
                p.serverLevel().addFreshEntity(m);
                return say(c.getSource(), k + " rises.");
            }));
        root.then(mob);
        if (extraAltar != null) extraAltar.accept(root);
        return root;
    }

    /** More {@code /groid altar} subcommands from a compat (compat/holyhell: {@code cult}, {@code veil}, {@code raid}, {@code sacrifice}). */
    public static java.util.function.Consumer<LiteralArgumentBuilder<CommandSourceStack>> extraAltar;

    /** {@code /groid caravan start|status|end}: a caravan along a road past you (start: from 25 blocks one side of you to 25 the other). */
    public static LiteralArgumentBuilder<CommandSourceStack> caravan() {
        var root = Commands.literal("caravan");
        root.then(Commands.literal("start").executes(c -> {
            var p = c.getSource().getPlayerOrException();
            var side = p.getLookAngle().multiply(1, 0, 1).normalize().yRot((float) Math.PI / 2).scale(25);
            var ahead = p.getLookAngle().multiply(1, 0, 1).normalize().scale(10);
            com.groid.cinematics.openhand.caravan.Caravan.start(p.serverLevel(), p.position().add(ahead).add(side), p.position().add(ahead).subtract(side));
            return say(c.getSource(), com.groid.cinematics.openhand.caravan.Caravan.enabled() ? "A caravan's portal opens." : "A caravan's portal opens (caravans are off or Cult of Azazel is missing: its bodies may not come).");
        }));
        root.then(Commands.literal("status").executes(c -> {
            for (String l : com.groid.cinematics.openhand.caravan.Caravan.status(c.getSource().getServer())) say(c.getSource(), l);
            return 1;
        }));
        root.then(Commands.literal("end").executes(c -> say(c.getSource(), "Caravans ended: " + com.groid.cinematics.openhand.caravan.Caravan.clear(c.getSource().getServer()) + ".")));
        return root;
    }

    /** {@code /groid pilgrim}: a Pilgrim sets out near you for the nearest altar. */
    public static LiteralArgumentBuilder<CommandSourceStack> pilgrim() {
        return Commands.literal("pilgrim").executes(c -> {
            var p = c.getSource().getPlayerOrException();
            var altars = Calling.altars(c.getSource().getServer());
            if (altars.isEmpty()) return say(c.getSource(), "No altar stands.");
            return say(c.getSource(), AgeSigns.spawnPilgrim(p.serverLevel(), p.position(), altars.get(0)) ? "A Pilgrim sets out." : "No Pilgrim (Cult of Azazel missing, or no ground).");
        });
    }
}
