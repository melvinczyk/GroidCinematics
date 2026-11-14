package com.groid.cinematics.ecology;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

/** GROID: {@code /groid roam check|summon <beast>} (operators): list roamers whose entity is missing, and bring one (and its group) to you now, in any biome. */
final class EcologyCommands {
    private EcologyCommands() {}

    static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("roam")
            .then(Commands.literal("check").executes(ctx -> {
                StringBuilder missing = new StringBuilder();
                for (Habitats.Habitat h : Habitats.ALL) {
                    if (Roaming.type(h.id()) == null) missing.append(' ').append(h.id());
                    if (h.escort() != null && Roaming.type(h.escort()) == null) missing.append(' ').append(h.escort());
                }
                String msg = missing.length() == 0 ? "All " + Habitats.ALL.size() + " roamers resolve." : "Missing:" + missing;
                var p = ctx.getSource().getPlayer();
                String far = p == null ? "" : Roaming.farOut(p) ? " You are in the far-out lands." : " You are inside the orb distance: nothing roams here.";
                ctx.getSource().sendSuccess(() -> Component.literal(msg + far), false);
                return 1;
            }))
            .then(Commands.literal("summon").then(Commands.argument("beast", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(Habitats.ALL.stream().map(h -> h.name().replace(' ', '_').toLowerCase()), b))
                .executes(ctx -> {
                    Habitats.Habitat h = Habitats.named(StringArgumentType.getString(ctx, "beast"));
                    if (h == null) { ctx.getSource().sendFailure(Component.literal("No such roamer.")); return 0; }
                    var got = Roaming.arrive(ctx.getSource().getPlayerOrException(), h);
                    if (got.isPresent()) ctx.getSource().sendSuccess(() -> Component.literal("Arrived: " + got.get()), true);
                    else ctx.getSource().sendFailure(Component.literal("No room for a " + h.name() + " " + h.place().name().toLowerCase() + " spot near you."));
                    return got.isPresent() ? 1 : 0;
                }))));
    }
}
