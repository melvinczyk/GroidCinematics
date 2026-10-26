package com.groid.cinematics.compat.eeeab.realm;

import com.eeeab.eeeabsmobs.sever.entity.mob.relicron.EntityRealmWarden;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;

import java.util.Comparator;
import java.util.Locale;

/**
 * {@code /groid realm wake|phase|combo|move <dash|beam|volley|emp|nova|tesla|rain|supernova|stars|eruption>}: the nearest Realm Warden
 * (within 64 blocks) woken (the scene), pushed into its second phase (the Overload plays), or made to run a combo or one of our moves
 * now, for testing. Its death scene plays when it dies ({@code /kill} it).
 */
public final class RealmCommands {
    private RealmCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        var move = Commands.literal("move");
        for (RealmFight.Move mv : RealmFight.Move.values()) {
            move.then(Commands.literal(mv.name().toLowerCase(Locale.ROOT)).executes(ctx -> {
                var m = nearest(ctx.getSource());
                if (m == null) return 0;
                RealmFight.start(ctx.getSource().getLevel(), m, mv, ctx.getSource().getLevel().getGameTime());
                return 1;
            }));
        }
        root.then(Commands.literal("realm")
                .then(Commands.literal("wake").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    RealmDirector.wake(ctx.getSource().getLevel(), m);
                    return 1;
                }))
                .then(Commands.literal("phase").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    try {
                        // the mod's own: its second-phase attack bonus with it
                        var f = EntityRealmWarden.class.getDeclaredMethod("setSecondPhase", boolean.class);
                        f.setAccessible(true);
                        f.invoke(m, true);
                    } catch (ReflectiveOperationException ex) {
                        ctx.getSource().sendFailure(Component.literal("Could not set the phase: " + ex));
                        return 0;
                    }
                    return 1;
                }))
                .then(Commands.literal("combo").executes(ctx -> {
                    var m = nearest(ctx.getSource());
                    if (m == null) return 0;
                    RealmFight.combo(ctx.getSource().getLevel(), m, ctx.getSource().getLevel().getGameTime());
                    return 1;
                }))
                .then(move));
    }

    private static EntityRealmWarden nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        var m = src.getLevel().getEntitiesOfClass(EntityRealmWarden.class, new AABB(pos, pos).inflate(64)).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
        if (m == null) src.sendFailure(Component.literal("No Realm Warden within 64 blocks."));
        return m;
    }
}
