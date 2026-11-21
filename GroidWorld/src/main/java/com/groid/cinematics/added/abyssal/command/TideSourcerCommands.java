package com.groid.cinematics.added.abyssal.command;

import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public final class TideSourcerCommands {
    private static final SimpleCommandExceptionType NO_BOSS_FOUND = new SimpleCommandExceptionType((Message)Component.literal((String)"No Abyssal Corrupter found nearby."));
    private static final SimpleCommandExceptionType INVALID_BOSS = new SimpleCommandExceptionType((Message)Component.literal((String)"Target entity is not an Abyssal Corrupter."));
    private static final SimpleCommandExceptionType NO_LIVING_TARGET = new SimpleCommandExceptionType((Message)Component.literal((String)"A living target is required for this test."));
    private static final SimpleCommandExceptionType PLAYER_ONLY_TARGET = new SimpleCommandExceptionType((Message)Component.literal((String)"This test requires a player target."));
    private static final SimpleCommandExceptionType INVALID_VARIANT = new SimpleCommandExceptionType((Message)Component.literal((String)"That state does not support the requested variant."));
    private static final Map<String, SkillSpec> SKILLS = TideSourcerCommands.createSkills();
    private static final SuggestionProvider<CommandSourceStack> SKILL_SUGGESTIONS = (context, builder) -> SharedSuggestionProvider.suggest(SKILLS.keySet(), (SuggestionsBuilder)builder);

    private TideSourcerCommands() {
    }

    /** GROID: his {@code /abyssal_corrupter test ...} as {@code /groid abyssal test ...} (no new command root). */
    public static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("abyssal").then(((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal((String)"test").requires(TideSourcerCommands::canUseTestCommands)).then(Commands.literal((String)"list").executes(context -> TideSourcerCommands.listSkills((CommandSourceStack)context.getSource())))).then(((LiteralArgumentBuilder)Commands.literal((String)"stop").executes(context -> TideSourcerCommands.stopBoss((CommandSourceStack)context.getSource(), null))).then(Commands.argument((String)"boss", (ArgumentType)EntityArgument.entity()).executes(context -> TideSourcerCommands.stopBoss((CommandSourceStack)context.getSource(), EntityArgument.getEntity((CommandContext)context, (String)"boss")))))).then(((LiteralArgumentBuilder)Commands.literal((String)"cooldowns").executes(context -> TideSourcerCommands.clearCooldowns((CommandSourceStack)context.getSource(), null))).then(Commands.argument((String)"boss", (ArgumentType)EntityArgument.entity()).executes(context -> TideSourcerCommands.clearCooldowns((CommandSourceStack)context.getSource(), EntityArgument.getEntity((CommandContext)context, (String)"boss")))))).then(Commands.literal((String)"state").then(((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument((String)"state", (ArgumentType)IntegerArgumentType.integer((int)1, (int)11)).executes(context -> TideSourcerCommands.runState((CommandContext<CommandSourceStack>)context, null, null))).then(((RequiredArgumentBuilder)Commands.argument((String)"variant", (ArgumentType)IntegerArgumentType.integer((int)1, (int)3)).executes(context -> TideSourcerCommands.runState((CommandContext<CommandSourceStack>)context, null, null))).then(((RequiredArgumentBuilder)Commands.argument((String)"boss", (ArgumentType)EntityArgument.entity()).executes(context -> TideSourcerCommands.runState((CommandContext<CommandSourceStack>)context, EntityArgument.getEntity((CommandContext)context, (String)"boss"), null))).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.entity()).executes(context -> TideSourcerCommands.runState((CommandContext<CommandSourceStack>)context, EntityArgument.getEntity((CommandContext)context, (String)"boss"), EntityArgument.getEntity((CommandContext)context, (String)"target"))))))).then(((RequiredArgumentBuilder)Commands.argument((String)"boss", (ArgumentType)EntityArgument.entity()).executes(context -> TideSourcerCommands.runState((CommandContext<CommandSourceStack>)context, EntityArgument.getEntity((CommandContext)context, (String)"boss"), null))).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.entity()).executes(context -> TideSourcerCommands.runState((CommandContext<CommandSourceStack>)context, EntityArgument.getEntity((CommandContext)context, (String)"boss"), EntityArgument.getEntity((CommandContext)context, (String)"target")))))))).then(((RequiredArgumentBuilder)Commands.argument((String)"skill", (ArgumentType)StringArgumentType.word()).suggests(SKILL_SUGGESTIONS).executes(context -> TideSourcerCommands.runSkill((CommandContext<CommandSourceStack>)context, null, null))).then(((RequiredArgumentBuilder)Commands.argument((String)"boss", (ArgumentType)EntityArgument.entity()).executes(context -> TideSourcerCommands.runSkill((CommandContext<CommandSourceStack>)context, EntityArgument.getEntity((CommandContext)context, (String)"boss"), null))).then(Commands.argument((String)"target", (ArgumentType)EntityArgument.entity()).executes(context -> TideSourcerCommands.runSkill((CommandContext<CommandSourceStack>)context, EntityArgument.getEntity((CommandContext)context, (String)"boss"), EntityArgument.getEntity((CommandContext)context, (String)"target"))))))));
    }

    private static boolean canUseTestCommands(CommandSourceStack source) {
        ServerPlayer player;
        if (!source.hasPermission(2)) {
            return false;
        }
        Entity entity = source.getEntity();
        return entity instanceof ServerPlayer && (player = (ServerPlayer)entity).isCreative();
    }

    private static int runSkill(CommandContext<CommandSourceStack> context, Entity bossArg, Entity targetArg) throws CommandSyntaxException {
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        String skillName = StringArgumentType.getString(context, (String)"skill");
        SkillSpec spec = SKILLS.get(skillName);
        if (spec == null) {
            throw new SimpleCommandExceptionType((Message)Component.literal((String)("Unknown skill: " + skillName))).create();
        }
        TideSourcerEntity boss = TideSourcerCommands.resolveBoss(source, bossArg);
        LivingEntity target = TideSourcerCommands.resolveTarget(source, targetArg, boss, spec.playerOnly());
        TideSourcerCommands.triggerManualSkill(boss, target, spec.state(), spec.variant());
        source.sendSuccess(() -> Component.literal((String)("Triggered skill '" + skillName + "' in manual test mode.")), true);
        return 1;
    }

    private static int runState(CommandContext<CommandSourceStack> context, Entity bossArg, Entity targetArg) throws CommandSyntaxException {
        int variant;
        CommandSourceStack source = (CommandSourceStack)context.getSource();
        int state = IntegerArgumentType.getInteger(context, (String)"state");
        int n = variant = context.getNodes().stream().anyMatch(node -> "variant".equals(node.getNode().getName())) ? IntegerArgumentType.getInteger(context, (String)"variant") : 1;
        if (variant > TideSourcerCommands.getMaxVariant(state)) {
            throw INVALID_VARIANT.create();
        }
        TideSourcerEntity boss = TideSourcerCommands.resolveBoss(source, bossArg);
        LivingEntity target = TideSourcerCommands.resolveTarget(source, targetArg, boss, TideSourcerCommands.isPlayerOnlyState(state));
        TideSourcerCommands.triggerManualSkill(boss, target, state, variant);
        int finalVariant = variant;
        source.sendSuccess(() -> Component.literal((String)("Triggered state " + state + " variant " + finalVariant + " in manual test mode.")), true);
        return 1;
    }

    private static int stopBoss(CommandSourceStack source, Entity bossArg) throws CommandSyntaxException {
        TideSourcerEntity boss = TideSourcerCommands.resolveBoss(source, bossArg);
        boss.disableManualTestMode();
        boss.interruptEncounter();
        source.sendSuccess(() -> Component.literal((String)"Stopped the Abyssal Corrupter and exited manual test mode."), true);
        return 1;
    }

    private static int clearCooldowns(CommandSourceStack source, Entity bossArg) throws CommandSyntaxException {
        TideSourcerEntity boss = TideSourcerCommands.resolveBoss(source, bossArg);
        boss.clearCombatCooldowns();
        source.sendSuccess(() -> Component.literal((String)"Cleared all Abyssal Corrupter cooldowns."), true);
        return 1;
    }

    private static int listSkills(CommandSourceStack source) {
        String summary = SKILLS.entrySet().stream().map(entry -> (String)entry.getKey() + "=" + ((SkillSpec)entry.getValue()).state() + "/" + ((SkillSpec)entry.getValue()).variant()).reduce((left, right) -> left + ", " + right).orElse("No skills registered.");
        source.sendSuccess(() -> Component.literal((String)("Skills: " + summary)), false);
        return 1;
    }

    private static TideSourcerEntity resolveBoss(CommandSourceStack source, Entity bossArg) throws CommandSyntaxException {
        if (bossArg != null) {
            if (bossArg instanceof TideSourcerEntity) {
                TideSourcerEntity boss = (TideSourcerEntity)bossArg;
                if (!boss.isClone) {
                    return boss;
                }
            }
            throw INVALID_BOSS.create();
        }
        Entity sourceEntity = source.getEntity();
        if (sourceEntity == null) {
            throw NO_BOSS_FOUND.create();
        }
        return sourceEntity.level().getEntitiesOfClass(TideSourcerEntity.class, sourceEntity.getBoundingBox().inflate(96.0), entity -> entity.isAlive() && !entity.isClone).stream().min(Comparator.comparingDouble(entity -> entity.distanceToSqr(sourceEntity))).orElseThrow(() -> ((SimpleCommandExceptionType)NO_BOSS_FOUND).create());
    }

    private static LivingEntity resolveTarget(CommandSourceStack source, Entity targetArg, TideSourcerEntity boss, boolean playerOnly) throws CommandSyntaxException {
        LivingEntity target = null;
        if (targetArg instanceof LivingEntity) {
            LivingEntity living;
            target = living = (LivingEntity)targetArg;
        } else {
            LivingEntity living;
            if (targetArg != null) {
                throw NO_LIVING_TARGET.create();
            }
            Entity entity2 = source.getEntity();
            if (entity2 instanceof LivingEntity && (living = (LivingEntity)entity2) != boss) {
                target = living;
            } else if (boss.getTarget() != null && boss.getTarget().isAlive()) {
                target = boss.getTarget();
            } else {
                AABB search = boss.getBoundingBox().inflate(64.0);
                target = boss.level().getEntitiesOfClass(LivingEntity.class, search, entity -> entity != boss && entity.isAlive()).stream().min(Comparator.comparingDouble(entity -> entity.distanceToSqr((Entity)boss))).orElse(null);
            }
        }
        if (target == null) {
            throw NO_LIVING_TARGET.create();
        }
        if (playerOnly && !(target instanceof Player)) {
            throw PLAYER_ONLY_TARGET.create();
        }
        return target;
    }

    private static void triggerManualSkill(TideSourcerEntity boss, LivingEntity target, int state, int variant) {
        boss.interruptEncounter();
        boss.clearCombatCooldowns();
        boss.enableManualTestMode();
        boss.setTarget(target);
        boss.startAttack(state, variant);
    }

    private static boolean isPlayerOnlyState(int state) {
        return state == 11;
    }

    private static int getMaxVariant(int state) {
        return switch (state) {
            case 1, 2, 3, 4 -> 3;
            default -> 1;
        };
    }

    private static Map<String, SkillSpec> createSkills() {
        LinkedHashMap<String, SkillSpec> skills = new LinkedHashMap<String, SkillSpec>();
        skills.put("slash", new SkillSpec(1, 1, false));
        skills.put("combo", new SkillSpec(1, 2, false));
        skills.put("beam_burst", new SkillSpec(1, 3, false));
        skills.put("jump_smash", new SkillSpec(2, 1, false));
        skills.put("eruption", new SkillSpec(2, 2, false));
        skills.put("skyfall", new SkillSpec(2, 3, false));
        skills.put("vortex", new SkillSpec(3, 1, false));
        skills.put("spin", new SkillSpec(3, 2, false));
        skills.put("prison", new SkillSpec(3, 3, false));
        skills.put("hook", new SkillSpec(4, 1, false));
        skills.put("breath", new SkillSpec(4, 2, false));
        skills.put("ray", new SkillSpec(4, 3, false));
        skills.put("dash", new SkillSpec(5, 1, false));
        skills.put("domain", new SkillSpec(6, 1, false));
        skills.put("mirage", new SkillSpec(7, 1, false));
        skills.put("armory", new SkillSpec(8, 1, false));
        skills.put("nova", new SkillSpec(9, 1, false));
        skills.put("singularity", new SkillSpec(10, 1, false));
        skills.put("taunt", new SkillSpec(11, 1, true));
        return skills;
    }

    private record SkillSpec(int state, int variant, boolean playerOnly) {
    }
}

