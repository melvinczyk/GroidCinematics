package com.groid.cinematics.added;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;

import java.util.Map;
import java.util.function.Supplier;

/** What the ported mods' {@code /groid <mod> ...} branches share. */
public final class PortCommands {
    private PortCommands() {}

    /** {@code summon <name>}: one of {@code mobs} where the command is run, kept (never despawns). The Memory Hall summons its bosses with this. */
    public static LiteralArgumentBuilder<CommandSourceStack> summon(Map<String, ? extends Supplier<? extends EntityType<?>>> mobs) {
        var summon = Commands.literal("summon");
        mobs.forEach((name, type) -> summon.then(Commands.literal(name).executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            Entity mob = type.get().spawn(src.getLevel(), BlockPos.containing(src.getPosition()), MobSpawnType.COMMAND);
            if (mob == null) {
                src.sendFailure(Component.literal("Could not spawn the " + name + "."));
                return 0;
            }
            if (mob instanceof Mob m) m.setPersistenceRequired();
            src.sendSuccess(() -> Component.literal("The " + name + " arrives."), true);
            return 1;
        })));
        return summon;
    }
}
