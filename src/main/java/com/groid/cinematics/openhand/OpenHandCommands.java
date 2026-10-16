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
 * its Hierophant: plant, skip ahead, break a seal, grow, end).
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

    public static LiteralArgumentBuilder<CommandSourceStack> altar() {
        var root = Commands.literal("altar");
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
