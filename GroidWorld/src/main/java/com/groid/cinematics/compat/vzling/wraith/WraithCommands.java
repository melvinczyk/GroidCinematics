package com.groid.cinematics.compat.vzling.wraith;

import com.groid.cinematics.compat.vzling.wraith.entity.SoulSkeletonEntity;
import com.groid.cinematics.compat.vzling.wraith.entity.boss.AncientWraithEntity;
import com.groid.cinematics.compat.vzling.wraith.init.ModEntity;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** GROID: {@code /groid wraith summon|cleanup} (operators; for testing the fight). */
final class WraithCommands {
    private WraithCommands() {}

    static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("wraith")
                .then(Commands.literal("summon").executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    ServerLevel level = src.getLevel();
                    AncientWraithEntity boss = ModEntity.ANCIENT_WRAITH.get().create(level);
                    if (boss == null) {
                        src.sendFailure(Component.literal("Could not create the Ancient Wraith."));
                        return 0;
                    }
                    Vec3 at = src.getPosition();
                    boss.moveTo(at.x, at.y, at.z, src.getRotation().y, 0.0F);
                    boss.finalizeSpawn(level, level.getCurrentDifficultyAt(boss.blockPosition()), MobSpawnType.COMMAND, null, null);
                    level.addFreshEntity(boss);
                    src.sendSuccess(() -> Component.literal("The Ancient Wraith rises."), true);
                    return 1;
                }))
                .then(Commands.literal("cleanup").executes(ctx -> {
                    ServerLevel level = ctx.getSource().getLevel();
                    List<Entity> found = new ArrayList<>();
                    for (Entity e : level.getAllEntities()) if (e instanceof AncientWraithEntity || e instanceof SoulSkeletonEntity) found.add(e);
                    found.forEach(Entity::discard);
                    int n = found.size();
                    ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " from this dimension."), true);
                    return n;
                })));
    }
}
