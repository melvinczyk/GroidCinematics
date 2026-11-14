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
        root.then(Commands.literal("end").executes(c -> say(c.getSource(), "Altars ended: " + Calling.clear(c.getSource().getServer()) + ".")));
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

}
