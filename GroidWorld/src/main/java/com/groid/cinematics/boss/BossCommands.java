package com.groid.cinematics.boss;

import com.groid.cinematics.solo.SoloBoard;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * {@code /groid bosses}: the boss fight tools. Bare: what is tracked and where the ledger is. {@code fights}: the fights going on now.
 * {@code abandon [all]}: abandon the nearest fight (or every one), as if its fighters had left. {@code gate}, {@code gate unlock|lock <boss>}.
 * {@code fixstats ...} ({@link BossFix}). {@code spawnall [gap] [noai]}: every boss and miniboss in a grid around you. {@code hp [radius]}: the
 * real health of the bosses near you, base and every modifier.
 */
public final class BossCommands {
    private BossCommands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("bosses")
                .executes(c -> {
                    var l = BossFights.ledger();
                    c.getSource().sendSuccess(() -> Component.literal("[bosses] " + BossRoster.types().size() + " tracked; " + BossFights.live().size() + " fight(s) going on; "
                            + l.fights().size() + " fights in the ledger (" + com.groid.cinematics.CineConfig.BOSS_DIR.get() + "/fights.json, stats.json)"), false);
                    return BossRoster.types().size();
                })
                .then(Commands.literal("fights").executes(c -> fights(c.getSource())))
                .then(Commands.literal("abandon").executes(c -> abandon(c.getSource(), false)).then(Commands.literal("all").executes(c -> abandon(c.getSource(), true))))
                .then(Commands.literal("gate").executes(c -> {
                    List<String> r = BossGates.report(c.getSource().getServer());
                    c.getSource().sendSuccess(() -> Component.literal("[bosses] " + r.size() + " gate(s)" + (r.isEmpty() ? " (none in the groid_bosses data)" : ":")), false);
                    r.forEach(s -> c.getSource().sendSuccess(() -> Component.literal(" " + s), false));
                    return r.size();
                })
                        .then(Commands.literal("unlock").then(boss().executes(c -> gate(c.getSource(), StringArgumentType.getString(c, "boss"), true))))
                        .then(Commands.literal("lock").then(boss().executes(c -> gate(c.getSource(), StringArgumentType.getString(c, "boss"), false)))))
                .then(BossFix.command())
                .then(Commands.literal("spawnall").executes(c -> spawn(c.getSource(), 6, false))
                        .then(Commands.literal("noai").executes(c -> spawn(c.getSource(), 6, true)))
                        .then(Commands.argument("gap", IntegerArgumentType.integer(2, 32)).executes(c -> spawn(c.getSource(), IntegerArgumentType.getInteger(c, "gap"), false))
                                .then(Commands.literal("noai").executes(c -> spawn(c.getSource(), IntegerArgumentType.getInteger(c, "gap"), true)))))
                .then(Commands.literal("hp").executes(c -> hp(c.getSource(), 32))
                        .then(Commands.argument("radius", IntegerArgumentType.integer(1, 128)).executes(c -> hp(c.getSource(), IntegerArgumentType.getInteger(c, "radius")))));
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> boss() {
        return Commands.argument("boss", StringArgumentType.greedyString()).suggests((c, b) -> SharedSuggestionProvider.suggest(BossGates.gates().keySet(), b));
    }

    private static int fights(CommandSourceStack src) {
        Map<LivingEntity, Fight> live = BossFights.live();
        src.sendSuccess(() -> Component.literal("[bosses] " + live.size() + " fight(s) going on"), false);
        long now = System.currentTimeMillis();
        live.forEach((b, f) -> {
            StringBuilder sb = new StringBuilder(" " + BossRoster.name(f.boss) + " " + Math.round(b.getHealth()) + "/" + Math.round(b.getMaxHealth()) + " hp, "
                    + SoloBoard.time(f.ms()) + ", last hit " + (now - f.lastHit) / 1000 + "s ago:");
            for (Fight.Hit h : f.ranked()) sb.append(' ').append(h.name).append(' ').append(Math.round(h.damage)).append(h.deaths > 0 ? " (" + h.deaths + " deaths)" : "");
            if (f.env > 0) sb.append(", world ").append(Math.round(f.env));
            src.sendSuccess(() -> Component.literal(sb.toString()), false);
        });
        return live.size();
    }

    private static int abandon(CommandSourceStack src, boolean all) {
        Vec3 at = src.getPosition();
        List<Map.Entry<LivingEntity, Fight>> l = new ArrayList<>(BossFights.live().entrySet());
        l.sort((a, b) -> Double.compare(a.getKey().distanceToSqr(at), b.getKey().distanceToSqr(at)));
        if (!all && l.size() > 1) l = l.subList(0, 1);
        for (var e : l) BossFights.abandon(e.getKey(), e.getValue(), "Abandoned by an operator");
        int n = l.size();
        src.sendSuccess(() -> Component.literal("[bosses] abandoned " + n + " fight(s)"), true);
        return n;
    }

    private static int gate(CommandSourceStack src, String boss, boolean open) {
        if (!BossGates.gates().containsKey(boss)) {
            src.sendFailure(Component.literal("[bosses] no gate on " + boss));
            return 0;
        }
        boolean changed = BossGates.force(src.getServer(), boss, open);
        src.sendSuccess(() -> Component.literal("[bosses] " + BossRoster.name(boss) + (open ? " forced open" : " back to its gate") + (changed ? "" : " (already)")), true);
        return 1;
    }

    /** Every boss and miniboss in rows around the caller, frozen with {@code noai}. */
    private static int spawn(CommandSourceStack src, int gap, boolean noai) {
        ServerLevel level = src.getLevel();
        List<String> ids = BossRoster.ids();
        int side = (int) Math.ceil(Math.sqrt(ids.size())), n = 0;
        Vec3 o = src.getPosition();
        for (int i = 0; i < ids.size(); i++) {
            EntityType<?> t = BossRoster.type(ids.get(i));
            if (t == null) continue;
            Entity e = t.create(level);
            if (e == null) continue;
            e.moveTo(o.x + (i % side - side / 2.0) * gap, o.y, o.z + (i / side - side / 2.0) * gap, 0, 0);
            if (noai && e instanceof Mob m) m.setNoAi(true);
            if (e instanceof Mob m) m.setPersistenceRequired();
            level.addFreshEntity(e);
            n++;
        }
        int m = n;
        src.sendSuccess(() -> Component.literal("[bosses] spawned " + m + " of " + ids.size() + (noai ? " (no AI)" : "")), true);
        return n;
    }

    /** Max health as the boss really has it: base (its own, no modifiers) and each modifier on top. */
    private static int hp(CommandSourceStack src, int radius) {
        List<LivingEntity> near = src.getLevel().getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(src.getPosition(), src.getPosition()).inflate(radius),
                e -> BossRoster.tracked(e.getType()));
        near.sort((a, b) -> Double.compare(a.distanceToSqr(src.getPosition()), b.distanceToSqr(src.getPosition())));
        for (LivingEntity e : near.subList(0, Math.min(40, near.size()))) {
            var a = e.getAttribute(Attributes.MAX_HEALTH);
            StringBuilder sb = new StringBuilder(" " + BossRoster.name(BossRoster.id(e.getType())) + ": " + Math.round(e.getHealth()) + "/" + Math.round(e.getMaxHealth()));
            if (a != null) {
                sb.append(" (base ").append(Math.round(a.getBaseValue()));
                for (AttributeModifier m : a.getModifiers()) sb.append(", ").append(m.getName()).append(' ').append(m.getOperation()).append(' ').append(Math.round(m.getAmount() * 100) / 100.0);
                sb.append(')');
            }
            src.sendSuccess(() -> Component.literal(sb.toString()), false);
        }
        src.sendSuccess(() -> Component.literal("[bosses] " + near.size() + " boss(es) within " + radius), false);
        return near.size();
    }
}
