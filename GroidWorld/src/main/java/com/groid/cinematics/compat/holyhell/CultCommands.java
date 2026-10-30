package com.groid.cinematics.compat.holyhell;

import com.groid.cinematics.openhand.OpenHandCommands;
import com.groid.cinematics.openhand.calling.Calling;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.RegistryObject;

import java.util.Map;
import java.util.UUID;

/**
 * Operator tests for the cult's HolyHell bodies, under {@code /groid altar}: {@code cult <body>} (one rises 6 blocks before you, of the nearest altar if there is one),
 * {@code veil} (each altar's veil), {@code raid} (the nearest altar's raid sets out now), {@code sacrifice} (the nearest altar has one).
 */
final class CultCommands {
    private CultCommands() {}

    private static int say(CommandSourceStack s, String m) {
        s.sendSuccess(() -> Component.literal(m), false);
        return 1;
    }

    static void init() {
        OpenHandCommands.extraAltar = CultCommands::add;
    }

    private static Calling.Altar nearest(ServerPlayer p) {
        Calling.Altar best = null;
        for (Calling.Altar a : Calling.living(p.getServer()))
            if (best == null || a.pos().distSqr(p.blockPosition()) < best.pos().distSqr(p.blockPosition())) best = a;
        return best;
    }

    private static void add(LiteralArgumentBuilder<CommandSourceStack> altar) {
        var cult = Commands.literal("cult");
        Map<String, RegistryObject<? extends EntityType<? extends Mob>>> bodies = Map.of("seraph", HolyHellCompat.SERAPH, "zealot", HolyHellCompat.ZEALOT,
                "offering", HolyHellCompat.OFFERING, "veilkeeper", HolyHellCompat.VEILKEEPER, "penitent", HolyHellCompat.PENITENT);
        bodies.forEach((k, type) -> cult.then(Commands.literal(k).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            Calling.Altar a = nearest(p);
            UUID site = a == null || a.pos().distSqr(p.blockPosition()) > 300 * 300 ? null : a.id();
            Vec3 look = p.getLookAngle().multiply(1, 0, 1).normalize().scale(6);
            @SuppressWarnings({"unchecked", "rawtypes"})
            Mob m = Region.spawn(p.serverLevel(), (RegistryObject) type, p.position().add(look).add(0, k.equals("seraph") || k.equals("offering") || k.equals("veilkeeper") ? 5 : 0, 0), site, "dev");
            if (m instanceof Seraph s) s.post(p.position());
            if (m instanceof Offering o) o.post(p.position());
            if (m instanceof Veilkeeper v) v.hold(m.position(), 0, null);
            return say(c.getSource(), m == null ? k + " could not rise here." : k + " rises" + (site == null ? "." : " (of the altar at " + a.pos().toShortString() + ")."));
        })));
        altar.then(cult);
        altar.then(Commands.literal("veil").executes(c -> {
            for (String l : Veil.status(c.getSource().getServer().overworld())) say(c.getSource(), l);
            return 1;
        }));
        altar.then(Commands.literal("raid").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            Calling.Altar a = nearest(p);
            if (a == null) return say(c.getSource(), "No altar stands.");
            var goal = Region.objective(p.serverLevel(), a.pos());
            if (goal == null) return say(c.getSource(), "No player base or bed within 400 blocks of the altar.");
            return say(c.getSource(), Region.raid(p.serverLevel(), a) ? "A raid sets out on " + goal.toShortString() + "." : "No raid: nobody within 96 of " + goal.toShortString() + ", or its ground is not loaded.");
        }));
        altar.then(Commands.literal("halve").executes(c -> {                    // what the altar called, to just under half (past its caps): its shell
            ServerPlayer p = c.getSource().getPlayerOrException();
            for (var e : p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, p.getBoundingBox().inflate(96),
                    e -> e.isAlive() && e.getPersistentData().hasUUID(Calling.BOSS_TAG))) {
                com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> e.setHealth(e.getMaxHealth() * 0.45F));
                return say(c.getSource(), e.getName().getString() + " is brought below half.");
            }
            return say(c.getSource(), "Nothing an altar called within 96.");
        }));
        altar.then(Commands.literal("sacrifice").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            Calling.Altar a = nearest(p);
            if (a == null) return say(c.getSource(), "No altar stands.");
            Calling.sacrifice(p.serverLevel(), a.id(), Vec3.atBottomCenterOf(a.pos()).add(0, 2, 0));
            return say(c.getSource(), "The altar has its sacrifice (" + Calling.tithe(p.getServer(), a.id()) + " in all).");
        }));
    }
}
