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
        root.then(Commands.literal("ledger").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            CineNetwork.send(p, new CineNetwork.LedgerWrite(EntityType.ZOMBIE.getDescriptionId(), 0, false));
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
        root.then(Commands.literal("rogue").executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException();
            if (!RogueSummon.summon(p.serverLevel(), p)) c.getSource().sendFailure(Component.literal("No room to rise nearby."));
            return 1;
        }));
        e.getDispatcher().register(root);
    }
}
