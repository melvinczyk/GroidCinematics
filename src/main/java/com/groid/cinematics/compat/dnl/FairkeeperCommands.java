package com.groid.cinematics.compat.dnl;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.hexnowloading.dungeonnowloading.entity.boss.FairkeeperSerpentCallerEntity;
import dev.hexnowloading.dungeonnowloading.registry.DNLEntityTypes;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/** {@code /groid boss fairkeepers start}: a Serpent Caller put down before you and woken as the Redstone Idol wakes it (dev). */
public final class FairkeeperCommands {
    private FairkeeperCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("fairkeepers")
                .then(Commands.literal("start").executes(ctx -> start(ctx.getSource()))));
    }

    private static int start(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer p = src.getPlayerOrException();
        ServerLevel level = p.serverLevel();
        FairkeeperSerpentCallerEntity caller = nearest(src);
        if (caller == null) {
            Vec3 at = p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(8));
            caller = DNLEntityTypes.FAIRKEEPER_SERPENT_CALLER.get().create(level);
            if (caller == null) return 0;
            // facing the player, the way its idol faces the door
            float yaw = (float) (Math.toDegrees(Math.atan2(p.getZ() - at.z, p.getX() - at.x)) - 90);
            caller.moveTo(at.x, p.getY(), at.z, yaw, 0);
            level.addFreshEntity(caller);
        }
        caller.startBossFight(ItemStack.EMPTY);
        src.sendSuccess(() -> Component.literal("Serpent Caller woken."), false);
        return 1;
    }

    static FairkeeperSerpentCallerEntity nearest(CommandSourceStack src) {
        Vec3 pos = src.getPosition();
        return src.getLevel().getEntitiesOfClass(FairkeeperSerpentCallerEntity.class, new AABB(pos, pos).inflate(64)).stream()
                .filter(e -> e.isAlive() && !e.isActivated()).min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
    }
}
