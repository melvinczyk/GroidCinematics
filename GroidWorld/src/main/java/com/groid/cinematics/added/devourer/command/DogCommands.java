package com.groid.cinematics.added.devourer.command;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.entity.CosmicWormRitualEntity;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.projectile.DogLaserVolleyEntity;
import com.groid.cinematics.added.devourer.event.DogSummonGuard;
import com.groid.cinematics.added.devourer.laser.LaserPatternLibrary;
import com.groid.cinematics.added.devourer.laser.LaserPatternSpec;
import com.groid.cinematics.added.devourer.registry.ModEntities;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * GROID: {@code /groid devourer}: summon, cleanup, patterns, volley (operators; for testing the fight). The standalone mod's {@code /dog} commands, minus its config
 * and disc and dragon-devour commands, which are not ported. Hooked from {@code DevourerBoot}.
 */
public final class DogCommands {
    private DogCommands() {}

    public static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("devourer");
        d.then(Commands.literal("summon").executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            ServerLevel level = src.getLevel();
            if (DogSummonGuard.summonInProgress(level)) {
                src.sendFailure(Component.literal("A Devourer is already here or being called."));
                return 0;
            }
            CosmicWormRitualEntity ritual = ModEntities.RITUAL.get().create(level);
            if (ritual == null) {
                src.sendFailure(Component.literal("Could not create the ritual."));
                return 0;
            }
            ritual.setSummoner(src.getPosition());
            level.addFreshEntity(ritual);
            src.sendSuccess(() -> Component.literal("The ritual begins."), true);
            return 1;
        }));
        root.then(d);
    }
}
