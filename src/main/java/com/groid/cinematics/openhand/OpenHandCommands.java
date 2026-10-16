package com.groid.cinematics.openhand;

import com.groid.cinematics.compat.azazel.AzazelLedger;
import com.groid.cinematics.openhand.calling.Calling;
import com.groid.cinematics.openhand.mob.OccultMob;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;

/**
 * Operator tests for the Age of the Open Hand, under {@code /groid world}: {@code hand} (the stage, and a switch to set Helvar gone) and {@code calling} (the altar and
 * its Hierophant: plant, skip ahead, break a seal, grow, end).
 */
public final class OpenHandCommands {
    private OpenHandCommands() {}

    private static int say(CommandSourceStack s, String m) {
        s.sendSuccess(() -> Component.literal(m), true);
        return 1;
    }

    public static LiteralArgumentBuilder<CommandSourceStack> hand() {
        var root = Commands.literal("hand");
        root.then(Commands.literal("status").executes(c -> say(c.getSource(), "Stage " + OpenHand.stage(c.getSource().getServer())
                + " (0 Helvar reigns, 1 the Closed Door, 2 the Gilding, 3 the Hand Opens). Helvar gone: " + OpenHand.helvarGone(c.getSource().getServer()))));
        root.then(Commands.literal("helvar").then(Commands.literal("gone").executes(c -> {
            OpenHand.helvarEntered(c.getSource().getServer());
            return say(c.getSource(), "Helvar is dead to the world (flag helvar_entered).");
        })).then(Commands.literal("reigns").executes(c -> {
            AzazelLedger.clear(c.getSource().getServer(), AzazelLedger.HELVAR_ENTERED);
            return say(c.getSource(), "Helvar reigns again (flag cleared).");
        })));
        return root;
    }

    /** {@code /groid world paimon}: raise the True Paimon or an Echo before you, break him to ash, rebirth him, his state. */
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
        var move = Commands.literal("move");
        for (String w : com.groid.cinematics.openhand.paimon.Paimon.WORKINGS)
            move.then(Commands.literal(w).executes(c -> {
                var p = c.getSource().getPlayerOrException();
                var box = p.getBoundingBox().inflate(64);
                var all = p.serverLevel().getEntitiesOfClass(com.groid.cinematics.openhand.paimon.Paimon.class, box);
                if (all.isEmpty()) return say(c.getSource(), "No Paimon within 64.");
                var m = all.get(0);
                // his own quarry, else the nearest villager (the autoshot's pen), else you
                var pen = p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class, m.getBoundingBox().inflate(48));
                pen.sort(java.util.Comparator.comparingDouble(m::distanceToSqr));
                net.minecraft.world.entity.LivingEntity t = m.getTarget() != null ? m.getTarget() : !pen.isEmpty() ? pen.get(0) : p;
                return say(c.getSource(), m.perform(w, t) ? "Paimon: " + w + "." : "Unknown working.");
            }));
        root.then(move);
        root.then(Commands.literal("phase").then(Commands.argument("n", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 3)).executes(c -> {
            var p = c.getSource().getPlayerOrException();
            var all = p.serverLevel().getEntitiesOfClass(com.groid.cinematics.openhand.paimon.Paimon.class, p.getBoundingBox().inflate(64));
            all.forEach(m -> m.forcePhase(com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n")));
            return say(c.getSource(), all.size() + " Paimon set to phase " + com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "n") + ".");
        })));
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

    public static LiteralArgumentBuilder<CommandSourceStack> calling() {
        var root = Commands.literal("calling");
        root.then(Commands.literal("status").executes(c -> {
            for (String l : Calling.status(c.getSource().getServer())) say(c.getSource(), l);
            return 1;
        }));
        root.then(Commands.literal("start").executes(c -> {
            var p = c.getSource().getPlayerOrException();
            Calling.plantHere(c.getSource().getServer().overworld(), p.blockPosition().offset(8, 0, 0));
            return say(c.getSource(), "An altar is planted beside you. The Gathering begins" + (Calling.enabled() ? "." : " (the Calling is not enabled: it will not call a Hierophant without Illage and Spillage)."));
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
        root.then(Commands.literal("seal").executes(c -> Calling.breakSeal(c.getSource().getServer()) ? say(c.getSource(), "A seal is broken.") : say(c.getSource(), "No seal stands.")));
        root.then(Commands.literal("grow").then(Commands.argument("radius", DoubleArgumentType.doubleArg(12, 120)).executes(c ->
                Calling.growTo(c.getSource().getServer(), DoubleArgumentType.getDouble(c, "radius")) ? say(c.getSource(), "The altar's ground is wider.") : say(c.getSource(), "No Hierophant stands."))));
        root.then(Commands.literal("end").executes(c -> say(c.getSource(), "Altars ended: " + Calling.clear(c.getSource().getServer()) + ".")));
        var mob = Commands.literal("mob");
        for (String k : new String[]{"occultore", "seeping", "weaver", "gilded_occultore", "believer", "bell_ringer"})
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
        return root;
    }
}
