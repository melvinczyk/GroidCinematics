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
        d.then(Commands.literal("cleanup").executes(ctx -> {
            ServerLevel level = ctx.getSource().getLevel();
            List<DevourerHeadEntity> heads = new ArrayList<>();
            for (Entity e : level.getAllEntities()) if (e instanceof DevourerHeadEntity h) heads.add(h);
            for (DevourerHeadEntity h : heads) h.discard();
            int count = heads.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + count + " Devourer(s) from this dimension."), true);
            return count;
        }));
        d.then(Commands.literal("patterns").executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            Set<ResourceLocation> ids = LaserPatternLibrary.ids();
            if (ids.isEmpty()) {
                src.sendFailure(Component.literal("No laser patterns loaded at all."));
                return 0;
            }
            src.sendSuccess(() -> Component.literal(ids.size() + " laser pattern(s) loaded:"), false);
            for (ResourceLocation id : ids) {
                LaserPatternSpec spec = LaserPatternLibrary.byId(id);
                if (spec == null) continue;
                String line = "  " + id + "  weight=" + spec.weight() + "  spawn=" + spec.spawn().name().toLowerCase() + "  phase1=" + spec.eligible(false, 1.0f)
                        + "  phase2=" + spec.eligible(true, 1.0f);
                src.sendSuccess(() -> Component.literal(line), false);
            }
            return 1;
        }));
        d.then(Commands.literal("volley").then(Commands.argument("pattern", (ArgumentType<ResourceLocation>) ResourceLocationArgument.id())
                .suggests((ctx, builder) -> SharedSuggestionProvider.suggestResource(LaserPatternLibrary.ids(), builder)).executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    ResourceLocation id = ResourceLocationArgument.getId(ctx, "pattern");
                    LaserPatternSpec spec = LaserPatternLibrary.byId(id);
                    if (spec == null) {
                        src.sendFailure(Component.literal("No laser pattern " + id + ". Loaded: " + LaserPatternLibrary.ids()));
                        return 0;
                    }
                    ServerLevel level = src.getLevel();
                    Vec3 at = src.getPosition();
                    LaserPatternSpec.Anchors anchors = new LaserPatternSpec.Anchors(new Vec3(0.0, 1.6, 0.0), Vec3.ZERO, Vec3.ZERO);
                    List<DogLaserVolleyEntity.Beam> beams = spec.build(level.getRandom(), anchors, DogConfig.COMMON.maxBeamsPerVolley.get());
                    DogLaserVolleyEntity volley = ModEntities.VOLLEY.get().create(level);
                    if (volley == null) {
                        src.sendFailure(Component.literal("Could not create the volley entity."));
                        return 0;
                    }
                    volley.setPos(at.x, at.y, at.z);
                    volley.init(beams, DogConfig.COMMON.laserTelegraphTicks.get(), -1, List.of());
                    level.addFreshEntity(volley);
                    src.sendSuccess(() -> Component.literal("Fired " + id + ": " + beams.size() + " beams."), true);
                    return 1;
                })));
        root.then(d);
    }
}
