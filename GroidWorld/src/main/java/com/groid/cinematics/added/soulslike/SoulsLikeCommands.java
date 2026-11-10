package com.groid.cinematics.added.soulslike;

import com.groid.cinematics.added.soulslike.melkor.MelkorRegistry;
import com.groid.cinematics.added.soulslike.nightlord.entity.ModEntities;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: {@code /groid soulslike}: spawn the Nightlord or Melkor where you stand, and place their arenas (operators; for testing the fights). The bosses have no other way
 * into the world than their spawn eggs and the arenas.
 */
public final class SoulsLikeCommands {
    private SoulsLikeCommands() {}

    public static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("soulslike");
        d.then(Commands.literal("nightlord").then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource(), ModEntities.NIGHT_LORD.get(), "the Nightlord"))));
        d.then(Commands.literal("melkor").then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource(), MelkorRegistry.MELKOR.get(), "Melkor"))));
        d.then(Commands.literal("soul_of_cinder").then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource(), com.groid.cinematics.added.soulslike.cinder.CinderRegistry.SOUL_OF_CINDER.get(), "the Soul of Cinder"))));
        d.then(Commands.literal("abyss_watcher").then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource(), com.groid.cinematics.added.soulslike.cinder.CinderRegistry.ABYSS_WATCHER.get(), "an Abyss Watcher"))));
        d.then(Commands.literal("lothric").then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource(), com.groid.cinematics.added.soulslike.cinder.CinderRegistry.LOTHRIC.get(), "Lothric"))));
        d.then(Commands.literal("time_eraser").then(Commands.literal("spawn").executes(ctx -> spawn(ctx.getSource(), com.groid.cinematics.added.soulslike.cinder.CinderRegistry.MELKOR.get(), "the Time Eraser"))));
        SoulsLikeArenas.commands(d);
        root.then(d);
    }

    private static int spawn(CommandSourceStack src, EntityType<? extends Mob> type, String name) {
        ServerLevel level = src.getLevel();
        Vec3 at = src.getPosition();
        Mob mob = type.create(level);
        if (mob == null) {
            src.sendFailure(Component.literal("Could not create " + name + "."));
            return 0;
        }
        mob.moveTo(at.x, at.y, at.z, src.getRotation().y, 0.0F);
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.COMMAND, null, null);
        level.addFreshEntity(mob);
        src.sendSuccess(() -> Component.literal("Summoned " + name + "."), true);
        return 1;
    }
}
