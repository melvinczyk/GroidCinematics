package com.groid.cinematics.compat.legendary.paladin;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.IAnimatedBoss.PossessedPaladin.PossessedPaladinEntity;

/** {@code /groid paladin wake|short|phase|death|reset|quiet on|off}: his scenes on the nearest Paladin (dev). */
public final class PaladinCommands {
    private PaladinCommands() {}

    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("paladin")
                .then(Commands.literal("wake").executes(ctx -> {
                    var e = nearest(ctx.getSource());
                    return e != null && PaladinDirector.wake(e) ? 1 : 0;
                }))
                .then(Commands.literal("short").executes(ctx -> {
                    var e = nearest(ctx.getSource());
                    return e != null && PaladinDirector.wakeShort(e) ? 1 : 0;
                }))
                .then(Commands.literal("phase").executes(ctx -> {
                    var e = nearest(ctx.getSource());
                    boolean ok = e != null && PaladinDirector.phase(e);
                    if (!ok) com.groid.cinematics.GroidCinematics.LOG.info("[cine] paladin phase by command refused: {}",
                            e == null ? "no Paladin within 64 of " + ctx.getSource().getPosition() + "; tracked " + PaladinDirector.where() : "alive " + e.isAlive() + " at " + e.blockPosition());
                    return ok ? 1 : 0;
                }))
                .then(Commands.literal("death").executes(ctx -> {
                    var src = ctx.getSource();
                    var e = nearest(src);
                    if (e == null) return 0;
                    var dmg = src.getEntity().damageSources().generic();
                    e.hurt(dmg, Float.MAX_VALUE);
                    if (e.isAlive()) {
                        // the mod caps any one blow and reads his health as max less the damage he has taken: all of it taken
                        try {
                            var f = net.miauczel.legendary_monsters.entity.AnimatedMonster.OriginClasses.IAnimatedBoss.class.getDeclaredField("totalDamageTaken");
                            f.setAccessible(true);
                            f.setFloat(e, e.getMaxHealth() * 2F);
                        } catch (ReflectiveOperationException ex) {
                            com.groid.cinematics.GroidCinematics.LOG.warn("[cine] paladin death by command: {}", ex.toString());
                        }
                        e.die(dmg);
                    }
                    return 1;
                }))
                .then(Commands.literal("reset").executes(ctx -> {
                    int n = PaladinDirector.resetAll();
                    ctx.getSource().sendSuccess(() -> Component.literal("[cine] reset " + n + " Possessed Paladin(s) to dormant"), true);
                    return n;
                }))
                .then(Commands.literal("quiet").then(Commands.literal("on").executes(ctx -> {
                    PaladinDirector.quiet = true;
                    ctx.getSource().sendSuccess(() -> Component.literal("[cine] paladin director quiet"), false);
                    return 1;
                })).then(Commands.literal("off").executes(ctx -> {
                    PaladinDirector.quiet = false;
                    ctx.getSource().sendSuccess(() -> Component.literal("[cine] paladin director live"), false);
                    return 1;
                }))));
    }

    private static PossessedPaladinEntity nearest(CommandSourceStack src) {
        if (src.getPlayer() == null) return null;
        var p = src.getPlayer();
        var pos = p.position();
        return p.level().getEntitiesOfClass(PossessedPaladinEntity.class, new AABB(pos, pos).inflate(64)).stream()
                .min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(pos))).orElse(null);
    }

    /** Dev: the scene's subject looked for in a box (used by scripts and by hand). */
    static PossessedPaladinEntity in(AABB box, net.minecraft.world.level.Level level) {
        return level.getEntitiesOfClass(PossessedPaladinEntity.class, box).stream().findFirst().orElse(null);
    }
}
